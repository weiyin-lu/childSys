package cn.edu.lntu.childsys.service.impl;

import cn.edu.lntu.childsys.dto.ParentDTO;
import cn.edu.lntu.childsys.entity.Parent;
import cn.edu.lntu.childsys.mapper.ParentMapper;
import cn.edu.lntu.childsys.service.ParentService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 家长管理服务实现
 */
@Service
public class ParentServiceImpl implements ParentService {

    @Autowired
    private ParentMapper parentMapper;

    @Override
    public List<ParentDTO> getByMemberId(Long memberId) {
        List<Parent> parents = parentMapper.selectByMemberId(memberId);
        return parents.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ParentDTO add(ParentDTO dto) {
        if (dto.getMemberId() == null) {
            throw new RuntimeException("请指定所属会员");
        }
        Parent parent = new Parent();
        BeanUtils.copyProperties(dto, parent);
        parent.setId(null);
        parentMapper.insert(parent);
        return convertToDTO(parent);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ParentDTO update(ParentDTO dto) {
        Parent parent = parentMapper.selectById(dto.getId());
        if (parent == null) {
            throw new RuntimeException("家长记录不存在");
        }
        BeanUtils.copyProperties(dto, parent, "id", "memberId", "createTime");
        parentMapper.updateById(parent);
        return convertToDTO(parent);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Parent parent = parentMapper.selectById(id);
        if (parent == null) {
            throw new RuntimeException("家长记录不存在");
        }
        parentMapper.deleteById(id);
    }

    private ParentDTO convertToDTO(Parent parent) {
        ParentDTO dto = new ParentDTO();
        BeanUtils.copyProperties(parent, dto);
        return dto;
    }
}
