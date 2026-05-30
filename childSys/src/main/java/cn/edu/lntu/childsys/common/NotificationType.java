package cn.edu.lntu.childsys.common;

/**
 * 通知类型枚举
 */
public enum NotificationType {
    
    // 会员相关
    MEMBER_STATUS_CHANGED("MEMBER_STATUS_CHANGED", "会员状态变更"),
    MEMBER_LOW_HOURS("MEMBER_LOW_HOURS", "会员课时不足"),
    MEMBER_HOURS_PURCHASED("MEMBER_HOURS_PURCHASED", "会员购买课时"),
    MEMBER_HOURS_CONSUMED("MEMBER_HOURS_CONSUMED", "会员消耗课时"),
    
    // 课程相关
    COURSE_BOOKED("COURSE_BOOKED", "课程被预约"),
    COURSE_CANCELLED("COURSE_CANCELLED", "课程被取消"),
    COURSE_CHECKED_IN("COURSE_CHECKED_IN", "课程签到"),
    COURSE_ABSENT("COURSE_ABSENT", "课程缺席"),
    
    // 物资相关
    MATERIAL_STOCK_WARNING("MATERIAL_STOCK_WARNING", "物资库存预警"),
    MATERIAL_REPAIR_PENDING("MATERIAL_REPAIR_PENDING", "物资维修待审批"),
    
    // 系统相关
    SYSTEM_NOTICE("SYSTEM_NOTICE", "系统通知");
    
    private final String code;
    private final String desc;
    
    NotificationType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getDesc() {
        return desc;
    }
}
