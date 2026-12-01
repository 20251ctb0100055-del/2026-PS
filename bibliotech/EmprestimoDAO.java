/*
- Disciplina: 2026-PS
- Projeto   : bibliotech
- Arquivo   : EmprestimoDAO.java
- Autor     : João Pedro Mauda
- Descricao : DAO de emprestimos e devolucoes no MariaDB com validacao das 4 regras e JOIN (Aula 49).
 */
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmprestimoDAO {

    private final LivroDAO livroDAO = new LivroDAO();
    private final LeitorDAO leitorDAO = new LeitorDAO();

    public boolean livroEstaEmprestado(int livroId) {
        String sql = "SELECT COUNT(*) FROM emprestimos WHERE livro_id = ? AND data_devolucao IS NULL";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, livroId);

            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível verificar a disponibilidade do livro.", e);
        }
        return false;
    }

    public int contarEmprestimosEmAberto(int leitorId) {
        String sql = "SELECT COUNT(*) FROM emprestimos WHERE leitor_id = ? AND data_devolucao IS NULL";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, leitorId);

            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível contar os empréstimos do leitor.", e);
        }
        return 0;
    }

    public void emprestar(int livroId, String matricula) throws EmprestimoInvalidoException {
        if (matricula == null || matricula.isBlank()) {
            throw new EmprestimoInvalidoException("Informe a matrícula do leitor.");
        }

        // Regra 1: o livro existe no banco?
        Livro livro = livroDAO.buscarLivroPorId(livroId);
        if (livro == null) {
            throw new EmprestimoInvalidoException("Livro não encontrado (ID " + livroId + ").");
        }

        // Regra 2: o leitor existe no banco?
        Leitor leitor = leitorDAO.buscarLeitorPorMatricula(matricula.trim());
        if (leitor == null) {
            throw new EmprestimoInvalidoException("Leitor não encontrado para a matrícula " + matricula + ".");
        }

        // Regra 3: o livro está disponível (sem empréstimo em aberto)?
        if (livroEstaEmprestado(livro.getId())) {
            throw new EmprestimoInvalidoException("O livro \"" + livro.getTitulo() + "\" já está emprestado.");
        }

        // Regra 4: o leitor ainda está abaixo do limite de empréstimos?
        int emAberto = contarEmprestimosEmAberto(leitor.getId());
        if (emAberto >= leitor.getLimiteEmprestimos()) {
            throw new EmprestimoInvalidoException(
                "O leitor " + leitor.getNome() + " atingiu o limite de "
                + leitor.getLimiteEmprestimos() + " livro(s)."
            );
        }

        String sql = "INSERT INTO emprestimos (livro_id, leitor_id, data_retirada, prazo, data_devolucao) "
                   + "VALUES (?, ?, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 7 DAY), NULL)";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, livro.getId());
            comando.setInt(2, leitor.getId());
            comando.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível registrar o empréstimo.", e);
        }
    }

    public boolean devolver(int emprestimoId) {
        String sql = "UPDATE emprestimos SET data_devolucao = CURDATE() "
                   + "WHERE id = ? AND data_devolucao IS NULL";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, emprestimoId);
            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível registrar a devolução.", e);
        }
    }

    public List<Emprestimo> listarEmprestimos() {
        String sql = "SELECT e.id, e.data_retirada, e.prazo, e.data_devolucao, "
                   + "l.id AS livro_id, l.titulo, l.autor, l.ano, l.capa, "
                   + "r.id AS leitor_id, r.nome, r.matricula, r.limite_emprestimos "
                   + "FROM emprestimos e "
                   + "JOIN livros l ON e.livro_id = l.id "
                   + "JOIN leitores r ON e.leitor_id = r.id "
                   + "ORDER BY e.data_devolucao IS NOT NULL, e.id DESC";

        return consultarComJoin(sql);
    }

    public List<Emprestimo> listarEmAberto() {
        String sql = "SELECT e.id, e.data_retirada, e.prazo, e.data_devolucao, "
                   + "l.id AS livro_id, l.titulo, l.autor, l.ano, l.capa, "
                   + "r.id AS leitor_id, r.nome, r.matricula, r.limite_emprestimos "
                   + "FROM emprestimos e "
                   + "JOIN livros l ON e.livro_id = l.id "
                   + "JOIN leitores r ON e.leitor_id = r.id "
                   + "WHERE e.data_devolucao IS NULL "
                   + "ORDER BY e.prazo, e.id DESC";

        return consultarComJoin(sql);
    }

    public boolean excluirRegistroTeste(int emprestimoId) {
        String sql = "DELETE FROM emprestimos WHERE id = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, emprestimoId);
            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível remover o registro de teste.", e);
        }
    }

    private List<Emprestimo> consultarComJoin(String sql) {
        List<Emprestimo> lista = new ArrayList<>();

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet rs = comando.executeQuery()) {

            while (rs.next()) {
                Livro livro = new Livro(
                    rs.getInt("livro_id"),
                    rs.getString("titulo"),
                    rs.getString("autor"),
                    rs.getInt("ano"),
                    rs.getString("capa")
                );

                Leitor leitor = new Leitor(
                    rs.getInt("leitor_id"),
                    rs.getString("nome"),
                    rs.getString("matricula"),
                    rs.getInt("limite_emprestimos")
                );

                LocalDate retirada = rs.getDate("data_retirada").toLocalDate();
                LocalDate prazo = rs.getDate("prazo").toLocalDate();
                Date devSql = rs.getDate("data_devolucao");
                LocalDate devolucao = (devSql != null) ? devSql.toLocalDate() : null;

                lista.add(new Emprestimo(
                    rs.getInt("id"),
                    livro,
                    leitor,
                    retirada,
                    prazo,
                    devolucao
                ));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível consultar os empréstimos.", e);
        }
        return lista;
    }
}