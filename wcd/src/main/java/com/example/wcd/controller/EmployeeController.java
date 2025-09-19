package com.example.wcd.controller;

import com.example.wcd.entity.Department;
import com.example.wcd.entity.Employee;
import com.example.wcd.repository.DepartmentRepository;
import com.example.wcd.repository.EmployeeRepository;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeRepository empRepo;
    private final DepartmentRepository deptRepo;

    public EmployeeController(EmployeeRepository empRepo, DepartmentRepository deptRepo) {
        this.empRepo = empRepo;
        this.deptRepo = deptRepo;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Employee> getById(@PathVariable Integer id) {
        return empRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public Page<Employee> list(@RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size) {
        return empRepo.findAll(PageRequest.of(page, size, Sort.by("empId").descending()));
    }

    @PostMapping
    public ResponseEntity<Employee> createEmployee(@RequestBody Employee employee) {
        if (employee.getDepartment() == null || employee.getDepartment().getDeptId() == null) {
            return ResponseEntity.badRequest().build();
        }

        Department dept = deptRepo.findById(employee.getDepartment().getDeptId())
                .orElseThrow(() -> new RuntimeException("Department not found"));

        employee.setDepartment(dept);
        employee.setStatus("ACTIVE");
        Employee saved = empRepo.save(employee);

        // tăng đếm
        dept.setEmployeeCount((dept.getEmployeeCount() == null ? 0 : dept.getEmployeeCount()) + 1);
        deptRepo.save(dept);

        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Employee> updateEmployee(@PathVariable Integer id, @RequestBody Employee input) {
        return empRepo.findById(id).map(emp -> {

            if (input.getEmpName() != null) emp.setEmpName(input.getEmpName());
            if (input.getAddress() != null) emp.setAddress(input.getAddress());
            if (input.getBirthDate() != null) emp.setBirthDate(input.getBirthDate());
            if (input.getJoinDate() != null) emp.setJoinDate(input.getJoinDate());
            if (input.getStatus() != null) emp.setStatus(input.getStatus());

            Integer oldDeptId = emp.getDepartment() != null ? emp.getDepartment().getDeptId() : null;
            Integer newDeptId = (input.getDepartment() != null) ? input.getDepartment().getDeptId() : oldDeptId;

            if (newDeptId != null && !newDeptId.equals(oldDeptId)) {
                Department newDept = deptRepo.findById(newDeptId)
                        .orElseThrow(() -> new RuntimeException("New department not found"));
                if (oldDeptId != null) {
                    deptRepo.findById(oldDeptId).ifPresent(old -> {
                        old.setEmployeeCount(Math.max(0, (old.getEmployeeCount() == null ? 0 : old.getEmployeeCount()) - 1));
                        deptRepo.save(old);
                    });
                }
                newDept.setEmployeeCount((newDept.getEmployeeCount() == null ? 0 : newDept.getEmployeeCount()) + 1);
                deptRepo.save(newDept);
                emp.setDepartment(newDept);
            }

            Employee saved = empRepo.save(emp);
            return ResponseEntity.ok(saved);
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public Page<Employee> searchEmployees(@RequestParam(defaultValue = "") String keyword,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "5") int size,
                                          @RequestParam(defaultValue = "ASC") String direction) {

        Sort sort = Sort.by("joinDate");
        sort = "DESC".equalsIgnoreCase(direction) ? sort.descending() : sort.ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return empRepo.findByEmpNameContainingOrAddressContainingOrDepartment_DeptNameContaining(
                keyword, keyword, keyword, pageable);
    }

    @PutMapping("/{id}/inactive")
    public ResponseEntity<Employee> inactiveEmployee(@PathVariable Integer id) {
        return empRepo.findById(id).map(emp -> {
            emp.setStatus("INACTIVE");
            return ResponseEntity.ok(empRepo.save(emp));
        }).orElse(ResponseEntity.notFound().build());
    }
}
