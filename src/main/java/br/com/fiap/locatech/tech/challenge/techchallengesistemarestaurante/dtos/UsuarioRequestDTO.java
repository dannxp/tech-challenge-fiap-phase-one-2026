package br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.dtos;

import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.entities.Endereco;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.entities.TipoUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioRequestDTO {

    @NotBlank
    private String nome;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String login;

    @NotBlank
    private String senha;

    @NotNull
    private TipoUsuario tipoUsuario;

    private Endereco endereco;
}