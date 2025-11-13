/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.ba.fvc.sispassagens.persistencia;

import br.ba.fvc.sispassagens.mapeamento.PassagemBeans;
import br.ba.fvc.sispassagens.mapeamento.VeiculoBeans;
import br.ba.fvc.sispassagens.mapeamento.CidadeBeans;
import br.ba.fvc.sispassagens.util.Conexao;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.util.Date;

/**
 *
 * @author Antonino
 */
public class PassagemDAO {

    Connection conn;

    // DAOs necessários para buscar e popular os objetos relacionados
    private VeiculoDAO veiculoDAO;
    private CidadeDAO cidadeDAO;

    /**
     * Creates a new instance of PassagemDAO
     */
    public PassagemDAO() throws Exception {
        try {
            this.conn = Conexao.getConnection();
            // Inicializa os DAOs para buscar FKs
            this.veiculoDAO = new VeiculoDAO();
            this.cidadeDAO = new CidadeDAO();
        } catch (Exception e) {
            throw new SQLException("Erro ao conectar o banco de dados" + ":\n" + e.getMessage());
        }
    }

    private PassagemBeans mapearJoinResult(ResultSet rs) throws Exception {
        VeiculoBeans veiculo = new VeiculoBeans(
                rs.getString("numero"),
                rs.getString("placa"),
                rs.getString("modelo"),
                rs.getInt("qtdPoltronas")
        );
        CidadeBeans origem = new CidadeBeans(
                rs.getString("idCidadeOrigem"),
                rs.getString("nomeCidadeOrigem"),
                rs.getString("ufOrigem")
        );
        CidadeBeans destino = new CidadeBeans(
                rs.getString("idCidadeDestino"),
                rs.getString("nomeCidadeDestino"),
                rs.getString("ufDestino")
        );
        return new PassagemBeans(
                rs.getInt("id_passagem"),
                veiculo,
                rs.getInt("poltrona"),
                rs.getDate("dataSaida"),
                rs.getTime("horaSaida"),
                origem,
                destino,
                rs.getFloat("valorPassagem"),
                rs.getTimestamp("data_cadastro")
        );
    }

