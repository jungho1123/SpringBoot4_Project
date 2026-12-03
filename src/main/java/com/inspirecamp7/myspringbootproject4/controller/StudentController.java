package com.inspirecamp7.myspringbootproject4.controller;

import com.inspirecamp7.myspringbootproject4.controller.dto.StudentDTO;
import com.inspirecamp7.myspringbootproject4.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/students")
public class StudentController {
    private final StudentService studentService;

    @PostMapping
    public ResponseEntity<StudentDTO.Response> createStudent(@RequestBody  @Valid StudentDTO.Request request){
        StudentDTO.Response createdStudent = studentService.createStudent(request);
        return new ResponseEntity<>(createdStudent, HttpStatus.CREATED);
    }
    @GetMapping("/{id}")
    public ResponseEntity<StudentDTO.Response> getStudentById(@PathVariable @Valid Long id){
        return ResponseEntity.ok(studentService.getStudentById(id));
    }
    @GetMapping("/number/{studentNumber}")
    public ResponseEntity<StudentDTO.Response> getStudentByNumber(@PathVariable @Valid String studentNumber){
        return ResponseEntity.ok(studentService.getStudentByStudentNumber(studentNumber));
    }

    @GetMapping
    public ResponseEntity<List<StudentDTO.Response>> findAllStudents(){
        return new ResponseEntity<>(studentService.getAllStudents(),HttpStatus.OK);
    }
    @PutMapping("/{id}")
    public ResponseEntity<StudentDTO.Response>updateStudent(@PathVariable @Valid Long id, @RequestBody @Valid StudentDTO.Request request){
        return ResponseEntity.ok(studentService.updateStudent(id, request));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable @Valid Long id){
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

}
