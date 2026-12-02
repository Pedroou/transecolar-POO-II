package model.entities;

public class Endereco {

    // Chave primária no banco (classe WRAPPER Long: pode ser null antes de salvar)
    private Long id;

    private String rua;
    private String numero;
    private String bairro;
    private String cidade;
    private String cep;
    private String referencia;

    public Endereco() {
    }

    public Endereco(String rua, String numero, String bairro,
                     String cidade, String cep, String referencia) {

        this.rua = rua;
        this.numero = numero;
        this.bairro = bairro;
        this.cidade = cidade;
        this.cep = cep;
        this.referencia = referencia;
    }

    // Getters e Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRua() {
        return rua;
    }

    public void setRua(String rua) {
        this.rua = rua;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    public String getReferencia() {
        return referencia;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }

    @Override
    public String toString() {
        return rua + ", " + numero + " - " +
               bairro + " - " + cidade;
    }
}