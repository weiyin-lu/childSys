package cn.edu.lntu.childsys.service.impl;

import cn.edu.lntu.childsys.common.PageResult;
import cn.edu.lntu.childsys.dto.CourseDTO;
import cn.edu.lntu.childsys.dto.CourseQueryDTO;
import cn.edu.lntu.childsys.entity.Course;
import cn.edu.lntu.childsys.entity.CourseCategory;
import cn.edu.lntu.childsys.mapper.CourseCategoryMapper;
import cn.edu.lntu.childsys.mapper.CourseMapper;
import cn.edu.lntu.childsys.service.CourseService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 课程服务实现类
 */
@Service
public class CourseServiceImpl extends ServiceImpl<CourseMapper, Course> implements CourseService {

    @Autowired
    private CourseCategoryMapper categoryMapper;

    @Override
    public CourseDTO add(CourseDTO dto) {
        Course entity = new Course();
        BeanUtils.copyProperties(dto, entity);
        entity.setStatus(1);
        baseMapper.insert(entity);
        return getDetail(entity.getId());
    }

    @Override
    public CourseDTO update(CourseDTO dto) {
        Course entity = baseMapper.selectById(dto.getId());
        if (entity == null) {
            throw new RuntimeException("课程不存在");
        }
        BeanUtils.copyProperties(dto, entity, "id", "createTime");
        baseMapper.updateById(entity);
        return getDetail(entity.getId());
    }

    @Override
    public CourseDTO getDetail(Long id) {
        Course entity = baseMapper.selectById(id);
        if (entity == null) {
            return null;
        }
        CourseDTO dto = new CourseDTO();
        BeanUtils.copyProperties(entity, dto);
        
        // 查询分类名称
        CourseCategory category = categoryMapper.selectById(entity.getCategoryId());
        if (category != null) {
            dto.setCategoryName(category.getName());
        }
        
        return dto;
    }

    @Override
    public PageResult<CourseDTO> pageQuery(CourseQueryDTO queryDTO) {
        Page<Course> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(queryDTO.getName())) {
            wrapper.like(Course::getName, queryDTO.getName());
        }
        
        if (queryDTO.getCategoryId() != null) {
            wrapper.eq(Course::getCategoryId, queryDTO.getCategoryId());
        }
        
        if (queryDTO.getStatus() != null) {
            wrapper.eq(Course::getStatus, queryDTO.getStatus());
        }
        
        if (queryDTO.getMinAge() != null) {
            wrapper.ge(Course::getMinAge, queryDTO.getMinAge());
        }
        
        if (queryDTO.getMaxAge() != null) {
            wrapper.le(Course::getMaxAge, queryDTO.getMaxAge());
        }
        
        wrapper.orderByDesc(Course::getCreateTime);
        
        baseMapper.selectPage(page, wrapper);
        
        List<CourseDTO> records = page.getRecords().stream().map(this::convertToDTO).collect(Collectors.toList());
        
        return new PageResult<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
    }

    @Override
    public List<CourseDTO> listEnabled() {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Course::getStatus, 1);
        wrapper.orderByDesc(Course::getCreateTime);
        
        List<Course> list = baseMapper.selectList(wrapper);
        return list.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    public void delete(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        Course entity = baseMapper.selectById(id);
        if (entity == null) {
            throw new RuntimeException("课程不存在");
        }
        entity.setStatus(status);
        baseMapper.updateById(entity);
    }
    
    private CourseDTO convertToDTO(Course entity) {
        CourseDTO dto = new CourseDTO();
        BeanUtils.copyProperties(entity, dto);
        
        CourseCategory category = categoryMapper.selectById(entity.getCategoryId());
        if (category != null) {
            dto.setCategoryName(category.getName());
        }
        
        return dto;
    }
}
