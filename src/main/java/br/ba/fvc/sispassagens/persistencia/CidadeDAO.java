/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.ba.fvc.sispassagens.persistencia;

/**
 *
 * @author Antonino
 */
import br.ba.fvc.sispassagens.mapeamento.CidadeBeans;
import br.ba.fvc.sispassagens.util.Conexao;
import java.sql.*;
import java.util.*;

public class CidadeDAO {

    Connection conn;
    /** Creates a new instance of ClienteDAO */
    public CidadeDAO()throws Exception{
        try {
            this.conn = Conexao.getConnection();
        } catch(Exception e) {
            throw new SQLException("Erro ao conectar o banco de dados" + ":\n" + e.getMessage());
        }
    }  

    public List<CidadeBeans> listarTodas(boolean closeconn) throws SQLException {
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            String sql = "SELECT * FROM cidade ORDER BY idcidade";
            conn = this.conn;                
            st = conn.createStatement();
            rs = st.executeQuery(sql);
            List<CidadeBeans> lista = new ArrayList<>();            
            while (rs.next()) {
                lista.add(new CidadeBeans(
                        rs.getString("idcidade"),
                        rs.getString("nomecidade"),
                        rs.getString("uf")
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

    public CidadeBeans buscarPorId(String id, boolean closeconn) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        if (id == null)
            throw new Exception("O valor passado não pode ser nulo");         
        try {
            String sql = "SELECT * FROM cidade WHERE idcidade = ?";
            conn = this.conn;             
            ps = conn.prepareStatement(sql);
            ps.setString(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return new CidadeBeans(
                        rs.getString("idcidade"),
                        rs.getString("nomecidade"),
                        rs.getString("uf")
                );
            }
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao buscar dados por código:" + sqle);
        } finally {
            if (closeconn == true) { 
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);                
            }
        }
        return null;
    }

    public List<CidadeBeans> buscarPorNome(String nome, boolean closeconn) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        if (nome == null)
            throw new Exception("O valor passado não pode ser nulo");         
        try {
            String sql = "SELECT * FROM cidade WHERE nomecidade LIKE ? ORDER BY idcidade";
            conn = this.conn; 
            ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + nome + "%");
            rs = ps.executeQuery();
            List<CidadeBeans> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(new CidadeBeans(
                        rs.getString("idcidade"),
                        rs.getString("nomecidade"),
                        rs.getString("uf")
                ));
            }
            return lista;            
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao buscar dados por nome:" + sqle);
        } finally {
            if (closeconn == true) { 
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);                
            }
        }
    }
    
    public CidadeBeans buscarPrimeiraPorNome(String nome, boolean closeconn) throws Exception {
    Connection conn = null;
    PreparedStatement ps = null;
    ResultSet rs = null;
    if (nome == null || nome.trim().isEmpty()) {
        throw new Exception("O nome não pode ser nulo ou vazio");
    }
    try {
        String sql = "SELECT * FROM cidade WHERE nomeCidade = ? LIMIT 1";
        conn = this.conn;
        ps = conn.prepareStatement(sql);
        ps.setString(1, nome);
        rs = ps.executeQuery();
        
        if (rs.next()) {
            return new CidadeBeans(
                rs.getString("idcidade"),
                rs.getString("nomeCidade"),
                rs.getString("uf")
            );
        }
    } catch (SQLException sqle) {
        throw new SQLException("Erro ao buscar cidade por nome: " + sqle);
        } finally {
            if (closeconn == true) {
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);
            }
        }
    return null;
}

    public CidadeBeans buscarPorNomeExato(String nome, boolean closeconn) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        if (nome == null) {
            throw new Exception("O valor passado não pode ser nulo");
        }
        try {
            // CORREÇÃO: Busca exata ao invés de LIKE
            String sql = "SELECT * FROM cidade WHERE nomecidade = ? ORDER BY idcidade LIMIT 1";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            ps.setString(1, nome);
            rs = ps.executeQuery();

            if (rs.next()) {
                return new CidadeBeans(
                        rs.getString("idcidade"),
                        rs.getString("nomecidade"),
                        rs.getString("uf")
                );
            }
            return null;
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao buscar dados por nome exato:" + sqle);
        } finally {
            if (closeconn == true) {
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);
            }
        }
    }

    public boolean inserir(CidadeBeans cidade) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        if (cidade == null)
            throw new Exception("O valor passado não pode ser nulo");        
        try { 
            String sql = "INSERT INTO cidade (idcidade, nomecidade, uf) VALUES (?, ?, ?)";
            conn = this.conn;    
            ps = conn.prepareStatement(sql);
            ps.setString(1, cidade.getIdCidade());
            ps.setString(2, cidade.getNomeCidade());
            ps.setString(3, cidade.getUf());
            return ps.executeUpdate() > 0;
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao inserir dados:" + sqle);
        } finally {
            Conexao.closeConnection(conn, ps);
        }
    }

    public boolean atualizar(CidadeBeans cidade) throws Exception {
        PreparedStatement ps = null;
        Connection conn = null;
        if (cidade == null)
            throw new Exception("O valor passado não pode ser nulo");
        try { 
            String sql = "UPDATE cidade SET nomecidade = ?, uf = ? WHERE idcidade = ?";
            conn = this.conn;                
            ps = conn.prepareStatement(sql);
            ps.setString(1, cidade.getNomeCidade());
            ps.setString(2, cidade.getUf());
            ps.setString(3, cidade.getIdCidade());
            return ps.executeUpdate() > 0;
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao atualizar dados:" + sqle);
        } finally {
            Conexao.closeConnection(conn, ps);
        }
    }

    public boolean excluir(CidadeBeans cidade) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        if (cidade== null) {
            throw new Exception("O valor passado não pode ser nulo");
        }
        try {
            String sql = "DELETE FROM cidade WHERE idcidade = ?";
            conn = this.conn;                
            ps = conn.prepareStatement(sql);
            ps.setString(1, cidade.getIdCidade());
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
            String sql = "SELECT COUNT(*) AS total FROM cidade WHERE " + campo + " = ?";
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
            String sql = "SELECT COUNT(*) AS total FROM cidade";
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
