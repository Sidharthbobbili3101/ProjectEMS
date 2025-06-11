package com.example.main.repository;


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.main.entity.Employee;
import com.example.main.entity.Task;

@Repository
public interface TaskRepository extends JpaRepository<Task, Integer> {
	 List<Task> findByTeam_TeamName(String teamName);

	List<Task> findAllByTeam_Employee_EmployeeId(String employeeId);
	
//    List<Task> findAllByStatus(String status);
    
//    @Query("SELECT t FROM Task t JOIN t.team.employee e WHERE e.employeeId = :employeeId AND t.status = :status")
//    List<Task> findByEmployeeIdAndStatus(@Param("employeeId") String employeeId, @Param("status") String status);
//
//    @Query("SELECT COUNT(t) FROM Task t JOIN t.team.employee e WHERE e.employeeId = :employeeId AND t.status = :status")
//    long countByEmployeeIdAndStatus(@Param("employeeId") String employeeId, @Param("status") String status);

    

	@Query("SELECT t FROM Task t " +
		       "LEFT JOIN FETCH t.employee e " +
		       "LEFT JOIN FETCH t.employeeTask et " +
		       "LEFT JOIN FETCH et.employee ete")
		List<Task> findAllWithEmployeeAndStatus();

//    Task findByTaskId(String taskId);

}
