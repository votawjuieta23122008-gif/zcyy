INSERT INTO question_category(id,name,parent_id,subject,sort_order) VALUES
(1,'言语理解',NULL,'行测',1),(2,'判断推理',NULL,'行测',2),(3,'数量关系',NULL,'行测',3),
(4,'资料分析',NULL,'行测',4),(5,'常识判断',NULL,'行测',5),(6,'申论写作',NULL,'申论',6)
ON DUPLICATE KEY UPDATE id=id;
INSERT INTO question(id,category_id,stem,option_a,option_b,option_c,option_d,answer,explanation,difficulty,source) VALUES
(1,1,'只有不断完善基层治理体系，才能更好地回应群众关切。由此可以推出：','完善基层治理体系，就能回应群众关切','如果基层治理体系没有不断完善，就不能更好地回应群众关切','回应群众关切是完善基层治理体系的唯一目的','基层治理体系完善与否，与群众关切无关','B','“只有 A，才 B”表示 B 能推出 A，逆否命题是非 A 能推出非 B。',2,'平台原创演示题'),
(2,2,'某高校调查发现，参加每周复盘的学生，阶段测验成绩普遍有所提升。以下哪项最能支持复盘有助于提升成绩？','参加复盘的学生平均学习时间更长','部分未参加复盘的学生成绩也提升了','控制基础水平和学习时长后，复盘组进步仍更明显','复盘活动受到多数学生欢迎','C','控制其他可能因素后，复盘组进步仍更明显，能更有力地支持复盘与成绩提升相关。',2,'平台原创演示题')
ON DUPLICATE KEY UPDATE id=id;
INSERT INTO paper(id,title,exam_type,exam_year,region,question_count,duration_minutes) VALUES
(1,'国考行测示例题卷（平台原创题）','国家公务员',2025,'全国',2,120),
(2,'江苏省考行测示例题卷（平台原创题）','江苏省考',2025,'江苏',2,120)
ON DUPLICATE KEY UPDATE id=id;
INSERT INTO paper_question(paper_id,question_id,sort_order) VALUES (1,1,1),(1,2,2),(2,2,1),(2,1,2)
ON DUPLICATE KEY UPDATE sort_order=paper_question.sort_order;
INSERT INTO learning_resource(id,title,description,resource_type,subject,author_id) VALUES
(1,'行测高频考点精讲','系统梳理五大模块核心考点，配合例题巩固。','VIDEO','行测',NULL),
(2,'申论规范表达与素材积累','从材料阅读到规范表达，建立申论写作素材库。','DOCUMENT','申论',NULL),
(3,'判断推理方法技巧课','图形、定义、类比与逻辑判断专项提升。','VIDEO','行测',NULL),
(4,'国考面试结构化答题指南','了解常见题型，搭建清晰完整的答题框架。','DOCUMENT','面试',NULL)
ON DUPLICATE KEY UPDATE id=id;
INSERT INTO community_post(id,user_id,title,body,category,status)
SELECT 1,id,'资料分析的速算技巧，大家平时怎么练？','最近在练习增长率和比重类题目，计算速度总是跟不上。想请教一下大家平时有什么好用的估算方法？','行测讨论','PUBLISHED'
FROM sys_user WHERE email='demo-user@example.test' AND role='STUDENT'
ON DUPLICATE KEY UPDATE community_post.id=community_post.id;
INSERT INTO community_post(id,user_id,title,body,category,status)
SELECT 2,id,'分享我的国考备考时间安排（在校生版）','整理了边上课边备考的日程安排，希望能给同样在校备考的同学一些参考。','经验分享','PUBLISHED'
FROM sys_user WHERE email='demo-user@example.test' AND role='STUDENT'
ON DUPLICATE KEY UPDATE community_post.id=community_post.id;
