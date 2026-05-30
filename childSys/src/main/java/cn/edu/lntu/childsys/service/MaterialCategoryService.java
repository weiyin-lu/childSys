package cn.edu.lntu.childsys.service;

import cn.edu.lntu.childsys.dto.MaterialCategoryDTO;
import cn.edu.lntu.childsys.entity.MaterialCategory;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 物资分类服务接口
 */
public interface MaterialCategoryService extends IService<MaterialCategory> {
    
    MaterialCategoryDTO add(MaterialCategoryDTO dto);
    
    MaterialCategoryDTO update(MaterialCategoryDTO dto);
    
    MaterialCategoryDTO getDetail(Long id);
    
    List<MaterialCategoryDTO> listAll();
    
    List<MaterialCategoryDTO> listEnabled();
    
    void delete(Long id);
}
