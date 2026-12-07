package edu.campus.gongkao.controller;

import edu.campus.gongkao.common.ApiResponse;
import edu.campus.gongkao.service.AdminService;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class AdminController {
    private final AdminService service;

    public AdminController(AdminService service) {
        this.service = service;
    }

    @GetMapping("/api/admin/students")
    public ApiResponse<?> students() {
        return ApiResponse.ok(service.students());
    }

    @PostMapping("/api/admin/questions")
    public ApiResponse<?> createQuestion(@RequestBody Map<String, Object> request) {
        return ApiResponse.ok("题目已创建", service.createQuestion(request));
    }

    @GetMapping("/api/admin/questions")
    public ApiResponse<?> questions() {
        return ApiResponse.ok(service.questions());
    }

    @PutMapping("/api/admin/questions/{id}")
    public ApiResponse<?> updateQuestion(
            @PathVariable long id, @RequestBody Map<String, Object> request) {
        return ApiResponse.ok(service.updateQuestion(id, request));
    }

    @PostMapping("/api/admin/questions/batch")
    public ApiResponse<?> batchQuestions(@RequestBody List<Map<String, Object>> questions) {
        return ApiResponse.ok(service.batchQuestions(questions));
    }

    @GetMapping("/api/admin/resources")
    public ApiResponse<?> resources() {
        return ApiResponse.ok(service.resources());
    }

    @PostMapping("/api/admin/resources")
    public ApiResponse<?> createResource(@RequestBody Map<String, Object> request) {
        return ApiResponse.ok(service.createResource(request));
    }

    @PutMapping("/api/admin/resources/{id}")
    public ApiResponse<?> updateResource(
            @PathVariable long id, @RequestBody Map<String, Object> request) {
        return ApiResponse.ok(service.updateResource(id, request));
    }

    @GetMapping("/api/admin/overview")
    public ApiResponse<?> adminOverview() {
        return ApiResponse.ok(service.overview());
    }

    @GetMapping("/api/admin/users")
    public ApiResponse<?> users() {
        return ApiResponse.ok(service.users());
    }

    @PatchMapping("/api/admin/users/{id}/enabled")
    public ApiResponse<?> setUserEnabled(
            @PathVariable long id, @RequestBody Map<String, Boolean> request) {
        return ApiResponse.ok(
                service.setUserEnabled(id, Boolean.TRUE.equals(request.get("enabled"))));
    }

    @GetMapping("/api/admin/community/pending")
    public ApiResponse<?> pendingPosts() {
        return ApiResponse.ok(service.pendingPosts());
    }

    @PatchMapping("/api/admin/community/posts/{id}/status")
    public ApiResponse<?> moderate(
            @PathVariable long id, @RequestBody Map<String, String> request) {
        return ApiResponse.ok(service.moderate(id, request.get("status")));
    }
}
