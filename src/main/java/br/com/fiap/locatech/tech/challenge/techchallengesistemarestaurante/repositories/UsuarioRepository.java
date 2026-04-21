package br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.repositories;

import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.entities.Usuario;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.mappers.UsuarioRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class UsuarioRepository {

    private final JdbcTemplate jdbcTemplate;
    private final UsuarioRowMapper usuarioRowMapper;

    public UsuarioRepository(JdbcTemplate jdbcTemplate, UsuarioRowMapper usuarioRowMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.usuarioRowMapper = usuarioRowMapper;
    }

public Usuario save(Usuario usuario) {
        String sql = """
                INSERT INTO usuarios (nome, email, login, senha, tipo_usuario, rua, numero, cidade, cep, data_ultima_alteracao)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        jdbcTemplate.update(sql,
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getLogin(),
                usuario.getSenha(),
                usuario.getTipoUsuario().name(),
                usuario.getEndereco() != null ? usuario.getEndereco().getRua() : null,
                usuario.getEndereco() != null ? usuario.getEndereco().getNumero() : null,
                usuario.getEndereco() != null ? usuario.getEndereco().getCidade() : null,
                usuario.getEndereco() != null ? usuario.getEndereco().getCep() : null,
                usuario.getDataUltimaAlteracao()
        );

        return findByLogin(usuario.getLogin()).orElse(usuario);
    }

    public Optional<Usuario> findById(Long id) {
        String sql = "SELECT * FROM usuarios WHERE id = ?";
        return jdbcTemplate.query(sql, usuarioRowMapper, id).stream().findFirst();
    }

    public Optional<Usuario> findByLogin(String login) {
        String sql = "SELECT * FROM usuarios WHERE login = ?";
        return jdbcTemplate.query(sql, usuarioRowMapper, login).stream().findFirst();
    }

    public Optional<Usuario> findByEmail(String email) {
        String sql = "SELECT * FROM usuarios WHERE email = ?";
        return jdbcTemplate.query(sql, usuarioRowMapper, email).stream().findFirst();
    }

    public List<Usuario> findByNomeContaining(String nome) {
        String sql = "SELECT * FROM usuarios WHERE LOWER(nome) LIKE LOWER(CONCAT('%', ?, '%'))";
        return jdbcTemplate.query(sql, usuarioRowMapper, nome);
    }

    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE email = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email);
        return count != null && count > 0;
    }

    public boolean existsByLogin(String login) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE login = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, login);
        return count != null && count > 0;
    }

    public void update(Usuario usuario) {
        String sql = """
                UPDATE usuarios
                SET nome = ?, email = ?, tipo_usuario = ?, rua = ?, numero = ?, cidade = ?, cep = ?, data_ultima_alteracao = ?
                WHERE id = ?
                """;

        jdbcTemplate.update(sql,
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getTipoUsuario().name(),
                usuario.getEndereco() != null ? usuario.getEndereco().getRua() : null,
                usuario.getEndereco() != null ? usuario.getEndereco().getNumero() : null,
                usuario.getEndereco() != null ? usuario.getEndereco().getCidade() : null,
                usuario.getEndereco() != null ? usuario.getEndereco().getCep() : null,
                usuario.getDataUltimaAlteracao(),
                usuario.getId()
        );
    }

    public void updateSenha(Long id, String novaSenha, LocalDateTime dataUltimaAlteracao) {
        String sql = "UPDATE usuarios SET senha = ?, data_ultima_alteracao = ? WHERE id = ?";
        jdbcTemplate.update(sql, novaSenha, dataUltimaAlteracao, id);
    }

    public void delete(Long id) {
        String sql = "DELETE FROM usuarios WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }
}