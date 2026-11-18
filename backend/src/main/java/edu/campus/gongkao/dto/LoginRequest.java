package edu.campus.gongkao.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record LoginRequest(
    @NotBlank(message="请输入邮箱或管理员账号") String email,
    @NotBlank(message="请填写密码") String password,
    @NotBlank(message="请选择登录身份") @Pattern(regexp="STUDENT|ADMIN", message="登录身份无效") String role
) { }
