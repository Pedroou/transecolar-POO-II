package model.entities;

import java.time.LocalDate;
import model.enums.StatusAluno;
import model.enums.TurnoEscolar;

public class Aluno {

    // Chave primária no banco (classe WRAPPER Long: pode ser null antes de salvar)
    private Long id;

    private String nome;
    private LocalDate dataNascimento;
    private String responsavel;
    private String telefone;
    private String escola;
    private String necessidadesEspeciais;

    private TurnoEscolar turno;
    private StatusAluno status;

    private Endereco endereco;

    public Aluno() {
    }

    public Aluno(String nome, LocalDate dataNascimento, String responsavel,
                 String telefone, String escola,
                 String necessidadesEspeciais,
                 TurnoEscolar turno, StatusAluno status,
                 Endereco endereco) {

        this.nome = nome;
        this.dataNascimento = dataNascimento;
        this.responsavel = responsavel;
        this.telefone = telefone;
        this.escola = escola;
        this.necessidadesEspeciais = necessidadesEspeciais;
        this.turno = turno;
        this.status = status;
        this.endereco = endereco;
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

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getResponsavel() {
        return responsavel;
    }

    public void setResponsavel(String responsavel) {
        this.responsavel = responsavel;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEscola() {
        return escola;
    }

    public void setEscola(String escola) {
        this.escola = escola;
    }

    public String getNecessidadesEspeciais() {
        return necessidadesEspeciais;
    }

    public void setNecessidadesEspeciais(String necessidadesEspeciais) {
        this.necessidadesEspeciais = necessidadesEspeciais;
    }

    public TurnoEscolar getTurno() {
        return turno;
    }

    public void setTurno(TurnoEscolar turno) {
        this.turno = turno;
    }

    public StatusAluno getStatus() {
        return status;
    }

    public void setStatus(StatusAluno status) {
        this.status = status;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public void setEndereco(Endereco endereco) {
        this.endereco = endereco;
    }

    // =====================================================
    // PADRÃO CRIACIONAL: BUILDER (implementado como CLASSE INTERNA estática)
    // Permite montar um Aluno passo a passo, de forma legível:
    // Aluno a = new Aluno.Builder().nome("Ana").escola("X").build();
    // =====================================================
    public static class Builder {

        private final Aluno aluno = new Aluno();

        public Builder id(Long id) { aluno.setId(id); return this; }
        public Builder nome(String v) { aluno.setNome(v); return this; }
        public Builder dataNascimento(LocalDate v) { aluno.setDataNascimento(v); return this; }
        public Builder responsavel(String v) { aluno.setResponsavel(v); return this; }
        public Builder telefone(String v) { aluno.setTelefone(v); return this; }
        public Builder escola(String v) { aluno.setEscola(v); return this; }
        public Builder necessidadesEspeciais(String v) { aluno.setNecessidadesEspeciais(v); return this; }
        public Builder turno(TurnoEscolar v) { aluno.setTurno(v); return this; }
        public Builder status(StatusAluno v) { aluno.setStatus(v); return this; }
        public Builder endereco(Endereco v) { aluno.setEndereco(v); return this; }

        public Aluno build() {
            if (aluno.getNome() == null || aluno.getNome().isBlank()) {
                throw new IllegalArgumentException("O nome do aluno é obrigatório.");
            }
            if (aluno.getStatus() == null) {
                aluno.setStatus(StatusAluno.ATIVO);
            }
            return aluno;
        }
    }

    @Override
    public String toString() {
        return "Aluno{" +
                "nome='" + nome + '\'' +
                ", escola='" + escola + '\'' +
                ", turno=" + turno +
                ", status=" + status +
                '}';
    }
}