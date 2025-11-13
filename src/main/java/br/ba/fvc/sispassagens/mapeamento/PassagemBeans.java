/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.ba.fvc.sispassagens.mapeamento;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Time;
import java.util.Date;
import java.util.Objects;

/**
 *
 * @author Antonino
 */
public class PassagemBeans implements Serializable {

    private int id_passagem;
    private VeiculoBeans id_veiculo;
    private int poltrona;
    private Date dataSaida;
    private Date horaSaida;
    private CidadeBeans cidadeOrigem;
    private CidadeBeans cidadeDestino;
    private float valorPassagem;
    private Date data_cadastro;

    public PassagemBeans() {
    }
    
    // Construtor ajustado para receber os objetos beans
    public PassagemBeans(int id_passagem, VeiculoBeans id_veiculo, int poltrona, Date dataSaida, Date horaSaida,
            CidadeBeans cidadeOrigem, CidadeBeans cidadeDestino, float valorPassagem, Date data_cadastro) {
        this.id_passagem = id_passagem;
        this.id_veiculo = id_veiculo;
        this.poltrona = poltrona;
        this.dataSaida = dataSaida;
        this.horaSaida = horaSaida;
        this.cidadeOrigem = cidadeOrigem;
        this.cidadeDestino = cidadeDestino;
        this.valorPassagem = valorPassagem;
        this.data_cadastro = data_cadastro;
    }

    public int getId_passagem() {
        return id_passagem;
    }

    public void setId_passagem(int id_passagem) {
        this.id_passagem = id_passagem;
    }

    // Getter ajustado para retornar VeiculoBeans
    public VeiculoBeans getId_veiculo() {
        return id_veiculo;
    }

    // Setter ajustado para receber VeiculoBeans
    public void setId_veiculo(VeiculoBeans id_veiculo) {
        this.id_veiculo = id_veiculo;
    }

    public int getPoltrona() {
        return poltrona;
    }

    public void setPoltrona(int poltrona) {
        this.poltrona = poltrona;
    }

    public Date getDataSaida() {
        return dataSaida;
    }

    public void setDataSaida(Date dataSaida) {
        this.dataSaida = dataSaida;
    }

    public Date getHoraSaida() {
        return horaSaida;
    }

    public void setHoraSaida(Date horaSaida) {
        this.horaSaida = horaSaida;
    }

    // Getter ajustado para retornar CidadeBeans
    public CidadeBeans getCidadeOrigem() {
        return cidadeOrigem;
    }

    // Setter ajustado para receber CidadeBeans
    public void setCidadeOrigem(CidadeBeans cidadeOrigem) {
        this.cidadeOrigem = cidadeOrigem;
    }

    // Getter ajustado para retornar CidadeBeans
    public CidadeBeans getCidadeDestino() {
        return cidadeDestino;
    }

    // Setter ajustado para receber CidadeBeans
    public void setCidadeDestino(CidadeBeans cidadeDestino) {
        this.cidadeDestino = cidadeDestino;
    }

    public float getValorPassagem() {
        return valorPassagem;
    }

    public void setValorPassagem(float valorPassagem) {
        this.valorPassagem = valorPassagem;
    }

    public Date getData_cadastro() {
        return data_cadastro;
    }

    public void setData_cadastro(Date data_cadastro) {
        this.data_cadastro = data_cadastro;
    }
    
    // Método utilitário para retornar a chave estrangeira (FK) real para o banco de dados
    public String getId_veiculoFK() {
        return id_veiculo != null ? id_veiculo.getNumero() : null;
    }
    
    // Método utilitário para retornar a FK real da cidade de origem
    public String getNomeOrigemFK() {
        return cidadeOrigem != null ? cidadeOrigem.getNomeCidade() : null;
    }
    
    // Método utilitário para retornar a FK real da cidade de destino
    public String getNomeDestinoFK() {
        return cidadeDestino != null ? cidadeDestino.getNomeCidade() : null;
    }
    
    @Override
    public String toString() {
        // Usa o método getter do VeiculoBeans e CidadeBeans para visualização
        return "Passagem{" + "id_passagem=" + id_passagem + 
               ", id_veiculo=" + (id_veiculo != null ? id_veiculo.getNumero() : "N/A") + 
               ", dataSaida=" + dataSaida + ", horaSaida=" + horaSaida + 
               ", cidadeOrigem=" + (cidadeOrigem != null ? cidadeOrigem.getNomeCidade() : "N/A") + 
               ", cidadeDestino=" + (cidadeDestino != null ? cidadeDestino.getNomeCidade() : "N/A") + '}';
    }

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 67 * hash + this.id_passagem;
        // Ajustado para usar o hashcode do objeto VeiculoBeans
        hash = 67 * hash + Objects.hashCode(this.id_veiculo); 
        hash = 67 * hash + this.poltrona;
        hash = 67 * hash + Objects.hashCode(this.dataSaida);
        hash = 67 * hash + Objects.hashCode(this.horaSaida);
        // Ajustado para usar o hashcode dos objetos CidadeBeans
        hash = 67 * hash + Objects.hashCode(this.cidadeOrigem);
        hash = 67 * hash + Objects.hashCode(this.cidadeDestino);
        hash = 67 * hash + Float.floatToIntBits(this.valorPassagem);
        hash = 67 * hash + Objects.hashCode(this.data_cadastro);
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        final PassagemBeans other = (PassagemBeans) obj;
        if (this.id_passagem != other.id_passagem) {
            return false;
        }
        if (this.poltrona != other.poltrona) {
            return false;
        }
        if (Float.floatToIntBits(this.valorPassagem) != Float.floatToIntBits(other.valorPassagem)) {
            return false;
        }
        // A comparação agora usa o método equals() dos objetos associados
        if (!Objects.equals(this.id_veiculo, other.id_veiculo)) {
            return false;
        }
        if (!Objects.equals(this.cidadeOrigem, other.cidadeOrigem)) {
            return false;
        }
        if (!Objects.equals(this.cidadeDestino, other.cidadeDestino)) {
            return false;
        }
        if (!Objects.equals(this.dataSaida, other.dataSaida)) {
            return false;
        }
        if (!Objects.equals(this.horaSaida, other.horaSaida)) {
            return false;
        }
        return Objects.equals(this.data_cadastro, other.data_cadastro);
    }
}