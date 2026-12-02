package model.entities;

public class Motorista {

    // Chave primária no banco (classe WRAPPER Long: pode ser null antes de salvar)
    private Long id;

    private String nome;
    private String telefone;
    private String cnh;

    public Motorista() {
    }

    public Motorista(String nome, String telefone, String cnh) {
        this.nome = nome;
        this.telefone = telefone;
        this.cnh = cnh;
    }

    // Getters e Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getCnh() {
        return cnh;
    }

    public void setCnh(String cnh) {
        this.cnh = cnh;
    }

    @Override
    public String toString() {
        return nome;
    }
}