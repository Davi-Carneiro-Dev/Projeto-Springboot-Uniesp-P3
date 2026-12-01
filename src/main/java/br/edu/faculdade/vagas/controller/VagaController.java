package br.edu.faculdade.vagas.controller;

import br.edu.faculdade.vagas.dto.VagaEntrada;
import br.edu.faculdade.vagas.dto.VagaResposta;
import br.edu.faculdade.vagas.dto.PaginaResposta;
import br.edu.faculdade.vagas.exception.RequisicaoInvalidaException;
import br.edu.faculdade.vagas.service.VagaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Map;
@RestController
@RequestMapping("/vagas")
public class VagaController {

    private final VagaService service;

    public VagaController(VagaService service) {
        this.service = service;
    }

    @GetMapping
    public PaginaResposta<VagaResposta> listar(
            @PageableDefault(size = 5, sort = "id") Pageable paginaPadrao,
            @RequestParam(required = false) Integer pagina,
            @RequestParam(required = false) Integer tamanho,
            @RequestParam(required = false) String ordenarPor,
            @RequestParam(required = false) String direcao,
            @RequestParam Map<String, String> parametros) {
        if (pagina == null && tamanho == null && ordenarPor == null && direcao == null) {
            return service.listar(paginaPadrao);
        }
        if (parametros.containsKey("page") || parametros.containsKey("size") || parametros.containsKey("sort")) {
            throw new RequisicaoInvalidaException("Use page, size e sort ou os parâmetros em português.");
        }
        return service.listarLegado(pagina, tamanho, ordenarPor, direcao);
    }

    @GetMapping("/{id}")
    public VagaResposta buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<VagaResposta> criar(@Valid @RequestBody VagaEntrada entrada,
                                              UriComponentsBuilder uriBuilder) {
        VagaResposta resposta = service.criar(entrada);
        URI localizacao = uriBuilder.path("/vagas/{id}").buildAndExpand(resposta.id()).toUri();
        return ResponseEntity.created(localizacao).body(resposta);
    }

    @PutMapping("/{id}")
    public VagaResposta atualizar(@PathVariable Long id,
                                  @Valid @RequestBody VagaEntrada entrada) {
        return service.atualizar(id, entrada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
