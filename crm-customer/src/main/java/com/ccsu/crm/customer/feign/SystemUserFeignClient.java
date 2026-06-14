/**
 * @author hellowolrd  2026-06-12 11:30:00
 * @description: 系统用户Feign客户端
 */
package com.ccsu.crm.customer.feign;

import com.ccsu.crm.common.result.Result;
import com.ccsu.crm.customer.feign.dto.SysUserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "crm-system")
public interface SystemUserFeignClient {

    @GetMapping("/sysUsers/get/{id}")
    Result<SysUserDTO> getUserById(@PathVariable("id") Long id);
}
