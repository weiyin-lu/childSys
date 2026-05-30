package cn.edu.lntu.childsys.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程物资关联实体类
 */
@Data
@TableName("course_material")
public class CourseMaterial {
    
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    
    /**
     * 课程ID
     */
    private Long courseId;
    
    /**
     * 物资ID
     */
    private Long materialId;
    
    /**
     * 所需数量
     */
    private Integer quantity;
    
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
