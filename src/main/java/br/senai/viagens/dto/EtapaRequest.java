package br.senai.viagens.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;
import tools.jackson.databind.annotation.JsonDeserialize;

public record EtapaRequest(
        @NotNull(message="dataChegada é obrigatória")
        @JsonDeserialize(using = OffsetDateTimeDeserializer.class)
        OffsetDateTime dataChegada,
        @NotNull(message="dataSaida é obrigatória")
        @JsonDeserialize(using = OffsetDateTimeDeserializer.class)
        OffsetDateTime dataSaida,
        @NotBlank(message="motivo é obrigatório") @Size(max=255, message="motivo deve ter no máximo 255 caracteres") String motivo,
        @NotBlank(message="local é obrigatório") @Size(max=150, message="local deve ter no máximo 150 caracteres") String local,
        @NotBlank(message="cidade é obrigatória") @Size(max=100, message="cidade deve ter no máximo 100 caracteres") String cidade,
        @NotBlank(message="uf é obrigatória") @Pattern(regexp="[A-Za-z]{2}", message="uf deve conter exatamente 2 letras") String uf
) { }
