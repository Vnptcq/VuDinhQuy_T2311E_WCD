package com.example.wcd.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.wcd.entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
    Page<Employee> findByEmpNameContainingOrAddressContainingOrDepartment_DeptNameContaining(
            String name, String address, String deptName, Pageable pageable);
}
