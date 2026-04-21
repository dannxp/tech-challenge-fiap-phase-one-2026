package br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.services;

import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.dtos.AtualizarSenhaRequestDTO;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.dtos.AtualizarUsuarioRequestDTO;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.dtos.UsuarioRequestDTO;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.dtos.UsuarioResponseDTO;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.entities.Usuario;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.exceptions.EmailJaCadastradoException;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.exceptions.LoginJaCadastradoException;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.exceptions.RecursoNaoEncontradoException;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.exceptions.SenhaIncorretaException;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.mappers.UsuarioMapper;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.repositories.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;

    public UsuarioService(UsuarioRepository usuarioRepository, UsuarioMapper usuarioMapper) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioMapper = usuarioMapper;
    }

    public UsuarioResponseDTO salvar(UsuarioRequestDTO dto) {
        validarEmailUnico(dto.getEmail());
        validarLoginUnico(dto.getLogin());

        Usuario usuario = usuarioMapper.toEntity(dto);
        usuario.setDataUltimaAlteracao(LocalDateTime.now());

        usuario = usuarioRepository.save(usuario);
        return usuarioMapper.toResponseDTO(usuario);
    }

    public Optional<UsuarioResponseDTO> buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .map(usuarioMapper::toResponseDTO);
    }

    public List<UsuarioResponseDTO> buscarPorNome(String nome) {
        return usuarioRepository.findByNomeContaining(nome).stream()
                .map(usuarioMapper::toResponseDTO)
                .toList();
    }

    public UsuarioResponseDTO atualizar(Long id, AtualizarUsuarioRequestDTO dto) {
        Usuario usuario = buscarUsuarioPorId(id);
        usuarioMapper.updateEntityFromDTO(usuario, dto);

        if (dto.getEmail() != null) {
            validarEmailUnicoParaAtualizacao(dto.getEmail(), id);
        }

        usuario.setDataUltimaAlteracao(LocalDateTime.now());
        usuarioRepository.update(usuario);

        return usuarioMapper.toResponseDTO(usuario);
    }

    public void atualizarSenha(Long id, AtualizarSenhaRequestDTO dto) {
        Usuario usuario = buscarUsuarioPorId(id);

        if (!usuario.getSenha().equals(dto.getSenhaAtual())) {
            throw new SenhaIncorretaException("Senha atual incorreta");
        }

        usuarioRepository.updateSenha(id, dto.getNovaSenha(), LocalDateTime.now());
    }

    public void excluir(Long id) {
        buscarUsuarioPorId(id);
        usuarioRepository.delete(id);
    }

    public boolean validarLogin(String login, String senha) {
        return usuarioRepository.findByLogin(login)
                .map(u -> u.getSenha().equals(senha))
                .orElse(false);
    }

    private void validarEmailUnico(String email) {
        if (usuarioRepository.existsByEmail(email)) {
            throw new EmailJaCadastradoException("E-mail já cadastrado");
        }
    }

    private void validarLoginUnico(String login) {
        if (usuarioRepository.existsByLogin(login)) {
            throw new LoginJaCadastradoException("Login já cadastrado");
        }
    }

    private void validarEmailUnicoParaAtualizacao(String email, Long id) {
        Optional<Usuario> usuarioExistente = usuarioRepository.findByEmail(email);
        if (usuarioExistente.isPresent() && !usuarioExistente.get().getId().equals(id)) {
            throw new EmailJaCadastradoException("E-mail já cadastrado");
        }
    }

    private Usuario buscarUsuarioPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));
    }
}