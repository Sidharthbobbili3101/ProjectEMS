package com.example.main.controller;

import com.example.main.entity.Rms_Employee;
import com.example.main.service.Rms_Employee_Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rmsemployees")
public class Rms_Employee_Controller {

    @Autowired
    private Rms_Employee_Service employeeService;

    @PostMapping
    public ResponseEntity<Rms_Employee> createEmployee(@RequestBody Rms_Employee employee) {
        Rms_Employee newEmployee = employeeService.saveEmployee(employee);
        return ResponseEntity.ok(newEmployee);
    }

    @GetMapping
    public ResponseEntity<List<Rms_Employee>> getAllEmployees() {
        List<Rms_Employee> employees = employeeService.getAllEmployees();
        return ResponseEntity.ok(employees);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Rms_Employee> getEmployeeById(@PathVariable("id") String employeeId) {
        Rms_Employee employee = employeeService.getEmployeeById(employeeId);
        if (employee != null) {
            return ResponseEntity.ok(employee);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Rms_Employee> updateEmployee(
            @PathVariable("id") String employeeId, @RequestBody Rms_Employee employee) {
        Rms_Employee updatedEmployee = employeeService.updateEmployee(employeeId, employee);
        if (updatedEmployee != null) {
            return ResponseEntity.ok(updatedEmployee);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable("id") String employeeId) {
        employeeService.deleteEmployee(employeeId);
        return ResponseEntity.noContent().build();
    }
}
