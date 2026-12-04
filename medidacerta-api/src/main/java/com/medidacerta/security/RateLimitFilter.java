package com.medidacerta.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.web.filter.OncePerRequestFilter;

/** Limita as consultas públicas (/api/v1/medidas) por IP, em janelas de 1 minuto. */
public class RateLimitFilter extends OncePerRequestFilter {

    private final int limitePorMinuto;
    private final Map<String, long[]> janelas = new ConcurrentHashMap<>();

    public RateLimitFilter(int limitePorMinuto) {
        this.limitePorMinuto = limitePorMinuto;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        if (!req.getRequestURI().startsWith("/api/v1/medidas")) {
            chain.doFilter(req, res);
            return;
        }
        if (janelas.size() > 10_000) {
            janelas.clear();
        }
        long minuto = System.currentTimeMillis() / 60_000L;
        long[] janela = janelas.compute(req.getRemoteAddr(),
                (ip, atual) -> (atual == null || atual[0] != minuto)
                        ? new long[] {minuto, 1}
                        : new long[] {minuto, atual[1] + 1});
        if (janela[1] > limitePorMinuto) {
            res.setStatus(429);
            res.setContentType("application/json");
            res.setCharacterEncoding("UTF-8");
            res.getWriter().write("{\"erro\":\"Limite de requisições excedido. Tente novamente em instantes.\"}");
            return;
        }
        chain.doFilter(req, res);
    }
}
