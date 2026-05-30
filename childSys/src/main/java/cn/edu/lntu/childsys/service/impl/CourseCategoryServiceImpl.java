package cn.edu.lntu.childsys.service.impl;

import cn.edu.lntu.childsys.dto.CourseCategoryDTO;
import cn.edu.lntu.childsys.entity.CourseCategory;
import cn.edu.lntu.childsys.mapper.CourseCategoryMapper;
import cn.edu.lntu.childsys.service.CourseCategoryService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 课程分类服务实现类
 */
@Service
public class CourseCategoryServiceImpl extends ServiceImpl<CourseCategoryMapper, CourseCategory> implements CourseCategoryService {

    @Override
    public CourseCategoryDTO add(CourseCategoryDTO dto) {
        CourseCategory entity = new CourseCategory();
        BeanUtils.copyProperties(dto, entity);
        baseMapper.insert(entity);
        return getDetail(entity.getId());
    }

    @Override
    public CourseCategoryDTO update(CourseCategoryDTO dto) {
        CourseCategory entity = baseMapper.selectById(dto.getId());
        if (entity == null) {
            throw new RuntimeException("分类不存在");
        }
        BeanUtils.copyProperties(dto, entity, "id");
        baseMapper.updateById(entity);
        return getDetail(entity.getId());
    }

    @Override
    public CourseCategoryDTO getDetail(Long id) {
        CourseCategory entity = baseMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        CourseCategoryDTO dto = new CourseCategoryDTO();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    @Override
    public List<CourseCategoryDTO> listAll() {
        LambdaQueryWrapper<CourseCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(CourseCategory::getSort);
        List<CourseCategory> list = baseMapper.selectList(wrapper);
        return list.stream().map(entity -> {
            CourseCategoryDTO dto = new CourseCategoryDTO();
            BeanUtils.copyProperties(entity, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public void delete(Long id) {
        baseMapper.deleteById(id);
    }
}
