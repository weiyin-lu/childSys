package cn.edu.lntu.childsys.service;

import cn.edu.lntu.childsys.common.PageResult;
import cn.edu.lntu.childsys.dto.MemberDTO;
import cn.edu.lntu.childsys.dto.MemberQueryDTO;
import cn.edu.lntu.childsys.dto.MemberStatusLogDTO;
import cn.edu.lntu.childsys.entity.Member;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 会员服务接口
 */
public interface MemberService extends IService<Member> {
    
    /**
     * 新增会员（含家长信息）
     */
    MemberDTO addMember(MemberDTO memberDTO);
    
    /**
     * 更新会员信息
     */
    MemberDTO updateMember(MemberDTO memberDTO);
    
    /**
     * 获取会员详情（含家长信息）
     */
    MemberDTO getMemberDetail(Long id);
    
    /**
     * 分页查询会员列表
     */
    PageResult<MemberDTO> pageQuery(MemberQueryDTO queryDTO);
    
    /**
     * 删除会员
     */
    void deleteMember(Long id);
    
    /**
     * 变更会员状态
     */
    void changeStatus(Long id, Integer newStatus, String reason);
    
    /**
     * 获取课时不足的会员列表
     */
    List<MemberDTO> getLowHoursMembers(Integer threshold);
    
    /**
     * 获取会员状态变更记录
     */
    List<MemberStatusLogDTO> getStatusLogs(Long memberId);

    /**
     * 批量导入会员
     */
    int batchImport(List<MemberDTO> memberList);
}
