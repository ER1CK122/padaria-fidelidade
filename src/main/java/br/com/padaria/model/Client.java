package br.com.padaria.model;

import java.util.Objects;

public class Client {
    private Integer id;
    private String name;
    private String cpf;
    private String phone;
    private int points;

    public Client() {}

    public Client(Integer id, String name, String cpf, String phone, int points) {
        this.id = id;
        this.name = name;
        this.cpf = cpf;
        this.phone = phone;
        this.points = points;
    }

    // getters and setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Client)) return false;
        Client client = (Client) o;
        return Objects.equals(id, client.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name + " - " + cpf + " (" + points + " pontos)";
    }
}
