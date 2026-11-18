package edu.campus.gongkao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import edu.campus.gongkao.dto.ProfileRequest;
import edu.campus.gongkao.dto.ChangePasswordRequest;
import edu.campus.gongkao.entity.UserEntity;
import edu.campus.gongkao.mapper.UserMapper;
import edu.campus.gongkao.service.UserService;
import edu.campus.gongkao.vo.UserProfileVO;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Locale;

@Service
public class UserServiceImpl implements UserService {
    private final UserMapper users;
    private final PasswordEncoder encoder;
    public UserServiceImpl(UserMapper users, PasswordEncoder encoder) { this.users=users; this.encoder=encoder; }
    @Override public UserProfileVO getProfile(Authentication a) { return UserProfileVO.from(find(a.getName())); }
    @Override public UserProfileVO updateProfile(Authentication a, ProfileRequest p) {
        UserEntity user=find(a.getName());
        UpdateWrapper<UserEntity> w=new UpdateWrapper<>();w.eq("email",a.getName());
        if(p.recoveryEmail()!=null && !Objects.equals(p.recoveryEmail().trim().toLowerCase(Locale.ROOT),user.recoveryEmail==null?"":user.recoveryEmail)){
            if(!"ADMIN".equals(user.role))throw new IllegalArgumentException("只有管理员可设置找回邮箱");
            if(p.currentPassword()==null || !encoder.matches(p.currentPassword(),user.passwordHash))throw new IllegalArgumentException("设置找回邮箱时原密码不正确");
            String recovery=p.recoveryEmail().trim().toLowerCase(Locale.ROOT);
            w.set("recovery_email",recovery.isEmpty()?null:recovery);
        }
        if(p.name()!=null)w.set("display_name",p.name().trim());if(p.phone()!=null)w.set("phone",p.phone());if(p.school()!=null)w.set("school",p.school());if(p.major()!=null)w.set("major",p.major());if(p.examTarget()!=null)w.set("exam_target",p.examTarget());if(p.targetArea()!=null)w.set("target_area",p.targetArea());if(p.targetDate()!=null&&!p.targetDate().isBlank())w.set("target_date",LocalDate.parse(p.targetDate()));if(p.dailyGoal()!=null)w.set("daily_goal",p.dailyGoal());
        users.update(null,w);return getProfile(a);
    }
    private UserEntity find(String email) { UserEntity u=users.selectOne(new QueryWrapper<UserEntity>().eq("email",email));if(u==null)throw new IllegalArgumentException("用户不存在");return u; }
    @Override public void changePassword(Authentication a, ChangePasswordRequest r) {
        UserEntity u=find(a.getName());
        if(!encoder.matches(r.oldPassword(),u.passwordHash))throw new IllegalArgumentException("原密码错误");
        if(encoder.matches(r.newPassword(),u.passwordHash))throw new IllegalArgumentException("新密码不能与原密码相同");
        users.update(null,new UpdateWrapper<UserEntity>().eq("id",u.id).set("password_hash",encoder.encode(r.newPassword())).setSql("token_version=token_version+1"));
    }
}
