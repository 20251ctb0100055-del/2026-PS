/*
- Disciplina: 2026-PS
- Projeto   : bibliotech
- Arquivo   : TesteEmprestimos.java
- Autor     : João Pedro Mauda
- Descricao : Verifica contra o banco as regras de emprestimo, limite, prazo e devolucao (Aula 49).
 */
import java.time.LocalDate;
import java.util.List;

public class TesteEmprestimos {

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
        LivroDAO livroDAO = new LivroDAO();
        LeitorDAO leitorDAO = new LeitorDAO();
        EmprestimoDAO empDAO = new EmprestimoDAO();

        String mat1 = "TESTE-49-A";
        String mat2 = "TESTE-49-B";
        String titulo1 = "Livro Teste 49 A";
        String titulo2 = "Livro Teste 49 B";

        // Limpa sobras de execucoes anteriores
        for (Emprestimo e : empDAO.listarEmprestimos()) {
            if (e.getLeitor().getMatricula().startsWith("TESTE-49")) {
                empDAO.excluirRegistroTeste(e.getId());
            }
        }
        Leitor sobra1 = leitorDAO.buscarLeitorPorMatricula(mat1);
        if (sobra1 != null) leitorDAO.excluirLeitor(sobra1.getId());
        Leitor sobra2 = leitorDAO.buscarLeitorPorMatricula(mat2);
        if (sobra2 != null) leitorDAO.excluirLeitor(sobra2.getId());

        // Prepara dois livros e dois leitores (leitor 1 com limite 1)
        livroDAO.adicionarLivro(titulo1, "Autor Teste", 2026, null);
        livroDAO.adicionarLivro(titulo2, "Autor Teste", 2026, null);
        leitorDAO.adicionarLeitor("Leitor Teste A", mat1, 1);
        leitorDAO.adicionarLeitor("Leitor Teste B", mat2, 3);

        Livro livro1 = null;
        Livro livro2 = null;
        for (Livro l : livroDAO.listarLivros()) {
            if (l.getTitulo().equals(titulo1)) livro1 = l;
            if (l.getTitulo().equals(titulo2)) livro2 = l;
        }
        Leitor leitor1 = leitorDAO.buscarLeitorPorMatricula(mat1);

        // Regra 1: livro inexistente e recusado
        boolean recusouLivroInexistente = false;
        try {
            empDAO.emprestar(999999, mat1);
        } catch (EmprestimoInvalidoException e) {
            recusouLivroInexistente = true;
        }
        verificar("Regra 1 recusa livro inexistente", recusouLivroInexistente);

        // Regra 2: leitor inexistente e recusado
        boolean recusouLeitorInexistente = false;
        try {
            empDAO.emprestar(livro1.getId(), "MAT-INEXISTENTE-49");
        } catch (EmprestimoInvalidoException e) {
            recusouLeitorInexistente = true;
        }
        verificar("Regra 2 recusa leitor inexistente", recusouLeitorInexistente);

        // Emprestimo valido
        boolean emprestouValido = false;
        try {
            empDAO.emprestar(livro1.getId(), mat1);
            emprestouValido = true;
        } catch (EmprestimoInvalidoException e) {
            emprestouValido = false;
        }
        verificar("RF05 emprestimo valido e gravado no banco", emprestouValido);
        verificar("Estado derivado marca livro como emprestado",
            empDAO.livroEstaEmprestado(livro1.getId()));

        // JOIN e prazo de 7 dias
        Emprestimo registrado = null;
        List<Emprestimo> emAberto = empDAO.listarEmAberto();
        for (Emprestimo e : emAberto) {
            if (e.getLivro().getId() == livro1.getId()) {
                registrado = e;
            }
        }
        verificar("JOIN traz titulo do livro e nome do leitor",
            registrado != null
            && registrado.getLivro().getTitulo().equals(titulo1)
            && registrado.getLeitor().getMatricula().equals(mat1));
        verificar("Prazo e gravado para 7 dias apos a retirada",
            registrado != null
            && registrado.getPrazo().equals(LocalDate.now().plusDays(7)));

        // Regra 3: livro ja emprestado e recusado para outro leitor
        boolean recusouLivroEmprestado = false;
        try {
            empDAO.emprestar(livro1.getId(), mat2);
        } catch (EmprestimoInvalidoException e) {
            recusouLivroEmprestado = true;
        }
        verificar("Regra 3 recusa livro ja emprestado", recusouLivroEmprestado);

        // Regra 4: leitor no limite (1 livro) e recusado ao tentar pegar o segundo
        boolean recusouLimite = false;
        try {
            empDAO.emprestar(livro2.getId(), mat1);
        } catch (EmprestimoInvalidoException e) {
            recusouLimite = true;
        }
        verificar("Regra 4 recusa leitor que atingiu o limite", recusouLimite);

        // RF04: devolucao aceita, livro volta a ficar disponivel, segunda devolucao recusada
        verificar("RF04 devolucao de emprestimo em aberto e aceita",
            registrado != null && empDAO.devolver(registrado.getId()));
        verificar("RF04 livro devolvido volta a ficar disponivel",
            !empDAO.livroEstaEmprestado(livro1.getId()));
        verificar("RF04 segunda devolucao do mesmo emprestimo e recusada",
            registrado != null && !empDAO.devolver(registrado.getId()));

        // Limpa dados temporarios do teste
        if (registrado != null) empDAO.excluirRegistroTeste(registrado.getId());
        if (leitor1 != null) leitorDAO.excluirLeitor(leitor1.getId());
        Leitor leitor2 = leitorDAO.buscarLeitorPorMatricula(mat2);
        if (leitor2 != null) leitorDAO.excluirLeitor(leitor2.getId());
        if (livro1 != null) livroDAO.excluirLivro(livro1.getId());
        if (livro2 != null) livroDAO.excluirLivro(livro2.getId());

        verificar("o teste limpou os registros temporarios",
            leitorDAO.buscarLeitorPorMatricula(mat1) == null);

        System.out.println();
        System.out.println(passaram + " passaram, " + falharam + " falharam.");
    }
}