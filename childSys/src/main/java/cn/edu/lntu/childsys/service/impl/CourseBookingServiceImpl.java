package cn.edu.lntu.childsys.service.impl;

import cn.edu.lntu.childsys.dto.CourseBookingDTO;
import cn.edu.lntu.childsys.entity.Course;
import cn.edu.lntu.childsys.entity.CourseBooking;
import cn.edu.lntu.childsys.entity.CourseSchedule;
import cn.edu.lntu.childsys.entity.Member;
import cn.edu.lntu.childsys.mapper.CourseBookingMapper;
import cn.edu.lntu.childsys.mapper.CourseMapper;
import cn.edu.lntu.childsys.mapper.CourseScheduleMapper;
import cn.edu.lntu.childsys.mapper.MemberMapper;
import cn.edu.lntu.childsys.service.CourseBookingService;
import cn.edu.lntu.childsys.service.CourseHourService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 课程预约服务实现类
 */
@Service
public class CourseBookingServiceImpl extends ServiceImpl<CourseBookingMapper, CourseBooking> implements CourseBookingService {

    @Autowired
    private CourseScheduleMapper scheduleMapper;
    
    @Autowired
    private CourseMapper courseMapper;
    
    @Autowired
    private MemberMapper memberMapper;
    
    @Autowired
    private CourseHourService courseHourService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CourseBookingDTO book(CourseBookingDTO dto) {
        // 检查排课
        CourseSchedule schedule = scheduleMapper.selectById(dto.getScheduleId());
        if (schedule == null) {
            throw new RuntimeException("排课不存在");
        }
        if (schedule.getStatus() == 0) {
            throw new RuntimeException("该课程已取消");
        }
        
        // 检查会员
        Member member = memberMapper.selectById(dto.getMemberId());
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }
        
        // 获取课程信息
        Course course = courseMapper.selectById(schedule.getCourseId());
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }
        
        // 检查容量
        Integer bookedCount = baseMapper.countValidBookings(dto.getScheduleId());
        boolean isWaitlist = false;
        Integer waitlistOrder = null;
        
        if (bookedCount >= course.getMaxCapacity()) {
            // 加入候补
            isWaitlist = true;
            waitlistOrder = baseMapper.getMaxWaitlistOrder(dto.getScheduleId()) + 1;
        }
        
        // 创建预约
        CourseBooking booking = new CourseBooking();
        BeanUtils.copyProperties(dto, booking);
        booking.setStatus(1);
        booking.setConsumeHours(course.getHourCost());
        booking.setIsWaitlist(isWaitlist ? 1 : 0);
        booking.setWaitlistOrder(waitlistOrder);
        
        baseMapper.insert(booking);
        
        // 如果不是候补，扣除课时
        if (!isWaitlist) {
            courseHourService.consumeHours(dto.getMemberId(), course.getHourCost(), booking.getId());
        }
        
        return getDetail(booking.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id, String reason) {
        CourseBooking booking = baseMapper.selectById(id);
        if (booking == null) {
            throw new RuntimeException("预约不存在");
        }
        
        if (booking.getStatus() == 0) {
            throw new RuntimeException("预约已取消");
        }
        
        booking.setStatus(0);
        booking.setCancelReason(reason);
        baseMapper.updateById(booking);
        
        // 返还课时
        if (booking.getIsWaitlist() == 0 && booking.getConsumeHours() != null) {
            courseHourService.refundHours(booking.getMemberId(), booking.getConsumeHours(), booking.getId(), reason);
        }
        
        // 检查候补列表，如果有候补学员，自动预约
        promoteWaitlist(booking.getScheduleId());
    }

    @Override
    public void checkIn(Long id) {
        CourseBooking booking = baseMapper.selectById(id);
        if (booking == null) {
            throw new RuntimeException("预约不存在");
        }
        if (booking.getStatus() != 1) {
            throw new RuntimeException("只有已预约状态才能签到");
        }
        
        booking.setStatus(2);
        baseMapper.updateById(booking);
    }

    @Override
    public void markAbsent(Long id) {
        CourseBooking booking = baseMapper.selectById(id);
        if (booking == null) {
            throw new RuntimeException("预约不存在");
        }
        if (booking.getStatus() != 1 && booking.getStatus() != 2) {
            throw new RuntimeException("当前状态不能标记缺席");
        }
        
        booking.setStatus(3);
        baseMapper.updateById(booking);
    }

    @Override
    public void leave(Long id, String reason) {
        CourseBooking booking = baseMapper.selectById(id);
        if (booking == null) {
            throw new RuntimeException("预约不存在");
        }
        if (booking.getStatus() != 1) {
            throw new RuntimeException("只有已预约状态才能请假");
        }
        
        booking.setStatus(4);
        booking.setCancelReason(reason);
        baseMapper.updateById(booking);
        
        // 返还课时
        if (booking.getConsumeHours() != null) {
            courseHourService.refundHours(booking.getMemberId(), booking.getConsumeHours(), booking.getId(), "请假：" + reason);
        }
        
        // 检查候补列表
        promoteWaitlist(booking.getScheduleId());
    }

    @Override
    public CourseBookingDTO getDetail(Long id) {
        CourseBooking booking = baseMapper.selectById(id);
        if (booking == null) {
            return null;
        }
        return convertToDTO(booking);
    }

    @Override
    public List<CourseBookingDTO> listByScheduleId(Long scheduleId) {
        List<CourseBooking> list = baseMapper.selectByScheduleId(scheduleId);
        return list.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    public List<CourseBookingDTO> listByMemberId(Long memberId) {
        List<CourseBooking> list = baseMapper.selectByMemberId(memberId);
        return list.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
    
    /**
     * 从候补列表中提升学员
     */
    private void promoteWaitlist(Long scheduleId) {
        // 查询该排课的第一个候补学员
        List<CourseBooking> waitlist = baseMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CourseBooking>()
                .eq(CourseBooking::getScheduleId, scheduleId)
                .eq(CourseBooking::getIsWaitlist, 1)
                .eq(CourseBooking::getStatus, 1)
                .orderByAsc(CourseBooking::getWaitlistOrder)
                .last("LIMIT 1")
        );
        
        if (!waitlist.isEmpty()) {
            CourseBooking promoted = waitlist.get(0);
            promoted.setIsWaitlist(0);
            promoted.setWaitlistOrder(null);
            baseMapper.updateById(promoted);
            
            // 扣除课时
            courseHourService.consumeHours(promoted.getMemberId(), promoted.getConsumeHours(), promoted.getId());
        }
    }
    
    private CourseBookingDTO convertToDTO(CourseBooking booking) {
        CourseBookingDTO dto = new CourseBookingDTO();
        BeanUtils.copyProperties(booking, dto);
        
        // 查询排课信息
        CourseSchedule schedule = scheduleMapper.selectById(booking.getScheduleId());
        if (schedule != null) {
            dto.setClassDate(schedule.getClassDate());
            dto.setStartTime(schedule.getStartTime());
            dto.setEndTime(schedule.getEndTime());
            dto.setClassroom(schedule.getClassroom());
            
            Course course = courseMapper.selectById(schedule.getCourseId());
            if (course != null) {
                dto.setCourseName(course.getName());
            }
        }
        
        // 查询会员信息
        Member member = memberMapper.selectById(booking.getMemberId());
        if (member != null) {
            dto.setMemberName(member.getName());
        }
        
        return dto;
    }
}
