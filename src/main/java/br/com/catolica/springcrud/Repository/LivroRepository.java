package br.com.catolica.springcrud.Repository;

import br.com.catolica.springcrud.Model.Livro;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.lang.NonNull;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class LivroRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // RowMapper para mapear ResultSet para Livro
    private final RowMapper<Livro> livroRowMapper = new RowMapper<Livro>() {
        @Override
        public Livro mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
            Livro livro = new Livro();
            livro.setId(rs.getLong("id"));
            livro.setTitulo(rs.getString("titulo"));
            livro.setAutor(rs.getString("autor"));
            livro.setAno(rs.getInt("ano"));
            livro.setGenero(rs.getString("genero"));
            livro.setEditora(rs.getString("editora"));
            livro.setNumeroPaginas(rs.getInt("numero_paginas"));
            Long categoriaId = rs.getObject("categoria_id", Long.class);
            livro.setCategoriaId(categoriaId);
            return livro;
        }
    };

    /**
     * CREATE - Salvar novo livro
     */
    public Livro save(Livro livro) {
        String sql = "INSERT INTO livro (titulo, autor, ano, genero, editora, numero_paginas, categoria_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, livro.getTitulo());
            ps.setString(2, livro.getAutor());
            ps.setInt(3, livro.getAno());
            ps.setString(4, livro.getGenero());
            ps.setString(5, livro.getEditora());
            ps.setInt(6, livro.getNumeroPaginas());
            if (livro.getCategoriaId() != null) {
                ps.setLong(7, livro.getCategoriaId());
            } else {
                ps.setNull(7, java.sql.Types.BIGINT);
            }
            return ps;
        }, keyHolder);
        
        Number key = keyHolder.getKey();
        if (key != null) {
            livro.setId(key.longValue());
        }
        return livro;
    }

    /**
     * READ - Buscar todos os livros
     */
    public List<Livro> findAll() {
        String sql = "SELECT * FROM livro ORDER BY titulo";
        return jdbcTemplate.query(sql, livroRowMapper);
    }

    /**
     * READ - Buscar livro por ID
     */
    public Optional<Livro> findById(Long id) {
        String sql = "SELECT * FROM livro WHERE id = ?";
        List<Livro> livros = jdbcTemplate.query(sql, livroRowMapper, id);
        return livros.isEmpty() ? Optional.empty() : Optional.of(livros.get(0));
    }

    /**
     * READ - Buscar livros por título (busca parcial)
     */
    public List<Livro> findByTituloContaining(String titulo) {
        String sql = "SELECT * FROM livro WHERE LOWER(titulo) LIKE LOWER(?) ORDER BY titulo";
        return jdbcTemplate.query(sql, livroRowMapper, "%" + titulo + "%");
    }

    /**
     * READ - Buscar livros por categoria
     */
    public List<Livro> findByCategoriaId(Long categoriaId) {
        String sql = "SELECT * FROM livro WHERE categoria_id = ? ORDER BY titulo";
        return jdbcTemplate.query(sql, livroRowMapper, categoriaId);
    }

    /**
     * UPDATE - Atualizar livro
     */
    public boolean update(Long id, Livro livro) {
        String sql = "UPDATE livro SET titulo = ?, autor = ?, ano = ?, genero = ?, editora = ?, numero_paginas = ?, categoria_id = ? WHERE id = ?";
        
        Object[] params = {
            livro.getTitulo(),
            livro.getAutor(),
            livro.getAno(),
            livro.getGenero(),
            livro.getEditora(),
            livro.getNumeroPaginas(),
            livro.getCategoriaId(), // JdbcTemplate handles null values correctly
            id
        };
        
        int rowsAffected = jdbcTemplate.update(sql, params);
        return rowsAffected > 0;
    }

    /**
     * DELETE - Excluir livro por ID
     */
    public boolean delete(Long id) {
        String sql = "DELETE FROM livro WHERE id = ?";
        int rowsAffected = jdbcTemplate.update(sql, id);
        return rowsAffected > 0;
    }

    /**
     * Verificar se livro existe
     */
    public boolean existsById(Long id) {
        String sql = "SELECT COUNT(*) FROM livro WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }
}
