package br.com.leandro.board.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "card")
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;

    private String descricao;

    private LocalDateTime dataCriacao;

    private Boolean bloqueado;

    @ManyToOne
    @JoinColumn(name = "column_id")
    private Column column;

    private String motivoBloqueio;

    private LocalDateTime dataBloqueio;

    private LocalDateTime dataDesbloqueio;



}
