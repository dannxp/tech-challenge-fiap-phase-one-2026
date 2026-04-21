package br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.mappers;

import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.dtos.AtualizarUsuarioRequestDTO;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.dtos.UsuarioRequestDTO;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.dtos.UsuarioResponseDTO;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.entities.Endereco;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.entities.TipoUsuario;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.entities.Usuario;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class UsuarioMapper {

    public Usuario toEntity(UsuarioRequestDTO dto) {
        return Usuario.builder()
                .nome(dto.getNome())
                .email(dto.getEmail())
                .login(dto.getLogin())
                .senha(dto.getSenha())
                .tipoUsuario(dto.getTipoUsuario())
                .endereco(dto.getEndereco())
                .build();
    }

    public UsuarioResponseDTO toResponseDTO(Usuario usuario) {
        return UsuarioResponseDTO.builder()
                .id(usuario.getId())
                .nome(usuario.getNome())
                .email(usuario.getEmail())
                .login(usuario.getLogin())
                .tipoUsuario(usuario.getTipoUsuario())
                .endereco(usuario.getEndereco())
                .dataUltimaAlteracao(usuario.getDataUltimaAlteracao())
                .build();
    }

    public void updateEntityFromDTO(Usuario usuario, AtualizarUsuarioRequestDTO dto) {
        if (dto.getNome() != null) {
            usuario.setNome(dto.getNome());
        }
        if (dto.getEmail() != null) {
            usuario.setEmail(dto.getEmail());
        }
        if (dto.getTipoUsuario() != null) {
            usuario.setTipoUsuario(dto.getTipoUsuario());
        }
        if (dto.getEndereco() != null) {
            usuario.setEndereco(dto.getEndereco());
        }
    }
}