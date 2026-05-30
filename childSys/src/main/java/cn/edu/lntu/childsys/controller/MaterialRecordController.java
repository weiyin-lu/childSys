package cn.edu.lntu.childsys.controller;

import cn.edu.lntu.childsys.common.RequireLogin;
import cn.edu.lntu.childsys.common.RequireRole;
import cn.edu.lntu.childsys.common.Result;
import cn.edu.lntu.childsys.dto.MaterialRecordDTO;
import cn.edu.lntu.childsys.service.MaterialRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/material-record")
@Tag(name = "物资出入库", description = "物资出入库管理相关接口")
@RequireLogin
public class MaterialRecordController {

    @Autowired
    private MaterialRecordService recordService;

    @PostMapping("/in")
    @Operation(summary = "入库", description = "物资入库登记。权限：ADMIN、STAFF")
    @RequireRole({"ADMIN", "STAFF"})
    public Result<Void> stockIn(@Valid @RequestBody MaterialRecordDTO dto) {
        recordService.stockIn(dto);
        return Result.success("入库成功");
    }

    @PostMapping("/out")
    @Operation(summary = "出库", description = "物资出库登记。权限：ADMIN、STAFF")
    @RequireRole({"ADMIN", "STAFF"})
    public Result<Void> stockOut(@Valid @RequestBody MaterialRecordDTO dto) {
        recordService.stockOut(dto);
        return Result.success("出库成功");
    }

    @GetMapping("/material/{materialId}")
    @Operation(summary = "查询物资记录", description = "查询指定物资的出入库记录")
    public Result<List<MaterialRecordDTO>> listByMaterialId(
            @Parameter(description = "物资ID") @PathVariable Long materialId) {
        return Result.success(recordService.listByMaterialId(materialId));
    }

    @PutMapping("/return/{recordId}")
    @Operation(summary = "器材归还", description = "登记器材归还，归还状态：0-未归还，1-已归还，2-已损坏。权限：ADMIN、STAFF、COACH")
    @RequireRole({"ADMIN", "STAFF", "COACH"})
    public Result<Void> returnMaterial(
            @Parameter(description = "记录ID") @PathVariable Long recordId,
            @Parameter(description = "归还状态：1-已归还，2-已损坏") @RequestParam Integer returnStatus,
            @Parameter(description = "归还备注") @RequestParam(required = false) String returnRemark) {
        recordService.returnMaterial(recordId, returnStatus, returnRemark);
        return Result.success("归还登记成功");
    }

    @GetMapping("/pending-return")
    @Operation(summary = "查询待归还记录", description = "查询所有待归还的器材领用记录")
    public Result<List<MaterialRecordDTO>> listPendingReturn() {
        return Result.success(recordService.listPendingReturn());
    }
}