    public PassagemBeans buscarPorId(int id_passagem) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        if (id_passagem <= 0) {
            throw new Exception("ID da Passagem inválido");
        }
        try {
            String sql
                    = "SELECT p.*, "
                    + "v.numero, v.placa, v.modelo, v.qtdPoltronas, "
                    + "co.idCidade AS idCidadeOrigem, co.nomeCidade AS nomeCidadeOrigem, co.uf AS ufOrigem, "
                    + "cd.idCidade AS idCidadeDestino, cd.nomeCidade AS nomeCidadeDestino, cd.uf AS ufDestino "
                    + "FROM passagem p "
                    + "JOIN veiculo v ON p.id_veiculo = v.numero "
                    + "JOIN cidade co ON p.cidadeOrigem = co.nomeCidade "
                    + "JOIN cidade cd ON p.cidadeDestino = cd.nomeCidade "
                    + "WHERE p.id_passagem = ?";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id_passagem);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapearJoinResult(rs);
            }
        } catch (Exception e) {
            throw new Exception("Erro ao buscar passagem por ID: " + e.getMessage(), e);
        } finally {
            Conexao.closeConnection(conn, ps, rs);
        }
        return null;
    }

    public int inserir(PassagemBeans passagem) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        if (passagem == null) {
            throw new Exception("O valor passado não pode ser nulo");
        }
        try {
            String sql = "INSERT INTO passagem (id_veiculo, poltrona, dataSaida, horaSaida, cidadeOrigem, cidadeDestino, valorPassagem) VALUES (?, ?, ?, ?, ?, ?, ?)";
            conn = this.conn;
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, passagem.getId_veiculo() != null ? passagem.getId_veiculo().getNumero() : null);
            ps.setInt(2, passagem.getPoltrona());
            ps.setDate(3, passagem.getDataSaida() != null ? new java.sql.Date(passagem.getDataSaida().getTime()) : null);
            ps.setTime(4, passagem.getHoraSaida() != null ? new java.sql.Time(passagem.getHoraSaida().getTime()) : null);
            ps.setString(5, passagem.getCidadeOrigem() != null ? passagem.getCidadeOrigem().getNomeCidade() : null);
            ps.setString(6, passagem.getCidadeDestino() != null ? passagem.getCidadeDestino().getNomeCidade() : null);
            ps.setFloat(7, passagem.getValorPassagem());
            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                 rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1); // Retorna o id_passagem gerado
                }
            }
            return 0; // Retorna 0 se não conseguiu obter o ID

        } catch (SQLException sqle) {
            throw new SQLException("Erro ao inserir dados:" + sqle);
        } finally {
            Conexao.closeConnection(conn, ps, rs);
        }
    }

    public boolean atualizar(PassagemBeans passagem) throws Exception {
        PreparedStatement ps = null;
        Connection conn = null;
        if (passagem == null) {
            throw new Exception("O valor passado não pode ser nulo");
        }
        if (passagem.getId_passagem() <= 0) {
            throw new Exception("O ID da Passagem não pode ser nulo para atualização");
        }
        try {
            String sql = "UPDATE passagem SET id_veiculo = ?, poltrona = ?, dataSaida = ?, horaSaida = ?, cidadeOrigem = ?, cidadeDestino = ?, valorPassagem = ? WHERE id_passagem = ?";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            ps.setString(1, passagem.getId_veiculo() != null ? passagem.getId_veiculo().getNumero() : null);
            ps.setInt(2, passagem.getPoltrona());
            ps.setDate(3, passagem.getDataSaida() != null ? new java.sql.Date(passagem.getDataSaida().getTime()) : null);
            ps.setTime(4, passagem.getHoraSaida() != null ? new java.sql.Time(passagem.getHoraSaida().getTime()) : null);
            ps.setString(5, passagem.getCidadeOrigem() != null ? passagem.getCidadeOrigem().getNomeCidade() : null);
            ps.setString(6, passagem.getCidadeDestino() != null ? passagem.getCidadeDestino().getNomeCidade() : null);
            ps.setFloat(7, passagem.getValorPassagem());
            ps.setInt(8, passagem.getId_passagem());
            return ps.executeUpdate() > 0;
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao atualizar dados:" + sqle);
        } finally {
            Conexao.closeConnection(conn, ps);
        }
    }

    public boolean excluir(PassagemBeans passagem) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        if (passagem == null) {
            throw new Exception("O valor passado não pode ser nulo");
        }
        try {
            String sql = "DELETE FROM passagem WHERE id_passagem = ?";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            ps.setInt(1, passagem.getId_passagem());
            return ps.executeUpdate() > 0;
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao excluir dados:" + sqle);
        } finally {
            Conexao.closeConnection(conn, ps);
        }
    }

    public boolean existe(String campo, String valor, boolean closeconn) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        if (valor == null) {
            throw new Exception("O valor passado não pode ser nulo");
        }
        try {
            String sql = "SELECT COUNT(*) AS total FROM passagem WHERE " + campo + " = ?";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            ps.setString(1, valor);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("total") > 0;
            }
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao consultar passagens:" + sqle);
        } finally {
            if (closeconn) {
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);
            }
        }
        return false;
    }

    public boolean existePoltrona(String idVeiculo, int poltrona, Date dataViagem, boolean closeconn) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            String sql = "SELECT COUNT(*) AS total FROM passagem WHERE id_veiculo = ? AND poltrona = ? AND dataSaida = ?";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            ps.setString(1, idVeiculo);
            ps.setInt(2, poltrona);
            // Convertendo java.util.Date para java.sql.Date
            java.sql.Date sqlDate = new java.sql.Date(dataViagem.getTime());
            ps.setDate(3, sqlDate);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("total") > 0;
            }
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao verificar poltrona:" + sqle);
        } finally {
            if (closeconn) {
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);
            }
        }
        return false;
    }

    public int contar(boolean closeconn) throws SQLException {
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            String sql = "SELECT COUNT(*) AS total FROM passagem";
            conn = this.conn;
            st = conn.createStatement();
            rs = st.executeQuery(sql);
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException sqle) {
            throw new SQLException("Erro na contagem de passagens:" + sqle);
        } finally {
            if (closeconn) {
                Conexao.closeConnection(conn, st, rs);
            } else {
                Conexao.closeConnection(null, st, rs);
            }
        }
        return 0;
    }

    public List<PassagemBeans> buscarPorVeiculoDataHora(String numeroVeiculo, Date dataSaida, Date horaSaida, boolean closeconn) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        if (numeroVeiculo == null || dataSaida == null || horaSaida == null) {
            throw new Exception("Parâmetro não pode ser nulo!");
        }
        try {
            String sql
                    = "SELECT p.*, "
                    + "v.numero, v.placa, v.modelo, v.qtdPoltronas, "
                    + "co.idCidade AS idCidadeOrigem, co.nomeCidade AS nomeCidadeOrigem, co.uf AS ufOrigem, "
                    + "cd.idCidade AS idCidadeDestino, cd.nomeCidade AS nomeCidadeDestino, cd.uf AS ufDestino "
                    + "FROM passagem p "
                    + "JOIN veiculo v ON p.id_veiculo = v.numero "
                    + "JOIN cidade co ON p.cidadeOrigem = co.nomeCidade "
                    + "JOIN cidade cd ON p.cidadeDestino = cd.nomeCidade "
                    + "WHERE p.id_veiculo = ? AND p.dataSaida = ? AND p.horaSaida = ? "
                    + "ORDER BY p.horaSaida";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            ps.setString(1, numeroVeiculo);
            ps.setDate(2, new java.sql.Date(dataSaida.getTime()));
            ps.setTime(3, new java.sql.Time(horaSaida.getTime()));
            rs = ps.executeQuery();
            List<PassagemBeans> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapearJoinResult(rs));
            }
            return lista;
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao buscar passagens por veículo e data: " + sqle.getMessage(), sqle);
        } finally {
            if (closeconn) {
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);
            }
        }
    }

    // Calcula o faturamento (soma de valorPassagem) entre duas datas
    public BigDecimal calcularFaturamento(Date dataInicio, Date dataFim, boolean closeconn) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            String sql = "SELECT SUM(valorPassagem) AS total FROM passagem WHERE dataSaida BETWEEN ? AND ?";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            ps.setDate(1, new java.sql.Date(dataInicio.getTime()));
            ps.setDate(2, new java.sql.Date(dataFim.getTime()));
            rs = ps.executeQuery();
            if (rs.next()) {
                BigDecimal total = rs.getBigDecimal("total");
                return total == null ? BigDecimal.ZERO : total;
            }
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao calcular faturamento:" + sqle);
        } finally {
            if (closeconn) {
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);
            }
        }
        return BigDecimal.ZERO;
    }
    
    // Calcula o Quantidade de Passagens Vendidas entre duas datas
    public long calcularQtdPassagens(Date dataInicio, Date dataFim, boolean closeconn) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        long qtd = 0;        
        try {
            String sql = "SELECT COUNT(id_passagem) AS qtd FROM passagem WHERE dataSaida BETWEEN ? AND ?";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            ps.setDate(1, new java.sql.Date(dataInicio.getTime()));
            ps.setDate(2, new java.sql.Date(dataFim.getTime()));
            rs = ps.executeQuery();
            if (rs.next()) {
                qtd = rs.getLong("qtd");
            }
            return qtd;            
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao calcular quantidade de passagens:" + sqle);
        } finally {
            if (closeconn) {
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);
            }
        }
    }
    
    // Verifica se um veículo já possui ao menos uma passagem/roteiro agendado em uma data
    public boolean veiculoAlocadoNaData(String numeroVeiculo, Date data, boolean closeconn) throws Exception {
        if (numeroVeiculo == null || numeroVeiculo.trim().isEmpty() || data == null) {
            throw new Exception("Parâmetros inválidos para verificação de alocação do veículo.");
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            // Usar a coluna correta: id_veiculo (consistente com o resto do DAO)
            String sql = "SELECT COUNT(1) AS qtd FROM passagem WHERE id_veiculo = ? AND dataSaida = ?";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            ps.setString(1, numeroVeiculo);
            ps.setDate(2, new java.sql.Date(data.getTime()));
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("qtd") > 0;
            }
            return false;
        } catch (SQLException e) {
            throw new SQLException("Erro ao verificar alocação do veículo: " + e.getMessage(), e);
        } finally {
            if (closeconn) {
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);
            }
        }
    }
    
    public List<PassagemBeans> listarTodas(boolean closeconn) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            String sql
                    = "SELECT p.*, "
                    + "v.numero, v.placa, v.modelo, v.qtdPoltronas, "
                    + "co.idCidade AS idCidadeOrigem, co.nomeCidade AS nomeCidadeOrigem, co.uf AS ufOrigem, "
                    + "cd.idCidade AS idCidadeDestino, cd.nomeCidade AS nomeCidadeDestino, cd.uf AS ufDestino "
                    + "FROM passagem p "
                    + "JOIN veiculo v ON p.id_veiculo = v.numero "
                    + "JOIN cidade co ON p.cidadeOrigem = co.nomeCidade "
                    + "JOIN cidade cd ON p.cidadeDestino = cd.nomeCidade "
                    + "ORDER BY p.dataSaida DESC, p.horaSaida DESC";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            List<PassagemBeans> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapearJoinResult(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new Exception("Erro ao listar passagens:\n" + e.getMessage(), e);
        } finally {
            if (closeconn) {
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);
            }
        }
    }

    public List<PassagemBeans> buscarPorRoteiro(String cidadeOrigem, String cidadeDestino, boolean closeconn) throws Exception {
        if (cidadeOrigem == null || cidadeDestino == null) {
            throw new Exception("Cidade de origem e destino não podem ser nulas!");
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            String sql
                    = "SELECT p.*, "
                    + "v.numero, v.placa, v.modelo, v.qtdPoltronas, "
                    + "co.idCidade AS idCidadeOrigem, co.nomeCidade AS nomeCidadeOrigem, co.uf AS ufOrigem, "
                    + "cd.idCidade AS idCidadeDestino, cd.nomeCidade AS nomeCidadeDestino, cd.uf AS ufDestino "
                    + "FROM passagem p "
                    + "JOIN veiculo v ON p.id_veiculo = v.numero "
                    + "JOIN cidade co ON p.cidadeOrigem = co.nomeCidade "
                    + "JOIN cidade cd ON p.cidadeDestino = cd.nomeCidade "
                    + "WHERE p.cidadeOrigem = ? AND p.cidadeDestino = ? "
                    + "ORDER BY p.dataSaida DESC, p.horaSaida DESC";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            ps.setString(1, cidadeOrigem);
            ps.setString(2, cidadeDestino);
            rs = ps.executeQuery();
            List<PassagemBeans> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapearJoinResult(rs));
            }
            return lista;
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao buscar passagens por roteiro: " + sqle.getMessage(), sqle);
        } finally {
            if (closeconn) {
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);
            }
        }
    }
    
    public List<PassagemBeans> buscarPorVeiculo(String numeroVeiculo, boolean closeconn) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        if (numeroVeiculo == null || numeroVeiculo.trim().isEmpty()) {
            throw new Exception("O número do veículo não pode ser nulo ou vazio");
        }
        try {
            String sql
                    = "SELECT p.*, "
                    + "v.numero, v.placa, v.modelo, v.qtdPoltronas, "
                    + "co.idCidade AS idCidadeOrigem, co.nomeCidade AS nomeCidadeOrigem, co.uf AS ufOrigem, "
                    + "cd.idCidade AS idCidadeDestino, cd.nomeCidade AS nomeCidadeDestino, cd.uf AS ufDestino "
                    + "FROM passagem p "
                    + "JOIN veiculo v ON p.id_veiculo = v.numero "
                    + "JOIN cidade co ON p.cidadeOrigem = co.nomeCidade "
                    + "JOIN cidade cd ON p.cidadeDestino = cd.nomeCidade "
                    + "WHERE p.id_veiculo = ? "
                    + "ORDER BY p.dataSaida DESC, p.horaSaida DESC";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            ps.setString(1, numeroVeiculo);
            rs = ps.executeQuery();
            List<PassagemBeans> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapearJoinResult(rs));
            }
            return lista;
           } catch (SQLException sqle) {
            throw new SQLException("Erro ao buscar passagens por veículo: " + sqle.getMessage(), sqle);
        } finally {
            if (closeconn) {
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);
            }
        }
    }

    public List<PassagemBeans> buscarPorData(Date data, boolean closeconn) throws Exception {
        if (data == null) {
            throw new Exception("A data passada não pode ser nula");
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            String sql
                    = "SELECT p.*, "
                    + "v.numero, v.placa, v.modelo, v.qtdPoltronas, "
                    + "co.idCidade AS idCidadeOrigem, co.nomeCidade AS nomeCidadeOrigem, co.uf AS ufOrigem, "
                    + "cd.idCidade AS idCidadeDestino, cd.nomeCidade AS nomeCidadeDestino, cd.uf AS ufDestino "
                    + "FROM passagem p "
                    + "JOIN veiculo v ON p.id_veiculo = v.numero "
                    + "JOIN cidade co ON p.cidadeOrigem = co.nomeCidade "
                    + "JOIN cidade cd ON p.cidadeDestino = cd.nomeCidade "
                    + "WHERE p.dataSaida = ? "
                    + "ORDER BY p.horaSaida";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            ps.setDate(1, new java.sql.Date(data.getTime()));
            rs = ps.executeQuery();
            List<PassagemBeans> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapearJoinResult(rs));
            }
            return lista;
       } catch (SQLException sqle) {
            throw new SQLException("Erro ao buscar passagens por data: " + sqle.getMessage(), sqle);
        } finally {
            if (closeconn) {
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);
            }
        }
    }

    public List<PassagemBeans> buscarPorDataHora(Date data, Time hora, boolean closeconn) throws Exception {
        if (data == null || hora == null) {
            throw new Exception("Data e hora não podem ser nulas!");
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            String sql
                    = "SELECT p.*, "
                    + "v.numero, v.placa, v.modelo, v.qtdPoltronas, "
                    + "co.idCidade AS idCidadeOrigem, co.nomeCidade AS nomeCidadeOrigem, co.uf AS ufOrigem, "
                    + "cd.idCidade AS idCidadeDestino, cd.nomeCidade AS nomeCidadeDestino, cd.uf AS ufDestino "
                    + "FROM passagem p "
                    + "JOIN veiculo v ON p.id_veiculo = v.numero "
                    + "JOIN cidade co ON p.cidadeOrigem = co.nomeCidade "
                    + "JOIN cidade cd ON p.cidadeDestino = cd.nomeCidade "
                    + "WHERE p.dataSaida = ? AND p.horaSaida = ? "
                    + "ORDER BY p.horaSaida";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            ps.setDate(1, new java.sql.Date(data.getTime()));
            ps.setTime(2, hora);
            rs = ps.executeQuery();
            List<PassagemBeans> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapearJoinResult(rs));
            }
            return lista;
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao buscar passagens por data e hora: " + sqle.getMessage(), sqle);
        } finally {
            if (closeconn) {
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);
            }
        }
    }

    public List<PassagemBeans> buscarPorPeriodo(Date dataInicio, Date dataFim, boolean closeconn) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            String sql
                    = "SELECT p.*, "
                    + "v.numero, v.placa, v.modelo, v.qtdPoltronas, "
                    + "co.idCidade AS idCidadeOrigem, co.nomeCidade AS nomeCidadeOrigem, co.uf AS ufOrigem, "
                    + "cd.idCidade AS idCidadeDestino, cd.nomeCidade AS nomeCidadeDestino, cd.uf AS ufDestino "
                    + "FROM passagem p "
                    + "JOIN veiculo v ON p.id_veiculo = v.numero "
                    + "JOIN cidade co ON p.cidadeOrigem = co.nomeCidade "
                    + "JOIN cidade cd ON p.cidadeDestino = cd.nomeCidade "
                    + "WHERE p.dataSaida BETWEEN ? AND ? "
                    + "ORDER BY p.dataSaida, p.horaSaida";

            conn = this.conn;
            ps = conn.prepareStatement(sql);
            ps.setDate(1, new java.sql.Date(dataInicio.getTime()));
            ps.setDate(2, new java.sql.Date(dataFim.getTime()));
            rs = ps.executeQuery();

            List<PassagemBeans> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapearJoinResult(rs));
            }
            return lista;
       } catch (SQLException sqle) {
            throw new SQLException("Erro ao buscar passagens por período: " + sqle.getMessage(), sqle);
        } finally {
            if (closeconn) {
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);
            }
        }
    }

    public List<PassagemBeans> buscarPorRoteiroPeriodo(String cidadeOrigem, String cidadeDestino, Date dataInicio, Date dataFim, boolean closeconn) throws Exception {
        if (cidadeOrigem == null || cidadeDestino == null || dataInicio == null || dataFim == null) {
            throw new Exception("Parâmetros inválidos para busca por roteiro!");
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            String sql
                    = "SELECT p.*, "
                    + "v.numero, v.placa, v.modelo, v.qtdPoltronas, "
                    + "co.idCidade AS idCidadeOrigem, co.nomeCidade AS nomeCidadeOrigem, co.uf AS ufOrigem, "
                    + "cd.idCidade AS idCidadeDestino, cd.nomeCidade AS nomeCidadeDestino, cd.uf AS ufDestino "
                    + "FROM passagem p "
                    + "JOIN veiculo v ON p.id_veiculo = v.numero "
                    + "JOIN cidade co ON p.cidadeOrigem = co.nomeCidade "
                    + "JOIN cidade cd ON p.cidadeDestino = cd.nomeCidade "
                    + "WHERE p.cidadeOrigem = ? AND p.cidadeDestino = ? "
                    + "AND p.dataSaida BETWEEN ? AND ? "
                    + "ORDER BY p.dataSaida, p.horaSaida";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            ps.setString(1, cidadeOrigem);
            ps.setString(2, cidadeDestino);
            ps.setDate(3, new java.sql.Date(dataInicio.getTime()));
            ps.setDate(4, new java.sql.Date(dataFim.getTime()));
            rs = ps.executeQuery();
            List<PassagemBeans> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapearJoinResult(rs));
            }
            return lista;
       } catch (SQLException sqle) {
            throw new SQLException("Erro ao buscar passagens por roteiro e período: " + sqle.getMessage(), sqle);
        } finally {
            if (closeconn) {
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);
            }
        }
    }

    public List<PassagemBeans> buscarPorRoteiroDataHora(String cidadeOrigem, String cidadeDestino, Date dataSaida, Time horaSaida, boolean closeconn) throws Exception {
        if (cidadeOrigem == null || cidadeDestino == null || dataSaida == null || horaSaida == null) {
            throw new Exception("Parâmetros inválidos para busca por roteiro e horário!");
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            String sql
                    = "SELECT p.*, "
                    + "v.numero, v.placa, v.modelo, v.qtdPoltronas, "
                    + "co.idCidade AS idCidadeOrigem, co.nomeCidade AS nomeCidadeOrigem, co.uf AS ufOrigem, "
                    + "cd.idCidade AS idCidadeDestino, cd.nomeCidade AS nomeCidadeDestino, cd.uf AS ufDestino "
                    + "FROM passagem p "
                    + "JOIN veiculo v ON p.id_veiculo = v.numero "
                    + "JOIN cidade co ON p.cidadeOrigem = co.nomeCidade "
                    + "JOIN cidade cd ON p.cidadeDestino = cd.nomeCidade "
                    + "WHERE p.cidadeOrigem = ? AND p.cidadeDestino = ? "
                    + "AND p.dataSaida = ? AND p.horaSaida = ? "
                    + "ORDER BY p.dataSaida, p.horaSaida";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            ps.setString(1, cidadeOrigem);
            ps.setString(2, cidadeDestino);
            ps.setDate(3, new java.sql.Date(dataSaida.getTime()));
            ps.setTime(4, horaSaida);
            rs = ps.executeQuery();
            List<PassagemBeans> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapearJoinResult(rs));
            }
            return lista;
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao buscar passagens por roteiro e horário: " + sqle.getMessage(), sqle);
        } finally {
            if (closeconn) {
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);
            }
        }
    }
    
    public void comandoSQL(String comando, boolean closeconn) throws Exception {
        if (comando == null) {
            throw new Exception("Parâmetro inválido!");
        }
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = this.conn;
            ps = conn.prepareStatement(comando);
            ps.executeUpdate();
       } catch (SQLException sqle) {
            throw new SQLException("Erro ao executar comando SQL: " + sqle.getMessage(), sqle);            
        } finally {
            if (closeconn) {
                Conexao.closeConnection(conn, ps);
            } else {
                Conexao.closeConnection(null, ps);
            }
        }
    }

