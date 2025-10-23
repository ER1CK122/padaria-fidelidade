package br.com.padaria.view;

import javax.swing.*;
import java.awt.*;

public class MainView extends JFrame {

    public MainView() {
        setTitle("Padaria Fidelidade - Sistema de Gestão");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Define o Look and Feel do sistema
        try {
            UIManager.setLookAndFeel(UIManager.getLookAndFeel());
        } catch (Exception e) {
            // Ignora erro e usa o padrão
        }

        // Cria menu
        JMenuBar menuBar = new JMenuBar();
        
        // Menu Cadastros
        JMenu menuCadastros = new JMenu("Cadastros");
        JMenuItem menuProdutos = new JMenuItem("Produtos");
        JMenuItem menuClientes = new JMenuItem("Clientes");
        
        menuCadastros.add(menuProdutos);
        menuCadastros.add(menuClientes);
        
        // Menu Operações
        JMenu menuOperacoes = new JMenu("Operações");
        JMenuItem menuVenda = new JMenuItem("Registrar Venda");
        JMenuItem menuResgate = new JMenuItem("Trocar Pontos");
        
        menuOperacoes.add(menuVenda);
        menuOperacoes.add(menuResgate);
        
        // Menu Relatórios
        JMenu menuRelatorios = new JMenu("Relatórios");
        JMenuItem menuHistorico = new JMenuItem("Histórico de Compras");
        
        menuRelatorios.add(menuHistorico);
        
        menuBar.add(menuCadastros);
        menuBar.add(menuOperacoes);
        menuBar.add(menuRelatorios);
        setJMenuBar(menuBar);

        // Layout principal
        setLayout(new BorderLayout());
        
        // Painel central com informações
        JPanel centralPanel = new JPanel(new BorderLayout());
        centralPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("Sistema de Gestão de Padaria com Programa de Fidelidade", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        
        JTextArea infoArea = new JTextArea();
        infoArea.setEditable(false);
        infoArea.setOpaque(false);
        infoArea.setText(
            "Bem-vindo ao sistema da Padaria Fidelidade!\n\n" +
            "Funcionalidades disponíveis:\n\n" +
            "• CADASTROS\n" +
            "  - Gerenciar Produtos: Cadastrar, editar e controlar estoque\n" +
            "  - Gerenciar Clientes: Cadastrar e acompanhar pontos de fidelidade\n\n" +
             "• OPERAÇÕES\n" +
             "  - Registrar Venda: Processar vendas e acumular pontos\n" +
             "  - Trocar Pontos: Resgatar produtos com pontos acumulados\n\n" +
             "• RELATÓRIOS\n" +
             "  - Histórico de Compras: Consultar compras de cada cliente\n\n" +
            "REGRAS DO PROGRAMA DE FIDELIDADE:\n" +
            "• 1 ponto a cada R$ 10,00 em compras pagas\n" +
            "• Produtos resgatáveis podem ser trocados por pontos\n" +
            "• Pontos são atualizados automaticamente nas vendas\n\n" +
            "Use o menu acima para navegar pelas funcionalidades."
        );
        infoArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        
        centralPanel.add(titleLabel, BorderLayout.NORTH);
        centralPanel.add(infoArea, BorderLayout.CENTER);
        
        add(centralPanel, BorderLayout.CENTER);
        
        // Status bar
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel statusLabel = new JLabel("Sistema pronto para uso");
        statusPanel.add(statusLabel);
        add(statusPanel, BorderLayout.SOUTH);

        // Ações dos menus
        menuProdutos.addActionListener(e -> openProductView());
        menuClientes.addActionListener(e -> openClientView());
        menuVenda.addActionListener(e -> openSaleView());
        menuResgate.addActionListener(e -> openRedeemView());
        menuHistorico.addActionListener(e -> openHistoryView());
    }
    
    private void openProductView() {
        try {
            new ProductView(this).setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao abrir tela de produtos: " + e.getMessage(), 
                                        "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void openClientView() {
        try {
            new ClientView(this).setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao abrir tela de clientes: " + e.getMessage(), 
                                        "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void openSaleView() {
        try {
            new SaleView(this).setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao abrir tela de vendas: " + e.getMessage(), 
                                        "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void openRedeemView() {
        try {
            new RedeemView(this).setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao abrir tela de resgate: " + e.getMessage(), 
                                        "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void openHistoryView() {
        try {
            new HistoryView(this).setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao abrir histórico de compras: " + e.getMessage(), 
                                        "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainView().setVisible(true);
        });
    }
}
