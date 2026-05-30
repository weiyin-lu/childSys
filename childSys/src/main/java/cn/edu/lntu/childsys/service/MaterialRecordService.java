package cn.edu.lntu.childsys.service;

import cn.edu.lntu.childsys.dto.MaterialRecordDTO;
import cn.edu.lntu.childsys.entity.MaterialRecord;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 物资出入库记录服务接口
 */
public interface MaterialRecordService extends IService<MaterialRecord> {

    void stockIn(MaterialRecordDTO dto);

    void stockOut(MaterialRecordDTO dto);

    List<MaterialRecordDTO> listByMaterialId(Long materialId);

    /**
     * 器材归还
     */
    void returnMaterial(Long recordId, Integer returnStatus, String returnRemark);

    /**
     * 查询待归还记录
     */
    List<MaterialRecordDTO> listPendingReturn();
}
