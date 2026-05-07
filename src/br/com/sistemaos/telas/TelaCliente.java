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

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import java.sql.*;
import br.com.sistemaos.dal.ModuloConexao;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import net.proteanit.sql.DbUtils;

/**
 * Código responsável por gerar a Tela Cliente e gerenciar os botões de Criar, Editar, Excluir clientes
 * informações
 *
 * @author Evandson
 * @version 1.0
 */
public class TelaCliente extends javax.swing.JInternalFrame {

    Connection conexao = null;
    PreparedStatement pst = null;
    ResultSet rs = null;

    public TelaCliente() {
        initComponents();
        conexao = ModuloConexao.conector();
    }

    // Método para criar/adicionar cliente
    private void criar() {
        String sql = "insert into tbclientes(nomeCliente, foneCliente, cpfCliente, enderecoCliente, emailCliente) values (?, ?, ?, ?, ?)";
        try {
            pst = conexao.prepareStatement(sql);
            pst.setString(1, txtCliNome.getText());
            pst.setString(2, txtCliTel.getText());
            pst.setString(3, txtCliCpf.getText());
            pst.setString(4, txtCliEndereco.getText());
            pst.setString(5, txtCliEmail.getText());

            //Validação dos campos obrigatórios
            if ((txtCliNome.getText().isEmpty()) || (txtCliTel.getText().isEmpty()) || (txtCliEndereco.getText().isEmpty())) {
                JOptionPane.showMessageDialog(null, "Preencha todos os campos obrigatórios (*)");
            } else {

                // A estrutura abaixo é usada para confirmar a inserção dos dados no BD
                int adicionado = pst.executeUpdate();
                if (adicionado > 0) {
                    JOptionPane.showMessageDialog(null, "Cliente adicionado com sucesso");
                    // abaixo, limpa os campos quando um usuário não é encontrado
                    limpar();
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro ao adicionar cliente. Cliente não adicionado.");
        }
    }

    //Método para editar/alterar cliente
    private void editar() {
        String sql = "update tbclientes set nomeCliente=?, foneCliente=?, cpfCliente=?, enderecoCliente=?, emailCliente=? where idCliente=?";
        try {
            pst = conexao.prepareStatement(sql);
            pst.setString(1, txtCliNome.getText());
            pst.setString(2, txtCliTel.getText());
            pst.setString(3, txtCliCpf.getText());
            pst.setString(4, txtCliEndereco.getText());
            pst.setString(5, txtCliEmail.getText());
            pst.setString(6, txtCliId.getText());

            //Validação dos campos obrigatórios
            if ((txtCliNome.getText().isEmpty()) || (txtCliTel.getText().isEmpty()) || (txtCliEndereco.getText().isEmpty())) {
                JOptionPane.showMessageDialog(null, "Preencha todos os campos obrigatórios (*)");
            } else {

                // A estrutura abaixo é usada para confirmar a edição/alteração dos dados no BD
                int adicionado = pst.executeUpdate();
                if (adicionado > 0) {
                    JOptionPane.showMessageDialog(null, "Dados do cliente editados com sucesso");
                    // abaixo, limpa os campos quando os dados são editados
                    limpar();
                    // Abaixo, habilita o botão Criar
                    btnCriarCli.setEnabled(true);
                }
            }

        } catch (Exception e) {
            //JOptionPane.showMessageDialog(null, "Erro ao pesquisar cliente. Cliente inexistente");
            JOptionPane.showMessageDialog(null, e.getMessage());
            e.printStackTrace();
        }
    }

    // Método para deletar/remover de clientes
    private void deletar() {
        // a estrutura abaixo confirma a remoção do cliente
        int confirma = JOptionPane.showConfirmDialog(null, "Tem certeza que deseja deletar esse cliente?", "Atenção", JOptionPane.YES_NO_OPTION);
        if (confirma == JOptionPane.YES_NO_OPTION) {
            String sql = "delete from tbclientes where idcliente=?";
            try {
                pst = conexao.prepareStatement(sql);
                pst.setString(1, txtCliId.getText());
                int apagado = pst.executeUpdate();
                if (apagado > 0) {
                    JOptionPane.showMessageDialog(null, "Cliente removido com sucesso");
                }
                // abaixo, limpa os campos quando os dados são deletados/apagados
                limpar();
                // Abaixo, habilita o botão Criar
                btnCriarCli.setEnabled(true);

            } catch (java.sql.SQLIntegrityConstraintViolationException e) {
                JOptionPane.showMessageDialog(null, "Não é possível excluir este cliente porque ele possui OS vinculadas! Exclua as OS antes de excluir o cliente", "Atenção", JOptionPane.WARNING_MESSAGE);
            } catch (Exception e) {
                //JOptionPane.showMessageDialog(null, "Erro ao deletar cliente.");
                JOptionPane.showMessageDialog(null, e.getMessage());
                e.printStackTrace();
            }
        }
    }

    // Método para pesquisar clientes através do filtro
    private void pesquisar_cliente() {
        String sql = "select idCliente as id, nomeCliente as nome, cpfCliente as cpf, enderecoCliente as endereço, foneCliente as telefone, "
                + "emailCliente as email from tbclientes where nomeCliente like ?";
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
        txtCliNome.setText(tblClientes.getModel().getValueAt(setar, 1).toString());
        txtCliTel.setText(tblClientes.getModel().getValueAt(setar, 4).toString());
        txtCliCpf.setText(tblClientes.getModel().getValueAt(setar, 2).toString());
        txtCliEndereco.setText(tblClientes.getModel().getValueAt(setar, 3).toString());
        txtCliEmail.setText(tblClientes.getModel().getValueAt(setar, 5).toString());
        txtCliId.setText(tblClientes.getModel().getValueAt(setar, 0).toString());
        // A linha abaixo desabilita o botão Criar para evitar duplicidade de cadastro
        btnCriarCli.setEnabled(false);

    }

    //Método para limpar os campos de textos após adicionar, editar ou excluir cliente
    public void limpar() {
        txtCliNome.setText(null);
        txtCliTel.setText(null);
        txtCliCpf.setText(null);
        txtCliEndereco.setText(null);
        txtCliEmail.setText(null);
        txtCliId.setText(null);
        txtCliPesquisar.setText(null);
        ((DefaultTableModel) tblClientes.getModel()).setRowCount(0);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel7 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txtCliNome = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        txtCliEndereco = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        txtCliCpf = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txtCliEmail = new javax.swing.JTextField();
        txtCliTel = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        btnCriarCli = new javax.swing.JLabel();
        btnEditarCli = new javax.swing.JLabel();
        btnDeletarCli = new javax.swing.JLabel();
        txtCliPesquisar = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblClientes = new javax.swing.JTable();
        jLabel8 = new javax.swing.JLabel();
        txtCliId = new javax.swing.JTextField();

        setBackground(new java.awt.Color(239, 217, 180));
        setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setTitle("Clientes");
        setMinimumSize(new java.awt.Dimension(116, 24));
        setNormalBounds(new java.awt.Rectangle(0, 0, 116, 0));
        setPreferredSize(new java.awt.Dimension(872, 677));

        jLabel7.setForeground(new java.awt.Color(255, 0, 0));
        jLabel7.setText("* Campos obrigatórios");

        jLabel2.setBackground(new java.awt.Color(0, 0, 0));
        jLabel2.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 24)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 0));
        jLabel2.setText("Nome");

