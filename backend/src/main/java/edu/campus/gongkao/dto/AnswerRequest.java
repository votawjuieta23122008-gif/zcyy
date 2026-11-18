package edu.campus.gongkao.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotBlank;

public record AnswerRequest(@Positive Long sessionId,
                            @Positive Long paperId,
                            @Positive long questionId,
                            @NotBlank @Pattern(regexp="[A-D]",message="请选择 A 至 D 中的答案") String selectedAnswer) { }
