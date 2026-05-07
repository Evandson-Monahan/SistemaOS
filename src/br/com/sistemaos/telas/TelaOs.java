/*
 * The MIT License
 *
 * Copyright 2026 Evandson.
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */

package br.com.sistemaos.telas;

import java.sql.*;
import br.com.sistemaos.dal.ModuloConexao;
import java.util.HashMap;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import net.proteanit.sql.DbUtils;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;

/**
 * Código responsável por gerar a Tela Ordem de Serviço e gerenciar os botões de Criar, Editar, Pesquisar, Excluir e Imprimir uma OS.
 * Ele também mostra informações completas sobre a Ordem de Serviço que foi criada e a qual cliente ela se refere. 
 * informações
 *
 * @author Evandson
 * @version 1.0
 */

public class TelaOs extends javax.swing.JInternalFrame {

    Connection conexao = null;
    PreparedStatement pst = null;
    ResultSet rs = null;

    // A linha abaixo cria variável para armazenar texto de aciordo com o radiobutton selecionado
    private String tipo;

    public TelaOs() {
        initComponents();
        conexao = ModuloConexao.conector();
    }

    // Método para criar/adicionar OS
    private void criar() {
        String sql = "insert into tbos(tipo, situacao, produto, servico, observacoes, vendedor, valor, idCliente) values (?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            pst = conexao.prepareStatement(sql);
            pst.setString(1, tipo);
            pst.setString(2, cboOsStatus.getSelectedItem().toString());
            pst.setString(3, txtProduto.getText());
            pst.setString(4, txtServico.getText());
            pst.setString(5, txtObservacoes.getText());
            pst.setString(6, txtVendedor.getText());
            pst.setString(7, txtValor.getText().replace(",", "."));
            pst.setString(8, txtCliId.getText());

            //Validação dos campos obrigatórios
            if ((txtProduto.getText().isEmpty()) || (txtValor.getText().isEmpty() || cboOsStatus.getSelectedItem().equals(" "))) {
                JOptionPane.showMessageDialog(null, "Preencha todos os campos obrigatórios (*)");
            } else {

                // A estrutura abaixo é usada para confirmar a inserção dos dados no BD
                int adicionado = pst.executeUpdate();
                if (adicionado > 0) {
                    JOptionPane.showMessageDialog(null, "Ordem de Serviço adicionada com sucesso");
                    // recureprar número de OS para realizar impressão
                    recuperarOs();
                    // abaixo, habilita botões para criação de OS
                    btnCriarOs.setEnabled(false);
                    btnPesqOs.setEnabled(false);
                    btnImprimirOs.setEnabled(true);
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro ao adicionar OS. OS não adicionada.");
            JOptionPane.showMessageDialog(null, e.getMessage());
            e.printStackTrace();
        }
    }
    
    //Método para editar/alterar OS
    private void editar(){
        String sql="update tbos set tipo=?, situacao=?, produto=?, servico=?, observacoes=?, vendedor=?, valor=? where os=?";
        try {
            pst = conexao.prepareStatement(sql);
            pst.setString(1, tipo);
            pst.setString(2, cboOsStatus.getSelectedItem().toString());
            pst.setString(3, txtProduto.getText());
            pst.setString(4, txtServico.getText());
            pst.setString(5, txtObservacoes.getText());
            pst.setString(6, txtVendedor.getText());
            pst.setString(7, txtValor.getText());
            pst.setString(8, txtOS.getText());
            
            //Validação dos campos obrigatórios
        if ((txtProduto.getText().isEmpty()) || (txtValor.getText().isEmpty() || cboOsStatus.getSelectedItem().equals(" "))) {
            JOptionPane.showMessageDialog(null, "Preencha todos os campos obrigatórios (*)");
        } else {
            
            
    // A estrutura abaixo é usada para confirmar a edição/alteração dos dados no BD
        int adicionado = pst.executeUpdate();
        if (adicionado > 0){
            JOptionPane.showMessageDialog(null, "Dados da OS editados com sucesso");
            // abaixo, limpa os campos quando os dados são editados
                limpar();
           
        }   
        }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro ao pesquisar OS. OS inexistente");
            JOptionPane.showMessageDialog(null, e.getMessage());
            e.printStackTrace();
        }
    }

    // Método para pesquisar Ordem de Serviço
    private void pesquisar() {
        String num_os = JOptionPane.showInputDialog("Número da OS:");
        String sql = "select os, date_format(dataOs, '%d/%m/%Y - %H:%i'), tipo, situacao, produto, servico, observacoes, vendedor, valor, idCliente from tbos where os= " + num_os;
        try {
            pst = conexao.prepareStatement(sql);
            rs = pst.executeQuery();

            if (rs.next()) {
                txtOS.setText(rs.getString(1));
                txtData.setText(rs.getString(2));
                //Setando os radiobuttons
                String rbtTipo = rs.getString(3);
                if (rbtTipo.equals("OS")) {
                    rbtVenda.setSelected(true);
                    tipo = "OS";
                } else {
                    rbtOrcamento.setSelected(true);
                    tipo = "Orçamento";
                }
                cboOsStatus.setSelectedItem(rs.getString(4));
                txtProduto.setText(rs.getString(5));
                txtServico.setText(rs.getString(6));
                txtObservacoes.setText(rs.getString(7));
                txtVendedor.setText(rs.getString(8));
                txtValor.setText(rs.getString(9));
                txtCliId.setText(rs.getString(10));
                // Evitando problemas de duplicidade na inserção de dados
                btnCriarOs.setEnabled(false);
                btnPesqOs.setEnabled(false);
                txtCliPesquisar.setEnabled(false);
                tblClientes.setVisible(false);
                // Ativando demais botões
                btnEditarOs.setEnabled(true);
                btnDeletarOs.setEnabled(true);
                btnImprimirOs.setEnabled(true);

            } else {
                JOptionPane.showMessageDialog(null, "OS não cadastrada");
            }
        } catch (java.sql.SQLSyntaxErrorException e) {
            JOptionPane.showMessageDialog(null, "OS Inválida");
            //System.out.println(e);
        } catch (Exception e2) {
            JOptionPane.showMessageDialog(null, e2);
        }
    }

    // Método para deletar/remover OS
    private void deletar() {
        // a estrutura abaixo confirma a remoção da OS
        int confirma = JOptionPane.showConfirmDialog(null, "Tem certeza que deseja deletar essa OS?", "Atenção", JOptionPane.YES_NO_OPTION);
        if (confirma == JOptionPane.YES_NO_OPTION) {
            String sql = "delete from tbos where os=?";
            try {
                pst = conexao.prepareStatement(sql);
                pst.setString(1, txtOS.getText());
                int apagado = pst.executeUpdate();
                if (apagado > 0) {
                    JOptionPane.showMessageDialog(null, "OS deletada com sucesso");
                }
                // abaixo, limpa os campos quando os dados são deletados/apagados
                limpar();

            } catch (Exception e) {
            }
        }
    }
    
    // Método para imprimir uma OS
    private void imprimir(){
    // Gerando impressão de OS
        int confirma = JOptionPane.showConfirmDialog(null, "Confirma a impressão dessa OS?", "Atenção!", JOptionPane.YES_NO_OPTION);
        if (confirma == JOptionPane.YES_NO_OPTION) {
            //imprimindo a OS com o framework JasperReports
            try {
                //Usando a classe HashMap para criar um filtro de OS
                HashMap filtro = new HashMap();
                filtro.put("os", Integer.parseInt(txtOS.getText()));
                conexao = ModuloConexao.conector();
                //Usando a classe JasperPrint para preparar a impressão de um relatório de serviços
                JasperPrint print = JasperFillManager.fillReport(getClass().getResourceAsStream("/relatorios/OrdemServico.jasper"), filtro, conexao);
                // A linha abaixo exibe o relatório através da classe JasperViwer
                JasperViewer.viewReport(print, false);
                limpar();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, e);
            }
        } else {
        }
    }

