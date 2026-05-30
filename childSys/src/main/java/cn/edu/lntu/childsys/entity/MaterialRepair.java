package cn.edu.lntu.childsys.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 物资维修/报废记录实体类
 */
@Data
@TableName("material_repair")
public class MaterialRepair {
    
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    
    /**
     * 物资ID
     */
    private Long materialId;
    
    /**
     * 类型：1-维修，2-报废
     */
    private Integer type;
    
    /**
     * 申请日期
     */
    private LocalDate applyDate;
    
    /**
     * 申请原因/故障描述
     */
    private String reason;
    
    /**
     * 申请人
     */
    private String applicant;
    
    /**
     * 维修费用（仅维修类型）
     */
    private BigDecimal repairCost;
    
    /**
     * 维修完成日期（仅维修类型）
     */
    private LocalDate repairDate;
    
    /**
     * 状态：0-待审批，1-已通过，2-已拒绝，3-已完成
     */
    private Integer status;
    
    /**
     * 审批人
     */
    private String approver;
    
    /**
     * 审批备注
     */
    private String approveRemark;
    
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
