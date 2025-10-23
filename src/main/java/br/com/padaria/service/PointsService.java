package br.com.padaria.service;

import br.com.padaria.model.Client;
import br.com.padaria.model.Product;
import java.math.BigDecimal;

public class PointsService {

    /**
     * Calcula pontos baseado no valor total da compra.
     * Regra: 1 ponto a cada R$ 10,00 (floor)
     */
    public static int calculatePoints(BigDecimal totalValue) {
        return totalValue.divide(new BigDecimal("10")).intValue();
    }

    /**
     * Calcula pontos baseado no valor total da compra (double).
     */
    public static int calculatePoints(double totalValue) {
        return (int) (totalValue / 10);
    }

    /**
     * Verifica se um cliente pode resgatar um produto.
     */
    public static boolean canRedeem(Client client, Product product) {
        if (!product.isRedeemable()) return false;
        if (product.getStock() <= 0) return false;
        if (product.getPointsCost() == null) return false;
        return client.getPoints() >= product.getPointsCost();
    }

    /**
     * Calcula quantos pontos sobraram após um resgate.
     */
    public static int calculateRemainingPoints(Client client, Product product) {
        if (!canRedeem(client, product)) {
            return client.getPoints();
        }
        return client.getPoints() - product.getPointsCost();
    }
}
