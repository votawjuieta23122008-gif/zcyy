package edu.campus.gongkao.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(@Email @NotBlank(message="请输入有效邮箱") String email,
        @NotBlank(message="请填写密码") @Size(min=6,max=72,message="密码长度需为 6 至 72 位") String password,
        @NotBlank(message="请填写姓名") @Size(max=80) String name) { }
