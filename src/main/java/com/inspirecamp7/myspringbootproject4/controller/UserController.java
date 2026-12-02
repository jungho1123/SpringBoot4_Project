package com.inspirecamp7.myspringbootproject4.controller;

import com.inspirecamp7.myspringbootproject4.entity.UserEntity;
import com.inspirecamp7.myspringbootproject4.exception.BusinessException;
import com.inspirecamp7.myspringbootproject4.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDateTime;
import java.util.List;

@Controller
public class UserController {
	@Autowired
	private UserRepository userRepository;

	//사용자 목록
	@GetMapping("/users/index")
	public ModelAndView userList() {
		List<UserEntity> userEntityList = userRepository.findAll();
		//ModelAndView(String viewName, String modelName, Object modelObject)
		return new ModelAndView("index","users",userEntityList);
	}
	//사용자 등록 Form을 로딩하기
	@GetMapping("/users/signup")
	public String showSignUpForm(@ModelAttribute("userForm")UserEntity user){
		return "add-user";
	}

	@PostMapping("/users/adduser")
	public String addUser(@Valid @ModelAttribute("userForm")UserEntity user, BindingResult bindingResult, Model model){
		if (bindingResult.hasErrors()){
			return "add-user";
		}
		userRepository.save(user);

		return "redirect:/users/index";
	}
	//사용자 수정 form을 로딩하기
	@GetMapping("/user/edit/{id}")
	public String showUpdateForm(@PathVariable Long id ,Model model){
		UserEntity user = userRepository.findById(id)
			.orElseThrow(()-> new IllegalArgumentException("User not found"+id));
		model.addAttribute("userForm",user);
		return "update-user";
	}
	@PatchMapping("/user/edit")
	public String updateUser(@Valid @ModelAttribute("userForm")UserEntity user, BindingResult bindingResult, Model model){
		if (bindingResult.hasErrors()){
			return "update-user";
		}
		UserEntity editUser = userRepository.findById(user.getId()).orElseThrow(
			()-> new BusinessException("User not found"+user.getId()));
			editUser.setName(user.getName());
		return "redirect:/users/index";
	}




	@GetMapping("/thymeleaf")
	public String leaf(Model model) {
		model.addAttribute("name", "스프링");
		model.addAttribute("today", LocalDateTime.now());
		return "leaf";
	}




}