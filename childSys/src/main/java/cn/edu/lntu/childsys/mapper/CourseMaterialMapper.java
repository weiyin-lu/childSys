package cn.edu.lntu.childsys.mapper;

import cn.edu.lntu.childsys.entity.CourseMaterial;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 课程物资关联Mapper接口
 */
@Mapper
public interface CourseMaterialMapper extends BaseMapper<CourseMaterial> {
    
    /**
     * 查询课程的物资清单
     */
    @Select("SELECT * FROM course_material WHERE course_id = #{courseId} AND deleted = 0")
    List<CourseMaterial> selectByCourseId(@Param("courseId") Long courseId);
    
    /**
     * 查询物资被哪些课程使用
     */
    @Select("SELECT * FROM course_material WHERE material_id = #{materialId} AND deleted = 0")
    List<CourseMaterial> selectByMaterialId(@Param("materialId") Long materialId);
}
