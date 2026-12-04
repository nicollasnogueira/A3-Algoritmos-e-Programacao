import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * HR Digital Transformation Advisor - tela do professor, completada e ligada ao algoritmo
 * SelecaoModulosSuccessFactors (motor de recomendação).
 * Autores: Henrique de Paula e Nicollas Nogueira (tela-base: professor da UC)
 * Nicollas Nogueira Fernandes - RA: 1252625635
 *
 * O que foi mantido do código do professor: título, tamanho, layout BorderLayout (topo + centro),
 * campos "empresa" e "funcionários", os 4 checkboxes originais e a área de resultado.
 *
 * O que foi corrigido/acrescentado:
 *   - txtResultado declarado (o código original não compilava)
 *   - painel adicionado à janela (add(painel)), senão a tela aparece vazia
 *   - botões "Analisar" e "Carregar case HR Path" + validação do número de funcionários
 *   - mais checkboxes (as demais dores do case) e método main
 *   - cada checkbox marcado vira uma "severidade" que alimenta o algoritmo
 *
 * Compilar: javac -encoding UTF-8 SelecaoModulosSuccessFactors.java TelaPrincipal.java
 * Executar: java TelaPrincipal
 */
public class TelaPrincipal extends JFrame {

    private final JTextField txtEmpresa;
    private final JTextField txtFuncionarios;
    private final JTextArea txtResultado;

    // Checkboxes originais do professor
    private final JCheckBox chkDados;
    private final JCheckBox chkRecrutamento;
    private final JCheckBox chkTreinamento;
    private final JCheckBox chkDesempenho;
    // Checkboxes acrescentados (demais dores do case)
    private final JCheckBox chkProcessosManuais;
    private final JCheckBox chkLocalidades;
    private final JCheckBox chkAusencias;
    private final JCheckBox chkOnboarding;
    private final JCheckBox chkRemuneracao;
    private final JCheckBox chkDuvidasRH;
    private final JCheckBox chkFolha;

