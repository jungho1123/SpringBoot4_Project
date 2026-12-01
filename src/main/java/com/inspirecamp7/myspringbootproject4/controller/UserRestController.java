package com.inspirecamp7.myspringbootproject4.controller;

import com.inspirecamp7.myspringbootproject4.entity.UserEntity;
import com.inspirecamp7.myspringbootproject4.service.UserService;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.core.config.plugins.validation.constraints.NotBlank;
import org.apache.logging.log4j.core.config.plugins.validation.constraints.Required;
import org.jspecify.annotations.NonNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor // Constructor Injection을 사용하고 , 변수를 final로 선언하면 롬복이 자동생성해준다. 개쩐다.
public class UserRestController {
    private final UserService userService;

    @PostMapping
    public UserEntity create(@RequestBody UserEntity user) {
        return userService.createUserEntity(user);

    }

    private @NonNull UserEntity createUserEntity(UserEntity user) {
        return userService.createUserEntity(user);
    }

    @GetMapping
    public List<UserEntity> findUsers() {
        return userService.getUserEntities();
    }

    private List<UserEntity> getUserEntities() {
        return userService.getUserEntities();
    }

    @GetMapping("/{id}")
    public UserEntity getUserById(@PathVariable @Required Long id ) {
        return userService.getUserEntityById(id);
    }

    @GetMapping("/{email}/")
    public UserEntity getUserByEmail(@PathVariable @NotBlank String email) {
        return userService.getUserEntityByEmail(email);
    }

    private @NonNull UserEntity getUserEntityByEmail(String email) {
        return userService.getUserEntityByEmail(email);
    }

    @GetMapping("/search")
    public List<UserEntity> searchUsers(@RequestParam @NotBlank String name) {
        return userService.getUserEntityListBySearchName(name);
    }

    private List<UserEntity> getUserEntityListBySearchName(String name) {
        return userService.getUserEntityListBySearchName(name);
    }

    @PatchMapping("/{email}/")
    public UserEntity updateUser(@PathVariable @NotBlank String email , @RequestBody UserEntity userDetail) {

        return userService.patchUser(email, userDetail);
    }

    private @NonNull UserEntity patchUser(String email, UserEntity userDetail) {
        return userService.patchUser(email, userDetail);
    }

}


