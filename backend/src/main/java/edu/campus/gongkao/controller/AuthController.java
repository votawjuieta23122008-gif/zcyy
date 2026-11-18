package edu.campus.gongkao.controller;

import edu.campus.gongkao.common.ApiResponse;
import edu.campus.gongkao.dto.LoginRequest;
import edu.campus.gongkao.dto.RegisterRequest;
import edu.campus.gongkao.dto.PasswordResetRequest;
import edu.campus.gongkao.dto.PasswordResetConfirmRequest;
import edu.campus.gongkao.service.AuthService;
import edu.campus.gongkao.service.PasswordResetService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;
    private final PasswordResetService passwordReset;
    public AuthController(AuthService service, PasswordResetService passwordReset) { this.service=service; this.passwordReset=passwordReset; }
    @PostMapping("/register") public ApiResponse<?> register(@Valid @RequestBody RegisterRequest r) { return ApiResponse.ok("注册成功",service.register(r)); }
    @PostMapping("/login") public ApiResponse<?> login(@Valid @RequestBody LoginRequest r) { return ApiResponse.ok(service.login(r)); }
    @PostMapping("/password-reset/request") public ApiResponse<?> requestReset(@Valid @RequestBody PasswordResetRequest r) { passwordReset.requestCode(r); return ApiResponse.ok("若账号可找回，验证码已发送至绑定邮箱",null); }
    @PostMapping("/password-reset/confirm") public ApiResponse<?> confirmReset(@Valid @RequestBody PasswordResetConfirmRequest r) { passwordReset.resetPassword(r); return ApiResponse.ok("密码已重置，请重新登录",null); }
    @GetMapping("/me") public ApiResponse<?> me(Authentication a) { return ApiResponse.ok(service.currentUser(a)); }
}
