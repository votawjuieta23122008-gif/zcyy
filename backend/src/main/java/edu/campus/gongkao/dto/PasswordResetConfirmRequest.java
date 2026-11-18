package edu.campus.gongkao.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PasswordResetConfirmRequest(
    @NotBlank(message="请输入邮箱或管理员账号") @Size(max=190) String account,
    @NotBlank(message="请选择登录身份") @Pattern(regexp="STUDENT|ADMIN", message="请选择正确的登录身份") String role,
    @NotBlank(message="请输入验证码") @Pattern(regexp="\\d{6}", message="请输入 6 位验证码") String code,
    @NotBlank(message="请输入新密码") @Size(min=8,max=72,message="新密码长度需为 8 至 72 位") String newPassword
) { }