    // Método para pesquisar clientes através do filtro
    private void pesquisar_cliente() {
        String sql = "select idCliente as id, nomeCliente as nome, foneCliente as telefone from tbclientes where nomeCliente like ?";
        try {
            pst = conexao.prepareStatement(sql);
            // Passando o conteúdo da caixa de pesquisa para o '?' de cima
            pst.setString(1, txtCliPesquisar.getText() + "%");
            rs = pst.executeQuery();
            // A linha abaixo usa a bliblioteca rs2xml.jar, que foi baixada, para preencher a tabela automaticamente
            tblClientes.setModel(DbUtils.resultSetToTableModel(rs));

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro ao pesquisar cliente. Cliente inexistente");
        }
    }

    //Método para inserir os nomes dos clientes que são pesquisados, nas lacunas de cadastro
    public void setar_campos() {
        int setar = tblClientes.getSelectedRow();
        txtCliId.setText(tblClientes.getModel().getValueAt(setar, 0).toString());
    }

    //Método para limpar e gerenciaros campos de textos após adicionar, editar ou excluir OS
    public void limpar() {
        txtCliId.setText(null);
        txtProduto.setText(null);
        txtServico.setText(null);
        txtVendedor.setText(null);
        txtValor.setText(null);
        txtObservacoes.setText(null);
        txtCliPesquisar.setText(null);
        txtOS.setText(null);
        txtData.setText(null);
        cboOsStatus.setSelectedItem(" ");
        ((DefaultTableModel) tblClientes.getModel()).setRowCount(0);
        //Habilitando os botões
        btnCriarOs.setEnabled(true);
        btnPesqOs.setEnabled(true);
        txtCliPesquisar.setEnabled(true);
        tblClientes.setVisible(true);
        //Desabilitar os botões
        btnEditarOs.setEnabled(false);
        btnDeletarOs.setEnabled(false);
        btnImprimirOs.setEnabled(false);
    }
    
