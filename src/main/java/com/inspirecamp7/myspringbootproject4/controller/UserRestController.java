package com.inspirecamp7.myspringbootproject4.controller;

import com.inspirecamp7.myspringbootproject4.entity.UserEntity;
import com.inspirecamp7.myspringbootproject4.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.core.config.plugins.validation.constraints.NotBlank;
import org.apache.logging.log4j.core.config.plugins.validation.constraints.Required;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor // Constructor Injection을 사용하고 , 변수를 final로 선언하면 롬복이 자동생성해준다. 개쩐다.
public class UserRestController {
    private final UserService userService;

    @PostMapping
    public UserEntity create(@Valid @RequestBody UserEntity user) {
        return userService.createUserEntity(user);

    }

	@PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    @GetMapping
    public List<UserEntity> findUsers() {
        return userService.getUserEntities();
    }

	@PreAuthorize("hasAnyAuthority('ROLE_USER')")
    @GetMapping("/{id}")
    public UserEntity getUserById(@PathVariable @Required Long id) {
        return userService.getUserEntityById(id);
    }

    @GetMapping("/{email}/")
    public UserEntity getUserByEmail(@PathVariable @NotBlank String email) {
        return userService.getUserEntityByEmail(email);
    }


    @GetMapping("/search")
    public List<UserEntity> searchUsers(@RequestParam @NotBlank String name) {
        return userService.getUserEntityListBySearchName(name);
    }


    @PatchMapping("/{email}/")
    public UserEntity updateUser(@PathVariable @NotBlank String email, @RequestBody UserEntity userDetail) {

        return userService.patchUser(email, userDetail);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok("Id = " + id + " User가 삭제 되었습니다.");
    }
	//인증 없이 접근 가능한 메서드
	@GetMapping("/welcome")
	public String welcome() {
		return "Welcome to the Spring Boot Project 4!";
	}
	//인증이 필요한 메서드 TODO


}


