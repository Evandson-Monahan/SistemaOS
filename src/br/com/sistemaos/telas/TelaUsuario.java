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
import javax.swing.JOptionPane;

/**
 * Código responsável por gerar a Tela Usário e gerenciar os botões de Criar, Editar, Pesquisar e Excluir usuários do sistema
 * Ela também contem caixas de textos onde são inseridas as informações dos novos usuários.
 * informações
 *
 * @author Evandson
 * @version 1.0
 */

public class TelaUsuario extends javax.swing.JInternalFrame {
    
    Connection conexao = null;
    PreparedStatement pst = null;
    ResultSet rs = null;

    public TelaUsuario() {
        initComponents();
        conexao = ModuloConexao.conector();
    }
    // Método para pesquisar usuários
    private void pesquisar(){
        String sql = "select * from tbusuarios where iduser = ?";
        try {
            pst = conexao.prepareStatement(sql);
            pst.setString(1, txtUsuId.getText());
            rs = pst.executeQuery();
            // este if else procura no BD as informações equivalentes e expõe nas lacunas da TelaUsuario
            if (rs.next()) {
                txtUsuNome.setText(rs.getString(2));
                txtUsuFone.setText(rs.getString(3));
                txtUsuLogin.setText(rs.getString(4));
                txtUsuSenha.setText(rs.getString(5));
                cboUsuPerfil.setSelectedItem(rs.getString(6));
            } else {
                JOptionPane.showMessageDialog(null, "Usuário não cadastrado");
                // abaixo, limpam os campos quando um usuário não é encontrado
                limpar();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e);
        }
    }
    // Método para criar/adicionar usuário
    private void criar(){
        String sql = "insert into tbusuarios(iduser, usuario, fone, login, senha, perfil) values (?, ?, ?, ?, ?, ?)";
        try{
            pst = conexao.prepareStatement(sql);
            pst.setString(1, txtUsuId.getText());
            pst.setString(2, txtUsuNome.getText());
            pst.setString(3, txtUsuFone.getText());
            pst.setString(4, txtUsuLogin.getText());
            pst.setString(5, txtUsuSenha.getText());
            pst.setString(6, cboUsuPerfil.getSelectedItem().toString());
            
    //Validação dos campos obrigatórios
        if ((txtUsuId.getText().isEmpty()) || (txtUsuNome.getText().isEmpty()) || (txtUsuLogin.getText().isEmpty() || (txtUsuSenha.getText().isEmpty()))) {
            JOptionPane.showMessageDialog(null, "Preencha todos os campos obrigatórios (*)"); 
        } else {
            
            
    // A estrutura abaixo é usada para confirmar a inserção dos dados no BD
        int adicionado = pst.executeUpdate();
        if (adicionado > 0){
            JOptionPane.showMessageDialog(null, "Usuário adicionado com sucesso");
            // abaixo, limpa os campos quando um usuário não é encontrado
                limpar();
                
        }   
        }
            
        }catch(Exception e){
            JOptionPane.showMessageDialog(null, "Erro ao adicionar usuário. Usuário não adicionado.");
        }
    }
    
    //Método para editar/alterar usuário
    private void editar(){
        String sql="update tbusuarios set usuario=?, fone=?, login=?, senha=?, perfil=? where iduser=?";
        try {
            pst = conexao.prepareStatement(sql);
            pst.setString(1, txtUsuNome.getText());
            pst.setString(2, txtUsuFone.getText());
            pst.setString(3, txtUsuLogin.getText());
            pst.setString(4, txtUsuSenha.getText());
            pst.setString(5, cboUsuPerfil.getSelectedItem().toString());
            pst.setString(6, txtUsuId.getText());
            
            //Validação dos campos obrigatórios
        if ((txtUsuId.getText().isEmpty()) || (txtUsuNome.getText().isEmpty()) || (txtUsuLogin.getText().isEmpty() || (txtUsuSenha.getText().isEmpty()))) {
            JOptionPane.showMessageDialog(null, "Preencha todos os campos obrigatórios (*)"); 
        } else {
            
            
    // A estrutura abaixo é usada para confirmar a edição/alteração dos dados no BD
        int adicionado = pst.executeUpdate();
        if (adicionado > 0){
            JOptionPane.showMessageDialog(null, "Dados do usuário editado com sucesso");
            // abaixo, limpa os campos quando os dados são editados
                limpar();
        }   
        }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro ao editar usuário.");
        }
    }
    
    // Método para deletar/remover de usuários
    private void deletar(){
        // a estrutura abaixo confirma a remoção do usuário
        int confirma=JOptionPane.showConfirmDialog(null,"Tem certeza que deseja deletar esse usuário", "Atenção", JOptionPane.YES_NO_OPTION);
        if (confirma==JOptionPane.YES_NO_OPTION){
            String sql="delete from tbusuarios where iduser=?";
            try {
                pst = conexao.prepareStatement(sql);
                pst.setString(1, txtUsuId.getText());
                int apagado =  pst.executeUpdate();
                if (apagado > 0){
                    JOptionPane.showMessageDialog(null, "Usuário removido com sucesso");
                }
                // abaixo, limpa os campos quando os dados são deletados
                limpar();
                
            } catch (Exception e) {
            }
        }
    }
    
