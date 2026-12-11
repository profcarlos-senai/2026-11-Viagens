package br.senai.viagens.model;

import jakarta.persistence.*;
import org.hibernate.annotations.TimeZoneStorage;
import org.hibernate.annotations.TimeZoneStorageType;
import java.time.OffsetDateTime;

@Entity
@Table(name="viagens")
public class Viagem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer id;
    @Column(name="data_inicio", nullable=false)
    @TimeZoneStorage(TimeZoneStorageType.NATIVE)
    private OffsetDateTime dataInicio;
    @Column(name="data_retorno", nullable=false)
    @TimeZoneStorage(TimeZoneStorageType.NATIVE)
    private OffsetDateTime dataRetorno;
    @Column(name="id_motorista", nullable=false)
    private Integer idMotorista;
    @Column(nullable=false, length=255)
    private String motivo;
    @Column(nullable=false, length=150)
    private String local;
    @Column(name="cidade_destino", nullable=false, length=100)
    private String cidadeDestino;
    @Column(name="uf_destino", nullable=false, length=2)
    private String ufDestino;

    protected Viagem() { }
    public Viagem(String motivo, String local, OffsetDateTime dataInicio, OffsetDateTime dataRetorno,
                  String cidadeDestino, String ufDestino, Integer idMotorista, Integer idCarro) {
        this.motivo=motivo; this.local=local; this.dataInicio=dataInicio; this.dataRetorno=dataRetorno;
        this.cidadeDestino=cidadeDestino; this.ufDestino=ufDestino; this.idMotorista=idMotorista; this.idCarro=idCarro;
    }
    public Integer getId() { return id; }
    public OffsetDateTime getDataInicio() { return dataInicio; }
    public OffsetDateTime getDataRetorno() { return dataRetorno; }
    public Integer getIdMotorista() { return idMotorista; }
    public String getMotivo() { return motivo; }
    public String getLocal() { return local; }
    public String getCidadeDestino() { return cidadeDestino; }
    public String getUfDestino() { return ufDestino; }
    public void atualizar(String motivo, String local, OffsetDateTime dataInicio, OffsetDateTime dataRetorno,
                          String cidadeDestino, String ufDestino, Integer idMotorista, Integer idCarro) {
        this.motivo=motivo; this.local=local; this.dataInicio=dataInicio; this.dataRetorno=dataRetorno;
        this.cidadeDestino=cidadeDestino; this.ufDestino=ufDestino; this.idMotorista=idMotorista; this.idCarro=idCarro;
    }
    @Column(name="id_carro", nullable=false)
    private Integer idCarro;
    public Integer getIdCarro() { return idCarro; }
}
