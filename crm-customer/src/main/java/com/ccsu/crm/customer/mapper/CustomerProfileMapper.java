/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 客户画像Mapper
 */
package com.ccsu.crm.customer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ccsu.crm.customer.entity.CustomerProfile;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CustomerProfileMapper extends BaseMapper<CustomerProfile> {
}
