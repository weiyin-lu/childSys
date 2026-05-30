package cn.edu.lntu.childsys.service;

import cn.edu.lntu.childsys.dto.LoginDTO;
import cn.edu.lntu.childsys.dto.LoginResultDTO;

/**
 * 认证服务接口
 */
public interface AuthService {
    
    /**
     * 用户登录
     */
    LoginResultDTO login(LoginDTO loginDTO);
    
    /**
     * 修改密码
     */
    void changePassword(Long userId, String oldPassword, String newPassword);
}
