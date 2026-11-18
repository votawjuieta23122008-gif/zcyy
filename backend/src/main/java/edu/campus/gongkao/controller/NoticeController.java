package edu.campus.gongkao.controller;

import edu.campus.gongkao.common.ApiResponse;
import edu.campus.gongkao.mapper.PlatformMapper;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.Set;

@RestController
public class NoticeController {
    private static final Set<String> TARGETS = Set.of("备考总览", "题库练习", "备考计划", "学习报告", "真题试卷", "资料课程", "答疑交流");
    private final PlatformMapper db;
    public NoticeController(PlatformMapper db) { this.db = db; }

    private long userId(Authentication auth) {
        return ((Number) db.one("SELECT id FROM sys_user WHERE email=?", auth.getName()).get("id")).longValue();
    }

    @GetMapping("/api/notices")
    public ApiResponse<?> list(Authentication auth) {
        return ApiResponse.ok(db.list("SELECT n.id,n.title,n.body,n.target,n.published_at AS publishedAt,"
            + "(r.notice_id IS NOT NULL) AS `read` FROM platform_notice n "
            + "LEFT JOIN user_notice_read r ON r.notice_id=n.id AND r.user_id=? "
            + "ORDER BY n.published_at DESC,n.id DESC LIMIT 100", userId(auth)));
    }

    @PostMapping("/api/notices/{id}/read")
    public ApiResponse<?> read(@PathVariable long id, Authentication auth) {
        if (db.count("SELECT COUNT(*) FROM platform_notice WHERE id=?", id) == 0) throw new IllegalArgumentException("通知不存在");
        db.update("INSERT IGNORE INTO user_notice_read(user_id,notice_id) VALUES(?,?)", userId(auth), id);
        return ApiResponse.ok(Map.of("read", true));
    }

    @PostMapping("/api/admin/notices")
    public ApiResponse<?> publish(@RequestBody Map<String,String> body) {
        String title = value(body.get("title"), 160, "标题"), content = value(body.get("body"), 5000, "内容");
        String target = body.getOrDefault("target", "备考总览");
        if (!TARGETS.contains(target)) throw new IllegalArgumentException("通知目标页面无效");
        long id = db.insert("INSERT INTO platform_notice(title,body,target) VALUES(?,?,?)", title, content, target);
        return ApiResponse.ok(Map.of("id", id));
    }

    @GetMapping("/api/admin/notices")
    public ApiResponse<?> published() {
        return ApiResponse.ok(db.list("SELECT id,title,body,target,published_at AS publishedAt FROM platform_notice ORDER BY id DESC LIMIT 100"));
    }

    private String value(String input, int max, String label) {
        if (input == null || input.isBlank() || input.trim().length() > max) throw new IllegalArgumentException(label + "长度不正确");
        return input.trim();
    }
}
