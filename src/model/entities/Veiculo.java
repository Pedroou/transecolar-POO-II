package model.entities;

public class Veiculo {

    // Chave primária no banco (classe WRAPPER Long: pode ser null antes de salvar)
    private Long id;

    private String placa;
    private String modelo;
    private Integer capacidade; // wrapper class

    public Veiculo() {
    }

    public Veiculo(String placa, String modelo, Integer capacidade) {
        this.placa = placa;
        this.modelo = modelo;
        this.capacidade = capacidade;
    }

    // Getters e Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public Integer getCapacidade() {
        return capacidade;
    }

    public void setCapacidade(Integer capacidade) {
        this.capacidade = capacidade;
    }

    @Override
    public String toString() {
        return modelo + " - " + placa;
    }
}