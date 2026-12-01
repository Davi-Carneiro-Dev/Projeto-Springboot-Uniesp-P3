package br.edu.faculdade.vagas.repository;

import br.edu.faculdade.vagas.model.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmpresaRepository extends JpaRepository<Empresa, Long> {

    Optional<Empresa> findBySlug(String slug);
    List<Empresa> findByNomeContainingIgnoreCaseOrderByNomeAsc(String nome);

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, Long id);
}
