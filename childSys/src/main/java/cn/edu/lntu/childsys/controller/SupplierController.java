package cn.edu.lntu.childsys.controller;

import cn.edu.lntu.childsys.common.PageResult;
import cn.edu.lntu.childsys.common.RequireLogin;
import cn.edu.lntu.childsys.common.RequireRole;
import cn.edu.lntu.childsys.common.Result;
import cn.edu.lntu.childsys.dto.SupplierDTO;
import cn.edu.lntu.childsys.service.SupplierService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supplier")
@Tag(name = "供应商管理", description = "供应商管理相关接口")
@RequireLogin
public class SupplierController {

    @Autowired
    private SupplierService supplierService;

    @PostMapping
    @Operation(summary = "新增供应商", description = "创建新的供应商")
    @RequireRole("ADMIN")
    public Result<SupplierDTO> add(@Valid @RequestBody SupplierDTO dto) {
        return Result.success("创建成功", supplierService.add(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新供应商", description = "更新供应商信息")
    @RequireRole("ADMIN")
    public Result<SupplierDTO> update(
            @Parameter(description = "供应商ID") @PathVariable Long id,
            @Valid @RequestBody SupplierDTO dto) {
        dto.setId(id);
        return Result.success("更新成功", supplierService.update(dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除供应商", description = "删除供应商")
    @RequireRole("ADMIN")
    public Result<Void> delete(@Parameter(description = "供应商ID") @PathVariable Long id) {
        supplierService.delete(id);
        return Result.success("删除成功");
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取供应商详情", description = "获取供应商详情")
    public Result<SupplierDTO> getById(@Parameter(description = "供应商ID") @PathVariable Long id) {
        SupplierDTO result = supplierService.getDetail(id);
        return result != null ? Result.success(result) : Result.error("供应商不存在");
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询供应商", description = "分页查询供应商列表")
    public Result<PageResult<SupplierDTO>> page(
            @Parameter(description = "供应商名称") @RequestParam(required = false) String name,
            @Parameter(description = "状态：0-停用，1-启用。参考字典：commonStatus") @RequestParam(required = false) Integer status,
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Long size) {
        return Result.success(supplierService.pageQuery(name, status, current, size));
    }

    @GetMapping("/list")
    @Operation(summary = "查询所有供应商", description = "获取所有供应商列表")
    public Result<List<SupplierDTO>> listAll() {
        return Result.success(supplierService.listAll());
    }

    @GetMapping("/enabled")
    @Operation(summary = "查询启用供应商", description = "获取所有启用的供应商列表（供前端下拉框使用）")
    public Result<List<SupplierDTO>> listEnabled() {
        return Result.success(supplierService.listEnabled());
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "变更供应商状态", description = "启用或停用供应商")
    @RequireRole("ADMIN")
    public Result<Void> changeStatus(
            @Parameter(description = "供应商ID") @PathVariable Long id,
            @Parameter(description = "状态：0-停用，1-启用。参考字典：commonStatus") @RequestParam Integer status) {
        supplierService.changeStatus(id, status);
        return Result.success("状态变更成功");
    }
}
