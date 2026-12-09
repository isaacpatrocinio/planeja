package br.com.isaacpatrocinio.planeja_api.infra.security;

import br.com.isaacpatrocinio.planeja_api.dominio.usuario.model.UsuarioEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class JwtService {

    private static final String ALGORITMO = "HmacSHA256";

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration-seconds}")
    private Long expirationInSeconds;

    private final ObjectMapper objectMapper;

    public JwtService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public long getExpirationInSeconds() {
        return expirationInSeconds;
    }

    private long calcularTempoDeExpiracaoEmSegundos() {
        return Instant.now().plusSeconds(expirationInSeconds).getEpochSecond();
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
        } catch(JacksonException e) {
            throw new IllegalStateException("Erro ao gerar o payload do JWT.", e);
        }
    }

    public String gerarToken(UsuarioEntity usuario) {
        long expiration = calcularTempoDeExpiracaoEmSegundos();

        Map<String, Object> headerClaims = new LinkedHashMap<>();
        headerClaims.put("alg", "HS256");
        headerClaims.put("typ", "JWT");
        String header = toBase64Url(toJson(headerClaims));

        Map<String, Object> payloadClaims = new LinkedHashMap<>();
        payloadClaims.put("sub", usuario.getId().toString());
        payloadClaims.put("nome", usuario.getNome());
        payloadClaims.put("exp", getExpirationInSeconds());

        String payload = toBase64Url(toJson(payloadClaims));

        String assinatura = assinar(header + "." + payload);

        return header + "." + payload + "." + assinatura;
    }

    private String assinar(String conteudo) {
        try {
            Mac mac = Mac.getInstance(ALGORITMO);

            byte[] bytesSecret = secret.getBytes(StandardCharsets.UTF_8);

            var chavePrivada = new SecretKeySpec(bytesSecret, ALGORITMO);

            mac.init(chavePrivada);

            var assinatura = mac.doFinal(conteudo.getBytes(StandardCharsets.UTF_8));

            return Base64.getUrlEncoder().withoutPadding().encodeToString(assinatura);
        } catch(Exception e) {
            throw new IllegalStateException("Erro ao gerar JWT.", e);
        }
    }
}
