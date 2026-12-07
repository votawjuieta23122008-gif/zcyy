package edu.campus.gongkao.service;

import org.springframework.security.core.Authentication;
import java.util.Map;
import edu.campus.gongkao.dto.TaskRequest;
import edu.campus.gongkao.dto.AnswerRequest;
import edu.campus.gongkao.dto.PostRequest;
import edu.campus.gongkao.dto.ReplyRequest;

public interface LearningService {
    Object categories(boolean practiceOnly); Object questions(int page,int size,Long categoryId,String keyword); Object question(long id);
    Object papers(int page,int size); Object paperQuestions(long paperId); Object resources(String subject,String keyword);
    Object today(Authentication auth); Object plans(Authentication auth); Object summary(Authentication auth);
    Object practiceSessions(Authentication auth);
    Object practiceSessionAnalysis(long sessionId, Authentication auth);
    Object startPaper(long paperId,Authentication auth); Object activePaper(Authentication auth); Object finishPaper(long sessionId,Authentication auth);
    Object answer(AnswerRequest body,Authentication auth); Object toggleTask(long id,Map<String,Boolean> body,Authentication auth);
    Object posts(int page,int size); Object postReplies(long postId); Object createPost(PostRequest body,Authentication auth); Object reply(long id,ReplyRequest body,Authentication auth);
    Object createTask(long planId,TaskRequest request,Authentication auth); Object favorite(long resourceId,Authentication auth); Object resourceFavorites(Authentication auth);
    Object marks(Authentication auth); Object mark(long questionId,String type,Authentication auth); Object unmark(long questionId,String type,Authentication auth);
}
