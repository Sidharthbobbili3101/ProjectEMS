package com.example.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.main.entity.Bdm_Client;
import com.example.main.entity.Employee;

@Repository
public interface Bdm_Client_Repository extends JpaRepository<Bdm_Client, Integer>{
	
	 
//	@Query("SELECT b.companyName FROM Bdm_Client b WHERE :employeeName IN elements(b.employees)")
//	List<String> findCompanyNameByEmployeeName(@Param("employeeName") String employeeName);
//
//	@Query("SELECT b.companyName FROM Bdm_Client b WHERE :employeeName IN elements(b.employee)")
//	List<String> findCompanyNameByEmployeeName(@Param("employeeName") String employeeName);
//

//	@Query(value = "SELECT c.company_name FROM bdm_client c JOIN bdm_client_employee e ON c.company_id = e.bdm_client_company_id WHERE e.employee = :employeeName", nativeQuery = true)
//	List<String> findCompanyNameByEmployeeName(@Param("employeeName") String employeeName);

	
	 @Query(value = """
		        SELECT c.company_name 
		        FROM bdm_client c 
		        JOIN bdm_client_employee e 
		            ON c.company_id = e.bdm_client_company_id 
		        WHERE LOWER(TRIM(e.employee)) = LOWER(TRIM(:employeeName))
		        """, nativeQuery = true)
		    List<String> findCompanyNameByEmployeeName(@Param("employeeName") String employeeName);


}
