package cn.edu.lntu.childsys.mapper;

import cn.edu.lntu.childsys.entity.MaterialRepair;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 物资维修/报废记录Mapper接口
 */
@Mapper
public interface MaterialRepairMapper extends BaseMapper<MaterialRepair> {
    
    /**
     * 查询物资的维修记录
     */
    @Select("SELECT * FROM material_repair WHERE material_id = #{materialId} AND deleted = 0 ORDER BY create_time DESC")
    List<MaterialRepair> selectByMaterialId(@Param("materialId") Long materialId);
    
    /**
     * 查询待审批的记录
     */
    @Select("SELECT * FROM material_repair WHERE status = 0 AND deleted = 0 ORDER BY create_time DESC")
    List<MaterialRepair> selectPending();
    
    /**
     * 统计待处理维修申请数
     */
    @Select("SELECT COUNT(*) FROM material_repair WHERE status = 0 AND deleted = 0")
    Long countPending();
}
