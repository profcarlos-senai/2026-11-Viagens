package br.senai.viagens.model;

import jakarta.persistence.*;
import org.hibernate.annotations.TimeZoneStorage;
import org.hibernate.annotations.TimeZoneStorageType;
import java.time.OffsetDateTime;

@Entity
@Table(name="etapas")
public class Etapa {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer id;
    @Column(name="viagem_id", nullable=false)
    private Integer viagemId;
    @Column(name="data_chegada", nullable=false)
    @TimeZoneStorage(TimeZoneStorageType.NATIVE)
    private OffsetDateTime dataChegada;
    @Column(name="data_saida", nullable=false)
    @TimeZoneStorage(TimeZoneStorageType.NATIVE)
    private OffsetDateTime dataSaida;
    @Column(nullable=false, length=255)
    private String motivo;
    @Column(nullable=false, length=150)
    private String local;
    @Column(nullable=false, length=100)
    private String cidade;
    @Column(nullable=false, length=2)
    private String uf;

    protected Etapa() { }
    public Etapa(Integer viagemId, OffsetDateTime dataChegada, OffsetDateTime dataSaida,
                 String motivo, String local, String cidade, String uf) {
        this.viagemId=viagemId; this.dataChegada=dataChegada; this.dataSaida=dataSaida;
        this.motivo=motivo; this.local=local; this.cidade=cidade; this.uf=uf;
    }
    public Integer getId() { return id; }
    public Integer getViagemId() { return viagemId; }
    public void associarAViagem(Integer viagemId) { this.viagemId=viagemId; }
    public OffsetDateTime getDataChegada() { return dataChegada; }
    public OffsetDateTime getDataSaida() { return dataSaida; }
    public String getMotivo() { return motivo; }
    public String getLocal() { return local; }
    public String getCidade() { return cidade; }
    public String getUf() { return uf; }
    public void atualizar(OffsetDateTime dataChegada, OffsetDateTime dataSaida,
                          String motivo, String local, String cidade, String uf) {
        this.dataChegada=dataChegada; this.dataSaida=dataSaida; this.motivo=motivo;
        this.local=local; this.cidade=cidade; this.uf=uf;
    }
}
