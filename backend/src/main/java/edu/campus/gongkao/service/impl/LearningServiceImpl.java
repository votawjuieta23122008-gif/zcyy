package edu.campus.gongkao.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;

import edu.campus.gongkao.cache.PlatformCache;
import edu.campus.gongkao.dto.AnswerRequest;
import edu.campus.gongkao.dto.PostRequest;
import edu.campus.gongkao.dto.ReplyRequest;
import edu.campus.gongkao.dto.TaskRequest;
import edu.campus.gongkao.mapper.PlatformMapper;
import edu.campus.gongkao.service.LearningService;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

@Service
public class LearningServiceImpl implements LearningService {
    private static final String WRITING_CATEGORY = "申论写作";
    private final PlatformMapper db;
    private final PlatformCache cache;

    public LearningServiceImpl(PlatformMapper db, PlatformCache cache) {
        this.db = db;
        this.cache = cache;
    }

    private long uid(Authentication a) {
        return ((Number) db.one("SELECT id FROM sys_user WHERE email=?", a.getName()).get("id"))
                .longValue();
    }

    private int limit(int size) {
        return Math.max(1, Math.min(size, 100));
    }

    @Override
    public Object categories(boolean practiceOnly) {
        String select = "SELECT id,name,parent_id AS parentId,subject FROM question_category";
        return cache.getOrLoad(
                practiceOnly ? "question:practice-categories" : "question:categories",
                Duration.ofMinutes(10),
                new TypeReference<List<Map<String, Object>>>() {},
                () -> practiceOnly
                        ? db.list(select + " WHERE name<>? ORDER BY sort_order", WRITING_CATEGORY)
                        : db.list(select + " ORDER BY sort_order"));
    }

    @Override
    public Object questions(int page, int size, Long categoryId, String keyword) {
        int n = limit(size), off = Math.max(0, page - 1) * n;
        String w = " WHERE q.status='PUBLISHED' AND q.category_id NOT IN (SELECT id FROM question_category WHERE name=?)";
        List<Object> a = new ArrayList<>();
        a.add(WRITING_CATEGORY);
        if (categoryId != null) {
            w += " AND q.category_id=?";
            a.add(categoryId);
        }
        if (keyword != null && !keyword.isBlank()) {
            w += " AND q.stem LIKE ?";
            a.add("%" + keyword.trim() + "%");
        }
        int total =
                Objects.requireNonNullElse(
                        db.count("SELECT COUNT(*) FROM question q" + w, a.toArray()), 0);
        a.add(n);
        a.add(off);
        return Map.of(
                "records",
                db.list(
                        "SELECT q.id,q.category_id AS categoryId,c.name AS categoryName,q.stem,q.option_a AS optionA,q.option_b AS optionB,q.option_c AS optionC,q.option_d AS optionD,q.difficulty,q.source FROM question q JOIN question_category c ON c.id=q.category_id"
                                + w
                                + " ORDER BY q.id LIMIT ? OFFSET ?",
                        a.toArray()),
                "total",
                total,
                "page",
                page,
                "size",
                n);
    }

    @Override
    public Object question(long id) {
        try {
            return db.one(
                    "SELECT q.id,q.category_id AS categoryId,c.name AS categoryName,q.stem,q.option_a AS optionA,q.option_b AS optionB,q.option_c AS optionC,q.option_d AS optionD,q.difficulty FROM question q JOIN question_category c ON c.id=q.category_id WHERE q.id=? AND q.status='PUBLISHED'",
                    id);
        } catch (EmptyResultDataAccessException e) {
            throw new IllegalArgumentException("题目不存在");
        }
    }

    @Override
    public Object papers(int page, int size) {
        int n = limit(size);
        return db.list(
                "SELECT id,title,exam_type AS examType,exam_year AS examYear,region,question_count AS questionCount,duration_minutes AS durationMinutes FROM paper WHERE status='PUBLISHED' ORDER BY exam_year DESC,id DESC LIMIT ? OFFSET ?",
                n,
                Math.max(0, page - 1) * n);
    }