    public TelaPrincipal() {
        setTitle("HR Digital Transformation Advisor");
        setSize(760, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel painel = new JPanel(new BorderLayout());

        // ---------------- Painel superior ----------------
        JPanel topo = new JPanel(new GridLayout(0, 2, 6, 4));
        topo.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        topo.add(new JLabel("Nome da empresa: "));
        txtEmpresa = new JTextField();
        topo.add(txtEmpresa);

        topo.add(new JLabel("Quantidade de funcionários: "));
        txtFuncionarios = new JTextField();
        topo.add(txtFuncionarios);

        chkDados = new JCheckBox("Dados descentralizados");
        chkRecrutamento = new JCheckBox("Recrutamento manual");
        chkTreinamento = new JCheckBox("Falta de treinamento");
        chkDesempenho = new JCheckBox("Problemas de desempenho");
        chkProcessosManuais = new JCheckBox("Admissão/mudança/desligamento manuais");
        chkLocalidades = new JCheckBox("Várias localidades / regras locais");
        chkAusencias = new JCheckBox("Férias e ausências manuais");
        chkOnboarding = new JCheckBox("Onboarding inconsistente");
        chkRemuneracao = new JCheckBox("Remuneração em planilhas");
        chkDuvidasRH = new JCheckBox("Muitas dúvidas ao RH / baixa adoção digital");
        chkFolha = new JCheckBox("Folha de pagamento sem integração");

        topo.add(chkDados);
        topo.add(chkRecrutamento);
        topo.add(chkTreinamento);
        topo.add(chkDesempenho);
        topo.add(chkProcessosManuais);
        topo.add(chkLocalidades);
        topo.add(chkAusencias);
        topo.add(chkOnboarding);
        topo.add(chkRemuneracao);
        topo.add(chkDuvidasRH);
        topo.add(chkFolha);

        painel.add(topo, BorderLayout.NORTH);

        // ---------------- Área de resultado ----------------
        txtResultado = new JTextArea();
        txtResultado.setEditable(false);
        txtResultado.setLineWrap(true);
        txtResultado.setWrapStyleWord(true);
        txtResultado.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        painel.add(new JScrollPane(txtResultado), BorderLayout.CENTER);

        // ---------------- Botões ----------------
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        JButton btnCase = new JButton("Carregar case HR Path");
        JButton btnAnalisar = new JButton("Analisar");
        btnCase.addActionListener(e -> carregarCase());
        btnAnalisar.addActionListener(e -> analisar());
        rodape.add(btnCase);
        rodape.add(btnAnalisar);
        painel.add(rodape, BorderLayout.SOUTH);

        add(painel); // sem isso a janela abre vazia
    }

    // Preenche a tela com o cenário do desafio (2.500 colaboradores)
    private void carregarCase() {
        txtEmpresa.setText("Empresa fictícia (case HR Path)");
        txtFuncionarios.setText("2500");
        chkDados.setSelected(true);
        chkRecrutamento.setSelected(true);
        chkTreinamento.setSelected(true);
        chkDesempenho.setSelected(true);
        chkProcessosManuais.setSelected(true);
        chkLocalidades.setSelected(true);
        chkAusencias.setSelected(true);
        chkOnboarding.setSelected(true);
        chkRemuneracao.setSelected(true);
        chkDuvidasRH.setSelected(true);
        chkFolha.setSelected(false);
    }

    private void analisar() {
        int colaboradores;
        try {
            colaboradores = Integer.parseInt(txtFuncionarios.getText().trim());
            if (colaboradores <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Informe a quantidade de funcionários (número inteiro maior que zero).",
                    "Dado inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String empresa = txtEmpresa.getText().trim().isEmpty() ? "(sem nome)" : txtEmpresa.getText().trim();

        Map<String, Integer> sev = new LinkedHashMap<>();
        // Cada dor marcada recebe a severidade usada no cenário oficial do case (ver cenarioBase()).
        marcar(sev, chkDados, "N01", 5, "N08", 4);
        marcar(sev, chkProcessosManuais, "N02", 5);
        marcar(sev, chkLocalidades, "N03", 4);
        marcar(sev, chkRecrutamento, "N04", 3);
        marcar(sev, chkOnboarding, "N05", 3);
        marcar(sev, chkAusencias, "N06", 4);
        marcar(sev, chkDesempenho, "N07", 3);
        marcar(sev, chkTreinamento, "N09", 3);
        marcar(sev, chkRemuneracao, "N11", 3);
        marcar(sev, chkFolha, "N12", 5);
        marcar(sev, chkDuvidasRH, "N13", 4);

        txtResultado.setText(gerarRelatorio(empresa, colaboradores, sev));
        txtResultado.setCaretPosition(0);
    }

    private static void marcar(Map<String, Integer> sev, JCheckBox box, Object... pares) {
        if (box.isSelected()) {
            for (int i = 0; i < pares.length; i += 2) {
                sev.put((String) pares[i], (Integer) pares[i + 1]);
            }
        }
    }

    /** Lógica separada da tela: pode ser testada sem abrir janela. */
    static String gerarRelatorio(String empresa, int colaboradores, Map<String, Integer> severidades) {
        List<SelecaoModulosSuccessFactors.Resultado> lista =
                SelecaoModulosSuccessFactors.executar(severidades, colaboradores);

        StringBuilder sb = new StringBuilder();
        sb.append("Empresa: ").append(empresa).append("   |   Colaboradores: ").append(colaboradores).append("\n");
        sb.append("Dores informadas: ").append(severidades.size()).append(" (itens de severidade)\n\n");
        sb.append(String.format("%-40s %9s  %-16s %s%n", "MÓDULO", "AFINIDADE", "CLASSE", "ONDA"));
        sb.append("-".repeat(78)).append("\n");
        for (SelecaoModulosSuccessFactors.Resultado r : lista) {
            sb.append(String.format(java.util.Locale.US, "%-40s %9.1f  %-16s %s%n", r.modulo.nome, r.afinidade,
                    r.classe, r.onda == 0 ? "-" : String.valueOf(r.onda)));
        }
        for (int onda = 1; onda <= 2; onda++) {
            StringBuilder m = new StringBuilder();
            for (SelecaoModulosSuccessFactors.Resultado r : lista) {
                if (r.onda == onda) {
                    m.append(m.length() == 0 ? "" : ", ").append(r.modulo.nome);
                }
            }
            sb.append("\nONDA ").append(onda).append(": ").append(m.length() == 0 ? "-" : m);
        }
        sb.append("\n\nPor que cada módulo no escopo:\n");
        for (SelecaoModulosSuccessFactors.Resultado r : lista) {
            if (SelecaoModulosSuccessFactors.emEscopo(r)) {
                sb.append(" - ").append(r.modulo.nome).append(": ").append(r.justificativa).append("\n");
            }
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaPrincipal().setVisible(true));
    }
}
