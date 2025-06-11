package com.example.main.entity;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Employee implements UserDetails {

	/**
	 * 
	 */

	private static final long serialVersionUID = 1L;

	@Id
	private String employeeId;
	private String firstName;
	private String lastName;
	private String address;
	private String webMail;
	private String webMailPassword;
	private String employeeEmail;
	private String employeePassword;
	private long phoneNumber;
	private String imagePath;
	private String dateOfJoin;
	private String status;
	private String experience; 
	private String jobRole;
	//payslip-
	 private String bank = "State Bank of India";
	    private String ifscCode = "SBIN0001234";
	    private String accountNo = "123456789012";
	    private String pan = "AAAAA1234A";
	    private String uan = "123456789012";
	    private String pfid = "PF12345678";
	    private String packageAnnual = "₹10,00,000";
	    private String basicPayAnnual = "₹4,00,000";
	    private String hraAnnual = "₹2,00,000";
	    private String conveyanceAllowanceAnnual = "₹50,000";
	    private String medicalAllowanceAnnual = "₹25,000";
	    private String otherAllowancesAnnual = "₹25,000";
	    private String grossSalaryMonthly = "₹83,333";
	    private String professionalTax = "₹200";
	    private String providentFund = "₹1,800";
	    private String otherDeductions = "₹500";
	    private String lossOfPay = "₹1,000";
	    private String tds = "₹2,000";
	    private String adjustments = "₹0";
	    private String totalDeductions = "₹4,500";
	    private String netSalary = "₹78,833";
	    private String state="Active";


	@ManyToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	@JoinTable(name = "Employee_Roles", joinColumns = { @JoinColumn(name = "Employee_Id") }, inverseJoinColumns = {
			@JoinColumn(name = "Role_Name") })
	private Set<Role> roles = new HashSet<>();

	@OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JsonIgnore
	private Set<AttendedSession> attendedSessions = new HashSet<>();

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "team_team_name")
    @JsonManagedReference(value = "team-employee")
    @JsonIgnoreProperties({"employee", "sessions", "task", "course"})
    private Team team;
	
//	@ManyToOne(fetch = FetchType.LAZY)
//	private DeploymentStatus deploymentStatus;

	@OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JsonIgnore
	private List<Leave> leaves;

	@OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JsonManagedReference(value = "employee-task") // Managed reference for Task
	@JsonIgnore
	private List<Task> tasks;

	@OneToMany(mappedBy = "employee", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
	@JsonIgnore
	private List<Attendance> attendances;

	@ManyToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
	@JoinTable(name = "Employee_Bdm_Clients", joinColumns = @JoinColumn(name = "employee_id"), inverseJoinColumns = @JoinColumn(name = "company_id"))
	@JsonIgnore
	private List<Bdm_Client> bdmClients;

	@Override
	@JsonIgnore
	public Collection<? extends GrantedAuthority> getAuthorities() {
		Set<Authority> authorities = new HashSet<>();
		this.roles.forEach(userRole -> {
			authorities.add(new Authority("ROLE_" + userRole.getRoleName()));
		});
		return authorities;
	}
//	@OneToOne(mappedBy = "employee")  // This is the inverse side of the relationship
//    private RelieveReq relieveReq;

	@Override
	public String getPassword() {
		return this.employeePassword;
	}

	@Override
	public String getUsername() {
		return this.employeeId;
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return true;
	}
}

