package br.senai.viagens.dto;

import jakarta.validation.constraints.*;
import java.time.OffsetDateTime;
import tools.jackson.databind.annotation.JsonDeserialize;

public record ViagemRequest(
        @NotBlank(message="motivo é obrigatório") @Size(max=255) String motivo,
        @NotBlank(message="local é obrigatório") @Size(max=150) String local,
        @NotNull(message="dataInicio é obrigatória")
        @JsonDeserialize(using = OffsetDateTimeDeserializer.class)
        OffsetDateTime dataInicio,
        @NotNull(message="dataRetorno é obrigatória")
        @JsonDeserialize(using = OffsetDateTimeDeserializer.class)
        OffsetDateTime dataRetorno,
        @NotBlank(message="cidadeDestino é obrigatória") @Size(max=100) String cidadeDestino,
        @NotBlank(message="ufDestino é obrigatória") @Pattern(regexp="[A-Za-z]{2}", message="ufDestino deve conter exatamente 2 letras") String ufDestino,
        @NotNull(message="idMotorista é obrigatório") @Positive(message="idMotorista deve ser positivo") Integer idMotorista,
        @NotNull(message="idCarro é obrigatório") @Positive(message="idCarro deve ser positivo") Integer idCarro
) { }
