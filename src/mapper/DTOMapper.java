package mapper;

import dto.AlunoDTO;
import dto.RotaDTO;
import model.entities.Aluno;
import model.entities.Rota;

import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;
import java.util.function.Function;

/**
 * Converte entidades em DTOs.
 * As conversões são guardadas como FUNÇÕES (java.util.function.Function) escritas com LAMBDAS,
 * o que permite usá-las direto em streams: lista.stream().map(DTOMapper.ALUNO_PARA_DTO)
 */
public final class DTOMapper {

    private DTOMapper() { }

    // Função auxiliar: calcula a idade a partir da data de nascimento
    private static final Function<LocalDate, Integer> CALCULAR_IDADE =
            data -> data == null ? null : Period.between(data, LocalDate.now()).getYears();

    public static final Function<Aluno, AlunoDTO> ALUNO_PARA_DTO = a -> new AlunoDTO(
            a.getNome(),
            CALCULAR_IDADE.apply(a.getDataNascimento()),
            a.getEscola(),
            Objects.toString(a.getTurno(), "-"),
            Objects.toString(a.getStatus(), "-"),
            a.getResponsavel(),
            a.getTelefone(),
            Objects.toString(a.getEndereco(), "-"));

    public static final Function<Rota, RotaDTO> ROTA_PARA_DTO = r -> new RotaDTO(
            r.getCodigo(),
            r.getNome(),
            r.getHorarioSaida(),
            Objects.toString(r.getMotorista(), "-"),
            Objects.toString(r.getVeiculo(), "-"),
            r.getAlunos().size(),
            r.getVeiculo() == null ? Integer.valueOf(0) : r.getVeiculo().getCapacidade(),
            r.getAlunos().stream().map(Aluno::getNome).toList());
}
