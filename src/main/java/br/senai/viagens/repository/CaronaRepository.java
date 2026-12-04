package br.senai.viagens.repository;

import br.senai.viagens.model.Carona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CaronaRepository extends JpaRepository<Carona, Integer> {
    boolean existsByIdViagemAndIdFuncionario(Integer idViagem, Integer idFuncionario);

    @Query(value="select c.* from caronas c join funcionarios f on f.id=c.id_funcionario where c.id_viagem=:idViagem order by lower(f.nome), f.id", nativeQuery=true)
    List<Carona> listarDaViagem(@Param("idViagem") Integer idViagem);

    boolean existsByIdAndIdViagem(Integer id, Integer idViagem);
    List<Carona> findByIdViagem(Integer idViagem);

    @Query(value="select (select count(*) from caronas c join viagens v on v.id=c.id_viagem where c.id_funcionario=:funcionario and c.id_viagem<>:viagem and v.data_inicio<=:retorno and v.data_retorno>=:inicio) + (select count(*) from viagens v where v.id_motorista=:funcionario and v.id<>:viagem and v.data_inicio<=:retorno and v.data_retorno>=:inicio)", nativeQuery=true)
    long contarConflitosAgenda(@Param("funcionario") Integer idFuncionario, @Param("viagem") Integer idViagem,
                             @Param("inicio") java.time.OffsetDateTime inicio, @Param("retorno") java.time.OffsetDateTime retorno);

    @Query(value="select count(*) from caronas c join viagens v on v.id=c.id_viagem where c.id_funcionario=:funcionario and c.id_viagem<>:viagem and v.data_inicio<=:retorno and v.data_retorno>=:inicio", nativeQuery=true)
    long contarConflitosComCaronas(@Param("funcionario") Integer idFuncionario, @Param("viagem") Integer idViagem,
                                   @Param("inicio") java.time.OffsetDateTime inicio, @Param("retorno") java.time.OffsetDateTime retorno);

    @Query(value="select count(*) from viagens v where v.id_motorista=:funcionario and v.id<>:viagem and v.data_inicio<=:retorno and v.data_retorno>=:inicio", nativeQuery=true)
    long contarConflitosComMotorista(@Param("funcionario") Integer idFuncionario, @Param("viagem") Integer idViagem,
                                     @Param("inicio") java.time.OffsetDateTime inicio, @Param("retorno") java.time.OffsetDateTime retorno);
}
