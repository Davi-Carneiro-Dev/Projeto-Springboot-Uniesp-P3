package br.edu.faculdade.vagas.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CandidaturaParaPessoaEntrada(@NotNull @Positive Long vagaId) {
}
