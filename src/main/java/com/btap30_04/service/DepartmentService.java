package com.btap30_04.service;

import com.btap30_04.entity.Department;
import com.btap30_04.entity.Employee;
import com.btap30_04.repository.DepartmentRepository;
import com.btap30_04.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    public DepartmentService(DepartmentRepository departmentRepository,
                             EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    @Transactional
    public int deleteDepartment(Long id) {

        Department dept = departmentRepository.findById(id).orElse(null);
        if (dept == null) return 0;

        List<Employee> employees = employeeRepository.findAll();
        int count = 0;

        for (Employee e : employees) {
            if (e.getDepartment() != null && e.getDepartment().getId().equals(id)) {
                e.setDepartment(null);
                count++;
            }
        }

        employeeRepository.saveAll(employees);
        departmentRepository.delete(dept);

        return count;
    }
}