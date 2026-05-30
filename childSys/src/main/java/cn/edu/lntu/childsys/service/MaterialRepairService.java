package cn.edu.lntu.childsys.service;

import cn.edu.lntu.childsys.dto.MaterialRepairDTO;
import cn.edu.lntu.childsys.entity.MaterialRepair;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 物资维修/报废记录服务接口
 */
public interface MaterialRepairService extends IService<MaterialRepair> {
    
    MaterialRepairDTO apply(MaterialRepairDTO dto);
    
    void approve(Long id, Integer status, String approver, String remark);
    
    void complete(Long id, BigDecimal cost, LocalDate repairDate);
    
    MaterialRepairDTO getDetail(Long id);
    
    List<MaterialRepairDTO> listByMaterialId(Long materialId);
    
    List<MaterialRepairDTO> listPending();
}
