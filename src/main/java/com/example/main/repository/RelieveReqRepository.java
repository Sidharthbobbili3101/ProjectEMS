package com.example.main.repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.main.entity.RelieveReq;

@Repository
public interface RelieveReqRepository extends JpaRepository<RelieveReq,Long > {

	List<RelieveReq> findByStatus(String status);
	
	List<RelieveReq> findByStatusIn(List<String> statuses);
	

}
