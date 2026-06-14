/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 联系人Mapper
 */
package com.ccsu.crm.customer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ccsu.crm.customer.entity.CustomerContact;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CustomerContactMapper extends BaseMapper<CustomerContact> {
}
