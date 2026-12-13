package br.com.isaacpatrocinio.planeja_api.infra.security;

import br.com.isaacpatrocinio.planeja_api.dominio.usuario.model.UsuarioEntity;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtService jwtService;

    public AuthInterceptor(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public boolean preHandle(   
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler
    ) throws Exception {

        if("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authorization = request.getHeader("Authorization");
        if(authorization == null || !authorization.startsWith("Bearer ")) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            return false;
        }

        String token = authorization.substring(7);
        if(!jwtService.isTokenValido(token)) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            return false;
        }

        UsuarioEntity usuarioAutenticado = jwtService.getUsuarioByToken(token);
        request.setAttribute("usuarioAutenticado", usuarioAutenticado);
        return true;
    }
}