    @Override
    public Object paperQuestions(long paperId) {
        if (Objects.requireNonNullElse(
                        db.count(
                                "SELECT COUNT(*) FROM paper WHERE id=? AND status='PUBLISHED'",
                                paperId),
                        0)
                == 0) throw new IllegalArgumentException("试卷不存在");
        return Map.of(
                "records",
                db.list(
                        "SELECT q.id,q.category_id AS categoryId,c.name AS categoryName,q.stem,q.option_a AS optionA,q.option_b AS optionB,q.option_c AS optionC,q.option_d AS optionD,q.difficulty FROM paper_question pq JOIN question q ON q.id=pq.question_id JOIN question_category c ON c.id=q.category_id WHERE pq.paper_id=? AND q.status='PUBLISHED' ORDER BY pq.sort_order,q.id",
                        paperId));
    }

    @Override
    public Object resources(String subject, String keyword) {
        String q =
                "SELECT id,title,description,resource_type AS resourceType,subject,file_url AS fileUrl,cover_url AS coverUrl FROM learning_resource WHERE status='PUBLISHED'";
        List<Object> a = new ArrayList<>();
        if (subject != null && !subject.isBlank()) {
            q += " AND subject=?";
            a.add(subject);
        }
        if (keyword != null && !keyword.isBlank()) {
            q += " AND title LIKE ?";
            a.add("%" + keyword.trim() + "%");
        }
        return db.list(q + " ORDER BY id DESC", a.toArray());
    }

    @Override
    public Object today(Authentication a) {
        return db.list(
                "SELECT id,title,subject,task_date AS taskDate,estimated_minutes AS estimatedMinutes,completed,completed_at AS completedAt FROM plan_task WHERE user_id=? AND task_date=CURDATE() ORDER BY sort_order,id",
                uid(a));
    }

    @Override
    public Object plans(Authentication a) {
        return db.list(
                "SELECT id,title,start_date AS startDate,target_date AS targetDate,daily_goal_minutes AS dailyGoalMinutes,status FROM study_plan WHERE user_id=? ORDER BY id DESC",
                uid(a));
    }

    @Override
    public Object practiceSessions(Authentication a) {
        return db.list(
                """
                SELECT s.id, s.mode, s.total_count AS totalCount, s.correct_count AS correctCount,
                       s.started_at AS startedAt, s.finished_at AS finishedAt, p.title AS paperTitle
                FROM practice_session s LEFT JOIN paper p ON p.id=s.paper_id
                WHERE s.user_id=? ORDER BY s.started_at DESC, s.id DESC LIMIT 50
                """,
                uid(a));
    }

    @Override
    @Transactional(readOnly = true)
    public Object practiceSessionAnalysis(long sessionId, Authentication a) {
        var session = requirePracticeSession(sessionId, uid(a), false);
        if ("PAPER".equals(session.get("mode")) && session.get("finished_at") == null) {
            throw new IllegalArgumentException("交卷后才能查看试卷解析");
        }
        return buildPracticeAnalysis(session);
    }

    @Override
    @Transactional
    public Object startPaper(long paperId, Authentication a) {
        var rows =
                db.list(
                        "SELECT duration_minutes AS durationMinutes FROM paper WHERE id=? AND status='PUBLISHED'",
                        paperId);
        if (rows.isEmpty()) throw new IllegalArgumentException("试卷不存在");
        long user = uid(a);
        db.update(
                "UPDATE practice_session SET finished_at=CURRENT_TIMESTAMP WHERE user_id=? AND mode='PAPER' AND finished_at IS NULL",
                user);
        long id =
                db.insert(
                        "INSERT INTO practice_session(user_id,paper_id,mode) VALUES(?,?,'PAPER')",
                        user,
                        paperId);
        return Map.of(
                "sessionId",
                id,
                "durationMinutes",
                rows.get(0).get("durationMinutes"),
                "startedAt",
                db.one("SELECT started_at AS startedAt FROM practice_session WHERE id=?", id)
                        .get("startedAt"));
    }

