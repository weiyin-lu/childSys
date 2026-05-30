package cn.edu.lntu.childsys.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 物资档案实体类
 */
@Data
@TableName("material")
public class Material {
    
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    
    /**
     * 物资编号
     */
    private String materialNo;
    
    /**
     * 物资名称
     */
    private String name;
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 规格型号
     */
    private String specification;
    
    /**
     * 品牌
     */
    private String brand;
    
    /**
     * 供应商ID
     */
    private Long supplierId;
    
    /**
     * 当前库存数量
     */
    private Integer stock;
    
    /**
     * 库存预警值
     */
    private Integer warningStock;
    
    /**
     * 单位
     */
    private String unit;
    
    /**
     * 单价（参考价格）
     */
    private BigDecimal price;
    
    /**
     * 存放位置
     */
    private String location;
    
    /**
     * 状态：0-停用，1-正常
     */
    private Integer status;
    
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
