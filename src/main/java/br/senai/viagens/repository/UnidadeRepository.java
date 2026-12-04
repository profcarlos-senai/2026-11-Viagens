package br.senai.viagens.repository;

import br.senai.viagens.model.Unidade;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UnidadeRepository extends JpaRepository<Unidade, Integer> {
    @Query("select u from Unidade u where (:uf is null or upper(u.uf) = upper(:uf))")
    Page<Unidade> buscarPorUf(@Param("uf") String uf, Pageable pageable);

    boolean existsByCidadeIgnoreCaseAndUfIgnoreCase(String cidade, String uf);
    boolean existsByCidadeIgnoreCaseAndUfIgnoreCaseAndIdNot(String cidade, String uf, Integer id);

    @Query(value = "select (select count(*) from funcionarios f where f.id_unidade = :id) + (select count(*) from carros c where c.id_unidade = :id)", nativeQuery = true)
    long contarDependencias(@Param("id") Integer id);
}
