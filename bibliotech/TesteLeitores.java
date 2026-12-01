/*
- Disciplina: 2026-PS
- Projeto   : bibliotech
- Arquivo   : TesteLeitores.java
- Autor     : João Pedro Mauda
- Descricao : confere, contra o banco e o validador, o cadastro de leitores (Aula 48).
 */
import java.util.List;

public class TesteLeitores {

    private static int passaram = 0;
    private static int falharam = 0;

    private static void verificar(String requisito, boolean condicao) {
        if (condicao) {
            passaram = passaram + 1;
            System.out.println("OK      " + requisito);
        } else {
            falharam = falharam + 1;
            System.out.println("FALHOU  " + requisito);
        }
    }

    public static void main(String[] args) {
        LeitorDAO dao = new LeitorDAO();
        String matricula = "TESTE-48";

        // Se uma execucao anterior parou no meio, limpa o que sobrou.
        Leitor sobra = dao.buscarLeitorPorMatricula(matricula);
        if (sobra != null) {
            dao.excluirLeitor(sobra.getId());
        }

        // RF02: o cadastro chega ao banco e volta de la como objeto.
        verificar("RF02 cadastro de leitor e salvo",
            dao.adicionarLeitor("Leitor de Teste", matricula, 2));

        Leitor doBanco = dao.buscarLeitorPorMatricula(matricula);
        verificar("RF02 leitor cadastrado aparece na busca por matricula",
            doBanco != null);
        verificar("RF02 leitor vem do banco com o id que o banco deu",
            doBanco != null && doBanco.getId() > 0);
        verificar("RF02 leitor que vem do banco pode pegar livro",
            doBanco != null && doBanco.podePegarEmprestado());

        // A regra: uma matricula, um leitor.
        verificar("RF02 matricula repetida e recusada",
            !dao.adicionarLeitor("Outra Pessoa", matricula, 3));

        boolean naLista = false;
        List<Leitor> leitores = dao.listarLeitores();
        for (Leitor leitor : leitores) {
            if (leitor.getMatricula().equals(matricula)) {
                naLista = true;
            }
        }
        verificar("RF02 leitor cadastrado aparece na listagem", naLista);

        // O teste apaga o que criou.
        if (doBanco != null) {
            dao.excluirLeitor(doBanco.getId());
        }
        verificar("o teste limpou o que criou",
            dao.buscarLeitorPorMatricula(matricula) == null);

        // Verificacoes do ValidadorLeitor (Nivel B)
        String msgNome = "";
        try {
            ValidadorLeitor.validar("", "2026999", 3);
        } catch (LeitorInvalidoException e) {
            msgNome = e.getMessage();
        }
        verificar("Validador recusa nome em branco",
            msgNome.equals("O nome é obrigatório."));

        String msgMatricula = "";
        try {
            ValidadorLeitor.validar("Maria", "   ", 3);
        } catch (LeitorInvalidoException e) {
            msgMatricula = e.getMessage();
        }
        verificar("Validador recusa matricula em branco",
            msgMatricula.equals("A matrícula é obrigatória."));

        String msgLimite = "";
        try {
            ValidadorLeitor.validar("Maria", "2026999", 9);
        } catch (LeitorInvalidoException e) {
            msgLimite = e.getMessage();
        }
        verificar("Validador recusa limite fora de 1 a 5",
            msgLimite.equals("O limite deve ficar entre 1 e 5 livros."));

        System.out.println();
        System.out.println(passaram + " passaram, " + falharam + " falharam.");
    }
}