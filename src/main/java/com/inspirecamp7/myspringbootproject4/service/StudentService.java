package com.inspirecamp7.myspringbootproject4.service;


import com.inspirecamp7.myspringbootproject4.controller.dto.StudentDTO;
import com.inspirecamp7.myspringbootproject4.entity.Student;
import com.inspirecamp7.myspringbootproject4.exception.BusinessException;
import com.inspirecamp7.myspringbootproject4.exception.ErrorCode;
import com.inspirecamp7.myspringbootproject4.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
        if (studentRepository.existsByStudentNumber(request.getStudentNumber())) {
            throw new BusinessException(
                    ErrorCode.STUDENT_NUMBER_DUPLICATE,
                    request.getStudentNumber());
        }
        Student student = Student.builder()
                .studentName(request.getName())
                .studentNumber(request.getStudentNumber())
                .build();
        studentRepository.save(student);
        return StudentDTO.Response.fromEntity(student);


    }

    // id 로 1명의 학생 조회
    public StudentDTO.Response getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "student", "id", id));
        return StudentDTO.Response.fromEntity(student);
    }

    // 학번으로 1명의 학생 조회
    public StudentDTO.Response getStudentByNumber(String studentNumber) {
        Student student = studentRepository.findByStudentNumber(studentNumber)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "student", "studentNumber", studentNumber));
        return StudentDTO.Response.fromEntity(student);
    }

    //Student 목록 조회
    public List<StudentDTO.Response> getAllStudents() {
        return studentRepository.findAll()
                .stream()
                .map(StudentDTO.Response::fromEntity)
                .toList();
    }

    //Student update studentNumber
    @Transactional
    public StudentDTO.Response updateStudent(Long id, StudentDTO.Request request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "student", "id", id));
        if (!student.getStudentNumber().equals(request.getStudentNumber())
                && studentRepository.existsByStudentNumber(
                request.getStudentNumber())) {

            throw new BusinessException(
                    ErrorCode.STUDENT_NUMBER_DUPLICATE,
                    request.getStudentNumber());
        }
        student.setStudentName(request.getName());
        student.setStudentNumber(request.getStudentNumber());

        return StudentDTO.Response.fromEntity(student);
    }
    @Transactional
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "student", "id", id);
        }
        studentRepository.deleteById(id);
    }

}


