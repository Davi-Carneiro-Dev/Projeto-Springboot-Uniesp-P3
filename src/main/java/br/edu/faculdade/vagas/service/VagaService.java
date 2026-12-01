package br.edu.faculdade.vagas.service;

import br.edu.faculdade.vagas.dto.VagaEntrada;
import br.edu.faculdade.vagas.dto.VagaResposta;
import br.edu.faculdade.vagas.dto.PaginaResposta;
import br.edu.faculdade.vagas.exception.RequisicaoInvalidaException;
import br.edu.faculdade.vagas.exception.RecursoNaoEncontradoException;
import br.edu.faculdade.vagas.model.Empresa;
import br.edu.faculdade.vagas.model.Tecnologia;
import br.edu.faculdade.vagas.model.Vaga;
import br.edu.faculdade.vagas.repository.EmpresaRepository;
import br.edu.faculdade.vagas.repository.TecnologiaRepository;
import br.edu.faculdade.vagas.repository.VagaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.LinkedHashSet;
import java.util.Set;

@Service
public class VagaService {

    private static final Set<String> CAMPOS_ORDENAVEIS = Set.of(
            "id", "titulo", "area", "senioridade", "local", "publicadaEm"
    );

    private final VagaRepository repository;
    private final EmpresaRepository empresaRepository;
    private final TecnologiaRepository tecnologiaRepository;

    public VagaService(VagaRepository repository, EmpresaRepository empresaRepository,
                       TecnologiaRepository tecnologiaRepository) {
        this.repository = repository;
        this.empresaRepository = empresaRepository;
        this.tecnologiaRepository = tecnologiaRepository;
    }

    @Transactional(readOnly = true)
    public PaginaResposta<VagaResposta> listar(Pageable pagina) {
        return consultarPagina(pagina);
    }

    @Transactional(readOnly = true)
    public PaginaResposta<VagaResposta> listarLegado(Integer pagina, Integer tamanho,
                                                     String ordenarPor, String direcao) {
        int numero = pagina == null ? 0 : pagina;
        int limite = tamanho == null ? 10 : tamanho;
        String campo = ordenarPor == null ? "publicadaEm" : ordenarPor;
        String ordem = direcao == null ? "desc" : direcao;
        if (numero < 0 || limite < 1 || limite > 20) {
            throw new RequisicaoInvalidaException("A página deve ser positiva ou zero e o tamanho deve estar entre 1 e 20.");
        }
        Sort.Direction sentido = Sort.Direction.fromOptionalString(ordem)
                .orElseThrow(() -> new RequisicaoInvalidaException("A direção deve ser asc ou desc."));
        return consultarPagina(PageRequest.of(numero, limite, Sort.by(sentido, campo)));
    }

    @Transactional(readOnly = true)
    public VagaResposta buscarPorId(Long id) {
        return VagaResposta.de(encontrar(id));
    }

    @Transactional
    public VagaResposta criar(VagaEntrada entrada) {
        Vaga vaga = novaVaga(entrada);
        vaga.definirTecnologias(encontrarTecnologias(entrada.tecnologias()));
        return VagaResposta.de(repository.save(vaga));
    }

    @Transactional
    public VagaResposta atualizar(Long id, VagaEntrada entrada) {
        Vaga vaga = encontrar(id);
        Empresa empresa = encontrarEmpresa(entrada.empresaSlug());
        vaga.atualizar(
                entrada.titulo(),
                entrada.descricao(),
                entrada.area(),
                entrada.senioridade(),
                entrada.local(),
                entrada.aceitaIniciante(),
                empresa
        );
        vaga.definirTecnologias(encontrarTecnologias(entrada.tecnologias()));
        return VagaResposta.de(vaga);
    }

    @Transactional
    public void excluir(Long id) {
        Vaga vaga = encontrar(id);
        repository.delete(vaga);
    }

    private Vaga encontrar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Vaga " + id + " não encontrada."));
    }

    private Vaga novaVaga(VagaEntrada entrada) {
        Empresa empresa = encontrarEmpresa(entrada.empresaSlug());
        return new Vaga(
                entrada.titulo(),
                entrada.descricao(),
                entrada.area(),
                entrada.senioridade(),
                entrada.local(),
                entrada.aceitaIniciante(),
                empresa
        );
    }

    private Empresa encontrarEmpresa(String slug) {
        return empresaRepository.findBySlug(slug)
                .orElseThrow(() -> new RequisicaoInvalidaException(
                        "Empresa com slug " + slug + " não encontrada."
                ));
    }

    private Set<Tecnologia> encontrarTecnologias(List<String> nomes) {
        if (nomes == null || nomes.isEmpty()) {
            return Set.of();
        }
        Set<String> solicitadas = new LinkedHashSet<>(nomes.stream().map(String::trim).toList());
        List<Tecnologia> encontradas = tecnologiaRepository.findByNomeIn(solicitadas);
        for (Tecnologia tecnologia : encontradas) {
            solicitadas.remove(tecnologia.getNome());
        }
        if (!solicitadas.isEmpty()) {
            throw new RequisicaoInvalidaException("Tecnologias não cadastradas: " + String.join(", ", solicitadas) + ".");
        }
        return new LinkedHashSet<>(encontradas);
    }

    private PaginaResposta<VagaResposta> consultarPagina(Pageable pagina) {
        Sort ordenacao = pagina.getSort();
        for (Sort.Order ordem : ordenacao) {
            if (!CAMPOS_ORDENAVEIS.contains(ordem.getProperty())) {
                throw new RequisicaoInvalidaException("Campo de ordenação inválido: " + ordem.getProperty() + ".");
            }
        }
        if (ordenacao.getOrderFor("id") == null) {
            ordenacao = ordenacao.and(Sort.by("id"));
        }
        Page<VagaResposta> resultado = repository.findAll(
                PageRequest.of(pagina.getPageNumber(), pagina.getPageSize(), ordenacao)
        ).map(VagaResposta::de);
        return PaginaResposta.de(resultado);
    }
}
