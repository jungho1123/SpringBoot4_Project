package com.inspirecamp7.myspringbootproject4.service;

import com.inspirecamp7.myspringbootproject4.entity.UserEntity;
import com.inspirecamp7.myspringbootproject4.exception.BusinessException;
import com.inspirecamp7.myspringbootproject4.exception.ErrorCode;
import com.inspirecamp7.myspringbootproject4.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserEntity createUserEntity(UserEntity user) {
        return userRepository.save(user);
    }

    public List<UserEntity> getUserEntities() {
        return userRepository.findAll();
    }


    public UserEntity getUserEntityById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new BusinessException("User not found", HttpStatus.NOT_FOUND));
    }


    public UserEntity getUserEntityByEmail(String email) {
        return userRepository.findByEmail(email).
                orElseThrow(() -> new BusinessException("user not found", HttpStatus.NOT_FOUND));
    }

    public List<UserEntity> getUserEntityListBySearchName(String name) {
        return userRepository.findByNameContaining(name);
    }

    @Transactional
    public UserEntity patchUser(String email, UserEntity userDetail) {
        UserEntity userByEmail = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("user not found", HttpStatus.NOT_FOUND));
        userByEmail.setName(userDetail.getName());
        return createUserEntity(userByEmail);
    }
}