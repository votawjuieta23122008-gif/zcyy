USE campus_exam;

-- 旧教师账号降为普通用户，保留账号和学习数据；管理员权限不会自动授予。
UPDATE sys_user SET role = 'STUDENT' WHERE role = 'TEACHER';
