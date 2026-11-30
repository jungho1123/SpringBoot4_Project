package com.inspirecamp7.myspringbootproject4.controller;

import com.inspirecamp7.myspringbootproject4.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserRestController {
    private final UserRepository userRepository; //선언만 한다고 의존성이 주입되지않는다.
    //세터 인젝션으로 하면 mock객체로 테스트 작성하는데에 불편함이 있다?

    // Constructor Injection
    public UserRestController(UserRepository userRepository) {
        System.out.println("UserRestController  가 생성자 주입 방식으로 userRepository을 받았다 = " + userRepository.getClass().getName());
        this.userRepository = userRepository;
    }
}
