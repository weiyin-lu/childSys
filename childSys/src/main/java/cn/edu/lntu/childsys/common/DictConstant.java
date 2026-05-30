package cn.edu.lntu.childsys.common;

/**
 * 字典常量定义
 */
public class DictConstant {

    /**
     * 性别
     */
    public static class Gender {
        public static final Integer FEMALE = 0;
        public static final Integer MALE = 1;
        
        public static String getText(Integer value) {
            if (value == null) return "";
            return switch (value) {
                case 0 -> "女";
                case 1 -> "男";
                default -> "";
            };
        }
    }

    /**
     * 会员状态
     */
    public static class MemberStatus {
        public static final Integer POTENTIAL = 0;
        public static final Integer TRIAL = 1;
        public static final Integer FORMAL = 2;
        public static final Integer SUSPENDED = 3;
        public static final Integer QUIT = 4;
        
        public static String getText(Integer value) {
            if (value == null) return "";
            return switch (value) {
                case 0 -> "意向客户";
                case 1 -> "体验会员";
                case 2 -> "正式会员";
                case 3 -> "暂停会员";
                case 4 -> "已退会";
                default -> "";
            };
        }
    }

    /**
     * 用户角色
     */
    public static class UserRole {
        public static final String ADMIN = "ADMIN";
        public static final String COACH = "COACH";
        public static final String STAFF = "STAFF";
        
        public static String getText(String value) {
            if (value == null) return "";
            return switch (value) {
                case "ADMIN" -> "管理员";
                case "COACH" -> "教练";
                case "STAFF" -> "工作人员";
                default -> "";
            };
        }
    }

    /**
     * 课时记录类型
     */
    public static class CourseHourType {
        public static final Integer PURCHASE = 1;
        public static final Integer CONSUME = 2;
        public static final Integer REFUND = 3;
        
        public static String getText(Integer value) {
            if (value == null) return "";
            return switch (value) {
                case 1 -> "购买";
                case 2 -> "消耗";
                case 3 -> "返还";
                default -> "";
            };
        }
    }

    /**
     * 支付方式
     */
    public static class PaymentMethod {
        public static final String CASH = "CASH";
        public static final String WECHAT = "WECHAT";
        public static final String ALIPAY = "ALIPAY";
        public static final String BANK_CARD = "BANK_CARD";
        public static final String OTHER = "OTHER";
        
        public static String getText(String value) {
            if (value == null) return "";
            return switch (value) {
                case "CASH" -> "现金";
                case "WECHAT" -> "微信";
                case "ALIPAY" -> "支付宝";
                case "BANK_CARD" -> "银行卡";
                case "OTHER" -> "其他";
                default -> value;
            };
        }
    }

    /**
     * 通用状态
     */
    public static class CommonStatus {
        public static final Integer DISABLED = 0;
        public static final Integer ENABLED = 1;
        
        public static String getText(Integer value) {
            if (value == null) return "";
            return switch (value) {
                case 0 -> "停用/禁用";
                case 1 -> "启用/正常";
                default -> "";
            };
        }
    }

    /**
     * 是/否
     */
    public static class YesNo {
        public static final Integer NO = 0;
        public static final Integer YES = 1;
        
        public static String getText(Integer value) {
            if (value == null) return "";
            return switch (value) {
                case 0 -> "否";
                case 1 -> "是";
                default -> "";
            };
        }
    }

    /**
     * 家长关系
     */
    public static class ParentRelation {
        public static final String FATHER = "FATHER";
        public static final String MOTHER = "MOTHER";
        public static final String GRANDPA = "GRANDPA";
        public static final String GRANDMA = "GRANDMA";
        public static final String M_GRANDPA = "M_GRANDPA";
        public static final String M_GRANDMA = "M_GRANDMA";
        public static final String OTHER = "OTHER";
        
        public static String getText(String value) {
            if (value == null) return "";
            return switch (value) {
                case "FATHER" -> "父亲";
                case "MOTHER" -> "母亲";
                case "GRANDPA" -> "爷爷";
                case "GRANDMA" -> "奶奶";
                case "M_GRANDPA" -> "外公";
                case "M_GRANDMA" -> "外婆";
                case "OTHER" -> "其他";
                default -> value;
            };
        }
    }

    /**
     * 课程预约状态
     */
    public static class BookingStatus {
        public static final Integer CANCELLED = 0;
        public static final Integer BOOKED = 1;
        public static final Integer CHECKED_IN = 2;
        public static final Integer ABSENT = 3;
        public static final Integer LEAVE = 4;
        
        public static String getText(Integer value) {
            if (value == null) return "";
            return switch (value) {
                case 0 -> "已取消";
                case 1 -> "已预约";
                case 2 -> "已签到";
                case 3 -> "缺席";
                case 4 -> "请假";
                default -> "";
            };
        }
    }

    /**
     * 物资业务类型
     */
    public static class MaterialBusinessType {
        public static final String PURCHASE_IN = "PURCHASE_IN";
        public static final String DONATE_IN = "DONATE_IN";
        public static final String USE_OUT = "USE_OUT";
        public static final String LOSS_OUT = "LOSS_OUT";
        public static final String CHECK_ADJUST = "CHECK_ADJUST";
        
        public static String getText(String value) {
            if (value == null) return "";
            return switch (value) {
                case "PURCHASE_IN" -> "采购入库";
                case "DONATE_IN" -> "捐赠入库";
                case "USE_OUT" -> "领用出库";
                case "LOSS_OUT" -> "损耗出库";
                case "CHECK_ADJUST" -> "盘点调整";
                default -> value;
            };
        }
    }

    /**
     * 物资维修类型
     */
    public static class RepairType {
        public static final Integer REPAIR = 1;
        public static final Integer SCRAP = 2;
        
        public static String getText(Integer value) {
            if (value == null) return "";
            return switch (value) {
                case 1 -> "维修";
                case 2 -> "报废";
                default -> "";
            };
        }
    }

    /**
     * 审批状态
     */
    public static class ApproveStatus {
        public static final Integer PENDING = 0;
        public static final Integer APPROVED = 1;
        public static final Integer REJECTED = 2;
        public static final Integer COMPLETED = 3;
        
        public static String getText(Integer value) {
            if (value == null) return "";
            return switch (value) {
                case 0 -> "待审批";
                case 1 -> "已通过";
                case 2 -> "已拒绝";
                case 3 -> "已完成";
                default -> "";
            };
        }
    }

    /**
     * 归还状态
     */
    public static class ReturnStatus {
        public static final Integer NOT_RETURNED = 0;
        public static final Integer RETURNED = 1;
        public static final Integer DAMAGED = 2;
        
        public static String getText(Integer value) {
            if (value == null) return "";
            return switch (value) {
                case 0 -> "未归还";
                case 1 -> "已归还";
                case 2 -> "已损坏";
                default -> "";
            };
        }
    }
}
