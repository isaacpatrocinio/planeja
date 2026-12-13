package br.com.isaacpatrocinio.planeja_api.infra.security;

import br.com.isaacpatrocinio.planeja_api.dominio.usuario.UsuarioRepository;
import br.com.isaacpatrocinio.planeja_api.dominio.usuario.model.UsuarioEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class JwtService {

    private static final String ALGORITMO = "HmacSHA256";
    private final UsuarioRepository usuarioRepository;

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration-seconds}")
    private Long expirationInSeconds;

    private final ObjectMapper objectMapper;

    public JwtService(ObjectMapper objectMapper, UsuarioRepository usuarioRepository) {
        this.objectMapper = objectMapper;
        this.usuarioRepository = usuarioRepository;
    }

    public long getExpirationInSeconds() {
        return expirationInSeconds;
    }

    private long calcularTempoDeExpiracaoTokenEmSegundos() {
        return Instant.now()
                .plusSeconds(expirationInSeconds)
                .getEpochSecond();
    }

    private String toBase64Url(String valor) {
        return Base64
                .getUrlEncoder()
                .withoutPadding()
                .encodeToString(valor.getBytes(StandardCharsets.UTF_8));
    }

    public String toJson(Object objeto) {
        try {
            return objectMapper.writeValueAsString(objeto);
        } catch (JacksonException e) {
            throw new IllegalStateException("Erro ao gerar JSON.", e);
        }
    }

    public String gerarToken(UsuarioEntity usuario) {
        long expiration = calcularTempoDeExpiracaoTokenEmSegundos();

        Map<String, Object> headerMap = new LinkedHashMap<>();
        headerMap.put("alg", "HS256");
        headerMap.put("typ", "JWT");
        String header = toBase64Url(toJson(headerMap));

        Map<String, Object> payloadMap = new LinkedHashMap<>();
        payloadMap.put("sub", usuario.getId().toString());
        payloadMap.put("nome", usuario.getNome());
        payloadMap.put("exp", expiration);

        String payload = toBase64Url(toJson(payloadMap));

        String assinatura = assinar(header + "." + payload);

        return header + "." + payload + "." + assinatura;
    }

    private String assinar(String conteudoAssinatura) {
        try {
            Mac mac = Mac.getInstance(ALGORITMO);
            byte[] bytesSecret = secret.getBytes(StandardCharsets.UTF_8);

            var chavePrivada = new SecretKeySpec(bytesSecret, ALGORITMO);
            mac.init(chavePrivada);

            var assinatura = mac.doFinal(conteudoAssinatura.getBytes(StandardCharsets.UTF_8));
            return Base64
                    .getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(assinatura);
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao gerar JWT.", e);
        }
    }

    public boolean isTokenValido(String token) {
        if(token == null || token.isBlank()) {
            return false;
        }

        String[] partesToken = token.split("\\.");
        if (partesToken.length != 3) {
            return false;
        }

        String header = partesToken[0];
        String payload = partesToken[1];
        String assinaturaToken = partesToken[2];

        String assinaturaEsperada = assinar(header + "." + payload);
        if (!assinaturaEsperada.equals(assinaturaToken)) {
            return false;
        }

        byte[] payloadDecodificadoBytes = Base64.getUrlDecoder().decode(payload.getBytes(StandardCharsets.UTF_8));
        String payloadDecodificado = new String(payloadDecodificadoBytes, StandardCharsets.UTF_8);

        JsonNode json = objectMapper.readTree(payloadDecodificado);
        long exp = json.get("exp").asLong();

        return Instant.now().getEpochSecond() < exp;
    }

    public UsuarioEntity getUsuarioByToken(String token) {
        String[] partesToken = token.split("\\.");
        String header = partesToken[0];
        String payload = partesToken[1];
        String assinaturaToken = partesToken[2];

        byte[] payloadDecodificadoBytes = Base64.getUrlDecoder().decode(payload);
        String payloadDecodificado = new String(payloadDecodificadoBytes, StandardCharsets.UTF_8);

        JsonNode json = objectMapper.readTree(payloadDecodificado);
        String subjectUsuario = json.get("sub").asString();

        return usuarioRepository
                .findById(UUID.fromString(subjectUsuario))
                .orElseThrow(() -> new RuntimeException("Erro ao resolver o usuário."));
    }
}