package com.roma1453.ineawamasysforpaaus.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ChangePasswordReq {
    // 后端从Token注入，前端不需要传（如果保留可以不加 @NotNull，或者干脆去掉）
    private Long userId;

    @NotBlank(message = "原密码不能为空")
    private String oldPassword;

    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 20, message = "新密码长度需在 6~20 位之间")
    private String newPassword;
}
