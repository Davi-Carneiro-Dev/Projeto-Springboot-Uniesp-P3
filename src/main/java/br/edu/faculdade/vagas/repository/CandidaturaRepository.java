package br.edu.faculdade.vagas.repository;

import br.edu.faculdade.vagas.model.Candidatura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CandidaturaRepository extends JpaRepository<Candidatura, Long> {

    boolean existsByPessoaIdAndVagaId(Long pessoaId, Long vagaId);

    Optional<Candidatura> findByIdAndPessoaId(Long id, Long pessoaId);

    @Modifying
    @Query("delete from Candidatura c where c.pessoa.id = :pessoaId")
    void excluirDaPessoa(@Param("pessoaId") Long pessoaId);

    @Query("""
            select c from Candidatura c
            join fetch c.pessoa
            join fetch c.vaga
            where c.pessoa.id = coalesce(:pessoaId, c.pessoa.id)
              and c.vaga.id = coalesce(:vagaId, c.vaga.id)
            order by c.enviadaEm desc, c.id desc
            """)
    List<Candidatura> buscar(
            @Param("pessoaId") Long pessoaId,
            @Param("vagaId") Long vagaId
    );
}
