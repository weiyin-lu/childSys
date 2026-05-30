package cn.edu.lntu.childsys.service;

import cn.edu.lntu.childsys.common.PageResult;
import cn.edu.lntu.childsys.dto.SupplierDTO;
import cn.edu.lntu.childsys.entity.Supplier;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 供应商服务接口
 */
public interface SupplierService extends IService<Supplier> {
    
    SupplierDTO add(SupplierDTO dto);
    
    SupplierDTO update(SupplierDTO dto);
    
    SupplierDTO getDetail(Long id);
    
    PageResult<SupplierDTO> pageQuery(String name, Integer status, Long current, Long size);
    
    List<SupplierDTO> listAll();
    
    List<SupplierDTO> listEnabled();
    
    void delete(Long id);
    
    void changeStatus(Long id, Integer status);
}
