package com.example.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.example.main.entity.Leave;

@Repository
public interface LeaveRepository extends JpaRepository<Leave, Long> {
	@Query("SELECT l FROM Leave l WHERE l.leaveType IN ('Sick Leave', 'Casual Leave', 'Emergency Leave')")
	List<Leave> findSpecificLeaveTypes();

//    @Query("SELECT l FROM Leave l WHERE l.leaveType IN ('Sick Leave', 'Casual Leave', 'Emergency Leave')")
//    List<Leave> findSpecificLeavesTypes();
    List<Leave> findByLeaveTypeNot(String leaveType);


    // Find leaves by employeeId
    List<Leave> findByEmployee_EmployeeId(String employeeId);
    
//        List<Leave> findByLeaveTypeAndStatus(String leaveType, String status);
        
        List<Leave> findByLeaveTypeNotAndStatus(String leaveType, String status);
        
        @Query("SELECT l FROM Leave l WHERE l.employee.team.teamLeadId = :teamLeadId")
        List<Leave> findLeavesByTeamLeadId(String teamLeadId);

		List<Leave> findByLeaveType(String leaveType);
		
		// Repository method to fetch all payslip requests with status Generated
		List<Leave> findByLeaveTypeAndStatus(String leaveType, String status);

    
}
