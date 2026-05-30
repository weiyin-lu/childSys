package cn.edu.lntu.childsys.controller;

import cn.edu.lntu.childsys.common.PageResult;
import cn.edu.lntu.childsys.common.RequireLogin;
import cn.edu.lntu.childsys.common.RequireRole;
import cn.edu.lntu.childsys.common.Result;
import cn.edu.lntu.childsys.dto.MemberDTO;
import cn.edu.lntu.childsys.dto.MemberQueryDTO;
import cn.edu.lntu.childsys.dto.MemberStatusLogDTO;
import cn.edu.lntu.childsys.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 会员管理控制器
 */
@RestController
@RequestMapping("/api/member")
@Tag(name = "会员管理", description = "儿童会员档案管理（会员是业务对象，非系统登录用户）")
@RequireLogin
public class MemberController {

    @Autowired
    private MemberService memberService;

    /**
     * 新增会员
     */
    @PostMapping
    @Operation(summary = "新增会员", description = "创建新的儿童会员档案，包含家长信息。权限：ADMIN、STAFF")
    @RequireRole({"ADMIN", "STAFF"})
    public Result<MemberDTO> add(@Valid @RequestBody MemberDTO memberDTO) {
        MemberDTO result = memberService.addMember(memberDTO);
        return Result.success("创建成功", result);
    }

    /**
     * 更新会员
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新会员", description = "更新会员档案信息。权限：ADMIN、STAFF")
    @RequireRole({"ADMIN", "STAFF"})
    public Result<MemberDTO> update(
            @Parameter(description = "会员ID") @PathVariable Long id,
            @Valid @RequestBody MemberDTO memberDTO) {
        memberDTO.setId(id);
        MemberDTO result = memberService.updateMember(memberDTO);
        return Result.success("更新成功", result);
    }

    /**
     * 删除会员
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除会员", description = "逻辑删除会员档案。权限：ADMIN")
    @RequireRole("ADMIN")
    public Result<Void> delete(@Parameter(description = "会员ID") @PathVariable Long id) {
        memberService.deleteMember(id);
        return Result.success("删除成功");
    }

    /**
     * 获取会员详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取会员详情", description = "获取会员详细信息，包含家长列表")
    public Result<MemberDTO> getById(@Parameter(description = "会员ID") @PathVariable Long id) {
        MemberDTO result = memberService.getMemberDetail(id);
        if (result == null) {
            return Result.error("会员不存在");
        }
        return Result.success(result);
    }

    /**
     * 分页查询会员列表
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询会员", description = "支持按姓名、编号、状态等条件查询")
    public Result<PageResult<MemberDTO>> page(MemberQueryDTO queryDTO) {
        PageResult<MemberDTO> result = memberService.pageQuery(queryDTO);
        return Result.success(result);
    }

    /**
     * 变更会员状态
     */
    @PutMapping("/{id}/status")
    @Operation(summary = "变更会员状态", description = "变更会员状态并记录原因。权限：ADMIN、STAFF")
    @RequireRole({"ADMIN", "STAFF"})
    public Result<Void> changeStatus(
            @Parameter(description = "会员ID") @PathVariable Long id,
            @Parameter(description = "新状态：0-意向客户，1-体验会员，2-正式会员，3-暂停会员，4-已退会。参考字典：memberStatus") @RequestParam Integer status,
            @Parameter(description = "变更原因") @RequestParam(required = false) String reason) {
        memberService.changeStatus(id, status, reason);
        return Result.success("状态变更成功");
    }

    /**
     * 获取会员状态变更记录
     */
    @GetMapping("/{id}/status-logs")
    @Operation(summary = "获取状态变更记录", description = "获取会员的状态变更历史记录")
    public Result<List<MemberStatusLogDTO>> getStatusLogs(
            @Parameter(description = "会员ID") @PathVariable Long id) {
        return Result.success(memberService.getStatusLogs(id));
    }

    /**
     * 获取课时不足会员列表
     */
    @GetMapping("/low-hours")
    @Operation(summary = "课时不足预警", description = "获取剩余课时不足的会员列表")
    public Result<List<MemberDTO>> getLowHoursMembers(
            @Parameter(description = "预警阈值，默认5") @RequestParam(required = false, defaultValue = "5") Integer threshold) {
        List<MemberDTO> list = memberService.getLowHoursMembers(threshold);
        return Result.success(list);
    }

    /**
     * 批量导入会员
     */
    @PostMapping("/batch-import")
    @Operation(summary = "批量导入会员", description = "批量导入会员数据。权限：ADMIN")
    @RequireRole("ADMIN")
    public Result<Integer> batchImport(@Valid @RequestBody List<MemberDTO> memberList) {
        int count = memberService.batchImport(memberList);
        return Result.success("成功导入" + count + "条记录", count);
    }
}
