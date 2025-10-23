package br.com.padaria.view;

import br.com.padaria.controller.ProductController;
import br.com.padaria.model.Product;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class ProductView extends JFrame {

    private final ProductController controller = new ProductController();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Nome", "Tipo", "Preço", "Estoque", "Resgatável", "Pts"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; // Tabela somente leitura
        }
    };

    private final JTable table = new JTable(tableModel);
    private JTextField txtNome;
    private JTextField txtTipo;
    private JTextField txtPreco;
    private JTextField txtEstoque;
    private JCheckBox chkResgatavel;
    private JTextField txtPts;

    public ProductView(JFrame parent) {
        setTitle("Gerenciar Produtos");
        setSize(800, 600);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        initComponents();
        setupLayout();
        setupEvents();
        loadTable();
    }

    private void initComponents() {
        txtNome = new JTextField(15);
        txtTipo = new JTextField(10);
        txtPreco = new JTextField(8);
        txtEstoque = new JTextField(8);
        chkResgatavel = new JCheckBox("Resgatável");
        txtPts = new JTextField(8);
        
        // Configurações da tabela
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
    }

    private void setupLayout() {
        // Painel superior - formulário
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Cadastro de Produto"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Linha 1
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Nome:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtNome, gbc);
        
        gbc.gridx = 2;
        formPanel.add(new JLabel("Tipo:"), gbc);
        gbc.gridx = 3;
        formPanel.add(txtTipo, gbc);

        // Linha 2
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Preço:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtPreco, gbc);
        
        gbc.gridx = 2;
        formPanel.add(new JLabel("Estoque:"), gbc);
        gbc.gridx = 3;
        formPanel.add(txtEstoque, gbc);

        // Linha 3
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(chkResgatavel, gbc);
        
        gbc.gridx = 1;
        formPanel.add(new JLabel("Custo em Pts:"), gbc);
        gbc.gridx = 2;
        formPanel.add(txtPts, gbc);

        // Painel de botões
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton btnAdd = new JButton("Adicionar");
        JButton btnUpdate = new JButton("Atualizar");
        JButton btnDelete = new JButton("Excluir");
        JButton btnClear = new JButton("Limpar");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);

        // Layout principal
        add(formPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Eventos dos botões
        btnAdd.addActionListener(e -> addProduct());
        btnUpdate.addActionListener(e -> updateProduct());
        btnDelete.addActionListener(e -> deleteProduct());
        btnClear.addActionListener(e -> clearForm());
    }

    private void setupEvents() {
        // Seleção na tabela preenche o formulário
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    populateForm(selectedRow);
                }
            }
        });

        // Checkbox resgatável habilita/desabilita campo de pontos
        chkResgatavel.addActionListener(e -> txtPts.setEnabled(chkResgatavel.isSelected()));
    }

    private void populateForm(int row) {
        txtNome.setText((String) tableModel.getValueAt(row, 1));
        txtTipo.setText((String) tableModel.getValueAt(row, 2));
        txtPreco.setText(tableModel.getValueAt(row, 3).toString());
        txtEstoque.setText(tableModel.getValueAt(row, 4).toString());
        chkResgatavel.setSelected((Boolean) tableModel.getValueAt(row, 5));
        Object pts = tableModel.getValueAt(row, 6);
        txtPts.setText(pts != null ? pts.toString() : "");
        txtPts.setEnabled(chkResgatavel.isSelected());
    }

    private void addProduct() {
        try {
            String nome = txtNome.getText().trim();
            String tipo = txtTipo.getText().trim();
            BigDecimal preco = new BigDecimal(txtPreco.getText().trim());
            int estoque = Integer.parseInt(txtEstoque.getText().trim());
            boolean resgatavel = chkResgatavel.isSelected();
            Integer pontos = null;
            
            if (resgatavel && !txtPts.getText().trim().isEmpty()) {
                pontos = Integer.parseInt(txtPts.getText().trim());
            }

            controller.addProduct(nome, tipo, preco, estoque, resgatavel, pontos);
            loadTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Produto adicionado com sucesso!");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Valores numéricos inválidos!", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateProduct() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um produto para atualizar!");
            return;
        }

        try {
            int id = (Integer) tableModel.getValueAt(selectedRow, 0);
            String nome = txtNome.getText().trim();
            String tipo = txtTipo.getText().trim();
            BigDecimal preco = new BigDecimal(txtPreco.getText().trim());
            int estoque = Integer.parseInt(txtEstoque.getText().trim());
            boolean resgatavel = chkResgatavel.isSelected();
            Integer pontos = null;
            
            if (resgatavel && !txtPts.getText().trim().isEmpty()) {
                pontos = Integer.parseInt(txtPts.getText().trim());
            }

            Product product = new Product(id, nome, preco, tipo, estoque, resgatavel, pontos);
            controller.updateProduct(product);
            loadTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Produto atualizado com sucesso!");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Valores numéricos inválidos!", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteProduct() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um produto para excluir!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, 
            "Tem certeza que deseja excluir este produto?", 
            "Confirmar Exclusão", 
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int id = (Integer) tableModel.getValueAt(selectedRow, 0);
                controller.deleteProduct(id);
                loadTable();
                clearForm();
                JOptionPane.showMessageDialog(this, "Produto excluído com sucesso!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearForm() {
        txtNome.setText("");
        txtTipo.setText("");
        txtPreco.setText("");
        txtEstoque.setText("");
        chkResgatavel.setSelected(false);
        txtPts.setText("");
        txtPts.setEnabled(false);
        table.clearSelection();
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        try {
            List<Product> products = controller.listProducts();
            for (Product p : products) {
                tableModel.addRow(new Object[]{
                        p.getId(),
                        p.getName(),
                        p.getType(),
                        p.getPrice(),
                        p.getStock(),
                        p.isRedeemable(),
                        p.getPointsCost()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar produtos: " + e.getMessage(), 
                                        "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
