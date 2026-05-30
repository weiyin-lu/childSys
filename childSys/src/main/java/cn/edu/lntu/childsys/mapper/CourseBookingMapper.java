package cn.edu.lntu.childsys.mapper;

import cn.edu.lntu.childsys.entity.CourseBooking;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 课程预约Mapper接口
 */
@Mapper
public interface CourseBookingMapper extends BaseMapper<CourseBooking> {
    
    /**
     * 查询排课的所有预约
     */
    @Select("SELECT * FROM course_booking WHERE schedule_id = #{scheduleId} AND deleted = 0")
    List<CourseBooking> selectByScheduleId(@Param("scheduleId") Long scheduleId);
    
    /**
     * 查询会员的所有预约
     */
    @Select("SELECT * FROM course_booking WHERE member_id = #{memberId} AND deleted = 0 ORDER BY create_time DESC")
    List<CourseBooking> selectByMemberId(@Param("memberId") Long memberId);
    
    /**
     * 统计排课的有效预约数
     */
    @Select("SELECT COUNT(*) FROM course_booking WHERE schedule_id = #{scheduleId} AND status = 1 AND deleted = 0")
    Integer countValidBookings(@Param("scheduleId") Long scheduleId);
    
    /**
     * 获取最大候补序号
     */
    @Select("SELECT COALESCE(MAX(waitlist_order), 0) FROM course_booking WHERE schedule_id = #{scheduleId} AND is_waitlist = 1 AND deleted = 0")
    Integer getMaxWaitlistOrder(@Param("scheduleId") Long scheduleId);
    
    /**
     * 统计指定日期的预约数
     */
    @Select("SELECT COUNT(*) FROM course_booking b INNER JOIN course_schedule s ON b.schedule_id = s.id WHERE s.class_date = #{date} AND b.deleted = 0")
    Long countByDate(@Param("date") String date);
    
    /**
     * 按时段统计预约数量
     */
    @Select("SELECT " +
            "CASE " +
            "  WHEN strftime('%H', s.start_time) >= '08' AND strftime('%H', s.start_time) < '10' THEN '08:00-10:00' " +
            "  WHEN strftime('%H', s.start_time) >= '10' AND strftime('%H', s.start_time) < '12' THEN '10:00-12:00' " +
            "  WHEN strftime('%H', s.start_time) >= '14' AND strftime('%H', s.start_time) < '16' THEN '14:00-16:00' " +
            "  WHEN strftime('%H', s.start_time) >= '16' AND strftime('%H', s.start_time) < '18' THEN '16:00-18:00' " +
            "  WHEN strftime('%H', s.start_time) >= '18' AND strftime('%H', s.start_time) < '20' THEN '18:00-20:00' " +
            "  ELSE '其他时段' " +
            "END as timeSlot, " +
            "COUNT(b.id) as bookingCount " +
            "FROM course_booking b " +
            "INNER JOIN course_schedule s ON b.schedule_id = s.id " +
            "WHERE b.deleted = 0 AND s.deleted = 0 " +
            "GROUP BY timeSlot " +
            "ORDER BY timeSlot")
    List<Map<String, Object>> selectBookingTimeDistribution();
}
