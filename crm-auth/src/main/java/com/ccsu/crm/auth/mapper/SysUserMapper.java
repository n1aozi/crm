package com.ccsu.crm.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ccsu.crm.auth.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author hellowolrd  2026/06/10 10:30
 * @description: 用户Mapper接口
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
}
