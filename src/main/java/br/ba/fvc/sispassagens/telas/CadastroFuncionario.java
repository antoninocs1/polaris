/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JInternalFrame.java to edit this template
 */
package br.ba.fvc.sispassagens.telas;

import java.sql.*;
import br.ba.fvc.sispassagens.persistencia.UsuarioDAO;
import br.ba.fvc.sispassagens.mapeamento.UsuarioBeans;
import java.awt.Color;
import javax.swing.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.ListSelectionModel;

/**
 *
 * @author Antonino
 */
public class CadastroFuncionario extends javax.swing.JInternalFrame {
    
    private static CadastroFuncionario instancia = null;
    private String modo = ""; // controla se está inserindo ou editando
    private List<UsuarioBeans> lista;
    private int indiceAtual = 0;
    private boolean senhaVisivel = false;
    
    /**
     * Creates new form NewJInternalFrame
     */
    public CadastroFuncionario() {
        initComponents();
        setTitle("Cadastro de Usuários (funcionários)");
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
        
        // Adicionar listener para sincronização entre tabela e formulário
        jTable1.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && jTable1.getSelectedRow() >= 0) {
                indiceAtual = jTable1.getSelectedRow();
                atualizarCampos();
            }
        });
    }
    
    public static CadastroFuncionario getInstancia() {
        if (instancia == null) {
            instancia = new CadastroFuncionario();
        }
        return instancia;
    }
    
    private void inicializarDados() {
        try {
            // Carregar cargos primeiro
            carregarCargos();
            // Inicializar dados - usar DAO local para evitar problema de conexão fechada
            UsuarioDAO daoInicial = new UsuarioDAO();
            lista = daoInicial.listarTodas(true);
            if (!lista.isEmpty()) {
                mostrarRegistro(lista.get(indiceAtual));
            } else {
                limparCampos();
                jLabelAtual.setText("0");
            }
            // Contagem separada para garantir que a conexão esteja aberta
            UsuarioDAO daoContagem = new UsuarioDAO();
            jLabelTotal.setText(String.valueOf(daoContagem.contar(true)));
            atualizarTabela(); // Atualizar a tabela com os dados
            setModoEdicao(false);
        } catch (Exception ex) {
            Logger.getLogger(CadastroFuncionario.class.getName()).log(Level.SEVERE, "Erro na inicialização", ex);
            // Estado de fallback
            limparCampos();
            jLabelAtual.setText("0");
            jLabelTotal.setText("0");
            lista = new ArrayList<>();
            setModoEdicao(false);
            JOptionPane.showMessageDialog(this, "Erro ao inicializar cadastro de funcionários: " + ex.getMessage(),
                "Erro de Inicialização", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void alternarExibicaoSenha() {
        if (tfLogin.getText().equals(TelaLogin.getLoginUsuarioLogado())) {
            if (senhaVisivel) {
                pfSenha.setEchoChar('•'); // volta a ocultar
                jBtnSenha.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ocultarSenha.png")));
                senhaVisivel = false;
            } else {
                pfSenha.setEchoChar((char) 0); // exibe senha
                jBtnSenha.setIcon(new javax.swing.ImageIcon(getClass().getResource("/exibirSenha.png")));
                senhaVisivel = true;
            }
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
                break;
            }
        }
        if (!existe) {
            comboBox.addItem(novoItem);
            return true;
        } else {
            return false;
        }
    }
    
    private void carregarCargos() {
        try {
            UsuarioDAO daoOperacao = new UsuarioDAO();
            List<UsuarioBeans> usuarios = daoOperacao.listarTodas(true);
            for (UsuarioBeans usuario : usuarios) {
                String cargo = usuario.getCargo();
                if (cargo != null && !cargo.trim().isEmpty()) {
                    adicionarItemUnico(cbCargo, cargo);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar cargos:\n" + ex.getMessage());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar cargos:\n" + ex.getMessage());
        }
    }

    private void mostrarRegistro(UsuarioBeans usuario) {
        if (usuario == null) {
            limparCampos();
            jLabelAtual.setText("0");
            setModoEdicao(false);
            return;
        }
        tfNome.setText(usuario.getNome());
        adicionarItemUnico(cbCargo, usuario.getCargo());
        cbCargo.setSelectedItem(usuario.getCargo());
        tfLogin.setText(usuario.getLogin());
        pfSenha.setText(usuario.getSenha());
        tfEmail.setText(usuario.getEmail());
        jLabelAtual.setText(String.valueOf(indiceAtual + 1));
        if (senhaVisivel) {
            pfSenha.setEchoChar('•');
            jBtnSenha.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ocultarSenha.png")));
            senhaVisivel = false;
        }
    }

    private void limparCampos() {
        tfNome.setText("");
        if (cbCargo.getItemCount() > 0) {
            cbCargo.setSelectedIndex(0);
        } else {
            cbCargo.setSelectedItem(" ");
        }
        tfLogin.setText("");
        pfSenha.setText("");
        tfEmail.setText("");
    }

    private void salvarRegistro() throws Exception {
        try {
            if (tfNome.getText().trim().isEmpty() || cbCargo.getSelectedItem().toString().trim().isEmpty() || 
                tfLogin.getText().trim().isEmpty() || pfSenha.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Constam parâmetros que não podem ser vazios!");
                return;
            }
            UsuarioDAO daoOperacao = new UsuarioDAO();
            String nome = tfNome.getText().trim();
            String cargo = cbCargo.getSelectedItem().toString().trim();
            String login = tfLogin.getText().trim();
            String senha = pfSenha.getText().trim();
            String email = tfEmail.getText().trim();
            if (login.isEmpty() || nome.isEmpty() || senha.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Preencha todos os campos obrigatórios!");
                return;
            }
            UsuarioBeans usuario = new UsuarioBeans(nome, cargo, login, senha, email);
            if (modo.equals("inserindo")) {
                if (daoOperacao.existe("login", login, false)) {
                    JOptionPane.showMessageDialog(this, "Usuário(login) já cadastrado!");
                    return;
                }
                if (daoOperacao.existe("nome", nome, false)) {
                    JOptionPane.showMessageDialog(this, "Nome já cadastrado!");
                    return;
                }
                daoOperacao.inserir(usuario);
                JOptionPane.showMessageDialog(this, "Registro inserido com sucesso!");

            } else if (modo.equals("editando")) {
                // Para edição, precisamos do usuário atual para comparação
                UsuarioBeans usuarioAtual = lista.get(indiceAtual);
                if (daoOperacao.existe("nome", nome, false) && !nome.equalsIgnoreCase(usuarioAtual.getNome())) {
                    JOptionPane.showMessageDialog(this, "Já existe outro registro com este nome!");
                    return;
                }
                if (daoOperacao.existe("login", login, false) && !login.equals(usuarioAtual.getLogin())) {
                    JOptionPane.showMessageDialog(this, "Já existe outro usuário com este login!");
                    return;
                }
                if (lista == null || indiceAtual >= lista.size()) {
                    JOptionPane.showMessageDialog(this, "Erro: índice inválido para edição");
                    return;
                }                
                daoOperacao.atualizar(usuario);
                JOptionPane.showMessageDialog(this, "Registro atualizado!");
            }

            // Atualizar interface após salvar
            adicionarItemUnico(cbCargo, cargo);
            carregarRegistros(); // Recarrega a lista completa
            setModoEdicao(false);
            modo = "";
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar:\n" + e.getMessage());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro inesperado ao salvar:\n" + e.getMessage());
        }
    }
    
    private void setModoEdicao(boolean habilitar) {
       if (habilitar) {
            tfNome.setDisabledTextColor(Color.gray);
            tfLogin.setDisabledTextColor(Color.gray);
            pfSenha.setDisabledTextColor(Color.gray);
            tfEmail.setDisabledTextColor(Color.gray); 
        } else {
            tfNome.setDisabledTextColor(Color.black);
            tfLogin.setDisabledTextColor(Color.black);
            pfSenha.setDisabledTextColor(Color.black);
            tfEmail.setDisabledTextColor(Color.black);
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
        tfNome.setEditable(habilitar);
        cbCargo.setEditable(habilitar);
        tfLogin.setEditable(habilitar);
        pfSenha.setEditable(habilitar);
        tfEmail.setEditable(habilitar);
        tfNome.setEnabled(habilitar);
        cbCargo.setEnabled(habilitar);
        tfLogin.setEnabled(habilitar);
        pfSenha.setEnabled(habilitar);
        tfEmail.setEnabled(habilitar);
        if (senhaVisivel) {
            pfSenha.setEchoChar('•');
            jBtnSenha.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ocultarSenha.png")));
            senhaVisivel = false;
        }
    }

    private void carregarRegistros() {
        try {
            UsuarioDAO daoOperacao = new UsuarioDAO();
            lista = daoOperacao.listarTodas(true);
            if (!lista.isEmpty()) {
                if (indiceAtual >= lista.size()) {
                    indiceAtual = lista.size() - 1;
                }
                atualizarCampos();
            } else {
                limparCampos();
                jLabelAtual.setText("0");
            }
            // Atualizar contador com NOVA instância do DAO
            UsuarioDAO daoContagem = new UsuarioDAO();
            jLabelTotal.setText(String.valueOf(daoContagem.contar(true)));
            atualizarTabela(); // Atualizar tabela após carregar registros
        } catch (Exception ex) {
            Logger.getLogger(CadastroFuncionario.class.getName()).log(Level.SEVERE, null, ex);
            lista = new ArrayList<>();
            limparCampos();
            jLabelAtual.setText("0");
            jLabelTotal.setText("0");
        }
    }
    
    private void atualizarCampos() {
        try {
            if (lista == null || lista.isEmpty()) {
                limparCampos();
                jLabelAtual.setText("0");
                return;
            }
            if (indiceAtual < 0) {
                indiceAtual = 0;
            }
            if (indiceAtual >= lista.size()) {
                indiceAtual = lista.size() - 1;
            }
            UsuarioBeans atual = lista.get(indiceAtual);
            tfNome.setText(atual.getNome());
            cbCargo.setSelectedItem(atual.getCargo());
            tfLogin.setText(atual.getLogin());
            pfSenha.setText(atual.getSenha());
            tfEmail.setText(atual.getEmail());
            jLabelAtual.setText(String.valueOf(indiceAtual + 1));
            if (senhaVisivel) {
                pfSenha.setEchoChar('•');
                jBtnSenha.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ocultarSenha.png")));
                senhaVisivel = false;
            }
            atualizarSelecaoTabela(); // Atualizar seleção na tabela
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar campos:\n" + e.getMessage());
        }
    }

    private void atualizarTabela() {
        try {
            String[] colunas = {"Nome", "Cargo", "Login", "Email"};
            Object[][] dados = new Object[lista.size()][4];
            for (int i = 0; i < lista.size(); i++) {
                UsuarioBeans u = lista.get(i);
                dados[i][0] = u.getNome();
                dados[i][1] = u.getCargo();
                dados[i][2] = u.getLogin();
                dados[i][3] = u.getEmail();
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
                        UsuarioDAO daoOperacao = new UsuarioDAO();
                        UsuarioBeans usuarioExcluir = lista.get(indiceAtual);
                        boolean ok = daoOperacao.excluir(usuarioExcluir);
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
                        UsuarioDAO daoOperacao = new UsuarioDAO();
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
                    String loginBusca = JOptionPane.showInputDialog("Digite o login do usuário para busca:");
                    if (loginBusca != null && !loginBusca.trim().isEmpty()) {
                        boolean encontrado = false;
                        int i = 0;
                        while (i < lista.size() && !encontrado) {
                            UsuarioBeans u = lista.get(i);
                            if (u.getLogin() != null && u.getLogin().equalsIgnoreCase(loginBusca.trim())) {
                                indiceAtual = i;       // reposiciona no registro encontrado
                                atualizarCampos();     // atualiza a tela
                                encontrado = true;
                            }
                            i++;
                        }
                        if (!encontrado) {
                            JOptionPane.showMessageDialog(this, "Login não encontrado!");
                        }
                    }
                    break;                    
                case "filtar":
                    String strBusca = JOptionPane.showInputDialog("Digite o login do usuário para busca:");
                    if (strBusca != null && !strBusca.trim().isEmpty()) {
                        try {
                            UsuarioDAO daoOperacao = new UsuarioDAO();
                            UsuarioBeans encontrado = daoOperacao.buscarPorLogin(strBusca.trim(), true);
                            if (encontrado != null) {
                                lista = new ArrayList<>();
                                lista.add(encontrado);
                                indiceAtual = 0;
                                atualizarCampos();
                                jLabelTotal.setText("1");
                            } else {
                                JOptionPane.showMessageDialog(this, "Login não encontrado!");
                                carregarRegistros();
                            }
                        } catch (SQLException e) {
                            JOptionPane.showMessageDialog(this, "Erro na busca:\n" + e.getMessage());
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

        jPanel3 = new javax.swing.JPanel();
        jLabelAtual = new javax.swing.JLabel();
        jLabelTotal = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        pfSenha = new javax.swing.JPasswordField();
        jLabel5 = new javax.swing.JLabel();
        tfNome = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        tfLogin = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        tfEmail = new javax.swing.JTextField();
        jLabelIcon = new javax.swing.JLabel();
        cbCargo = new javax.swing.JComboBox<>();
        jBtnSenha = new javax.swing.JButton();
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

        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));

        jLabel5.setText("Email");

        jLabel4.setText("Senha");

        jLabel2.setText("Cargo/função");

        jLabel1.setText("Nome");

        jLabel3.setText("Login");

        jLabelIcon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Funcionario1.png"))); // NOI18N

        cbCargo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { " " }));

        jBtnSenha.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ocultarSenha.png"))); // NOI18N
        jBtnSenha.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnSenhaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(tfEmail, javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(tfLogin, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel4))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabelIcon))
                            .addComponent(cbCargo, 0, 240, Short.MAX_VALUE)
                            .addComponent(tfNome))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2)
                            .addComponent(jLabel1)
                            .addComponent(jLabel5)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(pfSenha, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jBtnSenha, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(81, 81, 81))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tfNome, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cbCargo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabelIcon)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(tfLogin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel4)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pfSenha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jBtnSenha, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tfEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(22, Short.MAX_VALUE))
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
                .addGap(8, 8, 8)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 4, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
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

    private void jBtnSenhaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnSenhaActionPerformed
        // TODO add your handling code here:
        alternarExibicaoSenha();
    }//GEN-LAST:event_jBtnSenhaActionPerformed

    private void jBtnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnDeleteActionPerformed
        // TODO add your handling code here:
        operacaoNavegar("deletar");
    }//GEN-LAST:event_jBtnDeleteActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> cbCargo;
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
    private javax.swing.JButton jBtnSenha;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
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
    private javax.swing.JPasswordField pfSenha;
    private javax.swing.JTextField tfEmail;
    private javax.swing.JTextField tfLogin;
    private javax.swing.JTextField tfNome;
    // End of variables declaration//GEN-END:variables
}
