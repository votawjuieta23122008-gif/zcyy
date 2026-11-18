package edu.campus.gongkao.controller;

import edu.campus.gongkao.common.ApiResponse;
import edu.campus.gongkao.dto.ChatRequest;
import edu.campus.gongkao.service.AiService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/ai")
public class AiController {
    private final AiService service;
    public AiController(AiService service){this.service=service;}
    @PostMapping("/chat") public ResponseEntity<ApiResponse<?>> chat(@RequestBody ChatRequest request){try{return ResponseEntity.ok(ApiResponse.ok(Map.of("reply",service.chat(request))));}catch(IllegalArgumentException e){return ResponseEntity.badRequest().body(ApiResponse.error(400,e.getMessage()));}catch(IllegalStateException e){int code=e.getMessage().startsWith("AI 问答")?503:502;return ResponseEntity.status(code).body(ApiResponse.error(code,e.getMessage()));}}
}
