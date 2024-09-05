package com.example.main.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.main.entity.SubCourse;
@Repository
public interface SubCourseRepository extends JpaRepository<SubCourse, String>{
  
	Optional<SubCourse> findBySubCourseName(String subCourseName);
		
	@Query("SELECT sc.subCourseDuration FROM SubCourse sc WHERE sc.subCourseName = :subCourseName AND sc.course.courseName = :courseName")
    Integer findDurationBySubCourseNameAndCourseName(@Param("subCourseName") String subCourseName, @Param("courseName") String courseName);
}
