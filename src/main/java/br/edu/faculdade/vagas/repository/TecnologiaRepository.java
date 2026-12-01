package br.edu.faculdade.vagas.repository;

import br.edu.faculdade.vagas.model.Tecnologia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface TecnologiaRepository extends JpaRepository<Tecnologia, Long> {

    List<Tecnologia> findByNomeIn(Collection<String> nomes);
}
