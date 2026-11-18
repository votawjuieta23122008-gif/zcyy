USE campus_exam;

-- 补充三个此前为空的客观题模块；按题干判断是否已导入，重复执行不会新增副本。
START TRANSACTION;

INSERT INTO question (category_id, stem, option_a, option_b, option_c, option_d, answer, explanation, difficulty, source)
SELECT 3,
       '某题库将120道练习题按3:2分配给甲、乙两个学习小组，甲组分得多少道？',
       '72道', '60道', '48道', '80道',
       'A', '甲组占总数的3÷(3+2)=3/5，因此分得120×3/5=72道。', 2, '平台原创演示题'
WHERE NOT EXISTS (
    SELECT 1 FROM question WHERE stem='某题库将120道练习题按3:2分配给甲、乙两个学习小组，甲组分得多少道？'
);

INSERT INTO question (category_id, stem, option_a, option_b, option_c, option_d, answer, explanation, difficulty, source)
SELECT 4,
       '某校公考模拟测验第一周报名200人，第二周报名250人。第二周较第一周增长百分之多少？',
       '20%', '25%', '30%', '50%',
       'B', '增长率=(250-200)÷200×100%=25%。', 2, '平台原创演示题'
WHERE NOT EXISTS (
    SELECT 1 FROM question WHERE stem='某校公考模拟测验第一周报名200人，第二周报名250人。第二周较第一周增长百分之多少？'
);

INSERT INTO question (category_id, stem, option_a, option_b, option_c, option_d, answer, explanation, difficulty, source)
SELECT 5,
       '下列能源中，属于可再生能源的是哪一项？',
       '煤炭', '石油', '太阳能', '天然气',
       'C', '太阳能可持续补充；煤炭、石油和天然气属于化石能源。', 1, '平台原创演示题'
WHERE NOT EXISTS (
    SELECT 1 FROM question WHERE stem='下列能源中，属于可再生能源的是哪一项？'
);

COMMIT;
