package br.com.padaria.view;

import br.com.padaria.controller.HistoryController;
import br.com.padaria.model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HistoryView extends JFrame {

    private final HistoryController controller = new HistoryController();
    private JList<Client> clientList;
    private DefaultTableModel salesTableModel;
    private DefaultTableModel itemsTableModel;
    private JTable salesTable;
    private JTable itemsTable;
    private JLabel lblClientInfo;
    private JLabel lblStats;

    public HistoryView(JFrame parent) {
        setTitle("Histórico de Compras dos Clientes");
        setSize(1200, 700);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        try {
            initComponents();
            setupLayout();
            setupEvents();
            loadClients();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao inicializar tela: " + e.getMessage(), 
                                        "Erro", JOptionPane.ERROR_MESSAGE);
            dispose();
        }
    }

    private void initComponents() {
        // Lista de clientes
        clientList = new JList<>();
        clientList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        clientList.setCellRenderer(new ClientListCellRenderer());

        // Modelo da tabela de vendas
        salesTableModel = new DefaultTableModel(
            new String[]{"ID", "Data/Hora", "Total", "Status", "Pontos Ganhos"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        salesTable = new JTable(salesTableModel);
        salesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Modelo da tabela de itens da venda
        itemsTableModel = new DefaultTableModel(
            new String[]{"Produto", "Quantidade", "Preço Unit.", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        itemsTable = new JTable(itemsTableModel);
        itemsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Labels informativos
        lblClientInfo = new JLabel(" ");
        lblClientInfo.setFont(lblClientInfo.getFont().deriveFont(Font.BOLD, 14f));
        lblClientInfo.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        lblStats = new JLabel(" ");
        lblStats.setFont(lblStats.getFont().deriveFont(Font.ITALIC, 12f));
        lblStats.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
    }

    private void setupLayout() {
        // Painel esquerdo - Lista de clientes
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(BorderFactory.createTitledBorder("Clientes"));
        leftPanel.setPreferredSize(new Dimension(250, 0));
        leftPanel.add(new JScrollPane(clientList), BorderLayout.CENTER);

        // Painel direito superior - Informações do cliente
        JPanel clientInfoPanel = new JPanel(new BorderLayout());
        clientInfoPanel.setBorder(BorderFactory.createTitledBorder("Informações do Cliente"));
        clientInfoPanel.add(lblClientInfo, BorderLayout.NORTH);
        clientInfoPanel.add(lblStats, BorderLayout.CENTER);

        // Painel direito centro - Tabela de vendas
        JPanel salesPanel = new JPanel(new BorderLayout());
        salesPanel.setBorder(BorderFactory.createTitledBorder("Histórico de Compras"));
        JScrollPane salesScroll = new JScrollPane(salesTable);
        salesScroll.setPreferredSize(new Dimension(0, 200));
        salesPanel.add(salesScroll, BorderLayout.CENTER);

        // Painel direito inferior - Detalhes da venda selecionada
        JPanel itemsPanel = new JPanel(new BorderLayout());
        itemsPanel.setBorder(BorderFactory.createTitledBorder("Itens da Compra Selecionada"));
        JScrollPane itemsScroll = new JScrollPane(itemsTable);
        itemsScroll.setPreferredSize(new Dimension(0, 150));
        itemsPanel.add(itemsScroll, BorderLayout.CENTER);

        // Painel direito completo
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.add(clientInfoPanel, BorderLayout.NORTH);
        rightPanel.add(salesPanel, BorderLayout.CENTER);
        rightPanel.add(itemsPanel, BorderLayout.SOUTH);

        // Layout principal
        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);

        // Painel de controle
        JPanel controlPanel = new JPanel(new FlowLayout());
        JButton btnRefresh = new JButton("Atualizar");
        JButton btnClose = new JButton("Fechar");
        controlPanel.add(btnRefresh);
        controlPanel.add(btnClose);
        add(controlPanel, BorderLayout.SOUTH);

        // Eventos dos botões
        btnRefresh.addActionListener(e -> {
            try {
                loadClients();
                clearRightPanel();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao atualizar: " + ex.getMessage());
            }
        });
        btnClose.addActionListener(e -> dispose());
    }

    private void setupEvents() {
        // Evento de seleção de cliente
        clientList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Client selectedClient = clientList.getSelectedValue();
                if (selectedClient != null) {
                    loadClientHistory(selectedClient);
                }
            }
        });

        // Evento de seleção de venda
        salesTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    int selectedRow = salesTable.getSelectedRow();
                    if (selectedRow >= 0) {
                        loadSaleItems(selectedRow);
                    }
                }
            }
        });
    }

    private void loadClients() throws SQLException {
        List<Client> clients = controller.listarClientes();
        DefaultListModel<Client> model = new DefaultListModel<>();
        for (Client client : clients) {
            model.addElement(client);
        }
        clientList.setModel(model);
    }

    private void loadClientHistory(Client client) {
        try {
            // Carregar histórico de vendas
            List<Sale> sales = controller.buscarHistoricoCliente(client.getId());
            
            // Atualizar informações do cliente
            Client currentClient = controller.buscarClientePorId(client.getId());
            lblClientInfo.setText(String.format(
                "<html><b>%s</b><br>CPF: %s | Telefone: %s<br><b>Pontos Atuais: %d</b></html>",
                currentClient.getName(), 
                currentClient.getCpf(),
                currentClient.getPhone() != null ? currentClient.getPhone() : "Não informado",
                currentClient.getPoints()
            ));

            // Calcular e exibir estatísticas
            HistoryController.ClientStats stats = controller.calcularEstatisticasCliente(client.getId());
            lblStats.setText(String.format(
                "<html>Total de Compras: <b>%d</b> | Compras Pagas: <b>%d</b><br>" +
                "Total Gasto: <b>R$ %.2f</b> | Total de Pontos Ganhos: <b>%d</b></html>",
                stats.totalCompras,
                stats.comprasPagas,
                stats.totalGasto,
                stats.totalPontosGanhos
            ));

            // Atualizar tabela de vendas
            salesTableModel.setRowCount(0);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            
            for (Sale sale : sales) {
                int pontosGanhos = sale.isPaid() ? 
                    br.com.padaria.service.PointsService.calculatePoints(sale.getTotal()) : 0;
                
                salesTableModel.addRow(new Object[]{
                    sale.getId(),
                    sale.getCreatedAt().format(formatter),
                    String.format("R$ %.2f", sale.getTotal()),
                    sale.isPaid() ? "Paga" : "Não Paga",
                    pontosGanhos + " pts"
                });
            }

            // Limpar tabela de itens
            itemsTableModel.setRowCount(0);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar histórico: " + e.getMessage(), 
                                        "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSaleItems(int selectedRow) {
        try {
            // Pegar ID da venda selecionada
            int saleId = (Integer) salesTableModel.getValueAt(selectedRow, 0);
            
            // Buscar detalhes da venda
            br.com.padaria.dao.SaleDAO saleDAO = new br.com.padaria.dao.SaleDAO();
            Sale sale = saleDAO.findById(saleId);
            
            // Atualizar tabela de itens
            itemsTableModel.setRowCount(0);
            if (sale != null && sale.getItems() != null) {
                for (SaleItem item : sale.getItems()) {
                    itemsTableModel.addRow(new Object[]{
                        item.getProduct().getName(),
                        item.getQuantity(),
                        String.format("R$ %.2f", item.getUnitPrice()),
                        String.format("R$ %.2f", item.getSubtotal())
                    });
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar itens da venda: " + e.getMessage(), 
                                        "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearRightPanel() {
        lblClientInfo.setText(" ");
        lblStats.setText(" ");
        salesTableModel.setRowCount(0);
        itemsTableModel.setRowCount(0);
    }

    // Renderer customizado para a lista de clientes
    private static class ClientListCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            if (value instanceof Client) {
                Client client = (Client) value;
                setText(String.format("<html><b>%s</b><br><small>CPF: %s | %d pts</small></html>", 
                       client.getName(), client.getCpf(), client.getPoints()));
            }
            
            return this;
        }
    }
}
