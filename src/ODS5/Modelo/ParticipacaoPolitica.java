package ODS5.Modelo;

public class ParticipacaoPolitica {

    private int id_politica;
    private int ano;
    private String unidade_federativa;
    private String cargo;
    private int total_cargos;
    private int mulheres_eleitas;
    private double porcentagem_mulheres;
    private int candidatas_mulheres;
    private double taxa_eleicao_mulheres;
    private String recorte_partidario;
    private String fonte;
    private String observacoes;

    // Getters e Setters
    public int getId_politica() {
        return id_politica;
    }

    public void setId_politica(int id_politica) {
        this.id_politica = id_politica;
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

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public int getTotal_cargos() {
        return total_cargos;
    }

    public void setTotal_cargos(int total_cargos) {
        this.total_cargos = total_cargos;
    }

    public int getMulheres_eleitas() {
        return mulheres_eleitas;
    }

    public void setMulheres_eleitas(int mulheres_eleitas) {
        this.mulheres_eleitas = mulheres_eleitas;
    }

    public double getPorcentagem_mulheres() {
        return porcentagem_mulheres;
    }

    public void setPorcentagem_mulheres(double porcentagem_mulheres) {
        this.porcentagem_mulheres = porcentagem_mulheres;
    }

    public int getCandidatas_mulheres() {
        return candidatas_mulheres;
    }

    public void setCandidatas_mulheres(int candidatas_mulheres) {
        this.candidatas_mulheres = candidatas_mulheres;
    }

    public double getTaxa_eleicao_mulheres() {
        return taxa_eleicao_mulheres;
    }

    public void setTaxa_eleicao_mulheres(double taxa_eleicao_mulheres) {
        this.taxa_eleicao_mulheres = taxa_eleicao_mulheres;
    }

    public String getRecorte_partidario() {
        return recorte_partidario;
    }

    public void setRecorte_partidario(String recorte_partidario) {
        this.recorte_partidario = recorte_partidario;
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