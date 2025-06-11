package com.example.main.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.main.entity.lms_clients;

public interface Lms_ClientRepository extends JpaRepository<lms_clients, Long> {
}