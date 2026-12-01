package br.edu.faculdade.vagas.service;

import br.edu.faculdade.vagas.dto.CandidaturaEntrada;
import br.edu.faculdade.vagas.dto.CandidaturaResposta;
import br.edu.faculdade.vagas.dto.LoteDeCandidaturas;
import br.edu.faculdade.vagas.dto.SituacaoCandidaturaEntrada;
import br.edu.faculdade.vagas.exception.RecursoConflitanteException;
import br.edu.faculdade.vagas.exception.RecursoNaoEncontradoException;
import br.edu.faculdade.vagas.exception.RequisicaoInvalidaException;
import br.edu.faculdade.vagas.model.Candidatura;
import br.edu.faculdade.vagas.model.Pessoa;
import br.edu.faculdade.vagas.model.Vaga;
import br.edu.faculdade.vagas.repository.CandidaturaRepository;
import br.edu.faculdade.vagas.repository.PessoaRepository;
import br.edu.faculdade.vagas.repository.VagaRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class CandidaturaService {

    private final CandidaturaRepository repository;
    private final PessoaRepository pessoaRepository;
    private final VagaRepository vagaRepository;

    public CandidaturaService(CandidaturaRepository repository,
                              PessoaRepository pessoaRepository,
                              VagaRepository vagaRepository) {
        this.repository = repository;
        this.pessoaRepository = pessoaRepository;
        this.vagaRepository = vagaRepository;
    }

    @Transactional(readOnly = true)
    public List<CandidaturaResposta> listar(Long pessoaId, Long vagaId) {
        return repository.buscar(pessoaId, vagaId)
                .stream()
                .map(CandidaturaResposta::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public CandidaturaResposta buscarPorId(Long id) {
        return CandidaturaResposta.de(encontrar(id));
    }

    @Transactional
    public CandidaturaResposta criar(CandidaturaEntrada entrada) {
        Pessoa pessoa = encontrarPessoa(entrada.pessoaId());
        Vaga vaga = vagaRepository.findById(entrada.vagaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Vaga " + entrada.vagaId() + " não encontrada."
                ));

        return salvar(pessoa, vaga);
    }

    @Transactional(readOnly = true)
    public List<CandidaturaResposta> listarDaPessoa(Long pessoaId) {
        encontrarPessoa(pessoaId);
        return listar(pessoaId, null);
    }

    @Transactional
    public CandidaturaResposta criarParaPessoa(Long pessoaId, Long vagaId) {
        return salvar(encontrarPessoa(pessoaId), encontrarVagaParaCandidatura(vagaId));
    }

    @Transactional
    public List<CandidaturaResposta> candidatarEmLote(Long pessoaId, LoteDeCandidaturas entrada) {
        Pessoa pessoa = encontrarPessoa(pessoaId);
        List<CandidaturaResposta> respostas = new ArrayList<>();
        try {
            for (Long vagaId : entrada.vagaIds()) {
                respostas.add(salvar(pessoa, encontrarVagaParaCandidatura(vagaId)));
            }
            repository.flush();
        } catch (RecursoConflitanteException | DataIntegrityViolationException excecao) {
            throw new RequisicaoInvalidaException("O lote contém uma candidatura em conflito.");
        }
        return respostas;
    }

    @Transactional
    public void excluirDaPessoa(Long pessoaId, Long candidaturaId) {
        repository.delete(encontrarDaPessoa(pessoaId, candidaturaId));
    }

    @Transactional(readOnly = true)
    public CandidaturaResposta buscarDaPessoa(Long pessoaId, Long candidaturaId) {
        return CandidaturaResposta.de(encontrarDaPessoa(pessoaId, candidaturaId));
    }

    private Candidatura encontrarDaPessoa(Long pessoaId, Long candidaturaId) {
        return repository.findByIdAndPessoaId(candidaturaId, pessoaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Candidatura " + candidaturaId + " não encontrada para esta pessoa."
                ));
    }

    private CandidaturaResposta salvar(Pessoa pessoa, Vaga vaga) {
        if (repository.existsByPessoaIdAndVagaId(pessoa.getId(), vaga.getId())) {
            throw new RecursoConflitanteException("Esta pessoa já se candidatou a esta vaga.");
        }

        return CandidaturaResposta.de(repository.save(new Candidatura(pessoa, vaga)));
    }

    @Transactional
    public CandidaturaResposta atualizarSituacao(Long id, SituacaoCandidaturaEntrada entrada) {
        Candidatura candidatura = encontrar(id);
        candidatura.atualizarSituacao(entrada.situacao());
        return CandidaturaResposta.de(candidatura);
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(encontrar(id));
    }

    private Candidatura encontrar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Candidatura " + id + " não encontrada."
                ));
    }

    private Pessoa encontrarPessoa(Long id) {
        return pessoaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pessoa " + id + " não encontrada."));
    }

    private Vaga encontrarVagaParaCandidatura(Long id) {
        return vagaRepository.findById(id)
                .orElseThrow(() -> new RequisicaoInvalidaException("Vaga " + id + " não encontrada."));
    }
}
