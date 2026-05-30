package cn.edu.lntu.childsys.controller;

import cn.edu.lntu.childsys.common.RequireLogin;
import cn.edu.lntu.childsys.common.RequireRole;
import cn.edu.lntu.childsys.common.Result;
import cn.edu.lntu.childsys.dto.ParentDTO;
import cn.edu.lntu.childsys.service.ParentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parent")
@Tag(name = "家长管理", description = "会员家长信息管理相关接口")
@RequireLogin
public class ParentController {

    @Autowired
    private ParentService parentService;

    @GetMapping("/member/{memberId}")
    @Operation(summary = "查询会员家长列表", description = "获取指定会员的所有家长信息")
    public Result<List<ParentDTO>> getByMemberId(
            @Parameter(description = "会员ID") @PathVariable Long memberId) {
        return Result.success(parentService.getByMemberId(memberId));
    }

    @PostMapping
    @Operation(summary = "新增家长", description = "为会员添加家长信息。权限：ADMIN、STAFF")
    @RequireRole({"ADMIN", "STAFF"})
    public Result<ParentDTO> add(@Valid @RequestBody ParentDTO dto) {
        return Result.success("新增成功", parentService.add(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新家长", description = "更新家长信息。权限：ADMIN、STAFF")
    @RequireRole({"ADMIN", "STAFF"})
    public Result<ParentDTO> update(
            @Parameter(description = "家长ID") @PathVariable Long id,
            @Valid @RequestBody ParentDTO dto) {
        dto.setId(id);
        return Result.success("更新成功", parentService.update(dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除家长", description = "删除家长信息。权限：ADMIN")
    @RequireRole("ADMIN")
    public Result<Void> delete(@Parameter(description = "家长ID") @PathVariable Long id) {
        parentService.delete(id);
        return Result.success("删除成功");
    }
}
