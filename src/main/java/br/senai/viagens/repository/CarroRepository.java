package br.senai.viagens.repository;

import br.senai.viagens.model.Carro;
import br.senai.viagens.model.Combustivel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.OffsetDateTime;
import java.util.List;

public interface CarroRepository extends JpaRepository<Carro, Integer> {
    boolean existsByPlaca(String placa);
    boolean existsByPlacaAndIdNot(String placa, Integer id);
    @Query("select c from Carro c where (:unidade is null or c.idUnidade=:unidade) and (:combustivel is null or c.combustivel=:combustivel)")
    Page<Carro> buscar(@Param("unidade") Integer unidade, @Param("combustivel") Combustivel combustivel, Pageable pageable);
    @Query(value="select count(*) from viagens where id_carro=:id", nativeQuery=true)
    long contarViagens(@Param("id") Integer id);

    @Query(value="select c.* from carros c where not exists (select 1 from viagens v where v.id_carro=c.id and v.data_inicio <= :fim and v.data_retorno >= :inicio)", nativeQuery=true)
    List<Carro> buscarDisponiveis(@Param("inicio") OffsetDateTime inicio, @Param("fim") OffsetDateTime fim);
}
