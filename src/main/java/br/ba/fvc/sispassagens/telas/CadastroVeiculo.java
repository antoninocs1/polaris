/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JInternalFrame.java to edit this template
 */
package br.ba.fvc.sispassagens.telas;

import br.ba.fvc.sispassagens.mapeamento.VeiculoBeans;
import br.ba.fvc.sispassagens.persistencia.VeiculoDAO;
import br.ba.fvc.sispassagens.mapeamento.UsuarioBeans;
import br.ba.fvc.sispassagens.persistencia.UsuarioDAO;
import java.awt.Color;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.JComboBox;
import javax.swing.ListSelectionModel;

/**
 *
 * @author Antonino
 */
public class CadastroVeiculo extends javax.swing.JInternalFrame {

    private static CadastroVeiculo instancia = null;
    private VeiculoDAO dao;
    private String modo = "";
    private List<VeiculoBeans> lista;
    private int indiceAtual = 0;
    private static final SimpleDateFormat SDF = new SimpleDateFormat("dd/MM/yyyy");

    /**
     * Creates new form TelaVeiculos
     */
    public CadastroVeiculo() {
        initComponents();
        setTitle("Cadastro de Veículos");
        setResizable(false);
        jToolBar1.setFloatable(false);
        jToolBar1.setBorderPainted(true);
        jToolBar1.setEnabled(false);
        jToolBar2.setVisible(true);
        jToolBar2.setFloatable(false);
        jToolBar2.setBorderPainted(true);
        jBtnAddNew.addActionListener(evt -> operacaoNavegar("inserir"));
        jBtnCancelEdit.addActionListener(evt -> operacaoNavegar("cancelar"));
        setModoEdicao(false);
        modo = "";
        inicializarDados();
        
        // Adicionar listener para sincronização entre tabela e formulário
        jTable1.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && jTable1.getSelectedRow() >= 0) {
                indiceAtual = jTable1.getSelectedRow();
                atualizarCampos();
            }
        });
    }

    public static CadastroVeiculo getInstancia() {
        if (instancia == null) {
            instancia = new CadastroVeiculo();
        }
        return instancia;
    }
 
    private void inicializarDados() {
        try {
            // Carregar motoristas primeiro
            carregarMotoristas();
            VeiculoDAO daoInicial = new VeiculoDAO();
            lista = daoInicial.listarTodas(true);
            if (!lista.isEmpty()) {
                mostrarRegistro(lista.get(indiceAtual));
            } else {
                limparCampos();
                jLabelAtual.setText("0");
            }
            // Contagem separada para garantir que a conexão esteja aberta
            VeiculoDAO daoContagem = new VeiculoDAO();
            jLabelTotal.setText(String.valueOf(daoContagem.contar(true)));
            atualizarTabela(); // Atualizar a tabela com os dados
            setModoEdicao(false);            
        } catch (Exception ex) {
            Logger.getLogger(CadastroVeiculo.class.getName()).log(Level.SEVERE, "Erro na inicialização", ex);
            // Estado de fallback
            limparCampos();
            jLabelAtual.setText("0");
            jLabelTotal.setText("0");
            lista = new ArrayList<>();
            setModoEdicao(false);
            JOptionPane.showMessageDialog(this, "Erro ao inicializar cadastro de veículos: " + ex.getMessage(),
                    "Erro de Inicialização", JOptionPane.ERROR_MESSAGE);
        }
    }   
    
    private void mostrarRegistro(VeiculoBeans veiculo) {
        if (veiculo == null) {
            limparCampos();
            jLabelAtual.setText("0");
            jLabelTotal.setText("0");
            setModoEdicao(false);
            return;
        }
        tfNumero.setText(veiculo.getNumero());
        tfPlaca.setText(veiculo.getPlaca());
        cbMotorista.setSelectedItem(veiculo.getMotorista() != null ? veiculo.getMotorista().getNome() : "");
        tfModelo.setText(veiculo.getModelo());
        Date dataCompra = veiculo.getDataCompra();
        if (dataCompra != null) {
            ftfDataCompra.setText(SDF.format(dataCompra));
        } else {
            ftfDataCompra.setText("");
        }
        spQtdPoltronas.setValue(veiculo.getQtdPoltronas());
        jLabelAtual.setText(String.valueOf(indiceAtual + 1));
        try {
            jLabelTotal.setText(String.valueOf(contarRegistros("veiculo")));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro na contagem de registros!", "Alerta", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparCampos() {
        tfNumero.setText("");
        tfPlaca.setText("");
        cbMotorista.setSelectedIndex(0);
        tfModelo.setText("");
        ftfDataCompra.setText("");
        spQtdPoltronas.setValue(0);
    }

    private void salvarRegistro() throws Exception {
        Date dataCompra = null;
        try {
            if (tfNumero.getText().trim().isEmpty() || tfPlaca.getText().trim().isEmpty() || (int) spQtdPoltronas.getValue() == 0) {
                JOptionPane.showMessageDialog(this, "Constam parâmetros que não podem ser vazios!");
                return;
            }
            VeiculoDAO daoOperacao = new VeiculoDAO();
            String dataString = ftfDataCompra.getText().trim();
            if (!dataString.isEmpty() && !dataString.equals("  /  /    ")) {
                dataCompra = SDF.parse(dataString);
            }
            UsuarioBeans motorista = null;
            String motoristaNome = cbMotorista.getSelectedItem().toString();
            if (motoristaNome != null && !motoristaNome.trim().isEmpty()) {
                motorista = new UsuarioBeans();
                motorista.setNome(motoristaNome);
            }
            VeiculoBeans veiculo = new VeiculoBeans(
                    tfNumero.getText().trim(),
                    tfPlaca.getText().trim(),
                    motorista,
                    tfModelo.getText().trim(),
                    dataCompra,
                    (int) spQtdPoltronas.getValue()
            );
            if (modo.equals("inserindo")) {
                if (daoOperacao.existe("numero", veiculo.getNumero(), false) || daoOperacao.existe("placa", veiculo.getPlaca(), false)) {
                    JOptionPane.showMessageDialog(this, "Veículo já cadastrado!");
                    return;
                }
                daoOperacao.inserir(veiculo);
                JOptionPane.showMessageDialog(this, "Registro inserido com sucesso!");
            } else if (modo.equals("editando")) {
                if (lista == null || indiceAtual >= lista.size()) {
                    JOptionPane.showMessageDialog(this, "Erro: índice inválido para edição");
                    return;
                }
                daoOperacao.atualizar(veiculo);
                JOptionPane.showMessageDialog(this, "Registro atualizado!");
            }
            // Atualizar interface após salvar
            carregarRegistros(); // Recarrega a lista completa
            setModoEdicao(false);
            modo = "";
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "Erro: Data de Compra inválida. Utilize o formato DD/MM/AAAA.", "Erro de Data", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar:\n" + e.getMessage());
        }
    }

    private void carregarMotoristas() {
        try {
            // Limpa o combobox antes de carregar
            cbMotorista.removeAllItems();
            // Adiciona item vazio como primeira opção
            cbMotorista.addItem("");
            // Cria DAO de usuários e busca apenas motoristas
            UsuarioDAO usuarioDAO = new UsuarioDAO();
            List<UsuarioBeans> motoristas = usuarioDAO.listarMotoristas();
            // Adiciona cada motorista ao combobox
            for (UsuarioBeans motorista : motoristas) {
                adicionarItemUnico(cbMotorista, motorista.getNome());
            }
        } catch (Exception ex) {
            Logger.getLogger(CadastroVeiculo.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public boolean adicionarItemUnico(JComboBox<String> comboBox, String novoItem) {
        if (novoItem == null || novoItem.trim().isEmpty()) {
            return false;
        }
        boolean existe = false;
        for (int i = 0; i < comboBox.getItemCount(); i++) {
            if (novoItem.equalsIgnoreCase(comboBox.getItemAt(i))) {
                existe = true;
                break; // Sai do loop assim que encontrar uma duplicata
            }
        }
        if (!existe) {
            comboBox.addItem(novoItem);
            return true; // Item adicionado
        } else {
            return false; // Item duplicado, não adicionado
        }
    }

    private void setModoEdicao(boolean habilitar) {
        if (habilitar) {
            tfNumero.setDisabledTextColor(Color.gray);
            tfPlaca.setDisabledTextColor(Color.gray);
            tfModelo.setDisabledTextColor(Color.gray);
            ftfDataCompra.setDisabledTextColor(Color.gray);  
        } else {
            tfNumero.setDisabledTextColor(Color.black);
            tfPlaca.setDisabledTextColor(Color.black);
            tfModelo.setDisabledTextColor(Color.black);
            ftfDataCompra.setDisabledTextColor(Color.black);  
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
        tfNumero.setEnabled(habilitar);
        tfPlaca.setEnabled(habilitar);
        cbMotorista.setEnabled(habilitar);
        tfModelo.setEnabled(habilitar);
        ftfDataCompra.setEnabled(habilitar);
        spQtdPoltronas.setEnabled(habilitar);      
        jBtnSave.setEnabled(habilitar);
        jBtnCancelEdit.setEnabled(habilitar);
    }

    private void carregarRegistros() {
        try {
            VeiculoDAO daoOperacao = new VeiculoDAO();
            lista = daoOperacao.listarTodas(true);
            if (!lista.isEmpty()) {
                if (indiceAtual >= lista.size()) {
                    indiceAtual = lista.size() - 1;
                }
                mostrarRegistro(lista.get(indiceAtual));
            } else {
                limparCampos();
                jLabelAtual.setText("0");
                jLabelTotal.setText("0");
            }
            atualizarTabela(); // Atualizar tabela após carregar registros
        } catch (Exception ex) {
            Logger.getLogger(CadastroVeiculo.class.getName()).log(Level.SEVERE, null, ex);
            lista = new ArrayList<>();
            limparCampos();
            jLabelAtual.setText("0");
            jLabelTotal.setText("0");
        }
    }

    public void atualizarCampos() {
        try {
            // Usar a lista existente, não recarregar do DAO
            if (lista == null || lista.isEmpty()) {
                limparCampos();
                jLabelAtual.setText("0");
                jLabelTotal.setText("0");
                return;
            }
            if (indiceAtual < 0) {
                indiceAtual = 0;
            }
            if (indiceAtual >= lista.size()) {
                indiceAtual = lista.size() - 1;
            }
            VeiculoBeans atual = lista.get(indiceAtual);
            tfNumero.setText(atual.getNumero());
            tfPlaca.setText(atual.getPlaca());
            cbMotorista.setSelectedItem(atual.getMotorista() != null ? atual.getMotorista().getNome() : "");
            tfModelo.setText(atual.getModelo());
            Date dataCompra = atual.getDataCompra();
            if (dataCompra != null) {
                ftfDataCompra.setText(SDF.format(dataCompra));
            } else {
                ftfDataCompra.setText("");
            }
            spQtdPoltronas.setValue(atual.getQtdPoltronas());
            jLabelAtual.setText(String.valueOf(indiceAtual + 1));
            atualizarSelecaoTabela(); // Atualizar seleção na tabela
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar campos:\n" + e.getMessage());
        }
    }

    private void atualizarTabela() {
        try {
            String[] colunas = {"Número", "Placa", "Motorista", "Modelo", "Data Compra", "Poltronas"};
            Object[][] dados = new Object[lista.size()][6];
            for (int i = 0; i < lista.size(); i++) {
                VeiculoBeans v = lista.get(i);
                dados[i][0] = v.getNumero();
                dados[i][1] = v.getPlaca();
                dados[i][2] = v.getMotorista() != null ? v.getMotorista().getNome() : "";
                dados[i][3] = v.getModelo();
                dados[i][4] = v.getDataCompra() != null ? SDF.format(v.getDataCompra()) : "";
                dados[i][5] = v.getQtdPoltronas();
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
            VeiculoDAO daoOperacao = new VeiculoDAO();
            return daoOperacao.contar(true);
        } catch (Exception ex) {
            Logger.getLogger(CadastroVeiculo.class.getName()).log(Level.SEVERE, null, ex);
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
                    if (JOptionPane.showConfirmDialog(this, "Confirma exclusão?", "Excluir registro",
                            JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                        VeiculoDAO daoOperacao = new VeiculoDAO();
                        VeiculoBeans veiculoExcluir = lista.get(indiceAtual);
                        boolean ok = daoOperacao.excluir(veiculoExcluir);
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
                    Date agora = new Date();
                    tfNumero.setText(Integer.toString(Integer.parseInt(jLabelTotal.getText())+1));
                    ftfDataCompra.setText(SDF.format(agora));                    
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
                        VeiculoDAO daoOperacao = new VeiculoDAO();
                        lista = daoOperacao.listarTodas(true);
                        if (!lista.isEmpty()) {
                            // Mantém o índice atual se possível, senão ajusta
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
                        // Em caso de erro, pelo menos limpa os campos e desativa edição
                        limparCampos();
                        jLabelAtual.setText("0");
                        jLabelTotal.setText("0");
                    }
                    setModoEdicao(false);
                    modo = "";
                    break;
                case "localizar":
                case "find":
                    String placaBusca = JOptionPane.showInputDialog("Digite a placa do Veículo para busca:");
                    if (placaBusca != null && !placaBusca.trim().isEmpty()) {
                        boolean encontrado = false;
                        int i = 0;
                        while (i < lista.size() && !encontrado) {
                            VeiculoBeans v = lista.get(i);
                            if (v.getPlaca() != null && v.getPlaca().equalsIgnoreCase(placaBusca.trim())) {
                                indiceAtual = i;       // reposiciona no registro encontrado
                                atualizarCampos();     // atualiza a tela
                                encontrado = true;
                            }
                            i++;
                        }
                        if (!encontrado) {
                            JOptionPane.showMessageDialog(this, "Placa não encontrada!");
                        }
                    }
                    break;
                case "filtrar":                    
                    String strBusca = JOptionPane.showInputDialog("Digite a placa do Veículo para busca:");
                    if (strBusca != null && !strBusca.trim().isEmpty()) {
                        VeiculoDAO daoOperacao = new VeiculoDAO();
                        List<VeiculoBeans> encontrados = daoOperacao.buscarPorPlaca(strBusca.trim(), true);
                        if (encontrados.isEmpty()) {
                            JOptionPane.showMessageDialog(this, "Placa não encontrada!");
                            lista = new ArrayList<>(lista);
                            indiceAtual = 0;
                            atualizarCampos();
                            jLabelTotal.setText(String.valueOf(lista.size()));
                        } else {
                            lista = encontrados; // mostra apenas os encontrados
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
        tfNumero = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        tfPlaca = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        cbMotorista = new javax.swing.JComboBox<>();
        jLabelIcon = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        tfModelo = new javax.swing.JTextField();
        ftfDataCompra = new javax.swing.JFormattedTextField();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        spQtdPoltronas = new javax.swing.JSpinner();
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

        jLabel1.setText("Numero");

        jLabel2.setText("Placa");

        jLabel3.setText("Motorista");

        cbMotorista.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { " ", " " }));
        cbMotorista.setToolTipText("");

        jLabelIcon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Bus1.png"))); // NOI18N

        jLabel4.setText("Modelo");

        try {
            ftfDataCompra.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.MaskFormatter("##/##/####")));
        } catch (java.text.ParseException ex) {
            ex.printStackTrace();
        }

        jLabel5.setText("Data da Compra");

        jLabel6.setText("Qtd de Poltronas");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel6)
                            .addComponent(jLabel5))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3)
                            .addComponent(tfPlaca, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2)
                            .addComponent(cbMotorista, javax.swing.GroupLayout.PREFERRED_SIZE, 161, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(spQtdPoltronas, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(ftfDataCompra)
                                .addComponent(tfModelo, javax.swing.GroupLayout.DEFAULT_SIZE, 130, Short.MAX_VALUE)
                                .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.LEADING)))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(tfNumero, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 43, Short.MAX_VALUE)
                        .addComponent(jLabelIcon)
                        .addGap(15, 15, 15))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(tfNumero, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabelIcon))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tfPlaca, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cbMotorista, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tfModelo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(ftfDataCompra, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(spQtdPoltronas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(15, Short.MAX_VALUE))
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
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)))
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(27, Short.MAX_VALUE))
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
    private javax.swing.JComboBox<String> cbMotorista;
    private javax.swing.JFormattedTextField ftfDataCompra;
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
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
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
    private javax.swing.JSpinner spQtdPoltronas;
    private javax.swing.JTextField tfModelo;
    private javax.swing.JTextField tfNumero;
    private javax.swing.JTextField tfPlaca;
    // End of variables declaration//GEN-END:variables
}
