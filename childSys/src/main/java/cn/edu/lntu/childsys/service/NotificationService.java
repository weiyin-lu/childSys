package cn.edu.lntu.childsys.service;

import cn.edu.lntu.childsys.common.NotificationType;
import cn.edu.lntu.childsys.dto.NotificationMessage;

import java.util.Map;

/**
 * 通知服务接口
 */
public interface NotificationService {
    
    /**
     * 发送通知给指定用户
     */
    void sendToUser(Long userId, NotificationType type, String title, String content, 
                    Long businessId, String businessType, Map<String, Object> extraData);
    
    /**
     * 广播通知给所有用户
     */
    void broadcast(NotificationType type, String title, String content,
                   Long businessId, String businessType, Map<String, Object> extraData);
    
    /**
     * 发送会员状态变更通知
     */
    void notifyMemberStatusChanged(Long memberId, String memberName, Integer oldStatus, Integer newStatus);
    
    /**
     * 发送会员课时不足通知
     */
    void notifyMemberLowHours(Long memberId, String memberName, Integer remainingHours);
    
    /**
     * 发送课程预约通知
     */
    void notifyCourseBooked(Long scheduleId, String courseName, String memberName);
    
    /**
     * 发送物资库存预警通知
     */
    void notifyMaterialStockWarning(Long materialId, String materialName, Integer stock, Integer warningStock);
}
