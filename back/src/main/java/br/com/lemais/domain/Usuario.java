package br.com.lemais.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Pessoa cadastrada na biblioteca, que pode pegar livros emprestados. */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    // Sempre em minúsculas, para que "Ana@Email.com" e "ana@email.com" sejam o mesmo e-mail.
    private String email;

    // Usuário inativo não pode fazer novos empréstimos.
    private boolean ativo;

    public Usuario(String nome, String email) {
        this.nome = nome.trim();
        this.email = normalizarEmail(email);
        this.ativo = true;
    }

    public static String normalizarEmail(String email) {
        return email.trim().toLowerCase();
    }

    public void ativar() {
        this.ativo = true;
    }

    public void inativar() {
        this.ativo = false;
    }
}
