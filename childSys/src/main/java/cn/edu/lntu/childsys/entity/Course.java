package cn.edu.lntu.childsys.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 课程实体类
 */
@Data
@TableName("course")
public class Course {
    
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    
    /**
     * 课程名称
     */
    private String name;
    
    /**
     * 课程分类ID
     */
    private Long categoryId;
    
    /**
     * 课程描述
     */
    private String description;
    
    /**
     * 封面图片URL
     */
    private String coverUrl;
    
    /**
     * 适用最小年龄
     */
    private Integer minAge;
    
    /**
     * 适用最大年龄
     */
    private Integer maxAge;
    
    /**
     * 单次课时消耗数量
     */
    private Integer hourCost;
    
    /**
     * 课程时长（分钟）
     */
    private Integer duration;
    
    /**
     * 课程单价（参考价格）
     */
    private BigDecimal price;
    
    /**
     * 最大容量（每节课最多容纳学员数量）
     */
    private Integer maxCapacity;
    
    /**
     * 状态：0-停用，1-启用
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
