package com.example.main.service;

import com.example.main.entity.Rms_Employee;

import java.util.List;

public interface Rms_Employee_Service {
    Rms_Employee saveEmployee(Rms_Employee employee);
    List<Rms_Employee> getAllEmployees();
    Rms_Employee getEmployeeById(String employeeId);
    Rms_Employee updateEmployee(String employeeId, Rms_Employee employee);
    void deleteEmployee(String employeeId);
}
