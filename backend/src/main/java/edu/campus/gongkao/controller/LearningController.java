package edu.campus.gongkao.controller;

import edu.campus.gongkao.common.ApiResponse;
import edu.campus.gongkao.service.LearningService;
import edu.campus.gongkao.dto.TaskRequest;
import edu.campus.gongkao.dto.AnswerRequest;
import edu.campus.gongkao.dto.PostRequest;
import edu.campus.gongkao.dto.ReplyRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api")
public class LearningController {
    private final LearningService service;
    public LearningController(LearningService service){this.service=service;}
    @GetMapping("/questions/categories") public ApiResponse<?> categories(){return ApiResponse.ok(service.categories());}
    @GetMapping("/questions") public ApiResponse<?> questions(@RequestParam(defaultValue="1")int page,@RequestParam(defaultValue="20")int size,@RequestParam(required=false)Long categoryId,@RequestParam(required=false)String keyword){return ApiResponse.ok(service.questions(page,size,categoryId,keyword));}
    @GetMapping("/questions/{id}") public ApiResponse<?> question(@PathVariable long id){return ApiResponse.ok(service.question(id));}
    @GetMapping("/papers") public ApiResponse<?> papers(@RequestParam(defaultValue="1")int page,@RequestParam(defaultValue="20")int size){return ApiResponse.ok(service.papers(page,size));}
    @GetMapping("/papers/{id}/questions") public ApiResponse<?> paperQuestions(@PathVariable long id){return ApiResponse.ok(service.paperQuestions(id));}
    @GetMapping("/resources") public ApiResponse<?> resources(@RequestParam(required=false)String subject,@RequestParam(required=false)String keyword){return ApiResponse.ok(service.resources(subject,keyword));}
    @GetMapping("/plans/today") public ApiResponse<?> today(Authentication a){return ApiResponse.ok(service.today(a));}
    @GetMapping("/plans") public ApiResponse<?> plans(Authentication a){return ApiResponse.ok(service.plans(a));}
    @GetMapping("/reports/summary") public ApiResponse<?> summary(Authentication a){return ApiResponse.ok(service.summary(a));}
    @GetMapping("/practice/sessions") public ApiResponse<?> practiceSessions(Authentication a){return ApiResponse.ok(service.practiceSessions(a));}
    @PostMapping("/practice/papers/{id}/start") public ApiResponse<?> startPaper(@PathVariable long id,Authentication a){return ApiResponse.ok(service.startPaper(id,a));}
    @GetMapping("/practice/papers/active") public ApiResponse<?> activePaper(Authentication a){return ApiResponse.ok(service.activePaper(a));}
    @PostMapping("/practice/sessions/{id}/finish") public ApiResponse<?> finishPaper(@PathVariable long id,Authentication a){return ApiResponse.ok(service.finishPaper(id,a));}
    @PostMapping("/practice/answer") public ApiResponse<?> answer(@Valid @RequestBody AnswerRequest b,Authentication a){return ApiResponse.ok(service.answer(b,a));}
    @PatchMapping("/plans/tasks/{id}") public ApiResponse<?> task(@PathVariable long id,@RequestBody Map<String,Boolean>b,Authentication a){return ApiResponse.ok(service.toggleTask(id,b,a));}
    @GetMapping("/community/posts") public ApiResponse<?> posts(@RequestParam(defaultValue="1")int page,@RequestParam(defaultValue="20")int size){return ApiResponse.ok(service.posts(page,size));}
    @GetMapping("/community/posts/{id}/replies") public ApiResponse<?> postReplies(@PathVariable long id){return ApiResponse.ok(service.postReplies(id));}
    @PostMapping("/community/posts") public ApiResponse<?> createPost(@Valid @RequestBody PostRequest b,Authentication a){return ApiResponse.ok("已提交审核",service.createPost(b,a));}
    @PostMapping("/community/posts/{id}/replies") public ApiResponse<?> reply(@PathVariable long id,@Valid @RequestBody ReplyRequest b,Authentication a){return ApiResponse.ok("回复成功",service.reply(id,b,a));}
    @PostMapping("/plans/{planId}/tasks") public ApiResponse<?> createTask(@PathVariable long planId,@Valid @RequestBody TaskRequest r,Authentication a){return ApiResponse.ok("任务已创建",service.createTask(planId,r,a));}
    @PostMapping("/resources/{id}/favorite") public ApiResponse<?> favorite(@PathVariable long id,Authentication a){return ApiResponse.ok(service.favorite(id,a));}
    @GetMapping("/users/me/resource-favorites") public ApiResponse<?> resourceFavorites(Authentication a){return ApiResponse.ok(service.resourceFavorites(a));}
    @GetMapping("/users/me/question-marks") public ApiResponse<?> marks(Authentication a){return ApiResponse.ok(service.marks(a));}
    @PostMapping("/questions/{id}/marks/{type}") public ApiResponse<?> mark(@PathVariable long id,@PathVariable String type,Authentication a){return ApiResponse.ok(service.mark(id,type,a));}
    @DeleteMapping("/users/me/question-marks/{id}/{type}") public ApiResponse<?> unmark(@PathVariable long id,@PathVariable String type,Authentication a){return ApiResponse.ok(service.unmark(id,type,a));}
}
