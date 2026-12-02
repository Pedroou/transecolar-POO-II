package controller;

import exception.RotaLotadaException;
import model.dao.RotaDAO;
import model.entities.Aluno;
import model.entities.Rota;
import observer.GerenciadorEventos;

import java.util.List;
import java.util.Optional;

/** Regras de negócio de Rota. */
public class RotaController {

    private final RotaDAO rotaDAO = new RotaDAO();
    private final GerenciadorEventos eventos;

    public RotaController(GerenciadorEventos eventos) {
        this.eventos = eventos;
    }

    public void cadastrarRota(Rota rota) {
        if (rotaDAO.buscar(rota.getCodigo()).isPresent()) {
            throw new IllegalArgumentException("Já existe uma rota com este código.");
        }
        rotaDAO.salvar(rota);
        eventos.publicar("Rota cadastrada: " + rota.getCodigo());
    }

    public List<Rota> listarRotas() {
        return rotaDAO.listar();
    }

    public Optional<Rota> buscarRota(String codigo) {
        return rotaDAO.buscar(codigo);
    }

    // Adiciona aluno à rota verificando vagas e duplicidade
    public void adicionarAlunoNaRota(Rota rota, Aluno aluno) throws RotaLotadaException {
        if (rota.getVeiculo() == null) {
            throw new IllegalStateException("A rota não possui veículo cadastrado.");
        }
        // Lambda + stream: verifica se o aluno já está na rota
        boolean jaEsta = rota.getAlunos().stream()
                .anyMatch(a -> a.getId().equals(aluno.getId()));
        if (jaEsta) {
            throw new IllegalStateException("Aluno já está nesta rota.");
        }
        if (rota.getAlunos().size() >= rota.getVeiculo().getCapacidade()) {
            throw new RotaLotadaException("Rota sem vagas disponíveis.");
        }
        rotaDAO.adicionarAluno(rota.getId(), aluno.getId());
        rota.getAlunos().add(aluno);
        eventos.publicar("Aluno " + aluno.getNome() + " adicionado à rota " + rota.getCodigo());
    }

    public boolean removerRota(String codigo) {
        boolean existe = rotaDAO.buscar(codigo).isPresent();
        if (existe) {
            rotaDAO.remover(codigo);
            eventos.publicar("Rota removida: " + codigo);
        }
        return existe;
    }
}
