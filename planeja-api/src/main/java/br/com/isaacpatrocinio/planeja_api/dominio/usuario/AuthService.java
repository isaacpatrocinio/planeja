package br.com.isaacpatrocinio.planeja_api.dominio.usuario;

import br.com.isaacpatrocinio.planeja_api.common.exceptions.UnauthorizedException;
import br.com.isaacpatrocinio.planeja_api.common.exceptions.ValidationException;
import br.com.isaacpatrocinio.planeja_api.common.validation.CampoInvalido;
import br.com.isaacpatrocinio.planeja_api.dominio.usuario.dto.AuthResponse;
import br.com.isaacpatrocinio.planeja_api.dominio.usuario.dto.LoginForm;
import br.com.isaacpatrocinio.planeja_api.dominio.usuario.dto.UsuarioCadastroForm;
import br.com.isaacpatrocinio.planeja_api.dominio.usuario.model.UsuarioEntity;
import br.com.isaacpatrocinio.planeja_api.infra.security.JwtService;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    private final PasswordEncoder encoder;

    private final UsuarioRepository usuarioRepository;

    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            JwtService jwtService,
            PasswordEncoder encoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
        this.encoder = encoder;
    }

    public AuthResponse cadastrar(UsuarioCadastroForm form) {
        if (usuarioRepository.existsByLogin(form.login())) {
            throw new ValidationException(List.of(new CampoInvalido("login", "Login já existente.")));
        }

        String senhaCriptografada = encoder.encode(form.senha());

        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setNome(form.nome());
        usuario.setLogin(form.login());
        usuario.setSenha(senhaCriptografada);

        usuarioRepository.save(usuario);

        return toAuthResponse(usuario);
    }

    public AuthResponse autenticar(LoginForm form) {
        UsuarioEntity usuario = usuarioRepository
                .findByLogin(form.login())
                .orElseThrow(() -> new UnauthorizedException("Login ou senha inválidos."));
        boolean senhasBatem = encoder.matches(form.senha(), usuario.getSenha());
        if (!senhasBatem) {
            throw new UnauthorizedException("Login ou senha inválidos.");
        }

        return toAuthResponse(usuario);
    }

    public AuthResponse toAuthResponse(UsuarioEntity entity) {
        var token = jwtService.gerarToken(entity);
        var tipoToken = "Bearer";
        var expiraEm = jwtService.getExpirationInSeconds();
        var nomeUsuario = entity.getNome();

        return new AuthResponse(
                token,
                tipoToken,
                expiraEm,
                nomeUsuario
        );
    }
}
