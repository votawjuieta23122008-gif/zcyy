package edu.campus.gongkao.controller;

import edu.campus.gongkao.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class HealthController {
    @GetMapping("/api/health") public ApiResponse<?> health(){return ApiResponse.ok(Map.of("service","campus-exam-platform","status","UP"));}
}
