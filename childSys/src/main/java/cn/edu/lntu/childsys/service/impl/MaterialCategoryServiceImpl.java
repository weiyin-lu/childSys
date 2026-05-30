package cn.edu.lntu.childsys.service.impl;

import cn.edu.lntu.childsys.dto.MaterialCategoryDTO;
import cn.edu.lntu.childsys.entity.MaterialCategory;
import cn.edu.lntu.childsys.mapper.MaterialCategoryMapper;
import cn.edu.lntu.childsys.service.MaterialCategoryService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MaterialCategoryServiceImpl extends ServiceImpl<MaterialCategoryMapper, MaterialCategory> implements MaterialCategoryService {

    @Override
    public MaterialCategoryDTO add(MaterialCategoryDTO dto) {
        MaterialCategory entity = new MaterialCategory();
        BeanUtils.copyProperties(dto, entity);
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        baseMapper.insert(entity);
        return getDetail(entity.getId());
    }

    @Override
    public MaterialCategoryDTO update(MaterialCategoryDTO dto) {
        MaterialCategory entity = baseMapper.selectById(dto.getId());
        if (entity == null) {
            throw new RuntimeException("分类不存在");
        }
        BeanUtils.copyProperties(dto, entity, "id");
        baseMapper.updateById(entity);
        return getDetail(entity.getId());
    }

    @Override
    public MaterialCategoryDTO getDetail(Long id) {
        MaterialCategory entity = baseMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        MaterialCategoryDTO dto = new MaterialCategoryDTO();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    @Override
    public List<MaterialCategoryDTO> listAll() {
        LambdaQueryWrapper<MaterialCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(MaterialCategory::getSort);
        return baseMapper.selectList(wrapper).stream().map(entity -> {
            MaterialCategoryDTO dto = new MaterialCategoryDTO();
            BeanUtils.copyProperties(entity, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public void delete(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public List<MaterialCategoryDTO> listEnabled() {
        LambdaQueryWrapper<MaterialCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MaterialCategory::getStatus, 1)
               .orderByAsc(MaterialCategory::getSort);
        return baseMapper.selectList(wrapper).stream().map(entity -> {
            MaterialCategoryDTO dto = new MaterialCategoryDTO();
            BeanUtils.copyProperties(entity, dto);
            return dto;
        }).collect(Collectors.toList());
    }
}
