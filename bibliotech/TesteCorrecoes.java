/*
- Disciplina: 2026-PS
- Projeto   : bibliotech
- Arquivo   : TesteCorrecoes.java
- Autor     : João Pedro Mauda
- Descricao : Testes de regressão das correções da Aula 47.
 */
import java.util.List;

public class TesteCorrecoes {

    private static int passaram = 0;
    private static int falharam = 0;

    private static void verificar(String requisito, boolean condicao) {
        if (condicao) {
            passaram++;
            System.out.println("OK      " + requisito);
        } else {
            falharam++;
            System.out.println("FALHOU  " + requisito);
        }
    }

    public static void main(String[] args) {
        LivroDAO dao = new LivroDAO();
        List<Livro> lista = dao.listarLivros();

        // P1: livro que vem do banco nasce disponivel
        boolean listagemDisponivel = !lista.isEmpty() && lista.get(0).estaDisponivel();
        verificar("P1 livro da listagem nasce disponivel", listagemDisponivel);

        Livro porId = !lista.isEmpty() ? dao.buscarLivroPorId(lista.get(0).getId()) : null;
        verificar("P1 livro da busca por id nasce disponivel", porId != null && porId.estaDisponivel());

        // P3: cadastro valido e busca por titulo
        String tituloTeste = "Livro de teste da Aula 47";
        boolean salvou = dao.adicionarLivro(tituloTeste, "Autor Teste", 2026);
        verificar("P3 cadastro valido e salvo", salvou);

        List<Livro> encontrados = dao.buscarLivrosPorTitulo(tituloTeste);
        verificar("P3 livro cadastrado aparece na busca por titulo", !encontrados.isEmpty());

        for (Livro l : encontrados) {
            dao.excluirLivro(l.getId());
        }
        verificar("P3 o teste limpou o que criou", dao.buscarLivrosPorTitulo(tituloTeste).isEmpty());

        System.out.println();
        System.out.println(passaram + " passaram, " + falharam + " falharam.");
    }
}