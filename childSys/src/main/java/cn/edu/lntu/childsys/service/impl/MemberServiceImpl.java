package cn.edu.lntu.childsys.service.impl;

import cn.edu.lntu.childsys.common.PageResult;
import cn.edu.lntu.childsys.dto.MemberDTO;
import cn.edu.lntu.childsys.dto.MemberQueryDTO;
import cn.edu.lntu.childsys.dto.MemberStatusLogDTO;
import cn.edu.lntu.childsys.dto.ParentDTO;
import cn.edu.lntu.childsys.entity.Member;
import cn.edu.lntu.childsys.entity.MemberStatusLog;
import cn.edu.lntu.childsys.entity.Parent;
import cn.edu.lntu.childsys.mapper.MemberMapper;
import cn.edu.lntu.childsys.mapper.MemberStatusLogMapper;
import cn.edu.lntu.childsys.mapper.ParentMapper;
import cn.edu.lntu.childsys.mapper.UserMapper;
import cn.edu.lntu.childsys.service.MemberService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 会员服务实现类
 */
@Service
@Slf4j
public class MemberServiceImpl extends ServiceImpl<MemberMapper, Member> implements MemberService {

    @Autowired
    private ParentMapper parentMapper;
    
    @Autowired
    private MemberStatusLogMapper statusLogMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberDTO addMember(MemberDTO memberDTO) {
        // 生成会员编号
        String memberNo = baseMapper.generateMemberNo();
        
        // 保存会员信息
        Member member = new Member();
        BeanUtils.copyProperties(memberDTO, member);
        member.setMemberNo(memberNo);
        member.setRemainingHours(0);
        member.setStatus(memberDTO.getStatus() != null ? memberDTO.getStatus() : 0);
        baseMapper.insert(member);
        
        // 保存家长信息
        if (memberDTO.getParents() != null && !memberDTO.getParents().isEmpty()) {
            for (ParentDTO parentDTO : memberDTO.getParents()) {
                Parent parent = new Parent();
                BeanUtils.copyProperties(parentDTO, parent);
                parent.setMemberId(member.getId());
                parentMapper.insert(parent);
            }
        }
        
        return getMemberDetail(member.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberDTO updateMember(MemberDTO memberDTO) {
        Member member = baseMapper.selectById(memberDTO.getId());
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }
        
        BeanUtils.copyProperties(memberDTO, member, "id", "memberNo", "createTime", "remainingHours");
        baseMapper.updateById(member);
        
        // 更新家长信息（先删除再插入）
        if (memberDTO.getParents() != null) {
            parentMapper.delete(new LambdaQueryWrapper<Parent>().eq(Parent::getMemberId, member.getId()));
            for (ParentDTO parentDTO : memberDTO.getParents()) {
                Parent parent = new Parent();
                BeanUtils.copyProperties(parentDTO, parent);
                parent.setId(null);
                parent.setMemberId(member.getId());
                parentMapper.insert(parent);
            }
        }
        
        return getMemberDetail(member.getId());
    }

    @Override
    public MemberDTO getMemberDetail(Long id) {
        Member member = baseMapper.selectById(id);
        if (member == null) {
            return null;
        }
        
        MemberDTO dto = new MemberDTO();
        BeanUtils.copyProperties(member, dto);
        
        // 查询家长信息
        List<Parent> parents = parentMapper.selectByMemberId(id);
        List<ParentDTO> parentDTOs = parents.stream().map(p -> {
            ParentDTO pd = new ParentDTO();
            BeanUtils.copyProperties(p, pd);
            return pd;
        }).collect(Collectors.toList());
        dto.setParents(parentDTOs);
        
        return dto;
    }

    @Override
    public PageResult<MemberDTO> pageQuery(MemberQueryDTO queryDTO) {
        Page<Member> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        
        // 姓名模糊查询
        if (StringUtils.hasText(queryDTO.getName())) {
            wrapper.like(Member::getName, queryDTO.getName());
        }
        
        // 会员编号查询
        if (StringUtils.hasText(queryDTO.getMemberNo())) {
            wrapper.eq(Member::getMemberNo, queryDTO.getMemberNo());
        }
        
        // 状态查询
        if (queryDTO.getStatus() != null) {
            wrapper.eq(Member::getStatus, queryDTO.getStatus());
        }
        
        // 课时不足查询
        if (queryDTO.getMinRemainingHours() != null) {
            wrapper.le(Member::getRemainingHours, queryDTO.getMinRemainingHours());
        }
        
        // 排序
        if (StringUtils.hasText(queryDTO.getOrderBy())) {
            if ("createTime".equals(queryDTO.getOrderBy())) {
                wrapper.orderBy(true, queryDTO.getAsc() != null && queryDTO.getAsc(), Member::getCreateTime);
            }
        } else {
            wrapper.orderByDesc(Member::getCreateTime);
        }
        
        baseMapper.selectPage(page, wrapper);
        
        List<MemberDTO> records = page.getRecords().stream().map(m -> {
            MemberDTO dto = new MemberDTO();
            BeanUtils.copyProperties(m, dto);
            return dto;
        }).collect(Collectors.toList());
        
        return new PageResult<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMember(Long id) {
        // 逻辑删除会员
        baseMapper.deleteById(id);
        // 逻辑删除关联的家长
        parentMapper.delete(new LambdaQueryWrapper<Parent>().eq(Parent::getMemberId, id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long id, Integer newStatus, String reason) {
        Member member = baseMapper.selectById(id);
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }
        
        Integer oldStatus = member.getStatus();
        member.setStatus(newStatus);
        member.setStatusReason(reason);
        baseMapper.updateById(member);
        
        // 记录状态变更日志
        MemberStatusLog log = new MemberStatusLog();
        log.setMemberId(id);
        log.setOldStatus(oldStatus);
        log.setNewStatus(newStatus);
        log.setReason(reason);
        statusLogMapper.insert(log);
    }

    @Override
    public List<MemberDTO> getLowHoursMembers(Integer threshold) {
        if (threshold == null) {
            threshold = 5;
        }
        List<Member> members = baseMapper.selectLowHoursMembers(threshold);
        return members.stream().map(m -> {
            MemberDTO dto = new MemberDTO();
            BeanUtils.copyProperties(m, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public List<MemberStatusLogDTO> getStatusLogs(Long memberId) {
        List<MemberStatusLog> logs = statusLogMapper.selectByMemberId(memberId);
        return logs.stream().map(log -> {
            MemberStatusLogDTO dto = new MemberStatusLogDTO();
            BeanUtils.copyProperties(log, dto);
            // 查询操作人姓名
            if (log.getOperatorId() != null) {
                cn.edu.lntu.childsys.entity.User user = userMapper.selectById(log.getOperatorId());
                if (user != null) {
                    dto.setOperatorName(user.getRealName() != null ? user.getRealName() : user.getUsername());
                }
            }
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchImport(List<MemberDTO> memberList) {
        int count = 0;
        for (MemberDTO dto : memberList) {
            try {
                addMember(dto);
                count++;
            } catch (Exception e) {
                log.error("导入会员失败: {}", dto.getName(), e);
            }
        }
        return count;
    }
}
