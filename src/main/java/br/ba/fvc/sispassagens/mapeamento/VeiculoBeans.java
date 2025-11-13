/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.ba.fvc.sispassagens.mapeamento;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

/**
 *
 * @author Antonino
 */
public class VeiculoBeans implements Serializable {

    private String numero;
    private String placa;
    private UsuarioBeans motorista;
    private String modelo;
    private Date dataCompra;
    private int qtdPoltronas;

    public VeiculoBeans(String numero, String placa, UsuarioBeans motorista, String modelo, Date dataCompra, int qtdPoltronas) {
        this.numero = numero;
        this.placa = placa;
        this.motorista = motorista;
        this.modelo = modelo;
        this.dataCompra = dataCompra;
        this.qtdPoltronas = qtdPoltronas;
    }

    public VeiculoBeans(String numero, String placa, String motoristaNome, String modelo, Date dataCompra, int qtdPoltronas) {
        this.numero = numero;
        this.placa = placa;
        this.motorista = new UsuarioBeans();
        this.motorista.setNome(motoristaNome);
        this.modelo = modelo;
        this.dataCompra = dataCompra;
        this.qtdPoltronas = qtdPoltronas;
    }
    
    public VeiculoBeans(String numero, String placa, String modelo, int qtdPoltronas) {
        this.numero = numero;
        this.placa = placa;
        this.modelo = modelo;
        this.qtdPoltronas = qtdPoltronas;
    }

    public VeiculoBeans() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) { 
        this.numero = numero;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public UsuarioBeans getMotorista() {
        return motorista;
    }

    public void setMotorista(UsuarioBeans motorista) {
        this.motorista = motorista;
    }
    
    public String getMotoristaNome() {
        return motorista != null ? motorista.getNome() : "";
    }

        public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) { 
        this.modelo = modelo;
    }
    
    public Date getDataCompra() { 
        return dataCompra;
    }

    public void setDataCompra(Date dataCompra) { 
        this.dataCompra = dataCompra;
    }

    public int getQtdPoltronas() { 
        return qtdPoltronas;
    }

    public void setQtdPoltronas(int qtdPoltronas) { 
        this.qtdPoltronas = qtdPoltronas;
    }
    
    @Override
    public String toString() {
        return numero;
    }
    
    @Override
    public int hashCode() {
        int hash = 7;
        hash = 83 * hash + Objects.hashCode(this.numero);
        hash = 83 * hash + Objects.hashCode(this.placa);
        hash = 83 * hash + Objects.hashCode(this.motorista);
        hash = 83 * hash + Objects.hashCode(this.modelo);
        hash = 83 * hash + Objects.hashCode(this.dataCompra);
        hash = 83 * hash + this.qtdPoltronas;
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final VeiculoBeans other = (VeiculoBeans) obj;
        if (this.qtdPoltronas != other.qtdPoltronas) {
            return false;
        }
        if (!Objects.equals(this.numero, other.numero)) {
            return false;
        }
        if (!Objects.equals(this.placa, other.placa)) {
            return false;
        }
        if (!Objects.equals(this.motorista, other.motorista)) {
            return false;
        }
        if (!Objects.equals(this.modelo, other.modelo)) {
            return false;
        }
        return Objects.equals(this.dataCompra, other.dataCompra);
    }
}