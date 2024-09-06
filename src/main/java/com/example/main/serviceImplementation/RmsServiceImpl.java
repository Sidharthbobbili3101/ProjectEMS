package com.example.main.serviceImplementation;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.main.emailUtil.EmailUtil;
import com.example.main.entity.Employee;
import com.example.main.entity.Rms_Interview;
import com.example.main.repository.EmployeeRepository;
import com.example.main.repository.Rms_Interview_Repository;
import com.example.main.service.RmsService;

@Service
public class RmsServiceImpl implements RmsService{
	
	@Autowired
	private Rms_Interview_Repository rms_Interview_Repository;
	
	@Autowired
	private EmployeeRepository employeeRepository;
	
	@Autowired
	private EmailUtil emailUtil;

	@Override
	public Rms_Interview scheduleInterview(Rms_Interview interview, String employeeId, String teamLeadId) {
	    // Fetch the employee by ID
	    Optional<Employee> employeeOpt = employeeRepository.findById(employeeId);
	    if (!employeeOpt.isPresent()) {
	        throw new RuntimeException("Employee not found with ID: " + employeeId);
	    }
	    Employee employee = employeeOpt.get();

	    // Fetch the team lead by ID
	    Optional<Employee> teamLeadOpt = employeeRepository.findById(teamLeadId);
	    if (!teamLeadOpt.isPresent() || !teamLeadOpt.get().getRoles().stream().anyMatch(role -> role.getRoleName().equals("TeamLead"))) {
	        throw new RuntimeException("Team Lead not found or does not have TeamLead role with ID: " + teamLeadId);
	    }
	    Employee teamLead = teamLeadOpt.get();

	    // Set the employee and team lead in the interview
	    interview.setEmployee(employee);
	    interview.setTeamLead(teamLead);

	    // Schedule the interview and save it
	    Rms_Interview scheduledInterview = rms_Interview_Repository.save(interview);

	    // Prepare and send the interview email
	    try {
	        emailUtil.interviewMail(
	            employee.getEmployeeId(),
	            employee.getFirstName(),
	            employee.getLastName(),
	            teamLead.getFirstName() + " " + teamLead.getLastName(),
	            interview.getInterviewTitle(),
	            interview.getInterviewDescription(),
	            interview.getInterviewDateTime().toString(),
	            interview.getInterviewLocation(),
	            employee.getEmployeeEmail()
	        );
	    } catch (Exception e) {
	        throw new RuntimeException("Failed to send interview email", e);
	    }

	    return scheduledInterview;
	}


	    @Override
	    public Rms_Interview getInterviewById(int interviewId) {
	        return rms_Interview_Repository.findById(interviewId).orElse(null);
	    }

	    @Override
	    public List<Rms_Interview> getInterviewsByEmployeeId(String employeeId) {
	        return rms_Interview_Repository.findByEmployee_EmployeeId(employeeId);
	    }
	   
	    @Override
	    public List<Employee> getEmployees() {
	        // Fetch all employees
	        List<Employee> allEmployees = employeeRepository.findAll();

	        // Filter out employees with the "Admin" role
	        List<Employee> nonAdminEmployees = allEmployees.stream()
	                .filter(employee -> employee.getRoles().stream()
	                        .noneMatch(role -> role.getRoleName().equalsIgnoreCase("Admin")|| role.getRoleName().equalsIgnoreCase("TeamLead")))
	                .collect(Collectors.toList());

	        return nonAdminEmployees;
	    }
	    
	    @Override
	    public List<Employee> getTeamLeads() {
	        return employeeRepository.findAll().stream()
	                .filter(employee -> employee.getRoles().stream()
	                        .anyMatch(role -> role.getRoleName().equalsIgnoreCase("TeamLead")))
	                .collect(Collectors.toList());
	    }


	    @Override
	    public List<Rms_Interview> getAllInterviews() {
	        return rms_Interview_Repository.findAll();
	    }

}
