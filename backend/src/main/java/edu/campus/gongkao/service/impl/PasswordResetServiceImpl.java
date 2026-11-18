package edu.campus.gongkao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import edu.campus.gongkao.common.PasswordResetUnavailableException;
import edu.campus.gongkao.dto.PasswordResetConfirmRequest;
import edu.campus.gongkao.dto.PasswordResetRequest;
import edu.campus.gongkao.entity.UserEntity;
import edu.campus.gongkao.mapper.UserMapper;
import edu.campus.gongkao.service.PasswordResetService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

@Service
public class PasswordResetServiceImpl implements PasswordResetService {
    private static final Duration CODE_TTL = Duration.ofMinutes(10);
    private static final Duration SEND_INTERVAL = Duration.ofSeconds(60);
    private static final int MAX_ATTEMPTS = 5;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final DefaultRedisScript<Long> CONSUME_CODE = new DefaultRedisScript<>(
        "if redis.call('GET',KEYS[1]) == ARGV[1] then return redis.call('DEL',KEYS[1]) else return 0 end",
        Long.class
    );

    private final UserMapper users;
    private final PasswordEncoder encoder;
    private final StringRedisTemplate redis;
    private final ObjectProvider<JavaMailSender> mailSenders;
    private final String mailHost;
    private final String from;

    public PasswordResetServiceImpl(UserMapper users, PasswordEncoder encoder, StringRedisTemplate redis,
                                    ObjectProvider<JavaMailSender> mailSenders,
                                    @Value("${spring.mail.host:}") String mailHost,
                                    @Value("${app.password-reset.from:}") String from) {
        this.users = users;
        this.encoder = encoder;
        this.redis = redis;
        this.mailSenders = mailSenders;
        this.mailHost = mailHost;
        this.from = from;
    }

    @Override
    public void requestCode(PasswordResetRequest request) {
        JavaMailSender sender = mailSenders.getIfAvailable();
        if (mailHost.isBlank() || from.isBlank() || sender == null)
            throw new PasswordResetUnavailableException("邮件服务尚未配置，请联系管理员设置 SMTP");

        String account = normalize(request.account());
        UserEntity user = find(account, request.role());
        if (user == null) return;
        String recipient = "ADMIN".equals(user.role) ? user.recoveryEmail : user.email;
        if (recipient == null || !recipient.contains("@"))
            throw new IllegalArgumentException("该管理员账号尚未绑定找回邮箱，请联系系统维护人员");

        String rateKey = key("rate", request.role(), account);
        if (!Boolean.TRUE.equals(redisCall(() -> redis.opsForValue().setIfAbsent(rateKey, "1", SEND_INTERVAL))))
            throw new IllegalArgumentException("发送过于频繁，请 60 秒后重试");
        String codeKey = key("code", request.role(), account);
        String attemptsKey = key("attempts", request.role(), account);
        String code = String.format(Locale.ROOT, "%06d", RANDOM.nextInt(1_000_000));
        try {
            redisCall(() -> { redis.opsForValue().set(codeKey, encoder.encode(code), CODE_TTL); redis.delete(attemptsKey); return true; });
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(from);
            mail.setTo(recipient);
            mail.setSubject("知行平台密码重置验证码");
            mail.setText("本次密码重置验证码为：" + code + "\n验证码 10 分钟内有效，请勿告知他人。若非本人操作，请忽略此邮件。");
            sender.send(mail);
        } catch (MailException | PasswordResetUnavailableException ex) {
            redisCall(() -> { redis.delete(List.of(rateKey, codeKey)); return true; });
            throw new PasswordResetUnavailableException("验证码发送失败，请检查邮件服务配置后重试");
        }
    }

    @Override
    public void resetPassword(PasswordResetConfirmRequest request) {
        String account = normalize(request.account());
        String codeKey = key("code", request.role(), account);
        String attemptsKey = key("attempts", request.role(), account);
        Long attempts = redisCall(() -> redis.opsForValue().increment(attemptsKey));
        if (attempts != null && attempts == 1) redisCall(() -> redis.expire(attemptsKey, CODE_TTL));
        if (attempts == null || attempts > MAX_ATTEMPTS) {
            redisCall(() -> { redis.delete(codeKey); return true; });
            throw new IllegalArgumentException("验证码尝试次数过多，请重新获取");
        }

        String stored = redisCall(() -> redis.opsForValue().get(codeKey));
        if (stored == null || !encoder.matches(request.code(), stored))
            throw new IllegalArgumentException("验证码无效或已过期");
        UserEntity user = find(account, request.role());
        if (user == null) throw new IllegalArgumentException("验证码无效或已过期");
        if (encoder.matches(request.newPassword(), user.passwordHash))
            throw new IllegalArgumentException("新密码不能与原密码相同");
        Long consumed = redisCall(() -> redis.execute(CONSUME_CODE, List.of(codeKey), stored));
        if (consumed == null || consumed != 1)
            throw new IllegalArgumentException("验证码无效或已过期");

        int changed = users.update(null, new UpdateWrapper<UserEntity>()
            .eq("id", user.id).eq("password_hash", user.passwordHash)
            .set("password_hash", encoder.encode(request.newPassword()))
            .setSql("token_version=token_version+1"));
        if (changed != 1) throw new IllegalArgumentException("密码状态已变化，请重新获取验证码");
        redisCall(() -> { redis.delete(attemptsKey); return true; });
    }

    private UserEntity find(String account, String role) {
        return users.selectOne(new QueryWrapper<UserEntity>()
            .eq("email", account).eq("role", role).eq("enabled", 1));
    }
    private String normalize(String account) { return account.trim().toLowerCase(Locale.ROOT); }
    private String key(String kind, String role, String account) { return "password-reset:" + kind + ":" + role + ":" + account; }
    private <T> T redisCall(Supplier<T> action) {
        try { return action.get(); }
        catch (DataAccessException ex) { throw new PasswordResetUnavailableException("验证码服务暂时不可用，请稍后重试"); }
    }
}
