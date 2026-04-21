package br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.dtos.AtualizarSenhaRequestDTO;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.dtos.AtualizarUsuarioRequestDTO;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.dtos.UsuarioRequestDTO;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.dtos.UsuarioResponseDTO;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.services.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios", description = "Gerenciamento de usuarios")
public class UsuarioController {

    private static final Logger log = LoggerFactory.getLogger(UsuarioController.class);
    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Operation(summary = "Criar usuario", description = "Cadastra um novo usuario no sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuario criado com sucesso",
                    content = @Content(examples = @ExampleObject(value = "{\"id\": 1, \"nome\": \"Joao Silva\", \"email\": \"joao@exemplo.com\", \"login\": \"joaosilva\", \"tipoUsuario\": \"CLIENTE\"}"))),
            @ApiResponse(responseCode = "400", description = "Dados invalidos"),
            @ApiResponse(responseCode = "409", description = "Email ou login ja existe")
    })
    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> criar(@Valid @RequestBody UsuarioRequestDTO dto) {
        log.info("Recebido pedido para criar usuario: {}", dto);
        log.info("Nome: {}, Email: {}, Login: {}, Tipo: {}", dto.getNome(), dto.getEmail(), dto.getLogin(), dto.getTipoUsuario());
        try {
            UsuarioResponseDTO response = usuarioService.salvar(dto);
            log.info("Usuario criado com sucesso: {}", response.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            log.error("Erro ao criar usuario: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Operation(summary = "Buscar usuario por ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "404", description = "Usuario nao encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> buscarPorId(@PathVariable Long id) {
        return usuarioService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Buscar usuarios por nome")
    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> buscarPorNome(@RequestParam String nome) {
        return ResponseEntity.ok(usuarioService.buscarPorNome(nome));
    }

    @Operation(summary = "Atualizar usuario")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario atualizado"),
            @ApiResponse(responseCode = "404", description = "Usuario nao encontrado"),
            @ApiResponse(responseCode = "409", description = "Email ja cadastrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> atualizar(@PathVariable Long id, @Valid @RequestBody AtualizarUsuarioRequestDTO dto) {
        return ResponseEntity.ok(usuarioService.atualizar(id, dto));
    }

    @Operation(summary = "Trocar senha")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Senha alterada"),
            @ApiResponse(responseCode = "401", description = "Senha atual incorreta"),
            @ApiResponse(responseCode = "404", description = "Usuario nao encontrado")
    })
    @PatchMapping("/{id}/senha")
    public ResponseEntity<Void> trocarSenha(@PathVariable Long id, @Valid @RequestBody AtualizarSenhaRequestDTO dto) {
        usuarioService.atualizarSenha(id, dto);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Excluir usuario")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Usuario excluido"),
            @ApiResponse(responseCode = "404", description = "Usuario nao encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        usuarioService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Validar login")
    @PostMapping("/login")
    public ResponseEntity<Map<String, Boolean>> validarLogin(@RequestBody Map<String, String> credentials) {
        String login = credentials.get("login");
        String senha = credentials.get("senha");
        boolean valido = usuarioService.validarLogin(login, senha);
        Map<String, Boolean> response = new HashMap<>();
        response.put("valido", valido);
        return ResponseEntity.ok(response);
    }
}