package br.com.lemais.repository;

import br.com.lemais.domain.CategoriaLivro;
import br.com.lemais.domain.Livro;
import br.com.lemais.domain.StatusLivro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LivroRepository extends JpaRepository<Livro, Long> {

    boolean existsByIsbn(String isbn);

    /**
     * Busca com filtros opcionais: o filtro que chega null é ignorado.
     * Título: parcial e sem diferenciar maiúsculas/minúsculas. ISBN: exato.
     * O CAST ajuda o PostgreSQL a descobrir o tipo do parâmetro quando ele é null.
     */
    @Query("""
            SELECT l FROM Livro l
            WHERE (:titulo IS NULL OR LOWER(l.titulo) LIKE LOWER(CONCAT('%', CAST(:titulo AS String), '%')))
              AND (:isbn IS NULL OR l.isbn = CAST(:isbn AS String))
              AND (:status IS NULL OR l.status = :status)
              AND (:categoria IS NULL OR l.categoria = :categoria)
            ORDER BY l.titulo
            """)
    List<Livro> buscar(@Param("titulo") String titulo,
                       @Param("isbn") String isbn,
                       @Param("status") StatusLivro status,
                       @Param("categoria") CategoriaLivro categoria);
}
