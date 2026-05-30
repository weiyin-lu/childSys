package cn.edu.lntu.childsys.mapper;

import cn.edu.lntu.childsys.entity.MaterialRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 物资出入库记录Mapper接口
 */
@Mapper
public interface MaterialRecordMapper extends BaseMapper<MaterialRecord> {

    /**
     * 查询物资的出入库记录
     */
    @Select("SELECT * FROM material_record WHERE material_id = #{materialId} AND deleted = 0 ORDER BY create_time DESC")
    List<MaterialRecord> selectByMaterialId(@Param("materialId") Long materialId);

    /**
     * 查询待归还记录
     */
    @Select("SELECT * FROM material_record WHERE need_return = 1 AND return_status = 0 AND deleted = 0 ORDER BY create_time DESC")
    List<MaterialRecord> selectPendingReturn();
}
