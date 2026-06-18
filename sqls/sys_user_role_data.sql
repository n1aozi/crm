-- ============================
-- 用户角色关联数据
-- sys_role表的ID为 1=ADMIN, 2=SALES, 3=MANAGER
-- ============================
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),  -- admin 为超级管理员
(2, 3),  -- zhangsan 为销售经理
(3, 2),  -- lisi 为销售人员
(4, 2),  -- wangwu 为销售人员
(5, 2);  -- zhaoliu 为销售人员
