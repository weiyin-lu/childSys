package cn.edu.lntu.childsys.service;

import cn.edu.lntu.childsys.common.PageResult;
import cn.edu.lntu.childsys.dto.DashboardDTO;
import cn.edu.lntu.childsys.dto.UserDTO;
import cn.edu.lntu.childsys.dto.UserQueryDTO;

import java.util.List;

/**
 * 用户服务接口
 */
public interface UserService {
    
    UserDTO add(UserDTO dto);
    
    UserDTO update(UserDTO dto);
    
    void delete(Long id);
    
    UserDTO getById(Long id);
    
    List<UserDTO> listAll();
    
    UserDTO getCurrentUser();
    
    void resetPassword(Long userId, String newPassword);
    
    DashboardDTO getDashboard();

    PageResult<UserDTO> pageQuery(UserQueryDTO query);
    
    /**
     * 获取所有启用状态的教练列表
     */
    List<UserDTO> listCoaches();
}
