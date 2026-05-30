package cn.edu.lntu.childsys.service;

import cn.edu.lntu.childsys.dto.CourseMaterialDTO;
import cn.edu.lntu.childsys.entity.CourseMaterial;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 课程物资关联服务接口
 */
public interface CourseMaterialService extends IService<CourseMaterial> {
    
    CourseMaterialDTO add(CourseMaterialDTO dto);
    
    void delete(Long id);
    
    List<CourseMaterialDTO> listByCourseId(Long courseId);
    
    List<CourseMaterialDTO> listByMaterialId(Long materialId);
}
