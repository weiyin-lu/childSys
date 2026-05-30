package cn.edu.lntu.childsys.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 会员状态变更记录DTO
 */
@Data
@Schema(description = "会员状态变更记录DTO")
public class MemberStatusLogDTO {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "会员ID")
    private Long memberId;

    @Schema(description = "变更前状态：0-意向客户，1-体验会员，2-正式会员，3-暂停会员，4-已退会")
    private Integer oldStatus;

    @Schema(description = "变更后状态：0-意向客户，1-体验会员，2-正式会员，3-暂停会员，4-已退会")
    private Integer newStatus;

    @Schema(description = "变更原因")
    private String reason;

    @Schema(description = "操作人姓名")
    private String operatorName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
