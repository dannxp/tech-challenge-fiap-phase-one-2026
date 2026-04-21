package br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AtualizarSenhaRequestDTO {

    @NotBlank
    private String senhaAtual;

    @NotBlank
    private String novaSenha;
}