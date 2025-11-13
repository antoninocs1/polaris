/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JInternalFrame.java to edit this template
 */
package br.ba.fvc.sispassagens.telas;

import java.sql.*;
import javax.swing.*;
import java.awt.event.*;
import java.awt.Color;
import br.ba.fvc.sispassagens.persistencia.CidadeDAO;
import br.ba.fvc.sispassagens.mapeamento.CidadeBeans;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Antonino
 */
public class CadastroCidade extends javax.swing.JInternalFrame {

    private static CadastroCidade instancia = null; 
    private String modo = ""; // controla se está inserindo ou editando
    private List<CidadeBeans> lista;
    private int indiceAtual = 0;

    /**
     * Creates new form TelaCidades
     */
    public CadastroCidade() {
        initComponents();
        setTitle("Cadastro de Cidades");
        setResizable(false);
        jToolBar1.setFloatable(false); // Impede de soltar
        jToolBar1.setBorderPainted(true); 
        jToolBar1.setEnabled(false);
        jToolBar2.setVisible(true);
        jToolBar2.setFloatable(false); // Impede de soltar
        jToolBar2.setBorderPainted(true); 
        jBtnAddNew.addActionListener(evt -> operacaoNavegar("inserir"));
        jBtnCancelEdit.addActionListener(evt -> operacaoNavegar("cancelar"));
        setModoEdicao(false);
        modo = "";
        inicializarDados();
        jTable1.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && jTable1.getSelectedRow() >= 0) {
                indiceAtual = jTable1.getSelectedRow();
                atualizarCampos();
            }
        });
    }
    
    public static CadastroCidade getInstancia() {
        if (instancia == null) {
            instancia = new CadastroCidade();
        }
        return instancia;
    }
    
    private void inicializarDados() {
        try {
            // Inicializar dados - usar DAO local para evitar problema de conexão fechada
            CidadeDAO daoInicial = new CidadeDAO();
            lista = daoInicial.listarTodas(true);
            if (!lista.isEmpty()) {
                mostrarRegistro(lista.get(indiceAtual));
            } else {
                limparCampos();
                jLabelAtual.setText("0");
            }
            CidadeDAO daoContagem = new CidadeDAO();
            jLabelTotal.setText(String.valueOf(daoContagem.contar(true)));
            atualizarTabela();
            setModoEdicao(false);            
         } catch (Exception ex) {
            Logger.getLogger(CadastroCidade.class.getName()).log(Level.SEVERE, "Erro na inicialização", ex);
            limparCampos();
            jLabelAtual.setText("0");
            jLabelTotal.setText("0");
            lista = new ArrayList<>();
            setModoEdicao(false);            
            JOptionPane.showMessageDialog(this, "Erro ao inicializar cadastro de cidades: " + ex.getMessage(),
                "Erro de Inicialização", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarRegistro(CidadeBeans cidade) {
        if (cidade == null) {
            limparCampos();
            jLabelAtual.setText("0");
            setModoEdicao(false);            
            return;
        }
        tfNomeCidade.setText(cidade.getNomeCidade());
        tfIdCidade.setText(cidade.getIdCidade());
        cbUF.setSelectedItem(cidade.getUf());
        jLabelAtual.setText(String.valueOf(indiceAtual + 1));
        try {
            jLabelTotal.setText(String.valueOf(contarRegistros("cidade")));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro na contagem de registros!","Alerta",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparCampos() {
        tfNomeCidade.setText("");
        tfIdCidade.setText("");
        cbUF.setSelectedIndex(27);
    }
    
    private void salvarRegistro() throws Exception {
        try {
             if (tfIdCidade.getText().trim().isEmpty() || tfNomeCidade.getText().trim().isEmpty() 
                || cbUF.getSelectedItem().toString().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Constam parâmetros que não podem ser vazios!");
                return;
            }
            CidadeDAO daoOperacao = new CidadeDAO();
            CidadeBeans cidade = new CidadeBeans(
                    tfIdCidade.getText().trim(),
                    tfNomeCidade.getText().trim(),
                    cbUF.getSelectedItem().toString()
            );
            if (modo.equals("inserindo")) {
                if (daoOperacao.existe("idcidade", cidade.getIdCidade(), false) || daoOperacao.existe("nomecidade", cidade.getNomeCidade(), false)) {
                    JOptionPane.showMessageDialog(this, "Cidade já cadastrada!");
                    return;
                }
                daoOperacao.inserir(cidade);
                JOptionPane.showMessageDialog(this, "Registro inserido com sucesso!");
            } else if (modo.equals("editando")) {
                if (lista == null || indiceAtual >= lista.size()) {
                    JOptionPane.showMessageDialog(this, "Erro: índice inválido para edição");
                    return;
                }
                daoOperacao.atualizar(cidade);
                JOptionPane.showMessageDialog(this, "Registro atualizado!");
            }
            // Atualizar interface após salvar
            carregarRegistros(); // Recarrega a lista completa
            setModoEdicao(false);
            modo = "";
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar:\n" + e.getMessage());
        }
    }

    private void setModoEdicao(boolean habilitar) {
       if (habilitar) {
            tfNomeCidade.setDisabledTextColor(Color.gray);
            tfIdCidade.setDisabledTextColor(Color.gray);  
        } else {
            tfNomeCidade.setDisabledTextColor(Color.black);
            tfIdCidade.setDisabledTextColor(Color.black);  
        }
        boolean haRegistros = (lista != null && !lista.isEmpty());
        // Controle dos botões baseado no modo de edição e existência de registros
        jBtnSave.setEnabled(habilitar);
        jBtnCancelEdit.setEnabled(habilitar);
        // Botões que devem estar habilitados apenas quando NÃO está em modo edição
        jBtnAddNew.setEnabled(!habilitar);
        jBtnEdit.setEnabled(!habilitar && haRegistros);
        jBtnRefresh.setEnabled(!habilitar);
        // Botões de navegação - habilitados apenas no modo normal E quando há registros
        jBtnDelete.setEnabled(!habilitar && haRegistros);
        jBtnFirst.setEnabled(!habilitar && haRegistros);
        jBtnPrior.setEnabled(!habilitar && haRegistros);
        jBtnNext.setEnabled(!habilitar && haRegistros);
        jBtnLast.setEnabled(!habilitar && haRegistros);
        jBtnPrior10.setEnabled(!habilitar && haRegistros);
        jBtnNext10.setEnabled(!habilitar && haRegistros);
        jBtnFind.setEnabled(!habilitar && haRegistros);
        // Controle dos campos de edição
        tfNomeCidade.setEditable(habilitar);
        tfIdCidade.setEditable(habilitar);
        cbUF.setEditable(habilitar);
        tfNomeCidade.setEnabled(habilitar);
        tfIdCidade.setEnabled(habilitar);
        cbUF.setEnabled(habilitar);
        jBtnSave.setEnabled(habilitar);
        jBtnCancelEdit.setEnabled(habilitar);
    }

    private void carregarRegistros() {
        try {
            CidadeDAO daoLista = new CidadeDAO();
            lista = daoLista.listarTodas(true);
            if (!lista.isEmpty()) {
                if (indiceAtual >= lista.size()) {
                    indiceAtual = lista.size() - 1;
                }
                mostrarRegistro(lista.get(indiceAtual));
            } else {
                limparCampos();
                jLabelAtual.setText("0");
            }
            CidadeDAO daoContagem = new CidadeDAO();
            jLabelTotal.setText(String.valueOf(daoContagem.contar(true)));
            atualizarTabela(); 
        } catch (Exception ex) {
            Logger.getLogger(CadastroCidade.class.getName()).log(Level.SEVERE, null, ex);
            lista = new ArrayList<>();
            limparCampos();
            jLabelAtual.setText("0");
            jLabelTotal.setText("0");
        }
    }

    public void atualizarCampos() {
        try {
            if (lista == null || lista.isEmpty()) {
                limparCampos();
                jLabelAtual.setText("0");
                jLabelTotal.setText("0");
                return;
            }
            // Normaliza índice
            if (indiceAtual < 0) {
                indiceAtual = 0;
            }
            if (indiceAtual >= lista.size()) {
                indiceAtual = lista.size() - 1;
            }
            CidadeBeans atual = lista.get(indiceAtual);
            tfNomeCidade.setText(atual.getNomeCidade());
            tfIdCidade.setText(atual.getIdCidade());
            cbUF.setSelectedItem(atual.getUf());
            jLabelAtual.setText(String.valueOf(indiceAtual + 1));
            atualizarSelecaoTabela();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar campos:\n" + e.getMessage());
        }
    }

    private void atualizarTabela() {
        try {
            String[] colunas = {"ID Cidade", "Nome da Cidade", "UF"};
            Object[][] dados = new Object[lista.size()][3];
            for (int i = 0; i < lista.size(); i++) {
                CidadeBeans c = lista.get(i);
                dados[i][0] = c.getIdCidade();
                dados[i][1] = c.getNomeCidade();
                dados[i][2] = c.getUf();
            }
            jTable1.setModel(new javax.swing.table.DefaultTableModel(
                    dados, colunas
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false; // tabela só visualiza, não edita
                }
            });
            jTable1.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            atualizarSelecaoTabela();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar tabela:\n" + e.getMessage());
        }
    }

    private void atualizarSelecaoTabela() {
        try {
            // Mantém a linha selecionada conforme o índice atual
            if (lista != null && !lista.isEmpty() && indiceAtual >= 0 && indiceAtual < lista.size()) {
                jTable1.setRowSelectionInterval(indiceAtual, indiceAtual);
                // Rolagem automática até a linha selecionada
                jTable1.scrollRectToVisible(jTable1.getCellRect(indiceAtual, 0, true));
            }
        } catch (Exception e) {
            // silencioso para evitar interrupção ao rolar
        }
    }

    public int contarRegistros(String tabela) {
        try {
            CidadeDAO daoOperacao = new CidadeDAO();
            return daoOperacao.contar(true);
        } catch (Exception ex) {
            Logger.getLogger(CadastroCidade.class.getName()).log(Level.SEVERE, null, ex);
            return 0;
        }
    }

    public void operacaoNavegar(String operacao) {
        try {
            if (lista == null) {
                carregarRegistros();
            }
            switch (operacao.toLowerCase()) {
                case "atualizar":
                    carregarRegistros();
                    break;
                case "primeiro":
                    if (!lista.isEmpty()) {
                        indiceAtual = 0;
                        atualizarCampos();
                    }
                    break;
                case "anterior":
                    if (!lista.isEmpty() && indiceAtual > 0) {
                        indiceAtual--;
                        atualizarCampos();
                    }
                    break;
                case "proximo":
                    if (!lista.isEmpty() && indiceAtual < lista.size() - 1) {
                        indiceAtual++;
                        atualizarCampos();
                    }
                    break;
                case "ultimo":
                    if (!lista.isEmpty()) {
                        indiceAtual = lista.size() - 1;
                        atualizarCampos();
                    }
                    break;
                case "retorna10":
                    if (!lista.isEmpty()) {
                        indiceAtual = Math.max(0, indiceAtual - 10);
                        atualizarCampos();
                    }
                    break;
                case "avanca10":
                    if (!lista.isEmpty()) {
                        indiceAtual = Math.min(lista.size() - 1, indiceAtual + 10);
                        atualizarCampos();
                    }
                    break;
                case "salvar":
                    salvarRegistro();
                    break;
                case "deletar":
                    if (lista == null || lista.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Nenhum registro para deletar.");
                        break;
                    }
                    if (JOptionPane.showConfirmDialog(this, "Confirma exclusão?", "Excluir",
                            JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                        CidadeDAO daoOperacao = new CidadeDAO();
                        CidadeBeans cidadeExcluir = lista.get(indiceAtual);
                        boolean ok = daoOperacao.excluir(cidadeExcluir);
                        if (ok) {
                            JOptionPane.showMessageDialog(this, "Registro excluído!");
                            carregarRegistros();
                        } else {
                            JOptionPane.showMessageDialog(this, "Não foi possível excluir o registro.");
                        }
                    }
                    break;
                case "inserir":
                    limparCampos();
                    setModoEdicao(true);
                    modo = "inserindo";
                    break;
                case "editar":
                    if (lista == null || lista.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Nenhum registro para editar.");
                        break;
                    }
                    setModoEdicao(true);
                    modo = "editando";
                    break;
                case "cancelar":
                    try {
                        CidadeDAO daoOperacao = new CidadeDAO();
                        lista = daoOperacao.listarTodas(true);
                        
                        if (!lista.isEmpty()) {
                            if (indiceAtual >= lista.size()) {
                                indiceAtual = lista.size() - 1;
                            }
                            atualizarCampos();
                        } else {
                            limparCampos();
                            jLabelAtual.setText("0");
                            jLabelTotal.setText("0");
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Erro ao recarregar dados: " + ex.getMessage());
                        limparCampos();
                        jLabelAtual.setText("0");
                        jLabelTotal.setText("0");
                    }
                    setModoEdicao(false);
                    modo = "";
                    break;
                case "localizar":
                case "find":                    
                    String nomeBusca = JOptionPane.showInputDialog("Digite o Nome da Cidade para busca:");
                    if (nomeBusca != null && !nomeBusca.trim().isEmpty()) {
                        boolean encontrado = false;
                        int i = 0;
                        while (i < lista.size() && !encontrado) {
                            CidadeBeans c = lista.get(i);
                            if (c.getNomeCidade() != null && c.getNomeCidade().equalsIgnoreCase(nomeBusca.trim())) {
                                indiceAtual = i;       // reposiciona no registro encontrado
                                atualizarCampos();     // atualiza a tela
                                atualizarSelecaoTabela(); // Faz o JTable rolar até o item
                                encontrado = true;
                            }
                            i++;
                        }
                        if (!encontrado) {
                            JOptionPane.showMessageDialog(this, "Cidade não encontrada!");
                        }
                    }
                    break;                       
                case "filtar":
                    String strBusca = JOptionPane.showInputDialog("Digite o Nome da Cidade para busca:");
                    if (strBusca != null && !strBusca.trim().isEmpty()) {
                        CidadeDAO daoOperacao = new CidadeDAO();
                        List<CidadeBeans> encontrados = daoOperacao.buscarPorNome(strBusca.trim(), true);
                        if (encontrados.isEmpty()) {
                            JOptionPane.showMessageDialog(this, "Cidade não encontrada!");
                            carregarRegistros();
                        } else {
                            lista = encontrados;
                            indiceAtual = 0;
                            atualizarCampos();
                            jLabelTotal.setText(String.valueOf(lista.size()));
                        }
                    }
                    break;
                default:
                    JOptionPane.showMessageDialog(this, "Operação inválida: " + operacao);
                    break;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao navegar:\n" + e.getMessage());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro inesperado:\n" + e.getMessage());
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        tfNomeCidade = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        tfIdCidade = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        cbUF = new javax.swing.JComboBox<>();
        jLabelIcon = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabelAtual = new javax.swing.JLabel();
        jLabelTotal = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jToolBar1 = new javax.swing.JToolBar();
        jBtnFirst = new javax.swing.JButton();
        jBtnPrior10 = new javax.swing.JButton();
        jBtnPrior = new javax.swing.JButton();
        jBtnNext = new javax.swing.JButton();
        jBtnNext10 = new javax.swing.JButton();
        jBtnLast = new javax.swing.JButton();
        jBtnFind = new javax.swing.JButton();
        jToolBar2 = new javax.swing.JToolBar();
        jBtnAddNew = new javax.swing.JButton();
        jBtnDelete = new javax.swing.JButton();
        jBtnSave = new javax.swing.JButton();
        jBtnEdit = new javax.swing.JButton();
        jBtnCancelEdit = new javax.swing.JButton();
        jBtnRefresh = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();

        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setResizable(true);

        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));

        jLabel1.setText("Nome da Cidade");

        jLabel2.setText("IDCidade (Código IBGE)");

        jLabel3.setText("UF");

        cbUF.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA", "MT", "MS", "MG", "PA", "PB", "PR", "PE", "PI", "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO", "" }));
        cbUF.setSelectedIndex(27);
        cbUF.setToolTipText("");

        jLabelIcon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Cidade1.png"))); // NOI18N

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cbUF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(jLabel1)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel2)
                                .addComponent(tfIdCidade, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabelIcon))
                        .addComponent(tfNomeCidade, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 238, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(12, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(tfNomeCidade, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(tfIdCidade, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabelIcon))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cbUF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));

        jLabelAtual.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabelAtual.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));

        jLabelTotal.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabelTotal.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabelAtual, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabelTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabelTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabelAtual, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jToolBar1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));
        jToolBar1.setRollover(true);

        jBtnFirst.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jBtnFirst.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Btn-Inicio.png"))); // NOI18N
        jBtnFirst.setText("Primeiro");
        jBtnFirst.setToolTipText("Primeiro Registro");
        jBtnFirst.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnFirst.setMargin(new java.awt.Insets(2, 2, 3, 2));
        jBtnFirst.setMaximumSize(new java.awt.Dimension(44, 35));
        jBtnFirst.setMinimumSize(new java.awt.Dimension(44, 35));
        jBtnFirst.setPreferredSize(new java.awt.Dimension(44, 35));
        jBtnFirst.setSelected(true);
        jBtnFirst.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnFirst.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnFirstActionPerformed(evt);
            }
        });
        jToolBar1.add(jBtnFirst);

        jBtnPrior10.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jBtnPrior10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Btn-Voltar2.png"))); // NOI18N
        jBtnPrior10.setText("Volta10");
        jBtnPrior10.setToolTipText("Volta 10 registros");
        jBtnPrior10.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnPrior10.setMargin(new java.awt.Insets(2, 2, 3, 2));
        jBtnPrior10.setMaximumSize(new java.awt.Dimension(44, 35));
        jBtnPrior10.setMinimumSize(new java.awt.Dimension(44, 35));
        jBtnPrior10.setPreferredSize(new java.awt.Dimension(44, 35));
        jBtnPrior10.setSelected(true);
        jBtnPrior10.setVerifyInputWhenFocusTarget(false);
        jBtnPrior10.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnPrior10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnPrior10ActionPerformed(evt);
            }
        });
        jToolBar1.add(jBtnPrior10);

        jBtnPrior.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jBtnPrior.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Btn-Voltar1.png"))); // NOI18N
        jBtnPrior.setText("Anterior");
        jBtnPrior.setToolTipText("Registro Anterior");
        jBtnPrior.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnPrior.setMargin(new java.awt.Insets(2, 2, 3, 2));
        jBtnPrior.setMaximumSize(new java.awt.Dimension(44, 35));
        jBtnPrior.setMinimumSize(new java.awt.Dimension(44, 35));
        jBtnPrior.setPreferredSize(new java.awt.Dimension(44, 35));
        jBtnPrior.setSelected(true);
        jBtnPrior.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnPrior.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnPriorActionPerformed(evt);
            }
        });
        jToolBar1.add(jBtnPrior);

        jBtnNext.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jBtnNext.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Btn-Avancar1.png"))); // NOI18N
        jBtnNext.setText("Próximo");
        jBtnNext.setToolTipText("Próximo Registro");
        jBtnNext.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnNext.setMargin(new java.awt.Insets(2, 2, 3, 2));
        jBtnNext.setMaximumSize(new java.awt.Dimension(44, 35));
        jBtnNext.setMinimumSize(new java.awt.Dimension(44, 35));
        jBtnNext.setPreferredSize(new java.awt.Dimension(44, 35));
        jBtnNext.setSelected(true);
        jBtnNext.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnNext.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnNextActionPerformed(evt);
            }
        });
        jToolBar1.add(jBtnNext);

        jBtnNext10.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jBtnNext10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Btn-Avancar2.png"))); // NOI18N
        jBtnNext10.setText("Avança10");
        jBtnNext10.setToolTipText("Avança 10 registros");
        jBtnNext10.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnNext10.setMargin(new java.awt.Insets(2, 2, 3, 2));
        jBtnNext10.setMaximumSize(new java.awt.Dimension(44, 35));
        jBtnNext10.setMinimumSize(new java.awt.Dimension(44, 35));
        jBtnNext10.setName(""); // NOI18N
        jBtnNext10.setPreferredSize(new java.awt.Dimension(44, 35));
        jBtnNext10.setSelected(true);
        jBtnNext10.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnNext10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnNext10ActionPerformed(evt);
            }
        });
        jToolBar1.add(jBtnNext10);

        jBtnLast.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jBtnLast.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Btn-Fim.png"))); // NOI18N
        jBtnLast.setText("Último");
        jBtnLast.setToolTipText("Último Registro");
        jBtnLast.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnLast.setMargin(new java.awt.Insets(2, 2, 3, 2));
        jBtnLast.setMaximumSize(new java.awt.Dimension(44, 35));
        jBtnLast.setMinimumSize(new java.awt.Dimension(44, 35));
        jBtnLast.setPreferredSize(new java.awt.Dimension(44, 35));
        jBtnLast.setSelected(true);
        jBtnLast.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnLast.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnLastActionPerformed(evt);
            }
        });
        jToolBar1.add(jBtnLast);

        jBtnFind.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jBtnFind.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Btn-Localizar.png"))); // NOI18N
        jBtnFind.setText("Localizar");
        jBtnFind.setToolTipText("Localizar Registro");
        jBtnFind.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnFind.setMargin(new java.awt.Insets(2, 2, 3, 2));
        jBtnFind.setMaximumSize(new java.awt.Dimension(44, 35));
        jBtnFind.setMinimumSize(new java.awt.Dimension(44, 35));
        jBtnFind.setPreferredSize(new java.awt.Dimension(44, 35));
        jBtnFind.setSelected(true);
        jBtnFind.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnFind.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnFindActionPerformed(evt);
            }
        });
        jToolBar1.add(jBtnFind);

        jToolBar2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));
        jToolBar2.setRollover(true);

        jBtnAddNew.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jBtnAddNew.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Btn-Somar1.png"))); // NOI18N
        jBtnAddNew.setText("Novo");
        jBtnAddNew.setToolTipText("Adiciona Novo Registro");
        jBtnAddNew.setFocusable(false);
        jBtnAddNew.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnAddNew.setMargin(new java.awt.Insets(2, 2, 3, 2));
        jBtnAddNew.setMaximumSize(new java.awt.Dimension(44, 35));
        jBtnAddNew.setMinimumSize(new java.awt.Dimension(44, 35));
        jBtnAddNew.setPreferredSize(new java.awt.Dimension(44, 35));
        jBtnAddNew.setSelected(true);
        jBtnAddNew.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jToolBar2.add(jBtnAddNew);

        jBtnDelete.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jBtnDelete.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Btn-Diminuir.png"))); // NOI18N
        jBtnDelete.setText("Excluir");
        jBtnDelete.setToolTipText("Deleta Registro");
        jBtnDelete.setFocusable(false);
        jBtnDelete.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnDelete.setMargin(new java.awt.Insets(2, 2, 3, 2));
        jBtnDelete.setMaximumSize(new java.awt.Dimension(44, 35));
        jBtnDelete.setMinimumSize(new java.awt.Dimension(44, 35));
        jBtnDelete.setPreferredSize(new java.awt.Dimension(44, 35));
        jBtnDelete.setSelected(true);
        jBtnDelete.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnDeleteActionPerformed(evt);
            }
        });
        jToolBar2.add(jBtnDelete);

        jBtnSave.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jBtnSave.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Btn-Visto1.png"))); // NOI18N
        jBtnSave.setText("Salvar");
        jBtnSave.setToolTipText("Salvar Alterações");
        jBtnSave.setFocusable(false);
        jBtnSave.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnSave.setMargin(new java.awt.Insets(2, 2, 3, 2));
        jBtnSave.setMaximumSize(new java.awt.Dimension(44, 35));
        jBtnSave.setMinimumSize(new java.awt.Dimension(44, 35));
        jBtnSave.setPreferredSize(new java.awt.Dimension(44, 35));
        jBtnSave.setSelected(true);
        jBtnSave.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnSave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnSaveActionPerformed(evt);
            }
        });
        jToolBar2.add(jBtnSave);

        jBtnEdit.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jBtnEdit.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Btn-Edit.png"))); // NOI18N
        jBtnEdit.setText("Editar");
        jBtnEdit.setToolTipText("Editar Registro");
        jBtnEdit.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnEdit.setMargin(new java.awt.Insets(2, 2, 3, 2));
        jBtnEdit.setMaximumSize(new java.awt.Dimension(44, 35));
        jBtnEdit.setMinimumSize(new java.awt.Dimension(44, 35));
        jBtnEdit.setPreferredSize(new java.awt.Dimension(44, 35));
        jBtnEdit.setSelected(true);
        jBtnEdit.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnEditActionPerformed(evt);
            }
        });
        jToolBar2.add(jBtnEdit);

        jBtnCancelEdit.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jBtnCancelEdit.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Btn-Cancelar.png"))); // NOI18N
        jBtnCancelEdit.setText("Cancelar");
        jBtnCancelEdit.setToolTipText("Cancelar Edição");
        jBtnCancelEdit.setFocusable(false);
        jBtnCancelEdit.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnCancelEdit.setMargin(new java.awt.Insets(2, 2, 3, 2));
        jBtnCancelEdit.setMaximumSize(new java.awt.Dimension(44, 35));
        jBtnCancelEdit.setMinimumSize(new java.awt.Dimension(44, 35));
        jBtnCancelEdit.setPreferredSize(new java.awt.Dimension(44, 35));
        jBtnCancelEdit.setSelected(true);
        jBtnCancelEdit.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jToolBar2.add(jBtnCancelEdit);

        jBtnRefresh.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jBtnRefresh.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Btn-Atualizar.png"))); // NOI18N
        jBtnRefresh.setText("Atualizar");
        jBtnRefresh.setToolTipText("Atualizar");
        jBtnRefresh.setFocusable(false);
        jBtnRefresh.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnRefresh.setMargin(new java.awt.Insets(2, 2, 3, 2));
        jBtnRefresh.setMaximumSize(new java.awt.Dimension(44, 35));
        jBtnRefresh.setMinimumSize(new java.awt.Dimension(44, 35));
        jBtnRefresh.setPreferredSize(new java.awt.Dimension(44, 35));
        jBtnRefresh.setSelected(true);
        jBtnRefresh.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jToolBar2.add(jBtnRefresh);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jToolBar1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jToolBar2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jToolBar1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jToolBar2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 4, Short.MAX_VALUE))
        );

        jScrollPane1.setAutoscrolls(true);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {},
                {},
                {},
                {}
            },
            new String [] {

            }
        ));
        jTable1.setDoubleBuffered(true);
        jScrollPane1.setViewportView(jTable1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 11, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 216, Short.MAX_VALUE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(18, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jBtnFirstActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnFirstActionPerformed
        // TODO add your handling code here:
        operacaoNavegar("primeiro");
    }//GEN-LAST:event_jBtnFirstActionPerformed

    private void jBtnPrior10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnPrior10ActionPerformed
        // TODO add your handling code here:
        operacaoNavegar("retorna10");
    }//GEN-LAST:event_jBtnPrior10ActionPerformed

    private void jBtnPriorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnPriorActionPerformed
        // TODO add your handling code here:
        operacaoNavegar("anterior");
    }//GEN-LAST:event_jBtnPriorActionPerformed

    private void jBtnNextActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnNextActionPerformed
        // TODO add your handling code here:
        operacaoNavegar("proximo");
    }//GEN-LAST:event_jBtnNextActionPerformed

    private void jBtnNext10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnNext10ActionPerformed
        // TODO add your handling code here:
        operacaoNavegar("avanca10");
    }//GEN-LAST:event_jBtnNext10ActionPerformed

    private void jBtnLastActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnLastActionPerformed
        // TODO add your handling code here:
        operacaoNavegar("ultimo");
    }//GEN-LAST:event_jBtnLastActionPerformed

    private void jBtnFindActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnFindActionPerformed
        // TODO add your handling code here:
        operacaoNavegar("localizar");
    }//GEN-LAST:event_jBtnFindActionPerformed

    private void jBtnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnEditActionPerformed
        // TODO add your handling code here:
        operacaoNavegar("editar");
    }//GEN-LAST:event_jBtnEditActionPerformed

    private void jBtnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnSaveActionPerformed
        // TODO add your handling code here:
        operacaoNavegar("salvar");
    }//GEN-LAST:event_jBtnSaveActionPerformed

    private void jBtnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnDeleteActionPerformed
        // TODO add your handling code here:
        operacaoNavegar("deletar");
    }//GEN-LAST:event_jBtnDeleteActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> cbUF;
    private javax.swing.JButton jBtnAddNew;
    private javax.swing.JButton jBtnCancelEdit;
    private javax.swing.JButton jBtnDelete;
    private javax.swing.JButton jBtnEdit;
    private javax.swing.JButton jBtnFind;
    private javax.swing.JButton jBtnFirst;
    private javax.swing.JButton jBtnLast;
    private javax.swing.JButton jBtnNext;
    private javax.swing.JButton jBtnNext10;
    private javax.swing.JButton jBtnPrior;
    private javax.swing.JButton jBtnPrior10;
    private javax.swing.JButton jBtnRefresh;
    private javax.swing.JButton jBtnSave;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabelAtual;
    private javax.swing.JLabel jLabelIcon;
    private javax.swing.JLabel jLabelTotal;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JToolBar jToolBar1;
    private javax.swing.JToolBar jToolBar2;
    private javax.swing.JTextField tfIdCidade;
    private javax.swing.JTextField tfNomeCidade;
    // End of variables declaration//GEN-END:variables
}
