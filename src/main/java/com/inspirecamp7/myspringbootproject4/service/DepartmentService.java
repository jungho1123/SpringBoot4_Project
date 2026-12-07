package com.inspirecamp7.myspringbootproject4.service;

import com.inspirecamp7.myspringbootproject4.repository.DepartmentRepository;
import com.inspirecamp7.myspringbootproject4.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class DepartmentService {
	private final DepartmentRepository departmentRepository;
	private final StudentRepository studentRepository;
}
