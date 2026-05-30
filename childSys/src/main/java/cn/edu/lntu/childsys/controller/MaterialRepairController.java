package cn.edu.lntu.childsys.controller;

import cn.edu.lntu.childsys.common.RequireLogin;
import cn.edu.lntu.childsys.common.RequireRole;
import cn.edu.lntu.childsys.common.Result;
import cn.edu.lntu.childsys.dto.MaterialRepairDTO;
import cn.edu.lntu.childsys.service.MaterialRepairService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/material-repair")
@Tag(name = "物资维修", description = "物资维修/报废管理相关接口")
@RequireLogin
public class MaterialRepairController {

    @Autowired
    private MaterialRepairService repairService;

    @PostMapping("/apply")
    @Operation(summary = "申请维修/报废", description = "提交物资维修或报废申请。权限：ADMIN、STAFF")
    @RequireRole({"ADMIN", "STAFF"})
    public Result<MaterialRepairDTO> apply(@Valid @RequestBody MaterialRepairDTO dto) {
        return Result.success("申请成功", repairService.apply(dto));
    }

    @PutMapping("/{id}/approve")
    @Operation(summary = "审批", description = "审批维修/报废申请。权限：ADMIN")
    @RequireRole("ADMIN")
    public Result<Void> approve(
            @Parameter(description = "记录ID") @PathVariable Long id,
            @Parameter(description = "审批状态：1-通过，2-拒绝。参考字典：approveStatus") @RequestParam Integer status,
            @Parameter(description = "审批人") @RequestParam String approver,
            @Parameter(description = "审批备注") @RequestParam(required = false) String remark) {
        repairService.approve(id, status, approver, remark);
        return Result.success("审批完成");
    }

    @PutMapping("/{id}/complete")
    @Operation(summary = "完成维修", description = "标记维修完成。权限：ADMIN、STAFF")
    @RequireRole({"ADMIN", "STAFF"})
    public Result<Void> complete(
            @Parameter(description = "记录ID") @PathVariable Long id,
            @Parameter(description = "维修费用") @RequestParam(required = false) BigDecimal cost,
            @Parameter(description = "维修完成日期") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate repairDate) {
        repairService.complete(id, cost, repairDate);
        return Result.success("维修完成");
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取详情", description = "获取维修/报废记录详情")
    public Result<MaterialRepairDTO> getById(@Parameter(description = "记录ID") @PathVariable Long id) {
        MaterialRepairDTO result = repairService.getDetail(id);
        return result != null ? Result.success(result) : Result.error("记录不存在");
    }

    @GetMapping("/material/{materialId}")
    @Operation(summary = "查询物资记录", description = "查询指定物资的维修/报废记录")
    public Result<List<MaterialRepairDTO>> listByMaterialId(
            @Parameter(description = "物资ID") @PathVariable Long materialId) {
        return Result.success(repairService.listByMaterialId(materialId));
    }

    @GetMapping("/pending")
    @Operation(summary = "待审批列表", description = "获取所有待审批的维修/报废申请")
    public Result<List<MaterialRepairDTO>> listPending() {
        return Result.success(repairService.listPending());
    }
}
