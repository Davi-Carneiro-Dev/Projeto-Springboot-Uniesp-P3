package br.edu.faculdade.vagas.repository;

import br.edu.faculdade.vagas.dto.ContagemPorArea;
import br.edu.faculdade.vagas.dto.ContagemPorEmpresa;
import br.edu.faculdade.vagas.dto.ContagemPorSenioridade;
import br.edu.faculdade.vagas.model.Area;
import br.edu.faculdade.vagas.model.Senioridade;
import br.edu.faculdade.vagas.model.Vaga;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface VagaRepository extends JpaRepository<Vaga, Long> {

    @Override
    @EntityGraph(attributePaths = "empresa")
    Page<Vaga> findAll(Pageable pageable);

    @Query("""
            select v from Vaga v
            join fetch v.empresa e
            left join fetch v.tecnologias
            where v.area = coalesce(:area, v.area)
              and v.senioridade = coalesce(:senioridade, v.senioridade)
              and v.aceitaIniciante = coalesce(:aceitaIniciante, v.aceitaIniciante)
              and (cast(:local as String) is null
                   or lower(v.local) like lower(concat('%', cast(:local as String), '%')))
              and e.slug = coalesce(:empresaSlug, e.slug)
              and (cast(:publicadaDepoisDe as LocalDateTime) is null or v.publicadaEm >= :publicadaDepoisDe)
              and (cast(:publicadaAntesDe as LocalDateTime) is null or v.publicadaEm < :publicadaAntesDe)
              and (cast(:tecnologia as String) is null or exists (
                    select 1 from Vaga filtro
                    join filtro.tecnologias t
                    where filtro.id = v.id and lower(t.nome) = lower(cast(:tecnologia as String))
              ))
            """)
    List<Vaga> buscar(
            @Param("area") Area area,
            @Param("senioridade") Senioridade senioridade,
            @Param("aceitaIniciante") Boolean aceitaIniciante,
            @Param("local") String local,
            @Param("empresaSlug") String empresaSlug,
            @Param("tecnologia") String tecnologia,
            @Param("publicadaDepoisDe") LocalDateTime publicadaDepoisDe,
            @Param("publicadaAntesDe") LocalDateTime publicadaAntesDe,
            Sort sort
    );

    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    List<Vaga> findByEmpresa_SlugOrderByPublicadaEmDescIdDesc(String slug);

    boolean existsByEmpresa_Slug(String slug);

    @Query("select count(v) from Vaga v where v.aceitaIniciante = true")
    long contarVagasParaIniciantes();

    @Query("""
            select v.area as area, count(v) as quantidade
            from Vaga v
            group by v.area
            order by v.area
            """)
    List<ContagemPorArea> contarPorArea();

    @Query("""
            select v.senioridade as senioridade, count(v) as quantidade
            from Vaga v
            group by v.senioridade
            order by v.senioridade
            """)
    List<ContagemPorSenioridade> contarPorSenioridade();

    @Query("""
            select v.empresa.slug as empresaSlug, count(v) as quantidade
            from Vaga v
            group by v.empresa.slug
            order by v.empresa.slug
            """)
    List<ContagemPorEmpresa> contarPorEmpresa();
}
