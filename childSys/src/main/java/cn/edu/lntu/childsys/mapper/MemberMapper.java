package cn.edu.lntu.childsys.mapper;

import cn.edu.lntu.childsys.entity.Member;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

/**
 * 会员Mapper接口
 */
@Mapper
public interface MemberMapper extends BaseMapper<Member> {
    
    /**
     * 生成会员编号
     */
    @Select("SELECT 'M' || strftime('%Y', 'now') || printf('%05d', COALESCE(MAX(CAST(substr(member_no, 6) AS INTEGER)), 0) + 1) FROM member WHERE member_no LIKE 'M' || strftime('%Y', 'now') || '%'")
    String generateMemberNo();
    
    /**
     * 根据家长手机号查询会员
     */
    @Select("SELECT m.* FROM member m INNER JOIN parent p ON m.id = p.member_id WHERE p.phone = #{phone} AND m.deleted = 0")
    List<Member> selectByParentPhone(@Param("phone") String phone);
    
    /**
     * 查询课时不足的会员
     */
    @Select("SELECT * FROM member WHERE remaining_hours <= #{threshold} AND deleted = 0 AND status = 2")
    List<Member> selectLowHoursMembers(@Param("threshold") Integer threshold);
    
    /**
     * 按状态统计会员数
     */
    @Select("SELECT COUNT(*) FROM member WHERE status = #{status} AND deleted = 0")
    Long countByStatus(@Param("status") Integer status);
    
    /**
     * 按日期统计新增会员数
     */
    @Select("SELECT COUNT(*) FROM member WHERE date(create_time) = date(#{date}) AND deleted = 0")
    Integer countNewMembersByDate(@Param("date") LocalDate date);
    
    /**
     * 按年龄段统计会员数
     */
    @Select("SELECT COUNT(*) FROM member WHERE (strftime('%Y', 'now') - strftime('%Y', birth_date)) BETWEEN #{minAge} AND #{maxAge} AND deleted = 0")
    Integer countByAgeRange(@Param("minAge") Integer minAge, @Param("maxAge") Integer maxAge);
}
