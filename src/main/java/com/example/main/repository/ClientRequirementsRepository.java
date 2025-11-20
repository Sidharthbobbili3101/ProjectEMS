package com.example.main.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.main.entity.Bdm_Client;
import com.example.main.entity.ClientRequirements;

public interface ClientRequirementsRepository extends JpaRepository<ClientRequirements, Long>{

}
