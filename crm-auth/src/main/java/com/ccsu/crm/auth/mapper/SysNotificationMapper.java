/**
 * @author hellowolrd  2026/06/25 08:54
 * @description: 系统通知Mapper接口
 */
package com.ccsu.crm.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ccsu.crm.auth.entity.SysNotification;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysNotificationMapper extends BaseMapper<SysNotification> {
}
