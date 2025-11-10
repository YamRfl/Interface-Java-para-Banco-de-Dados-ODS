package ODS5.Modelo;

public class ViolenciaMulher {

    private int id_violencia;
    private int ano;
    private String unidade_federativa;
    private String tipo_violencia;
    private int total_ocorrencias;
    private double taxa_por_100mil;
    private int vitimas_mulheres;
    private String faixa_etaria;
    private String raca_cor;
    private String relacionamento_agressor;
    private String fonte;
    private String observacoes;

    // Getters e Setters
    public int getId_violencia() {
        return id_violencia;
    }

    public void setId_violencia(int id_violencia) {
        this.id_violencia = id_violencia;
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

    public String getTipo_violencia() {
        return tipo_violencia;
    }

    public void setTipo_violencia(String tipo_violencia) {
        this.tipo_violencia = tipo_violencia;
    }

    public int getTotal_ocorrencias() {
        return total_ocorrencias;
    }

    public void setTotal_ocorrencias(int total_ocorrencias) {
        this.total_ocorrencias = total_ocorrencias;
    }

    public double getTaxa_por_100mil() {
        return taxa_por_100mil;
    }

    public void setTaxa_por_100mil(double taxa_por_100mil) {
        this.taxa_por_100mil = taxa_por_100mil;
    }

    public int getVitimas_mulheres() {
        return vitimas_mulheres;
    }

    public void setVitimas_mulheres(int vitimas_mulheres) {
        this.vitimas_mulheres = vitimas_mulheres;
    }

    public String getFaixa_etaria() {
        return faixa_etaria;
    }

    public void setFaixa_etaria(String faixa_etaria) {
        this.faixa_etaria = faixa_etaria;
    }

    public String getRaca_cor() {
        return raca_cor;
    }

    public void setRaca_cor(String raca_cor) {
        this.raca_cor = raca_cor;
    }

    public String getRelacionamento_agressor() {
        return relacionamento_agressor;
    }

    public void setRelacionamento_agressor(String relacionamento_agressor) {
        this.relacionamento_agressor = relacionamento_agressor;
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