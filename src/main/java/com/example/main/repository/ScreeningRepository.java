package com.example.main.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.main.entity.Screening;

@Repository
public interface ScreeningRepository extends JpaRepository<Screening, Integer>{

	List<Screening> findByemployeeId(String employeeId);

//	Optional<Employee> findByscreeningid(int id);

}
