package cn.edu.lntu.childsys.mapper;

import cn.edu.lntu.childsys.entity.CourseHour;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 课时记录Mapper接口
 */
@Mapper
public interface CourseHourMapper extends BaseMapper<CourseHour> {
    
    /**
     * 查询会员的课时记录
     */
    @Select("SELECT * FROM course_hour WHERE member_id = #{memberId} AND deleted = 0 ORDER BY create_time DESC")
    List<CourseHour> selectByMemberId(@Param("memberId") Long memberId);
    
    /**
     * 计算会员剩余课时
     */
    @Select("SELECT COALESCE(SUM(CASE WHEN record_type = 1 THEN hours WHEN record_type = 3 THEN hours ELSE -hours END), 0) FROM course_hour WHERE member_id = #{memberId} AND deleted = 0")
    Integer calculateRemainingHours(@Param("memberId") Long memberId);
    
    /**
     * 统计某月收入
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM course_hour WHERE record_type = 1 AND strftime('%Y', create_time) = printf('%04d', #{year}) AND strftime('%m', create_time) = printf('%02d', #{month}) AND deleted = 0")
    java.math.BigDecimal sumMonthIncome(@Param("year") int year, @Param("month") int month);
    
    /**
     * 按日期统计收入
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM course_hour WHERE record_type = 1 AND date(create_time) = date(#{date}) AND deleted = 0")
    BigDecimal sumIncomeByDate(@Param("date") LocalDate date);
    
    /**
     * 按类型统计收入
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM course_hour WHERE record_type = #{recordType} AND deleted = 0")
    BigDecimal sumIncomeByType(@Param("recordType") Integer recordType);
    
    /**
     * 统计各课程分类的课时消耗
     */
    @Select("SELECT cc.name as categoryName, COALESCE(SUM(ch.total_hours), 0) as consumedHours " +
            "FROM course_category cc " +
            "LEFT JOIN (" +
            "  SELECT c.category_id, SUM(ch.hours) as total_hours " +
            "  FROM course_hour ch " +
            "  INNER JOIN course_booking cb ON ch.booking_id = cb.id AND cb.deleted = 0 " +
            "  INNER JOIN course_schedule cs ON cb.schedule_id = cs.id AND cs.deleted = 0 " +
            "  INNER JOIN course c ON cs.course_id = c.id AND c.deleted = 0 " +
            "  WHERE ch.record_type = 2 AND ch.deleted = 0 " +
            "  GROUP BY c.category_id" +
            ") ch ON cc.id = ch.category_id " +
            "WHERE cc.deleted = 0 " +
            "GROUP BY cc.id, cc.name " +
            "ORDER BY consumedHours DESC")
    List<Map<String, Object>> selectHourConsumptionByCategory();
}
