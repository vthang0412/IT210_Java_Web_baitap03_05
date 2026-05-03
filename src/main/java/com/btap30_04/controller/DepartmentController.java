package com.btap30_04.controller;

import com.btap30_04.dto.DepartmentDTO;
import com.btap30_04.entity.Department;
import com.btap30_04.repository.DepartmentRepository;
import com.btap30_04.service.DepartmentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/departments")
public class DepartmentController {

    private final DepartmentService departmentService;
    private final DepartmentRepository departmentRepository;

    public DepartmentController(DepartmentService departmentService,
                                DepartmentRepository departmentRepository) {
        this.departmentService = departmentService;
        this.departmentRepository = departmentRepository;
    }

    @GetMapping("")
    public String list(Model model) {
        model.addAttribute("departments", departmentRepository.findAll());
        return "department-list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("departmentDTO", new DepartmentDTO());
        return "department-form";
    }

    @PostMapping("/add")
    public String addDepartment(@ModelAttribute DepartmentDTO dto, RedirectAttributes ra) {
        try {
            Department dept = new Department(dto.getName(), dto.getLocation());
            departmentRepository.save(dept);
            ra.addFlashAttribute("msg", "Đã thêm phòng ban '" + dto.getName() + "' thành công");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi khi thêm phòng ban: " + e.getMessage());
        }
        return "redirect:/departments";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {

        try {
            int count = departmentService.deleteDepartment(id);
            ra.addFlashAttribute("msg",
                    "Đã xóa phòng ban và cập nhật " + count + " nhân viên");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi khi xóa phòng ban: " + e.getMessage());
        }

        return "redirect:/departments";
    }
}