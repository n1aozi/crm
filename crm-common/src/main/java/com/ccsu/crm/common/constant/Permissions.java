/**
 * @author hellowolrd  2026/06/17 10:30
 * @description: 权限码常量，与数据库 sys_menu.menu_code 保持一致
 */
package com.ccsu.crm.common.constant;

public final class Permissions {

    private Permissions() {}

    // ===== 用户管理 =====
    public static final String USER_ADD = "user:add";
    public static final String USER_EDIT = "user:edit";
    public static final String USER_DELETE = "user:delete";

    // ===== 角色管理 =====
    public static final String ROLE_ADD = "role:add";
    public static final String ROLE_EDIT = "role:edit";
    public static final String ROLE_DELETE = "role:delete";

    // ===== 客户管理 =====
    public static final String CUSTOMER_ADD = "customer:add";
    public static final String CUSTOMER_EDIT = "customer:edit";
    public static final String CUSTOMER_DELETE = "customer:delete";
    public static final String CUSTOMER_CLAIM = "customer:claim";
    public static final String CUSTOMER_TRANSFER = "customer:transfer";
    public static final String CUSTOMER_ASSIGN = "customer:assign";
    public static final String CUSTOMER_POOL = "customer:pool";
}
