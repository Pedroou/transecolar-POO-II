package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * PADRÃO CRIACIONAL: SINGLETON
 * Garante que exista apenas UMA instância responsável por fornecer
 * conexões com o banco de dados em todo o sistema.
 */
public final class ConexaoBD {

    // Banco H2 salvo em arquivo na pasta "dados" (relacional, usa SQL padrão)
    private static final String URL = "jdbc:h2:./dados/transescolar";
    private static final String USUARIO = "sa";
    private static final String SENHA = "";

    private static ConexaoBD instancia;

    // Construtor privado: ninguém de fora consegue dar "new ConexaoBD()"
    private ConexaoBD() {
        criarTabelas();
    }

    public static synchronized ConexaoBD getInstancia() {
        if (instancia == null) {
            instancia = new ConexaoBD();
        }
        return instancia;
    }

    public Connection getConexao() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }

    // Cria o esquema relacional (tabelas e chaves) caso ainda não exista
    private void criarTabelas() {
        String[] ddl = {
            "CREATE TABLE IF NOT EXISTS endereco ("
                + " id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                + " rua VARCHAR(120), numero VARCHAR(10), bairro VARCHAR(80),"
                + " cidade VARCHAR(80), cep VARCHAR(10), referencia VARCHAR(150))",

            "CREATE TABLE IF NOT EXISTS aluno ("
                + " id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                + " nome VARCHAR(100) NOT NULL UNIQUE,"
                + " data_nascimento DATE, responsavel VARCHAR(100),"
                + " telefone VARCHAR(20), escola VARCHAR(100),"
                + " necessidades_especiais VARCHAR(200),"
                + " turno VARCHAR(10), status VARCHAR(10),"
                + " endereco_id BIGINT,"
                + " FOREIGN KEY (endereco_id) REFERENCES endereco(id))",

            "CREATE TABLE IF NOT EXISTS motorista ("
                + " id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                + " nome VARCHAR(100), telefone VARCHAR(20), cnh VARCHAR(20))",

            "CREATE TABLE IF NOT EXISTS veiculo ("
                + " id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                + " placa VARCHAR(10), modelo VARCHAR(60), capacidade INT)",

            "CREATE TABLE IF NOT EXISTS rota ("
                + " id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                + " codigo VARCHAR(20) NOT NULL UNIQUE,"
                + " nome VARCHAR(100), horario_saida VARCHAR(10),"
                + " motorista_id BIGINT, veiculo_id BIGINT,"
                + " FOREIGN KEY (motorista_id) REFERENCES motorista(id),"
                + " FOREIGN KEY (veiculo_id) REFERENCES veiculo(id))",

            // Tabela associativa: relacionamento N:N entre rota e aluno
            "CREATE TABLE IF NOT EXISTS rota_aluno ("
                + " rota_id BIGINT, aluno_id BIGINT,"
                + " PRIMARY KEY (rota_id, aluno_id),"
                + " FOREIGN KEY (rota_id) REFERENCES rota(id) ON DELETE CASCADE,"
                + " FOREIGN KEY (aluno_id) REFERENCES aluno(id) ON DELETE CASCADE)"
        };

        try (Connection con = getConexao(); Statement st = con.createStatement()) {
            for (String sql : ddl) {
                st.execute(sql);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao criar tabelas: " + e.getMessage(), e);
        }
    }
}
