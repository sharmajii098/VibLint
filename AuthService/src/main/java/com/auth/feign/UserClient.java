package com.auth.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "USER-SERVICE", url = "http://localhost:8082")
public interface UserClient {

    @GetMapping("/users/by-username/{username}")
    Object getUser(@PathVariable String username);
}