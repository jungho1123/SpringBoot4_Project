package com.inspirecamp7.myspringbootproject4.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDate;

@Entity
@Getter
public class StudentDetail {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "student_detail_id")
	private Long id;

	@Column(nullable = false)
	private String address;

	@Column(nullable = false,unique = true)
	private String phoneNumber;
	@Column(unique = true)
	private String email;
	@Column
	private LocalDate dateOfBirth;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "student_id", unique = true)
	private Student student;
}
