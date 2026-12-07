package edu.campus.gongkao.service.impl;

import edu.campus.gongkao.mapper.PlatformMapper;
import edu.campus.gongkao.service.AdminService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class AdminServiceImpl implements AdminService {
    private final PlatformMapper db;

    public AdminServiceImpl(PlatformMapper db) {
        this.db = db;
    }

    @Override
    public Object overview() {
        return Map.of(
                "users",
                db.count("SELECT COUNT(*) FROM sys_user WHERE role='STUDENT'"),
                "questions",
                db.count("SELECT COUNT(*) FROM question"),
                "resources",
                db.count("SELECT COUNT(*) FROM learning_resource"),
                "pendingContent",
                db.count("SELECT COUNT(*) FROM community_post WHERE status='PENDING'"));
    }

    @Override
    public Object students() {
        return db.list(
                "SELECT u.id,u.display_name AS name,u.school,u.major,COALESCE(SUM(s.duration_minutes),0) AS studyMinutes,COALESCE(SUM(s.question_count),0) AS questionCount FROM sys_user u LEFT JOIN study_record s ON s.user_id=u.id WHERE u.role='STUDENT' GROUP BY u.id ORDER BY studyMinutes DESC LIMIT 100");
    }

    @Override
    public Object users() {
        return db.list(
                "SELECT id,email,display_name AS name,school,major,role,enabled,created_at AS createdAt FROM sys_user ORDER BY id DESC LIMIT 200");
    }

    @Override
    public Object createQuestion(Map<String, Object> q) {
        long id =
                db.insert(
                        "INSERT INTO question(category_id,stem,option_a,option_b,option_c,option_d,answer,explanation,difficulty,source,status) VALUES(?,?,?,?,?,?,?,?,?,?,?)",
                        positive(q, "categoryId"),
                        text(q, "stem", 5000),
                        text(q, "optionA", 2000),
                        text(q, "optionB", 2000),
                        text(q, "optionC", 2000),
                        text(q, "optionD", 2000),
                        answer(q),
                        text(q, "explanation", 10000),
                        2,
                        "管理员录入",
                        questionStatus(q));
        return Map.of("id", id);
    }

    @Override
    public Object moderate(long id, String status) {
        if (!Set.of("PUBLISHED", "HIDDEN", "PENDING").contains(status))
            throw new IllegalArgumentException("审核状态无效");
        if (db.update("UPDATE community_post SET status=? WHERE id=?", status, id) == 0)
            throw new IllegalArgumentException("帖子不存在");
        return Map.of("status", status);
    }

    @Override
    public Object questions() {
        return db.list(
                "SELECT id,category_id AS categoryId,stem,option_a AS optionA,option_b AS optionB,option_c AS optionC,option_d AS optionD,answer,explanation,difficulty,status FROM question ORDER BY id DESC LIMIT 200");
    }

    @Override
    public Object updateQuestion(long id, Map<String, Object> q) {
        String status = questionStatus(q);
        int changed =
                db.update(
                        "UPDATE question SET category_id=?,stem=?,option_a=?,option_b=?,option_c=?,option_d=?,answer=?,explanation=?,status=? WHERE id=?",
                        positive(q, "categoryId"),
                        text(q, "stem", 5000),
                        text(q, "optionA", 2000),
                        text(q, "optionB", 2000),
                        text(q, "optionC", 2000),
                        text(q, "optionD", 2000),
                        answer(q),
                        text(q, "explanation", 10000),
                        status,
                        id);
        if (changed == 0) throw new IllegalArgumentException("题目不存在");
        return Map.of("updated", true);
    }

    @Override
    @Transactional
    public Object batchQuestions(List<Map<String, Object>> items) {
        if (items == null || items.isEmpty() || items.size() > 100)
            throw new IllegalArgumentException("每次需导入 1 至 100 道题");
        for (var item : items) createQuestion(item);
        return Map.of("imported", items.size());
    }

    @Override
    public Object resources() {
        return db.list(
                "SELECT id,title,description,resource_type AS resourceType,subject,file_url AS fileUrl,status FROM learning_resource ORDER BY id DESC LIMIT 200");
    }

    @Override
    public Object createResource(Map<String, Object> b) {
        long id =
                db.insert(
                        "INSERT INTO learning_resource(title,description,resource_type,subject,file_url,status) VALUES(?,?,?,?,?,?)",
                        text(b, "title", 200),
                        text(b, "description", 5000),
                        resourceType(b),
                        text(b, "subject", 40),
                        optional(b, "fileUrl", 500),
                        resourceStatus(b));
        return Map.of("id", id);
    }

    @Override
    public Object updateResource(long id, Map<String, Object> b) {
        int changed =
                db.update(
                        "UPDATE learning_resource SET title=?,description=?,resource_type=?,subject=?,file_url=?,status=? WHERE id=?",
                        text(b, "title", 200),
                        text(b, "description", 5000),
                        resourceType(b),
                        text(b, "subject", 40),
                        optional(b, "fileUrl", 500),
                        resourceStatus(b),
                        id);
        if (changed == 0) throw new IllegalArgumentException("资料不存在");
        return Map.of("updated", true);
    }

    @Override
    public Object setUserEnabled(long id, boolean enabled) {
        var rows = db.list("SELECT email,role FROM sys_user WHERE id=?", id);
        if (rows.isEmpty()) throw new IllegalArgumentException("用户不存在");
        if ("admin".equals(rows.get(0).get("email")))
            throw new IllegalArgumentException("不能停用内置管理员");
        db.update("UPDATE sys_user SET enabled=? WHERE id=?", enabled ? 1 : 0, id);
        return Map.of("enabled", enabled);
    }

    @Override
    public Object pendingPosts() {
        return db.list(
                "SELECT p.id,p.title,p.body,p.category,p.created_at AS createdAt,u.display_name AS author FROM community_post p JOIN sys_user u ON u.id=p.user_id WHERE p.status='PENDING' ORDER BY p.id DESC LIMIT 100");
    }

    private String text(Map<String, Object> b, String key, int max) {
        String v = String.valueOf(b.getOrDefault(key, "")).trim();
        if (v.isBlank() || v.length() > max) throw new IllegalArgumentException(key + "长度不正确");
        return v;
    }

    private String optional(Map<String, Object> b, String key, int max) {
        String v = String.valueOf(b.getOrDefault(key, "")).trim();
        if (v.length() > max) throw new IllegalArgumentException(key + "长度过长");
        return v.isBlank() ? null : v;
    }

    private long positive(Map<String, Object> b, String key) {
        try {
            long v = Long.parseLong(String.valueOf(b.get(key)));
            if (v > 0) return v;
        } catch (Exception ignored) {
        }
        throw new IllegalArgumentException(key + "无效");
    }

    private String answer(Map<String, Object> b) {
        String v = text(b, "answer", 1).toUpperCase();
        if (!Set.of("A", "B", "C", "D").contains(v)) throw new IllegalArgumentException("答案无效");
        return v;
    }

    private String questionStatus(Map<String, Object> b) {
        String v = text(b, "status", 20);
        if (!Set.of("PUBLISHED", "HIDDEN").contains(v))
            throw new IllegalArgumentException("题目状态无效");
        return v;
    }

    private String resourceType(Map<String, Object> b) {
        String v = text(b, "resourceType", 24);
        if (!Set.of("VIDEO", "DOCUMENT").contains(v)) throw new IllegalArgumentException("资料类型无效");
        return v;
    }

    private String resourceStatus(Map<String, Object> b) {
        String v = text(b, "status", 20);
        if (!Set.of("PUBLISHED", "HIDDEN").contains(v))
            throw new IllegalArgumentException("资料状态无效");
        return v;
    }
}
