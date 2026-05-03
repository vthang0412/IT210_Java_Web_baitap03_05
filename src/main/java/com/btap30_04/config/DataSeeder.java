package com.btap30_04.config;

import com.btap30_04.entity.Department;
import com.btap30_04.entity.Employee;
import com.btap30_04.repository.DepartmentRepository;
import com.btap30_04.repository.EmployeeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner initData(DepartmentRepository deptRepo, EmployeeRepository empRepo) {
        return args -> {
            if (deptRepo.count() == 0) {

                Department it = new Department("IT", "Ha Noi");
                Department hr = new Department("HR", "Ho Chi Minh");
                Department finance = new Department("Finance", "Da Nang");
                Department marketing = new Department("Marketing", "Ha Noi");
                Department sales = new Department("Sales", "Ho Chi Minh");

                deptRepo.save(it);
                deptRepo.save(hr);
                deptRepo.save(finance);
                deptRepo.save(marketing);
                deptRepo.save(sales);

                empRepo.save(new Employee("Thang", 20, "img1.jpg", "ACTIVE", it));
                empRepo.save(new Employee("Dat", 22, "img2.jpg", "INACTIVE", it));
                empRepo.save(new Employee("Mai", 21, "img3.jpg", "ACTIVE", hr));
                empRepo.save(new Employee("Linh", 25, "img4.jpg", "ACTIVE", finance));
                empRepo.save(new Employee("Hieu", 23, "img5.jpg", "ACTIVE", marketing));
            }
        };
    }
}