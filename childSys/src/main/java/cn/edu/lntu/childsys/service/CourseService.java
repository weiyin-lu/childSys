package cn.edu.lntu.childsys.service;

import cn.edu.lntu.childsys.common.PageResult;
import cn.edu.lntu.childsys.dto.CourseDTO;
import cn.edu.lntu.childsys.dto.CourseQueryDTO;
import cn.edu.lntu.childsys.entity.Course;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 课程服务接口
 */
public interface CourseService extends IService<Course> {
    
    /**
     * 新增课程
     */
    CourseDTO add(CourseDTO dto);
    
    /**
     * 更新课程
     */
    CourseDTO update(CourseDTO dto);
    
    /**
     * 获取课程详情
     */
    CourseDTO getDetail(Long id);
    
    /**
     * 分页查询课程
     */
    PageResult<CourseDTO> pageQuery(CourseQueryDTO queryDTO);
    
    /**
     * 查询所有启用课程
     */
    List<CourseDTO> listEnabled();
    
    /**
     * 删除课程
     */
    void delete(Long id);
    
    /**
     * 启用/停用课程
     */
    void changeStatus(Long id, Integer status);
}
