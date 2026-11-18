package edu.campus.gongkao.service.impl;

import edu.campus.gongkao.dto.PasswordResetConfirmRequest;
import edu.campus.gongkao.dto.PasswordResetRequest;
import edu.campus.gongkao.entity.UserEntity;
import edu.campus.gongkao.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PasswordResetServiceImplTest {
    private UserMapper users;
    private StringRedisTemplate redis;
    private ValueOperations<String,String> values;
    private JavaMailSender mail;
    private PasswordResetServiceImpl service;
    private BCryptPasswordEncoder encoder;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        users = mock(UserMapper.class);
        redis = mock(StringRedisTemplate.class);
        values = mock(ValueOperations.class);
        mail = mock(JavaMailSender.class);
        ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(mail);
        when(redis.opsForValue()).thenReturn(values);
        encoder = new BCryptPasswordEncoder();
        service = new PasswordResetServiceImpl(users, encoder, redis, provider, "smtp.example.test", "sender@example.test");
        UserEntity user = new UserEntity();
        user.id = 7L;
        user.email = "student@example.test";
        user.role = "STUDENT";
        user.enabled = 1;
        user.passwordHash = encoder.encode("old-password");
        when(users.selectOne(any())).thenReturn(user);
    }

    @Test
    void sendsCodeOnlyOnceWithinInterval() {
        when(values.setIfAbsent(anyString(), eq("1"), eq(Duration.ofSeconds(60)))).thenReturn(true, false);
        service.requestCode(new PasswordResetRequest("student@example.test", "STUDENT"));
        var message = org.mockito.ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mail).send(message.capture());
        assertEquals("student@example.test", message.getValue().getTo()[0]);
        assertTrue(message.getValue().getText().matches("(?s).*\\d{6}.*"));
        assertThrows(IllegalArgumentException.class,
            () -> service.requestCode(new PasswordResetRequest("student@example.test", "STUDENT")));
        verifyNoMoreInteractions(mail);
    }

    @Test
    void validCodeChangesPasswordOnce() {
        when(values.increment(anyString())).thenReturn(1L);
        when(values.get(anyString())).thenReturn(encoder.encode("123456"));
        when(redis.execute(any(org.springframework.data.redis.core.script.RedisScript.class), anyList(), any())).thenReturn(1L);
        when(users.update(isNull(), any())).thenReturn(1);
        service.resetPassword(new PasswordResetConfirmRequest("student@example.test", "STUDENT", "123456", "new-password-123"));
        verify(users).update(isNull(), any());
        verify(redis).execute(any(org.springframework.data.redis.core.script.RedisScript.class), anyList(), any());
    }

    @Test
    void wrongCodeDoesNotChangePassword() {
        when(values.increment(anyString())).thenReturn(1L);
        when(values.get(anyString())).thenReturn(encoder.encode("123456"));
        assertThrows(IllegalArgumentException.class,
            () -> service.resetPassword(new PasswordResetConfirmRequest("student@example.test", "STUDENT", "999999", "new-password-123")));
        verify(users, never()).update(isNull(), any());
    }
}
