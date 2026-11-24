package com.epam.rd.autocode.spring.project.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Locale;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(NotFoundException ex, Model model, HttpServletRequest request) {
        return buildErrorView(model, request, HttpStatus.NOT_FOUND, ex.getMessage(), "error.unexpected");
    }

    @ExceptionHandler(AlreadyExistException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleAlreadyExists(AlreadyExistException ex, Model model, HttpServletRequest request) {
        return buildErrorView(model, request, HttpStatus.CONFLICT, ex.getMessage(), "error.unexpected");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNoResourceFound(NoResourceFoundException ex, Model model, HttpServletRequest request) {
        return buildErrorView(model, request, HttpStatus.NOT_FOUND, "error.notFound", "error.notFound");
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessDenied(AccessDeniedException ex, Model model, HttpServletRequest request) {
        return buildErrorView(model, request, HttpStatus.FORBIDDEN, "error.accessDenied", "error.accessDenied");
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleUnexpected(Exception ex, Model model, HttpServletRequest request) {
        return buildErrorView(model, request, HttpStatus.INTERNAL_SERVER_ERROR, "error.unexpected", "error.unexpected");
    }

    private String buildErrorView(
            Model model,
            HttpServletRequest request,
            HttpStatus status,
            String rawMessage,
            String fallbackKey) {
        Locale locale = LocaleContextHolder.getLocale();
        String resolvedMessage = resolveMessage(rawMessage, fallbackKey, locale);

        model.addAttribute("status", status.value());
        model.addAttribute("errorPhrase", status.getReasonPhrase());
        model.addAttribute("message", resolvedMessage);
        model.addAttribute("path", request.getRequestURI());
        return "errors/error";
    }

    private String resolveMessage(String rawMessage, String fallbackKey, Locale locale) {
        if (rawMessage != null && !rawMessage.isBlank()) {
            try {
                return messageSource.getMessage(rawMessage, null, locale);
            } catch (NoSuchMessageException ignored) {
                return rawMessage;
            }
        }
        return messageSource.getMessage(fallbackKey, null, locale);
    }
}