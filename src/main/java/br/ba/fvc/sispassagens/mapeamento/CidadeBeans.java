/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.ba.fvc.sispassagens.mapeamento;

import java.io.Serializable;
import java.util.Objects;

/**
 *
 * @author Antonino
 */
public class CidadeBeans implements Serializable{

    private String idCidade;
    private String nomeCidade;
    private String uf;

    public CidadeBeans() {
    }

    public CidadeBeans(String idCidade, String nomeCidade, String uf) {
        this.idCidade = idCidade;
        this.nomeCidade = nomeCidade;
        this.uf = uf;
    }

    public String getIdCidade() {
        return idCidade;
    }

    public void setIdCidade(String idCidade) {
        this.idCidade = idCidade;
    }

    public String getNomeCidade() {
        return nomeCidade;
    }

    public void setNomeCidade(String nomeCidade) {
        this.nomeCidade = nomeCidade;
    }

    public String getUf() {
        return uf;
    }

    public void setUf(String uf) {
        this.uf = uf;
    }

    @Override
    public String toString() {
        return nomeCidade + " (" + uf + ")";
    }
    
    @Override
    public int hashCode() {
        int hash = 5;
        hash = 29 * hash + Objects.hashCode(this.idCidade);
        hash = 29 * hash + Objects.hashCode(this.nomeCidade);
        hash = 29 * hash + Objects.hashCode(this.uf);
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
        final CidadeBeans other = (CidadeBeans) obj;
        if (!Objects.equals(this.idCidade, other.idCidade)) {
            return false;
        }
        if (!Objects.equals(this.nomeCidade, other.nomeCidade)) {
            return false;
        }
        return Objects.equals(this.uf, other.uf);
    }
}
