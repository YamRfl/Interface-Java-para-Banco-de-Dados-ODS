package ODS5.GUI;

import ODS5.BancoDados.BancoDados;
import ODS5.Modelo.TrabalhoDomestico;
import ODS5.Modelo.CargosGerenciais;
import ODS5.Modelo.AnaliseGenero;
import java.awt.Color;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map; // <-- NOVA IMPORTAÇÃO
import java.util.TreeSet;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class FormPrincipal extends javax.swing.JFrame {

    private BancoDados db = new BancoDados();
    private String sql = "";

    // Flag para evitar carregamento duplicado na inicialização
    private boolean tabsInitialized = false;
    
    // Flags para controlar o carregamento dos filtros
    private boolean filtrosAnaliseCarregados = false;
    private boolean filtrosCargosCarregados = false; // <-- NOVO

    public FormPrincipal() {
        initComponents();
        // Centraliza o formulário na tela
        setLocationRelativeTo(null);
        
        // Adiciona um listener para carregar dados quando a aba é trocada
        jTabbedPane1.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent e) {
                // 'tabsInitialized' garante que isso só rode após o form ser visível
                // e evita carregar dados desnecessariamente na inicialização
                if (tabsInitialized) {
                    if (jTabbedPane1.getSelectedIndex() == 0) {
                        // Aba 0: Trabalho Doméstico
                        // (Não recarrega automaticamente, espera o usuário)
                    } else if (jTabbedPane1.getSelectedIndex() == 1) {
                        // Aba 1: Cargos Gerenciais
                        MostraDados_CargosGerenciais(); // <-- MODIFICADO (agora usa filtros)
                    } else if (jTabbedPane1.getSelectedIndex() == 2) { 
                        // Aba 2: Análise View
                        MostraDados_AnaliseView();
                    }
                }
            }
        });

        // Carrega os dados da primeira aba (Trabalho Doméstico)
        MostraDados_TrabalhoDomestico();
        
        // Inicializa os comboboxes das abas de filtro
        inicializaFiltrosAnalise();
        inicializaFiltrosCargos(); // <-- NOVO
    }
    
    // --- MÉTODOS AUXILIARES (Trabalho Doméstico) ---

    /**
     * Limpa os campos de texto do formulário (apenas da aba Trabalho Doméstico).
     */
    private void limpaCampos() {
        tIdTrabalho.setText("");
        tAno.setText("");
        cbSexo.setSelectedIndex(0);
        tMediaHoras.setText("");
        tRacaCor.setText("");
        tUnidadeFederativa.setText("");
        tObservacoes.setText("");
        tAno.requestFocus();
    }

    /**
     * Pega os dados da linha selecionada do grid Trabalho Doméstico.
     */
    public void sobeDadosGrid_TrabalhoDomestico(int pos) {
        if (pos >= 0 && pos < gridTrabalhoDomestico.getRowCount()) {
            tIdTrabalho.setText(gridTrabalhoDomestico.getValueAt(pos, 0) != null ? gridTrabalhoDomestico.getValueAt(pos, 0).toString() : "");
            tAno.setText(gridTrabalhoDomestico.getValueAt(pos, 1) != null ? gridTrabalhoDomestico.getValueAt(pos, 1).toString() : "");
            String sexo = gridTrabalhoDomestico.getValueAt(pos, 2) != null ? gridTrabalhoDomestico.getValueAt(pos, 2).toString() : "Homem";
            cbSexo.setSelectedItem(sexo);
            tMediaHoras.setText(gridTrabalhoDomestico.getValueAt(pos, 3) != null ? gridTrabalhoDomestico.getValueAt(pos, 3).toString() : "");
            tRacaCor.setText(gridTrabalhoDomestico.getValueAt(pos, 4) != null ? gridTrabalhoDomestico.getValueAt(pos, 4).toString() : "");
            tUnidadeFederativa.setText(gridTrabalhoDomestico.getValueAt(pos, 5) != null ? gridTrabalhoDomestico.getValueAt(pos, 5).toString() : "");
            tObservacoes.setText(gridTrabalhoDomestico.getValueAt(pos, 6) != null ? gridTrabalhoDomestico.getValueAt(pos, 6).toString() : "");
        }
    }

    /**
     * Conecta ao banco e preenche o grid da aba Trabalho Doméstico.
     */
    public void MostraDados_TrabalhoDomestico() {
        db.ConectarBancoDados();
        if (!db.status) {
            lblStatus.setText("Banco de dados: Desconectado!");
            lblStatus.setForeground(Color.RED);
            JOptionPane.showMessageDialog(this, "Não foi possível conectar ao banco. Verifique as configurações.", "Erro de Conexão", JOptionPane.ERROR_MESSAGE);
            return;
        }
        lblStatus.setText("Banco de dados: Conectado!");
        lblStatus.setForeground(new Color(0, 153, 51));

        if (this.sql.equals("")) {
            this.sql = "SELECT * FROM TrabalhoDomestico_Cuidados ORDER BY id_trabalho;";
        }

        ArrayList<TrabalhoDomestico> listaTrabalho = db.SelectTrabalhoDomestico(this.sql);

        DefaultTableModel modelo = (DefaultTableModel) gridTrabalhoDomestico.getModel();
        gridTrabalhoDomestico.setRowSorter(new TableRowSorter(modelo));
        modelo.setNumRows(0);

        for (TrabalhoDomestico td : listaTrabalho) {
            modelo.addRow(new Object[]{
                td.getId_trabalho(),
                td.getAno(),
                td.getSexo(),
                td.getMedia_horas_semana(),
                td.getRaca_cor(),
                td.getUnidade_federativa(),
                td.getObservacoes()
            });
        }
        db.FecharTransacao();
        this.sql = "";
    }

    
    // --- MÉTODOS DA ABA CARGOS GERENCIAIS ---
    
    /**
     * (NOVO MÉTODO)
     * Inicializa os comboboxes de filtro da aba Cargos Gerenciais.
     */
    private void inicializaFiltrosCargos() {
        jComboBoxAno_Cargos.setModel(new DefaultComboBoxModel<>(new String[] {"Todos"}));
        jComboBoxUF_Cargos.setModel(new DefaultComboBoxModel<>(new String[] {"Todas"}));
        jComboBoxGrupo_Cargos.setModel(new DefaultComboBoxModel<>(new String[] {"Todos"}));
    }
    
    /**
     * (NOVO MÉTODO)
     * Popula os ComboBoxes de filtro (Cargos) com base nos dados.
     */
    private void populaFiltrosCargos(ArrayList<CargosGerenciais> listaCompleta) {
        TreeSet<Integer> anos = new TreeSet<>(Collections.reverseOrder());
        TreeSet<String> ufs = new TreeSet<>();
        TreeSet<String> grupos = new TreeSet<>();

        for (CargosGerenciais cg : listaCompleta) {
            anos.add(cg.getAno());
            ufs.add(cg.getUnidade_federativa());
            grupos.add(cg.getGrupo_ocupacional());
        }

        // Repopula o ComboBox de Ano
        jComboBoxAno_Cargos.removeAllItems();
        jComboBoxAno_Cargos.addItem("Todos");
        for (Integer ano : anos) {
            jComboBoxAno_Cargos.addItem(String.valueOf(ano));
        }

        // Repopula o ComboBox de UF
        jComboBoxUF_Cargos.removeAllItems();
        jComboBoxUF_Cargos.addItem("Todas");
        for (String uf : ufs) {
            jComboBoxUF_Cargos.addItem(uf);
        }
        
        // Repopula o ComboBox de Grupo
        jComboBoxGrupo_Cargos.removeAllItems();
        jComboBoxGrupo_Cargos.addItem("Todos");
        for (String grupo : grupos) {
            jComboBoxGrupo_Cargos.addItem(grupo);
        }
        
        filtrosCargosCarregados = true;
    }
    
    /**
     * (NOVO MÉTODO)
     * Preenche o grid da aba Cargos Gerenciais com a lista fornecida.
     */
    private void preencheGridCargos(ArrayList<CargosGerenciais> listaCargos) {
        DefaultTableModel modelo = (DefaultTableModel) gridCargosGerenciais.getModel();
        gridCargosGerenciais.setRowSorter(new TableRowSorter(modelo));
        modelo.setNumRows(0);

        for (CargosGerenciais cg : listaCargos) {
            modelo.addRow(new Object[]{
                cg.getAno(),
                cg.getUnidade_federativa(),
                cg.getPorcentagem_mulheres(),
                cg.getPorcentagem_homens(),
                cg.getNumero_total_cargos(),
                cg.getNumero_mulheres(),
                cg.getGrupo_ocupacional(),
                cg.getFonte(),
                cg.getObservacoes()
            });
        }
    }
    
    /**
     * (MÉTODO MODIFICADO)
     * Conecta ao banco e preenche o grid da aba Cargos Gerenciais, aplicando filtros.
     */
    public void MostraDados_CargosGerenciais() {
        db.ConectarBancoDados();
        if (!db.status) {
            lblStatus.setText("Banco de dados: Desconectado!");
            lblStatus.setForeground(Color.RED);
            JOptionPane.showMessageDialog(this, "Não foi possível conectar ao banco. Verifique as configurações.", "Erro de Conexão", JOptionPane.ERROR_MESSAGE);
            return;
        }
        lblStatus.setText("Banco de dados: Conectado!");
        lblStatus.setForeground(new Color(0, 153, 51));

        // Se os filtros não foram carregados, busca tudo e popula eles
        if (!filtrosCargosCarregados) {
            String sqlCompleto = "SELECT * FROM CARGOS_GERENCIAIS ORDER BY ano DESC, unidade_federativa, grupo_ocupacional;";
            ArrayList<CargosGerenciais> listaCompleta = db.SelectCargosGerenciais(sqlCompleto);
            populaFiltrosCargos(listaCompleta); 
            preencheGridCargos(listaCompleta); 
            db.FecharTransacao();
            return;
        }
        
        // Se os filtros JÁ estão carregados, aplica a lógica de filtragem
        ArrayList<String> filters = new ArrayList<>();

        // Filtro Ano
        Object anoItem = jComboBoxAno_Cargos.getSelectedItem();
        if (anoItem != null && !anoItem.toString().equals("Todos")) {
            filters.add("ano = " + anoItem.toString());
        }

        // Filtro UF
        Object ufItem = jComboBoxUF_Cargos.getSelectedItem();
        if (ufItem != null && !ufItem.toString().equals("Todas")) {
            filters.add("unidade_federativa = '" + ufItem.toString() + "'");
        }

        // Filtro Grupo Ocupacional
        Object grupoItem = jComboBoxGrupo_Cargos.getSelectedItem();
        if (grupoItem != null && !grupoItem.toString().equals("Todos")) {
            filters.add("grupo_ocupacional = '" + grupoItem.toString() + "'");
        }

        // Constrói o SQL
        String sqlCargos = "SELECT * FROM CARGOS_GERENCIAIS";
        if (!filters.isEmpty()) {
            sqlCargos += " WHERE " + String.join(" AND ", filters);
        }
        sqlCargos += " ORDER BY ano DESC, unidade_federativa, grupo_ocupacional;";

        // Busca os dados filtrados e preenche o grid
        ArrayList<CargosGerenciais> listaFiltrada = db.SelectCargosGerenciais(sqlCargos);
        preencheGridCargos(listaFiltrada);
        
        db.FecharTransacao();
    }
    
    // --- MÉTODOS DA ABA ANÁLISE (VIEW) ---
    
    /**
     * Inicializa os comboboxes de filtro (chamado no construtor)
     */
    private void inicializaFiltrosAnalise() {
        jComboBoxAno.setModel(new DefaultComboBoxModel<>(new String[] {"Todos"}));
        jComboBoxUF.setModel(new DefaultComboBoxModel<>(new String[] {"Todas"}));
        jComboBoxSexo.setModel(new DefaultComboBoxModel<>(new String[] {"Todos"}));
    }
    
    /**
     * Popula os ComboBoxes de filtro com base nos dados da view.
     */
    private void populaFiltrosAnalise(ArrayList<AnaliseGenero> listaCompleta) {
        TreeSet<Integer> anos = new TreeSet<>(Collections.reverseOrder()); 
        TreeSet<String> ufs = new TreeSet<>();
        TreeSet<String> sexos = new TreeSet<>();

        for (AnaliseGenero ag : listaCompleta) {
            anos.add(ag.getAno());
            ufs.add(ag.getUnidade_federativa());
            sexos.add(ag.getSexo());
        }

        // Repopula o ComboBox de Ano
        jComboBoxAno.removeAllItems();
        jComboBoxAno.addItem("Todos");
        for (Integer ano : anos) {
            jComboBoxAno.addItem(String.valueOf(ano));
        }

        // Repopula o ComboBox de UF
        jComboBoxUF.removeAllItems();
        jComboBoxUF.addItem("Todas");
        for (String uf : ufs) {
            jComboBoxUF.addItem(uf);
        }
        
        // Repopula o ComboBox de Sexo
        jComboBoxSexo.removeAllItems();
        jComboBoxSexo.addItem("Todos");
        for (String sexo : sexos) {
            jComboBoxSexo.addItem(sexo);
        }
        
        filtrosAnaliseCarregados = true;
    }
    
    /**
     * Preenche o grid da aba Análise com a lista fornecida.
     */
    private void preencheGridAnalise(ArrayList<AnaliseGenero> listaAnalise) {
        DefaultTableModel modelo = (DefaultTableModel) gridAnaliseView.getModel();
        gridAnaliseView.setRowSorter(new TableRowSorter(modelo));
        modelo.setNumRows(0);

        for (AnaliseGenero ag : listaAnalise) {
            modelo.addRow(new Object[]{
                ag.getAno(),
                ag.getUnidade_federativa(),
                ag.getSexo(),
                ag.getHoras_trabalho_domestico(),
                ag.getPorcentagem_em_gerencia()
            });
        }
    }

    /**
     * Conecta ao banco e preenche o grid da aba Análise (View).
     */
    public void MostraDados_AnaliseView() {
        db.ConectarBancoDados();
        if (!db.status) {
            lblStatus.setText("Banco de dados: Desconectado!");
            lblStatus.setForeground(Color.RED);
            JOptionPane.showMessageDialog(this, "Não foi possível conectar ao banco. Verifique as configurações.", "Erro de Conexão", JOptionPane.ERROR_MESSAGE);
            return;
        }
        lblStatus.setText("Banco de dados: Conectado!");
        lblStatus.setForeground(new Color(0, 153, 51));

        // Se os filtros não foram carregados, busca tudo e popula eles
        if (!filtrosAnaliseCarregados) {
            String sqlCompleto = "SELECT * FROM vw_Analise_Genero_Trabalho_Gerencia ORDER BY ano DESC, unidade_federativa, sexo;";
            ArrayList<AnaliseGenero> listaCompleta = db.SelectAnaliseGenero(sqlCompleto);
            populaFiltrosAnalise(listaCompleta); 
            preencheGridAnalise(listaCompleta); 
            db.FecharTransacao();
            return;
        }

        // Se os filtros JÁ estão carregados, aplica a lógica de filtragem
        ArrayList<String> filters = new ArrayList<>();

        // Filtro Ano
        Object anoItem = jComboBoxAno.getSelectedItem();
        if (anoItem != null && !anoItem.toString().equals("Todos")) {
            filters.add("ano = " + anoItem.toString());
        }

        // Filtro UF
        Object ufItem = jComboBoxUF.getSelectedItem();
        if (ufItem != null && !ufItem.toString().equals("Todas")) {
            filters.add("unidade_federativa = '" + ufItem.toString() + "'");
        }

        // Filtro Sexo
        Object sexoItem = jComboBoxSexo.getSelectedItem();
        if (sexoItem != null && !sexoItem.toString().equals("Todos")) {
            filters.add("sexo = '" + sexoItem.toString() + "'");
        }

        // Constrói o SQL
        String sqlAnalise = "SELECT * FROM vw_Analise_Genero_Trabalho_Gerencia";
        if (!filters.isEmpty()) {
            sqlAnalise += " WHERE " + String.join(" AND ", filters);
        }
        sqlAnalise += " ORDER BY ano DESC, unidade_federativa, sexo;";

        // Busca os dados filtrados e preenche o grid
        ArrayList<AnaliseGenero> listaFiltrada = db.SelectAnaliseGenero(sqlAnalise);
        preencheGridAnalise(listaFiltrada);
        
        db.FecharTransacao();
    }
    
    // --- FIM DOS MÉTODOS DA ABA ANÁLISE ---

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblStatus = new javax.swing.JLabel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        tabTrabalhoDomestico = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        tIdTrabalho = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        tAno = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        cbSexo = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        tMediaHoras = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        tRacaCor = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        tUnidadeFederativa = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        tObservacoes = new javax.swing.JTextField();
        bInsert = new javax.swing.JButton();
        bUpdate = new javax.swing.JButton();
        bDelete = new javax.swing.JButton();
        bBuscar = new javax.swing.JButton();
        bTodos = new javax.swing.JButton();
        jScrollPane_Trabalho = new javax.swing.JScrollPane();
        gridTrabalhoDomestico = new javax.swing.JTable();
        bFiltrar = new javax.swing.JButton();
        tabCargosGerenciais = new javax.swing.JPanel();
        jScrollPane_Cargos = new javax.swing.JScrollPane();
        gridCargosGerenciais = new javax.swing.JTable();
        jPanelFiltrosCargos = new javax.swing.JPanel();
        jLabel_FiltroAno_Cargos = new javax.swing.JLabel();
        jComboBoxAno_Cargos = new javax.swing.JComboBox<>();
        jLabel_FiltroUF_Cargos = new javax.swing.JLabel();
        jComboBoxUF_Cargos = new javax.swing.JComboBox<>();
        jLabel_FiltroGrupo_Cargos = new javax.swing.JLabel();
        jComboBoxGrupo_Cargos = new javax.swing.JComboBox<>();
        bCarregarCargos = new javax.swing.JButton();
        tabAnaliseView = new javax.swing.JPanel();
        jScrollPane_Analise = new javax.swing.JScrollPane();
        gridAnaliseView = new javax.swing.JTable();
        jPanelFiltrosAnalise = new javax.swing.JPanel();
        jLabel_FiltroAno = new javax.swing.JLabel();
        jComboBoxAno = new javax.swing.JComboBox<>();
        jLabel_FiltroUF = new javax.swing.JLabel();
        jComboBoxUF = new javax.swing.JComboBox<>();
        jLabel_FiltroSexo = new javax.swing.JLabel();
        jComboBoxSexo = new javax.swing.JComboBox<>();
        bCarregarAnalise = new javax.swing.JButton();
        bIndiceRegressao = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("ODS5 - CRUD Trabalho Doméstico");
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowActivated(java.awt.event.WindowEvent evt) {
                formWindowActivated(evt);
            }
        });

        lblStatus.setText("Status: ...");
        lblStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 5, 3, 5));
        getContentPane().add(lblStatus, java.awt.BorderLayout.PAGE_END);

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder("Dados do Registro"));

        jLabel1.setText("ID:");

        tIdTrabalho.setEditable(false);

        jLabel2.setText("Ano:");

        jLabel3.setText("Sexo:");

        cbSexo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Homem", "Mulher" }));

        jLabel4.setText("Média Horas:");

        jLabel5.setText("Raça/Cor:");

        jLabel6.setText("UF:");

        jLabel7.setText("Observações:");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(tObservacoes)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(tIdTrabalho, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jLabel2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(tAno, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jLabel3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cbSexo, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jLabel4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(tMediaHoras, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel7)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel5)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(tRacaCor, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jLabel6)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(tUnidadeFederativa, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(tIdTrabalho, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2)
                    .addComponent(tAno, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(cbSexo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(tMediaHoras, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(tRacaCor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6)
                    .addComponent(tUnidadeFederativa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tObservacoes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        bInsert.setText("Insert");
        bInsert.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bInsertActionPerformed(evt);
            }
        });

        bUpdate.setText("Update");
        bUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bUpdateActionPerformed(evt);
            }
        });

        bDelete.setText("Delete");
        bDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bDeleteActionPerformed(evt);
            }
        });

        bBuscar.setText("Buscar por ID");
        bBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bBuscarActionPerformed(evt);
            }
        });

        bTodos.setText("Carregar Todos");
        bTodos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bTodosActionPerformed(evt);
            }
        });

        gridTrabalhoDomestico.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Id", "Ano", "Sexo", "Média Horas", "Raça/Cor", "UF", "Observações"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.Integer.class, java.lang.String.class, java.lang.Double.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        gridTrabalhoDomestico.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                gridTrabalhoDomesticoMouseClicked(evt);
            }
        });
        gridTrabalhoDomestico.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                gridTrabalhoDomesticoKeyPressed(evt);
            }
        });
        jScrollPane_Trabalho.setViewportView(gridTrabalhoDomestico);

        bFiltrar.setText("Filtrar por Campo");
        bFiltrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bFiltrarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout tabTrabalhoDomesticoLayout = new javax.swing.GroupLayout(tabTrabalhoDomestico);
        tabTrabalhoDomestico.setLayout(tabTrabalhoDomesticoLayout);
        tabTrabalhoDomesticoLayout.setHorizontalGroup(
            tabTrabalhoDomesticoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tabTrabalhoDomesticoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(tabTrabalhoDomesticoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane_Trabalho, javax.swing.GroupLayout.DEFAULT_SIZE, 768, Short.MAX_VALUE)
                    .addGroup(tabTrabalhoDomesticoLayout.createSequentialGroup()
                        .addComponent(bInsert)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(bUpdate)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(bDelete)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(bBuscar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(bFiltrar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(bTodos)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        tabTrabalhoDomesticoLayout.setVerticalGroup(
            tabTrabalhoDomesticoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tabTrabalhoDomesticoLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(tabTrabalhoDomesticoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(bInsert)
                    .addComponent(bUpdate)
                    .addComponent(bDelete)
                    .addComponent(bBuscar)
                    .addComponent(bTodos)
                    .addComponent(bFiltrar))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane_Trabalho, javax.swing.GroupLayout.DEFAULT_SIZE, 275, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Trabalho Doméstico", tabTrabalhoDomestico);

        gridCargosGerenciais.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Ano", "UF", "% Mulheres", "% Homens", "Total Cargos", "Nº Mulheres", "Grupo Ocupacional", "Fonte", "Observações"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.Double.class, java.lang.Double.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane_Cargos.setViewportView(gridCargosGerenciais);
        if (gridCargosGerenciais.getColumnModel().getColumnCount() > 0) {
            gridCargosGerenciais.getColumnModel().getColumn(0).setMinWidth(60);
            gridCargosGerenciais.getColumnModel().getColumn(0).setPreferredWidth(60);
            gridCargosGerenciais.getColumnModel().getColumn(0).setMaxWidth(60);
        }

        jPanelFiltrosCargos.setBorder(javax.swing.BorderFactory.createTitledBorder("Filtros"));

        jLabel_FiltroAno_Cargos.setText("Ano:");

        jLabel_FiltroUF_Cargos.setText("UF:");

        jLabel_FiltroGrupo_Cargos.setText("Grupo:");

        bCarregarCargos.setText("Aplicar Filtros");
        bCarregarCargos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bCarregarCargosActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanelFiltrosCargosLayout = new javax.swing.GroupLayout(jPanelFiltrosCargos);
        jPanelFiltrosCargos.setLayout(jPanelFiltrosCargosLayout);
        jPanelFiltrosCargosLayout.setHorizontalGroup(
            jPanelFiltrosCargosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelFiltrosCargosLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel_FiltroAno_Cargos)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBoxAno_Cargos, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel_FiltroUF_Cargos)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBoxUF_Cargos, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel_FiltroGrupo_Cargos)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBoxGrupo_Cargos, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(bCarregarCargos)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanelFiltrosCargosLayout.setVerticalGroup(
            jPanelFiltrosCargosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelFiltrosCargosLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanelFiltrosCargosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel_FiltroAno_Cargos)
                    .addComponent(jComboBoxAno_Cargos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel_FiltroUF_Cargos)
                    .addComponent(jComboBoxUF_Cargos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel_FiltroGrupo_Cargos)
                    .addComponent(jComboBoxGrupo_Cargos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(bCarregarCargos))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout tabCargosGerenciaisLayout = new javax.swing.GroupLayout(tabCargosGerenciais);
        tabCargosGerenciais.setLayout(tabCargosGerenciaisLayout);
        tabCargosGerenciaisLayout.setHorizontalGroup(
            tabCargosGerenciaisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tabCargosGerenciaisLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(tabCargosGerenciaisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane_Cargos, javax.swing.GroupLayout.DEFAULT_SIZE, 768, Short.MAX_VALUE)
                    .addComponent(jPanelFiltrosCargos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        tabCargosGerenciaisLayout.setVerticalGroup(
            tabCargosGerenciaisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, tabCargosGerenciaisLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanelFiltrosCargos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane_Cargos, javax.swing.GroupLayout.DEFAULT_SIZE, 439, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Cargos Gerenciais", tabCargosGerenciais);

        gridAnaliseView.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Ano", "UF", "Sexo", "Horas Domésticas", "% Gerência"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.Double.class, java.lang.Double.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane_Analise.setViewportView(gridAnaliseView);
        if (gridAnaliseView.getColumnModel().getColumnCount() > 0) {
            gridAnaliseView.getColumnModel().getColumn(0).setMinWidth(60);
            gridAnaliseView.getColumnModel().getColumn(0).setPreferredWidth(60);
            gridAnaliseView.getColumnModel().getColumn(0).setMaxWidth(60);
        }

        jPanelFiltrosAnalise.setBorder(javax.swing.BorderFactory.createTitledBorder("Filtros"));

        jLabel_FiltroAno.setText("Ano:");

        jLabel_FiltroUF.setText("UF:");

        jLabel_FiltroSexo.setText("Sexo:");

        bCarregarAnalise.setText("Aplicar Filtros");
        bCarregarAnalise.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bCarregarAnaliseActionPerformed(evt);
            }
        });

        bIndiceRegressao.setText("Índice de Regressão");
        bIndiceRegressao.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bIndiceRegressaoActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanelFiltrosAnaliseLayout = new javax.swing.GroupLayout(jPanelFiltrosAnalise);
        jPanelFiltrosAnalise.setLayout(jPanelFiltrosAnaliseLayout);
        jPanelFiltrosAnaliseLayout.setHorizontalGroup(
            jPanelFiltrosAnaliseLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelFiltrosAnaliseLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel_FiltroAno)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBoxAno, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel_FiltroUF)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBoxUF, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel_FiltroSexo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBoxSexo, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(bCarregarAnalise)
                .addGap(18, 18, 18)
                .addComponent(bIndiceRegressao)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanelFiltrosAnaliseLayout.setVerticalGroup(
            jPanelFiltrosAnaliseLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelFiltrosAnaliseLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanelFiltrosAnaliseLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel_FiltroAno)
                    .addComponent(jComboBoxAno, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel_FiltroUF)
                    .addComponent(jComboBoxUF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel_FiltroSexo)
                    .addComponent(jComboBoxSexo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(bCarregarAnalise)
                    .addComponent(bIndiceRegressao))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout tabAnaliseViewLayout = new javax.swing.GroupLayout(tabAnaliseView);
        tabAnaliseView.setLayout(tabAnaliseViewLayout);
        tabAnaliseViewLayout.setHorizontalGroup(
            tabAnaliseViewLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tabAnaliseViewLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(tabAnaliseViewLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane_Analise, javax.swing.GroupLayout.DEFAULT_SIZE, 768, Short.MAX_VALUE)
                    .addComponent(jPanelFiltrosAnalise, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        tabAnaliseViewLayout.setVerticalGroup(
            tabAnaliseViewLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, tabAnaliseViewLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanelFiltrosAnalise, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane_Analise, javax.swing.GroupLayout.DEFAULT_SIZE, 439, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Análise (View)", tabAnaliseView);

        getContentPane().add(jTabbedPane1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // --- MÉTODOS DE AÇÃO (EVENTOS DOS BOTÕES) ---
    // (Eventos da Aba 1 - Trabalho Doméstico)
    private void bInsertActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bInsertActionPerformed
        db.ConectarBancoDados();
        if (!db.status) {
            JOptionPane.showMessageDialog(this, "Falha ao conectar ao banco.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        this.sql = "INSERT INTO TrabalhoDomestico_Cuidados ("
                + "ano, sexo, media_horas_semana, raca_cor, unidade_federativa, observacoes) "
                + "VALUES ( "
                + tAno.getText() + ", "
                + "'" + cbSexo.getSelectedItem().toString() + "', "
                + tMediaHoras.getText().replace(",", ".") + ", "
                + "'" + tRacaCor.getText() + "', "
                + "'" + tUnidadeFederativa.getText() + "', "
                + "'" + tObservacoes.getText() + "');";
        if (db.TransacaoSQl(this.sql)) {
            JOptionPane.showMessageDialog(null, "Dados incluídos com sucesso!");
        } else {
            JOptionPane.showMessageDialog(this, "Erro ao incluir dados!", "Erro", JOptionPane.ERROR_MESSAGE);
        }
        db.FecharTransacao();
        this.sql = "";
        MostraDados_TrabalhoDomestico(); // Atualiza o grid da aba 1
        limpaCampos();
    }//GEN-LAST:event_bInsertActionPerformed

    private void bUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bUpdateActionPerformed
        if (tIdTrabalho.getText().equals("")) {
            JOptionPane.showMessageDialog(this, "Selecione um registro para alterar.");
            return;
        }
        String id = tIdTrabalho.getText();
        db.ConectarBancoDados();
        if (!db.status) {
            JOptionPane.showMessageDialog(this, "Falha ao conectar ao banco.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        this.sql = "UPDATE TrabalhoDomestico_Cuidados SET "
                + "ano = " + tAno.getText() + ", "
                + "sexo = '" + cbSexo.getSelectedItem().toString() + "', "
                + "media_horas_semana = " + tMediaHoras.getText().replace(",", ".") + ", "
                + "raca_cor = '" + tRacaCor.getText() + "', "
                + "unidade_federativa = '" + tUnidadeFederativa.getText() + "', "
                + "observacoes = '" + tObservacoes.getText() + "' "
                + "WHERE id_trabalho = " + id + ";";

        if (db.TransacaoSQl(this.sql)) {
            JOptionPane.showMessageDialog(this, "Alteração executada com sucesso!");
        } else {
            JOptionPane.showMessageDialog(this, "Erro ao executar alteração!", "Erro", JOptionPane.ERROR_MESSAGE);
        }
        db.FecharTransacao();
        this.sql = "";
        MostraDados_TrabalhoDomestico(); // Atualiza o grid da aba 1
    }//GEN-LAST:event_bUpdateActionPerformed

    private void bDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bDeleteActionPerformed
        if (tIdTrabalho.getText().equals("")) {
            JOptionPane.showMessageDialog(this, "Selecione um registro para excluir.");
            return;
        }
        String id = tIdTrabalho.getText();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja excluir o registro ID: " + id + "?",
                "Confirmar Exclusão",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            db.ConectarBancoDados();
            if (!db.status) {
                JOptionPane.showMessageDialog(this, "Falha ao conectar ao banco.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }
            this.sql = "DELETE FROM TrabalhoDomestico_Cuidados "
                    + "WHERE id_trabalho = " + id + ";";
            if (db.TransacaoSQl(this.sql)) {
                JOptionPane.showMessageDialog(this, "Exclusão realizada com sucesso!");
            } else {
                JOptionPane.showMessageDialog(this, "Erro ao excluir!", "Erro", JOptionPane.ERROR_MESSAGE);
            }
            db.FecharTransacao();
            this.sql = "";
            MostraDados_TrabalhoDomestico(); // Atualiza o grid da aba 1
            limpaCampos();
        }
    }//GEN-LAST:event_bDeleteActionPerformed

    private void bBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bBuscarActionPerformed
        String id = JOptionPane.showInputDialog(this, "Digite o ID (id_trabalho) para buscar:");
        if (id != null && !id.trim().equals("")) {
            try {
                Integer.parseInt(id.trim());
                this.sql = "SELECT * FROM TrabalhoDomestico_Cuidados "
                        + "WHERE id_trabalho = " + id.trim() + ";";
                MostraDados_TrabalhoDomestico(); // Atualiza o grid da aba 1
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Por favor, digite um ID numérico válido.");
            }
        }
    }//GEN-LAST:event_bBuscarActionPerformed

    private void bTodosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bTodosActionPerformed
        this.sql = "";
        limpaCampos();
        MostraDados_TrabalhoDomestico(); // Atualiza o grid da aba 1
    }//GEN-LAST:event_bTodosActionPerformed

    // (Eventos da Janela Principal)
    private void formWindowActivated(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowActivated
        tabsInitialized = true;

        db.ConectarBancoDados();
        if (db.status) {
            lblStatus.setText("Banco de dados: Conectado!");
            lblStatus.setForeground(new Color(0, 153, 51));
        } else {
            lblStatus.setText("Banco de dados: Desconectado!");
            lblStatus.setForeground(Color.RED);
        }
        db.FecharTransacao();
    }//GEN-LAST:event_formWindowActivated

    // (Eventos da Aba 2 - Cargos Gerenciais)
    private void bCarregarCargosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bCarregarCargosActionPerformed
        MostraDados_CargosGerenciais(); // Atualiza o grid da aba 2 (agora com filtros)
    }//GEN-LAST:event_bCarregarCargosActionPerformed

    // (Eventos da Aba 3 - Análise View) 
    private void bCarregarAnaliseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bCarregarAnaliseActionPerformed
        MostraDados_AnaliseView(); // Atualiza o grid da aba 3 (agora com filtros)
    }//GEN-LAST:event_bCarregarAnaliseActionPerformed

    // (Eventos do Grid da Aba 1 - Trabalho Doméstico)
    private void gridTrabalhoDomesticoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_gridTrabalhoDomesticoMouseClicked
        if (gridTrabalhoDomestico.getSelectedRow() != -1) {
            sobeDadosGrid_TrabalhoDomestico(gridTrabalhoDomestico.getSelectedRow());
        }
    }//GEN-LAST:event_gridTrabalhoDomesticoMouseClicked

    private void gridTrabalhoDomesticoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_gridTrabalhoDomesticoKeyPressed
        int pos = gridTrabalhoDomestico.getSelectedRow();
        if (pos == -1) {
            return;
        }
        if (evt.getKeyCode() == KeyEvent.VK_DOWN) {
            if (pos < gridTrabalhoDomestico.getRowCount() - 1) {
                pos++;
                sobeDadosGrid_TrabalhoDomestico(pos);
                gridTrabalhoDomestico.setRowSelectionInterval(pos, pos);
            }
        } else if (evt.getKeyCode() == KeyEvent.VK_UP) {
            if (pos > 0) {
                pos--;
                sobeDadosGrid_TrabalhoDomestico(pos);
                gridTrabalhoDomestico.setRowSelectionInterval(pos, pos);
            }
        }
    }//GEN-LAST:event_gridTrabalhoDomesticoKeyPressed

    /**
     * NOVO EVENTO
     * Filtra a tabela Trabalho Doméstico por um campo específico.
     */
    private void bFiltrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bFiltrarActionPerformed
        String[] fields = {"Ano", "Sexo", "Média Horas", "Raça/Cor", "UF"};
        String fieldToFilter = (String) JOptionPane.showInputDialog(
                this,
                "Selecione o campo para filtrar:",
                "Filtrar Registros",
                JOptionPane.PLAIN_MESSAGE,
                null,
                fields,
                fields[0]);

        if (fieldToFilter == null) return; // Usuário cancelou

        String value = JOptionPane.showInputDialog(this, "Digite o valor para '" + fieldToFilter + "':");

        if (value == null || value.trim().isEmpty()) return; // Usuário cancelou ou não digitou nada

        String dbField = "";
        String filterValue = "";
        boolean useLike = false;

        try {
            switch (fieldToFilter) {
                case "Ano":
                    dbField = "ano";
                    filterValue = Integer.toString(Integer.parseInt(value.trim())); // Valida número
                    break;
                case "Sexo":
                    dbField = "sexo";
                    filterValue = "'" + value.trim() + "'";
                    break;
                case "Média Horas":
                    dbField = "media_horas_semana";
                    filterValue = Double.toString(Double.parseDouble(value.trim().replace(",", "."))); // Valida número
                    break;
                case "Raça/Cor":
                    dbField = "raca_cor";
                    filterValue = "'%" + value.trim() + "%'";
                    useLike = true;
                    break;
                case "UF":
                    dbField = "unidade_federativa";
                    filterValue = "'" + value.trim().toUpperCase() + "'";
                    break;
            }

            if (useLike) {
                this.sql = "SELECT * FROM TrabalhoDomestico_Cuidados WHERE " + dbField + " LIKE " + filterValue;
            } else {
                this.sql = "SELECT * FROM TrabalhoDomestico_Cuidados WHERE " + dbField + " = " + filterValue;
            }
            this.sql += " ORDER BY id_trabalho;";

            MostraDados_TrabalhoDomestico();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Valor numérico inválido para o campo '" + fieldToFilter + "'.");
        }
    }//GEN-LAST:event_bFiltrarActionPerformed

    /**
     * NOVO MÉTODO
     * Executa a query de regressão e exibe os resultados em um pop-up.
     */
    private void bIndiceRegressaoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bIndiceRegressaoActionPerformed
        // 1. Define a query de regressão complexa
        String sqlRegressao = "WITH " +
            "td_data AS ( " +
            "    SELECT " +
            "        unidade_federativa, " +
            "        media_horas_semana AS x " +
            "    FROM TrabalhoDomestico_Cuidados " +
            "    WHERE ano = 2022 " +
            "      AND sexo = 'Mulher' " +
            "      AND raca_cor IS NULL " +
            "      AND unidade_federativa IN ('Norte', 'Nordeste', 'Sul', 'Centro-Oeste', 'Sudeste') " +
            "), " +
            "cg_data AS ( " +
            "    SELECT " +
            "        unidade_federativa, " +
            "        porcentagem_mulheres AS y " +
            "    FROM CARGOS_GERENCIAIS " +
            "    WHERE ano = 2022 " +
            "      AND grupo_ocupacional = 'Grupo 1 – dirigentes e gerentes' " +
            "      AND unidade_federativa IN ('Norte', 'Nordeste', 'Sul', 'Centro-Oeste') " +
            "     " +
            "    UNION ALL " +
            "     " +
            "    SELECT " +
            "        'Sudeste' as unidade_federativa, " +
            "        (SUM(numero_mulheres) / SUM(numero_total_cargos)) * 100 AS y " +
            "    FROM CARGOS_GERENCIAIS " +
            "    WHERE ano = 2022 " +
            "      AND grupo_ocupacional = 'Grupo 1 – dirigentes e gerentes' " +
            "      AND unidade_federativa IN ('São Paulo', 'Rio de Janeiro', 'Minas Gerais') " +
            "), " +
            "dados_agregados AS ( " +
            "    SELECT " +
            "        td.unidade_federativa, " +
            "        td.x, " +
            "        cg.y " +
            "    FROM td_data AS td " +
            "    JOIN cg_data AS cg ON td.unidade_federativa = cg.unidade_federativa " +
            "), " +
            "estatisticas AS ( " +
            "    SELECT " +
            "        COUNT(x) AS n, " +
            "        AVG(x)   AS avg_x, " +
            "        AVG(y)   AS avg_y, " +
            "        SUM(x)   AS sum_x, " +
            "        SUM(y)   AS sum_y, " +
            "        SUM(x*x) AS sum_xx, " +
            "        SUM(y*y) AS sum_yy, " +
            "        SUM(x*y) AS sum_xy " +
            "    FROM dados_agregados " +
            "), " +
            "coeficientes AS ( " +
            "    SELECT " +
            "        ( (n * sum_xy) - (sum_x * sum_y) ) / ( (n * sum_xx) - (sum_x * sum_x) ) AS m_coeficiente_angular, " +
            "        avg_y - ( ( (n * sum_xy) - (sum_x * sum_y) ) / ( (n * sum_xx) - (sum_x * sum_x) ) ) * avg_x AS b_intercepto, " +
            "        n, sum_x, sum_y, sum_xx, sum_yy, sum_xy " +
            "    FROM estatisticas " +
            ") " +
            "SELECT " +
            "    m_coeficiente_angular, " +
            "    b_intercepto, " +
            "    POWER( " +
            "        ( (n * sum_xy) - (sum_x * sum_y) ) / " +
            "        SQRT( ( (n * sum_xx) - (sum_x * sum_x) ) * ( (n * sum_yy) - (sum_y * sum_y) ) ) " +
            "    , 2) AS r_quadrado " +
            "FROM coeficientes;";

        // 2. Conecta ao banco
        db.ConectarBancoDados();
        if (!db.status) {
            JOptionPane.showMessageDialog(this, "Falha ao conectar ao banco.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 3. Executa a consulta
        Map<String, Double> resultados = db.SelectIndiceRegressao(sqlRegressao);
        db.FecharTransacao();

        // 4. Exibe os resultados
        if (resultados != null && !resultados.isEmpty()) {
            double m = resultados.get("m");
            double b = resultados.get("b");
            double r2 = resultados.get("r2");

            String mensagem = String.format(
                "Regressão Linear: Carga Doméstica (X) vs %% Gerência (Y)\n\n" +
                "Equação: y = %.4f * x + %.4f\n\n" +
                "Coeficiente Angular (m): %.4f\n" +
                "Intercepto (b): %.4f\n" +
                "Coeficiente de Determinação (R²): %.4f\n\n" +
                "R² (%.4f) indica que %.1f%% da variação na %% de gerência\n" +
                "pode ser explicada pela variação nas horas de trabalho doméstico.",
                m, b, m, b, r2, r2, (r2 * 100)
            );
            
            JOptionPane.showMessageDialog(this, mensagem, "Análise de Regressão", JOptionPane.INFORMATION_MESSAGE);

        } else {
            JOptionPane.showMessageDialog(this, "Não foi possível calcular o índice de regressão.", "Erro na Análise", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_bIndiceRegressaoActionPerformed

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(FormPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(FormPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(FormPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(FormPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new FormPrincipal().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton bBuscar;
    private javax.swing.JButton bCarregarAnalise;
    private javax.swing.JButton bCarregarCargos;
    private javax.swing.JButton bDelete;
    private javax.swing.JButton bFiltrar;
    private javax.swing.JButton bIndiceRegressao;
    private javax.swing.JButton bInsert;
    private javax.swing.JButton bTodos;
    private javax.swing.JButton bUpdate;
    private javax.swing.JComboBox<String> cbSexo;
    private javax.swing.JTable gridAnaliseView;
    private javax.swing.JTable gridCargosGerenciais;
    private javax.swing.JTable gridTrabalhoDomestico;
    private javax.swing.JComboBox<String> jComboBoxAno;
    private javax.swing.JComboBox<String> jComboBoxAno_Cargos;
    private javax.swing.JComboBox<String> jComboBoxGrupo_Cargos;
    private javax.swing.JComboBox<String> jComboBoxSexo;
    private javax.swing.JComboBox<String> jComboBoxUF;
    private javax.swing.JComboBox<String> jComboBoxUF_Cargos;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel_FiltroAno;
    private javax.swing.JLabel jLabel_FiltroAno_Cargos;
    private javax.swing.JLabel jLabel_FiltroGrupo_Cargos;
    private javax.swing.JLabel jLabel_FiltroSexo;
    private javax.swing.JLabel jLabel_FiltroUF;
    private javax.swing.JLabel jLabel_FiltroUF_Cargos;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanelFiltrosAnalise;
    private javax.swing.JPanel jPanelFiltrosCargos;
    private javax.swing.JScrollPane jScrollPane_Analise;
    private javax.swing.JScrollPane jScrollPane_Cargos;
    private javax.swing.JScrollPane jScrollPane_Trabalho;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JTextField tAno;
    private javax.swing.JTextField tIdTrabalho;
    private javax.swing.JTextField tMediaHoras;
    private javax.swing.JTextField tObservacoes;
    private javax.swing.JTextField tRacaCor;
    private javax.swing.JTextField tUnidadeFederativa;
    private javax.swing.JPanel tabAnaliseView;
    private javax.swing.JPanel tabCargosGerenciais;
    private javax.swing.JPanel tabTrabalhoDomestico;
    // End of variables declaration//GEN-END:variables
}