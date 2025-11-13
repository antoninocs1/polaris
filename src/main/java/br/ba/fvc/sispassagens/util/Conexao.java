/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.ba.fvc.sispassagens.util;

import javax.swing.*;
import java.sql.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 *
 * @author Antonino
 */
public class Conexao {
        public Conexao() {
    }

    public Connection conn = null;
    private static final String DRIVER = "com.mysql.jdbc.Driver";
    private static final String DBNAME = "cairu";
    private static final String URL = "jdbc:mysql://localhost:3306/" + DBNAME;
    private static final String LOGIN = "root";
    private static final String SENHA = "root";
    
    public static void main(String[] args) {
        Connection conexao = null;
        try {
            Class.forName(DRIVER);
            conexao = DriverManager.getConnection(URL, LOGIN, SENHA);
            JOptionPane.showMessageDialog(null, "Conexao realizada com sucesso!");
            // System.out.println("Driver do banco de dados (JBC-ODBC) não localizado!!!");
        }   catch (ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(null, "Driver do banco de dados (JBC-ODBC) não encontrado!!!\n" + ex.toString());
            // System.out.println("Driver do banco de dados (JBC-ODBC) não localizado!!!");
        }   catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Problemas na conexao com o banco de dados\n" + ex.toString());
            // System.out.println("Ocorreu um erro ao acessar o banco: " + ex. getMessage () );
        } finally {
            closeConnection(conexao);
        }
    }
       
    public static Connection getConnection() throws Exception {
        try {
            Class.forName(DRIVER);
            return DriverManager.getConnection(URL, LOGIN, SENHA);
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    public static void closeConnection(Connection conn, Statement stmt, ResultSet rs) {
        close(conn, stmt, rs);
    }

    public static void closeConnection(Connection conn, PreparedStatement pstmt, ResultSet rs) {
        close(conn, pstmt, rs);
    }

    public static void closeConnection(Connection conn, Statement stmt) {
        close(conn, stmt, null);
    }

    public static void closeConnection(Connection conn, PreparedStatement pstmt) {
        close(conn, pstmt, null);
    }

    public static void closeConnection(Connection conn) {
        close(conn, null, null);
    }

    private static void close(Connection conn, Statement stmt, ResultSet rs) {
        try {
            if (rs != null && !rs.isClosed()) {
                rs.close();
            }
        } catch (SQLException e) {
            System.err.println("Erro ao fechar ResultSet: " + e.getMessage());
        }

        try {
            if (stmt != null && !stmt.isClosed()) {
                stmt.close();
            }
        } catch (SQLException e) {
            System.err.println("Erro ao fechar Statement: " + e.getMessage());
        }

        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            System.err.println("Erro ao fechar Connection: " + e.getMessage());
        }
    }

    //* metodo que faz conexao com o banco de dados retorna true se houve
    //* sucesso, ou false em caso negativo
    public boolean getConnection1() {
        try {
            Class.forName(DRIVER);
            conn = DriverManager.getConnection(URL, LOGIN, SENHA);
            System.out.println("Conectou");
            return true;
        } catch (ClassNotFoundException erro) {
            System.out.println("Driver nao encontrado!" + erro.toString());
            return false;
        } catch (SQLException erro) {
            System.out.println("Falha ao conectar!" + erro.toString());
            return false;
        }
    }
    
    public static Connection getConnection2() {
        try {
            Class.forName(DRIVER);
            return DriverManager.getConnection(URL, LOGIN, SENHA);
        } catch (ClassNotFoundException | SQLException ex) {
            throw new RuntimeException("Erro na conexão: ", ex);
        }
    }

    public void close1() {
        try {
            conn.close();
            System.out.println("Desconectou");
        } catch (SQLException erro) {
        }
    }
  
}
