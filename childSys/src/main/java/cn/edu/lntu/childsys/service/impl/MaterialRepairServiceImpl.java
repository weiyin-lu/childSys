package cn.edu.lntu.childsys.service.impl;

import cn.edu.lntu.childsys.dto.MaterialRepairDTO;
import cn.edu.lntu.childsys.entity.Material;
import cn.edu.lntu.childsys.entity.MaterialRepair;
import cn.edu.lntu.childsys.mapper.MaterialMapper;
import cn.edu.lntu.childsys.mapper.MaterialRepairMapper;
import cn.edu.lntu.childsys.service.MaterialRepairService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MaterialRepairServiceImpl extends ServiceImpl<MaterialRepairMapper, MaterialRepair> implements MaterialRepairService {

    @Autowired
    private MaterialMapper materialMapper;

    @Override
    public MaterialRepairDTO apply(MaterialRepairDTO dto) {
        Material material = materialMapper.selectById(dto.getMaterialId());
        if (material == null) {
            throw new RuntimeException("物资不存在");
        }
        
        MaterialRepair entity = new MaterialRepair();
        BeanUtils.copyProperties(dto, entity);
        entity.setStatus(0);
        baseMapper.insert(entity);
        
        return getDetail(entity.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id, Integer status, String approver, String remark) {
        MaterialRepair entity = baseMapper.selectById(id);
        if (entity == null) {
            throw new RuntimeException("记录不存在");
        }
        
        entity.setStatus(status);
        entity.setApprover(approver);
        entity.setApproveRemark(remark);
        baseMapper.updateById(entity);
        
        // 如果审批通过且是报废，减少库存
        if (status == 1 && entity.getType() == 2) {
            materialMapper.updateStock(entity.getMaterialId(), -1);
        }
    }

    @Override
    public void complete(Long id, BigDecimal cost, LocalDate repairDate) {
        MaterialRepair entity = baseMapper.selectById(id);
        if (entity == null) {
            throw new RuntimeException("记录不存在");
        }
        
        entity.setStatus(3);
        entity.setRepairCost(cost);
        entity.setRepairDate(repairDate);
        baseMapper.updateById(entity);
    }

    @Override
    public MaterialRepairDTO getDetail(Long id) {
        MaterialRepair entity = baseMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        return convertToDTO(entity);
    }

    @Override
    public List<MaterialRepairDTO> listByMaterialId(Long materialId) {
        List<MaterialRepair> list = baseMapper.selectByMaterialId(materialId);
        return list.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    public List<MaterialRepairDTO> listPending() {
        List<MaterialRepair> list = baseMapper.selectPending();
        return list.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
    
    private MaterialRepairDTO convertToDTO(MaterialRepair entity) {
        MaterialRepairDTO dto = new MaterialRepairDTO();
        BeanUtils.copyProperties(entity, dto);
        
        Material material = materialMapper.selectById(entity.getMaterialId());
        if (material != null) {
            dto.setMaterialName(material.getName());
        }
        
        return dto;
    }
}
