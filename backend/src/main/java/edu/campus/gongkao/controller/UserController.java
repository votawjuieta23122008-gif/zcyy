package edu.campus.gongkao.controller;

import edu.campus.gongkao.common.ApiResponse;
import edu.campus.gongkao.dto.ProfileRequest;
import edu.campus.gongkao.dto.ChangePasswordRequest;
import edu.campus.gongkao.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/users")
public class UserController {
    private final UserService service;
    public UserController(UserService service) { this.service=service; }
    @GetMapping("/me") public ApiResponse<?> get(Authentication a) { return ApiResponse.ok(service.getProfile(a)); }
    @PutMapping("/me") public ApiResponse<?> update(Authentication a,@Valid @RequestBody ProfileRequest r) { return ApiResponse.ok(service.updateProfile(a,r)); }
    @PutMapping("/me/password") public ApiResponse<?> changePassword(Authentication a,@Valid @RequestBody ChangePasswordRequest r) { service.changePassword(a,r); return ApiResponse.ok("密码已更新",null); }
}
