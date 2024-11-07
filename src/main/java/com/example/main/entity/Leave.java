package com.example.main.entity;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "employee_leave")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Leave {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long leaveId;

	private String leaveType; // Example: Sick Leave, Casual Leave, etc.
	private LocalDate startDate;
	private LocalDate endDate;
	private String reason;
	private String status; // Example: Pending, Approved, Rejected, etc.

	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
	@JsonIgnore
	private Employee employee;

	@JsonInclude(JsonInclude.Include.NON_NULL)
	public String getEmployeeId() {
		return employee != null ? employee.getEmployeeId() : null;
	}
}
