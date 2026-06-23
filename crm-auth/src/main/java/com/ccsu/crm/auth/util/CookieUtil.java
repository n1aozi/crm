package com.ccsu.crm.auth.util;

import jakarta.servlet.http.Cookie;

/**
 * @author hellowolrd  2026/06/18 17:26
 * @description: Cookie工具类
 */
public class CookieUtil {

    private CookieUtil() {
        // 工具类不允许实例化
    }

    /**
     * 创建HttpOnly Cookie
     *
     * @param name Cookie名称
     * @param value Cookie值
     * @param maxAge 最大存活时间（秒）
     * @return Cookie对象
     */
    public static Cookie createHttpOnlyCookie(String name, String value, int maxAge) {
        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(maxAge);
        cookie.setAttribute("SameSite", "Strict");
        return cookie;
    }

    /**
     * 创建用于清除的Cookie
     *
     * @param name Cookie名称
     * @return Cookie对象（MaxAge=0）
     */
    public static Cookie createClearCookie(String name) {
        Cookie cookie = new Cookie(name, null);
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        cookie.setAttribute("SameSite", "Strict");
        return cookie;
    }
}
