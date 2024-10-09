package com.example.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.main.entity.Sessions;
import com.example.main.entity.SubCourse;
import com.example.main.entity.Team;

@Repository
public interface SessionRepository extends JpaRepository<Sessions, Integer> {

	List<Sessions> findByTeamTeamName(String teamName);

//	Sessions findByMeetingLink(String meetingLink);

	@Query("SELECT COUNT(s) FROM Sessions s WHERE s.subCourse = :subCourse")
	int countBySubCourse(@Param("subCourse") SubCourse subCourse);

	List<Sessions> findByTeam(Team team);
  
	long countByTeam_Employee_EmployeeId(String employeeId);

//	    @Query("SELECT COUNT(s) FROM Sessions s WHERE s.subCourse = :subCourse AND s.classStatus = 'COMPLETED'")
//	    int countCompletedBySubCourse(@Param("subCourse") SubCourse subCourse);

		@Query("SELECT s FROM Sessions s WHERE s.team.teamName = :teamName AND s.subCourse.subCourseName = :subCourseName")
		List<Sessions> findByTeamNameAndSubCourseName(String teamName, String subCourseName);

}
