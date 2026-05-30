package cn.edu.lntu.childsys.service.impl;

import cn.edu.lntu.childsys.dto.CourseHourDTO;
import cn.edu.lntu.childsys.dto.MemberHoursDetailDTO;
import cn.edu.lntu.childsys.common.PageResult;
import cn.edu.lntu.childsys.entity.Course;
import cn.edu.lntu.childsys.entity.CourseHour;
import cn.edu.lntu.childsys.entity.Member;
import cn.edu.lntu.childsys.mapper.CourseHourMapper;
import cn.edu.lntu.childsys.mapper.MemberMapper;
import cn.edu.lntu.childsys.mapper.CourseBookingMapper;
import cn.edu.lntu.childsys.mapper.CourseScheduleMapper;
import cn.edu.lntu.childsys.mapper.CourseMapper;
import cn.edu.lntu.childsys.service.CourseHourService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 课时记录服务实现类
 */
@Service
public class CourseHourServiceImpl extends ServiceImpl<CourseHourMapper, CourseHour> implements CourseHourService {

    @Autowired
    private MemberMapper memberMapper;
    
    @Autowired
    private CourseBookingMapper courseBookingMapper;
    
    @Autowired
    private CourseScheduleMapper courseScheduleMapper;
    
    @Autowired
    private CourseMapper courseMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void purchaseHours(CourseHourDTO dto) {
        // 如果关联了课程，按课程单价自动计算金额/课时
        if (dto.getCourseId() != null) {
            Course course = courseMapper.selectById(dto.getCourseId());
            if (course == null) {
                throw new RuntimeException("课程不存在");
            }
            if (course.getPrice() == null || course.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new RuntimeException("课程「" + course.getName() + "」未设置单价，无法购买");
            }

            BigDecimal unitPrice = course.getPrice();

            if (dto.getHours() != null && dto.getHours() > 0
                    && (dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ZERO) == 0)) {
                // 用户输入了课时 → 自动计算金额
                dto.setAmount(unitPrice.multiply(BigDecimal.valueOf(dto.getHours())));
            } else if (dto.getAmount() != null && dto.getAmount().compareTo(BigDecimal.ZERO) > 0
                    && (dto.getHours() == null || dto.getHours() == 0)) {
                // 用户输入了金额 → 自动计算课时（四舍五入取整）
                int calculatedHours = dto.getAmount().divide(unitPrice, 0, RoundingMode.HALF_UP).intValue();
                if (calculatedHours < 1) {
                    throw new RuntimeException("支付金额不足以购买1课时（单价：¥" + unitPrice + "）");
                }
                dto.setHours(calculatedHours);
            }

            // 设置课程名称显示
            dto.setCourseName(course.getName());
        }

        // 保存购买记录
        CourseHour record = new CourseHour();
        BeanUtils.copyProperties(dto, record);
        record.setRecordType(1);
        baseMapper.insert(record);
        
