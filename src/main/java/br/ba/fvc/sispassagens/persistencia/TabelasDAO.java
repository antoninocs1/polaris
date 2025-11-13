/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.ba.fvc.sispassagens.persistencia;

import br.ba.fvc.sispassagens.util.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Antonino
 */
public class TabelasDAO {

    Connection conn;

    public TabelasDAO() throws Exception {
        try {
            this.conn = Conexao.getConnection();
        } catch (Exception e) {
            throw new Exception("Erro: " + ":\n" + e.getMessage());
        }
    }

    public DefaultTableModel executarConsultaSQL(String cmdSQL, boolean closeconn) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        if (cmdSQL == null) {
            throw new Exception("O valor passado não pode ser nulo");
        }
        try {
            conn = Conexao.getConnection();
            ps = conn.prepareStatement(cmdSQL);
            rs = ps.executeQuery();
            // Monta dinamicamente o modelo da tabela
            DefaultTableModel tableModel = new DefaultTableModel();
            int qtdeColunas = rs.getMetaData().getColumnCount();
            // Adiciona os nomes das colunas no modelo
            for (int i = 1; i <= qtdeColunas; i++) {
                tableModel.addColumn(rs.getMetaData().getColumnName(i));
            }
            // Adiciona as linhas com os dados
            while (rs.next()) {
                Object[] dados = new Object[qtdeColunas];
                for (int i = 1; i <= qtdeColunas; i++) {
                    dados[i - 1] = rs.getObject(i);
                }
                tableModel.addRow(dados);
            }
            return tableModel;
        } catch (SQLException sqle) {
            throw new SQLException("Falha na conexão com o banco de dados:" + sqle);
        } finally {
            if (closeconn) {
                Conexao.closeConnection(conn, ps, rs);
            } else {
                Conexao.closeConnection(null, ps, rs);
            }
        }
    }

    public int executarComandoSQL(String cmdSQL, boolean closeconn) throws Exception {
        Connection conn = null;
        PreparedStatement ps = null;
        if (cmdSQL == null) {
            throw new Exception("O valor passado não pode ser nulo");
        }
        try {
            conn = Conexao.getConnection();
            ps = conn.prepareStatement(cmdSQL);
            return ps.executeUpdate();
        } catch (SQLException sqle) {
            throw new SQLException("Falha na conexão com o banco de dados:" + sqle);
        } finally {
            if (closeconn) {
                Conexao.closeConnection(conn, ps);
            } else {
                Conexao.closeConnection(null, ps);
            }
        }
    }
}
