package cn.edu.lntu.childsys.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 物资出入库记录实体类
 */
@Data
@TableName("material_record")
public class MaterialRecord {
    
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    
    /**
     * 物资ID
     */
    private Long materialId;
    
    /**
     * 记录类型：1-入库，2-出库
     */
    private Integer recordType;
    
    /**
     * 业务类型：采购入库、捐赠入库、领用出库、损耗出库、盘点调整
     */
    private String businessType;
    
    /**
     * 数量
     */
    private Integer quantity;
    
    /**
     * 单价
     */
    private BigDecimal price;
    
    /**
     * 总金额
     */
    private BigDecimal totalAmount;
    
    /**
     * 操作人
     */
    private String operator;
    
    /**
     * 领用人/经手人
     */
    private String receiver;
    
    /**
     * 关联的课程ID（课程物资准备时填写）
     */
    private Long courseId;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 是否需要归还：0-否，1-是
     */
    private Integer needReturn;
    
    /**
     * 归还状态：0-未归还，1-已归还，2-已损坏。参考字典：returnStatus
     */
    private Integer returnStatus;
    
    /**
     * 归还时间
     */
    private LocalDateTime returnTime;
    
    /**
     * 归还备注
     */
    private String returnRemark;
    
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
