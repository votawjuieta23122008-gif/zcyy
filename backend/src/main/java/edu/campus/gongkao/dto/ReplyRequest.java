package edu.campus.gongkao.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReplyRequest(@NotBlank(message="请填写回复内容") @Size(max=5000,message="回复不能超过 5000 字") String body) { }
