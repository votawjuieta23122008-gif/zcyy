package edu.campus.gongkao.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PasswordResetRequest(
    @NotBlank(message="请输入邮箱或管理员账号") @Size(max=190) String account,
    @NotBlank(message="请选择登录身份") @Pattern(regexp="STUDENT|ADMIN", message="请选择正确的登录身份") String role
) { }
