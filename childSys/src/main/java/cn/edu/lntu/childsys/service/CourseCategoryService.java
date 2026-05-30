package cn.edu.lntu.childsys.service;

import cn.edu.lntu.childsys.dto.CourseCategoryDTO;
import cn.edu.lntu.childsys.entity.CourseCategory;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 课程分类服务接口
 */
public interface CourseCategoryService extends IService<CourseCategory> {
    
    /**
     * 新增分类
     */
    CourseCategoryDTO add(CourseCategoryDTO dto);
    
    /**
     * 更新分类
     */
    CourseCategoryDTO update(CourseCategoryDTO dto);
    
    /**
     * 获取分类详情
     */
    CourseCategoryDTO getDetail(Long id);
    
    /**
     * 查询所有分类
     */
    List<CourseCategoryDTO> listAll();
    
    /**
     * 删除分类
     */
    void delete(Long id);
}
