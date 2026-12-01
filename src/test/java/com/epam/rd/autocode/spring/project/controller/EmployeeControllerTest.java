package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.dto.EmployeeUpdateDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeControllerTest {

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private EmployeeController employeeController;

    @Test
    void getAllEmployees_PopulatesModelAndReversesSortDir() {
        Model model = new ConcurrentModel();
        when(employeeService.getAllEmployeeRows("name", "desc")).thenReturn(List.of());

        String view = employeeController.getAllEmployees("name", "desc", model);

        assertEquals("employees/list", view);
        assertEquals("asc", model.getAttribute("reverseSortDir"));
    }

    @Test
    void showAddForm_AddsEmptyEmployeeDto() {
        Model model = new ConcurrentModel();

        assertEquals("employees/form", employeeController.showAddForm(model));
        assertNotNull(model.getAttribute("employee"));
    }

    @Test
    void addEmployee_WhenValid_AddsAndRedirects() {
        EmployeeDTO dto = new EmployeeDTO();
        BindingResult bindingResult = new BeanPropertyBindingResult(dto, "employee");
        RedirectAttributes ra = new RedirectAttributesModelMap();

        String view = employeeController.addEmployee(dto, bindingResult, ra);

        assertEquals("redirect:/employees", view);
        verify(employeeService).addEmployee(dto);
    }

    @Test
    void addEmployee_WhenValidationFails_ReturnsFormView() {
        EmployeeDTO dto = new EmployeeDTO();
        BindingResult bindingResult = new BeanPropertyBindingResult(dto, "employee");
        bindingResult.reject("invalid");
        RedirectAttributes ra = new RedirectAttributesModelMap();

        assertEquals("employees/form", employeeController.addEmployee(dto, bindingResult, ra));
        verifyNoInteractions(employeeService);
    }

    @Test
    void addEmployee_WhenAlreadyExists_RejectsEmailAndRedirects() {
        EmployeeDTO dto = new EmployeeDTO();
        BindingResult bindingResult = new BeanPropertyBindingResult(dto, "employee");
        RedirectAttributes ra = new RedirectAttributesModelMap();
        doThrow(new AlreadyExistException("Exists")).when(employeeService).addEmployee(dto);

        String view = employeeController.addEmployee(dto, bindingResult, ra);

        assertEquals("redirect:/employees", view);
        assertTrue(bindingResult.hasFieldErrors("email"));
    }

    @Test
    void showEditForm_MapsEmployeeDtoToEmployeeUpdateDto() {
        EmployeeDTO existing = new EmployeeDTO();
        existing.setName("Alice");
        existing.setPhone("+380501112233");
        existing.setBirthDate(LocalDate.of(1995, 5, 10));
        when(employeeService.getEmployeeByEmail("alice@test.com")).thenReturn(existing);

        Model model = new ConcurrentModel();
        String view = employeeController.showEditForm("alice@test.com", model);

        assertEquals("employees/edit", view);
        assertEquals("alice@test.com", model.getAttribute("employeeEmail"));
        EmployeeUpdateDTO form = (EmployeeUpdateDTO) model.getAttribute("employee");
        assertEquals("Alice", form.getName());
        assertEquals("+380501112233", form.getPhone());
        assertEquals(LocalDate.of(1995, 5, 10), form.getBirthDate());
    }

    @Test
    void updateEmployee_WhenValid_UpdatesAndRedirects() {
        EmployeeUpdateDTO dto = new EmployeeUpdateDTO();
        BindingResult bindingResult = new BeanPropertyBindingResult(dto, "employee");
        Model model = new ConcurrentModel();
        RedirectAttributes ra = new RedirectAttributesModelMap();

        String view = employeeController.updateEmployee("alice@test.com", dto, bindingResult, model, ra);

        assertEquals("redirect:/employees", view);
        assertEquals("employee.updated", ra.getFlashAttributes().get("successMessage"));
        verify(employeeService).updateEmployeeByEmail("alice@test.com", dto);
    }

    @Test
    void updateEmployee_WhenErrors_ReturnsEditViewWithEmail() {
        EmployeeUpdateDTO dto = new EmployeeUpdateDTO();
        BindingResult bindingResult = new BeanPropertyBindingResult(dto, "employee");
        bindingResult.reject("invalid");
        Model model = new ConcurrentModel();
        RedirectAttributes ra = new RedirectAttributesModelMap();

        String view = employeeController.updateEmployee("alice@test.com", dto, bindingResult, model, ra);

        assertEquals("employees/edit", view);
        assertEquals("alice@test.com", model.getAttribute("employeeEmail"));
        verifyNoInteractions(employeeService);
    }

    @Test
    void block_WhenSelf_DeniesAction() {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("admin@test.com");
        RedirectAttributes ra = new RedirectAttributesModelMap();

        String view = employeeController.block(" ADMIN@test.com ", auth, ra);

        assertEquals("redirect:/employees", view);
        assertEquals("admin.selfDenied", ra.getFlashAttributes().get("errorMessage"));
        verifyNoInteractions(employeeService);
    }

    @Test
    void block_WhenOtherEmployee_BlocksEmployee() {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("admin@test.com");
        RedirectAttributes ra = new RedirectAttributesModelMap();

        String view = employeeController.block("emp@test.com", auth, ra);

        assertEquals("redirect:/employees", view);
        assertEquals("employee.blocked", ra.getFlashAttributes().get("successMessage"));
        verify(employeeService).setBlocked("emp@test.com", true);
    }

    @Test
    void unblock_UnblocksEmployee() {
        RedirectAttributes ra = new RedirectAttributesModelMap();

        String view = employeeController.unblock("emp@test.com", ra);

        assertEquals("redirect:/employees", view);
        assertEquals("employee.unblocked", ra.getFlashAttributes().get("successMessage"));
        verify(employeeService).setBlocked("emp@test.com", false);
    }

    @Test
    void deleteEmployee_WhenSelf_DeniesAction() {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("admin@test.com");
        RedirectAttributes ra = new RedirectAttributesModelMap();

        String view = employeeController.deleteEmployee("admin@test.com", auth, ra);

        assertEquals("redirect:/employees", view);
        assertEquals("admin.selfDenied", ra.getFlashAttributes().get("errorMessage"));
        verifyNoInteractions(employeeService);
    }

    @Test
    void deleteEmployee_WhenOther_DeletesEmployee() {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("admin@test.com");
        RedirectAttributes ra = new RedirectAttributesModelMap();

        String view = employeeController.deleteEmployee("emp@test.com", auth, ra);

        assertEquals("redirect:/employees", view);
        assertEquals("employee.deleted", ra.getFlashAttributes().get("successMessage"));
        verify(employeeService).deleteEmployeeByEmail("emp@test.com");
    }
}