    @Override
    @Transactional(readOnly = true)
    public Object activePaper(Authentication a) {
        long user = uid(a);
        var rows =
                db.list(
                        "SELECT s.id AS sessionId,s.paper_id AS paperId,s.started_at AS startedAt,s.total_count AS answeredCount,p.title,p.duration_minutes AS durationMinutes FROM practice_session s JOIN paper p ON p.id=s.paper_id WHERE s.user_id=? AND s.mode='PAPER' AND s.finished_at IS NULL ORDER BY s.id DESC LIMIT 1",
                        user);
        if (rows.isEmpty()) return Map.of();

        var session = new LinkedHashMap<>(rows.get(0));
        session.put("answers", db.list(
                "SELECT question_id AS questionId, selected_answer AS selectedAnswer "
                        + "FROM practice_answer WHERE session_id=? AND user_id=?",
                session.get("sessionId"), user));
        return session;
    }

    @Override
    @Transactional
    public Object finishPaper(long sessionId, Authentication a) {
        var session = requirePracticeSession(sessionId, uid(a), true);
        if (!"PAPER".equals(session.get("mode"))) {
            throw new IllegalArgumentException("试卷练习不存在");
        }
        db.update(
                "UPDATE practice_session SET finished_at=COALESCE(finished_at,CURRENT_TIMESTAMP) WHERE id=?",
                sessionId);
        return buildPracticeAnalysis(session);
    }

    private Map<String, Object> requirePracticeSession(long sessionId, long user, boolean lock) {
        String sql = """
                SELECT s.id, s.mode, s.paper_id, s.total_count, s.correct_count, s.finished_at,
                       (SELECT p.title FROM paper p WHERE p.id=s.paper_id) AS paperTitle
                FROM practice_session s WHERE s.id=? AND s.user_id=?
                """;
        var sessions = db.list(lock ? sql + " FOR UPDATE" : sql, sessionId, user);
        if (sessions.isEmpty()) throw new IllegalArgumentException("练习记录不存在");
        return sessions.get(0);
    }

    private Map<String, Object> buildPracticeAnalysis(Map<String, Object> session) {
        boolean paper = "PAPER".equals(session.get("mode"));
        var details = paper
                ? db.list(
                        """
                        SELECT ROW_NUMBER() OVER (ORDER BY pq.sort_order, q.id) AS questionNumber,
                               c.name AS categoryName,
                               q.stem, q.option_a AS optionA, q.option_b AS optionB,
                               q.option_c AS optionC, q.option_d AS optionD,
                               a.selected_answer AS selectedAnswer, q.answer, q.explanation,
                               a.is_correct AS correct
                        FROM paper_question pq
                        JOIN question q ON q.id=pq.question_id
                        LEFT JOIN question_category c ON c.id=q.category_id
                        LEFT JOIN practice_answer a ON a.question_id=q.id AND a.session_id=?
                        WHERE pq.paper_id=? AND (q.status='PUBLISHED' OR a.question_id IS NOT NULL)
                        ORDER BY pq.sort_order, q.id
                        """,
                        session.get("id"),
                        session.get("paper_id"))
                : db.list(
                        """
                        SELECT ROW_NUMBER() OVER (ORDER BY a.id) AS questionNumber,
                               c.name AS categoryName,
                               q.stem, q.option_a AS optionA, q.option_b AS optionB,
                               q.option_c AS optionC, q.option_d AS optionD,
                               a.selected_answer AS selectedAnswer, q.answer, q.explanation,
                               a.is_correct AS correct
                        FROM practice_answer a JOIN question q ON q.id=a.question_id
                        LEFT JOIN question_category c ON c.id=q.category_id
                        WHERE a.session_id=? ORDER BY a.id
                        """,
                        session.get("id"));
        return Map.of(
                "sessionId", session.get("id"),
                "mode", session.get("mode"),
                "title", Objects.toString(session.get("paperTitle"), paper ? "试卷" : "专项练习"),
                "totalCount",
                details.size(),
                "answeredCount",
                session.get("total_count"),
                "correctCount",
                session.get("correct_count"),
                "details",
                details);
    }

