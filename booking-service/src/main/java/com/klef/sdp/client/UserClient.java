package com.klef.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import com.klef.sdp.dto.UserResponse;

@FeignClient(name = "UserService")
public interface UserClient {

    @GetMapping("/user/display/{id}")
    UserResponse getUserById(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("id") Long id);
}