/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.ba.fvc.sispassagens.persistencia;

import br.ba.fvc.sispassagens.mapeamento.VeiculoBeans;
import br.ba.fvc.sispassagens.util.Conexao;
import java.sql.*;
import java.util.*;

/**
 *
 * @author Antonino
 */
public class VeiculoDAO {
    
    Connection conn;
    /** Creates a new instance of ClienteDAO */
    public VeiculoDAO()throws Exception{
        try {
            this.conn = Conexao.getConnection();
        } catch(Exception e) {
            throw new SQLException("Erro ao conectar o banco de dados" + ":\n" + e.getMessage());
        }
    } 

    public List<VeiculoBeans> listarTodas(boolean closeconn) throws SQLException {
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            String sql = "SELECT * FROM veiculo ORDER BY numero";
            conn = this.conn;             
            st = conn.createStatement();
            rs = st.executeQuery(sql);
            List<VeiculoBeans> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(new VeiculoBeans(
                        rs.getString("numero"),
                        rs.getString("placa"),
                        rs.getString("motorista"),
                        rs.getString("modelo"),
                        rs.getDate("dataCompra"),
                        rs.getInt("qtdPoltronas")
                ));
            }
            return lista;
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao listar dados:" + sqle);
        } finally {
            if (closeconn == true) { 
                Conexao.closeConnection(conn, st, rs);
            } else {
                Conexao.closeConnection(null, st, rs);                
            }
        }
    }

    public VeiculoBeans buscarPorNumero(String numero, boolean closeconn) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        if (numero == null)
            throw new Exception("O valor passado não pode ser nulo"); 
        try {
            String sql = "SELECT * FROM veiculo WHERE numero = ?";
            conn = this.conn;             
            ps = conn.prepareStatement(sql);
            ps.setString(1, numero);
            rs = ps.executeQuery();
            if (rs.next()) {
                return new VeiculoBeans(
                        rs.getString("numero"),
                        rs.getString("placa"),
                        rs.getString("motorista"),
                        rs.getString("modelo"),
                        rs.getDate("dataCompra"),
                        rs.getInt("qtdPoltronas")
                );
            }
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao buscar dados por numero:" + sqle);
        } finally {
            if (closeconn == true) { 
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);                
            }
        }
        return null;
    }

    public List<VeiculoBeans> buscarPorPlaca(String placa, boolean closeconn) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        if (placa == null)
            throw new Exception("O valor passado não pode ser nulo"); 
        try {
            String sql = "SELECT * FROM veiculo WHERE placa LIKE ? ORDER BY numero";
            conn = this.conn;             
            ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + placa + "%");
            rs = ps.executeQuery();
            List<VeiculoBeans> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(new VeiculoBeans(
                        rs.getString("numero"),
                        rs.getString("placa"),
                        rs.getString("motorista"),
                        rs.getString("modelo"),
                        rs.getDate("dataCompra"),
                        rs.getInt("qtdPoltronas")
                ));
            }
            return lista;            
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao buscar dados por placa:" + sqle);
        } finally {
            if (closeconn == true) { 
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);                
            }
        }
    }

    public boolean inserir(VeiculoBeans veiculo) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        if (veiculo == null)
            throw new Exception("O valor passado não pode ser nulo");   
        try { 
            String sql = "INSERT INTO veiculo (numero, placa, motorista, modelo, dataCompra, qtdPoltronas) VALUES (?, ?, ?, ?, ?, ?)";
            conn = this.conn;    
            ps = conn.prepareStatement(sql);
            ps.setString(1, veiculo.getNumero());
            ps.setString(2, veiculo.getPlaca());
            ps.setString(3, veiculo.getMotorista() != null ? veiculo.getMotorista().getNome() : null);
            ps.setString(4, veiculo.getModelo());
            java.util.Date utilDate = veiculo.getDataCompra();
            if (utilDate != null) {
                java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime());
                ps.setDate(5, sqlDate);
            } else {
                ps.setNull(5, java.sql.Types.DATE); 
            }
            ps.setInt(6, veiculo.getQtdPoltronas());
            return ps.executeUpdate() > 0;
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao inserir dados:" + sqle);
        } finally {
            Conexao.closeConnection(conn, ps);
        }
    }

    public boolean atualizar(VeiculoBeans veiculo) throws Exception {
        PreparedStatement ps = null;
        Connection conn = null;
        if (veiculo == null)
            throw new Exception("O valor passado não pode ser nulo");        
        try {
            String sql = "UPDATE veiculo SET placa = ?, motorista = ?, modelo = ?, dataCompra = ?, qtdPoltronas = ? WHERE numero = ?";
            conn = this.conn;    
            ps = conn.prepareStatement(sql);
            ps.setString(1, veiculo.getPlaca());
            ps.setString(2, veiculo.getMotorista() != null ? veiculo.getMotorista().getNome() : null);
            ps.setString(3, veiculo.getModelo());
            java.util.Date utilDate = veiculo.getDataCompra(); 
            if (utilDate != null) {
                java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime());
                ps.setDate(4, sqlDate);
            } else {
                ps.setNull(4, java.sql.Types.DATE);
            }
            ps.setInt(5, veiculo.getQtdPoltronas()); 
            ps.setString(6, veiculo.getNumero()); 
            return ps.executeUpdate() > 0;
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao atualizar dados:" + sqle);
        } finally {
            Conexao.closeConnection(conn, ps);
        }
    }

    public boolean excluir(VeiculoBeans veiculo) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        if (veiculo == null) {
            throw new Exception("O valor passado não pode ser nulo");
        }
        try {
            String sql = "DELETE FROM veiculo WHERE numero = ?";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            ps.setString(1, veiculo.getNumero());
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
            String sql = "SELECT COUNT(*) AS total FROM veiculo WHERE " + campo + " = ?";
            conn = this.conn;               
            ps = conn.prepareStatement(sql);
            ps.setString(1, valor);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("total") > 0;
            }
        } catch (SQLException sqle) {
            throw new SQLException("Erro consultar dados:" + sqle);
        } finally {
            if (closeconn == true) { 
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
            String sql = "SELECT COUNT(*) AS total FROM veiculo";
            conn = this.conn;                  
            st = conn.createStatement();
            rs = st.executeQuery(sql);
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException sqle) {
            throw new SQLException("Erro na contagem de dados:" + sqle);
        } finally {
            if (closeconn == true) { 
                Conexao.closeConnection(conn, st, rs);
            } else {
                Conexao.closeConnection(null, st, rs);                
            }    
        }
        return 0;
    }
}