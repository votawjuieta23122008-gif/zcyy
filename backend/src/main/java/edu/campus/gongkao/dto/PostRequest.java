package edu.campus.gongkao.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PostRequest(
    @NotBlank(message="请填写问题标题") @Size(max=200,message="标题不能超过 200 字") String title,
    @NotBlank(message="请填写问题内容") @Size(max=10000,message="内容不能超过 10000 字") String body,
    @NotBlank(message="请选择问题分类") @Size(max=60,message="分类不能超过 60 字") String category
) { }
