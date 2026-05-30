package cn.edu.lntu.childsys.mapper;

import cn.edu.lntu.childsys.entity.Parent;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 家长Mapper接口
 */
@Mapper
public interface ParentMapper extends BaseMapper<Parent> {
    
    /**
     * 根据会员ID查询家长列表
     */
    @Select("SELECT * FROM parent WHERE member_id = #{memberId} AND deleted = 0")
    List<Parent> selectByMemberId(@Param("memberId") Long memberId);
    
    /**
     * 查询紧急联系人
     */
    @Select("SELECT * FROM parent WHERE member_id = #{memberId} AND is_emergency = 1 AND deleted = 0 LIMIT 1")
    Parent selectEmergencyContact(@Param("memberId") Long memberId);
}
