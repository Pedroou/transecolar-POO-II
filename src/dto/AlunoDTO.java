package dto;

/**
 * DTO (Data Transfer Object) de Aluno.
 * Objeto simples e IMUTÁVEL (record) que leva só os dados necessários para a tela,
 * sem expor a entidade completa nem detalhes do banco (como IDs de chave estrangeira).
 */
public record AlunoDTO(
        String nome,
        Integer idade,          // wrapper: pode ser null se a data de nascimento não foi informada
        String escola,
        String turno,
        String status,
        String responsavel,
        String telefone,
        String endereco) {
}
