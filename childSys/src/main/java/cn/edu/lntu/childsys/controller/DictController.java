package cn.edu.lntu.childsys.controller;

import cn.edu.lntu.childsys.common.DictConstant;
import cn.edu.lntu.childsys.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

/**
 * 字典数据控制器
 */
@RestController
@RequestMapping("/api/dict")
@Tag(name = "字典数据", description = "系统字典数据查询接口")
public class DictController {

    /**
     * 获取所有字典数据
     */
    @GetMapping("/all")
    @Operation(summary = "获取所有字典", description = "获取系统中所有字典数据列表")
    public Result<Map<String, List<Map<String, Object>>>> getAllDicts() {
        Map<String, List<Map<String, Object>>> result = new HashMap<>();
        
        result.put("gender", getGenderDict());
        result.put("memberStatus", getMemberStatusDict());
        result.put("userRole", getUserRoleDict());
        result.put("courseHourType", getCourseHourTypeDict());
        result.put("paymentMethod", getPaymentMethodDict());
        result.put("commonStatus", getCommonStatusDict());
        result.put("yesNo", getYesNoDict());
        result.put("parentRelation", getParentRelationDict());
        result.put("bookingStatus", getBookingStatusDict());
        result.put("materialBusinessType", getMaterialBusinessTypeDict());
        result.put("repairType", getRepairTypeDict());
        result.put("approveStatus", getApproveStatusDict());
        result.put("returnStatus", getReturnStatusDict());
        
        return Result.success(result);
    }

    /**
     * 获取性别字典
     */
    @GetMapping("/gender")
    @Operation(summary = "性别字典", description = "性别字典：0-女，1-男")
    public Result<List<Map<String, Object>>> getGender() {
        return Result.success(getGenderDict());
    }

    /**
     * 获取会员状态字典
     */
    @GetMapping("/member-status")
    @Operation(summary = "会员状态字典", description = "会员状态：0-意向客户，1-体验会员，2-正式会员，3-暂停会员，4-已退会")
    public Result<List<Map<String, Object>>> getMemberStatus() {
        return Result.success(getMemberStatusDict());
    }

    /**
     * 获取用户角色字典
     */
    @GetMapping("/user-role")
    @Operation(summary = "用户角色字典", description = "用户角色：ADMIN-管理员，COACH-教练，STAFF-工作人员")
    public Result<List<Map<String, Object>>> getUserRole() {
        return Result.success(getUserRoleDict());
    }

    /**
     * 获取课时记录类型字典
     */
    @GetMapping("/course-hour-type")
    @Operation(summary = "课时记录类型字典", description = "课时类型：1-购买，2-消耗，3-返还")
    public Result<List<Map<String, Object>>> getCourseHourType() {
        return Result.success(getCourseHourTypeDict());
    }

    /**
     * 获取支付方式字典
     */
    @GetMapping("/payment-method")
    @Operation(summary = "支付方式字典", description = "支付方式：CASH-现金，WECHAT-微信，ALIPAY-支付宝，BANK_CARD-银行卡，OTHER-其他")
    public Result<List<Map<String, Object>>> getPaymentMethod() {
        return Result.success(getPaymentMethodDict());
    }

    /**
     * 获取通用状态字典
     */
    @GetMapping("/common-status")
    @Operation(summary = "通用状态字典", description = "通用状态：0-停用/禁用，1-启用/正常")
    public Result<List<Map<String, Object>>> getCommonStatus() {
        return Result.success(getCommonStatusDict());
    }

    /**
     * 获取是否字典
     */
    @GetMapping("/yes-no")
    @Operation(summary = "是否字典", description = "是否：0-否，1-是")
    public Result<List<Map<String, Object>>> getYesNo() {
        return Result.success(getYesNoDict());
    }

    /**
     * 获取家长关系字典
     */
    @GetMapping("/parent-relation")
    @Operation(summary = "家长关系字典", description = "家长关系：FATHER-父亲，MOTHER-母亲，GRANDPA-爷爷，GRANDMA-奶奶，M_GRANDPA-外公，M_GRANDMA-外婆，OTHER-其他")
    public Result<List<Map<String, Object>>> getParentRelation() {
        return Result.success(getParentRelationDict());
    }

