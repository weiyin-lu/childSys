package cn.edu.lntu.childsys.service.impl;

import cn.edu.lntu.childsys.common.DictConstant;
import cn.edu.lntu.childsys.common.NotificationType;
import cn.edu.lntu.childsys.config.NotificationWebSocketHandler;
import cn.edu.lntu.childsys.dto.NotificationMessage;
import cn.edu.lntu.childsys.service.NotificationService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Override
    public void sendToUser(Long userId, NotificationType type, String title, String content,
                           Long businessId, String businessType, Map<String, Object> extraData) {
        NotificationMessage message = NotificationMessage.builder()
                .id(UUID.randomUUID().toString())
                .type(type.getCode())
                .typeDesc(type.getDesc())
                .title(title)
                .content(content)
                .businessId(businessId)
                .businessType(businessType)
                .extraData(extraData)
                .sendTime(LocalDateTime.now())
                .targetUserId(userId)
                .build();
        
        NotificationWebSocketHandler.sendToUser(userId, message);
    }

    @Override
    public void broadcast(NotificationType type, String title, String content,
                          Long businessId, String businessType, Map<String, Object> extraData) {
        NotificationMessage message = NotificationMessage.builder()
                .id(UUID.randomUUID().toString())
                .type(type.getCode())
                .typeDesc(type.getDesc())
                .title(title)
                .content(content)
                .businessId(businessId)
                .businessType(businessType)
                .extraData(extraData)
                .sendTime(LocalDateTime.now())
                .build();
        
        NotificationWebSocketHandler.broadcast(message);
    }

    @Override
    public void notifyMemberStatusChanged(Long memberId, String memberName, Integer oldStatus, Integer newStatus) {
        Map<String, Object> extra = new HashMap<>();
        extra.put("oldStatus", oldStatus);
        extra.put("oldStatusText", DictConstant.MemberStatus.getText(oldStatus));
        extra.put("newStatus", newStatus);
        extra.put("newStatusText", DictConstant.MemberStatus.getText(newStatus));
        
        broadcast(NotificationType.MEMBER_STATUS_CHANGED,
                "会员状态变更",
                String.format("会员 %s 状态从 %s 变更为 %s", 
                        memberName, 
                        DictConstant.MemberStatus.getText(oldStatus),
                        DictConstant.MemberStatus.getText(newStatus)),
                memberId, "MEMBER", extra);
    }

    @Override
    public void notifyMemberLowHours(Long memberId, String memberName, Integer remainingHours) {
        Map<String, Object> extra = new HashMap<>();
        extra.put("remainingHours", remainingHours);
        
        broadcast(NotificationType.MEMBER_LOW_HOURS,
                "会员课时不足预警",
                String.format("会员 %s 剩余课时不足，当前剩余 %d 课时", memberName, remainingHours),
                memberId, "MEMBER", extra);
    }

    @Override
    public void notifyCourseBooked(Long scheduleId, String courseName, String memberName) {
        Map<String, Object> extra = new HashMap<>();
        extra.put("memberName", memberName);
        
        broadcast(NotificationType.COURSE_BOOKED,
                "课程预约提醒",
                String.format("%s 预约了课程 %s", memberName, courseName),
                scheduleId, "COURSE_SCHEDULE", extra);
    }

    @Override
    public void notifyMaterialStockWarning(Long materialId, String materialName, Integer stock, Integer warningStock) {
        Map<String, Object> extra = new HashMap<>();
        extra.put("stock", stock);
        extra.put("warningStock", warningStock);
        
        broadcast(NotificationType.MATERIAL_STOCK_WARNING,
                "物资库存预警",
                String.format("物资 %s 库存不足，当前库存 %d，预警值 %d", materialName, stock, warningStock),
                materialId, "MATERIAL", extra);
    }
}
