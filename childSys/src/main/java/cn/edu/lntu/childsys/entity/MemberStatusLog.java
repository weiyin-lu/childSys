package cn.edu.lntu.childsys.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 会员状态变更记录实体类
 */
@Data
@TableName("member_status_log")
public class MemberStatusLog {
    
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    
    /**
     * 会员ID
     */
    private Long memberId;
    
    /**
     * 变更前状态
     */
    private Integer oldStatus;
    
    /**
     * 变更后状态
     */
    private Integer newStatus;
    
    /**
     * 变更原因
     */
    private String reason;
    
    /**
     * 操作人ID
     */
    private Long operatorId;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 是否删除
     */
    @TableLogic
    private Integer deleted;
}
