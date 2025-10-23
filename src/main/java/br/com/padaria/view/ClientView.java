package br.com.padaria.view;

import br.com.padaria.controller.ClientController;
import br.com.padaria.model.Client;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ClientView extends JFrame {

    private final ClientController controller = new ClientController();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Nome", "CPF", "Telefone", "Pontos"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; // Tabela somente leitura
        }
    };

    private final JTable table = new JTable(tableModel);
    private JTextField txtNome;
    private JTextField txtCpf;
    private JTextField txtTelefone;
    private JTextField txtPontos;

    public ClientView(JFrame parent) {
        setTitle("Gerenciar Clientes");
        setSize(800, 600);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        initComponents();
        setupLayout();
        setupEvents();
        loadTable();
    }

    private void initComponents() {
        txtNome = new JTextField(20);
        txtCpf = new JTextField(15);
        txtTelefone = new JTextField(15);
        txtPontos = new JTextField(8);
        txtPontos.setEditable(false); // Pontos não são editáveis diretamente
        
        // Configurações da tabela
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
    }

    private void setupLayout() {
        // Painel superior - formulário
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Cadastro de Cliente"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Linha 1
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Nome:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        formPanel.add(txtNome, gbc);

        // Linha 2
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        formPanel.add(new JLabel("CPF:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtCpf, gbc);
        
        gbc.gridx = 2;
        formPanel.add(new JLabel("Telefone:"), gbc);
        gbc.gridx = 3;
        formPanel.add(txtTelefone, gbc);

        // Linha 3 - Pontos (somente leitura)
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Pontos:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtPontos, gbc);
        
        gbc.gridx = 2; gbc.gridwidth = 2;
        JLabel lblInfo = new JLabel("(Pontos são atualizados automaticamente nas vendas)");
        lblInfo.setFont(lblInfo.getFont().deriveFont(Font.ITALIC, 11f));
        formPanel.add(lblInfo, gbc);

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
        btnAdd.addActionListener(e -> addClient());
        btnUpdate.addActionListener(e -> updateClient());
        btnDelete.addActionListener(e -> deleteClient());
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
    }

    private void populateForm(int row) {
        txtNome.setText((String) tableModel.getValueAt(row, 1));
        txtCpf.setText((String) tableModel.getValueAt(row, 2));
        txtTelefone.setText((String) tableModel.getValueAt(row, 3));
        txtPontos.setText(tableModel.getValueAt(row, 4).toString());
    }

    private void addClient() {
        try {
            String nome = txtNome.getText().trim();
            String cpf = txtCpf.getText().trim();
            String telefone = txtTelefone.getText().trim();

            controller.addClient(nome, cpf, telefone);
            loadTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Cliente adicionado com sucesso!");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateClient() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente para atualizar!");
            return;
        }

        try {
            int id = (Integer) tableModel.getValueAt(selectedRow, 0);
            String nome = txtNome.getText().trim();
            String cpf = txtCpf.getText().trim();
            String telefone = txtTelefone.getText().trim();
            int pontos = Integer.parseInt(txtPontos.getText());

            Client client = new Client(id, nome, cpf, telefone, pontos);
            controller.updateClient(client);
            loadTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Cliente atualizado com sucesso!");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Valor de pontos inválido!", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteClient() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente para excluir!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, 
            "Tem certeza que deseja excluir este cliente?\n" +
            "Esta ação não pode ser desfeita e pode afetar vendas existentes.", 
            "Confirmar Exclusão", 
            JOptionPane.YES_NO_OPTION, 
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int id = (Integer) tableModel.getValueAt(selectedRow, 0);
                controller.deleteClient(id);
                loadTable();
                clearForm();
                JOptionPane.showMessageDialog(this, "Cliente excluído com sucesso!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearForm() {
        txtNome.setText("");
        txtCpf.setText("");
        txtTelefone.setText("");
        txtPontos.setText("0");
        table.clearSelection();
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        try {
            List<Client> clients = controller.listClients();
            for (Client c : clients) {
                tableModel.addRow(new Object[]{
                        c.getId(),
                        c.getName(),
                        c.getCpf(),
                        c.getPhone(),
                        c.getPoints()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar clientes: " + e.getMessage(), 
                                        "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
