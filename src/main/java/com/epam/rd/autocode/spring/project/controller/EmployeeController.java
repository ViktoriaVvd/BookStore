package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.dto.EmployeeUpdateDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/employees")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    public String getAllEmployees(
            @RequestParam(defaultValue = "id") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            Model model) {
        model.addAttribute("employees", employeeService.getAllEmployeeRows(sortField, sortDir));
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
        return "employees/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("employee", new EmployeeDTO());
        return "employees/form";
    }

    @PostMapping("/add")
    public String addEmployee(
            @Valid @ModelAttribute("employee") EmployeeDTO employeeDTO,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "employees/form";
        }
        try {
            employeeService.addEmployee(employeeDTO);
        } catch (AlreadyExistException e) {
            bindingResult.rejectValue("email", "error.employee.alreadyExists");
            return "redirect:/employees";
        }
        return "redirect:/employees";
    }

    @GetMapping("/edit/{email}")
    public String showEditForm(@PathVariable String email, Model model) {
        EmployeeDTO employee = employeeService.getEmployeeByEmail(email);

        EmployeeUpdateDTO dto = new EmployeeUpdateDTO();
        dto.setName(employee.getName());
        dto.setPhone(employee.getPhone());
        dto.setBirthDate(employee.getBirthDate());

        model.addAttribute("employeeEmail", email);
        model.addAttribute("employee", dto);
        return "employees/edit";
    }

    @PostMapping("/edit/{email}")
    public String updateEmployee(
            @PathVariable String email,
            @Valid @ModelAttribute("employee") EmployeeUpdateDTO dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("employeeEmail", email);
            return "employees/edit";
        }
        employeeService.updateEmployeeByEmail(email, dto);
        redirectAttributes.addFlashAttribute("successMessage", "employee.updated");
        return "redirect:/employees";
    }

    @PostMapping("/block")
    public String block(
            @RequestParam String email,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        if (isSelf(authentication, email)) {
            return selfDenied(redirectAttributes);
        }
        employeeService.setBlocked(email, true);
        redirectAttributes.addFlashAttribute("successMessage", "employee.blocked");
        return "redirect:/employees";
    }

    @PostMapping("/unblock")
    public String unblock(
            @RequestParam String email,
            RedirectAttributes redirectAttributes) {
        employeeService.setBlocked(email, false);
        redirectAttributes.addFlashAttribute("successMessage", "employee.unblocked");
        return "redirect:/employees";
    }

    @PostMapping("/delete/{email}")
    public String deleteEmployee(
            @PathVariable String email,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        if (isSelf(authentication, email)) {
            return selfDenied(redirectAttributes);
        }
        employeeService.deleteEmployeeByEmail(email);
        redirectAttributes.addFlashAttribute("successMessage", "employee.deleted");
        return "redirect:/employees";
    }

    private boolean isSelf(Authentication authentication, String email) {
        return authentication.getName().equalsIgnoreCase(email.trim());
    }

    private String selfDenied(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("errorMessage", "admin.selfDenied");
        return "redirect:/employees";
    }
}