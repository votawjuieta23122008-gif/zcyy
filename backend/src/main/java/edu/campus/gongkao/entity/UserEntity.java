package edu.campus.gongkao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;

@TableName("sys_user")
public class UserEntity {
    @TableId(type = IdType.AUTO) public Long id;
    public String email, passwordHash, displayName, phone, school, major, recoveryEmail, role, examTarget, targetArea, dailyGoal;
    public LocalDate targetDate;
    public Integer enabled, tokenVersion;
}
