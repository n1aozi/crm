-- ----------------------------
-- Table structure for sys_audit_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_audit_log`;
CREATE TABLE `sys_audit_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT COMMENT '操作用户ID',
  `username` VARCHAR(64) COMMENT '操作用户名',
  `action` VARCHAR(64) NOT NULL COMMENT '操作动作',
  `module` VARCHAR(64) COMMENT '功能模块',
  `method` VARCHAR(128) COMMENT '请求方法',
  `params` TEXT COMMENT '请求参数(JSON)',
  `ip` VARCHAR(64) COMMENT '客户端IP',
  `result` VARCHAR(16) NOT NULL COMMENT '操作结果(success/failure)',
  `cost_time` BIGINT COMMENT '耗时(ms)',
  `error_msg` TEXT COMMENT '错误信息',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_user_id` (`user_id`) USING BTREE,
  KEY `idx_create_time` (`create_time`) USING BTREE,
  KEY `idx_module_action` (`module`, `action`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '审计日志表' ROW_FORMAT = Dynamic;
