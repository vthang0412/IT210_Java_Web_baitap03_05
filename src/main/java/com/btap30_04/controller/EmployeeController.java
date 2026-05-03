package com.btap30_04.controller;

import com.btap30_04.dto.EmployeeDTO;
import com.btap30_04.entity.Department;
import com.btap30_04.entity.Employee;
import com.btap30_04.repository.DepartmentRepository;
import com.btap30_04.repository.EmployeeRepository;
import com.btap30_04.repository.EmployeeSpecification;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.util.UUID;

@Controller
public class EmployeeController {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    private final String UPLOAD_DIR = "uploads/";

    public EmployeeController(EmployeeRepository employeeRepository, DepartmentRepository departmentRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }
    @GetMapping("/employees")
    public String list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "name") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge,
            Model model) {

        int size = 5;

        Sort sort = sortDir.equals("asc") ?
                Sort.by(sortField).ascending() :
                Sort.by(sortField).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Specification<Employee> spec =
                EmployeeSpecification.filter(keyword, deptId, minAge, maxAge);

        Page<Employee> employeePage = employeeRepository.findAll(spec, pageable);

        model.addAttribute("employees", employeePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", employeePage.getTotalPages());

        model.addAttribute("keyword", keyword);
        model.addAttribute("deptId", deptId);
        model.addAttribute("minAge", minAge);
        model.addAttribute("maxAge", maxAge);

        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);

        model.addAttribute("departments", departmentRepository.findAll());

        return "employee-list";
    }

    @GetMapping("/employees/add")
    public String showForm(Model model) {
        model.addAttribute("employeeDTO", new EmployeeDTO());
        model.addAttribute("departments", departmentRepository.findAll());
        return "employee-form";
    }

    @PostMapping("/employees/add")
    public String save(@ModelAttribute EmployeeDTO dto) {

        String fileName = "default.png";

        try {
            MultipartFile file = dto.getFile();

            if (file != null && !file.isEmpty()) {

                String originalName = file.getOriginalFilename();
                String newName = UUID.randomUUID() + "_" + originalName;

                String uploadPath = System.getProperty("user.dir") + "/uploads/";

                File dir = new File(uploadPath);
                if (!dir.exists()) {
                    dir.mkdirs();
                }

                file.transferTo(new File(uploadPath + newName));

                fileName = newName;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        Department dept = departmentRepository.findById(dto.getDepartmentId()).orElse(null);

        Employee emp = new Employee(
                dto.getName(),
                dto.getAge(),
                fileName,
                dto.getStatus(),
                dept
        );

        employeeRepository.save(emp);

        return "redirect:/employees";
    }

    @GetMapping("/employees/delete/{id}")
    public String deleteEmployee(@PathVariable Long id, RedirectAttributes ra) {
        try {
            employeeRepository.deleteById(id);
            ra.addFlashAttribute("msg", "Đã xóa nhân viên thành công");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi khi xóa nhân viên");
        }
        return "redirect:/employees";
    }

//    @Transactional
//    @GetMapping("/departments/delete/{id}")
//    public String deleteDept(@PathVariable Long id, RedirectAttributes ra) {
//
//        Department dept = departmentRepository.findById(id).orElse(null);
//
//        if (dept == null) {
//            ra.addFlashAttribute("msg", "Không tìm thấy phòng ban");
//            return "redirect:/departments";
//        }
//
//        int count = 0;
//
//        for (Employee e : employeeRepository.findAll()) {
//            if (e.getDepartment() != null && e.getDepartment().getId().equals(id)) {
//                e.setDepartment(null);
//                count++;
//            }
//        }
//
//        employeeRepository.saveAll(employeeRepository.findAll());
//
//        departmentRepository.delete(dept);
//
//        ra.addFlashAttribute("msg", "Đã xóa phòng ban và cập nhật " + count + " nhân viên");
//
//        return "redirect:/departments";
//    }
}