package edu.campus.gongkao.service;

import edu.campus.gongkao.dto.LoginRequest;
import edu.campus.gongkao.dto.RegisterRequest;
import org.springframework.security.core.Authentication;
import java.util.Map;

public interface AuthService {
    Map<String,Object> register(RegisterRequest request);
    Map<String,Object> login(LoginRequest request);
    Object currentUser(Authentication authentication);
}
