package br.com.padaria;

import br.com.padaria.dao.DBConnection;
import java.sql.Connection;

public class TestConnection {
    public static void main(String[] args) {
        System.out.println("=== TESTE DE CONEXÃO POSTGRESQL ===");
        
        try {
            System.out.println("Tentando conectar ao banco...");
            Connection conn = DBConnection.getConnection();
            
            if (conn != null && !conn.isClosed()) {
                System.out.println("✅ CONEXÃO ESTABELECIDA COM SUCESSO!");
                System.out.println("Banco: " + conn.getCatalog());
                System.out.println("URL: " + conn.getMetaData().getURL());
                conn.close();
                System.out.println("✅ Conexão fechada corretamente.");
            }
            
        } catch (Exception e) {
            System.out.println("❌ ERRO DE CONEXÃO:");
            System.out.println("Mensagem: " + e.getMessage());
            System.out.println();
            System.out.println("POSSÍVEIS SOLUÇÕES:");
            System.out.println("1. Verifique se PostgreSQL está rodando");
            System.out.println("2. Confirme a senha em application.properties");
            System.out.println("3. Verifique se o banco 'padaria' existe");
            System.out.println("4. Teste com: psql -U postgres -d padaria");
        }
    }
}