    /**
     * 获取课程预约状态字典
     */
    @GetMapping("/booking-status")
    @Operation(summary = "课程预约状态字典", description = "预约状态：0-已取消，1-已预约，2-已签到，3-缺席，4-请假")
    public Result<List<Map<String, Object>>> getBookingStatus() {
        return Result.success(getBookingStatusDict());
    }

    /**
     * 获取物资业务类型字典
     */
    @GetMapping("/material-business-type")
    @Operation(summary = "物资业务类型字典", description = "业务类型：PURCHASE_IN-采购入库，DONATE_IN-捐赠入库，USE_OUT-领用出库，LOSS_OUT-损耗出库，CHECK_ADJUST-盘点调整")
    public Result<List<Map<String, Object>>> getMaterialBusinessType() {
        return Result.success(getMaterialBusinessTypeDict());
    }

    /**
     * 获取维修类型字典
     */
    @GetMapping("/repair-type")
    @Operation(summary = "维修类型字典", description = "维修类型：1-维修，2-报废")
    public Result<List<Map<String, Object>>> getRepairType() {
        return Result.success(getRepairTypeDict());
    }

    /**
     * 获取审批状态字典
     */
    @GetMapping("/approve-status")
    @Operation(summary = "审批状态字典", description = "审批状态：0-待审批，1-已通过，2-已拒绝，3-已完成")
    public Result<List<Map<String, Object>>> getApproveStatus() {
        return Result.success(getApproveStatusDict());
    }

    /**
     * 获取归还状态字典
     */
    @GetMapping("/return-status")
    @Operation(summary = "归还状态字典", description = "归还状态：0-未归还，1-已归还，2-已损坏")
    public Result<List<Map<String, Object>>> getReturnStatus() {
        return Result.success(getReturnStatusDict());
    }

    // ========== 私有方法 ==========

    private List<Map<String, Object>> getGenderDict() {
        List<Map<String, Object>> list = new ArrayList<>();
        list.add(createDictItem(DictConstant.Gender.FEMALE, "女"));
        list.add(createDictItem(DictConstant.Gender.MALE, "男"));
        return list;
    }

    private List<Map<String, Object>> getMemberStatusDict() {
        List<Map<String, Object>> list = new ArrayList<>();
        list.add(createDictItem(DictConstant.MemberStatus.POTENTIAL, "意向客户"));
        list.add(createDictItem(DictConstant.MemberStatus.TRIAL, "体验会员"));
        list.add(createDictItem(DictConstant.MemberStatus.FORMAL, "正式会员"));
        list.add(createDictItem(DictConstant.MemberStatus.SUSPENDED, "暂停会员"));
        list.add(createDictItem(DictConstant.MemberStatus.QUIT, "已退会"));
        return list;
    }

    private List<Map<String, Object>> getUserRoleDict() {
        List<Map<String, Object>> list = new ArrayList<>();
        list.add(createDictItem(DictConstant.UserRole.ADMIN, "管理员"));
        list.add(createDictItem(DictConstant.UserRole.COACH, "教练"));
        list.add(createDictItem(DictConstant.UserRole.STAFF, "工作人员"));
        return list;
    }

    private List<Map<String, Object>> getCourseHourTypeDict() {
        List<Map<String, Object>> list = new ArrayList<>();
        list.add(createDictItem(DictConstant.CourseHourType.PURCHASE, "购买"));
        list.add(createDictItem(DictConstant.CourseHourType.CONSUME, "消耗"));
        list.add(createDictItem(DictConstant.CourseHourType.REFUND, "返还"));
        return list;
    }

    private List<Map<String, Object>> getPaymentMethodDict() {
        List<Map<String, Object>> list = new ArrayList<>();
        list.add(createDictItem(DictConstant.PaymentMethod.CASH, "现金"));
        list.add(createDictItem(DictConstant.PaymentMethod.WECHAT, "微信"));
        list.add(createDictItem(DictConstant.PaymentMethod.ALIPAY, "支付宝"));
        list.add(createDictItem(DictConstant.PaymentMethod.BANK_CARD, "银行卡"));
        list.add(createDictItem(DictConstant.PaymentMethod.OTHER, "其他"));
        return list;
    }

