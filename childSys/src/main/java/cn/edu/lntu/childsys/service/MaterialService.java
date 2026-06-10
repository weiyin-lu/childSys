package cn.edu.lntu.childsys.service;

import cn.edu.lntu.childsys.common.PageResult;
import cn.edu.lntu.childsys.dto.MaterialDTO;
import cn.edu.lntu.childsys.entity.Material;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 物资档案服务接口
 */
public interface MaterialService extends IService<Material> {
    
    MaterialDTO add(MaterialDTO dto);
    
    MaterialDTO update(MaterialDTO dto);
    
    MaterialDTO getDetail(Long id);
    
    List<MaterialDTO> listAll();

    PageResult<MaterialDTO> pageQuery(String name, Long categoryId, Integer status, Long current, Long size);

    List<MaterialDTO> listWarningStock();
    
    void delete(Long id);
    
    void changeStatus(Long id, Integer status);
}
