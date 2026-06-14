/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 客户标签服务接口
 */
package com.ccsu.crm.customer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ccsu.crm.customer.entity.CustomerTag;

import java.util.List;

public interface CustomerTagService extends IService<CustomerTag> {

    /**
     * 查询客户的标签列表
     */
    List<CustomerTag> listByCustomerId(Long customerId);

    /**
     * 批量添加标签
     */
    boolean batchAddTags(Long customerId, List<String> tagNames);

    /**
     * 批量删除标签
     */
    boolean batchRemoveTags(Long customerId, List<String> tagNames);
}
