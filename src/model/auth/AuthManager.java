package model.auth;

import java.util.HashMap;
import java.util.Map;

public class AuthManager {
    private static final Map<String,String> USERS = new HashMap<>();
    private static final Map<String,String> ROLES = new HashMap<>();
    private static final Map<String,String> STUDENT_OF = new HashMap<>();
    private static AuthUser current;

    static {
        USERS.put("admin", "admin123");
        ROLES.put("admin", "ADMIN");

        for (int i = 1; i <= 10; i++) {
            String id = String.format("6900%04d", i);
            USERS.put(id, id);
            ROLES.put(id, "STUDENT");
            STUDENT_OF.put(id, id);
        }
    }

    public static boolean login(String user, String pass) {
        String p = USERS.get(user);
        if (p != null && p.equals(pass)) {
            AuthUser au = new AuthUser();
            au.username = user;
            au.role = ROLES.get(user);
            au.studentId = STUDENT_OF.get(user);
            current = au;
            return true;
        }
        return false;
    }

    public static void logout(){ current = null; }
    public static AuthUser current(){ return current; }
    public static boolean isAdmin(){ return current!=null && "ADMIN".equals(current.role); }
    public static boolean isStudent(){ return current!=null && "STUDENT".equals(current.role); }
}
