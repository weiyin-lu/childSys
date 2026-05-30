package cn.edu.lntu.childsys.service.impl;

import cn.edu.lntu.childsys.dto.CourseMaterialDTO;
import cn.edu.lntu.childsys.entity.Course;
import cn.edu.lntu.childsys.entity.CourseMaterial;
import cn.edu.lntu.childsys.entity.Material;
import cn.edu.lntu.childsys.mapper.CourseMapper;
import cn.edu.lntu.childsys.mapper.CourseMaterialMapper;
import cn.edu.lntu.childsys.mapper.MaterialMapper;
import cn.edu.lntu.childsys.service.CourseMaterialService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseMaterialServiceImpl extends ServiceImpl<CourseMaterialMapper, CourseMaterial> implements CourseMaterialService {

    @Autowired
    private CourseMapper courseMapper;
    
    @Autowired
    private MaterialMapper materialMapper;

    @Override
    public CourseMaterialDTO add(CourseMaterialDTO dto) {
        CourseMaterial entity = new CourseMaterial();
        BeanUtils.copyProperties(dto, entity);
        baseMapper.insert(entity);
        return convertToDTO(entity);
    }

    @Override
    public void delete(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public List<CourseMaterialDTO> listByCourseId(Long courseId) {
        List<CourseMaterial> list = baseMapper.selectByCourseId(courseId);
        return list.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    public List<CourseMaterialDTO> listByMaterialId(Long materialId) {
        List<CourseMaterial> list = baseMapper.selectByMaterialId(materialId);
        return list.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
    
    private CourseMaterialDTO convertToDTO(CourseMaterial entity) {
        CourseMaterialDTO dto = new CourseMaterialDTO();
        BeanUtils.copyProperties(entity, dto);
        
        Course course = courseMapper.selectById(entity.getCourseId());
        if (course != null) {
            dto.setCourseName(course.getName());
        }
        
        Material material = materialMapper.selectById(entity.getMaterialId());
        if (material != null) {
            dto.setMaterialName(material.getName());
            dto.setMaterialSpecification(material.getSpecification());
        }
        
        return dto;
    }
}
