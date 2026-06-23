-- ============================
-- 菜单数据
-- ============================
INSERT INTO sys_menu (parent_id, menu_name, menu_code, path, component, icon, menu_type, sort_order, status, deleted) VALUES
-- 一级菜单（目录）
(0, '系统管理', 'system', '/system', NULL, 'Setting', 1, 100, 1, 0),
(0, '客户管理', 'customer', '/customer', NULL, 'User', 1, 1, 1, 0),
(0, '数据统计', 'statistics', '/statistics', NULL, 'DataAnalysis', 1, 2, 1, 0),

-- 系统管理子菜单
(1, '用户管理', 'user', '/users', 'system/users', 'UserFilled', 2, 1, 1, 0),
(1, '角色管理', 'role', '/roles', 'system/roles', 'Avatar', 2, 2, 1, 0),
(1, '菜单管理', 'menu', '/menus', 'system/menus', 'Menu', 2, 3, 1, 0),

-- 客户管理子菜单
(2, '客户列表', 'customerList', '/customers', 'customer/list', 'List', 2, 1, 1, 0),
(2, '联系人管理', 'contact', '/contacts', 'customer/contacts', 'Phone', 2, 2, 1, 0),
(2, '跟进记录', 'followRecord', '/follows', 'customer/follows', 'EditPen', 2, 3, 1, 0),
(2, '公海池', 'publicPool', '/pool', 'customer/pool', 'Shop', 2, 4, 1, 0),

-- 数据统计子菜单
(3, '客户分析', 'customerAnalysis', '/statistics/customer', 'statistics/customer', 'PieChart', 2, 1, 1, 0),
(3, '销售分析', 'salesAnalysis', '/statistics/sales', 'statistics/sales', 'TrendCharts', 2, 2, 1, 0),

-- 按钮权限
(4, '新增用户', 'user:add', NULL, NULL, NULL, 3, 1, 1, 0),
(4, '编辑用户', 'user:edit', NULL, NULL, NULL, 3, 2, 1, 0),
(4, '删除用户', 'user:delete', NULL, NULL, NULL, 3, 3, 1, 0),
(5, '新增角色', 'role:add', NULL, NULL, NULL, 3, 1, 1, 0),
(5, '编辑角色', 'role:edit', NULL, NULL, NULL, 3, 2, 1, 0),
(5, '删除角色', 'role:delete', NULL, NULL, NULL, 3, 3, 1, 0),
(7, '新增客户', 'customer:add', NULL, NULL, NULL, 3, 1, 1, 0),
(7, '编辑客户', 'customer:edit', NULL, NULL, NULL, 3, 2, 1, 0),
(7, '删除客户', 'customer:delete', NULL, NULL, NULL, 3, 3, 1, 0),
(7, '领取客户', 'customer:claim', NULL, NULL, NULL, 3, 4, 1, 0),
(7, '转让客户', 'customer:transfer', NULL, NULL, NULL, 3, 5, 1, 0),
(7, '分配客户', 'customer:assign', NULL, NULL, NULL, 3, 6, 1, 0),
(7, '放入公海', 'customer:pool', NULL, NULL, NULL, 3, 7, 1, 0);
