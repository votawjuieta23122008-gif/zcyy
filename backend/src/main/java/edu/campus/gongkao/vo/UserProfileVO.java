package edu.campus.gongkao.vo;

import edu.campus.gongkao.entity.UserEntity;
import java.util.Map;

public record UserProfileVO(Long id, String email, String name, String role, String school, String major, String recoveryEmail,
                            String phone, String examTarget, String targetArea, String targetDate, String dailyGoal) {
    public static UserProfileVO from(UserEntity u) {
        return new UserProfileVO(u.id,u.email,u.displayName,u.role,blank(u.school),blank(u.major),blank(u.recoveryEmail),blank(u.phone),blank(u.examTarget),blank(u.targetArea),u.targetDate==null?"":u.targetDate.toString(),u.dailyGoal==null?"3 小时":u.dailyGoal);
    }
    private static String blank(String s) { return s == null ? "" : s; }
}
