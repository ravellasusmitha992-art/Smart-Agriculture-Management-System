package com.smartagri.controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
@ControllerAdvice
public class WebErrors {
    @org.springframework.web.bind.annotation.ModelAttribute("canWrite")
    public boolean canWrite(org.springframework.security.core.Authentication auth) {
        return auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public org.springframework.web.servlet.ModelAndView badInput(IllegalArgumentException ex, Model model, jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        return error(HttpStatus.BAD_REQUEST, ex.getMessage(), model, request, response);
    }
    @ExceptionHandler(java.util.NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public org.springframework.web.servlet.ModelAndView missing(Model model, jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        return error(HttpStatus.NOT_FOUND, "The requested record no longer exists.", model, request, response);
    }
    @ExceptionHandler({org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class,
            org.springframework.web.bind.MissingServletRequestParameterException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public org.springframework.web.servlet.ModelAndView invalidParameter(Model model, jakarta.servlet.http.HttpServletRequest request,
            jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        return error(HttpStatus.BAD_REQUEST, "A required parameter is missing or invalid", model, request, response);
    }
    private org.springframework.web.servlet.ModelAndView error(HttpStatus status, String message, Model model, jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {
        if (request.getServletPath().startsWith("/api/") || request.getRequestURI().startsWith(request.getContextPath()+"/api/")) {
            response.setStatus(status.value());
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            new com.fasterxml.jackson.databind.ObjectMapper().writeValue(response.getWriter(),new ApiError(message));
            return null;
        }
        model.addAttribute("message", message);
        return new org.springframework.web.servlet.ModelAndView("invalid-input", model.asMap(), status);
    }
}
