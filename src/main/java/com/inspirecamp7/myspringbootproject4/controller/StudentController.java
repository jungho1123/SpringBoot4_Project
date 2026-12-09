package com.inspirecamp7.myspringbootproject4.controller;

import com.inspirecamp7.myspringbootproject4.controller.dto.StudentDTO;
import com.inspirecamp7.myspringbootproject4.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/students")
@PreAuthorize("hasAnyAuthority('ROLE_USER','ROLE_ADMIN')")
public class StudentController {
    private final StudentService studentService;

	@GetMapping("/paged")
	@PreAuthorize("hasAuthority('ROLE_ADMIN')")
	public ResponseEntity<Page<StudentDTO.Response>> getAllStudentsPaged(
		@PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC)
		Pageable pageable) {
		Page<StudentDTO.Response> students = studentService.getAllStudents(pageable);
		return ResponseEntity.ok(students);
	}

	// 페이징 처리 없는 학생 목록 조회
	@GetMapping("/paged/")
	@PreAuthorize("hasAuthority('ROLE_ADMIN')")
	public ResponseEntity<List<StudentDTO.Response>> getAllStudents() {
		List<StudentDTO.Response> students = studentService.getAllStudents();
		return ResponseEntity.ok(students);
	}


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
