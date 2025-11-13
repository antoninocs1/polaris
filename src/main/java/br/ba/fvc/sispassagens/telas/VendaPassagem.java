/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JInternalFrame.java to edit this template
 */
package br.ba.fvc.sispassagens.telas;

import br.ba.fvc.sispassagens.componentes.JPanelCustom;
import br.ba.fvc.sispassagens.mapeamento.PassagemBeans;
import br.ba.fvc.sispassagens.mapeamento.VeiculoBeans;
import br.ba.fvc.sispassagens.mapeamento.CidadeBeans;
import br.ba.fvc.sispassagens.persistencia.PassagemDAO;
import br.ba.fvc.sispassagens.persistencia.VeiculoDAO;
import br.ba.fvc.sispassagens.persistencia.CidadeDAO;
import java.awt.Color;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.DefaultListModel;
import javax.swing.JOptionPane;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.ListModel;
import javax.swing.ListSelectionModel;

/**
 *
 * @author Antonino
 */
public class VendaPassagem extends javax.swing.JInternalFrame {

    private static VendaPassagem instancia = null;
    private PassagemDAO dao;
    private String modo = "";
    private List<PassagemBeans> lista;
    private int indiceAtual = 0;
    private static final SimpleDateFormat SDF = new SimpleDateFormat("dd/MM/yyyy");
    private static final SimpleDateFormat SDF_HORA = new SimpleDateFormat("HH:mm");

