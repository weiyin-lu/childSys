package cn.edu.lntu.childsys.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 家长/监护人实体类
 */
@Data
@TableName("parent")
public class Parent {
    
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    
    /**
     * 关联的儿童会员ID
     */
    private Long memberId;
    
    /**
     * 家长姓名
     */
    private String name;
    
    /**
     * 与儿童关系：父亲、母亲、爷爷、奶奶、外公、外婆、其他
     */
    private String relation;
    
    /**
     * 联系电话
     */
    private String phone;
    
    /**
     * 是否紧急联系人：0-否，1-是
     */
    private Integer isEmergency;
    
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
