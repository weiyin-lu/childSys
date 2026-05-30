package cn.edu.lntu.childsys.service;

import cn.edu.lntu.childsys.dto.CourseScheduleDTO;
import cn.edu.lntu.childsys.dto.ScheduleQueryDTO;
import cn.edu.lntu.childsys.entity.CourseSchedule;
import com.baomidou.mybatisplus.extension.service.IService;

import java.time.LocalDate;
import java.util.List;

/**
 * 课程排课服务接口
 */
public interface CourseScheduleService extends IService<CourseSchedule> {
    
    /**
     * 新增排课
     */
    CourseScheduleDTO add(CourseScheduleDTO dto);
    
    /**
     * 更新排课
     */
    CourseScheduleDTO update(CourseScheduleDTO dto);
    
    /**
     * 获取排课详情
     */
    CourseScheduleDTO getDetail(Long id);
    
    /**
     * 查询日期范围内的排课（日历视图）
     */
    List<CourseScheduleDTO> listByDateRange(LocalDate startDate, LocalDate endDate);
    
    /**
     * 查询课程的所有排课
     */
    List<CourseScheduleDTO> listByCourseId(Long courseId);
    
    /**
     * 删除排课
     */
    void delete(Long id);
    
    /**
     * 取消排课
     */
    void cancel(Long id);
    
    /**
     * 复制上周课表
     */
    int copyLastWeekSchedule(LocalDate targetWeekStart);
}
