package com.example.ClimaAPI.objetos;

import java.util.List;

public class PrevisaoCidade {

    private String cidade;
    private String pais;
    private List<PrevisaoDia> previsoes;

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public List<PrevisaoDia> getPrevisoes() {
        return previsoes;
    }

    public void setPrevisoes(List<PrevisaoDia> previsoes) {
        this.previsoes = previsoes;
    }
}
