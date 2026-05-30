package cn.edu.lntu.childsys.mapper;

import cn.edu.lntu.childsys.entity.MaterialCategory;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 物资分类Mapper接口
 */
@Mapper
public interface MaterialCategoryMapper extends BaseMapper<MaterialCategory> {
    
    /**
     * 查询所有分类用于统计
     */
    @Select("SELECT id, name FROM material_category WHERE deleted = 0 ORDER BY sort")
    List<Map<String, Object>> selectAllForStats();
}
