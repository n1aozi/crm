-- ============================
-- 角色数据
-- ============================
INSERT INTO sys_role (role_code, role_name, description, status, deleted) VALUES
('ADMIN', '超级管理员', '拥有系统所有权限', 1, 0),
('SALES', '销售人员', '负责客户跟进和管理', 1, 0),
('MANAGER', '销售经理', '负责团队管理和数据统计', 1, 0);
