/*
- Disciplina: 2026-PS
- Projeto   : bibliotech
- Arquivo   : TelaEmprestimos.java
- Autor     : João Pedro Mauda
- Descricao : Janela do balcao: registra emprestimos e devolucoes no banco (Aula 49).
 */
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TelaEmprestimos extends JFrame {

    private final EmprestimoDAO dao = new EmprestimoDAO();

    private final DefaultTableModel modelo;
    private final JTable tabela;

    private final JTextField campoLivroId = new JTextField(6);
    private final JTextField campoMatricula = new JTextField(12);
    private final JCheckBox filtroEmAberto = new JCheckBox("Mostrar só em aberto", false);

    private final JLabel status = new JLabel("Pronto.");

    public TelaEmprestimos() {
        setTitle("BiblioTech - Balcão de Empréstimos");
        setSize(920, 440);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        modelo = new DefaultTableModel(
            new Object[]{"ID", "Livro", "Leitor", "Matrícula", "Retirada", "Prazo", "Devolução"}, 0
        ) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        tabela = new JTable(modelo);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel formulario = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton botaoEmprestar = new JButton("Emprestar");
        JButton botaoDevolver = new JButton("Devolver selecionado");

        formulario.add(new JLabel("ID do Livro:"));
        formulario.add(campoLivroId);
        formulario.add(new JLabel("Matrícula do Leitor:"));
        formulario.add(campoMatricula);
        formulario.add(botaoEmprestar);
        formulario.add(botaoDevolver);
        formulario.add(filtroEmAberto);

        add(formulario, BorderLayout.NORTH);
        add(status, BorderLayout.SOUTH);

        botaoEmprestar.addActionListener(e -> registrarEmprestimo());
        botaoDevolver.addActionListener(e -> registrarDevolucao());
        filtroEmAberto.addActionListener(e -> carregarEmprestimos());

        carregarEmprestimos();
    }

    private void carregarEmprestimos() {
        try {
            List<Emprestimo> lista = filtroEmAberto.isSelected()
                ? dao.listarEmAberto()
                : dao.listarEmprestimos();

            modelo.setRowCount(0);

            for (Emprestimo emp : lista) {
                String situacao = emp.estaEmAberto()
                    ? "Em aberto"
                    : emp.getDataDevolucao().toString();

                modelo.addRow(new Object[]{
                    emp.getId(),
                    emp.getLivro().getTitulo(),
                    emp.getLeitor().getNome(),
                    emp.getLeitor().getMatricula(),
                    emp.getDataRetirada(),
                    emp.getPrazo(),
                    situacao
                });
            }

            status.setText("Registros exibidos: " + lista.size());
        } catch (PersistenciaException e) {
            avisarBancoFora();
        }
    }

    private void registrarEmprestimo() {
        status.setText("Pronto.");

        try {
            int livroId = Integer.parseInt(campoLivroId.getText().trim());
            String matricula = campoMatricula.getText().trim();

            dao.emprestar(livroId, matricula);

            campoLivroId.setText("");
            campoMatricula.setText("");
            carregarEmprestimos();
            status.setText("Empréstimo registrado com sucesso.");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this,
                "Informe um número inteiro válido para o ID do livro."
            );
        } catch (EmprestimoInvalidoException e) {
            JOptionPane.showMessageDialog(
                this,
                e.getMessage()
            );
        } catch (PersistenciaException e) {
            avisarBancoFora();
        }
    }

    private void registrarDevolucao() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Selecione um empréstimo na tabela para devolver."
            );
            return;
        }

        int emprestimoId = (int) modelo.getValueAt(linha, 0);
        String titulo = (String) modelo.getValueAt(linha, 1);
        String situacao = (String) modelo.getValueAt(linha, 6);

        if (!"Em aberto".equals(situacao)) {
            JOptionPane.showMessageDialog(
                this,
                "Este empréstimo já foi devolvido em " + situacao + "."
            );
            return;
        }

        try {
            if (dao.devolver(emprestimoId)) {
                carregarEmprestimos();
                status.setText("Devolução registrada: " + titulo);
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível concluir a devolução deste registro."
                );
            }
        } catch (PersistenciaException e) {
            avisarBancoFora();
        }
    }

    private void avisarBancoFora() {
        status.setText("Erro ao consultar o banco.");

        JOptionPane.showMessageDialog(
            this,
            "Não foi possível falar com o banco. Verifique a conexão com o MariaDB.",
            "Erro de conexão",
            JOptionPane.ERROR_MESSAGE
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TelaEmprestimos().setVisible(true);
        });
    }
}