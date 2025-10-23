package br.com.padaria.view;

import br.com.padaria.controller.SaleController;
import br.com.padaria.model.*;
import br.com.padaria.service.PointsService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class SaleView extends JFrame {

    private final SaleController controller = new SaleController();
    private JComboBox<Client> comboClientes;
    private JComboBox<Product> comboProdutos;
    private JTextField txtQtd;
    private JCheckBox chkPago;
    private DefaultTableModel modelItens;
    private JLabel lblTotal;
    private JLabel lblPontosGanhos;
    private List<SaleItem> itensVenda = new ArrayList<>();

    public SaleView(JFrame parent) {
        setTitle("Registrar Venda");
        setSize(900, 600);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        try {
            initComponents();
            setupLayout();
            setupEvents();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao inicializar tela: " + e.getMessage(), 
                                        "Erro", JOptionPane.ERROR_MESSAGE);
            dispose();
        }
    }

    private void initComponents() throws Exception {
        // Carrega dados
        List<Client> clientes = controller.listarClientes();
        List<Product> produtos = controller.listarProdutos();

        if (clientes.isEmpty()) {
            throw new Exception("Não há clientes cadastrados. Cadastre pelo menos um cliente primeiro.");
        }
        if (produtos.isEmpty()) {
            throw new Exception("Não há produtos cadastrados. Cadastre pelo menos um produto primeiro.");
        }

        comboClientes = new JComboBox<>(clientes.toArray(new Client[0]));
        comboProdutos = new JComboBox<>(produtos.toArray(new Product[0]));
        txtQtd = new JTextField("1", 5);
        chkPago = new JCheckBox("Venda paga (acumula pontos)", true);

        // Modelo da tabela de itens
        modelItens = new DefaultTableModel(
            new String[]{"Produto", "Qtd", "Preço Unit.", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        lblTotal = new JLabel("Total: R$ 0,00");
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 16f));
        
        lblPontosGanhos = new JLabel("Pontos a ganhar: 0");
        lblPontosGanhos.setFont(lblPontosGanhos.getFont().deriveFont(Font.ITALIC));
    }

    private void setupLayout() {
        // Painel superior - seleção de cliente
        JPanel clientPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        clientPanel.setBorder(BorderFactory.createTitledBorder("Cliente"));
        clientPanel.add(new JLabel("Cliente:"));
        clientPanel.add(comboClientes);

        // Painel de adição de produtos
        JPanel productPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        productPanel.setBorder(BorderFactory.createTitledBorder("Adicionar Produtos"));
        productPanel.add(new JLabel("Produto:"));
        productPanel.add(comboProdutos);
        productPanel.add(new JLabel("Quantidade:"));
        productPanel.add(txtQtd);
        
        JButton btnAddProduto = new JButton("Adicionar ao Carrinho");
        JButton btnRemoverItem = new JButton("Remover Item");
        productPanel.add(btnAddProduto);
        productPanel.add(btnRemoverItem);

        // Painel superior combinado
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(clientPanel, BorderLayout.NORTH);
        topPanel.add(productPanel, BorderLayout.SOUTH);

        // Tabela de itens
        JTable tableItens = new JTable(modelItens);
        tableItens.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollItens = new JScrollPane(tableItens);
        scrollItens.setBorder(BorderFactory.createTitledBorder("Itens da Venda"));

        // Painel inferior - total e finalização
        JPanel bottomPanel = new JPanel(new BorderLayout());
        
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalPanel.add(lblPontosGanhos);
        totalPanel.add(Box.createHorizontalStrut(20));
        totalPanel.add(lblTotal);
        
        JPanel actionPanel = new JPanel(new FlowLayout());
        actionPanel.add(chkPago);
        actionPanel.add(Box.createHorizontalStrut(20));
        JButton btnFinalizar = new JButton("Finalizar Venda");
        JButton btnCancelar = new JButton("Cancelar");
        actionPanel.add(btnFinalizar);
        actionPanel.add(btnCancelar);

        bottomPanel.add(totalPanel, BorderLayout.NORTH);
        bottomPanel.add(actionPanel, BorderLayout.SOUTH);

        // Layout principal
        add(topPanel, BorderLayout.NORTH);
        add(scrollItens, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Eventos
        btnAddProduto.addActionListener(e -> adicionarProduto());
        btnRemoverItem.addActionListener(e -> removerItem(tableItens.getSelectedRow()));
        btnFinalizar.addActionListener(e -> finalizarVenda());
        btnCancelar.addActionListener(e -> dispose());
    }

    private void setupEvents() {
        chkPago.addActionListener(e -> atualizarPontos());
    }

    private void adicionarProduto() {
        try {
            Product produto = (Product) comboProdutos.getSelectedItem();
            int quantidade = Integer.parseInt(txtQtd.getText().trim());

            if (quantidade <= 0) {
                JOptionPane.showMessageDialog(this, "Quantidade deve ser maior que zero!");
                return;
            }

            // Verifica estoque
            Product produtoAtualizado = controller.buscarProdutoPorId(produto.getId());
            if (produtoAtualizado.getStock() < quantidade) {
                JOptionPane.showMessageDialog(this, 
                    "Estoque insuficiente!\nDisponível: " + produtoAtualizado.getStock() + 
                    "\nSolicitado: " + quantidade);
                return;
            }

            // Verifica se produto já está na lista
            boolean produtoExiste = false;
            for (int i = 0; i < modelItens.getRowCount(); i++) {
                if (modelItens.getValueAt(i, 0).toString().equals(produto.getName())) {
                    int qtdExistente = (Integer) modelItens.getValueAt(i, 1);
                    int novaQtd = qtdExistente + quantidade;
                    
                    if (produtoAtualizado.getStock() < novaQtd) {
                        JOptionPane.showMessageDialog(this, 
                            "Estoque insuficiente para quantidade total!\nDisponível: " + produtoAtualizado.getStock() + 
                            "\nJá no carrinho: " + qtdExistente + "\nTentando adicionar: " + quantidade);
                        return;
                    }
                    
                    // Atualiza quantidade e subtotal
                    modelItens.setValueAt(novaQtd, i, 1);
                    BigDecimal novoSubtotal = produto.getPrice().multiply(BigDecimal.valueOf(novaQtd));
                    modelItens.setValueAt(novoSubtotal, i, 3);
                    
                    // Atualiza lista de itens
                    for (SaleItem item : itensVenda) {
                        if (item.getProduct().getId().equals(produto.getId())) {
                            item.setQuantity(novaQtd);
                            break;
                        }
                    }
                    
                    produtoExiste = true;
                    break;
                }
            }

            if (!produtoExiste) {
                BigDecimal subtotal = produto.getPrice().multiply(BigDecimal.valueOf(quantidade));
                
                // Adiciona na tabela
                modelItens.addRow(new Object[]{
                    produto.getName(),
                    quantidade,
                    produto.getPrice(),
                    subtotal
                });
                
                // Adiciona na lista de itens
                SaleItem item = new SaleItem(null, produto, quantidade, produto.getPrice());
                itensVenda.add(item);
            }

            atualizarTotal();
            txtQtd.setText("1");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantidade deve ser um número válido!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage());
        }
    }

    private void removerItem(int selectedRow) {
        if (selectedRow >= 0) {
            modelItens.removeRow(selectedRow);
            itensVenda.remove(selectedRow);
            atualizarTotal();
        } else {
            JOptionPane.showMessageDialog(this, "Selecione um item para remover!");
        }
    }

    private void atualizarTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (SaleItem item : itensVenda) {
            total = total.add(item.getSubtotal());
        }
        
        lblTotal.setText("Total: R$ " + total);
        atualizarPontos();
    }

    private void atualizarPontos() {
        if (chkPago.isSelected()) {
            BigDecimal total = BigDecimal.ZERO;
            for (SaleItem item : itensVenda) {
                total = total.add(item.getSubtotal());
            }
            int pontos = PointsService.calculatePoints(total);
            lblPontosGanhos.setText("Pontos a ganhar: " + pontos);
        } else {
            lblPontosGanhos.setText("Pontos a ganhar: 0 (venda não paga)");
        }
    }

    private void finalizarVenda() {
        if (itensVenda.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Adicione pelo menos um produto à venda!");
            return;
        }

        try {
            Client cliente = (Client) comboClientes.getSelectedItem();
            boolean pago = chkPago.isSelected();

            int confirm = JOptionPane.showConfirmDialog(this, 
                "Confirmar venda?\n" +
                "Cliente: " + cliente.getName() + "\n" +
                "Total: " + lblTotal.getText() + "\n" +
                "Status: " + (pago ? "Paga" : "Não paga") + "\n" +
                (pago ? lblPontosGanhos.getText() : ""),
                "Confirmar Venda", 
                JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                controller.registrarVenda(cliente, itensVenda, pago);
                
                JOptionPane.showMessageDialog(this, 
                    "Venda registrada com sucesso!\n" +
                    (pago ? "Pontos creditados na conta do cliente." : ""));
                
                dispose();
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao registrar venda: " + ex.getMessage(), 
                                        "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
