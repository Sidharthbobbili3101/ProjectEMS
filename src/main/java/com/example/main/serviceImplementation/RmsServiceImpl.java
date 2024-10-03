package com.example.main.serviceImplementation;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.main.dto.EmployeeInterviewDetailsDto;
import com.example.main.emailUtil.EmailUtil;
import com.example.main.entity.Employee;
import com.example.main.entity.Rms_Interview;
import com.example.main.repository.EmployeeRepository;
import com.example.main.repository.Rms_Interview_Repository;
import com.example.main.service.RmsService;

@Service
public class RmsServiceImpl implements RmsService {

	@Autowired
	private Rms_Interview_Repository rms_Interview_Repository;

	@Autowired
	private EmployeeRepository employeeRepository;

	@Autowired
	private EmailUtil emailUtil;

	@Override
	public Rms_Interview getInterviewById(int interviewId) {
		return rms_Interview_Repository.findById(interviewId).orElse(null);
	}

//	    @Override
//	    public List<Rms_Interview> getInterviewsByEmployeeId(String employeeId) {
//	        return rms_Interview_Repository.findByEmployee_EmployeeId(employeeId);
//	    }


	@Override
	public List<Employee> getEmployees() {
		// Fetch all employees
		List<Employee> allEmployees = employeeRepository.findAll();

		List<Employee> nonAdminEmployees = allEmployees
				.stream().filter(
						employee -> employee.getRoles().stream()
								.noneMatch(role -> role.getRoleName().equalsIgnoreCase("Admin")
										|| role.getRoleName().equalsIgnoreCase("TeamLead")))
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

//		@Override
//		public List<Employee> getAllEmployees() {
//			// TODO Auto-generated method stub
//			return null;
//		}

	@Override
	public Rms_Interview scheduleInterview(Rms_Interview interview, String teamLeadId) {
		// Fetch the team lead by ID
		Optional<Employee> teamLeadOpt = employeeRepository.findById(teamLeadId);
		if (!teamLeadOpt.isPresent()
				|| !teamLeadOpt.get().getRoles().stream().anyMatch(role -> role.getRoleName().equals("TeamLead"))) {
			throw new RuntimeException("Team Lead not found or does not have TeamLead role with ID: " + teamLeadId);
		}
		Employee teamLead = teamLeadOpt.get();
<<<<<<< HEAD

		// Set the team lead in the interview
		interview.setTeamLead(teamLead);

		// Schedule the interview and save it
		Rms_Interview scheduledInterview = rms_Interview_Repository.save(interview);

		// Send the interview email
		try {
			emailUtil.sendInterviewEmail(interview.getEmployeeName(), interview.getEmployeeEmail(),
					teamLead.getFirstName() + " " + teamLead.getLastName(), interview.getInterviewDateTime(),
					interview.getInterviewLocation());
		} catch (Exception e) {
			throw new RuntimeException("Failed to send interview email", e);
		}

		return scheduledInterview;
	}

	// Get a specific interview by its ID
	@Override
	public Optional<Rms_Interview> getInterviewById(Integer interviewId) {
		return rms_Interview_Repository.findById(interviewId);
	}

	// Get all interviews
	@Override
	public List<Rms_Interview> getAllInterviews() {
		return rms_Interview_Repository.findAll();
	}

	@Override
	public List<EmployeeInterviewDetailsDto> getAllEmployeeInterviewDetails() {
	    // Fetch all Rms_Interview records and map to DTO
	    return rms_Interview_Repository.findAll()
	            .stream()
	            .map((Rms_Interview interview) -> new EmployeeInterviewDetailsDto(
	            		interview.getInterviewId(),
	                    interview.getEmployeeName(),
	                    interview.getEmployeeEmail(),
	                    interview.getReference(),
	                    interview.getInterviewStatus()
	            ))
	            .collect(Collectors.toList());
	}
	
	@Override
	 public Rms_Interview updateInterviewStatus(Integer interviewId, String status) {
	        Optional<Rms_Interview> interviewOpt = rms_Interview_Repository.findById(interviewId);

	        if (interviewOpt.isPresent()) {
	            Rms_Interview interview = interviewOpt.get();
	            interview.setInterviewStatus(status);
	            return rms_Interview_Repository.save(interview);
	        } else {
	            throw new RuntimeException("Interview not found with id: " + interviewId);
	        }
	    }
=======

		// Set the team lead in the interview
		interview.setTeamLead(teamLead);

		// Schedule the interview and save it
		Rms_Interview scheduledInterview = rms_Interview_Repository.save(interview);

		// Send the interview email
		try {
			emailUtil.sendInterviewEmail(interview.getEmployeeName(), interview.getEmployeeEmail(),
					teamLead.getFirstName() + " " + teamLead.getLastName(), interview.getInterviewDateTime(),
					interview.getInterviewLocation());
		} catch (Exception e) {
			throw new RuntimeException("Failed to send interview email", e);
		}

		return scheduledInterview;
	}

	// Get a specific interview by its ID
	@Override
	public Optional<Rms_Interview> getInterviewById(Integer interviewId) {
		return rms_Interview_Repository.findById(interviewId);
	}

	// Get all interviews
	@Override
	public List<Rms_Interview> getAllInterviews() {
		return rms_Interview_Repository.findAll();
	}

	@Override
	public List<EmployeeInterviewDetailsDto> getAllEmployeeInterviewDetails() {
	    // Fetch all Rms_Interview records and map to DTO
	    return rms_Interview_Repository.findAll()
	            .stream()
	            .map((Rms_Interview interview) -> new EmployeeInterviewDetailsDto(
	            		interview.getInterviewId(),
	                    interview.getEmployeeName(),
	                    interview.getEmployeeEmail(),
	                    interview.getReference(),
	                    interview.getInterviewStatus()
	            ))
	            .collect(Collectors.toList());
	}

	@Override
	 public Rms_Interview updateInterviewStatus(Integer interviewId, String status) {
	        Optional<Rms_Interview> interviewOpt = rms_Interview_Repository.findById(interviewId);

	        if (interviewOpt.isPresent()) {
	            Rms_Interview interview = interviewOpt.get();
	            interview.setInterviewStatus(status);
	            return rms_Interview_Repository.save(interview);
	        } else {
	            throw new RuntimeException("Interview not found with id: " + interviewId);
	        }
	    }

>>>>>>> a214df6d8478bc95cc72bb2c57ddf74f7ec8da85

}
