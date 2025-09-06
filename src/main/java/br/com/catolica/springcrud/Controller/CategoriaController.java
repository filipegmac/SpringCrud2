package br.com.catolica.springcrud.Controller;

import br.com.catolica.springcrud.Model.Categoria;
import br.com.catolica.springcrud.Repository.CategoriaRepository;
import br.com.catolica.springcrud.Repository.LivroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/categorias")
public class CategoriaController {

    @Autowired
    private CategoriaRepository categoriaRepository;
    
    @Autowired
    private LivroRepository livroRepository;

    /**
     * CREATE - Adiciona uma nova categoria
     * Endpoint: POST /categorias
     */
    @PostMapping
    public ResponseEntity<?> criarCategoria(@RequestBody Categoria categoria) {
        try {
            // Validação básica
            if (categoria.getNome() == null || categoria.getNome().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Nome da categoria é obrigatório");
            }
            
            Categoria categoriaSalva = categoriaRepository.save(categoria);
            return ResponseEntity.status(HttpStatus.CREATED).body(categoriaSalva);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erro ao criar categoria: " + e.getMessage());
        }
    }

    /**
     * READ - Retorna todas as categorias
     * Endpoint: GET /categorias
     */
    @GetMapping
    public ResponseEntity<List<Categoria>> listarCategorias() {
        try {
            List<Categoria> categorias = categoriaRepository.findAll();
            return ResponseEntity.ok(categorias);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * READ - Retorna uma categoria pelo ID
     * Endpoint: GET /categorias/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarCategoriaPorId(@PathVariable Long id) {
        try {
            Optional<Categoria> categoria = categoriaRepository.findById(id);
            if (categoria.isPresent()) {
                return ResponseEntity.ok(categoria.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erro ao buscar categoria: " + e.getMessage());
        }
    }

    /**
     * UPDATE - Atualiza categoria por ID
     * Endpoint: PUT /categorias/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizarCategoria(@PathVariable Long id, @RequestBody Categoria categoria) {
        try {
            // Verifica se a categoria existe
            if (!categoriaRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }

            // Validação básica
            if (categoria.getNome() == null || categoria.getNome().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Nome da categoria é obrigatório");
            }

            boolean atualizado = categoriaRepository.update(id, categoria);
            if (atualizado) {
                categoria.setId(id);
                return ResponseEntity.ok(categoria);
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Erro ao atualizar categoria");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erro ao atualizar categoria: " + e.getMessage());
        }
    }

    /**
     * DELETE - Remove categoria por ID
     * Endpoint: DELETE /categorias/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletarCategoria(@PathVariable Long id) {
        try {
            // Verifica se a categoria existe
            if (!categoriaRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            
            // Verifica se existem livros associados a esta categoria
            List<br.com.catolica.springcrud.Model.Livro> livrosAssociados = livroRepository.findByCategoriaId(id);
            if (!livrosAssociados.isEmpty()) {
                return ResponseEntity.badRequest().body("Não é possível excluir categoria. Existem " + 
                    livrosAssociados.size() + " livro(s) associado(s) a esta categoria.");
            }

            boolean deletado = categoriaRepository.delete(id);
            if (deletado) {
                return ResponseEntity.ok().body("Categoria removida com sucesso");
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Erro ao remover categoria");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erro ao remover categoria: " + e.getMessage());
        }
    }
}
