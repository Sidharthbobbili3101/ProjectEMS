package com.example.main.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.main.entity.DocumentVerification;

public interface DocumentVerificationRepository extends JpaRepository<DocumentVerification, Long> {

}
