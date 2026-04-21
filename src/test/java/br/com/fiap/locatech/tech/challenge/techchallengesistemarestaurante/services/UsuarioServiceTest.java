package br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.services;

import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.dtos.AtualizarSenhaRequestDTO;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.dtos.AtualizarUsuarioRequestDTO;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.dtos.UsuarioRequestDTO;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.dtos.UsuarioResponseDTO;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.entities.TipoUsuario;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.entities.Usuario;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.exceptions.EmailJaCadastradoException;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.exceptions.RecursoNaoEncontradoException;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.exceptions.SenhaIncorretaException;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.mappers.UsuarioMapper;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.repositories.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private UsuarioMapper usuarioMapper;

    @InjectMocks
    private UsuarioService usuarioService;

    private UsuarioRequestDTO usuarioRequestDTO;
    private Usuario usuario;
    private UsuarioResponseDTO usuarioResponseDTO;

    @BeforeEach
    void setUp() {
        usuarioRequestDTO = new UsuarioRequestDTO();
        usuarioRequestDTO.setNome("Joao Silva");
        usuarioRequestDTO.setEmail("joao@exemplo.com");
        usuarioRequestDTO.setLogin("joaosilva");
        usuarioRequestDTO.setSenha("123456");
        usuarioRequestDTO.setTipoUsuario(TipoUsuario.CLIENTE);

        usuario = Usuario.builder()
                .id(1L)
                .nome("Joao Silva")
                .email("joao@exemplo.com")
                .login("joaosilva")
                .senha("123456")
                .tipoUsuario(TipoUsuario.CLIENTE)
                .dataUltimaAlteracao(LocalDateTime.now())
                .build();

        usuarioResponseDTO = UsuarioResponseDTO.builder()
                .id(1L)
                .nome("Joao Silva")
                .email("joao@exemplo.com")
                .login("joaosilva")
                .tipoUsuario(TipoUsuario.CLIENTE)
                .build();
    }

    @Test
    void deveSalvarUsuarioComSucesso() {
        when(usuarioRepository.existsByEmail(anyString())).thenReturn(false);
        when(usuarioRepository.existsByLogin(anyString())).thenReturn(false);
        when(usuarioMapper.toEntity(any(UsuarioRequestDTO.class))).thenReturn(usuario);
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);
        when(usuarioMapper.toResponseDTO(any(Usuario.class))).thenReturn(usuarioResponseDTO);

        UsuarioResponseDTO resultado = usuarioService.salvar(usuarioRequestDTO);

        assertNotNull(resultado);
        assertEquals("Joao Silva", resultado.getNome());
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void deveLancarExcecaoQuandoEmailJaExiste() {
        when(usuarioRepository.existsByEmail(anyString())).thenReturn(true);

        assertThrows(EmailJaCadastradoException.class, () -> {
            usuarioService.salvar(usuarioRequestDTO);
        });

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void deveBuscarUsuarioPorId() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioMapper.toResponseDTO(any(Usuario.class))).thenReturn(usuarioResponseDTO);

        Optional<UsuarioResponseDTO> resultado = usuarioService.buscarPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals("Joao Silva", resultado.get().getNome());
    }

    @Test
    void deveBuscarUsuariosPorNome() {
        when(usuarioRepository.findByNomeContaining("Joao")).thenReturn(List.of(usuario));
        when(usuarioMapper.toResponseDTO(any(Usuario.class))).thenReturn(usuarioResponseDTO);

        List<UsuarioResponseDTO> resultado = usuarioService.buscarPorNome("Joao");

        assertFalse(resultado.isEmpty());
        assertEquals(1, resultado.size());
    }

    @Test
    void deveAtualizarUsuario() {
        AtualizarUsuarioRequestDTO dto = new AtualizarUsuarioRequestDTO();
        dto.setNome("Nome Atualizado");

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioMapper.toResponseDTO(any(Usuario.class))).thenReturn(usuarioResponseDTO);

        UsuarioResponseDTO resultado = usuarioService.atualizar(1L, dto);

        assertNotNull(resultado);
        verify(usuarioRepository).update(any(Usuario.class));
    }

    @Test
    void deveLancarExcecaoQuandoUsuarioNaoEncontradoNaAtualizacao() {
        when(usuarioRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> {
            usuarioService.atualizar(999L, new AtualizarUsuarioRequestDTO());
        });
    }

    @Test
    void deveAtualizarSenhaComSucesso() {
        AtualizarSenhaRequestDTO dto = new AtualizarSenhaRequestDTO();
        dto.setSenhaAtual("123456");
        dto.setNovaSenha("novaSenha");

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        assertDoesNotThrow(() -> usuarioService.atualizarSenha(1L, dto));
        verify(usuarioRepository).updateSenha(eq(1L), eq("novaSenha"), any());
    }

    @Test
    void deveLancarExcecaoQuandoSenhaAtualIncorreta() {
        AtualizarSenhaRequestDTO dto = new AtualizarSenhaRequestDTO();
        dto.setSenhaAtual("senhaErrada");
        dto.setNovaSenha("novaSenha");

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        assertThrows(SenhaIncorretaException.class, () -> {
            usuarioService.atualizarSenha(1L, dto);
        });
    }

    @Test
    void deveExcluirUsuario() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        doNothing().when(usuarioRepository).delete(1L);

        assertDoesNotThrow(() -> usuarioService.excluir(1L));
        verify(usuarioRepository).delete(1L);
    }

    @Test
    void deveValidarLoginCorreto() {
        when(usuarioRepository.findByLogin("joaosilva")).thenReturn(Optional.of(usuario));

        boolean resultado = usuarioService.validarLogin("joaosilva", "123456");

        assertTrue(resultado);
    }

    @Test
    void deveInvalidarLoginIncorreto() {
        when(usuarioRepository.findByLogin("joaosilva")).thenReturn(Optional.of(usuario));

        boolean resultado = usuarioService.validarLogin("joaosilva", "senhaErrada");

        assertFalse(resultado);
    }

    @Test
    void deveRetornarFalseQuandoLoginNaoExiste() {
        when(usuarioRepository.findByLogin("naoexiste")).thenReturn(Optional.empty());

        boolean resultado = usuarioService.validarLogin("naoexiste", "123456");

        assertFalse(resultado);
    }
}