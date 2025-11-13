/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.ba.fvc.sispassagens.persistencia;

import br.ba.fvc.sispassagens.util.Conexao;
import br.ba.fvc.sispassagens.mapeamento.UsuarioBeans;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Antonino
 */
public class UsuarioDAO {

    Connection conn;
    /** Creates a new instance of ClienteDAO */
    public UsuarioDAO()throws Exception{
        try {
            this.conn = Conexao.getConnection();
        } catch(Exception e) {
            throw new SQLException("Erro ao conectar o banco de dados" + ":\n" + e.getMessage());
        }
    } 
    
    public List<UsuarioBeans> listarTodas(boolean closeconn) throws SQLException {
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            String sql = "SELECT * FROM usuario ORDER BY nome";
            conn = this.conn;    
            st = conn.createStatement();
            rs = st.executeQuery(sql);
            List<UsuarioBeans> lista = new ArrayList<>();            
            while (rs.next()) {
                lista.add(new UsuarioBeans(
                        rs.getString("nome"),
                        rs.getString("cargo"),
                        rs.getString("login"),
                        rs.getString("senha"),
                        rs.getString("email")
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

    public UsuarioBeans buscarPorLogin(String login, boolean closeconn) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        if (login == null)
            throw new Exception("O valor passado não pode ser nulo");
        try {
            String sql = "SELECT * FROM usuario WHERE login = ?";
            conn = this.conn;            
            ps = conn.prepareStatement(sql);
            ps.setString(1, login);
            rs = ps.executeQuery();
            if (rs.next()) {
                return new UsuarioBeans(
                        rs.getString("nome"),
                        rs.getString("cargo"),
                        rs.getString("login"),
                        rs.getString("senha"),
                        rs.getString("email")
                );
            }
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao buscar usuário por login:" + sqle);
        } finally {
            if (closeconn == true) { 
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);                
            }
        }
        return null;
    }

    public List<UsuarioBeans> buscarPorNome(String nome, boolean closeconn) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        if (nome == null)
            throw new Exception("O valor passado não pode ser nulo");
        try {
            String sql = "SELECT * FROM usuario WHERE nome LIKE ? ORDER BY nome";
            conn = this.conn;            
            ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + nome + "%");
            rs = ps.executeQuery();
            List<UsuarioBeans> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(new UsuarioBeans(
                        rs.getString("nome"),
                        rs.getString("cargo"),
                        rs.getString("login"),
                        rs.getString("senha"),
                        rs.getString("email")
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

    public boolean inserir(UsuarioBeans usuario) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        if (usuario == null)
            throw new Exception("O valor passado não pode ser nulo");
        try {
            String sql = "INSERT INTO usuario (nome, cargo, login, senha, email) VALUES (?, ?, ?, ?, ?)";
            conn = this.conn;            
            ps = conn.prepareStatement(sql);
            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getCargo());
            ps.setString(3, usuario.getLogin());
            ps.setString(4, usuario.getSenha());
            ps.setString(5, usuario.getEmail());
            return ps.executeUpdate() > 0;
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao inserir dados:" + sqle);
        } finally {
            Conexao.closeConnection(conn, ps);
        }
    }

    public boolean atualizar(UsuarioBeans usuario) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        if (usuario == null)
            throw new Exception("O valor passado não pode ser nulo");
        try {
            String sql = "UPDATE usuario SET nome = ?, cargo = ?, login = ?, senha = ?, email = ? WHERE login = ?";
            conn = this.conn;            
            ps = conn.prepareStatement(sql);
            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getCargo());
            ps.setString(3, usuario.getLogin());
            ps.setString(4, usuario.getSenha());
            ps.setString(5, usuario.getEmail());
            ps.setString(6, usuario.getLogin());
            return ps.executeUpdate() > 0;
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao atualizar dados:" + sqle);
        } finally {
            Conexao.closeConnection(conn, ps);
        }
    }

     public boolean excluir(UsuarioBeans usuario) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        if (usuario == null) {
            throw new Exception("O valor passado não pode ser nulo");
        }
        try {
            String sql = "DELETE FROM usuario WHERE login = ?";
            conn = this.conn;
            ps = conn.prepareStatement(sql);
            ps.setString(1, usuario.getLogin());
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
            String sql = "SELECT COUNT(*) AS total FROM usuario WHERE " + campo + " = ?";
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
            String sql = "SELECT COUNT(*) AS total FROM usuario";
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
    
    public List<UsuarioBeans> listarMotoristas() throws Exception {
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;        
        try {
            String sql = "SELECT * FROM usuario WHERE LOWER(cargo) = 'motorista' ORDER BY nome";
            conn = this.conn;
            st = conn.createStatement();
            rs = st.executeQuery(sql);
            List<UsuarioBeans> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(new UsuarioBeans(
                        rs.getString("nome"),
                        rs.getString("cargo"),
                        rs.getString("login"),
                        rs.getString("senha"),
                        rs.getString("email")
                ));
            }
            return lista;            
        } catch (SQLException sqle) {
            throw new SQLException("Erro ao listar motoristas:" + sqle);
        } finally {
            Conexao.closeConnection(conn, st, rs);
        }
    }
  
}
