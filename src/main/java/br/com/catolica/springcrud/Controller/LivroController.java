package br.com.catolica.springcrud.Controller;

import br.com.catolica.springcrud.Model.Livro;
import br.com.catolica.springcrud.Repository.LivroRepository;
import br.com.catolica.springcrud.Repository.CategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/livros")
public class LivroController {

    @Autowired
    private LivroRepository livroRepository;
    
    @Autowired
    private CategoriaRepository categoriaRepository;

    /**
     * CREATE - Adiciona um novo livro
     * Endpoint: POST /livros
     */
    @PostMapping
    public ResponseEntity<?> criarLivro(@RequestBody Livro livro) {
        try {
            // Validação básica
            if (livro.getTitulo() == null || livro.getTitulo().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Título do livro é obrigatório");
            }
            if (livro.getAutor() == null || livro.getAutor().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Autor do livro é obrigatório");
            }
            
            // Validação de categoria (se fornecida)
            if (livro.getCategoriaId() != null && !categoriaRepository.existsById(livro.getCategoriaId())) {
                return ResponseEntity.badRequest().body("Categoria não encontrada com ID: " + livro.getCategoriaId());
            }
            
            Livro livroSalvo = livroRepository.save(livro);
            return ResponseEntity.status(HttpStatus.CREATED).body(livroSalvo);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erro ao criar livro: " + e.getMessage());
        }
    }

    /**
     * READ - Retorna todos os livros
     * Endpoint: GET /livros
     */
    @GetMapping
    public ResponseEntity<List<Livro>> listarLivros() {
        try {
            List<Livro> livros = livroRepository.findAll();
            return ResponseEntity.ok(livros);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * READ - Retorna um livro pelo ID
     * Endpoint: GET /livros/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarLivroPorId(@PathVariable Long id) {
        try {
            Optional<Livro> livro = livroRepository.findById(id);
            if (livro.isPresent()) {
                return ResponseEntity.ok(livro.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erro ao buscar livro: " + e.getMessage());
        }
    }

    /**
     * READ - Busca por título
     * Endpoint: GET /livros/busca?nome=valor
     */
    @GetMapping("/busca")
    public ResponseEntity<List<Livro>> buscarPorTitulo(@RequestParam String nome) {
        try {
            List<Livro> livros = livroRepository.findByTituloContaining(nome);
            return ResponseEntity.ok(livros);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * READ - Busca livros por categoria
     * Endpoint: GET /livros/categoria/{categoriaId}
     */
    @GetMapping("/categoria/{categoriaId}")
    public ResponseEntity<List<Livro>> buscarPorCategoria(@PathVariable Long categoriaId) {
        try {
            List<Livro> livros = livroRepository.findByCategoriaId(categoriaId);
            return ResponseEntity.ok(livros);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * UPDATE - Atualiza livro por ID
     * Endpoint: PUT /livros/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizarLivro(@PathVariable Long id, @RequestBody Livro livro) {
        try {
            // Verifica se o livro existe
            if (!livroRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }

            // Validação básica
            if (livro.getTitulo() == null || livro.getTitulo().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Título do livro é obrigatório");
            }
            if (livro.getAutor() == null || livro.getAutor().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Autor do livro é obrigatório");
            }
            
            // Validação de categoria (se fornecida)
            if (livro.getCategoriaId() != null && !categoriaRepository.existsById(livro.getCategoriaId())) {
                return ResponseEntity.badRequest().body("Categoria não encontrada com ID: " + livro.getCategoriaId());
            }

            boolean atualizado = livroRepository.update(id, livro);
            if (atualizado) {
                livro.setId(id);
                return ResponseEntity.ok(livro);
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Erro ao atualizar livro");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erro ao atualizar livro: " + e.getMessage());
        }
    }

    /**
     * DELETE - Remove livro por ID
     * Endpoint: DELETE /livros/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletarLivro(@PathVariable Long id) {
        try {
            // Verifica se o livro existe
            if (!livroRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }

            boolean deletado = livroRepository.delete(id);
            if (deletado) {
                return ResponseEntity.ok().body("Livro removido com sucesso");
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Erro ao remover livro");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erro ao remover livro: " + e.getMessage());
        }
    }
}
