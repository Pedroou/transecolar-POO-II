package controller;

import exception.AlunoDuplicadoException;
import model.dao.AlunoDAO;
import model.entities.Aluno;
import model.enums.StatusAluno;
import observer.GerenciadorEventos;

import java.util.List;
import java.util.Optional;

/** Regras de negócio de Aluno. Usa o DAO para conversar com o banco. */
public class AlunoController {

    private final AlunoDAO alunoDAO = new AlunoDAO();
    private final GerenciadorEventos eventos;

    public AlunoController(GerenciadorEventos eventos) {
        this.eventos = eventos;
    }

    public void cadastrarAluno(Aluno aluno) throws AlunoDuplicadoException {
        if (alunoDAO.buscar(aluno.getNome()).isPresent()) {
            throw new AlunoDuplicadoException("Aluno já cadastrado.");
        }
        alunoDAO.salvar(aluno);
        eventos.publicar("Aluno cadastrado: " + aluno.getNome() + " (id " + aluno.getId() + ")");
    }

    public List<Aluno> listarAlunos() {
        return alunoDAO.listar();
    }

    public Optional<Aluno> buscarAluno(String nome) {
        return alunoDAO.buscar(nome);
    }

    public boolean removerAluno(String nome) {
        Optional<Aluno> aluno = alunoDAO.buscar(nome);
        aluno.ifPresent(a -> {
            alunoDAO.remover(nome);
            eventos.publicar("Aluno removido: " + a.getNome());
        });
        return aluno.isPresent();
    }

    public boolean alterarStatus(String nome, StatusAluno novoStatus) {
        return alunoDAO.buscar(nome).map(a -> {
            a.setStatus(novoStatus);
            alunoDAO.atualizar(a);
            eventos.publicar("Status de " + a.getNome() + " alterado para " + novoStatus);
            return true;
        }).orElse(false);
    }
}
