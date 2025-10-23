package br.com.padaria.view;

import br.com.padaria.controller.RedeemController;
import br.com.padaria.model.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.util.List;

public class RedeemView extends JFrame {

    private final RedeemController controller = new RedeemController();
    private JComboBox<Client> comboClientes;
    private JComboBox<Product> comboProdutos;
    private JLabel lblClienteInfo;
    private JLabel lblProdutoInfo;
    private JLabel lblStatusResgate;
    private JButton btnResgatar;

    public RedeemView(JFrame parent) {
        setTitle("Troca de Pontos por Produtos");
        setSize(700, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(15, 15));

        try {
            initComponents();
            setupLayout();
            setupEvents();
            atualizarInformacoes();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao inicializar tela: " + e.getMessage(), 
                                        "Erro", JOptionPane.ERROR_MESSAGE);
            dispose();
        }
    }

    private void initComponents() throws Exception {
        // Carrega dados
        List<Client> clientes = controller.listarClientes();
        List<Product> produtosResgataveis = controller.listarProdutosResgataveis();

        if (clientes.isEmpty()) {
            throw new Exception("Não há clientes cadastrados. Cadastre pelo menos um cliente primeiro.");
        }
        if (produtosResgataveis.isEmpty()) {
            throw new Exception("Não há produtos resgatáveis disponíveis.\n" +
                              "Verifique se existem produtos marcados como 'resgatáveis' com estoque disponível.");
        }

        comboClientes = new JComboBox<>(clientes.toArray(new Client[0]));
        comboProdutos = new JComboBox<>(produtosResgataveis.toArray(new Product[0]));
        
        lblClienteInfo = new JLabel();
        lblProdutoInfo = new JLabel();
        lblStatusResgate = new JLabel();
        
        btnResgatar = new JButton("Resgatar Produto");
        btnResgatar.setFont(btnResgatar.getFont().deriveFont(Font.BOLD, 14f));
    }

    private void setupLayout() {
        // Painel principal com margem
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Painel de seleção
        JPanel selectionPanel = new JPanel(new GridBagLayout());
        selectionPanel.setBorder(BorderFactory.createTitledBorder("Seleção"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Cliente
        gbc.gridx = 0; gbc.gridy = 0;
        selectionPanel.add(new JLabel("Cliente:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        selectionPanel.add(comboClientes, gbc);

        // Produto
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        selectionPanel.add(new JLabel("Produto:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        selectionPanel.add(comboProdutos, gbc);

        // Painel de informações
        JPanel infoPanel = new JPanel(new GridLayout(3, 1, 5, 10));
        infoPanel.setBorder(BorderFactory.createTitledBorder("Informações"));
        
        lblClienteInfo.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        lblProdutoInfo.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        lblStatusResgate.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        infoPanel.add(lblClienteInfo);
        infoPanel.add(lblProdutoInfo);
        infoPanel.add(lblStatusResgate);

        // Painel de ação
        JPanel actionPanel = new JPanel(new FlowLayout());
        JButton btnCancelar = new JButton("Fechar");
        actionPanel.add(btnResgatar);
        actionPanel.add(Box.createHorizontalStrut(10));
        actionPanel.add(btnCancelar);

        // Layout principal
        mainPanel.add(selectionPanel, BorderLayout.NORTH);
        mainPanel.add(infoPanel, BorderLayout.CENTER);
        mainPanel.add(actionPanel, BorderLayout.SOUTH);
        
        add(mainPanel, BorderLayout.CENTER);

        // Eventos
        btnResgatar.addActionListener(e -> realizarResgate());
        btnCancelar.addActionListener(e -> dispose());
    }

    private void setupEvents() {
        // Atualiza informações quando cliente ou produto mudam
        comboClientes.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                atualizarInformacoes();
            }
        });
        
        comboProdutos.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                atualizarInformacoes();
            }
        });
    }

    private void atualizarInformacoes() {
        try {
            Client cliente = (Client) comboClientes.getSelectedItem();
            Product produto = (Product) comboProdutos.getSelectedItem();
            
            if (cliente == null || produto == null) {
                return;
            }

            // Busca dados atualizados
            Client clienteAtualizado = controller.buscarClientePorId(cliente.getId());
            Product produtoAtualizado = controller.buscarProdutoPorId(produto.getId());

            // Atualiza informações do cliente
            lblClienteInfo.setText(String.format(
                "<html><b>Cliente:</b> %s<br><b>Pontos disponíveis:</b> %d</html>",
                clienteAtualizado.getName(), clienteAtualizado.getPoints()
            ));

            // Atualiza informações do produto
            lblProdutoInfo.setText(String.format(
                "<html><b>Produto:</b> %s<br><b>Custo:</b> %d pontos<br><b>Estoque:</b> %d unidades</html>",
                produtoAtualizado.getName(), 
                produtoAtualizado.getPointsCost(),
                produtoAtualizado.getStock()
            ));

            // Verifica se pode resgatar
            String erro = controller.verificarResgate(clienteAtualizado, produtoAtualizado);
            if (erro == null) {
                lblStatusResgate.setText("<html><font color='green'><b>✓ Resgate disponível!</b></font><br>" +
                                       "Pontos restantes após resgate: " + 
                                       (clienteAtualizado.getPoints() - produtoAtualizado.getPointsCost()) + "</html>");
                btnResgatar.setEnabled(true);
            } else {
                lblStatusResgate.setText("<html><font color='red'><b>✗ " + erro + "</b></font></html>");
                btnResgatar.setEnabled(false);
            }

        } catch (Exception e) {
            lblStatusResgate.setText("<html><font color='red'><b>Erro ao verificar dados: " + e.getMessage() + "</b></font></html>");
            btnResgatar.setEnabled(false);
        }
    }

    private void realizarResgate() {
        try {
            Client cliente = (Client) comboClientes.getSelectedItem();
            Product produto = (Product) comboProdutos.getSelectedItem();

            // Busca dados atualizados antes do resgate
            Client clienteAtualizado = controller.buscarClientePorId(cliente.getId());
            Product produtoAtualizado = controller.buscarProdutoPorId(produto.getId());

            // Confirma resgate
            int confirm = JOptionPane.showConfirmDialog(this, 
                String.format("Confirmar resgate?\n\n" +
                            "Cliente: %s\n" +
                            "Produto: %s\n" +
                            "Custo: %d pontos\n" +
                            "Pontos atuais: %d\n" +
                            "Pontos após resgate: %d",
                            clienteAtualizado.getName(),
                            produtoAtualizado.getName(),
                            produtoAtualizado.getPointsCost(),
                            clienteAtualizado.getPoints(),
                            clienteAtualizado.getPoints() - produtoAtualizado.getPointsCost()),
                "Confirmar Resgate", 
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                boolean sucesso = controller.tentarResgatar(clienteAtualizado, produtoAtualizado);
                
                if (sucesso) {
                    JOptionPane.showMessageDialog(this, 
                        "Resgate realizado com sucesso!\n\n" +
                        "Produto: " + produtoAtualizado.getName() + "\n" +
                        "Pontos debitados: " + produtoAtualizado.getPointsCost() + "\n" +
                        "Estoque do produto foi atualizado.",
                        "Resgate Concluído", 
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    // Atualiza informações na tela
                    atualizarInformacoes();
                    
                    // Recarrega lista de produtos resgatáveis (caso algum tenha ficado sem estoque)
                    List<Product> produtosResgataveis = controller.listarProdutosResgataveis();
                    comboProdutos.setModel(new DefaultComboBoxModel<>(produtosResgataveis.toArray(new Product[0])));
                    
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Não foi possível realizar o resgate.\nVerifique os dados e tente novamente.", 
                        "Erro no Resgate", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Erro ao realizar resgate: " + ex.getMessage(), 
                "Erro", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
}
