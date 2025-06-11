package com.example.main.entity;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class lms_clients {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private long lmsclientId;

	 // Get companyId from BdmClient
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Bdm_Client bdmClient;

    // Get interviewStatus from RmsInterview
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "interview_id")
    private Rms_Interview rmsInterview;

    // Get list of employees from Employee table
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "lms_clients_employees",
        joinColumns = @JoinColumn(name = "lms_client_id"),
        inverseJoinColumns = @JoinColumn(name = "employee_id")
    )
    private List<Employee> employees;

    private LocalDate date;
}
