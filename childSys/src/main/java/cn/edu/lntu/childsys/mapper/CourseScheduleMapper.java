package cn.edu.lntu.childsys.mapper;

import cn.edu.lntu.childsys.entity.CourseSchedule;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * 课程排课Mapper接口
 */
@Mapper
public interface CourseScheduleMapper extends BaseMapper<CourseSchedule> {
    
    /**
     * 查询日期范围内的排课
     */
    @Select("SELECT * FROM course_schedule WHERE class_date BETWEEN #{startDate} AND #{endDate} AND deleted = 0 ORDER BY class_date, start_time")
    List<CourseSchedule> selectByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    /**
     * 查询某课程的排课
     */
    @Select("SELECT * FROM course_schedule WHERE course_id = #{courseId} AND deleted = 0 ORDER BY class_date, start_time")
    List<CourseSchedule> selectByCourseId(@Param("courseId") Long courseId);
    
    /**
     * 统计排课的预约人数
     */
    @Select("SELECT COUNT(*) FROM course_booking WHERE schedule_id = #{scheduleId} AND status = 1 AND deleted = 0")
    Integer countBookings(@Param("scheduleId") Long scheduleId);
    
    /**
     * 统计某日期的课程数
     */
    @Select("SELECT COUNT(*) FROM course_schedule WHERE class_date = #{date} AND status = 1 AND deleted = 0")
    Long countByDate(@Param("date") LocalDate date);
    
    /**
     * 查询同一日期内时间重叠的排课数量
     */
    @Select("SELECT COUNT(*) FROM course_schedule WHERE class_date = #{classDate} AND status = 1 AND deleted = 0 AND id != #{excludeId} AND start_time < #{endTime} AND end_time > #{startTime}")
    Long countOverlapping(@Param("classDate") LocalDate classDate,
                          @Param("startTime") LocalTime startTime,
                          @Param("endTime") LocalTime endTime,
                          @Param("excludeId") Long excludeId);
}
