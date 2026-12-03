package com.inspirecamp7.myspringbootproject4.entity;

import jakarta.persistence.*;
import lombok.*;

@Table(name = "students")
@Entity
@Getter@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_id")
    private Long id;
    @Column(nullable = false)
    private String studentName;
    @Column(nullable = false,unique = true)
    private String  studentNumber;

	@OneToOne(fetch = FetchType.LAZY,
		mappedBy = "student",
		cascade = CascadeType.ALL) // life 사이클을 동일하게 가져가겠다
	private StudentDetail studentDetail;
}
