package cn.edu.lntu.childsys.service.impl;

import cn.edu.lntu.childsys.dto.MaterialRecordDTO;
import cn.edu.lntu.childsys.entity.Material;
import cn.edu.lntu.childsys.entity.MaterialRecord;
import cn.edu.lntu.childsys.mapper.MaterialMapper;
import cn.edu.lntu.childsys.mapper.MaterialRecordMapper;
import cn.edu.lntu.childsys.service.MaterialRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MaterialRecordServiceImpl extends ServiceImpl<MaterialRecordMapper, MaterialRecord> implements MaterialRecordService {

    @Autowired
    private MaterialMapper materialMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void stockIn(MaterialRecordDTO dto) {
        Material material = materialMapper.selectById(dto.getMaterialId());
        if (material == null) {
            throw new RuntimeException("物资不存在");
        }
        
        // 保存入库记录
        MaterialRecord record = new MaterialRecord();
        BeanUtils.copyProperties(dto, record);
        record.setRecordType(1);
        if (dto.getPrice() != null && dto.getQuantity() != null) {
            record.setTotalAmount(dto.getPrice().multiply(new BigDecimal(dto.getQuantity())));
        }
        baseMapper.insert(record);
        
        // 更新库存
        materialMapper.updateStock(dto.getMaterialId(), dto.getQuantity());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void stockOut(MaterialRecordDTO dto) {
        Material material = materialMapper.selectById(dto.getMaterialId());
        if (material == null) {
            throw new RuntimeException("物资不存在");
        }
        
        if (material.getStock() < dto.getQuantity()) {
            throw new RuntimeException("库存不足，当前库存：" + material.getStock());
        }
        
        // 保存出库记录
        MaterialRecord record = new MaterialRecord();
        BeanUtils.copyProperties(dto, record);
        record.setRecordType(2);
        baseMapper.insert(record);
        
        // 更新库存
        materialMapper.updateStock(dto.getMaterialId(), -dto.getQuantity());
    }

    @Override
    public List<MaterialRecordDTO> listByMaterialId(Long materialId) {
        List<MaterialRecord> list = baseMapper.selectByMaterialId(materialId);
        return list.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnMaterial(Long recordId, Integer returnStatus, String returnRemark) {
        MaterialRecord record = baseMapper.selectById(recordId);
        if (record == null) {
            throw new RuntimeException("记录不存在");
        }
        
        if (record.getNeedReturn() == null || record.getNeedReturn() != 1) {
            throw new RuntimeException("该记录无需归还");
        }
        
        if (record.getReturnStatus() != null && record.getReturnStatus() != 0) {
            throw new RuntimeException("该器材已归还");
        }
        
        record.setReturnStatus(returnStatus);
        record.setReturnRemark(returnRemark);
        record.setReturnTime(java.time.LocalDateTime.now());
        baseMapper.updateById(record);
        
        // 如果归还损坏，记录损耗出库
        if (returnStatus == 2) {
            Material material = materialMapper.selectById(record.getMaterialId());
            if (material != null && material.getStock() > 0) {
                materialMapper.updateStock(record.getMaterialId(), -record.getQuantity());
            }
        }
    }

    @Override
    public List<MaterialRecordDTO> listPendingReturn() {
        List<MaterialRecord> list = baseMapper.selectPendingReturn();
        return list.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
    
    private MaterialRecordDTO convertToDTO(MaterialRecord record) {
        MaterialRecordDTO dto = new MaterialRecordDTO();
        BeanUtils.copyProperties(record, dto);
        
        Material material = materialMapper.selectById(record.getMaterialId());
        if (material != null) {
            dto.setMaterialName(material.getName());
        }
        
        // 设置归还状态文本
        if (record.getReturnStatus() != null) {
            dto.setReturnStatusText(cn.edu.lntu.childsys.common.DictConstant.ReturnStatus.getText(record.getReturnStatus()));
        }
        
        if (record.getReturnTime() != null) {
            dto.setReturnTime(record.getReturnTime().toString());
        }
        
        return dto;
    }
}
