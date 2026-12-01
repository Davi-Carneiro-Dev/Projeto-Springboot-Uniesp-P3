package br.edu.faculdade.vagas.controller;

import br.edu.faculdade.vagas.dto.CandidaturaParaPessoaEntrada;
import br.edu.faculdade.vagas.dto.CandidaturaResposta;
import br.edu.faculdade.vagas.dto.LoteDeCandidaturas;
import br.edu.faculdade.vagas.service.CandidaturaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/pessoas/{pessoaId}/candidaturas")
public class CandidaturasDaPessoaController {

    private final CandidaturaService service;

    public CandidaturasDaPessoaController(CandidaturaService service) {
        this.service = service;
    }

    @GetMapping
    public List<CandidaturaResposta> listar(@PathVariable Long pessoaId) {
        return service.listarDaPessoa(pessoaId);
    }

    @GetMapping("/{candidaturaId}")
    public CandidaturaResposta consultar(@PathVariable Long pessoaId, @PathVariable Long candidaturaId) {
        return service.buscarDaPessoa(pessoaId, candidaturaId);
    }

    @PostMapping
    public ResponseEntity<CandidaturaResposta> criar(
            @PathVariable Long pessoaId, @Valid @RequestBody CandidaturaParaPessoaEntrada entrada,
            UriComponentsBuilder uriBuilder) {
        CandidaturaResposta resposta = service.criarParaPessoa(pessoaId, entrada.vagaId());
        URI localizacao = uriBuilder.path("/pessoas/{pessoaId}/candidaturas/{id}")
                .buildAndExpand(pessoaId, resposta.id()).toUri();
        return ResponseEntity.created(localizacao).body(resposta);
    }

    @PostMapping("/lote")
    @ResponseStatus(HttpStatus.CREATED)
    public List<CandidaturaResposta> criarEmLote(
            @PathVariable Long pessoaId, @Valid @RequestBody LoteDeCandidaturas entrada) {
        return service.candidatarEmLote(pessoaId, entrada);
    }

    @DeleteMapping("/{candidaturaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long pessoaId, @PathVariable Long candidaturaId) {
        service.excluirDaPessoa(pessoaId, candidaturaId);
    }
}
