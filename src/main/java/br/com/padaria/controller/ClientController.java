package br.com.padaria.controller;

import br.com.padaria.dao.ClientDAO;
import br.com.padaria.model.Client;
import java.sql.SQLException;
import java.util.List;

public class ClientController {
    private final ClientDAO clientDAO = new ClientDAO();

    public void addClient(String name, String cpf, String phone) throws SQLException {
        // Validações
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do cliente é obrigatório");
        }
        if (cpf == null || cpf.trim().isEmpty()) {
            throw new IllegalArgumentException("CPF do cliente é obrigatório");
        }

        // Verifica se CPF já existe
        if (clientDAO.findByCpf(cpf.trim()) != null) {
            throw new IllegalArgumentException("CPF já cadastrado no sistema");
        }

        Client c = new Client(null, name.trim(), cpf.trim(), phone != null ? phone.trim() : "", 0);
        clientDAO.insert(c);
    }

    public List<Client> listClients() throws SQLException {
        return clientDAO.findAll();
    }

    public Client findClientById(int id) throws SQLException {
        return clientDAO.findById(id);
    }

    public Client findClientByCpf(String cpf) throws SQLException {
        return clientDAO.findByCpf(cpf);
    }

    public void updateClient(Client client) throws SQLException {
        if (client.getId() == null) {
            throw new IllegalArgumentException("ID do cliente é obrigatório para atualização");
        }
        clientDAO.update(client);
    }

    public void deleteClient(int id) throws SQLException {
        clientDAO.delete(id);
    }

    public void updatePoints(int clientId, int newPoints) throws SQLException {
        if (newPoints < 0) {
            throw new IllegalArgumentException("Pontos não podem ser negativos");
        }
        clientDAO.updatePoints(clientId, newPoints);
    }
}
