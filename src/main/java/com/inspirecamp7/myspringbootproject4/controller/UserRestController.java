package com.inspirecamp7.myspringbootproject4.controller;

import com.inspirecamp7.myspringbootproject4.entity.UserEntity;
import com.inspirecamp7.myspringbootproject4.exception.BusinessException;
import com.inspirecamp7.myspringbootproject4.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.core.config.plugins.validation.constraints.NotBlank;
import org.apache.logging.log4j.core.config.plugins.validation.constraints.Required;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor // Constructor Injection을 사용하고 , 변수를 final로 선언하면 롬복이 자동생성해준다. 개쩐다.
public class UserRestController {
    private final UserRepository userRepository; //선언만 한다고 의존성이 주입되지않는다.
    //세터 인젝션으로 하면 mock객체로 테스트 작성하는데에 불편함이 있다?

    // Constructor Injection
//    public UserRestController(UserRepository userRepository) {
//        System.out.println("UserRestController  가 생성자 주입 방식으로 userRepository을 받았다 = " + userRepository.getClass().getName());
//        this.userRepository = userRepository;
//    }
    @PostMapping
    public UserEntity create(@RequestBody UserEntity user) {
        return userRepository.save(user);

    }
    @GetMapping
    public List<UserEntity> findUsers() {
        return userRepository.findAll();
    }

    @GetMapping("/{id}")
    public Optional<UserEntity> getUserById(@PathVariable @Required Long id ) {
        Optional<UserEntity> optionalUser = userRepository.findById(id);
        optionalUser.orElseThrow(()-> new BusinessException("user not found", HttpStatus.NOT_FOUND));
        return optionalUser;
    }
    @GetMapping("/{email}/")
    public Optional<UserEntity> getUserByEmail(@PathVariable @NotBlank String email) {
        Optional<UserEntity> optionalUser = userRepository.findByEmail(email);
        optionalUser.orElseThrow(()-> new BusinessException("user not found", HttpStatus.NOT_FOUND));
        return optionalUser;
    }
    @GetMapping("/search")
    public List<UserEntity> searchUsers(@RequestParam @NotBlank String name) {
        return userRepository.findByNameContaining(name);
    }

    @PatchMapping("/{email}/")
    public UserEntity updateUser(@PathVariable @NotBlank String email , @RequestBody UserEntity userDetail) {

        UserEntity userByEmail = userRepository.findByEmail(email)
                .orElseThrow(()-> new BusinessException("user not found", HttpStatus.NOT_FOUND));
        userByEmail.setName(userDetail.getName());
        return userRepository.save(userByEmail);
        }

    }



