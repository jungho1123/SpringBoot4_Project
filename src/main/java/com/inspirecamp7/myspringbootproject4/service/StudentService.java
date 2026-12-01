package com.inspirecamp7.myspringbootproject4.service;


import com.inspirecamp7.myspringbootproject4.controller.dto.StudentDTO;
import com.inspirecamp7.myspringbootproject4.entity.Student;
import com.inspirecamp7.myspringbootproject4.exception.BusinessException;
import com.inspirecamp7.myspringbootproject4.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class StudentService {
    private final StudentRepository studentRepository;
//    public StudentService(StudentRepository studentRepository) {
//        this.studentRepository = studentRepository;
//    }
    @Transactional
    public StudentDTO.Response createStudent(StudentDTO.Request request) {
        // 학생의 학번은 중복 되면 안된다
        if(studentRepository.existsByStudentNumber(request.getStudentNumber())) {
            throw new BusinessException("Student number already exists", HttpStatus.CONFLICT);
            //메시지를 여기다가 박지 않고 enum으로 만들어서 하는 방법 이 있다.
        }
        Student student = Student.builder()
                .studentName(request.getName())
                .studentNumber(request.getStudentNumber())
                .build();
        studentRepository.save(student);
        return StudentDTO.Response.fromEntity(student);


    }
}