    @Override
    public Object summary(Authentication a) {
        long id = uid(a);
        Map<String, Object> totals = new LinkedHashMap<>();
        totals.putAll(
                db.one(
                        "SELECT COALESCE(SUM(duration_minutes),0) AS durationMinutes FROM study_record WHERE user_id=?",
                        id));
        totals.putAll(
                db.one(
                        "SELECT COUNT(*) AS questionCount,COALESCE(SUM(is_correct),0) AS correctCount FROM practice_answer WHERE user_id=?",
                        id));
        totals.putAll(
                db.one(
                        "SELECT COUNT(*) AS taskCount,COALESCE(SUM(completed),0) AS completedTaskCount,COALESCE(SUM(IF(completed=1,estimated_minutes,0)),0) AS completedTaskMinutes FROM plan_task WHERE user_id=?",
                        id));
        List<?> trend =
                db.list(
                        "SELECT activityDate AS recordDate,SUM(durationMinutes) AS durationMinutes,SUM(completedTaskMinutes) AS completedTaskMinutes,SUM(questionCount) AS questionCount,SUM(correctCount) AS correctCount FROM ("
                                + "SELECT record_date AS activityDate,duration_minutes AS durationMinutes,0 AS completedTaskMinutes,0 AS questionCount,0 AS correctCount FROM study_record WHERE user_id=? AND record_date>=DATE_SUB(CURDATE(),INTERVAL 6 DAY) "
                                + "UNION ALL SELECT DATE(completed_at),0,estimated_minutes,0,0 FROM plan_task WHERE user_id=? AND completed=1 AND completed_at>=DATE_SUB(CURDATE(),INTERVAL 6 DAY) "
                                + "UNION ALL SELECT DATE(answered_at),0,0,1,is_correct FROM practice_answer WHERE user_id=? AND answered_at>=DATE_SUB(CURDATE(),INTERVAL 6 DAY)"
                                + ") activity GROUP BY activityDate ORDER BY activityDate",
                        id,
                        id,
                        id);
        List<?> weak =
                db.list(
                        "SELECT c.name AS categoryName,COUNT(*) AS answered,SUM(a.is_correct) AS correct,ROUND(SUM(a.is_correct)*100/COUNT(*),1) AS accuracy FROM practice_answer a JOIN question q ON q.id=a.question_id JOIN question_category c ON c.id=q.category_id WHERE a.user_id=? GROUP BY c.id,c.name ORDER BY accuracy ASC",
                        id);
        return Map.of("totals", totals, "trend", trend, "weakAreas", weak);
    }

