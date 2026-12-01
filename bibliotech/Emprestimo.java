/*
- Disciplina: 2026-PS
- Projeto   : bibliotech
- Arquivo   : Emprestimo.java
- Autor     : João Pedro Mauda
- Descricao : Representa um emprestimo na memoria e tambem vindo do banco (Aula 49).
 */
import java.time.LocalDate;

public class Emprestimo {
    private int id;
    private Livro livro;
    private Leitor leitor;
    private LocalDate dataRetirada;
    private LocalDate prazo;
    private LocalDate dataDevolucao;
    private boolean ativo;

    public Emprestimo(Livro livro, Leitor leitor) {
        if (livro == null || leitor == null) {
            throw new IllegalArgumentException(
                "Livro e leitor sao obrigatorios."
            );
        }

        this.livro = livro;
        this.leitor = leitor;
        this.ativo = false;
    }

    public Emprestimo(int id, Livro livro, Leitor leitor,
                      LocalDate dataRetirada, LocalDate prazo, LocalDate dataDevolucao) {
        this(livro, leitor);
        this.id = id;
        this.dataRetirada = dataRetirada;
        this.prazo = prazo;
        this.dataDevolucao = dataDevolucao;
        this.ativo = (dataDevolucao == null);
    }

    public boolean realizarEmprestimo() {
        if (ativo || !livro.estaDisponivel()
                  || !leitor.podePegarEmprestado()) {
            return false;
        }

        livro.emprestar();
        leitor.pegouLivro();
        dataRetirada = LocalDate.now();
        prazo = dataRetirada.plusDays(7);
        dataDevolucao = null;
        ativo = true;
        return true;
    }

    public boolean registrarDevolucao() {
        if (!ativo) {
            return false;
        }

        livro.devolver();
        leitor.devolveuLivro();
        dataDevolucao = LocalDate.now();
        ativo = false;
        return true;
    }

    public int getId() {
        return id;
    }

    public Livro getLivro() {
        return livro;
    }

    public Leitor getLeitor() {
        return leitor;
    }

    public LocalDate getDataRetirada() {
        return dataRetirada;
    }

    public LocalDate getPrazo() {
        return prazo;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public boolean estaAtivo() {
        return ativo;
    }

    public boolean estaEmAberto() {
        return dataDevolucao == null;
    }

    @Override
    public String toString() {
        if (dataRetirada == null) {
            return "Emprestimo ainda nao realizado: "
                 + livro.getTitulo();
        }

        String situacao = ativo
            ? "ativo"
            : "devolvido em " + dataDevolucao;

        return livro.getTitulo() + " para "
             + leitor.getNome()
             + " | retirada: " + dataRetirada
             + " | " + situacao;
    }
}