package br.com.lemais.repository;

import br.com.lemais.domain.Emprestimo;
import br.com.lemais.domain.StatusEmprestimo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    // "LivroId" navega pelo relacionamento: WHERE livro.id = ?
    boolean existsByLivroId(Long livroId);

    boolean existsByUsuarioIdAndStatus(Long usuarioId, StatusEmprestimo status);

    /**
     * JOIN FETCH traz o livro e o usuário na mesma consulta. Sem ele, cada
     * empréstimo da lista dispararia mais duas consultas (o problema "N+1").
     */
    @Query("""
            SELECT e FROM Emprestimo e
            JOIN FETCH e.livro
            JOIN FETCH e.usuario
            WHERE (:status IS NULL OR e.status = :status)
            ORDER BY e.dataPrevistaDevolucao, e.id
            """)
    List<Emprestimo> listar(@Param("status") StatusEmprestimo status);

    @Query("""
            SELECT e FROM Emprestimo e
            JOIN FETCH e.livro
            JOIN FETCH e.usuario
            WHERE e.usuario.id = :usuarioId AND e.status = :status
            ORDER BY e.dataPrevistaDevolucao, e.id
            """)
    List<Emprestimo> listarPorUsuario(@Param("usuarioId") Long usuarioId,
                                      @Param("status") StatusEmprestimo status);
}