        // 更新会员剩余课时
        updateMemberRemainingHours(dto.getMemberId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void consumeHours(Long memberId, Integer hours, Long bookingId) {
        // 检查剩余课时
        Integer remaining = getRemainingHours(memberId);
        if (remaining < hours) {
            throw new RuntimeException("剩余课时不足，当前剩余：" + remaining);
        }
        
        // 保存消耗记录
        CourseHour record = new CourseHour();
        record.setMemberId(memberId);
        record.setRecordType(2);
        record.setHours(hours);
        record.setBookingId(bookingId);
        record.setRemark("上课消耗");
        baseMapper.insert(record);
        
        // 更新会员剩余课时
        updateMemberRemainingHours(memberId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refundHours(Long memberId, Integer hours, Long bookingId, String reason) {
        // 保存返还记录
        CourseHour record = new CourseHour();
        record.setMemberId(memberId);
        record.setRecordType(3);
        record.setHours(hours);
        record.setBookingId(bookingId);
        record.setRemark("课程取消返还：" + reason);
        baseMapper.insert(record);
        
        // 更新会员剩余课时
        updateMemberRemainingHours(memberId);
    }

    @Override
    public List<CourseHourDTO> getMemberHours(Long memberId) {
        List<CourseHour> list = baseMapper.selectByMemberId(memberId);
        return list.stream().map(h -> {
            CourseHourDTO dto = new CourseHourDTO();
            BeanUtils.copyProperties(h, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public Integer getRemainingHours(Long memberId) {
        Integer hours = baseMapper.calculateRemainingHours(memberId);
        return hours != null ? hours : 0;
    }

    @Override
    public List<MemberHoursDetailDTO> getMemberHoursDetail(Long memberId) {
        List<CourseHour> list = baseMapper.selectByMemberId(memberId);
        
        // 计算累计余额
        int balance = 0;
        List<MemberHoursDetailDTO> result = new java.util.ArrayList<>();
        
        // 按时间正序遍历，计算每次变动后的余额
        for (int i = list.size() - 1; i >= 0; i--) {
            CourseHour hour = list.get(i);
            MemberHoursDetailDTO dto = new MemberHoursDetailDTO();
            BeanUtils.copyProperties(hour, dto);
            
            // 设置类型描述
            dto.setRecordTypeText(cn.edu.lntu.childsys.common.DictConstant.CourseHourType.getText(hour.getRecordType()));
            
            // 计算余额（倒序计算）
            if (hour.getRecordType() == 1 || hour.getRecordType() == 3) {
                // 购买或返还，增加课时
                balance += hour.getHours();
            } else {
                // 消耗，减少课时
                balance -= hour.getHours();
            }
            dto.setBalanceAfter(balance);
            
            // 查询关联的课程信息（如果是消耗）
            if (hour.getRecordType() == 2 && hour.getBookingId() != null) {
                cn.edu.lntu.childsys.entity.CourseBooking booking = 
                    courseBookingMapper.selectById(hour.getBookingId());
                if (booking != null) {
                    cn.edu.lntu.childsys.entity.CourseSchedule schedule = 
                        courseScheduleMapper.selectById(booking.getScheduleId());
                    if (schedule != null) {
                        cn.edu.lntu.childsys.entity.Course course = 
                            courseMapper.selectById(schedule.getCourseId());
                        if (course != null) {
                            dto.setCourseName(course.getName());
                        }
                        dto.setClassDate(schedule.getClassDate());
                    }
                }
            }
            
            result.add(0, dto); // 添加到头部，保持时间倒序
        }
        
        return result;
    }
    
    /**
     * 更新会员剩余课时
     */
    private void updateMemberRemainingHours(Long memberId) {
        Integer remaining = getRemainingHours(memberId);
        Member member = new Member();
        member.setId(memberId);
        member.setRemainingHours(remaining);
        memberMapper.updateById(member);
    }
    
    @Override
    public PageResult<CourseHourDTO> pageQuery(Long memberId, Integer recordType, 
                                                LocalDate startDate, LocalDate endDate,
                                                Integer current, Integer size) {
        Page<CourseHour> page = new Page<>(current, size);
        LambdaQueryWrapper<CourseHour> wrapper = new LambdaQueryWrapper<>();
        
        // 会员ID筛选
        if (memberId != null) {
            wrapper.eq(CourseHour::getMemberId, memberId);
        }
        
        // 记录类型筛选
        if (recordType != null) {
            wrapper.eq(CourseHour::getRecordType, recordType);
        }
        
        // 日期范围筛选
        if (startDate != null) {
            wrapper.ge(CourseHour::getCreateTime, LocalDateTime.of(startDate, LocalTime.MIN));
        }
        if (endDate != null) {
            wrapper.le(CourseHour::getCreateTime, LocalDateTime.of(endDate, LocalTime.MAX));
        }
        
        // 按时间倒序
        wrapper.orderByDesc(CourseHour::getCreateTime);
        
        baseMapper.selectPage(page, wrapper);
        
        List<CourseHourDTO> records = page.getRecords().stream().map(h -> {
            CourseHourDTO dto = new CourseHourDTO();
            BeanUtils.copyProperties(h, dto);
            return dto;
        }).collect(Collectors.toList());
        
        return new PageResult<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
    }
}
