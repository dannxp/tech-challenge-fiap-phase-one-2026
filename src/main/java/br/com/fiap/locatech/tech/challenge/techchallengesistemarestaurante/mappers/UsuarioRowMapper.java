package br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.mappers;

import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.entities.Endereco;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.entities.TipoUsuario;
import br.com.fiap.locatech.tech.challenge.techchallengesistemarestaurante.entities.Usuario;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class UsuarioRowMapper implements RowMapper<Usuario> {

    @Override
    public Usuario mapRow(ResultSet rs, int rowNum) throws SQLException {
        Endereco endereco = construirEndereco(rs);

        return Usuario.builder()
                .id(rs.getLong("id"))
                .nome(rs.getString("nome"))
                .email(rs.getString("email"))
                .login(rs.getString("login"))
                .senha(rs.getString("senha"))
                .tipoUsuario(TipoUsuario.valueOf(rs.getString("tipo_usuario")))
                .endereco(endereco)
                .dataUltimaAlteracao(rs.getTimestamp("data_ultima_alteracao").toLocalDateTime())
                .build();
    }

    private Endereco construirEndereco(ResultSet rs) throws SQLException {
        String rua = rs.getString("rua");
        String numero = rs.getString("numero");
        String cidade = rs.getString("cidade");
        String cep = rs.getString("cep");

        if (rua == null && numero == null && cidade == null && cep == null) {
            return null;
        }

        return Endereco.builder()
                .rua(rua)
                .numero(numero)
                .cidade(cidade)
                .cep(cep)
                .build();
    }
}