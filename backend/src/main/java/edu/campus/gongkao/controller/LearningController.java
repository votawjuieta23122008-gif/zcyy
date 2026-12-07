package edu.campus.gongkao.controller;

import edu.campus.gongkao.common.ApiResponse;
import edu.campus.gongkao.dto.AnswerRequest;
import edu.campus.gongkao.dto.PostRequest;
import edu.campus.gongkao.dto.ReplyRequest;
import edu.campus.gongkao.dto.TaskRequest;
import edu.campus.gongkao.service.LearningService;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class LearningController {
    private final LearningService service;

    public LearningController(LearningService service) {
        this.service = service;
    }

    @GetMapping("/questions/categories")
    public ApiResponse<?> categories(@RequestParam(defaultValue = "false") boolean practiceOnly) {
        return ApiResponse.ok(service.categories(practiceOnly));
    }

    @GetMapping("/questions")
    public ApiResponse<?> questions(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        return ApiResponse.ok(service.questions(page, size, categoryId, keyword));
    }

    @GetMapping("/questions/{id}")
    public ApiResponse<?> question(@PathVariable long id) {
        return ApiResponse.ok(service.question(id));
    }

    @GetMapping("/papers")
    public ApiResponse<?> papers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(service.papers(page, size));
    }

    @GetMapping("/papers/{id}/questions")
    public ApiResponse<?> paperQuestions(@PathVariable long id) {
        return ApiResponse.ok(service.paperQuestions(id));
    }

    @GetMapping("/resources")
    public ApiResponse<?> resources(
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) String keyword) {
        return ApiResponse.ok(service.resources(subject, keyword));
    }

    @GetMapping("/plans/today")
    public ApiResponse<?> today(Authentication authentication) {
        return ApiResponse.ok(service.today(authentication));
    }

    @GetMapping("/plans")
    public ApiResponse<?> plans(Authentication authentication) {
        return ApiResponse.ok(service.plans(authentication));
    }

    @GetMapping("/reports/summary")
    public ApiResponse<?> summary(Authentication authentication) {
        return ApiResponse.ok(service.summary(authentication));
    }

    @GetMapping("/practice/sessions")
    public ApiResponse<?> practiceSessions(Authentication authentication) {
        return ApiResponse.ok(service.practiceSessions(authentication));
    }

    @GetMapping("/practice/sessions/{id}/analysis")
    public ApiResponse<?> practiceSessionAnalysis(@PathVariable long id, Authentication authentication) {
        return ApiResponse.ok(service.practiceSessionAnalysis(id, authentication));
    }

    @PostMapping("/practice/papers/{id}/start")
    public ApiResponse<?> startPaper(@PathVariable long id, Authentication authentication) {
        return ApiResponse.ok(service.startPaper(id, authentication));
    }

    @GetMapping("/practice/papers/active")
    public ApiResponse<?> activePaper(Authentication authentication) {
        return ApiResponse.ok(service.activePaper(authentication));
    }

    @PostMapping("/practice/sessions/{id}/finish")
    public ApiResponse<?> finishPaper(@PathVariable long id, Authentication authentication) {
        return ApiResponse.ok(service.finishPaper(id, authentication));
    }

    @PostMapping("/practice/answer")
    public ApiResponse<?> answer(
            @Valid @RequestBody AnswerRequest request, Authentication authentication) {
        return ApiResponse.ok(service.answer(request, authentication));
    }

    @PatchMapping("/plans/tasks/{id}")
    public ApiResponse<?> task(
            @PathVariable long id,
            @RequestBody Map<String, Boolean> request,
            Authentication authentication) {
        return ApiResponse.ok(service.toggleTask(id, request, authentication));
    }

    @GetMapping("/community/posts")
    public ApiResponse<?> posts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(service.posts(page, size));
    }

    @GetMapping("/community/posts/{id}/replies")
    public ApiResponse<?> postReplies(@PathVariable long id) {
        return ApiResponse.ok(service.postReplies(id));
    }

    @PostMapping("/community/posts")
    public ApiResponse<?> createPost(
            @Valid @RequestBody PostRequest request, Authentication authentication) {
        return ApiResponse.ok("已提交审核", service.createPost(request, authentication));
    }

    @PostMapping("/community/posts/{id}/replies")
    public ApiResponse<?> reply(
            @PathVariable long id,
            @Valid @RequestBody ReplyRequest request,
            Authentication authentication) {
        return ApiResponse.ok("回复成功", service.reply(id, request, authentication));
    }

    @PostMapping("/plans/{planId}/tasks")
    public ApiResponse<?> createTask(
            @PathVariable long planId,
            @Valid @RequestBody TaskRequest request,
            Authentication authentication) {
        return ApiResponse.ok("任务已创建", service.createTask(planId, request, authentication));
    }

    @PostMapping("/resources/{id}/favorite")
    public ApiResponse<?> favorite(@PathVariable long id, Authentication authentication) {
        return ApiResponse.ok(service.favorite(id, authentication));
    }

    @GetMapping("/users/me/resource-favorites")
    public ApiResponse<?> resourceFavorites(Authentication authentication) {
        return ApiResponse.ok(service.resourceFavorites(authentication));
    }

    @GetMapping("/users/me/question-marks")
    public ApiResponse<?> marks(Authentication authentication) {
        return ApiResponse.ok(service.marks(authentication));
    }

    @PostMapping("/questions/{id}/marks/{type}")
    public ApiResponse<?> mark(
            @PathVariable long id, @PathVariable String type, Authentication authentication) {
        return ApiResponse.ok(service.mark(id, type, authentication));
    }

    @DeleteMapping("/users/me/question-marks/{id}/{type}")
    public ApiResponse<?> unmark(
            @PathVariable long id, @PathVariable String type, Authentication authentication) {
        return ApiResponse.ok(service.unmark(id, type, authentication));
    }
}
