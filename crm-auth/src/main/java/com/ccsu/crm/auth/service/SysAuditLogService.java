/**
 * @author hellowolrd  2026/06/25 15:00
 * @description: 审计日志服务类
 */
package com.ccsu.crm.auth.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ccsu.crm.auth.entity.SysAuditLog;
import com.ccsu.crm.auth.mapper.SysAuditLogMapper;
import org.springframework.stereotype.Service;

@Service
public class SysAuditLogService extends ServiceImpl<SysAuditLogMapper, SysAuditLog> {
}
