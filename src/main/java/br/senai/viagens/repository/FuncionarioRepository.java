package br.senai.viagens.repository;

import br.senai.viagens.model.Funcionario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FuncionarioRepository extends JpaRepository<Funcionario, Integer> {
    boolean existsByCpf(String cpf);
    boolean existsByCpfAndIdNot(String cpf, Integer id);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Integer id);

    @Query("select f from Funcionario f where (:unidade is null or f.idUnidade = :unidade) and (:nome is null or lower(f.nome) like lower(concat('%', :nome, '%')))")
    Page<Funcionario> buscar(@Param("unidade") Integer unidade, @Param("nome") String nome, Pageable pageable);

    @Query(value="select (select count(*) from viagens v where v.id_motorista=:id) + (select count(*) from caronas c where c.id_funcionario=:id)", nativeQuery=true)
    long contarViagens(@Param("id") Integer id);
}
