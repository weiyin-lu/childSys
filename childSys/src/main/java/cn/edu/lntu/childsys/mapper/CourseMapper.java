package cn.edu.lntu.childsys.mapper;

import cn.edu.lntu.childsys.entity.Course;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 课程Mapper接口
 */
@Mapper
public interface CourseMapper extends BaseMapper<Course> {
    
    /**
     * 根据分类查询课程
     */
    @Select("SELECT * FROM course WHERE category_id = #{categoryId} AND deleted = 0")
    List<Course> selectByCategoryId(@Param("categoryId") Long categoryId);
    
    /**
     * 统计课程预约数（通过排课关联）
     */
    @Select("SELECT c.id as courseId, c.name as courseName, COUNT(b.id) as bookingCount " +
            "FROM course c " +
            "LEFT JOIN course_schedule s ON c.id = s.course_id AND s.deleted = 0 " +
            "LEFT JOIN course_booking b ON s.id = b.schedule_id AND b.deleted = 0 " +
            "WHERE c.deleted = 0 " +
            "GROUP BY c.id, c.name " +
            "ORDER BY bookingCount DESC " +
            "LIMIT 10")
    List<Map<String, Object>> selectCourseBookingStats();
    
    /**
     * 统计课程签到数
     */
    @Select("SELECT c.id as courseId, COUNT(b.id) as checkInCount " +
            "FROM course c " +
            "LEFT JOIN course_schedule s ON c.id = s.course_id AND s.deleted = 0 " +
            "LEFT JOIN course_booking b ON s.id = b.schedule_id AND b.status = 2 AND b.deleted = 0 " +
            "WHERE c.deleted = 0 " +
            "GROUP BY c.id")
    List<Map<String, Object>> selectCourseCheckInStats();
}
