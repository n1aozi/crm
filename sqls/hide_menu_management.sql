-- ============================
-- 隐藏菜单管理菜单项
-- ============================

-- 1. 删除角色菜单权限关联（先删除关联表数据）
DELETE FROM sys_role_menu WHERE menu_id = 6;

-- 2. 删除菜单管理菜单项（逻辑删除，保留数据）
UPDATE sys_menu SET deleted = 1 WHERE id = 6;

-- 或者直接物理删除（二选一）
-- DELETE FROM sys_menu WHERE id = 6;

-- 验证删除结果
SELECT * FROM sys_menu WHERE id = 6;
SELECT * FROM sys_role_menu WHERE menu_id = 6;