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
import jakarta.persistence.PrePersist;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RelieveReq {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long relieveId;
    private LocalDate relieveDate;
    private LocalDate resignDate;
    private String reason;
    private String status = "Pending";

//    @OneToOne(fetch = FetchType.LAZY)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    @JsonIgnore
    private Employee employee;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public String getEmployeeId() {
        return employee != null ? employee.getEmployeeId() : null;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public String getEmployeeName() {
        if (employee != null) {
            return employee.getFirstName() + " " + employee.getLastName();
        }
        return null;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public String getJoiningDate() {
        return employee != null ? employee.getDateOfJoin() : null;
    }

    // Automatically set resignDate to current date before persisting
    @PrePersist
    private void setDefaultResignDate() {
        if (this.resignDate == null) {
            this.resignDate = LocalDate.now();
        }
    }
}
