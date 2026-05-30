package cn.edu.lntu.childsys.service;

import cn.edu.lntu.childsys.dto.ParentDTO;

import java.util.List;

/**
 * 家长管理服务接口
 */
public interface ParentService {

    /**
     * 查询会员家长列表
     */
    List<ParentDTO> getByMemberId(Long memberId);

    /**
     * 新增家长
     */
    ParentDTO add(ParentDTO dto);

    /**
     * 更新家长
     */
    ParentDTO update(ParentDTO dto);

    /**
     * 删除家长
     */
    void delete(Long id);
}
