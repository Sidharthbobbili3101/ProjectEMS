package com.example.main.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.main.dto.EmployeeDto;
import com.example.main.entity.Employee;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, String> {
//	 Optional<Employee> findByEmployeeId1(String employeeId);
	 

	Employee findByEmployeeId(String employeeId);

//	@Query("DELETE FROM Employee e WHERE e.team.teamName = :teamName")
//	void deleteByTeamTeamName(@Param("teamName") String teamName);

	@Query("SELECT e FROM Employee e JOIN e.roles r WHERE r.roleName = :roleName AND e.status = :status")
	List<Employee> findByRoleAndStatus(@Param("roleName") String roleName, @Param("status") String status);

	List<Employee> findByRolesRoleNameNot(String roleName);

	List<Employee> findByStatus(String status);

	List<Employee> findByRoles_RoleNameAndStatus(String roleName, String status);

	List<Employee> findByRoles_RoleNameNotAndStatus(String roleName, String status);

	@Query("SELECT e.employeeEmail FROM Employee e")
	List<String> findAllEmployeeEmails();

	@Query("SELECT e.webMail FROM Employee e")
	List<String> findAllWebMails();

	@Query("SELECT e.phoneNumber FROM Employee e")
	List<Long> findAllPhoneNumbers();

	boolean existsByEmployeeEmail(String employeeEmail);

	boolean existsByWebMail(String webMail);

	boolean existsByPhoneNumber(long phoneNumber);

	@Query("SELECT COUNT(e) > 0 FROM Employee e WHERE e.employeeEmail = :email AND e.employeeId <> :employeeId")
	boolean existsByEmailAndNotEmployeeId(@Param("email") String email, @Param("employeeId") String employeeId);

	@Query("SELECT COUNT(e) > 0 FROM Employee e WHERE e.phoneNumber = :phoneNumber AND e.employeeId <> :employeeId")
	boolean existsByPhoneNumberAndNotEmployeeId(@Param("phoneNumber") long phoneNumber,
			@Param("employeeId") String employeeId);

	@Query("SELECT e FROM Employee e JOIN e.roles r WHERE r.roleName IN :roles")
	List<Employee> findEmployeesByRoles(@Param("roles") List<String> roles);

	@Query("SELECT e FROM Employee e JOIN e.roles r WHERE r.roleName = :roleName")
	List<Employee> findByRoleName(@Param("roleName") String roleName);

	@Query("SELECT e FROM Employee e JOIN e.team t WHERE t.teamName = :teamName")
	List<Employee> findByTeam_TeamName(@Param("teamName") String teamName);

//	List<Employee> findByRole(String role);

	List<Employee> findByRoles_RoleName(String roleName);

//	Employee getEmployeeById(String employeeId);

//	 @Query("SELECT e FROM Employee e JOIN e.roles r WHERE r.roleName = :roleName AND e.status = :status")
//	    List<Employee> findByRoleAndStatus(@Param("roleName") String roleName, @Param("status") String status);

	
//	   // Fetch employees based on role and experience
//    @Query("SELECT e FROM Employee e JOIN e.roles r WHERE r.roleName = :role AND e.experience = :experience")
//    List<Employee> findByRoleAndExperience(String role, String experience);

    // Fetch employees based on role, status, and experience
    @Query("SELECT e FROM Employee e JOIN e.roles r WHERE r.roleName = :role AND e.status = :status AND e.experience = :experience")
    List<Employee> findByRoleStatusAndExperience(String role, String status, String experience);
    
    @Query("SELECT e FROM Employee e JOIN e.roles r WHERE r.roleName = :role AND e.experience = :experience")
    List<Employee> findByRoleAndExperience(@Param("role") String role, @Param("experience") String experience);
    
    List<Employee> findByState(String state);
    
    Employee findByFirstNameAndLastName(String firstName, String lastName);

    @Query("SELECT e FROM Employee e LEFT JOIN FETCH e.team")
    List<Employee> findAllWithTeams();
    
    
    @Query("SELECT new com.example.main.dto.EmployeeDto(" +
    	       "e.employeeId, e.firstName, e.lastName, e.employeeEmail, e.phoneNumber, " +
    	       "e.jobRole, e.experience, e.status, t.teamName, d.deploymentStatus, s.interviewTime) " +
    	       "FROM Employee e " +
    	       "LEFT JOIN e.team t " +
    	       "LEFT JOIN Deployment d ON d.employee.employeeId = e.employeeId " +
    	       "LEFT JOIN Interview s ON s.team.teamName = t.teamName " +
    	       "WHERE e.employeeId = :employeeId " +
    	       "AND d.id = (SELECT MAX(d2.id) FROM Deployment d2 WHERE d2.employee.employeeId = e.employeeId) " +
    	       "AND s.id = (SELECT MAX(s2.id) FROM Interview s2 WHERE s2.team.teamName = t.teamName)")
    	List<EmployeeDto> findLatestPerformanceByEmployeeId(@Param("employeeId") String employeeId);


}
