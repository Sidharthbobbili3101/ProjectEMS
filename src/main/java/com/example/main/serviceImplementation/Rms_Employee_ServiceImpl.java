package com.example.main.serviceImplementation;

import com.example.main.entity.Rms_Employee;
import com.example.main.repository.Rms_Employee_Repository;
import com.example.main.service.Rms_Employee_Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class Rms_Employee_ServiceImpl implements Rms_Employee_Service {

    @Autowired
    private Rms_Employee_Repository employeeRepository;

    @Override
    public Rms_Employee saveEmployee(Rms_Employee employee) {
        return employeeRepository.save(employee);
    }

    @Override
    public List<Rms_Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    @Override
    public Rms_Employee getEmployeeById(String employeeId) {
        return employeeRepository.findById(employeeId).orElse(null);
    }

    @Override
    public Rms_Employee updateEmployee(String employeeId, Rms_Employee employee) {
        Rms_Employee existingEmployee = employeeRepository.findById(employeeId).orElse(null);
        if (existingEmployee != null) {
            existingEmployee.setFirstName(employee.getFirstName());
            existingEmployee.setLastName(employee.getLastName());
            existingEmployee.setEmployeeEmail(employee.getEmployeeEmail());
            existingEmployee.setPhoneNumber(employee.getPhoneNumber());
            existingEmployee.setReferencePersonId(employee.getReferencePersonId());
            return employeeRepository.save(existingEmployee);
        }
        return null;
    }

    @Override
    public void deleteEmployee(String employeeId) {
        employeeRepository.deleteById(employeeId);
    }
}
