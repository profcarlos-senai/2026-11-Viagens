package br.senai.viagens.model;

import jakarta.persistence.*;

@Entity
@Table(name="caronas", uniqueConstraints=@UniqueConstraint(name="caronas_unica", columnNames={"id_viagem", "id_funcionario"}))
public class Carona {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer id;
    @Column(name="id_viagem", nullable=false)
    private Integer idViagem;
    @Column(name="id_funcionario", nullable=false)
    private Integer idFuncionario;

    protected Carona() { }
    public Carona(Integer idViagem, Integer idFuncionario) { this.idViagem=idViagem; this.idFuncionario=idFuncionario; }
    public Integer getId() { return id; }
    public Integer getIdViagem() { return idViagem; }
    public Integer getIdFuncionario() { return idFuncionario; }
    public void associarAViagem(Integer idViagem) { this.idViagem=idViagem; }
}
