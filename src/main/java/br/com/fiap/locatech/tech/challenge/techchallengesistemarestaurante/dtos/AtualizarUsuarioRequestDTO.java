package br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.dtos;

import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.entities.Endereco;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.entities.TipoUsuario;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AtualizarUsuarioRequestDTO {

    private String nome;

    @Email
    private String email;

    private TipoUsuario tipoUsuario;

    private Endereco endereco;
}