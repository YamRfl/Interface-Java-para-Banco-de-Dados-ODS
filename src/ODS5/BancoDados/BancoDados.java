package ODS5.BancoDados;

// Import do modelo original
import ODS5.Modelo.TrabalhoDomestico; 

// Imports dos novos modelos
import ODS5.Modelo.CargosGerenciais;
import ODS5.Modelo.ViolenciaMulher;
import ODS5.Modelo.EducacaoEquidadeGenero;
import ODS5.Modelo.ParticipacaoPolitica;
import ODS5.Modelo.EquidadeSalarial;
import ODS5.Modelo.AnaliseGenero; // <-- IMPORT EXISTENTE

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap; // <-- NOVA IMPORTAÇÃO
import java.util.Map;     // <-- NOVA IMPORTAÇÃO

public class BancoDados {
    private Connection conn;
    public boolean status = false;

    public BancoDados() {
       this.conn = null;
    }
    
    // Metodo de conexao com o banco de dados
    public void ConectarBancoDados() {
        
        try {
            // 1. Carregando o JDBC Driver (Driver mais moderno)
            String driverName = "com.mysql.cj.jdbc.Driver";
            Class.forName(driverName);
            
            // 2. Configurando a conexão
            String serverName = "localhost";
            String mydatabase = "ods5"; // <-- Correto (baseado no script)
            
            // *** LINHA MODIFICADA (Recomendado) *** // Adicionado &useSSL=false&allowPublicKeyRetrieval=true para compatibilidade com drivers modernos
            String url = "jdbc:mysql://" + serverName + "/" + mydatabase + "?useTimezone=true&serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true";
            
            String username = "root";
            
            // IMPORTANTE: Insira sua senha do MySQL aqui
            String password = "senha"; // <-- VERIFIQUE SE ESTA É SUA SENHA CORRETA
    
            this.conn = DriverManager.getConnection(url, username, password);

            this.conn.setAutoCommit(false);
                
            if (this.conn != null) {
                this.status = true; 
            } else {
                this.status = false;
            }
            
        } catch (ClassNotFoundException e) {
            System.out.println("O driver especificado nao foi encontrado (MySQL Connector/J).");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("Nao foi possivel conectar ao Banco de Dados (verifique usuario, senha e se o MySQL está rodando).");
            e.printStackTrace();
        }
   }
    
    // Método que fecha sua transação
    public boolean FecharTransacao() {
        try {
            if (this.conn != null && !this.conn.isClosed()) {
                this.conn.close();
                this.status = false;
            }
            return true;
        } catch (SQLException e) {
            System.out.println("Erro ao fechar o banco de dados!");
            return false;
     }
    }
    
