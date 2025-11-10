package ODS5.Modelo;

/**
 * Esta classe representa o modelo de dados para a tabela 
 * 'TrabalhoDomestico_Cuidados' do banco ods5.
 */
public class TrabalhoDomestico {
    
    // Campos baseados na tabela
    private int id_trabalho;
    private int ano;
    private String sexo;
    private double media_horas_semana;
    private String raca_cor;
    private String unidade_federativa;
    private String observacoes;

    // Getters e Setters
    public int getId_trabalho() {
        return id_trabalho;
    }

    public void setId_trabalho(int id_trabalho) {
        this.id_trabalho = id_trabalho;
    }

    public int getAno() {
        return ano;
    }

    public void setAno(int ano) {
        this.ano = ano;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public double getMedia_horas_semana() {
        return media_horas_semana;
    }

    public void setMedia_horas_semana(double media_horas_semana) {
        this.media_horas_semana = media_horas_semana;
    }

    public String getRaca_cor() {
        return raca_cor;
    }

    public void setRaca_cor(String raca_cor) {
        this.raca_cor = raca_cor;
    }

    public String getUnidade_federativa() {
        return unidade_federativa;
    }

    public void setUnidade_federativa(String unidade_federativa) {
        this.unidade_federativa = unidade_federativa;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }
}