package br.edu.faculdade.vagas.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record LoteDeCandidaturas(@NotEmpty List<@NotNull @Positive Long> vagaIds) {
}