    // Método Update, Insert, Delete (Genérico)
    public boolean TransacaoSQl(String sql) {
        PreparedStatement stmt = null;
        try {
            if (this.conn != null) {
                stmt = this.conn.prepareStatement(sql);
                stmt.executeUpdate();
                this.conn.commit();
                return true;
            }
        } catch (SQLException ex) {
            System.out.println("Erro na transação: " + ex.getMessage()); 
            try {
                if(this.conn != null) this.conn.rollback();
            } catch (SQLException rollEx) {
                System.out.println("Erro ao reverter transação: " + rollEx.getMessage());
            }
            return false;
        } finally {
             try {
                if (stmt != null) stmt.close();
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return false;
    }
    
    // --- MÉTODOS DE CONSULTA (SELECT) ---

    /**
     * Busca dados da tabela TrabalhoDomestico_Cuidados.
     * (Método 'SelectDados' original, renomeado para clareza).
     */
    public ArrayList<TrabalhoDomestico> SelectTrabalhoDomestico(String sql) {
        
        ResultSet rs = null;
        PreparedStatement stmt = null;
        ArrayList<TrabalhoDomestico> ListaRegistro = new ArrayList<>();
        
        try {
            if (this.conn != null) {
                stmt = this.conn.prepareStatement(sql);
                rs = stmt.executeQuery();
                
                while (rs.next()) {
                    TrabalhoDomestico td = new TrabalhoDomestico();
                    td.setId_trabalho(rs.getInt("id_trabalho"));
                    td.setAno(rs.getInt("ano"));
                    td.setSexo(rs.getString("sexo"));
                    td.setMedia_horas_semana(rs.getDouble("media_horas_semana"));
                    td.setRaca_cor(rs.getString("raca_cor"));
                    td.setUnidade_federativa(rs.getString("unidade_federativa"));
                    td.setObservacoes(rs.getString("observacoes"));
                    
                    ListaRegistro.add(td);
                }
            }
        } catch (SQLException ex) {
            System.out.println("Erro na leitura (TrabalhoDomestico): " + ex.getMessage());
            ex.printStackTrace();
       } finally {
             try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return ListaRegistro;
    }

    /**
     * Busca dados da tabela CARGOS_GERENCIAIS.
     */
    public ArrayList<CargosGerenciais> SelectCargosGerenciais(String sql) {
        
        ResultSet rs = null;
        PreparedStatement stmt = null;
        ArrayList<CargosGerenciais> ListaRegistro = new ArrayList<>();
        
        try {
            if (this.conn != null) {
                stmt = this.conn.prepareStatement(sql);
                rs = stmt.executeQuery();
                
                while (rs.next()) {
                    CargosGerenciais cg = new CargosGerenciais();
                    cg.setAno(rs.getInt("ano"));
                    cg.setUnidade_federativa(rs.getString("unidade_federativa"));
                    cg.setPorcentagem_mulheres(rs.getDouble("porcentagem_mulheres"));
                    cg.setPorcentagem_homens(rs.getDouble("porcentagem_homens"));
                    cg.setNumero_total_cargos(rs.getInt("numero_total_cargos"));
                    cg.setNumero_mulheres(rs.getInt("numero_mulheres"));
                    cg.setGrupo_ocupacional(rs.getString("grupo_ocupacional"));
                    cg.setFonte(rs.getString("fonte"));
                    cg.setObservacoes(rs.getString("observacoes"));
                    
                    ListaRegistro.add(cg);
                }
            }
        } catch (SQLException ex) {
            System.out.println("Erro na leitura (CargosGerenciais): " + ex.getMessage());
            ex.printStackTrace();
       } finally {
             try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return ListaRegistro;
    }

    /**
     * Busca dados da tabela VIOLENCIA_MULHER.
     */
    public ArrayList<ViolenciaMulher> SelectViolenciaMulher(String sql) {
        
        ResultSet rs = null;
        PreparedStatement stmt = null;
        ArrayList<ViolenciaMulher> ListaRegistro = new ArrayList<>();
        
        try {
            if (this.conn != null) {
                stmt = this.conn.prepareStatement(sql);
                rs = stmt.executeQuery();
                
                while (rs.next()) {
                    ViolenciaMulher vm = new ViolenciaMulher();
                    vm.setId_violencia(rs.getInt("id_violencia"));
                    vm.setAno(rs.getInt("ano"));
                    vm.setUnidade_federativa(rs.getString("unidade_federativa"));
                    vm.setTipo_violencia(rs.getString("tipo_violencia"));
                    vm.setTotal_ocorrencias(rs.getInt("total_ocorrencias"));
                    vm.setTaxa_por_100mil(rs.getDouble("taxa_por_100mil"));
                    vm.setVitimas_mulheres(rs.getInt("vitimas_mulheres"));
                    vm.setFaixa_etaria(rs.getString("faixa_etaria"));
                    vm.setRaca_cor(rs.getString("raca_cor"));
                    vm.setRelacionamento_agressor(rs.getString("relacionamento_agressor"));
                    vm.setFonte(rs.getString("fonte"));
                    vm.setObservacoes(rs.getString("observacoes"));
                    
                    ListaRegistro.add(vm);
                }
            }
        } catch (SQLException ex) {
            System.out.println("Erro na leitura (ViolenciaMulher): " + ex.getMessage());
            ex.printStackTrace();
       } finally {
             try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return ListaRegistro;
    }

    /**
     * Busca dados da tabela EDUCACAO_EQUIDADE_GENERO.
     */
    public ArrayList<EducacaoEquidadeGenero> SelectEducacaoEquidadeGenero(String sql) {
        
        ResultSet rs = null;
        PreparedStatement stmt = null;
        ArrayList<EducacaoEquidadeGenero> ListaRegistro = new ArrayList<>();
        
        try {
            if (this.conn != null) {
                stmt = this.conn.prepareStatement(sql);
                rs = stmt.executeQuery();
                
                while (rs.next()) {
                    EducacaoEquidadeGenero ee = new EducacaoEquidadeGenero();
                    ee.setId_educacao(rs.getInt("id_educacao"));
                    ee.setAno(rs.getInt("ano"));
                    ee.setUnidade_federativa(rs.getString("unidade_federativa"));
                    ee.setNivel_ensino(rs.getString("nivel_ensino"));
                    ee.setArea_conhecimento(rs.getString("area_conhecimento"));
                    ee.setPorcentagem_mulheres(rs.getDouble("porcentagem_mulheres"));
                    ee.setPorcentagem_homens(rs.getDouble("porcentagem_homens"));
                    ee.setTotal_matriculas(rs.getInt("total_matriculas"));
                    ee.setMatriculas_mulheres(rs.getInt("matriculas_mulheres"));
                    ee.setTaxa_conclusao_mulheres(rs.getDouble("taxa_conclusao_mulheres"));
                    ee.setFonte(rs.getString("fonte"));
                    ee.setObservacoes(rs.getString("observacoes"));
                    
                    ListaRegistro.add(ee);
                }
            }
        } catch (SQLException ex) {
            System.out.println("Erro na leitura (EducacaoEquidadeGenero): " + ex.getMessage());
            ex.printStackTrace();
       } finally {
             try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return ListaRegistro;
    }

    /**
     * Busca dados da tabela PARTICIPACAO_POLITICA.
     */
    public ArrayList<ParticipacaoPolitica> SelectParticipacaoPolitica(String sql) {
        
        ResultSet rs = null;
        PreparedStatement stmt = null;
        ArrayList<ParticipacaoPolitica> ListaRegistro = new ArrayList<>();
        
        try {
            if (this.conn != null) {
                stmt = this.conn.prepareStatement(sql);
                rs = stmt.executeQuery();
                
                while (rs.next()) {
                    ParticipacaoPolitica pp = new ParticipacaoPolitica();
                    pp.setId_politica(rs.getInt("id_politica"));
                    pp.setAno(rs.getInt("ano"));
                    pp.setUnidade_federativa(rs.getString("unidade_federativa"));
                    pp.setCargo(rs.getString("cargo"));
                    pp.setTotal_cargos(rs.getInt("total_cargos"));
                    pp.setMulheres_eleitas(rs.getInt("mulheres_eleitas"));
                    pp.setPorcentagem_mulheres(rs.getDouble("porcentagem_mulheres"));
                    pp.setCandidatas_mulheres(rs.getInt("candidatas_mulheres"));
                    pp.setTaxa_eleicao_mulheres(rs.getDouble("taxa_eleicao_mulheres"));
                    pp.setRecorte_partidario(rs.getString("recorte_partidario"));
                    pp.setFonte(rs.getString("fonte"));
                    pp.setObservacoes(rs.getString("observacoes"));
                    
                    ListaRegistro.add(pp);
                }
            }
        } catch (SQLException ex) {
            System.out.println("Erro na leitura (ParticipacaoPolitica): " + ex.getMessage());
            ex.printStackTrace();
       } finally {
             try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return ListaRegistro;
    }

    /**
     * Busca dados da tabela EQUIDADE_SALARIAL.
     */
    public ArrayList<EquidadeSalarial> SelectEquidadeSalarial(String sql) {
        
        ResultSet rs = null;
        PreparedStatement stmt = null;
        ArrayList<EquidadeSalarial> ListaRegistro = new ArrayList<>();
        
        try {
            if (this.conn != null) {
                stmt = this.conn.prepareStatement(sql);
                rs = stmt.executeQuery();
                
                while (rs.next()) {
                    EquidadeSalarial es = new EquidadeSalarial();
                    es.setId_salario(rs.getInt("id_salario"));
                    es.setAno(rs.getInt("ano"));
                    es.setUnidade_federativa(rs.getString("unidade_federativa"));
                    es.setSetor_economico(rs.getString("setor_economico"));
                    es.setOcupacao(rs.getString("ocupacao"));
                    es.setSalario_medio_homens(rs.getDouble("salario_medio_homens"));
                    es.setSalario_medio_mulheres(rs.getDouble("salario_medio_mulheres"));
                    es.setDiferenca_salarial_percentual(rs.getDouble("diferenca_salarial_percentual"));
                    es.setHoras_trabalho_semanais(rs.getDouble("horas_trabalho_semanais"));
                    es.setRaca_cor(rs.getString("raca_cor"));
                    es.setFaixa_etaria(rs.getString("faixa_etaria"));
                    es.setFonte(rs.getString("fonte"));
                    es.setObservacoes(rs.getString("observacoes"));
                    
                    ListaRegistro.add(es);
                }
            }
        } catch (SQLException ex) {
            System.out.println("Erro na leitura (EquidadeSalarial): " + ex.getMessage());
            ex.printStackTrace();
       } finally {
             try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return ListaRegistro;
    }

    /**
     * (NOVO MÉTODO)
     * Busca dados da view vw_Analise_Genero_Trabalho_Gerencia.
     */
    public ArrayList<AnaliseGenero> SelectAnaliseGenero(String sql) {
        
        ResultSet rs = null;
        PreparedStatement stmt = null;
        ArrayList<AnaliseGenero> ListaRegistro = new ArrayList<>();
        
        try {
            if (this.conn != null) {
                stmt = this.conn.prepareStatement(sql);
                rs = stmt.executeQuery();
                
                while (rs.next()) {
                    AnaliseGenero ag = new AnaliseGenero();
                    ag.setAno(rs.getInt("ano"));
                    ag.setUnidade_federativa(rs.getString("unidade_federativa"));
                    ag.setSexo(rs.getString("sexo"));
                    ag.setHoras_trabalho_domestico(rs.getDouble("horas_trabalho_domestico"));
                    ag.setPorcentagem_em_gerencia(rs.getDouble("porcentagem_em_gerencia"));
                    
                    ListaRegistro.add(ag);
                }
            }
        } catch (SQLException ex) {
            System.out.println("Erro na leitura (AnaliseGenero): " + ex.getMessage());
            ex.printStackTrace();
       } finally {
             try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return ListaRegistro;
    }
    
    /**
     * (NOVO MÉTODO)
     * Executa a query de regressão linear e retorna os coeficientes.
     * @param sql A query SQL completa para a regressão.
     * @return Um Map contendo "m", "b", e "r2", ou null se houver erro.
     */
    public Map<String, Double> SelectIndiceRegressao(String sql) {
        
        ResultSet rs = null;
        PreparedStatement stmt = null;
        Map<String, Double> resultados = new HashMap<>();
        
        try {
            if (this.conn != null) {
                stmt = this.conn.prepareStatement(sql);
                rs = stmt.executeQuery();
                
                if (rs.next()) { // A query de regressão retorna apenas 1 linha
                    resultados.put("m", rs.getDouble("m_coeficiente_angular"));
                    resultados.put("b", rs.getDouble("b_intercepto"));
                    resultados.put("r2", rs.getDouble("r_quadrado"));
                } else {
                    // Caso a query não retorne nada (pouco provável, mas seguro)
                    return null;
                }
            }
        } catch (SQLException ex) {
            System.out.println("Erro na leitura (SelectIndiceRegressao): " + ex.getMessage());
            ex.printStackTrace();
            return null; // Retorna null em caso de erro
       } finally {
             try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return resultados;
    }
}