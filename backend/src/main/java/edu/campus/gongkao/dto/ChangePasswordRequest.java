package edu.campus.gongkao.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(@NotBlank String oldPassword,
                                    @NotBlank @Size(min=8, max=72, message="新密码长度需为 8 至 72 位") String newPassword) { }
