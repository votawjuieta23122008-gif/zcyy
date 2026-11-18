package edu.campus.gongkao.dto;

import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;

public record ProfileRequest(@Size(max=80) String name, @Size(max=24) String phone, @Size(max=120) String school,
        @Size(max=100) String major, @Size(max=160) String examTarget, @Size(max=120) String targetArea,
        String targetDate, @Size(max=30) String dailyGoal,
        @Email(message="找回邮箱格式不正确") @Size(max=190) String recoveryEmail,
        String currentPassword) { }
