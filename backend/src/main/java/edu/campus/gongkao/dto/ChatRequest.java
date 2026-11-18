package edu.campus.gongkao.dto;

import java.util.List;
public record ChatRequest(String message,List<ChatMessage> history) { public record ChatMessage(String role,String content) { } }
