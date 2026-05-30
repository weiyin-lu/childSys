package cn.edu.lntu.childsys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 通知消息DTO
 */
@Data
@Builder
@Schema(description = "通知消息")
public class NotificationMessage {
    
    @Schema(description = "通知ID")
    private String id;
    
    @Schema(description = "通知类型代码")
    private String type;
    
    @Schema(description = "通知类型描述")
    private String typeDesc;
    
    @Schema(description = "通知标题")
    private String title;
    
    @Schema(description = "通知内容")
    private String content;
    
    @Schema(description = "关联业务ID")
    private Long businessId;
    
    @Schema(description = "关联业务类型")
    private String businessType;
    
    @Schema(description = "扩展数据")
    private Map<String, Object> extraData;
    
    @Schema(description = "发送时间")
    private LocalDateTime sendTime;
    
    @Schema(description = "接收用户ID（为空表示广播）")
    private Long targetUserId;
}
