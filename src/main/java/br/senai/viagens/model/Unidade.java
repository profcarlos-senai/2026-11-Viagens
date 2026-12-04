package br.senai.viagens.model;

import jakarta.persistence.*;

@Entity
@Table(name = "unidades", uniqueConstraints = @UniqueConstraint(name = "unidades_cidade_uf_unico", columnNames = {"cidade", "uf"}))
public class Unidade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String cidade;

    @Column(nullable = false, length = 2)
    private String uf;

    protected Unidade() { }

    public Unidade(String cidade, String uf) {
        this.cidade = cidade;
        this.uf = uf;
    }

    public Integer getId() { return id; }
    public String getCidade() { return cidade; }
    public String getUf() { return uf; }
    public void atualizar(String cidade, String uf) { this.cidade = cidade; this.uf = uf; }
}
