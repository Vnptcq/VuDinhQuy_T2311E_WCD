package com.example.wcd.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.wcd.entity.Department;

public interface DepartmentRepository extends JpaRepository<Department, Integer> {}
