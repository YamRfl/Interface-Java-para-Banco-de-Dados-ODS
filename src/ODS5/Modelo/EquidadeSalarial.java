package ODS5.Modelo;

public class EquidadeSalarial {

    private int id_salario;
    private int ano;
    private String unidade_federativa;
    private String setor_economico;
    private String ocupacao;
    private double salario_medio_homens;
    private double salario_medio_mulheres;
    private double diferenca_salarial_percentual;
    private double horas_trabalho_semanais;
    private String raca_cor;
    private String faixa_etaria;
    private String fonte;
    private String observacoes;

    // Getters e Setters
    public int getId_salario() {
        return id_salario;
    }

    public void setId_salario(int id_salario) {
        this.id_salario = id_salario;
    }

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

    public String getSetor_economico() {
        return setor_economico;
    }

    public void setSetor_economico(String setor_economico) {
        this.setor_economico = setor_economico;
    }

    public String getOcupacao() {
        return ocupacao;
    }

    public void setOcupacao(String ocupacao) {
        this.ocupacao = ocupacao;
    }

    public double getSalario_medio_homens() {
        return salario_medio_homens;
    }

    public void setSalario_medio_homens(double salario_medio_homens) {
        this.salario_medio_homens = salario_medio_homens;
    }

    public double getSalario_medio_mulheres() {
        return salario_medio_mulheres;
    }

    public void setSalario_medio_mulheres(double salario_medio_mulheres) {
        this.salario_medio_mulheres = salario_medio_mulheres;
    }

    public double getDiferenca_salarial_percentual() {
        return diferenca_salarial_percentual;
    }

    public void setDiferenca_salarial_percentual(double diferenca_salarial_percentual) {
        this.diferenca_salarial_percentual = diferenca_salarial_percentual;
    }

    public double getHoras_trabalho_semanais() {
        return horas_trabalho_semanais;
    }

    public void setHoras_trabalho_semanais(double horas_trabalho_semanais) {
        this.horas_trabalho_semanais = horas_trabalho_semanais;
    }

    public String getRaca_cor() {
        return raca_cor;
    }

    public void setRaca_cor(String raca_cor) {
        this.raca_cor = raca_cor;
    }

    public String getFaixa_etaria() {
        return faixa_etaria;
    }

    public void setFaixa_etaria(String faixa_etaria) {
        this.faixa_etaria = faixa_etaria;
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