package com.roma1453.ineawamasysforpaaus.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 预警处置反馈请求体
 */
@Data
public class DisposalReq {

    /** 处置反馈内容 */
    @NotBlank(message = "处置反馈内容不能为空")
    private String content;

    /** 处置人 ID (实际开发中通常从 Token 中获取，此处为了简化由前端传递) */
    @NotNull(message = "处置人ID不能为空")
    private Long handlerId;

    /** 处置人姓名 (冗余) */
    private String handlerName;
}