    @Override
    @Transactional
    public Object answer(AnswerRequest request, Authentication a) {
        long user = uid(a), qid = request.questionId();
        String selected = request.selectedAnswer();
        Map<String, Object> q;
        try {
            q =
                    db.one(
                            "SELECT answer,explanation FROM question WHERE id=? AND status='PUBLISHED'",
                            qid);
        } catch (EmptyResultDataAccessException e) {
            throw new IllegalArgumentException("题目不存在");
        }
        boolean correct = String.valueOf(q.get("answer")).equals(selected);
        Long sessionId = request.sessionId();
        Long paperId = request.paperId();
        long sid;
        if (sessionId != null) {
            sid = sessionId;
            if (db.list(
                    "SELECT s.id FROM practice_session s LEFT JOIN paper p ON p.id=s.paper_id "
                            + "WHERE s.id=? AND s.user_id=? AND s.paper_id<=>? AND "
                            + "(s.mode<>'PAPER' OR (s.finished_at IS NULL AND "
                            + "TIMESTAMPDIFF(SECOND,s.started_at,NOW())<p.duration_minutes*60)) FOR UPDATE",
                    sid, user, paperId).isEmpty()) {
                throw new IllegalArgumentException("练习会话不存在或试卷已到时间");
            }
        } else if (paperId != null) throw new IllegalArgumentException("请先开始试卷");
        else
            sid =
                    db.insert(
                            "INSERT INTO practice_session(user_id,mode) VALUES(?,'PRACTICE')",
                            user);
        if (paperId != null
                && Objects.requireNonNullElse(
                                db.count(
                                        "SELECT COUNT(*) FROM paper_question WHERE paper_id=? AND question_id=?",
                                        paperId,
                                        qid),
                                0)
                        == 0) throw new IllegalArgumentException("题目不属于该试卷");
        if (db.count(
                        "SELECT COUNT(*) FROM practice_answer WHERE session_id=? AND question_id=?",
                        sid,
                        qid)
                > 0) throw new IllegalArgumentException("本次练习已提交过该题，请开始新一轮练习");
        db.update(
                "INSERT INTO practice_answer(session_id,user_id,question_id,selected_answer,is_correct) VALUES(?,?,?,?,?)",
                sid,
                user,
                qid,
                selected,
                correct ? 1 : 0);
        db.update(
                "UPDATE practice_session SET total_count=(SELECT COUNT(*) FROM practice_answer WHERE session_id=?),correct_count=(SELECT COALESCE(SUM(is_correct),0) FROM practice_answer WHERE session_id=?) WHERE id=?",
                sid,
                sid,
                sid);
        if (paperId != null) return Map.of("sessionId", sid, "submitted", true);
        return Map.of(
                "sessionId",
                sid,
                "correct",
                correct,
                "answer",
                q.get("answer"),
                "explanation",
                Objects.toString(q.get("explanation"), ""));
    }

    @Override
    public Object toggleTask(long id, Map<String, Boolean> b, Authentication a) {
        boolean done = Boolean.TRUE.equals(b.get("completed"));
        int n =
                db.update(
                        "UPDATE plan_task SET completed=?,completed_at=IF(?,CURRENT_TIMESTAMP,NULL) WHERE id=? AND user_id=?",
                        done ? 1 : 0,
                        done,
                        id,
                        uid(a));
        if (n == 0) throw new IllegalArgumentException("任务不存在");
        return Map.of("completed", done);
    }

    @Override
    public Object posts(int page, int size) {
        int n = limit(size);
        return db.list(
                "SELECT p.id,p.title,p.body,p.category,p.created_at AS createdAt,u.display_name AS author,(SELECT COUNT(*) FROM community_reply r WHERE r.post_id=p.id AND r.status='PUBLISHED') AS replyCount FROM community_post p JOIN sys_user u ON u.id=p.user_id WHERE p.status='PUBLISHED' ORDER BY p.created_at DESC LIMIT ? OFFSET ?",
                n,
                Math.max(0, page - 1) * n);
    }

    @Override
    public Object postReplies(long postId) {
        if (Objects.requireNonNullElse(
                        db.count(
                                "SELECT COUNT(*) FROM community_post WHERE id=? AND status='PUBLISHED'",
                                postId),
                        0)
                == 0) throw new IllegalArgumentException("帖子不存在");
        return db.list(
                "SELECT r.id,r.body,r.created_at AS createdAt,u.display_name AS author FROM community_reply r JOIN sys_user u ON u.id=r.user_id WHERE r.post_id=? AND r.status='PUBLISHED' ORDER BY r.created_at,r.id",
                postId);
    }

    @Override
    public Object createPost(PostRequest b, Authentication a) {
        long id =
                db.insert(
                        "INSERT INTO community_post(user_id,title,body,category,status) VALUES(?,?,?,?,'PENDING')",
                        uid(a),
                        b.title().trim(),
                        b.body().trim(),
                        b.category().trim());
        return Map.of("id", id, "status", "PENDING");
    }

