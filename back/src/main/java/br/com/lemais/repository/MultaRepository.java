package br.com.lemais.repository;

import br.com.lemais.domain.Multa;
import br.com.lemais.domain.StatusMulta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface MultaRepository extends JpaRepository<Multa, Long> {

    // Navega multa -> emprestimo -> usuario: WHERE emprestimo.usuario.id = ? AND status = ?
    boolean existsByEmprestimoUsuarioIdAndStatus(Long usuarioId, StatusMulta status);

    List<Multa> findByEmprestimoIdIn(Collection<Long> emprestimoIds);

    @Query("""
            SELECT m FROM Multa m
            JOIN FETCH m.emprestimo e
            JOIN FETCH e.livro
            JOIN FETCH e.usuario
            WHERE (:usuarioId IS NULL OR e.usuario.id = :usuarioId)
              AND (:status IS NULL OR m.status = :status)
            ORDER BY m.dataGeracao DESC, m.id DESC
            """)
    List<Multa> buscar(@Param("usuarioId") Long usuarioId,
                       @Param("status") StatusMulta status);
}
