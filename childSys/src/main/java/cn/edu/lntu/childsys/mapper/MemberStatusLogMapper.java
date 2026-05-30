package cn.edu.lntu.childsys.mapper;

import cn.edu.lntu.childsys.entity.MemberStatusLog;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 会员状态变更记录Mapper接口
 */
@Mapper
public interface MemberStatusLogMapper extends BaseMapper<MemberStatusLog> {
    
    /**
     * 查询会员的状态变更记录
     */
    @Select("SELECT * FROM member_status_log WHERE member_id = #{memberId} AND deleted = 0 ORDER BY create_time DESC")
    List<MemberStatusLog> selectByMemberId(@Param("memberId") Long memberId);
}