    @Override
    public Object reply(long id, ReplyRequest b, Authentication a) {
        if (Objects.requireNonNullElse(
                        db.count(
                                "SELECT COUNT(*) FROM community_post WHERE id=? AND status='PUBLISHED'",
                                id),
                        0)
                == 0) throw new IllegalArgumentException("帖子不存在");
        db.update(
                "INSERT INTO community_reply(post_id,user_id,body) VALUES(?,?,?)",
                id,
                uid(a),
                b.body().trim());
        return Map.of("created", true);
    }

    @Override
    public Object createTask(long planId, TaskRequest r, Authentication a) {
        long user = uid(a);
        int exists =
                Objects.requireNonNullElse(
                        db.count(
                                "SELECT COUNT(*) FROM study_plan WHERE id=? AND user_id=?",
                                planId,
                                user),
                        0);
        if (exists == 0) throw new IllegalArgumentException("备考计划不存在");
        LocalDate date;
        try {
            date = LocalDate.parse(r.taskDate());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("任务日期格式不正确");
        }
        long id =
                db.insert(
                        "INSERT INTO plan_task(plan_id,user_id,title,subject,task_date,estimated_minutes) VALUES(?,?,?,?,?,?)",
                        planId,
                        user,
                        r.title().trim(),
                        r.subject() == null ? null : r.subject().trim(),
                        date,
                        r.estimatedMinutes() == null ? 30 : r.estimatedMinutes());
        return Map.of("id", id, "created", true);
    }

    @Override
    public Object favorite(long resourceId, Authentication a) {
        long user = uid(a);
        if (Objects.requireNonNullElse(
                        db.count(
                                "SELECT COUNT(*) FROM learning_resource WHERE id=? AND status='PUBLISHED'",
                                resourceId),
                        0)
                == 0) throw new IllegalArgumentException("资料不存在");
        int n =
                Objects.requireNonNullElse(
                        db.count(
                                "SELECT COUNT(*) FROM resource_favorite WHERE user_id=? AND resource_id=?",
                                user,
                                resourceId),
                        0);
        if (n > 0)
            db.update(
                    "DELETE FROM resource_favorite WHERE user_id=? AND resource_id=?",
                    user,
                    resourceId);
        else
            db.update(
                    "INSERT IGNORE INTO resource_favorite(user_id,resource_id) VALUES(?,?)",
                    user,
                    resourceId);
        return Map.of("favorited", n == 0);
    }

    @Override
    public Object resourceFavorites(Authentication a) {
        return db.list("SELECT resource_id FROM resource_favorite WHERE user_id=?", uid(a)).stream()
                .map(row -> row.get("resource_id"))
                .toList();
    }

    @Override
    public Object marks(Authentication a) {
        return db.list(
                "SELECT question_id AS questionId,mark_type AS markType FROM user_question_mark WHERE user_id=?",
                uid(a));
    }

    @Override
    public Object mark(long questionId, String type, Authentication a) {
        String t = markType(type);
        if (Objects.requireNonNullElse(
                        db.count(
                                "SELECT COUNT(*) FROM question WHERE id=? AND status='PUBLISHED'",
                                questionId),
                        0)
                == 0) throw new IllegalArgumentException("题目不存在");
        db.update(
                "INSERT IGNORE INTO user_question_mark(user_id,question_id,mark_type) VALUES(?,?,?)",
                uid(a),
                questionId,
                t);
        return Map.of("marked", true);
    }

    @Override
    public Object unmark(long questionId, String type, Authentication a) {
        db.update(
                "DELETE FROM user_question_mark WHERE user_id=? AND question_id=? AND mark_type=?",
                uid(a),
                questionId,
                markType(type));
        return Map.of("marked", false);
    }

    private String markType(String type) {
        String t = type.toUpperCase();
        if (!List.of("FAVORITE", "WRONG").contains(t)) throw new IllegalArgumentException("标记类型无效");
        return t;
    }
}
