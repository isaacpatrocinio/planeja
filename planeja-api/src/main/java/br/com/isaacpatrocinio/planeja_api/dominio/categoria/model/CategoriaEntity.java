package br.com.isaacpatrocinio.planeja_api.dominio.categoria.model;

import br.com.isaacpatrocinio.planeja_api.dominio.lancamento.model.LancamentoEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "categorias")
@Getter
@Setter
public class CategoriaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "nome", nullable = false, length = 30)
    private String nome;
    @Column(name = "ativo")
    private Boolean ativo;

    @PrePersist
    public void prePersist() {
        setAtivo(true);
    }
}