    public VendaPassagem() {
        initComponents();
        setTitle("Venda de Passagens");
        ((JPanelCustom) jPanel4).setBackgroundImage(new javax.swing.ImageIcon(getClass().getResource("/Onibus1.png")).getImage());
        jToolBar1.setFloatable(false);
        jToolBar1.setBorderPainted(true);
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

    public static VendaPassagem getInstancia() {
        if (instancia == null) {
            instancia = new VendaPassagem();
        }
        return instancia;
    }

    private void inicializarDados() {
        try {
            // Carregar comboboxes primeiro
            carregarVeiculos();
            carregarCidades();
            carregarPoltronas(null); // Agora carrega vazio inicialmente
            // Configurar listener para quando selecionar veículo
            configurarListenerVeiculo();
            PassagemDAO daoInicial = new PassagemDAO();
            lista = daoInicial.listarTodas(true);
            if (!lista.isEmpty()) {
                mostrarRegistro(lista.get(indiceAtual));
            } else {
                limparCampos();
                jLabelAtual.setText("0");
            }
            // Contagem separada para garantir que a conexão esteja aberta
            PassagemDAO daoContagem = new PassagemDAO();
            jLabelTotal.setText(String.valueOf(daoContagem.contar(true)));
            atualizarTabela(); // Atualizar a tabela com os dados
            setModoEdicao(false);
        } catch (Exception ex) {
            Logger.getLogger(VendaPassagem.class.getName()).log(Level.SEVERE, "Erro na inicialização", ex);
            // Estado de fallback
            limparCampos();
            jLabelAtual.setText("0");
            jLabelTotal.setText("0");
            lista = new ArrayList<>();
            setModoEdicao(false);
            JOptionPane.showMessageDialog(this, "Erro ao inicializar cadastro de passagens: " + ex.getMessage(),
                    "Erro de Inicialização", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public static void limparJList(JList<?> lista) {
        ListModel<?> model = lista.getModel();
        if (model instanceof DefaultListModel) {
            // Se for DefaultListModel, usar removeAllElements()
            DefaultListModel<?> defaultModel = (DefaultListModel<?>) model;
            //defaultModel.removeAllElements();
            defaultModel.clear();
        }
    }
    
    private void mostrarRegistro(PassagemBeans passagem) {
        limparJList(jListStatusPoltronas);
        //jListStatusPoltronas.removeAll();
        if (passagem == null) {
            limparCampos();
            jLabelAtual.setText("0");
            jLabelTotal.setText("0");
            setModoEdicao(false);
            return;
        }
        tfNumPassagem.setText(String.valueOf(passagem.getId_passagem()));
        if (passagem.getId_veiculo() != null) {
            cbNumVeiculo.setSelectedItem(passagem.getId_veiculo().getNumero());
        } else {
            cbNumVeiculo.setSelectedIndex(0);
        }
        cbNumPoltrona.setSelectedItem(String.valueOf(passagem.getPoltrona()));
        Date dataSaida = passagem.getDataSaida();
        if (dataSaida != null) {
            ftfDataSaida.setText(SDF.format(dataSaida));
        } else {
            ftfDataSaida.setText("");
        }
        Date horaSaida = passagem.getHoraSaida();
        if (horaSaida != null) {
            ftfHoraSaida.setText(SDF_HORA.format(horaSaida));
        } else {
            ftfHoraSaida.setText("");
        }
        if (passagem.getCidadeOrigem() != null) {
            cbCidadeOrigem.setSelectedItem(passagem.getCidadeOrigem().getNomeCidade());
        } else {
            cbCidadeOrigem.setSelectedIndex(0);
        }
        if (passagem.getCidadeDestino() != null) {
            cbCidadeDestino.setSelectedItem(passagem.getCidadeDestino().getNomeCidade());
        } else {
            cbCidadeDestino.setSelectedIndex(0);
        }
        // ftfValorPassagem.setText(formatarValor(passagem.getValorPassagem()));
        ftfValorPassagem.setText(String.format("%.2f", passagem.getValorPassagem()).replace(".", ","));
        jLabelAtual.setText(String.valueOf(indiceAtual + 1));
        try {
            jLabelTotal.setText(String.valueOf(contarRegistros("passagem")));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro na contagem de registros!", "Alerta", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparCampos() {
        tfNumPassagem.setText("");
        cbNumVeiculo.setSelectedIndex(0);
        cbNumPoltrona.setSelectedIndex(0);
        ftfDataSaida.setText("");
        ftfHoraSaida.setText("");
        cbCidadeOrigem.setSelectedIndex(0);
        cbCidadeDestino.setSelectedIndex(0);
        ftfValorPassagem.setText("");
        limparJList(jListStatusPoltronas);
    }

    private void salvarRegistro() throws Exception {
        try {
            if (cbNumPoltrona.getSelectedItem().toString().trim().isEmpty() ||
            cbCidadeOrigem.getSelectedItem().toString().trim().isEmpty() || 
            cbCidadeDestino.getSelectedItem().toString().trim().isEmpty()) {      
                JOptionPane.showMessageDialog(this, "Constam parâmetros que não podem ser vazios!");
                return;
            }
            PassagemDAO daoOperacao = new PassagemDAO();
            // Validação de data de saída
            Date dataSaida = null;
            String dataString = ftfDataSaida.getText().trim();
            if (!dataString.isEmpty() && !dataString.equals("  /  /    ")) {
                try {
                    dataSaida = SDF.parse(dataString);
                } catch (ParseException e) {
                    JOptionPane.showMessageDialog(this, "Erro: Data de saída inválida. Use o formato DD/MM/AAAA.",
                            "Erro de Data", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                JOptionPane.showMessageDialog(this, "Data de saída é obrigatória!", "Campo Obrigatório", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // Validação de hora de saída
            Date horaSaida = null;
            String horaString = ftfHoraSaida.getText().trim();
            if (!horaString.isEmpty() && !horaString.equals("  :  ")) {
                try {
                    horaSaida = SDF_HORA.parse(horaString);
                } catch (ParseException e) {
                    JOptionPane.showMessageDialog(this, "Erro: Hora de saída inválida. Use o formato HH:MM.",
                            "Erro de Hora", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                JOptionPane.showMessageDialog(this, "Hora de saída é obrigatória!", "Campo Obrigatório", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // Obter veículo
            VeiculoBeans veiculo = null;
            String veiculoNumero = cbNumVeiculo.getSelectedItem().toString();
            if (veiculoNumero != null && !veiculoNumero.trim().isEmpty() && !veiculoNumero.equals(" ")) {
                try {
                    VeiculoDAO veiculoDAO = new VeiculoDAO();
                    veiculo = veiculoDAO.buscarPorNumero(veiculoNumero, true);
                    if (veiculo == null) {
                        JOptionPane.showMessageDialog(this, "Veículo não encontrado!", "Erro de Veículo", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Erro ao buscar veículo: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                JOptionPane.showMessageDialog(this, "Selecione um veículo!", "Campo Obrigatório", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // Obter cidade de origem
            CidadeBeans origem = obterCidadePorComboBox(cbCidadeOrigem, "origem");
            if (origem == null) {
                return;
            }
            // Obter cidade de destino
            CidadeBeans destino = obterCidadePorComboBox(cbCidadeDestino, "destino");
            if (destino == null) {
                return;
            }
            // Verificar se origem e destino são diferentes
            if (origem.getIdCidade().equals(destino.getIdCidade())) {
                JOptionPane.showMessageDialog(this, "Cidade de origem e destino não podem ser iguais!",
                        "Erro de Rota", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // Obter valor da passagem
            float valorPassagem = obterValorPassagem(ftfValorPassagem.getText());
            if (valorPassagem <= 0) {
                return;
            }
            // Obter poltrona
            int poltrona = obterPoltrona(veiculo);
            if (poltrona <= 0) {
                return;
            }
            // Criar objeto PassagemBeans
            PassagemBeans passagem;
            if (modo.equals("inserindo")) {
              // Verificar se a poltrona já está ocupada na inserção
                boolean poltronaOcupada = daoOperacao.existePoltrona(
                        veiculo.getNumero(),
                        poltrona,
                        dataSaida,
                        false
                );
                if (poltronaOcupada) {
                    JOptionPane.showMessageDialog(this,
                            "Poltrona " + poltrona + " já está ocupada no veículo " + veiculo.getNumero()
                            + " para a data selecionada / rota designada!",
                            "Poltrona Ocupada", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                // Verifica se o veículo já está alocado em outra rota na mesma data
                try {
                    boolean alocado = daoOperacao.veiculoAlocadoNaData(veiculo.getNumero(), dataSaida, false);
                    if (alocado) {
                        JOptionPane.showMessageDialog(this,
                                "Este veículo já está alocado em outra rota nesta data.",
                                "Veículo alocado", JOptionPane.WARNING_MESSAGE);
                        return;
                }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this,
                            "Erro ao verificar alocação do veículo: " + ex.getMessage(),
                            "Erro", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                passagem = new PassagemBeans(
                        0, // ID será gerado automaticamente
                        veiculo,
                        poltrona,
                        dataSaida,
                        horaSaida,
                        origem,
                        destino,
                        valorPassagem,
                        new java.util.Date() // data_cadastro
                );
                int idGerado = daoOperacao.inserir(passagem);
                DecimalFormat df = new DecimalFormat("#.00");
                
                if (idGerado > 0) {
                    JOptionPane.showMessageDialog(this,
                            "<< Viação Polaris >>"
                            + "\n\nPassagem vendida com sucesso!"
                            + "\n\nID da Passagem: " + idGerado
                            + "\nVeiculo: " + veiculo
                            + "\n\nNúmero da Poltrona: " + poltrona
                            + "\n\nData de Saida: " + SDF.format(dataSaida)
                            + "\nHora de Saida: " + SDF_HORA.format(horaSaida)
                            + "\n\nCidade de Origem: " + origem
                            + "\nCidade de Destino: " + destino  
                            + "\n\nValor da Passagem: R$ " + df.format(valorPassagem).replace(".", ","),                                       
                            "Ticket da Passagem", JOptionPane.INFORMATION_MESSAGE);
                    // Recarregar registros
                    carregarRegistros();
                    // Encontrar e mostrar a passagem recém-criada
                    encontrarPassagemPorId(idGerado);
                }
            } else if (modo.equals("editando")) {
                if (lista == null || indiceAtual >= lista.size()) {
                    JOptionPane.showMessageDialog(this, "Erro: índice inválido para edição");
                    return;
                }
                int idPassagemAtual = lista.get(indiceAtual).getId_passagem();
                passagem = new PassagemBeans(
                        idPassagemAtual,
                        veiculo,
                        poltrona,
                        dataSaida,
                        horaSaida,
                        origem,
                        destino,
                        valorPassagem,
                        lista.get(indiceAtual).getData_cadastro()
                );
                boolean atualizado = daoOperacao.atualizar(passagem);
                if (atualizado) {
                    JOptionPane.showMessageDialog(this, "Passagem atualizada com sucesso!");
                    carregarRegistros();
                    // Manter na mesma posição após edição
                    if (indiceAtual < lista.size()) {
                        mostrarRegistro(lista.get(indiceAtual));
                    }
                }
            }
            carregarRegistros(); // Recarrega a lista completa
            setModoEdicao(false);
            modo = "";
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar no banco de dados:\n" + e.getMessage(),
                    "Erro de Banco de Dados", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro inesperado:\n" + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private CidadeBeans obterCidadePorComboBox(JComboBox<String> comboBox, String tipo) {
        String nomeCidade = comboBox.getSelectedItem().toString();
        if (nomeCidade != null && !nomeCidade.trim().isEmpty() && !nomeCidade.equals(" ")) {
            try {
                CidadeDAO cidadeDAO = new CidadeDAO();
                List<CidadeBeans> cidadesEncontradas = cidadeDAO.buscarPorNome(nomeCidade, true);
                if (cidadesEncontradas != null && !cidadesEncontradas.isEmpty()) {
                    return cidadesEncontradas.get(0);
                } else {
                    JOptionPane.showMessageDialog(this, "Cidade de " + tipo + " '" + nomeCidade + "' não encontrada!",
                            "Erro de Cidade", JOptionPane.ERROR_MESSAGE);
                    return null;
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao buscar cidade de " + tipo + ": " + ex.getMessage(),
                        "Erro", JOptionPane.ERROR_MESSAGE);
                return null;
            }
        } else {
            JOptionPane.showMessageDialog(this,
                    "Selecione a cidade de " + tipo + "!", "Campo Obrigatório", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private float obterValorPassagem(String valorString) {
        if (valorString != null && !valorString.trim().isEmpty()) {
            try {
                // Remove "R$" e espaços, e substitui vírgula por ponto
                valorString = valorString.replace("R$", "").replace(".", "").replace(",", ".").replace(" ", "").trim();
                if (valorString.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Informe o valor da passagem!",
                            "Campo Obrigatório", JOptionPane.ERROR_MESSAGE);
                    return -1;
                }
                float valor = Float.parseFloat(valorString);
                if (valor <= 0) {
                    JOptionPane.showMessageDialog(this, "Valor da passagem deve ser maior que zero!",
                            "Erro de Valor", JOptionPane.ERROR_MESSAGE);
                    return -1;
                }
                return valor;
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Erro: Valor da passagem inválido!",
                        "Erro de Valor", JOptionPane.ERROR_MESSAGE);
                return -1;
            }
        } else {
            JOptionPane.showMessageDialog(this, "Informe o valor da passagem!",
                    "Campo Obrigatório", JOptionPane.ERROR_MESSAGE);
            return -1;
        }
    }

    private int obterPoltrona(VeiculoBeans veiculo) {
        String poltronaStr = cbNumPoltrona.getSelectedItem().toString();
        if (!poltronaStr.trim().isEmpty() && !poltronaStr.equals(" ")) {
            try {
                int poltrona = Integer.parseInt(poltronaStr);
                int qtdPoltronasVeiculo = veiculo.getQtdPoltronas();
                if (poltrona <= 0 || poltrona > qtdPoltronasVeiculo) {
                    JOptionPane.showMessageDialog(this, "Poltrona deve estar entre 1 e " + qtdPoltronasVeiculo + " para este veículo!",
                            "Erro de Poltrona", JOptionPane.ERROR_MESSAGE);
                    return -1;
                }
                return poltrona;
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Erro: Número de poltrona inválido!",
                        "Erro de Poltrona", JOptionPane.ERROR_MESSAGE);
                return -1;
            }
        } else {
            JOptionPane.showMessageDialog(this, "Selecione uma poltrona!",
                    "Campo Obrigatório", JOptionPane.ERROR_MESSAGE);
            return -1;
        }
    }

    private void encontrarPassagemPorId(int id) {
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId_passagem() == id) {
                indiceAtual = i;
                mostrarRegistro(lista.get(indiceAtual));
                break;
            }
        }
    }

    // Método para carregar poltronas baseado no veículo selecionado
    private void carregarPoltronas(String numeroVeiculo) {
        try {
            cbNumPoltrona.removeAllItems();
            cbNumPoltrona.addItem("");
            if (numeroVeiculo != null && !numeroVeiculo.trim().isEmpty() && !numeroVeiculo.equals(" ")) {
                VeiculoDAO veiculoDAO = new VeiculoDAO();
                VeiculoBeans veiculo = veiculoDAO.buscarPorNumero(numeroVeiculo, true);
                if (veiculo != null) {
                    int qtdPoltronas = veiculo.getQtdPoltronas();
                    // Carregar poltronas de 1 até a quantidade máxima do veículo
                    for (int i = 1; i <= qtdPoltronas; i++) {
                        cbNumPoltrona.addItem(String.valueOf(i));
                    }
                    // Atualizar tooltip com informação do veículo
                    cbNumPoltrona.setToolTipText("Veículo: " + veiculo.getNumero() + " - " + qtdPoltronas + " poltronas disponíveis");
                }
            } else {
              cbNumPoltrona.setToolTipText("Selecione um veículo primeiro");
            }
        } catch (Exception ex) {
            Logger.getLogger(VendaPassagem.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    // Adicionar este método para ser chamado quando o veículo for selecionado
    private void configurarListenerVeiculo() {
        cbNumVeiculo.addActionListener(evt -> {
            String veiculoSelecionado = cbNumVeiculo.getSelectedItem().toString();
            if (veiculoSelecionado != null && !veiculoSelecionado.trim().isEmpty() && !veiculoSelecionado.equals(" ")) {
                carregarPoltronas(veiculoSelecionado);
            } else {
                carregarPoltronas(null); // Limpa as poltronas se nenhum veículo estiver selecionado
            }
        });
    }

    private void carregarVeiculos() {
        try {
            cbNumVeiculo.removeAllItems();
            cbNumVeiculo.addItem("");
            VeiculoDAO veiculoDAO = new VeiculoDAO();
            List<VeiculoBeans> veiculos = veiculoDAO.listarTodas(true);
            for (VeiculoBeans veiculo : veiculos) {
                adicionarItemUnico(cbNumVeiculo, veiculo.getNumero());
            }
        } catch (Exception ex) {
            Logger.getLogger(VendaPassagem.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void carregarCidades() {
        try {
            cbCidadeOrigem.removeAllItems();
            cbCidadeDestino.removeAllItems();
            cbCidadeOrigem.addItem("");
            cbCidadeDestino.addItem("");
            CidadeDAO cidadeDAO = new CidadeDAO();
            List<CidadeBeans> cidades = cidadeDAO.listarTodas(true);
            for (CidadeBeans cidade : cidades) {
                adicionarItemUnico(cbCidadeOrigem, cidade.getNomeCidade());
                adicionarItemUnico(cbCidadeDestino, cidade.getNomeCidade());
            }
        } catch (Exception ex) {
            Logger.getLogger(VendaPassagem.class.getName()).log(Level.SEVERE, null, ex);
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
    
    private void listarPoltronasStatus() {
    try {
        // Obter dados
        String numeroVeiculo = cbNumVeiculo.getSelectedItem() != null ? cbNumVeiculo.getSelectedItem().toString().trim() : "";
        String dataSaidaStr = ftfDataSaida.getText().trim();
        String horaSaidaStr = ftfHoraSaida.getText().trim();
        String origemStr = cbCidadeOrigem.getSelectedItem() != null ? cbCidadeOrigem.getSelectedItem().toString().trim() : "";
        String destinoStr = cbCidadeDestino.getSelectedItem() != null ? cbCidadeDestino.getSelectedItem().toString().trim() : "";
        // Validar campos
        if (numeroVeiculo.isEmpty() || dataSaidaStr.isEmpty() || horaSaidaStr.isEmpty() ||
            origemStr.isEmpty() || destinoStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos (Veículo, Data, Hora, Origem e Destino) antes de listar as poltronas!",
                    "Campos obrigatórios", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // Converter data/hora
        Date dataSaida = SDF.parse(dataSaidaStr);
        Date horaSaida = SDF_HORA.parse(horaSaidaStr);
        // Buscar veículo e quantidade de poltronas
        VeiculoDAO veiculoDAO = new VeiculoDAO();
        VeiculoBeans veiculo = veiculoDAO.buscarPorNumero(numeroVeiculo, true);
        if (veiculo == null) {
            JOptionPane.showMessageDialog(this, "Veículo não encontrado!", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int qtdPoltronas = veiculo.getQtdPoltronas();
        // Buscar cidades
        CidadeDAO cidadeDAO = new CidadeDAO();
        CidadeBeans origem = cidadeDAO.buscarPorNome(origemStr, false).get(0);
        CidadeBeans destino = cidadeDAO.buscarPorNome(destinoStr, true).get(0);
        // Buscar poltronas ocupadas para o trecho informado
        PassagemDAO passagemDAO = new PassagemDAO();
        List<PassagemBeans> passagens = passagemDAO.buscarPorVeiculoDataHora(veiculo.getNumero(), dataSaida, horaSaida, true);
        List<Integer> poltronasOcupadas = new ArrayList<>();
        for (PassagemBeans p : passagens) {
            if (p.getCidadeOrigem().getIdCidade().equals(origem.getIdCidade()) &&
                p.getCidadeDestino().getIdCidade().equals(destino.getIdCidade())) {
                poltronasOcupadas.add(p.getPoltrona());
            }
        }
        // Montar lista de exibição
        javax.swing.DefaultListModel<String> modelo = new javax.swing.DefaultListModel<>();
        for (int i = 1; i <= qtdPoltronas; i++) {
            String status = poltronasOcupadas.contains(i) ? "Ocupada" : "Disponível";
            modelo.addElement(String.format("Poltrona %02d - %s", i, status));
        }
        // Exibir no JList1
        jListStatusPoltronas.setModel(modelo);
    } catch (ParseException e) {
        JOptionPane.showMessageDialog(this, "Erro ao converter data/hora: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Erro ao consultar banco de dados: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Erro inesperado: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
    }
}

    private void setModoEdicao(boolean habilitar) {
        if (habilitar) {
            tfNumPassagem.setDisabledTextColor(Color.gray);
            ftfDataSaida.setDisabledTextColor(Color.gray);
            ftfHoraSaida.setDisabledTextColor(Color.gray);
            ftfValorPassagem.setDisabledTextColor(Color.gray);
        } else {
            tfNumPassagem.setDisabledTextColor(Color.black);
            ftfDataSaida.setDisabledTextColor(Color.black);
            ftfHoraSaida.setDisabledTextColor(Color.black);
            ftfValorPassagem.setDisabledTextColor(Color.black);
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
        tfNumPassagem.setEditable(false); // ID não é editável
        tfNumPassagem.setEnabled(false);
        // tfNumPassagem.setEnabled(habilitar && haRegistros);
        cbNumVeiculo.setEnabled(habilitar);
        cbNumPoltrona.setEnabled(habilitar);
        ftfDataSaida.setEnabled(habilitar);
        ftfHoraSaida.setEnabled(habilitar);
        cbCidadeOrigem.setEnabled(habilitar);
        cbCidadeDestino.setEnabled(habilitar);
        ftfValorPassagem.setEnabled(habilitar);
    }
    
    private void carregarRegistros() {
        try {
            limparJList(jListStatusPoltronas);
            PassagemDAO daoOperacao = new PassagemDAO();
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
            Logger.getLogger(VendaPassagem.class.getName()).log(Level.SEVERE, null, ex);
            lista = new ArrayList<>();
            limparCampos();
            jLabelAtual.setText("0");
            jLabelTotal.setText("0");
            JOptionPane.showMessageDialog(this, "Erro ao carregar passagens: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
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
            if (indiceAtual < 0) {
                indiceAtual = 0;
            }
            if (indiceAtual >= lista.size()) {
                indiceAtual = lista.size() - 1;
            }
            mostrarRegistro(lista.get(indiceAtual));
            atualizarSelecaoTabela(); // Atualizar seleção na tabela
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar campos:\n" + e.getMessage());
        }
    }

    private void atualizarTabela() {
        try {
            String[] colunas = {"ID", "Veículo", "Poltrona", "Data Saída", "Hora Saída", "Origem", "Destino", "Valor"};
            Object[][] dados = new Object[lista.size()][8];
            for (int i = 0; i < lista.size(); i++) {
                PassagemBeans p = lista.get(i);
                dados[i][0] = p.getId_passagem();
                dados[i][1] = p.getId_veiculo() != null ? p.getId_veiculo().getNumero() : "";
                dados[i][2] = p.getPoltrona();
                dados[i][3] = p.getDataSaida() != null ? SDF.format(p.getDataSaida()) : "";
                dados[i][4] = p.getHoraSaida() != null ? SDF_HORA.format(p.getHoraSaida()) : "";
                dados[i][5] = p.getCidadeOrigem() != null ? p.getCidadeOrigem().getNomeCidade() : "";
                dados[i][6] = p.getCidadeDestino() != null ? p.getCidadeDestino().getNomeCidade() : "";
                dados[i][7] = String.format("%.2f", p.getValorPassagem()).replace(".", ",");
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
            PassagemDAO daoOperacao = new PassagemDAO();
            return daoOperacao.contar(true);
        } catch (Exception ex) {
            Logger.getLogger(VendaPassagem.class.getName()).log(Level.SEVERE, null, ex);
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
                        JOptionPane.showMessageDialog(this, "Nenhuma passagem para cancelar.");
                        break;
                    }
                    if (JOptionPane.showConfirmDialog(this, "Confirma cancelamento da passagem?", "Cancelar Passagem",
                            JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                        PassagemDAO daoOperacao = new PassagemDAO();
                        PassagemBeans passagemExcluir = lista.get(indiceAtual);
                        boolean ok = daoOperacao.excluir(passagemExcluir);
                        if (ok) {
                            JOptionPane.showMessageDialog(this, "Passagem cancelada com sucesso!");
                            carregarRegistros();
                            if (lista == null || lista.isEmpty()) {
                                PassagemDAO dao = new PassagemDAO();                                
                                dao.comandoSQL("ALTER TABLE passagem AUTO_INCREMENT = 1", true); 
                            }    
                        } else {
                            JOptionPane.showMessageDialog(this, "Não foi possível cancelar a passagem.");
                        }
                    }
                    break;
                case "inserir":
                    limparCampos();
                    Date agora = new Date();
                    ftfDataSaida.setText(SDF.format(agora));
                    ftfHoraSaida.setText(SDF_HORA.format(agora));
                    ftfValorPassagem.setText("0,00");
                    setModoEdicao(true);
                    modo = "inserindo";
                    break;
                case "editar":
                    if (lista == null || lista.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Nenhuma passagem para editar.");
                        break;
                    }
                    setModoEdicao(true);
                    modo = "editando";
                    break;
                case "cancelar":
                    try {
                        PassagemDAO daoOperacao = new PassagemDAO();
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
                    String idBusca = JOptionPane.showInputDialog("Digite o ID da Passagem:");
                    if (idBusca != null && !idBusca.trim().isEmpty()) {
                        boolean encontrado = false;
                        int i = 0;
                        while (i < lista.size() && !encontrado) {
                            PassagemBeans pb = lista.get(i);
                            if (pb.getId_passagem() == Integer.parseInt(idBusca.trim())) {                            
                                indiceAtual = i;       // reposiciona no registro encontrado
                                atualizarCampos();     // atualiza a tela
                                encontrado = true;
                            }
                            i++;
                        }
                        if (!encontrado) {
                            JOptionPane.showMessageDialog(this, "Passagem não encontrada!");
                        }
                    }
                    break;                       
                case "filtar":
                    String vlebusca = JOptionPane.showInputDialog("Digite o ID da Passagem:");
                    if (vlebusca != null && !vlebusca.trim().isEmpty()) {
                        try {
                            int vleBusca = Integer.parseInt(vlebusca.trim());
                            PassagemDAO daoOperacao = new PassagemDAO();
                            PassagemBeans encontrada = daoOperacao.buscarPorId(vleBusca);
                            if (encontrada == null) {
                                JOptionPane.showMessageDialog(this, "Passagem não encontrada!");
                                carregarRegistros();
                            } else {
                                lista = new ArrayList<>();
                                lista.add(encontrada);
                                indiceAtual = 0;
                                atualizarCampos();
                                jLabelTotal.setText("1");
                            }
                        } catch (NumberFormatException e) {
                            JOptionPane.showMessageDialog(this, "ID inválido! Digite um número.");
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

        jDialog1 = new javax.swing.JDialog();
        jDialog2 = new javax.swing.JDialog();
        jDialog3 = new javax.swing.JDialog();
        jDialog4 = new javax.swing.JDialog();
        jDialog5 = new javax.swing.JDialog();
        jDialog6 = new javax.swing.JDialog();
        jDialog7 = new javax.swing.JDialog();
        jPanel1 = new javax.swing.JPanel();
        jLabelIcon = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        tfNumPassagem = new javax.swing.JTextField();
        jPanel5 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        cbNumVeiculo = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        cbNumPoltrona = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        ftfDataSaida = new javax.swing.JFormattedTextField();
        jLabel5 = new javax.swing.JLabel();
        ftfHoraSaida = new javax.swing.JFormattedTextField();
        jLabel6 = new javax.swing.JLabel();
        cbCidadeOrigem = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        cbCidadeDestino = new javax.swing.JComboBox<>();
        jBtnPoltronas = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        ftfValorPassagem = new javax.swing.JFormattedTextField();
        jPanel4 = new br.ba.fvc.sispassagens.componentes.JPanelCustom();
        jLabel9 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jListStatusPoltronas = new javax.swing.JList<>();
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
        jPanel3 = new javax.swing.JPanel();
        jLabelAtual = new javax.swing.JLabel();
        jLabelTotal = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();

        javax.swing.GroupLayout jDialog1Layout = new javax.swing.GroupLayout(jDialog1.getContentPane());
        jDialog1.getContentPane().setLayout(jDialog1Layout);
        jDialog1Layout.setHorizontalGroup(
            jDialog1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        jDialog1Layout.setVerticalGroup(
            jDialog1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jDialog2Layout = new javax.swing.GroupLayout(jDialog2.getContentPane());
        jDialog2.getContentPane().setLayout(jDialog2Layout);
        jDialog2Layout.setHorizontalGroup(
            jDialog2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        jDialog2Layout.setVerticalGroup(
            jDialog2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jDialog3Layout = new javax.swing.GroupLayout(jDialog3.getContentPane());
        jDialog3.getContentPane().setLayout(jDialog3Layout);
        jDialog3Layout.setHorizontalGroup(
            jDialog3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        jDialog3Layout.setVerticalGroup(
            jDialog3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jDialog4Layout = new javax.swing.GroupLayout(jDialog4.getContentPane());
        jDialog4.getContentPane().setLayout(jDialog4Layout);
        jDialog4Layout.setHorizontalGroup(
            jDialog4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        jDialog4Layout.setVerticalGroup(
            jDialog4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jDialog5Layout = new javax.swing.GroupLayout(jDialog5.getContentPane());
        jDialog5.getContentPane().setLayout(jDialog5Layout);
        jDialog5Layout.setHorizontalGroup(
            jDialog5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        jDialog5Layout.setVerticalGroup(
            jDialog5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jDialog6Layout = new javax.swing.GroupLayout(jDialog6.getContentPane());
        jDialog6.getContentPane().setLayout(jDialog6Layout);
        jDialog6Layout.setHorizontalGroup(
            jDialog6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        jDialog6Layout.setVerticalGroup(
            jDialog6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jDialog7Layout = new javax.swing.GroupLayout(jDialog7.getContentPane());
        jDialog7.getContentPane().setLayout(jDialog7Layout);
        jDialog7Layout.setHorizontalGroup(
            jDialog7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        jDialog7Layout.setVerticalGroup(
            jDialog7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setResizable(true);

        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));

        jLabelIcon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Passagem_de_Onibus1.png"))); // NOI18N

        jLabel1.setText("Número da Passagem");

        jPanel5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(153, 153, 153)));

        jLabel2.setText("Número do Veículo");

        cbNumVeiculo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { " ", " " }));
        cbNumVeiculo.setToolTipText("");

        jLabel3.setText("Número da Poltrona");

        cbNumPoltrona.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { " ", " " }));
        cbNumPoltrona.setToolTipText("");

        jLabel4.setText("Data de Saída");

        try {
            ftfDataSaida.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.MaskFormatter("##/##/####")));
        } catch (java.text.ParseException ex) {
            ex.printStackTrace();
        }

        jLabel5.setText("Hora de Saída");

        try {
            ftfHoraSaida.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.MaskFormatter("##:##")));
        } catch (java.text.ParseException ex) {
            ex.printStackTrace();
        }

        jLabel6.setText("Cidade de Origem");

        cbCidadeOrigem.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { " ", " " }));
        cbCidadeOrigem.setToolTipText("");

        jLabel7.setText("Cidade de Destino");

        cbCidadeDestino.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { " ", " " }));
        cbCidadeDestino.setToolTipText("");

        jBtnPoltronas.setFont(new java.awt.Font("Segoe UI", 0, 8)); // NOI18N
        jBtnPoltronas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Btn-Poltrona2.png"))); // NOI18N
        jBtnPoltronas.setText("Status das Poltronas");
        jBtnPoltronas.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jBtnPoltronas.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jBtnPoltronas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnPoltronasActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addGap(76, 76, 76)
                        .addComponent(jLabel7))
                    .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel5Layout.createSequentialGroup()
                            .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(ftfDataSaida, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel4))
                            .addGap(12, 12, 12)
                            .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(ftfHoraSaida, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel5))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jBtnPoltronas))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel5Layout.createSequentialGroup()
                            .addComponent(cbCidadeOrigem, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(cbCidadeDestino, javax.swing.GroupLayout.PREFERRED_SIZE, 161, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cbNumVeiculo, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(12, 12, 12)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cbNumPoltrona, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel3))))
                .addContainerGap(53, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cbNumVeiculo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbNumPoltrona, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(7, 7, 7)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jBtnPoltronas)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel4)
                            .addComponent(jLabel5))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(ftfDataSaida, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(ftfHoraSaida, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(jLabel7))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cbCidadeOrigem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbCidadeDestino, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(65, 65, 65))
        );

        jLabel8.setText("Valor da Passagem");

        ftfValorPassagem.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.NumberFormatter()));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(tfNumPassagem, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel1))
                        .addGap(40, 40, 40)
                        .addComponent(jLabelIcon))
                    .addComponent(jLabel8)
                    .addComponent(ftfValorPassagem, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(tfNumPassagem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabelIcon))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(ftfValorPassagem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(72, 72, 72))
        );

        jPanel4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));
        jPanel4.setOpaque(false);

        jLabel9.setText("Poltronas");

        jListStatusPoltronas.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        jScrollPane1.setViewportView(jListStatusPoltronas);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel9)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(21, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 183, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(19, 19, 19))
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
        jBtnAddNew.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnAddNewActionPerformed(evt);
            }
        });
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

        jScrollPane2.setAutoscrolls(true);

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
        jScrollPane2.setViewportView(jTable1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 319, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 103, Short.MAX_VALUE)
                .addContainerGap())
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

    private void jBtnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnDeleteActionPerformed
        // TODO add your handling code here:
        operacaoNavegar("deletar");
    }//GEN-LAST:event_jBtnDeleteActionPerformed

    private void jBtnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnSaveActionPerformed
        // TODO add your handling code here:
        operacaoNavegar("salvar");
    }//GEN-LAST:event_jBtnSaveActionPerformed

    private void jBtnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnEditActionPerformed
        // TODO add your handling code here:
        operacaoNavegar("editar");
    }//GEN-LAST:event_jBtnEditActionPerformed

    private void jBtnPoltronasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnPoltronasActionPerformed
        // TODO add your handling code here:
        listarPoltronasStatus();
    }//GEN-LAST:event_jBtnPoltronasActionPerformed

    private void jBtnAddNewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnAddNewActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jBtnAddNewActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> cbCidadeDestino;
    private javax.swing.JComboBox<String> cbCidadeOrigem;
    private javax.swing.JComboBox<String> cbNumPoltrona;
    private javax.swing.JComboBox<String> cbNumVeiculo;
    private javax.swing.JFormattedTextField ftfDataSaida;
    private javax.swing.JFormattedTextField ftfHoraSaida;
    private javax.swing.JFormattedTextField ftfValorPassagem;
    private javax.swing.JButton jBtnAddNew;
    private javax.swing.JButton jBtnCancelEdit;
    private javax.swing.JButton jBtnDelete;
    private javax.swing.JButton jBtnEdit;
    private javax.swing.JButton jBtnFind;
    private javax.swing.JButton jBtnFirst;
    private javax.swing.JButton jBtnLast;
    private javax.swing.JButton jBtnNext;
    private javax.swing.JButton jBtnNext10;
    private javax.swing.JButton jBtnPoltronas;
    private javax.swing.JButton jBtnPrior;
    private javax.swing.JButton jBtnPrior10;
    private javax.swing.JButton jBtnRefresh;
    private javax.swing.JButton jBtnSave;
    private javax.swing.JDialog jDialog1;
    private javax.swing.JDialog jDialog2;
    private javax.swing.JDialog jDialog3;
    private javax.swing.JDialog jDialog4;
    private javax.swing.JDialog jDialog5;
    private javax.swing.JDialog jDialog6;
    private javax.swing.JDialog jDialog7;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jLabelAtual;
    private javax.swing.JLabel jLabelIcon;
    private javax.swing.JLabel jLabelTotal;
    private javax.swing.JList<String> jListStatusPoltronas;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JToolBar jToolBar1;
    private javax.swing.JToolBar jToolBar2;
    private javax.swing.JTextField tfNumPassagem;
    // End of variables declaration//GEN-END:variables
}
