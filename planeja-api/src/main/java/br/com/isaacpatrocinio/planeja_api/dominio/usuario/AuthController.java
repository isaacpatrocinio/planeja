package br.com.isaacpatrocinio.planeja_api.dominio.usuario;

import br.com.isaacpatrocinio.planeja_api.dominio.usuario.dto.AuthResponse;
import br.com.isaacpatrocinio.planeja_api.dominio.usuario.dto.LoginForm;
import br.com.isaacpatrocinio.planeja_api.dominio.usuario.dto.UsuarioCadastroForm;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping(value = "/signup")
    public AuthResponse cadastrar(
            @RequestBody @Valid UsuarioCadastroForm form
    )
    {
        return authService.cadastrar(form);
    }

    @PostMapping(value = "/signin")
    public AuthResponse autenticar(
            @RequestBody @Valid LoginForm form,
            HttpServletRequest request
    ) {
        var usuarioRequisicao = request.getAttribute("usuarioAutenticado");
        return authService.autenticar(form);
    }
}
