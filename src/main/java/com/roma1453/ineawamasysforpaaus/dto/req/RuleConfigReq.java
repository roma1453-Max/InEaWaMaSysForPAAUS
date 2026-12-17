package com.roma1453.ineawamasysforpaaus.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 预警规则配置请求体（新增/修改共用）
 */
@Data
public class RuleConfigReq {

    /** 规则名称 (如: 连续未锻炼预警) */
    @NotBlank(message = "规则名称不能为空")
    private String ruleName;

    /** 规则编码 (如: CONTINUOUS_DAYS) */
    @NotBlank(message = "规则编码不能为空")
    private String ruleCode;

    /** 阈值 */
    @NotNull(message = "预警阈值不能为空")
    private Double threshold;

    /** 预警等级 (1-低, 2-中, 3-高) */
    @NotNull(message = "预警等级不能为空")
    private Integer warningLevel;

    /** 规则描述 */
    private String description;
}
