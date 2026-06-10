package cn.edu.lntu.childsys.service.impl;

import cn.edu.lntu.childsys.common.PageResult;
import cn.edu.lntu.childsys.dto.MaterialDTO;
import cn.edu.lntu.childsys.entity.Material;
import cn.edu.lntu.childsys.entity.MaterialCategory;
import cn.edu.lntu.childsys.entity.Supplier;
import cn.edu.lntu.childsys.mapper.MaterialCategoryMapper;
import cn.edu.lntu.childsys.mapper.MaterialMapper;
import cn.edu.lntu.childsys.mapper.SupplierMapper;
import cn.edu.lntu.childsys.service.MaterialService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MaterialServiceImpl extends ServiceImpl<MaterialMapper, Material> implements MaterialService {

    @Autowired
    private MaterialCategoryMapper categoryMapper;
    
    @Autowired
    private SupplierMapper supplierMapper;

    @Override
    public MaterialDTO add(MaterialDTO dto) {
        Material entity = new Material();
        BeanUtils.copyProperties(dto, entity);
        entity.setMaterialNo(baseMapper.generateMaterialNo());
        entity.setStock(0);
        entity.setStatus(1);
        baseMapper.insert(entity);
        return getDetail(entity.getId());
    }

    @Override
    public MaterialDTO update(MaterialDTO dto) {
        Material entity = baseMapper.selectById(dto.getId());
        if (entity == null) {
            throw new RuntimeException("物资不存在");
        }
        BeanUtils.copyProperties(dto, entity, "id", "materialNo", "createTime");
        baseMapper.updateById(entity);
        return getDetail(entity.getId());
    }

    @Override
    public MaterialDTO getDetail(Long id) {
        Material entity = baseMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        return convertToDTO(entity);
    }

    @Override
    public List<MaterialDTO> listAll() {
        List<Material> list = baseMapper.selectList(null);
        return list.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    public PageResult<MaterialDTO> pageQuery(String name, Long categoryId, Integer status, Long current, Long size) {
        Page<Material> page = new Page<>(current, size);
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(name)) {
            wrapper.like(Material::getName, name);
        }
        if (categoryId != null) {
            wrapper.eq(Material::getCategoryId, categoryId);
        }
        if (status != null) {
            wrapper.eq(Material::getStatus, status);
        }
        wrapper.orderByDesc(Material::getCreateTime);
        
        baseMapper.selectPage(page, wrapper);
        
        List<MaterialDTO> records = page.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return new PageResult<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
    }

    @Override
    public List<MaterialDTO> listWarningStock() {
        List<Material> list = baseMapper.selectWarningStock();
        return list.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    public void delete(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        Material entity = baseMapper.selectById(id);
        if (entity == null) {
            throw new RuntimeException("物资不存在");
        }
        entity.setStatus(status);
        baseMapper.updateById(entity);
    }
    
    private MaterialDTO convertToDTO(Material entity) {
        MaterialDTO dto = new MaterialDTO();
        BeanUtils.copyProperties(entity, dto);
        
        MaterialCategory category = categoryMapper.selectById(entity.getCategoryId());
        if (category != null) {
            dto.setCategoryName(category.getName());
        }
        
        if (entity.getSupplierId() != null) {
            Supplier supplier = supplierMapper.selectById(entity.getSupplierId());
            if (supplier != null) {
                dto.setSupplierName(supplier.getName());
            }
        }
        
        return dto;
    }
}
