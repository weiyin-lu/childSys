package cn.edu.lntu.childsys.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 课程排课实体类
 */
@Data
@TableName("course_schedule")
public class CourseSchedule {
    
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    
    /**
     * 课程ID
     */
    private Long courseId;
    
    /**
     * 上课日期
     */
    private LocalDate classDate;
    
    /**
     * 开始时间
     */
    private LocalTime startTime;
    
    /**
     * 结束时间
     */
    private LocalTime endTime;
    
    /**
     * 星期几（1-7）
     */
    private Integer weekDay;
    
    /**
     * 教练/老师姓名
     */
    private String coachName;
    
    /**
     * 教室/场地
     */
    private String classroom;
    
    /**
     * 状态：0-取消，1-正常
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
