package br.senai.viagens.repository;

import br.senai.viagens.model.Etapa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.OffsetDateTime;
import java.util.List;

public interface EtapaRepository extends JpaRepository<Etapa, Integer> {
    List<Etapa> findByViagemIdOrderByDataChegadaAsc(Integer viagemId);
    boolean existsByIdAndViagemId(Integer id, Integer viagemId);

    @Query("select count(e) from Etapa e where e.viagemId=:viagemId and (:ignorarId is null or e.id<>:ignorarId) and e.dataChegada<=:saida and e.dataSaida>=:chegada")
    long contarSobreposicoes(@Param("viagemId") Integer viagemId, @Param("ignorarId") Integer ignorarId,
                             @Param("chegada") OffsetDateTime chegada, @Param("saida") OffsetDateTime saida);

    @Query("select count(e) from Etapa e where e.viagemId=:viagemId and (e.dataChegada<:inicio or e.dataSaida>:retorno)")
    long contarForaDoPeriodo(@Param("viagemId") Integer viagemId, @Param("inicio") OffsetDateTime inicio,
                             @Param("retorno") OffsetDateTime retorno);
}
