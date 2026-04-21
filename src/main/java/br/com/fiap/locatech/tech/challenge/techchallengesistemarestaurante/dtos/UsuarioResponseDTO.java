package br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.dtos;

import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.entities.Endereco;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.entities.TipoUsuario;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResponseDTO {

    private Long id;
    private String nome;
    private String email;
    private String login;
    private TipoUsuario tipoUsuario;
    private Endereco endereco;
    private LocalDateTime dataUltimaAlteracao;
}