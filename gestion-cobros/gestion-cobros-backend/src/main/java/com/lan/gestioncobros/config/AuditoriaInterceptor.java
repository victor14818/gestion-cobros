package com.lan.gestioncobros.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.lan.gestioncobros.dto.CustomAuditableRequest;
import com.lan.gestioncobros.service.AuditoriaService;

@Component
public class AuditoriaInterceptor implements HandlerInterceptor {

    private final AuditoriaService auditoriaService;

    public AuditoriaInterceptor(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    @Override
    public void afterCompletion(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler,
            Exception ex) {

        String evento = request.getMethod() + " " + request.getRequestURI();

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        String usuario = (auth != null && auth.isAuthenticated()
                && !"anonymousUser".equals(auth.getPrincipal()))
                ? auth.getName()
                : "system";

        Object body = request.getAttribute("AUDIT_BODY");

        String resumen;

        if (body instanceof CustomAuditableRequest auditable) {
            resumen = auditable.toAuditSummary()
                    + ", status=" + response.getStatus();
        } else {
            resumen = "status=" + response.getStatus();
        }

        auditoriaService.log(evento, resumen, usuario);
    }
}