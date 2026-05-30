package cn.edu.lntu.childsys.service.impl;

import cn.edu.lntu.childsys.common.PageResult;
import cn.edu.lntu.childsys.dto.SupplierDTO;
import cn.edu.lntu.childsys.entity.Supplier;
import cn.edu.lntu.childsys.mapper.SupplierMapper;
import cn.edu.lntu.childsys.service.SupplierService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SupplierServiceImpl extends ServiceImpl<SupplierMapper, Supplier> implements SupplierService {

    @Override
    public SupplierDTO add(SupplierDTO dto) {
        Supplier entity = new Supplier();
        BeanUtils.copyProperties(dto, entity);
        entity.setStatus(1);
        baseMapper.insert(entity);
        return getDetail(entity.getId());
    }

    @Override
    public SupplierDTO update(SupplierDTO dto) {
        Supplier entity = baseMapper.selectById(dto.getId());
        if (entity == null) {
            throw new RuntimeException("供应商不存在");
        }
        BeanUtils.copyProperties(dto, entity, "id", "createTime");
        baseMapper.updateById(entity);
        return getDetail(entity.getId());
    }

    @Override
    public SupplierDTO getDetail(Long id) {
        Supplier entity = baseMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        SupplierDTO dto = new SupplierDTO();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    @Override
    public PageResult<SupplierDTO> pageQuery(String name, Integer status, Long current, Long size) {
        Page<Supplier> page = new Page<>(current, size);
        LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(name)) {
            wrapper.like(Supplier::getName, name);
        }
        if (status != null) {
            wrapper.eq(Supplier::getStatus, status);
        }
        wrapper.orderByDesc(Supplier::getCreateTime);
        
        baseMapper.selectPage(page, wrapper);
        
        List<SupplierDTO> records = page.getRecords().stream().map(entity -> {
            SupplierDTO dto = new SupplierDTO();
            BeanUtils.copyProperties(entity, dto);
            return dto;
        }).collect(Collectors.toList());
        
        return new PageResult<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
    }

    @Override
    public List<SupplierDTO> listAll() {
        LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Supplier::getCreateTime);
        return baseMapper.selectList(wrapper).stream().map(entity -> {
            SupplierDTO dto = new SupplierDTO();
            BeanUtils.copyProperties(entity, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public List<SupplierDTO> listEnabled() {
        LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Supplier::getStatus, 1);
        wrapper.orderByDesc(Supplier::getCreateTime);
        
        return baseMapper.selectList(wrapper).stream().map(entity -> {
            SupplierDTO dto = new SupplierDTO();
            BeanUtils.copyProperties(entity, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public void delete(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        Supplier entity = baseMapper.selectById(id);
        if (entity == null) {
            throw new RuntimeException("供应商不存在");
        }
        entity.setStatus(status);
        baseMapper.updateById(entity);
    }
}
