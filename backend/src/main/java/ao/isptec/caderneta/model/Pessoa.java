package ao.isptec.caderneta.model;

import ao.isptec.caderneta.util.ValidacaoException;

/**
 * Classe-base (HERANÇA): tudo o que uma pessoa tem em comum.
 * O Aluno, o Encarregado e o Utilizador "herdam" daqui (extends Pessoa),
 * por isso não repetimos "nome" e "contacto" em cada uma.
 *
 * "abstract" significa que nunca criamos uma Pessoa solta (new Pessoa()),
 * só criamos Alunos, Encarregados, etc.
 *
 * NOTA: o A (utilizadores) pode já ter criado a Pessoa. Se existir,
 * usa a dele: só tem de ter nome e contacto com getters e setters.
 */
public abstract class Pessoa {

    // ENCAPSULAMENTO: atributos privados. Só se mexe neles pelos
    // getters/setters, onde validamos os valores.
    private String nome;
    private String contacto;

    public String getNome() {
        return nome;
    }

    // "final": as subclasses não podem mudar estas regras de validação.
    public final void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new ValidacaoException("O nome é obrigatório.");
        }
        String limpo = nome.trim();          // tira espaços no início e no fim
        if (limpo.length() > 100) {
            throw new ValidacaoException("O nome não pode ter mais de 100 caracteres.");
        }
        this.nome = limpo;
    }

    public String getContacto() {
        return contacto;
    }

    public final void setContacto(String contacto) {
        // O contacto é opcional: vazio ou null fica guardado como null.
        if (contacto == null || contacto.isBlank()) {
            this.contacto = null;
            return;
        }
        String limpo = contacto.trim();
        if (limpo.length() > 30) {
            throw new ValidacaoException("O contacto não pode ter mais de 30 caracteres.");
        }
        this.contacto = limpo;
    }
}