//====== Métodos Anteriores (sem joins)=========================================

     // Mapear ResultSet para um objeto PassagemBeans, incluindo o carregamento das FKs.
    private PassagemBeans mapearResultSet(ResultSet rs) throws Exception {
        // 1. Obter as chaves estrangeiras como String do ResultSet
        String idVeiculoFK = rs.getString("id_veiculo");
        String nomeCidadeOrigemFK = rs.getString("cidadeOrigem");
        String nomeCidadeDestinoFK = rs.getString("cidadeDestino");
        // 2. Buscar e popular os objetos Beans relacionados (FKs)
        VeiculoBeans veiculo = null;
        if (idVeiculoFK != null && !idVeiculoFK.trim().isEmpty()) {
            // Criar uma nova instância do VeiculoDAO para garantir conexão fresca
            VeiculoDAO veiculoDAOLocal = new VeiculoDAO();
            veiculo = veiculoDAOLocal.buscarPorNumero(idVeiculoFK, true);
        }
        CidadeBeans origem = null;
        if (nomeCidadeOrigemFK != null && !nomeCidadeOrigemFK.trim().isEmpty()) {
            // Criar uma nova instância do CidadeDAO para garantir conexão fresca
            CidadeDAO cidadeDAOLocal = new CidadeDAO();
            origem = cidadeDAOLocal.buscarPorNomeExato(nomeCidadeOrigemFK, true);
        }
        CidadeBeans destino = null;
        if (nomeCidadeDestinoFK != null && !nomeCidadeDestinoFK.trim().isEmpty()) {
            // Criar uma nova instância do CidadeDAO para garantir conexão fresca
            CidadeDAO cidadeDAOLocal = new CidadeDAO();
            destino = cidadeDAOLocal.buscarPorNomeExato(nomeCidadeDestinoFK, true);
        }
    // 3. Criar e retornar o objeto PassagemBeans
        return new PassagemBeans(
                rs.getInt("id_passagem"),
                veiculo,
                rs.getInt("poltrona"),
                rs.getDate("dataSaida"),
                rs.getTime("horaSaida"),
                origem,
                destino,
                rs.getFloat("valorPassagem"),
                rs.getTimestamp("data_cadastro")
        );
    }

    public List<PassagemBeans> listarTodas1() throws Exception {
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            String sql = "SELECT * FROM passagem ORDER BY dataSaida DESC, horaSaida DESC";
            conn = this.conn;
            st = conn.createStatement();
            rs = st.executeQuery(sql);
            List<PassagemBeans> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapearResultSet(rs));
            }
            return lista;
        } catch (Exception e) {
            throw new Exception("Erro ao listar dados:" + e);
        } finally {
            Conexao.closeConnection(conn, st, rs);
        }
    }
    
    public PassagemBeans buscarPorId1(int id_passagem) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        if (id_passagem <= 0) {
            throw new Exception("ID da Passagem inválido");
        }
        try {
            String sql = "SELECT * FROM passagem WHERE id_passagem = ?";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id_passagem);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapearResultSet(rs);
            }
        } catch (Exception e) {
            throw new Exception("Erro ao buscar dados por ID:" + e);
        } finally {
            Conexao.closeConnection(conn, ps, rs);
        }
        return null;
    }

    public List<PassagemBeans> buscarPorData1(Date data, boolean closeconn) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        if (data == null) {
            throw new Exception("A data passada não pode ser nula");
        }
        try {
            String sql = "SELECT * FROM passagem WHERE dataSaida = ? ORDER BY horaSaida";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            // Convertendo java.util.Date para java.sql.Date
            java.sql.Date sqlDate = new java.sql.Date(data.getTime());
            ps.setDate(1, sqlDate);
            rs = ps.executeQuery();
            List<PassagemBeans> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapearResultSet(rs));
            }
            return lista;
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao buscar passagens por data:" + sqle);
        } finally {
            if (closeconn) {
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);
            }
        }
    }
    
    public List<PassagemBeans> buscarPorVeiculoDataHora1(String numeroVeiculo, Date dataSaida, Date horaSaida, boolean closeconn) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        if (numeroVeiculo == null || dataSaida == null || horaSaida == null) {
            throw new Exception("Parâmetro não pode se nulo!!!");
        }
        try {
            List<PassagemBeans> lista = new ArrayList<>();
            String sql = "SELECT * FROM passagem WHERE id_veiculo = ? AND dataSaida = ? AND horaSaida = ?";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            ps.setString(1, numeroVeiculo);
            ps.setDate(2, new java.sql.Date(dataSaida.getTime()));
            ps.setTime(3, new java.sql.Time(horaSaida.getTime()));
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearResultSet(rs));
            }
            return lista;
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao buscar passagens por data:" + sqle);
        } finally {
            if (closeconn) {
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);
            }
        }
    }

    public List<PassagemBeans> buscarPorVeiculo1(String numeroVeiculo, boolean closeconn) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        if (numeroVeiculo == null || numeroVeiculo.trim().isEmpty()) {
            throw new Exception("O número do veículo não pode ser nulo ou vazio");
        }
        try {
            String sql = "SELECT * FROM passagem WHERE id_veiculo = ? ORDER BY dataSaida DESC, horaSaida DESC";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            ps.setString(1, numeroVeiculo);
            rs = ps.executeQuery();
            List<PassagemBeans> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapearResultSet(rs));
            }
            return lista;
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao buscar passagens por veículo:" + sqle);
        } finally {
            if (closeconn) {
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);
            }
        }
    }

    // Busca passagens vendidas para um roteiro (origem -> destino) dentro de um período. Se origem ou destino for null/empty, lança Exception.
    public List<PassagemBeans> buscarPorRoteiroPeriodo1(String cidadeOrigem, String cidadeDestino, Date dataInicio, Date dataFim, boolean closeconn) throws Exception {
        if (cidadeOrigem == null || cidadeDestino == null || dataInicio == null || dataFim == null) {
            throw new Exception("Parâmetros inválidos para busca por roteiro.");
        }
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            String sql = "SELECT * FROM passagem WHERE cidadeOrigem = ? AND cidadeDestino = ? AND dataSaida BETWEEN ? AND ? ORDER BY dataSaida, horaSaida";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            ps.setString(1, cidadeOrigem);
            ps.setString(2, cidadeDestino);
            ps.setDate(3, new java.sql.Date(dataInicio.getTime()));
            ps.setDate(4, new java.sql.Date(dataFim.getTime()));
            rs = ps.executeQuery();
            List<PassagemBeans> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapearResultSet(rs));
            }
            return lista;
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao buscar passagens por roteiro:" + sqle);
        } finally {
            if (closeconn) {
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);
            }
        }
    }

}
