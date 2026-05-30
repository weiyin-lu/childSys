package cn.edu.lntu.childsys.controller;

import cn.edu.lntu.childsys.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * WebSocket 文档控制器
 * 提供 WebSocket 接口的文档说明（非实际 WebSocket 端点）
 */
@RestController
@RequestMapping("/api/ws-doc")
@Tag(name = "WebSocket接口", description = "实时通知WebSocket接口说明（非HTTP接口）")
public class WebSocketDocController {

    @GetMapping("/info")
    @Operation(summary = "WebSocket接口信息", description = "获取WebSocket连接地址和消息格式说明")
    public Result<Map<String, Object>> getWebSocketInfo() {
        Map<String, Object> info = new HashMap<>();
        
        // 连接信息
        info.put("url", "ws://localhost:8080/ws/notification?userId={用户ID}");
        info.put("protocol", "WebSocket");
        info.put("connectionType", "长连接");
        
        // 连接参数
        Map<String, String> params = new HashMap<>();
        params.put("userId", "系统用户ID（必填），用于标识连接用户");
        info.put("connectionParams", params);
        
        // 心跳机制
        Map<String, Object> heartbeat = new HashMap<>();
        heartbeat.put("request", "ping");
        heartbeat.put("response", "pong");
        heartbeat.put("interval", "建议每30秒发送一次");
        info.put("heartbeat", heartbeat);
        
        // 消息格式
        Map<String, Object> messageFormat = new HashMap<>();
        messageFormat.put("type", "JSON格式");
        messageFormat.put("encoding", "UTF-8");
        info.put("messageFormat", messageFormat);
        
        return Result.success(info);
    }

    @GetMapping("/message-types")
    @Operation(summary = "消息类型说明", description = "获取WebSocket推送的消息类型和格式")
    public Result<Map<String, Object>> getMessageTypes() {
        Map<String, Object> types = new HashMap<>();
        
        // 会员状态变更通知
        Map<String, Object> memberStatus = new HashMap<>();
        memberStatus.put("type", "MEMBER_STATUS_CHANGE");
        memberStatus.put("description", "会员状态变更通知");
        memberStatus.put("data", Map.of(
            "memberId", "会员ID",
            "memberName", "会员姓名",
            "oldStatus", "原状态",
            "newStatus", "新状态",
            "changeTime", "变更时间"
        ));
        types.put("memberStatusChange", memberStatus);
        
        // 课时不足预警通知
        Map<String, Object> lowHours = new HashMap<>();
        lowHours.put("type", "LOW_HOURS_WARNING");
        lowHours.put("description", "会员课时不足预警");
        lowHours.put("data", Map.of(
            "memberId", "会员ID",
            "memberName", "会员姓名",
            "remainingHours", "剩余课时",
            "threshold", "预警阈值"
        ));
        types.put("lowHoursWarning", lowHours);
        
        // 课程预约通知
        Map<String, Object> booking = new HashMap<>();
        booking.put("type", "BOOKING_NOTIFICATION");
        booking.put("description", "课程预约相关通知");
        booking.put("data", Map.of(
            "memberId", "会员ID",
            "memberName", "会员姓名",
            "courseName", "课程名称",
            "scheduleDate", "排课日期",
            "action", "操作类型：BOOK-预约, CANCEL-取消, CHECK_IN-签到"
        ));
        types.put("bookingNotification", booking);
        
        // 物资库存预警
        Map<String, Object> stockWarning = new HashMap<>();
        stockWarning.put("type", "STOCK_WARNING");
        stockWarning.put("description", "物资库存不足预警");
        stockWarning.put("data", Map.of(
            "materialId", "物资ID",
            "materialName", "物资名称",
            "currentStock", "当前库存",
            "warningStock", "预警库存"
        ));
        types.put("stockWarning", stockWarning);
        
        return Result.success(types);
    }

    @GetMapping("/example")
    @Operation(summary = "消息示例", description = "获取WebSocket消息推送的JSON示例")
    public Result<Map<String, Object>> getMessageExamples(
            @Parameter(description = "消息类型：status/hours/booking/stock") 
            @RequestParam(required = false, defaultValue = "all") String type) {
        
        Map<String, Object> examples = new HashMap<>();
        
        if ("all".equals(type) || "status".equals(type)) {
            examples.put("memberStatusChange", Map.of(
                "type", "MEMBER_STATUS_CHANGE",
                "data", Map.of(
                    "memberId", 1001,
                    "memberName", "张三",
                    "oldStatus", 0,
                    "newStatus", 2,
                    "changeTime", "2024-01-15 10:30:00"
                ),
                "timestamp", "2024-01-15 10:30:01"
            ));
        }
        
        if ("all".equals(type) || "hours".equals(type)) {
            examples.put("lowHoursWarning", Map.of(
                "type", "LOW_HOURS_WARNING",
                "data", Map.of(
                    "memberId", 1001,
                    "memberName", "张三",
                    "remainingHours", 2,
                    "threshold", 5
                ),
                "timestamp", "2024-01-15 09:00:00"
            ));
        }
        
        if ("all".equals(type) || "booking".equals(type)) {
            examples.put("bookingNotification", Map.of(
                "type", "BOOKING_NOTIFICATION",
                "data", Map.of(
                    "memberId", 1001,
                    "memberName", "张三",
                    "courseName", "基础体能训练",
                    "scheduleDate", "2024-01-16",
                    "action", "BOOK"
                ),
                "timestamp", "2024-01-15 14:20:00"
            ));
        }
        
        if ("all".equals(type) || "stock".equals(type)) {
            examples.put("stockWarning", Map.of(
                "type", "STOCK_WARNING",
                "data", Map.of(
                    "materialId", 2001,
                    "materialName", "训练垫",
                    "currentStock", 3,
                    "warningStock", 10
                ),
                "timestamp", "2024-01-15 08:00:00"
            ));
        }
        
        return Result.success(examples);
    }
}
