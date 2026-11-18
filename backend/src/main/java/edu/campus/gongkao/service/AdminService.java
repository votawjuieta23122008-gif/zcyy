package edu.campus.gongkao.service;

import java.util.Map;
public interface AdminService { Object overview(); Object students(); Object users(); Object createQuestion(Map<String,Object> body); Object moderate(long id,String status);
    Object questions(); Object updateQuestion(long id,Map<String,Object> body); Object batchQuestions(java.util.List<Map<String,Object>> body); Object resources(); Object createResource(Map<String,Object> body); Object updateResource(long id,Map<String,Object> body); Object setUserEnabled(long id,boolean enabled); Object pendingPosts(); }
