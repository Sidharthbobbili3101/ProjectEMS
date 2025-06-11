package com.example.main.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.main.entity.Bdm_TappedClient;

@Repository
public interface Bdm_TappedClientRepository extends JpaRepository<Bdm_TappedClient, String> {

	

	

	Bdm_TappedClient save(String clientname);


    Bdm_TappedClient findByClientname(String clientname);
}
