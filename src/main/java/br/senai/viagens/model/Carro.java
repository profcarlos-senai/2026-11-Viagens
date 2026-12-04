package br.senai.viagens.model;

import jakarta.persistence.*;

@Entity
@Table(name = "carros")
public class Carro {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(nullable = false, length = 8, unique = true)
    private String placa;
    @Column(nullable = false, length = 60)
    private String fabricante;
    @Column(nullable = false, length = 60)
    private String modelo;
    @Column(nullable = false)
    private Short ano;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Combustivel combustivel;
    @Column(name = "id_unidade", nullable = false)
    private Integer idUnidade;

    protected Carro() { }
    public Carro(String placa, String fabricante, String modelo, Short ano, Combustivel combustivel, Integer idUnidade) {
        this.placa=placa; this.fabricante=fabricante; this.modelo=modelo; this.ano=ano; this.combustivel=combustivel; this.idUnidade=idUnidade;
    }
    public Integer getId() { return id; }
    public String getPlaca() { return placa; }
    public String getFabricante() { return fabricante; }
    public String getModelo() { return modelo; }
    public Short getAno() { return ano; }
    public Combustivel getCombustivel() { return combustivel; }
    public Integer getIdUnidade() { return idUnidade; }
    public void atualizar(String placa, String fabricante, String modelo, Short ano, Combustivel combustivel, Integer idUnidade) {
        this.placa=placa; this.fabricante=fabricante; this.modelo=modelo; this.ano=ano; this.combustivel=combustivel; this.idUnidade=idUnidade;
    }
}
