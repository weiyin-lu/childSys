package cn.edu.lntu.childsys.service.impl;

import cn.edu.lntu.childsys.dto.CourseScheduleDTO;
import cn.edu.lntu.childsys.entity.Course;
import cn.edu.lntu.childsys.entity.CourseSchedule;
import cn.edu.lntu.childsys.mapper.CourseBookingMapper;
import cn.edu.lntu.childsys.mapper.CourseMapper;
import cn.edu.lntu.childsys.mapper.CourseScheduleMapper;
import cn.edu.lntu.childsys.service.CourseScheduleService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 课程排课服务实现类
 */
@Service
public class CourseScheduleServiceImpl extends ServiceImpl<CourseScheduleMapper, CourseSchedule> implements CourseScheduleService {

    @Autowired
    private CourseMapper courseMapper;
    
    @Autowired
    private CourseBookingMapper bookingMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CourseScheduleDTO add(CourseScheduleDTO dto) {
        // 根据课程时长自动计算结束时间
        autoCalculateEndTime(dto);
        
        // 检查时间重叠
        checkTimeConflict(dto, -1L);
        
        CourseSchedule entity = new CourseSchedule();
        BeanUtils.copyProperties(dto, entity);
        
        // 计算星期几
        if (dto.getClassDate() != null) {
            entity.setWeekDay(dto.getClassDate().getDayOfWeek().getValue());
        }
        
        // 设置默认状态为正常
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        
        baseMapper.insert(entity);
        return getDetail(entity.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CourseScheduleDTO update(CourseScheduleDTO dto) {
        CourseSchedule entity = baseMapper.selectById(dto.getId());
        if (entity == null) {
            throw new RuntimeException("排课不存在");
        }
        
        // 根据课程时长自动计算结束时间
        autoCalculateEndTime(dto);
        
        // 检查时间重叠（排除自身）
        checkTimeConflict(dto, dto.getId());
        
        BeanUtils.copyProperties(dto, entity, "id", "createTime");
        
        if (dto.getClassDate() != null) {
            entity.setWeekDay(dto.getClassDate().getDayOfWeek().getValue());
        }
        
        baseMapper.updateById(entity);
        return getDetail(entity.getId());
    }

    @Override
    public CourseScheduleDTO getDetail(Long id) {
        CourseSchedule entity = baseMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        
        CourseScheduleDTO dto = new CourseScheduleDTO();
        BeanUtils.copyProperties(entity, dto);
        
        // 查询课程名称
        Course course = courseMapper.selectById(entity.getCourseId());
        if (course != null) {
            dto.setCourseName(course.getName());
            dto.setMaxCapacity(course.getMaxCapacity());
        }
        
        // 查询已预约人数
        Integer bookedCount = bookingMapper.countValidBookings(id);
        dto.setBookedCount(bookedCount != null ? bookedCount : 0);
        
        return dto;
    }

    @Override
    public List<CourseScheduleDTO> listByDateRange(LocalDate startDate, LocalDate endDate) {
        List<CourseSchedule> list = baseMapper.selectByDateRange(startDate, endDate);
        return list.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    public List<CourseScheduleDTO> listByCourseId(Long courseId) {
        List<CourseSchedule> list = baseMapper.selectByCourseId(courseId);
        return list.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    public void delete(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public void cancel(Long id) {
        CourseSchedule entity = baseMapper.selectById(id);
        if (entity == null) {
            throw new RuntimeException("排课不存在");
        }
        entity.setStatus(0);
        baseMapper.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int copyLastWeekSchedule(LocalDate targetWeekStart) {
        // 计算上周的起止日期
        LocalDate lastWeekStart = targetWeekStart.minusWeeks(1);
        LocalDate lastWeekEnd = lastWeekStart.plusDays(6);
        
        // 查询上周的排课
        List<CourseSchedule> lastWeekSchedules = baseMapper.selectByDateRange(lastWeekStart, lastWeekEnd);
        
        int count = 0;
        for (CourseSchedule oldSchedule : lastWeekSchedules) {
            if (oldSchedule.getStatus() == 0) {
                continue; // 跳过已取消的排课
            }
            
            // 计算新日期（平移7天）
            LocalDate newDate = oldSchedule.getClassDate().plusWeeks(1);
            
            CourseSchedule newSchedule = new CourseSchedule();
            BeanUtils.copyProperties(oldSchedule, newSchedule, "id", "createTime", "updateTime");
            newSchedule.setClassDate(newDate);
            newSchedule.setWeekDay(newDate.getDayOfWeek().getValue());
            newSchedule.setStatus(1);
            
            baseMapper.insert(newSchedule);
            count++;
        }
        
        return count;
    }
    
    private CourseScheduleDTO convertToDTO(CourseSchedule entity) {
        CourseScheduleDTO dto = new CourseScheduleDTO();
        BeanUtils.copyProperties(entity, dto);
        
        Course course = courseMapper.selectById(entity.getCourseId());
        if (course != null) {
            dto.setCourseName(course.getName());
            dto.setMaxCapacity(course.getMaxCapacity());
        }
        
        Integer bookedCount = bookingMapper.countValidBookings(entity.getId());
        dto.setBookedCount(bookedCount != null ? bookedCount : 0);
        
        return dto;
    }
    
    /**
     * 根据课程时长自动计算结束时间
     */
    private void autoCalculateEndTime(CourseScheduleDTO dto) {
        // 如果前端已传 endTime 则跳过（兼容已有前端）
        if (dto.getEndTime() != null) {
            return;
        }
        if (dto.getCourseId() == null || dto.getStartTime() == null) {
            throw new RuntimeException("请先选择课程和开始时间");
        }
        Course course = courseMapper.selectById(dto.getCourseId());
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }
        int duration = course.getDuration() != null && course.getDuration() > 0
                ? course.getDuration() : 60;
        dto.setEndTime(dto.getStartTime().plusMinutes(duration));
    }
    
    /**
     * 检查同一日期内是否存在时间重叠的排课
     */
    private void checkTimeConflict(CourseScheduleDTO dto, Long excludeId) {
        if (dto.getClassDate() == null || dto.getStartTime() == null || dto.getEndTime() == null) {
            return;
        }
        Long count = baseMapper.countOverlapping(
                dto.getClassDate(),
                dto.getStartTime(),
                dto.getEndTime(),
                excludeId);
        if (count != null && count > 0) {
            throw new RuntimeException("该时间段已有排课（" + dto.getStartTime() + "-" + dto.getEndTime() + "），请调整开始时间");
        }
    }
}
