package cn.edu.lntu.childsys.mapper;

import cn.edu.lntu.childsys.entity.Material;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 物资档案Mapper接口
 */
@Mapper
public interface MaterialMapper extends BaseMapper<Material> {
    
    /**
     * 生成物资编号
     */
    @Select("SELECT 'MAT' || printf('%04d', COALESCE(MAX(CAST(substr(material_no, 5) AS INTEGER)), 0) + 1) FROM material")
    String generateMaterialNo();
    
    /**
     * 更新库存
     */
    @Update("UPDATE material SET stock = stock + #{delta} WHERE id = #{id}")
    int updateStock(@Param("id") Long id, @Param("delta") Integer delta);
    
    /**
     * 查询库存预警的物资
     */
    @Select("SELECT * FROM material WHERE stock <= warning_stock AND deleted = 0")
    List<Material> selectWarningStock();
    
    /**
     * 按分类统计物资数量
     */
    @Select("SELECT COUNT(*) FROM material WHERE category_id = #{categoryId} AND deleted = 0")
    Integer countByCategory(@Param("categoryId") Long categoryId);
    
    /**
     * 按分类统计预警物资数量
     */
    @Select("SELECT COUNT(*) FROM material WHERE category_id = #{categoryId} AND stock <= warning_stock AND deleted = 0")
    Integer countWarningByCategory(@Param("categoryId") Long categoryId);
}
