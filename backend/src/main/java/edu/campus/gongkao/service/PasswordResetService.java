package edu.campus.gongkao.service;

import edu.campus.gongkao.dto.PasswordResetConfirmRequest;
import edu.campus.gongkao.dto.PasswordResetRequest;

public interface PasswordResetService {
    void requestCode(PasswordResetRequest request);
    void resetPassword(PasswordResetConfirmRequest request);
}