    public void limpar(){
        txtUsuId.setText(null);
        txtUsuNome.setText(null);
        txtUsuFone.setText(null);
        txtUsuLogin.setText(null);
        txtUsuSenha.setText(null);
        //cboUsuPerfil.setSelectedItem(null); Removido para não atrapalhar a validação
    }
    
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txtUsuId = new javax.swing.JTextField();
        txtUsuNome = new javax.swing.JTextField();
        txtUsuFone = new javax.swing.JTextField();
        txtUsuLogin = new javax.swing.JTextField();
        cboUsuPerfil = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        txtUsuSenha = new javax.swing.JTextField();
        btnCriarUsu = new javax.swing.JLabel();
        btnEditarUsu = new javax.swing.JLabel();
        btnPesqUsu = new javax.swing.JLabel();
        btnDeletarUsu = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();

        setBackground(new java.awt.Color(239, 217, 180));
        setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setTitle("Usuários");
        setPreferredSize(new java.awt.Dimension(872, 677));

        jLabel1.setBackground(new java.awt.Color(0, 0, 0));
        jLabel1.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setText("Id");

        jLabel2.setBackground(new java.awt.Color(0, 0, 0));
        jLabel2.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 24)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 0));
        jLabel2.setText("Nome");

        jLabel3.setBackground(new java.awt.Color(0, 0, 0));
        jLabel3.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 24)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 0));
        jLabel3.setText("Login");

        jLabel4.setBackground(new java.awt.Color(0, 0, 0));
        jLabel4.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 24)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 0, 0));
        jLabel4.setText("Senha");

        jLabel5.setBackground(new java.awt.Color(0, 0, 0));
        jLabel5.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 24)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 0, 0));
        jLabel5.setText("Perfil");

        txtUsuId.setBackground(new java.awt.Color(255, 255, 255));
        txtUsuId.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        txtUsuId.setForeground(new java.awt.Color(0, 0, 0));
        txtUsuId.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        txtUsuId.setPreferredSize(new java.awt.Dimension(15, 30));

        txtUsuNome.setBackground(new java.awt.Color(255, 255, 255));
        txtUsuNome.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        txtUsuNome.setForeground(new java.awt.Color(0, 0, 0));
        txtUsuNome.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        txtUsuNome.setPreferredSize(new java.awt.Dimension(15, 30));

        txtUsuFone.setBackground(new java.awt.Color(255, 255, 255));
        txtUsuFone.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        txtUsuFone.setForeground(new java.awt.Color(0, 0, 0));
        txtUsuFone.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        txtUsuFone.setPreferredSize(new java.awt.Dimension(15, 30));

        txtUsuLogin.setBackground(new java.awt.Color(255, 255, 255));
        txtUsuLogin.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        txtUsuLogin.setForeground(new java.awt.Color(0, 0, 0));
        txtUsuLogin.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        txtUsuLogin.setPreferredSize(new java.awt.Dimension(15, 30));

        cboUsuPerfil.setBackground(new java.awt.Color(255, 255, 255));
        cboUsuPerfil.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        cboUsuPerfil.setForeground(new java.awt.Color(25, 0, 22));
        cboUsuPerfil.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "administrador", "usuário" }));
        cboUsuPerfil.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        cboUsuPerfil.setMinimumSize(new java.awt.Dimension(107, 30));

        jLabel6.setBackground(new java.awt.Color(0, 0, 0));
        jLabel6.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 24)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 0, 0));
        jLabel6.setText("Telefone");

        txtUsuSenha.setBackground(new java.awt.Color(255, 255, 255));
        txtUsuSenha.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        txtUsuSenha.setForeground(new java.awt.Color(0, 0, 0));
        txtUsuSenha.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        txtUsuSenha.setPreferredSize(new java.awt.Dimension(15, 30));

        btnCriarUsu.setIcon(new javax.swing.ImageIcon(getClass().getResource("/br/com/sistemaos/icones/ÍCONE CRIAR.png"))); // NOI18N
        btnCriarUsu.setToolTipText("criar usuário");
        btnCriarUsu.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCriarUsu.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnCriarUsuMouseClicked(evt);
            }
        });

        btnEditarUsu.setIcon(new javax.swing.ImageIcon(getClass().getResource("/br/com/sistemaos/icones/ÍCONE EDITAR.png"))); // NOI18N
        btnEditarUsu.setToolTipText("editar usuário");
        btnEditarUsu.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnEditarUsu.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnEditarUsuMouseClicked(evt);
            }
        });

        btnPesqUsu.setIcon(new javax.swing.ImageIcon(getClass().getResource("/br/com/sistemaos/icones/ÍCONE PESQUISAR.png"))); // NOI18N
        btnPesqUsu.setToolTipText("pesquisar usuário");
        btnPesqUsu.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnPesqUsu.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnPesqUsuMouseClicked(evt);
            }
        });

        btnDeletarUsu.setIcon(new javax.swing.ImageIcon(getClass().getResource("/br/com/sistemaos/icones/ÍCONE DELETAR.png"))); // NOI18N
        btnDeletarUsu.setToolTipText("deletar usuário");
        btnDeletarUsu.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnDeletarUsu.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnDeletarUsuMouseClicked(evt);
            }
        });

        jLabel7.setForeground(new java.awt.Color(255, 0, 0));
        jLabel7.setText("* Campos obrigatórios");

        jLabel8.setFont(new java.awt.Font("Dialog", 0, 18)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 0, 0));
        jLabel8.setText("*");

        jLabel9.setFont(new java.awt.Font("Dialog", 0, 18)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 0, 0));
        jLabel9.setText("*");

        jLabel10.setText("*");

        jLabel11.setFont(new java.awt.Font("Dialog", 0, 18)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 0, 0));
        jLabel11.setText("*");

        jLabel12.setFont(new java.awt.Font("Dialog", 0, 18)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(255, 0, 0));
        jLabel12.setText("*");

        jLabel13.setFont(new java.awt.Font("Dialog", 0, 18)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(255, 0, 0));
        jLabel13.setText("*");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(btnCriarUsu)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnDeletarUsu)
                .addGap(26, 26, 26))
            .addGroup(layout.createSequentialGroup()
                .addGap(58, 58, 58)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(180, 180, 180)
                        .addComponent(btnEditarUsu)
                        .addGap(51, 51, 51)
                        .addComponent(btnPesqUsu))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addGap(18, 18, 18)
                                .addComponent(txtUsuLogin, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel6)
                                .addGap(18, 18, 18)
                                .addComponent(txtUsuFone, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(129, 129, 129)
                                .addComponent(jLabel5))
                            .addGroup(layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel12)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel4)))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(cboUsuPerfil, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(txtUsuSenha, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel13))))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel2)
                            .addComponent(jLabel1))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(txtUsuId, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel8))
                            .addComponent(txtUsuNome, javax.swing.GroupLayout.PREFERRED_SIZE, 593, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel9)
                            .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 17, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(78, 78, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel7)
                .addGap(62, 62, 62))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(59, 59, 59)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1)
                            .addComponent(txtUsuId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(42, 42, 42)
                        .addComponent(jLabel7)
                        .addGap(4, 4, 4)
                        .addComponent(jLabel8)))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(69, 69, 69)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(txtUsuNome, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(72, 72, 72)
                        .addComponent(jLabel9)))
                .addGap(85, 85, 85)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel6)
                            .addComponent(txtUsuFone, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5)
                            .addComponent(cboUsuPerfil, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 81, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3)
                            .addComponent(txtUsuLogin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel4)
                                .addComponent(txtUsuSenha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel13))
                            .addComponent(jLabel12))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 97, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnCriarUsu, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(btnEditarUsu, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(btnDeletarUsu, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(btnPesqUsu))
                        .addGap(81, 81, 81))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel10)
                            .addComponent(jLabel11))
                        .addGap(0, 0, Short.MAX_VALUE))))
        );

        setBounds(0, 0, 872, 677);
    }// </editor-fold>//GEN-END:initComponents

    private void btnPesqUsuMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPesqUsuMouseClicked
        // chamando o método pesquisar
        pesquisar();
    }//GEN-LAST:event_btnPesqUsuMouseClicked

    private void btnCriarUsuMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCriarUsuMouseClicked
        // chamando o método criar
        criar();
    }//GEN-LAST:event_btnCriarUsuMouseClicked

    private void btnEditarUsuMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnEditarUsuMouseClicked
        // chamando o método editar
        editar();
    }//GEN-LAST:event_btnEditarUsuMouseClicked

    private void btnDeletarUsuMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnDeletarUsuMouseClicked
        // chamando o método deletar
        deletar();
    }//GEN-LAST:event_btnDeletarUsuMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel btnCriarUsu;
    private javax.swing.JLabel btnDeletarUsu;
    private javax.swing.JLabel btnEditarUsu;
    private javax.swing.JLabel btnPesqUsu;
    private javax.swing.JComboBox<String> cboUsuPerfil;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JTextField txtUsuFone;
    private javax.swing.JTextField txtUsuId;
    private javax.swing.JTextField txtUsuLogin;
    private javax.swing.JTextField txtUsuNome;
    private javax.swing.JTextField txtUsuSenha;
    // End of variables declaration//GEN-END:variables
}
