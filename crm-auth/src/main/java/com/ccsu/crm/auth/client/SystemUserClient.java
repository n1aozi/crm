package com.ccsu.crm.auth.client;

import com.ccsu.crm.auth.dto.UserDTO;
import com.ccsu.crm.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author hellowolrd  2026/06/16 16:10
 * @description: 系统服务Feign客户端，调用crm-system获取用户信息
 */
@FeignClient(name = "crm-system", path = "/sysUsers")
public interface SystemUserClient {

    /**
     * 根据用户ID查询用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    @GetMapping("/get/{userId}")
    Result<UserDTO> getUserById(@PathVariable("userId") Long userId);

    /**
     * 根据用户名查询用户信息
     *
     * @param username 用户名
     * @return 用户信息
     */
    @GetMapping("/getByUsername")
    Result<UserDTO> getUserByUsername(@RequestParam("username") String username);

    /**
     * 创建用户
     *
     * @param user 用户信息
     * @return 是否创建成功
     */
    @PostMapping("/create")
    Result<Boolean> createUser(@RequestBody UserDTO user);
}
