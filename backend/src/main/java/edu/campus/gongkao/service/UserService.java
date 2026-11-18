package edu.campus.gongkao.service;

import edu.campus.gongkao.dto.ProfileRequest;
import edu.campus.gongkao.dto.ChangePasswordRequest;
import edu.campus.gongkao.vo.UserProfileVO;
import org.springframework.security.core.Authentication;

public interface UserService {
    UserProfileVO getProfile(Authentication authentication);
    UserProfileVO updateProfile(Authentication authentication, ProfileRequest request);
    void changePassword(Authentication authentication, ChangePasswordRequest request);
}
