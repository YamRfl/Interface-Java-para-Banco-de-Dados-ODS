package ODS5.Modelo;

/**
 * Esta classe representa o modelo de dados para a view 
 * 'vw_Analise_Genero_Trabalho_Gerencia' do banco ods5.
 */
public class AnaliseGenero {
    
    private int ano;
    private String unidade_federativa;
    private String sexo;
    private double horas_trabalho_domestico;
    private double porcentagem_em_gerencia;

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

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public double getHoras_trabalho_domestico() {
        return horas_trabalho_domestico;
    }

    public void setHoras_trabalho_domestico(double horas_trabalho_domestico) {
        this.horas_trabalho_domestico = horas_trabalho_domestico;
    }

    public double getPorcentagem_em_gerencia() {
        return porcentagem_em_gerencia;
    }

    public void setPorcentagem_em_gerencia(double porcentagem_em_gerencia) {
        this.porcentagem_em_gerencia = porcentagem_em_gerencia;
    }
}