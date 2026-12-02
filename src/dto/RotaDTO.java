package dto;

import java.util.List;

/** DTO de Rota: dados prontos para exibição, incluindo ocupação e nomes dos alunos. */
public record RotaDTO(
        String codigo,
        String nome,
        String horarioSaida,
        String motorista,
        String veiculo,
        Integer ocupacao,
        Integer capacidade,
        List<String> alunos) {

    public Integer vagasRestantes() {
        return capacidade == null ? 0 : capacidade - ocupacao;
    }
}