    private List<Map<String, Object>> getCommonStatusDict() {
        List<Map<String, Object>> list = new ArrayList<>();
        list.add(createDictItem(DictConstant.CommonStatus.DISABLED, "停用"));
        list.add(createDictItem(DictConstant.CommonStatus.ENABLED, "启用"));
        return list;
    }

    private List<Map<String, Object>> getYesNoDict() {
        List<Map<String, Object>> list = new ArrayList<>();
        list.add(createDictItem(DictConstant.YesNo.NO, "否"));
        list.add(createDictItem(DictConstant.YesNo.YES, "是"));
        return list;
    }

    private List<Map<String, Object>> getParentRelationDict() {
        List<Map<String, Object>> list = new ArrayList<>();
        list.add(createDictItem(DictConstant.ParentRelation.FATHER, "父亲"));
        list.add(createDictItem(DictConstant.ParentRelation.MOTHER, "母亲"));
        list.add(createDictItem(DictConstant.ParentRelation.GRANDPA, "爷爷"));
        list.add(createDictItem(DictConstant.ParentRelation.GRANDMA, "奶奶"));
        list.add(createDictItem(DictConstant.ParentRelation.M_GRANDPA, "外公"));
        list.add(createDictItem(DictConstant.ParentRelation.M_GRANDMA, "外婆"));
        list.add(createDictItem(DictConstant.ParentRelation.OTHER, "其他"));
        return list;
    }

    private List<Map<String, Object>> getBookingStatusDict() {
        List<Map<String, Object>> list = new ArrayList<>();
        list.add(createDictItem(DictConstant.BookingStatus.CANCELLED, "已取消"));
        list.add(createDictItem(DictConstant.BookingStatus.BOOKED, "已预约"));
        list.add(createDictItem(DictConstant.BookingStatus.CHECKED_IN, "已签到"));
        list.add(createDictItem(DictConstant.BookingStatus.ABSENT, "缺席"));
        list.add(createDictItem(DictConstant.BookingStatus.LEAVE, "请假"));
        return list;
    }

    private List<Map<String, Object>> getMaterialBusinessTypeDict() {
        List<Map<String, Object>> list = new ArrayList<>();
        list.add(createDictItem(DictConstant.MaterialBusinessType.PURCHASE_IN, "采购入库"));
        list.add(createDictItem(DictConstant.MaterialBusinessType.DONATE_IN, "捐赠入库"));
        list.add(createDictItem(DictConstant.MaterialBusinessType.USE_OUT, "领用出库"));
        list.add(createDictItem(DictConstant.MaterialBusinessType.LOSS_OUT, "损耗出库"));
        list.add(createDictItem(DictConstant.MaterialBusinessType.CHECK_ADJUST, "盘点调整"));
        return list;
    }

    private List<Map<String, Object>> getRepairTypeDict() {
        List<Map<String, Object>> list = new ArrayList<>();
        list.add(createDictItem(DictConstant.RepairType.REPAIR, "维修"));
        list.add(createDictItem(DictConstant.RepairType.SCRAP, "报废"));
        return list;
    }

    private List<Map<String, Object>> getApproveStatusDict() {
        List<Map<String, Object>> list = new ArrayList<>();
        list.add(createDictItem(DictConstant.ApproveStatus.PENDING, "待审批"));
        list.add(createDictItem(DictConstant.ApproveStatus.APPROVED, "已通过"));
        list.add(createDictItem(DictConstant.ApproveStatus.REJECTED, "已拒绝"));
        list.add(createDictItem(DictConstant.ApproveStatus.COMPLETED, "已完成"));
        return list;
    }

    private List<Map<String, Object>> getReturnStatusDict() {
        List<Map<String, Object>> list = new ArrayList<>();
        list.add(createDictItem(DictConstant.ReturnStatus.NOT_RETURNED, "未归还"));
        list.add(createDictItem(DictConstant.ReturnStatus.RETURNED, "已归还"));
        list.add(createDictItem(DictConstant.ReturnStatus.DAMAGED, "已损坏"));
        return list;
    }

    private Map<String, Object> createDictItem(Object value, String label) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("value", value);
        item.put("label", label);
        return item;
    }
}
