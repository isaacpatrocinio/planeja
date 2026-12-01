package br.com.isaacpatrocinio.planeja_api.dominio.lancamento.model;

import br.com.isaacpatrocinio.planeja_api.dominio.cartao.model.CartaoEntity;
import br.com.isaacpatrocinio.planeja_api.dominio.categoria.model.CategoriaEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "lancamentos")
@Getter @Setter
public class LancamentoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column
    private UUID id;

    @Column(nullable = false)
    private String descricao;

    @Column(nullable = false)
    @Enumerated(value = EnumType.STRING)
    private TipoLancamento tipo;

    @Column(nullable = false)
    private LocalDate data;

    @Column(precision = 15, scale = 2)
    private BigDecimal valor;

    @ManyToOne
    @JoinColumn(name = "categoria_id", nullable = false)
    private CategoriaEntity categoria;

    @ManyToOne
    @JoinColumn(name = "cartao_id", nullable = true)
    private CartaoEntity cartao;
}