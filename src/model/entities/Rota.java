package model.entities;

import java.util.ArrayList;
import java.util.List;

public class Rota {

    // Chave primária no banco (classe WRAPPER Long: pode ser null antes de salvar)
    private Long id;

    private String codigo;
    private String nome;
    private String horarioSaida;

    private Motorista motorista;
    private Veiculo veiculo;

    private List<Aluno> alunos;

    public Rota() {
        alunos = new ArrayList<>();
    }

    public Rota(String codigo, String nome,
                String horarioSaida,
                Motorista motorista,
                Veiculo veiculo) {

        this.codigo = codigo;
        this.nome = nome;
        this.horarioSaida = horarioSaida;
        this.motorista = motorista;
        this.veiculo = veiculo;
        this.alunos = new ArrayList<>();
    }

    // Getters e Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getHorarioSaida() {
        return horarioSaida;
    }

    public void setHorarioSaida(String horarioSaida) {
        this.horarioSaida = horarioSaida;
    }

    public Motorista getMotorista() {
        return motorista;
    }

    public void setMotorista(Motorista motorista) {
        this.motorista = motorista;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public void setVeiculo(Veiculo veiculo) {
        this.veiculo = veiculo;
    }

    public List<Aluno> getAlunos() {
        return alunos;
    }

    public void setAlunos(List<Aluno> alunos) {
        this.alunos = alunos;
    }

    @Override
    public String toString() {
        return "Rota{" +
                "codigo='" + codigo + '\'' +
                ", nome='" + nome + '\'' +
                ", horarioSaida='" + horarioSaida + '\'' +
                ", alunos=" + alunos.size() +
                '}';
    }
}