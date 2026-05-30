package cn.edu.lntu.childsys.service;

import cn.edu.lntu.childsys.dto.SignInSheetDTO;

/**
 * 签到表服务接口
 */
public interface SignInSheetService {
    
    /**
     * 获取签到表数据
     */
    SignInSheetDTO getSignInSheetData(Long scheduleId);
    
    /**
     * 生成签到表PDF
     */
    byte[] generateSignInSheetPdf(Long scheduleId);
}
