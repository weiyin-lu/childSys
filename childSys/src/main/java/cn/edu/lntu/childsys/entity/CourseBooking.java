package cn.edu.lntu.childsys.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程预约/报名实体类
 */
@Data
@TableName("course_booking")
public class CourseBooking {
    
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    
    /**
     * 排课ID
     */
    private Long scheduleId;
    
    /**
     * 会员ID
     */
    private Long memberId;
    
    /**
     * 预约状态：0-已取消，1-已预约，2-已签到，3-缺席，4-请假
     */
    private Integer status;
    
    /**
     * 消耗课时数
     */
    private Integer consumeHours;
    
    /**
     * 取消/请假原因
     */
    private String cancelReason;
    
    /**
     * 是否候补：0-正常预约，1-候补
     */
    private Integer isWaitlist;
    
    /**
     * 候补顺序号
     */
    private Integer waitlistOrder;
    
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
     * 是否删除
     */
    @TableLogic
    private Integer deleted;
}