        txtCliNome.setBackground(new java.awt.Color(255, 255, 255));
        txtCliNome.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        txtCliNome.setForeground(new java.awt.Color(0, 0, 0));
        txtCliNome.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        txtCliNome.setPreferredSize(new java.awt.Dimension(15, 30));

        jLabel9.setFont(new java.awt.Font("Dialog", 0, 18)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 0, 0));
        jLabel9.setText("*");

        jLabel3.setBackground(new java.awt.Color(0, 0, 0));
        jLabel3.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 24)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setText("Endereço");

        txtCliEndereco.setBackground(new java.awt.Color(255, 255, 255));
        txtCliEndereco.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        txtCliEndereco.setForeground(new java.awt.Color(0, 0, 0));
        txtCliEndereco.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        txtCliEndereco.setPreferredSize(new java.awt.Dimension(15, 30));

        jLabel10.setFont(new java.awt.Font("Dialog", 0, 18)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 0, 0));
        jLabel10.setText("*");

        txtCliCpf.setBackground(new java.awt.Color(255, 255, 255));
        txtCliCpf.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        txtCliCpf.setForeground(new java.awt.Color(0, 0, 0));
        txtCliCpf.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        txtCliCpf.setPreferredSize(new java.awt.Dimension(15, 30));

        jLabel4.setBackground(new java.awt.Color(0, 0, 0));
        jLabel4.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 24)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 0, 0));
        jLabel4.setText("CPF");

        jLabel5.setBackground(new java.awt.Color(0, 0, 0));
        jLabel5.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 24)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 0, 0));
        jLabel5.setText("e-mail");

        txtCliEmail.setBackground(new java.awt.Color(255, 255, 255));
        txtCliEmail.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        txtCliEmail.setForeground(new java.awt.Color(0, 0, 0));
        txtCliEmail.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        txtCliEmail.setPreferredSize(new java.awt.Dimension(15, 30));

        txtCliTel.setBackground(new java.awt.Color(255, 255, 255));
        txtCliTel.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        txtCliTel.setForeground(new java.awt.Color(0, 0, 0));
        txtCliTel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        txtCliTel.setPreferredSize(new java.awt.Dimension(15, 30));

        jLabel13.setFont(new java.awt.Font("Dialog", 0, 18)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(255, 0, 0));
        jLabel13.setText("*");

        jLabel6.setBackground(new java.awt.Color(0, 0, 0));
        jLabel6.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 24)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 0, 0));
        jLabel6.setText("Telefone");

        btnCriarCli.setIcon(new javax.swing.ImageIcon(getClass().getResource("/br/com/sistemaos/icones/ÍCONE CRIAR.png"))); // NOI18N
        btnCriarCli.setToolTipText("criar cliente");
        btnCriarCli.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCriarCli.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnCriarCliMouseClicked(evt);
            }
        });

        btnEditarCli.setIcon(new javax.swing.ImageIcon(getClass().getResource("/br/com/sistemaos/icones/ÍCONE EDITAR.png"))); // NOI18N
        btnEditarCli.setToolTipText("editar cliente");
        btnEditarCli.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnEditarCli.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnEditarCliMouseClicked(evt);
            }
        });

        btnDeletarCli.setIcon(new javax.swing.ImageIcon(getClass().getResource("/br/com/sistemaos/icones/ÍCONE DELETAR.png"))); // NOI18N
        btnDeletarCli.setToolTipText("deletar cliente");
        btnDeletarCli.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnDeletarCli.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnDeletarCliMouseClicked(evt);
            }
        });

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

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/br/com/sistemaos/icones/ICONE LUPA.png"))); // NOI18N

        tblClientes = new javax.swing.JTable(){
            public boolean isCellEditable(int rowIndex, int colIndex){
                return false;
            }
        };
        tblClientes.setBackground(new java.awt.Color(255, 255, 255));
        tblClientes.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        tblClientes.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        tblClientes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Id", "Nome", "CPF", "Endereço", "Telefone", "Email"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblClientes.setFocusable(false);
        tblClientes.getTableHeader().setResizingAllowed(false);
        tblClientes.getTableHeader().setReorderingAllowed(false);
        tblClientes.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblClientesMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblClientes);
        if (tblClientes.getColumnModel().getColumnCount() > 0) {
            tblClientes.getColumnModel().getColumn(0).setResizable(false);
        }

        jLabel8.setBackground(new java.awt.Color(0, 0, 0));
        jLabel8.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 24)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(0, 0, 0));
        jLabel8.setText("Id");

        txtCliId.setBackground(new java.awt.Color(255, 255, 255));
        txtCliId.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        txtCliId.setForeground(new java.awt.Color(0, 0, 0));
        txtCliId.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        txtCliId.setEnabled(false);
        txtCliId.setPreferredSize(new java.awt.Dimension(15, 30));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(167, 167, 167)
                        .addComponent(txtCliPesquisar, javax.swing.GroupLayout.PREFERRED_SIZE, 493, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel1))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(133, 133, 133)
                        .addComponent(btnCriarCli)
                        .addGap(41, 41, 41)
                        .addComponent(btnEditarCli)
                        .addGap(49, 49, 49)
                        .addComponent(btnDeletarCli))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(78, 78, 78)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(10, 10, 10)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel6)
                                    .addComponent(jLabel5)))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(38, 38, 38)
                                .addComponent(jLabel7))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addGap(22, 22, 22)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(txtCliTel, javax.swing.GroupLayout.PREFERRED_SIZE, 197, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jLabel13)
                                        .addGap(35, 35, 35)
                                        .addComponent(jLabel4)
                                        .addGap(18, 18, 18)
                                        .addComponent(txtCliCpf, javax.swing.GroupLayout.PREFERRED_SIZE, 241, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(txtCliEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 433, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(txtCliEndereco, javax.swing.GroupLayout.PREFERRED_SIZE, 548, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jLabel10))))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(38, 38, 38)
                                .addComponent(jLabel2)
                                .addGap(18, 18, 18)
                                .addComponent(txtCliNome, javax.swing.GroupLayout.PREFERRED_SIZE, 493, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel9)
                                .addGap(34, 34, 34)
                                .addComponent(jLabel8)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtCliId, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 819, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(27, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(47, 47, 47)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCliPesquisar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addComponent(jLabel7)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel2)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(txtCliNome, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtCliId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel8)
                        .addGap(3, 3, 3))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel9)
                        .addGap(4, 4, 4)))
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtCliTel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6))
                        .addComponent(jLabel13))
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtCliCpf, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel4)))
                .addGap(28, 28, 28)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCliEndereco, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(jLabel10))
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCliEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5))
                .addGap(61, 61, 61)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnCriarCli, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnEditarCli, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnDeletarCli, javax.swing.GroupLayout.Alignment.TRAILING))
                .addGap(28, 28, 28))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCriarCliMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCriarCliMouseClicked
        // chamando o método criar
        criar();
    }//GEN-LAST:event_btnCriarCliMouseClicked

    private void btnEditarCliMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnEditarCliMouseClicked
        // chamando o método editar
        editar();
    }//GEN-LAST:event_btnEditarCliMouseClicked

    private void btnDeletarCliMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnDeletarCliMouseClicked
        // chamando o método deletar
        deletar();
    }//GEN-LAST:event_btnDeletarCliMouseClicked

    private void txtCliPesquisarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCliPesquisarKeyReleased
        // O evento abaixo serve para fazer os nomes dos clientes irem aparecendo na tabela, conforme as letras são digitadas
        pesquisar_cliente();
    }//GEN-LAST:event_txtCliPesquisarKeyReleased

    private void tblClientesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblClientesMouseClicked
        // O evevento abaixo serve para setar as informações dos clientes nas lacunas de cadastro
        setar_campos();
    }//GEN-LAST:event_tblClientesMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel btnCriarCli;
    private javax.swing.JLabel btnDeletarCli;
    private javax.swing.JLabel btnEditarCli;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblClientes;
    private javax.swing.JTextField txtCliCpf;
    private javax.swing.JTextField txtCliEmail;
    private javax.swing.JTextField txtCliEndereco;
    private javax.swing.JTextField txtCliId;
    private javax.swing.JTextField txtCliNome;
    private javax.swing.JTextField txtCliPesquisar;
    private javax.swing.JTextField txtCliTel;
    // End of variables declaration//GEN-END:variables
}
