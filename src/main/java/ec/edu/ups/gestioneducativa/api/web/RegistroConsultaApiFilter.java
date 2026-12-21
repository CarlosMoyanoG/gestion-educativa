package ec.edu.ups.gestioneducativa.api.web;

import ec.edu.ups.gestioneducativa.api.service.RegistroConsultaApiService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class RegistroConsultaApiFilter extends OncePerRequestFilter {
    public static final String REQUEST_ID = RegistroConsultaApiFilter.class.getName() + ".requestId";
    public static final String CONSUMER_ID = RegistroConsultaApiFilter.class.getName() + ".consumerId";
    private static final Logger LOG = LoggerFactory.getLogger(RegistroConsultaApiFilter.class);
    private static final String PATH = "/api/v1/consultas-academicas/calificaciones";
    private final RegistroConsultaApiService service;

    public RegistroConsultaApiFilter(RegistroConsultaApiService service) {
        this.service = service;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String contextPath = request.getContextPath();
        String requestPath = request.getRequestURI().substring(contextPath.length());
        return !PATH.equals(requestPath);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String requestId = UUID.randomUUID().toString();
        request.setAttribute(REQUEST_ID, requestId);
        response.setHeader("X-Request-ID", requestId);
        try {
            chain.doFilter(request, response);
        } finally {
            Integer consumerId = (Integer) request.getAttribute(CONSUMER_ID);
            try {
                service.registrar(requestId, consumerId, response.getStatus());
            } catch (RuntimeException ex) {
                LOG.error("No se pudo persistir la traza de consulta {} ({})", requestId,
                        ex.getClass().getSimpleName());
            }
        }
    }
}
