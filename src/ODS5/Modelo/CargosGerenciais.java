package ODS5.Modelo;

public class CargosGerenciais {

    private int ano;
    private String unidade_federativa;
    private double porcentagem_mulheres;
    private double porcentagem_homens;
    private int numero_total_cargos;
    private int numero_mulheres;
    private String grupo_ocupacional;
    private String fonte;
    private String observacoes;

    // Getters e Setters
    public int getAno() {
        return ano;
    }

    public void setAno(int ano) {
        this.ano = ano;
    }

    public String getUnidade_federativa() {
        return unidade_federativa;
    }

    public void setUnidade_federativa(String unidade_federativa) {
        this.unidade_federativa = unidade_federativa;
    }

    public double getPorcentagem_mulheres() {
        return porcentagem_mulheres;
    }

    public void setPorcentagem_mulheres(double porcentagem_mulheres) {
        this.porcentagem_mulheres = porcentagem_mulheres;
    }

    public double getPorcentagem_homens() {
        return porcentagem_homens;
    }

    public void setPorcentagem_homens(double porcentagem_homens) {
        this.porcentagem_homens = porcentagem_homens;
    }

    public int getNumero_total_cargos() {
        return numero_total_cargos;
    }

    public void setNumero_total_cargos(int numero_total_cargos) {
        this.numero_total_cargos = numero_total_cargos;
    }

    public int getNumero_mulheres() {
        return numero_mulheres;
    }

    public void setNumero_mulheres(int numero_mulheres) {
        this.numero_mulheres = numero_mulheres;
    }

    public String getGrupo_ocupacional() {
        return grupo_ocupacional;
    }

    public void setGrupo_ocupacional(String grupo_ocupacional) {
        this.grupo_ocupacional = grupo_ocupacional;
    }

    public String getFonte() {
        return fonte;
    }

    public void setFonte(String fonte) {
        this.fonte = fonte;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }
}