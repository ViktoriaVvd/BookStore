package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.service.impl.AuthService;
import com.epam.rd.autocode.spring.project.service.registration.NewUserRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @Test
    void loginPage_WhenAnonymousOrNull_ReturnsLoginView() {
        Authentication anon = new AnonymousAuthenticationToken(
                "key", "anonymousUser", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS"));

        assertEquals("auth/login", authController.loginPage(null));
        assertEquals("auth/login", authController.loginPage(anon));
    }

    @Test
    void loginPage_WhenAuthenticated_RedirectsToProfile() {
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);

        assertEquals("redirect:/profile", authController.loginPage(auth));
    }

    @Test
    void registerPage_WhenNotAuthenticated_ReturnsRegisterViewWithEmptyRequest() {
        Model model = new ConcurrentModel();

        String view = authController.registerPage(null, model);

        assertEquals("auth/register", view);
        NewUserRequest attr = (NewUserRequest) model.getAttribute("userRequest");
        assertNotNull(attr);
        assertEquals(Role.CLIENT, attr.role());
        assertEquals("", attr.email());
    }

    @Test
    void registerPage_WhenAuthenticated_RedirectsToBooks() {
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        Model model = new ConcurrentModel();

        assertEquals("redirect:/books/allBooks", authController.registerPage(auth, model));
    }

    @Test
    void register_WhenValid_RegistersClientAndRedirectsToLogin() {
        NewUserRequest input = new NewUserRequest(Role.ADMIN, "John", "john@test.com", "secret123");
        BindingResult bindingResult = new BeanPropertyBindingResult(input, "userRequest");
        RedirectAttributes ra = new RedirectAttributesModelMap();

        String view = authController.register(input, bindingResult, ra);

        assertEquals("redirect:/login", view);
        assertEquals("auth.registered", ra.getFlashAttributes().get("successMessage"));
        verify(authService).register(new NewUserRequest(Role.CLIENT, "John", "john@test.com", "secret123"));
    }

    @Test
    void register_WhenValidationFails_ReturnsRegisterView() {
        NewUserRequest input = new NewUserRequest(Role.CLIENT, "", "bad-email", "");
        BindingResult bindingResult = new BeanPropertyBindingResult(input, "userRequest");
        bindingResult.rejectValue("email", "invalid");
        RedirectAttributes ra = new RedirectAttributesModelMap();

        String view = authController.register(input, bindingResult, ra);

        assertEquals("auth/register", view);
        verifyNoInteractions(authService);
    }

    @Test
    void register_WhenEmailAlreadyExists_RejectsEmailAndReturnsRegisterView() {
        NewUserRequest input = new NewUserRequest(Role.CLIENT, "John", "john@test.com", "secret123");
        BindingResult bindingResult = new BeanPropertyBindingResult(input, "userRequest");
        RedirectAttributes ra = new RedirectAttributesModelMap();
        doThrow(new AlreadyExistException("Exists")).when(authService).register(any());

        String view = authController.register(input, bindingResult, ra);

        assertEquals("auth/register", view);
        assertTrue(bindingResult.hasFieldErrors("email"));
        assertEquals("error.client.alreadyExists", bindingResult.getFieldError("email").getCode());
    }
}