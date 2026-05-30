package cn.edu.lntu.childsys.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 物资分类实体类
 */
@Data
@TableName("material_category")
public class MaterialCategory {
    
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    
    /**
     * 分类名称：训练器材、防护装备、清洁用品、办公耗材
     */
    private String name;
    
    /**
     * 分类编码
     */
    private String code;
    
    /**
     * 排序
     */
    private Integer sort;
    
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
