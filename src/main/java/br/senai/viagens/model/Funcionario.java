package br.senai.viagens.model;

import jakarta.persistence.*;

@Entity
@Table(name = "funcionarios")
public class Funcionario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(nullable = false, length = 11, unique = true)
    private String cpf;
    @Column(nullable = false, length = 150)
    private String nome;
    @Column(nullable = false, length = 150, unique = true)
    private String email;
    @Column(length = 20)
    private String fone;
    @Column(name = "id_unidade", nullable = false)
    private Integer idUnidade;

    protected Funcionario() { }
    public Funcionario(String cpf, String nome, String email, String fone, Integer idUnidade) {
        this.cpf=cpf; this.nome=nome; this.email=email; this.fone=fone; this.idUnidade=idUnidade;
    }
    public Integer getId() { return id; }
    public String getCpf() { return cpf; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getFone() { return fone; }
    public Integer getIdUnidade() { return idUnidade; }
    public void atualizar(String cpf, String nome, String email, String fone, Integer idUnidade) {
        this.cpf=cpf; this.nome=nome; this.email=email; this.fone=fone; this.idUnidade=idUnidade;
    }
}
