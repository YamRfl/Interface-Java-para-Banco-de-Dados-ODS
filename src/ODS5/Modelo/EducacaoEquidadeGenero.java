package ODS5.Modelo;

public class EducacaoEquidadeGenero {

    private int id_educacao;
    private int ano;
    private String unidade_federativa;
    private String nivel_ensino;
    private String area_conhecimento;
    private double porcentagem_mulheres;
    private double porcentagem_homens;
    private int total_matriculas;
    private int matriculas_mulheres;
    private double taxa_conclusao_mulheres;
    private String fonte;
    private String observacoes;

    // Getters e Setters
    public int getId_educacao() {
        return id_educacao;
    }

    public void setId_educacao(int id_educacao) {
        this.id_educacao = id_educacao;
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

    public String getNivel_ensino() {
        return nivel_ensino;
    }

    public void setNivel_ensino(String nivel_ensino) {
        this.nivel_ensino = nivel_ensino;
    }

    public String getArea_conhecimento() {
        return area_conhecimento;
    }

    public void setArea_conhecimento(String area_conhecimento) {
        this.area_conhecimento = area_conhecimento;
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

    public int getTotal_matriculas() {
        return total_matriculas;
    }

    public void setTotal_matriculas(int total_matriculas) {
        this.total_matriculas = total_matriculas;
    }

    public int getMatriculas_mulheres() {
        return matriculas_mulheres;
    }

    public void setMatriculas_mulheres(int matriculas_mulheres) {
        this.matriculas_mulheres = matriculas_mulheres;
    }

    public double getTaxa_conclusao_mulheres() {
        return taxa_conclusao_mulheres;
    }

    public void setTaxa_conclusao_mulheres(double taxa_conclusao_mulheres) {
        this.taxa_conclusao_mulheres = taxa_conclusao_mulheres;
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