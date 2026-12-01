package com.epam.rd.autocode.spring.project.exception;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
public class AppErrorController implements ErrorController {

    private final ErrorViewResolver errorViewResolver;

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, HttpServletResponse response, Model model) {
        Object statusAttr = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int statusCode = statusAttr instanceof Integer code
                ? code
                : (response.getStatus() >= 400 ? response.getStatus() : 500);
        response.setStatus(statusCode);
        String messageKey = switch (statusCode) {
            case 403 -> "error.accessDenied";
            case 404 -> "error.notFound";
            default -> "error.unexpected";
        };
        return errorViewResolver.render(model, request, statusCode, messageKey, "error.unexpected");
    }
}