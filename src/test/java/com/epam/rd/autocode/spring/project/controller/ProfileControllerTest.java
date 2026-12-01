package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.ClientUpdateDTO;
import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.dto.EmployeeUpdateDTO;
import com.epam.rd.autocode.spring.project.service.ClientService;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileControllerTest {

    @Mock
    private ClientService clientService;
    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private ProfileController profileController;

    @Test
    void profile_WhenClientRole_ReturnsClientAccountView() {
        Authentication auth = new UsernamePasswordAuthenticationToken(
                "client@test.com", "pass", AuthorityUtils.createAuthorityList("ROLE_CLIENT"));
        ClientDTO client = new ClientDTO();
        client.setName("Maria");
        when(clientService.getClientByEmail("client@test.com")).thenReturn(client);
        Model model = new ConcurrentModel();

        String view = profileController.profile(auth, model);

        assertEquals("accounts/client", view);
        assertSame(client, model.getAttribute("client"));
        ClientUpdateDTO form = (ClientUpdateDTO) model.getAttribute("profileForm");
        assertEquals("Maria", form.getName());
    }

    @Test
    void profile_WhenEmployeeOrAdminRole_ReturnsEmployeeAccountView() {
        Authentication adminAuth = new UsernamePasswordAuthenticationToken(
                "admin@test.com", "pass", AuthorityUtils.createAuthorityList("ROLE_ADMIN"));
        EmployeeDTO employee = new EmployeeDTO();
        when(employeeService.getEmployeeByEmail("admin@test.com")).thenReturn(employee);
        Model model = new ConcurrentModel();

        String view = profileController.profile(adminAuth, model);

        assertEquals("accounts/employee", view);
        assertSame(employee, model.getAttribute("employee"));
    }

    @Test
    void profile_WhenUnsupportedRole_ThrowsAccessDeniedException() {
        Authentication auth = new UsernamePasswordAuthenticationToken(
                "guest@test.com", "pass", AuthorityUtils.createAuthorityList("ROLE_GUEST"));
        Model model = new ConcurrentModel();

        assertThrows(AccessDeniedException.class, () -> profileController.profile(auth, model));
    }

    @Test
    void updateClient_WhenValid_UpdatesOwnNameAndRedirects() {
        Authentication auth = new UsernamePasswordAuthenticationToken("client@test.com", "pass");
        ClientUpdateDTO form = new ClientUpdateDTO();
        form.setName("New Name");
        BindingResult bindingResult = new BeanPropertyBindingResult(form, "profileForm");
        RedirectAttributes ra = new RedirectAttributesModelMap();

        String view = profileController.updateClient(auth, form, bindingResult, ra);

        assertEquals("redirect:/books/allBooks", view);
        assertEquals("profile.updated", ra.getFlashAttributes().get("successMessage"));
        verify(clientService).updateOwnName("client@test.com", form);
    }

    @Test
    void updateClient_WhenErrors_SetsErrorFlashAttribute() {
        Authentication auth = new UsernamePasswordAuthenticationToken("client@test.com", "pass");
        ClientUpdateDTO form = new ClientUpdateDTO();
        BindingResult bindingResult = new BeanPropertyBindingResult(form, "profileForm");
        bindingResult.reject("invalid");
        RedirectAttributes ra = new RedirectAttributesModelMap();

        String view = profileController.updateClient(auth, form, bindingResult, ra);

        assertEquals("redirect:/books/allBooks", view);
        assertEquals("error.name.invalid", ra.getFlashAttributes().get("errorMessage"));
        verifyNoInteractions(clientService);
    }

    @Test
    void updateEmployee_WhenValid_SetsEmailUpdatesAndRedirects() {
        Authentication auth = new UsernamePasswordAuthenticationToken("emp@test.com", "pass");
        EmployeeUpdateDTO dto = new EmployeeUpdateDTO();
        BindingResult bindingResult = new BeanPropertyBindingResult(dto, "employee");
        RedirectAttributes ra = new RedirectAttributesModelMap();

        String view = profileController.updateEmployee(auth, dto, bindingResult, ra);

        assertEquals("redirect:/profile", view);
        assertEquals("emp@test.com", dto.getEmail());
        assertEquals("profile.updated", ra.getFlashAttributes().get("successMessage"));
        verify(employeeService).updateEmployeeByEmail("emp@test.com", dto);
    }

    @Test
    void updateEmployee_WhenErrors_SetsErrorFlashAttributeAndRedirects() {
        Authentication auth = new UsernamePasswordAuthenticationToken("emp@test.com", "pass");
        EmployeeUpdateDTO dto = new EmployeeUpdateDTO();
        BindingResult bindingResult = new BeanPropertyBindingResult(dto, "employee");
        bindingResult.reject("invalid");
        RedirectAttributes ra = new RedirectAttributesModelMap();

        String view = profileController.updateEmployee(auth, dto, bindingResult, ra);

        assertEquals("redirect:/profile", view);
        assertEquals("error.name.invalid", ra.getFlashAttributes().get("errorMessage"));
        verifyNoInteractions(employeeService);
    }
}