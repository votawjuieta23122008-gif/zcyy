package edu.campus.gongkao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import edu.campus.gongkao.dto.LoginRequest;
import edu.campus.gongkao.dto.RegisterRequest;
import edu.campus.gongkao.entity.UserEntity;
import edu.campus.gongkao.mapper.PlatformMapper;
import edu.campus.gongkao.mapper.UserMapper;
import edu.campus.gongkao.security.JwtService;
import edu.campus.gongkao.service.AuthService;
import edu.campus.gongkao.vo.UserProfileVO;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Map;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserMapper users; private final PlatformMapper mapper; private final PasswordEncoder encoder; private final JwtService jwt;
    public AuthServiceImpl(UserMapper users, PlatformMapper mapper, PasswordEncoder encoder, JwtService jwt) { this.users=users;this.mapper=mapper;this.encoder=encoder;this.jwt=jwt; }
    @Override @Transactional
    public Map<String,Object> register(RegisterRequest r) {
        String email=r.email().trim().toLowerCase();
        if(users.selectCount(new QueryWrapper<UserEntity>().eq("email",email))>0) throw new IllegalArgumentException("该邮箱已注册");
        UserEntity u=new UserEntity();u.email=email;u.passwordHash=encoder.encode(r.password());u.displayName=r.name().trim();u.role="STUDENT";u.enabled=1;u.dailyGoal="3 小时";users.insert(u);
        long planId=mapper.insert("INSERT INTO study_plan(user_id,title,start_date,target_date,daily_goal_minutes) VALUES(?,?,CURDATE(),DATE_ADD(CURDATE(),INTERVAL 128 DAY),180)",u.id,"2026 公考备考计划");
        mapper.update("INSERT INTO plan_task(plan_id,user_id,title,subject,task_date,estimated_minutes,sort_order) VALUES(?,?,?,'行测',CURDATE(),20,1),(?,?,?,'行测',CURDATE(),15,2),(?,?,?,'申论',CURDATE(),10,3)",planId,u.id,"言语理解 · 逻辑填空",planId,u.id,"判断推理 · 图形推理",planId,u.id,"申论素材积累");
        return Map.of("token",jwt.issue(u),"user",UserProfileVO.from(u));
    }
    @Override public Map<String,Object> login(LoginRequest r) {
        UserEntity u=users.selectOne(new QueryWrapper<UserEntity>().eq("email",r.email().trim().toLowerCase()));
        if(u==null||!encoder.matches(r.password(),u.passwordHash)||u.enabled==null||u.enabled!=1) throw new IllegalArgumentException("邮箱或密码错误");
        if(!u.role.equals(r.role())) throw new IllegalArgumentException("账号身份与所选入口不一致，请切换登录身份");
        return Map.of("token",jwt.issue(u),"user",UserProfileVO.from(u));
    }
    @Override public Object currentUser(Authentication a) { return UserProfileVO.from(find(a.getName())); }
    private UserEntity find(String email) { UserEntity u=users.selectOne(new QueryWrapper<UserEntity>().eq("email",email));if(u==null)throw new IllegalArgumentException("用户不存在");return u; }
}
