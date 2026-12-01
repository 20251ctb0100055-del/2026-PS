/*
- Disciplina: 2026-PS
- Projeto   : bibliotech
- Arquivo   : LeitorInvalidoException.java
- Autor     : João Pedro Mauda
- Descricao : Excecao lancada quando os dados de um leitor sao invalidos (Aula 48).
 */
public class LeitorInvalidoException extends Exception {

    public LeitorInvalidoException(String mensagem) {
        super(mensagem);
    }
}