package com.epam.rd.autocode.spring.project.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

import java.util.Locale;

@Component
@RequiredArgsConstructor
public class ErrorViewResolver {

    private final MessageSource messageSource;

    public String render(Model model, HttpServletRequest request, int statusCode, String rawOrKeyMessage, String fallbackKey) {
        HttpStatus status = HttpStatus.resolve(statusCode) != null
                ? HttpStatus.resolve(statusCode)
                : HttpStatus.INTERNAL_SERVER_ERROR;
        Locale locale = LocaleContextHolder.getLocale();
        String resolvedMessage = resolveMessage(rawOrKeyMessage, fallbackKey, locale);
        Object errorUri = request.getAttribute("jakarta.servlet.error.request_uri");
        String path = errorUri != null ? errorUri.toString() : request.getRequestURI();
        model.addAttribute("status", status.value());
        model.addAttribute("errorPhrase", status.getReasonPhrase());
        model.addAttribute("message", resolvedMessage);
        model.addAttribute("path", path);

        return "errors/error";
    }

    private String resolveMessage(String rawOrKeyMessage, String fallbackKey, Locale locale) {
        if (rawOrKeyMessage != null && !rawOrKeyMessage.isBlank()) {
            try {
                return messageSource.getMessage(rawOrKeyMessage, null, locale);
            } catch (NoSuchMessageException ignored) {
                return rawOrKeyMessage;
            }
        }
        return messageSource.getMessage(fallbackKey, null, locale);
    }
}