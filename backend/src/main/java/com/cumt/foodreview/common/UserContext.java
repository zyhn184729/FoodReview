package com.cumt.foodreview.common;

public final class UserContext {

    public record Principal(Long uid, String role) {
        public boolean isAdmin() {
            return "ADMIN".equals(role);
        }
    }

    private static final ThreadLocal<Principal> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(Principal principal) {
        HOLDER.set(principal);
    }

    public static Principal get() {
        return HOLDER.get();
    }

    public static Long uid() {
        Principal principal = HOLDER.get();
        return principal == null ? null : principal.uid();
    }

    public static Long requireUid() {
        Long uid = uid();
        if (uid == null) {
            throw BusinessException.unauthorized("请先登录");
        }
        return uid;
    }

    public static void clear() {
        HOLDER.remove();
    }
}
