package cn.edu.lntu.childsys.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 课时记录实体类（购买/消耗记录）
 */
@Data
@TableName("course_hour")
public class CourseHour {
    
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    
    /**
     * 会员ID
     */
    private Long memberId;
    
    /**
     * 记录类型：1-购买，2-消耗，3-返还
     */
    private Integer recordType;
    
    /**
     * 课时数量（购买/消耗/返还的数量）
     */
    private Integer hours;
    
    /**
     * 关联课程ID（购买时记录）
     */
    private Long courseId;
    
    /**
     * 课程名称（冗余，便于展示）
     */
    private String courseName;
    
    /**
     * 关联的课程预约ID（消耗时填写）
     */
    private Long bookingId;
    
    /**
     * 购买有效期（仅购买时有效）
     */
    private LocalDate validUntil;
    
    /**
     * 支付方式：现金、微信、支付宝、银行卡、其他
     */
    private String paymentMethod;
    
    /**
     * 支付金额（仅购买时有效）
     */
    private BigDecimal amount;
    
    /**
     * 备注
     */
    private String remark;
    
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