    private void recuperarOs(){
        String sql = "select max(os) from tbos";
        try {
            pst=conexao.prepareStatement(sql);
            rs=pst.executeQuery();
            
            if (rs.next()) {
                txtOS.setText(rs.getString(1));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txtOS = new javax.swing.JTextField();
        txtData = new javax.swing.JTextField();
        rbtOrcamento = new javax.swing.JRadioButton();
        rbtVenda = new javax.swing.JRadioButton();
        jLabel3 = new javax.swing.JLabel();
        cboOsStatus = new javax.swing.JComboBox<>();
        jPanel2 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        txtCliPesquisar = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        txtCliId = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblClientes = new javax.swing.JTable();
        jLabel5 = new javax.swing.JLabel();
        txtProduto = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        txtVendedor = new javax.swing.JTextField();
        txtValor = new javax.swing.JTextField();
        btnDeletarOs = new javax.swing.JLabel();
        btnPesqOs = new javax.swing.JLabel();
        btnEditarOs = new javax.swing.JLabel();
        btnCriarOs = new javax.swing.JLabel();
        btnImprimirOs = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtServico = new javax.swing.JTextArea();
        jScrollPane3 = new javax.swing.JScrollPane();
        txtObservacoes = new javax.swing.JTextArea();

        setBackground(new java.awt.Color(239, 217, 180));
        setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setTitle("Ordens de Serviços");
        setPreferredSize(new java.awt.Dimension(872, 677));
        addInternalFrameListener(new javax.swing.event.InternalFrameListener() {
            public void internalFrameActivated(javax.swing.event.InternalFrameEvent evt) {
            }
            public void internalFrameClosed(javax.swing.event.InternalFrameEvent evt) {
            }
            public void internalFrameClosing(javax.swing.event.InternalFrameEvent evt) {
            }
            public void internalFrameDeactivated(javax.swing.event.InternalFrameEvent evt) {
            }
            public void internalFrameDeiconified(javax.swing.event.InternalFrameEvent evt) {
            }
            public void internalFrameIconified(javax.swing.event.InternalFrameEvent evt) {
            }
            public void internalFrameOpened(javax.swing.event.InternalFrameEvent evt) {
                formInternalFrameOpened(evt);
            }
        });

        jPanel1.setBackground(new java.awt.Color(239, 217, 180));
        jPanel1.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));

        jLabel1.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setText("Nº OS");

        jLabel2.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 0));
        jLabel2.setText("Data");

        txtOS.setEditable(false);
        txtOS.setBackground(new java.awt.Color(242, 245, 247));
        txtOS.setFont(new java.awt.Font("Geometr212 BkCn BT", 0, 18)); // NOI18N
        txtOS.setForeground(new java.awt.Color(0, 0, 0));
        txtOS.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtOSActionPerformed(evt);
            }
        });

        txtData.setEditable(false);
        txtData.setBackground(new java.awt.Color(242, 245, 247));
        txtData.setFont(new java.awt.Font("Geometr212 BkCn BT", 0, 18)); // NOI18N
        txtData.setForeground(new java.awt.Color(0, 0, 0));

        rbtOrcamento.setBackground(new java.awt.Color(239, 217, 180));
        buttonGroup1.add(rbtOrcamento);
        rbtOrcamento.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 14)); // NOI18N
        rbtOrcamento.setForeground(new java.awt.Color(0, 0, 0));
        rbtOrcamento.setText("Orçamento");
        rbtOrcamento.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbtOrcamentoActionPerformed(evt);
            }
        });

        rbtVenda.setBackground(new java.awt.Color(239, 217, 180));
        buttonGroup1.add(rbtVenda);
        rbtVenda.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 14)); // NOI18N
        rbtVenda.setForeground(new java.awt.Color(0, 0, 0));
        rbtVenda.setText("Venda");
        rbtVenda.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rbtVendaActionPerformed(evt);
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
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(txtOS, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(55, 55, 55)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtData)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel2)
                                .addGap(0, 156, Short.MAX_VALUE))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(rbtOrcamento)
                        .addGap(18, 18, 18)
                        .addComponent(rbtVenda)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtOS, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtData, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rbtOrcamento)
                    .addComponent(rbtVenda))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel3.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setText("Situação");

        cboOsStatus.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        cboOsStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { " ", "Aguardando Aprovação", "Aguardando 1º Pagamento", "Desistência", "Entregue", "Na Bancada", "Pago", "Retornou" }));
        cboOsStatus.setToolTipText("Status do Pedido");

        jPanel2.setBackground(new java.awt.Color(239, 217, 180));
        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true), "Cliente", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Geometr415 Blk BT", 0, 18), new java.awt.Color(0, 0, 0))); // NOI18N
        jPanel2.setForeground(new java.awt.Color(0, 0, 0));

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/br/com/sistemaos/icones/ICONE LUPA.png"))); // NOI18N

        txtCliPesquisar.setBackground(new java.awt.Color(255, 255, 255));
        txtCliPesquisar.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        txtCliPesquisar.setForeground(new java.awt.Color(0, 0, 0));
        txtCliPesquisar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        txtCliPesquisar.setPreferredSize(new java.awt.Dimension(15, 30));
        txtCliPesquisar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCliPesquisarKeyReleased(evt);
            }
        });

        jLabel8.setBackground(new java.awt.Color(0, 0, 0));
        jLabel8.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 24)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(0, 0, 0));
        jLabel8.setText("*Id");

        txtCliId.setEditable(false);
        txtCliId.setBackground(new java.awt.Color(255, 255, 255));
        txtCliId.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        txtCliId.setForeground(new java.awt.Color(0, 0, 0));
        txtCliId.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        txtCliId.setEnabled(false);
        txtCliId.setPreferredSize(new java.awt.Dimension(15, 30));

        tblClientes.setBackground(new java.awt.Color(255, 255, 255));
        tblClientes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Id", "Nome", "Telefone"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblClientes.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblClientesMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblClientes);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(txtCliPesquisar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel4)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel8)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCliId, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(jPanel2Layout.createSequentialGroup()
                            .addComponent(txtCliPesquisar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(4, 4, 4))
                        .addComponent(jLabel4))
                    .addComponent(txtCliId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel5.setBackground(new java.awt.Color(0, 0, 0));
        jLabel5.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 24)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 0, 0));
        jLabel5.setText("Produto");

        txtProduto.setBackground(new java.awt.Color(255, 255, 255));
        txtProduto.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        txtProduto.setForeground(new java.awt.Color(0, 0, 0));
        txtProduto.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        txtProduto.setPreferredSize(new java.awt.Dimension(15, 30));

        jLabel6.setBackground(new java.awt.Color(0, 0, 0));
        jLabel6.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 24)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 0, 0));
        jLabel6.setText("Serviço");

        jLabel7.setBackground(new java.awt.Color(0, 0, 0));
        jLabel7.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 24)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(0, 0, 0));
        jLabel7.setText("Vendedor");

        jLabel9.setBackground(new java.awt.Color(0, 0, 0));
        jLabel9.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 24)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(0, 0, 0));
        jLabel9.setText("Valor");

        jLabel10.setBackground(new java.awt.Color(0, 0, 0));
        jLabel10.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 24)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(0, 0, 0));
        jLabel10.setText("Observações");

        txtVendedor.setBackground(new java.awt.Color(255, 255, 255));
        txtVendedor.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        txtVendedor.setForeground(new java.awt.Color(0, 0, 0));
        txtVendedor.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        txtVendedor.setPreferredSize(new java.awt.Dimension(15, 30));

        txtValor.setBackground(new java.awt.Color(255, 255, 255));
        txtValor.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        txtValor.setForeground(new java.awt.Color(0, 0, 0));
        txtValor.setText("0");
        txtValor.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        txtValor.setPreferredSize(new java.awt.Dimension(15, 30));

        btnDeletarOs.setIcon(new javax.swing.ImageIcon(getClass().getResource("/br/com/sistemaos/icones/ÍCONE DELETAR.png"))); // NOI18N
        btnDeletarOs.setToolTipText("deletar OS");
        btnDeletarOs.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnDeletarOs.setEnabled(false);
        btnDeletarOs.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnDeletarOsMouseClicked(evt);
            }
        });

        btnPesqOs.setIcon(new javax.swing.ImageIcon(getClass().getResource("/br/com/sistemaos/icones/ÍCONE PESQUISAR.png"))); // NOI18N
        btnPesqOs.setToolTipText("pesquisar OS");
        btnPesqOs.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnPesqOs.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnPesqOsMouseClicked(evt);
            }
        });

        btnEditarOs.setIcon(new javax.swing.ImageIcon(getClass().getResource("/br/com/sistemaos/icones/ÍCONE EDITAR.png"))); // NOI18N
        btnEditarOs.setToolTipText("editar OS");
        btnEditarOs.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnEditarOs.setEnabled(false);
        btnEditarOs.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnEditarOsMouseClicked(evt);
            }
        });

        btnCriarOs.setIcon(new javax.swing.ImageIcon(getClass().getResource("/br/com/sistemaos/icones/ÍCONE CRIAR.png"))); // NOI18N
        btnCriarOs.setToolTipText("criar OS");
        btnCriarOs.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCriarOs.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnCriarOsMouseClicked(evt);
            }
        });

        btnImprimirOs.setIcon(new javax.swing.ImageIcon(getClass().getResource("/br/com/sistemaos/icones/ÍCONE IMPRIMIR.png"))); // NOI18N
        btnImprimirOs.setToolTipText("Imprimir OS");
        btnImprimirOs.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnImprimirOs.setEnabled(false);
        btnImprimirOs.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnImprimirOsMouseClicked(evt);
            }
        });

        jLabel11.setFont(new java.awt.Font("Dialog", 0, 18)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 0, 0));
        jLabel11.setText("*");

        jLabel12.setFont(new java.awt.Font("Dialog", 0, 18)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(255, 0, 0));
        jLabel12.setText("*");

        jLabel13.setForeground(new java.awt.Color(255, 0, 0));
        jLabel13.setText("* Campos obrigatórios");

        jLabel14.setFont(new java.awt.Font("Dialog", 0, 18)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(255, 0, 0));
        jLabel14.setText("*");

        txtServico.setBackground(new java.awt.Color(255, 255, 255));
        txtServico.setColumns(20);
        txtServico.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        txtServico.setForeground(new java.awt.Color(0, 0, 0));
        txtServico.setRows(5);
        txtServico.setToolTipText("Escreva o tipo de serviço");
        txtServico.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        jScrollPane2.setViewportView(txtServico);

        txtObservacoes.setBackground(new java.awt.Color(255, 255, 255));
        txtObservacoes.setColumns(20);
        txtObservacoes.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        txtObservacoes.setForeground(new java.awt.Color(0, 0, 0));
        txtObservacoes.setRows(5);
        txtObservacoes.setToolTipText("Escreva as observações");
        txtObservacoes.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        jScrollPane3.setViewportView(txtObservacoes);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cboOsStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel14)
                                .addGap(2, 2, 2)))
                        .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 667, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(btnImprimirOs))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(17, 17, 17)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(212, 212, 212)
                                        .addComponent(btnEditarOs)
                                        .addGap(51, 51, 51)
                                        .addComponent(btnPesqOs))
                                    .addComponent(btnCriarOs))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnDeletarOs)))
                        .addGap(20, 20, 20))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtProduto, javax.swing.GroupLayout.PREFERRED_SIZE, 369, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel11)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel13))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane2))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel7)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtVendedor, javax.swing.GroupLayout.PREFERRED_SIZE, 158, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(55, 55, 55)
                        .addComponent(jLabel9)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtValor, javax.swing.GroupLayout.PREFERRED_SIZE, 164, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel12)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel10)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane3)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(cboOsStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel14))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel5)
                        .addComponent(txtProduto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel11))
                    .addComponent(jLabel13))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(jLabel6))
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(9, 9, 9)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtVendedor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7)
                    .addComponent(jLabel9)
                    .addComponent(txtValor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel12))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(jLabel10))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnCriarOs, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnEditarOs, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnDeletarOs, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnPesqOs))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnImprimirOs)
                .addContainerGap(10, Short.MAX_VALUE))
        );

        setBounds(0, 0, 872, 677);
    }// </editor-fold>//GEN-END:initComponents

    private void txtOSActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtOSActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtOSActionPerformed

    private void rbtOrcamentoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbtOrcamentoActionPerformed
        // Atribuindo um texto à variável Tipo se RadioButton selecionado
        tipo = "Orçamento";
    }//GEN-LAST:event_rbtOrcamentoActionPerformed

    private void btnDeletarOsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnDeletarOsMouseClicked
        // chamando o método deletar
        deletar();
    }//GEN-LAST:event_btnDeletarOsMouseClicked

    private void btnPesqOsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPesqOsMouseClicked
        // chamando o método pesquisar
        pesquisar();
    }//GEN-LAST:event_btnPesqOsMouseClicked

    private void btnEditarOsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnEditarOsMouseClicked
        // chamando o método editar
        editar();
    }//GEN-LAST:event_btnEditarOsMouseClicked

    private void btnCriarOsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCriarOsMouseClicked
        // chamando o método criar
        criar();
    }//GEN-LAST:event_btnCriarOsMouseClicked

    private void txtCliPesquisarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCliPesquisarKeyReleased
        // Chamando o método PesquisarCliente()
        pesquisar_cliente();
    }//GEN-LAST:event_txtCliPesquisarKeyReleased

    private void tblClientesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblClientesMouseClicked
        // Chamando o método setar_campos()
        setar_campos();
    }//GEN-LAST:event_tblClientesMouseClicked

    private void rbtVendaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbtVendaActionPerformed
        // Atribuindo um texto à variável Tipo se RadioButton selecionado
        tipo = "Venda";
    }//GEN-LAST:event_rbtVendaActionPerformed

    private void formInternalFrameOpened(javax.swing.event.InternalFrameEvent evt) {//GEN-FIRST:event_formInternalFrameOpened
        // Ao abrir o form, marcar o radiobutton Orçamento
        rbtOrcamento.setSelected(true);
        tipo = "Orçamento";
    }//GEN-LAST:event_formInternalFrameOpened

    private void btnImprimirOsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnImprimirOsMouseClicked
        // Chamando o método para imprimir uma OS
        imprimir();
    }//GEN-LAST:event_btnImprimirOsMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel btnCriarOs;
    private javax.swing.JLabel btnDeletarOs;
    private javax.swing.JLabel btnEditarOs;
    private javax.swing.JLabel btnImprimirOs;
    private javax.swing.JLabel btnPesqOs;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JComboBox<String> cboOsStatus;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JRadioButton rbtOrcamento;
    private javax.swing.JRadioButton rbtVenda;
    private javax.swing.JTable tblClientes;
    private javax.swing.JTextField txtCliId;
    private javax.swing.JTextField txtCliPesquisar;
    private javax.swing.JTextField txtData;
    private javax.swing.JTextField txtOS;
    private javax.swing.JTextArea txtObservacoes;
    private javax.swing.JTextField txtProduto;
    private javax.swing.JTextArea txtServico;
    private javax.swing.JTextField txtValor;
    private javax.swing.JTextField txtVendedor;
    // End of variables declaration//GEN-END:variables
}
