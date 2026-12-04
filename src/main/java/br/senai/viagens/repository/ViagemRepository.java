package br.senai.viagens.repository;

import br.senai.viagens.model.Viagem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.OffsetDateTime;

public interface ViagemRepository extends JpaRepository<Viagem, Integer> {
    @Query("select v from Viagem v where (:motorista is null or v.idMotorista=:motorista) and (:carro is null or v.idCarro=:carro) and (:unidade is null or exists (select f.id from Funcionario f where f.id=v.idMotorista and f.idUnidade=:unidade)) and (:de is null or v.dataRetorno>=:de) and (:ate is null or v.dataInicio<=:ate)")
    Page<Viagem> buscar(@Param("motorista") Integer motorista, @Param("carro") Integer carro,
                        @Param("unidade") Integer unidade, @Param("de") OffsetDateTime de,
                        @Param("ate") OffsetDateTime ate, Pageable pageable);

    @Query(value="select count(*) from viagens where id_carro=:carro and id<>coalesce(:ignorar, -1) and data_inicio<=:fim and data_retorno>=:inicio", nativeQuery=true)
    long contarConflitosCarro(@Param("carro") Integer carro, @Param("ignorar") Integer ignorar,
                              @Param("inicio") OffsetDateTime inicio, @Param("fim") OffsetDateTime fim);

    @Query(value="select count(*) from viagens where id_motorista=:motorista and id<>coalesce(:ignorar, -1) and data_inicio<=:fim and data_retorno>=:inicio", nativeQuery=true)
    long contarConflitosMotorista(@Param("motorista") Integer motorista, @Param("ignorar") Integer ignorar,
                                  @Param("inicio") OffsetDateTime inicio, @Param("fim") OffsetDateTime fim);

    @Query(value="select count(*) from caronas c join viagens v on v.id=c.id_viagem where c.id_funcionario=:funcionario and v.id<>:ignorar and v.data_inicio<=:fim and v.data_retorno>=:inicio", nativeQuery=true)
    long contarConflitosCarona(@Param("funcionario") Integer funcionario, @Param("ignorar") Integer ignorar,
                               @Param("inicio") OffsetDateTime inicio, @Param("fim") OffsetDateTime fim);
}
