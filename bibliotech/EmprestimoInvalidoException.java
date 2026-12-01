/*
- Disciplina: 2026-PS
- Projeto   : bibliotech
- Arquivo   : EmprestimoInvalidoException.java
- Autor     : João Pedro Mauda
- Descricao : Excecao lancada quando uma regra de emprestimo ou devolucao e violada (Aula 49).
 */
public class EmprestimoInvalidoException extends Exception {

    public EmprestimoInvalidoException(String mensagem) {
        super(mensagem);
    }
}