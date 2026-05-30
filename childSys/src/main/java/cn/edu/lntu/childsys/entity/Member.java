package cn.edu.lntu.childsys.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 儿童会员实体类
 */
@Data
@TableName("member")
public class Member {
    
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    
    /**
     * 会员编号
     */
    private String memberNo;
    
    /**
     * 姓名
     */
    private String name;
    
    /**
     * 性别：0-女，1-男
     */
    private Integer gender;
    
    /**
     * 出生日期
     */
    private LocalDate birthDate;
    
    /**
     * 照片URL
     */
    private String photoUrl;
    
    /**
     * 体能基础备注
     */
    private String fitnessRemark;
    
    /**
     * 过敏史
     */
    private String allergyHistory;
    
    /**
     * 特殊注意事项
     */
    private String specialNotes;
    
    /**
     * 会员状态：0-意向客户，1-体验会员，2-正式会员，3-暂停会员，4-已退会
     */
    private Integer status;
    
    /**
     * 状态变更原因
     */
    private String statusReason;
    
    /**
     * 剩余课时
     */
    private Integer remainingHours;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    /**
     * 是否删除：0-未删除，1-已删除
     */
    @TableLogic
    private Integer deleted;
}
