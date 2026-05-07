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
import java.awt.Color;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JOptionPane;

/**
 * Código responsável por gerar a Tela Login e gerenciar a entrada do usuário, sendo ele Adm ou não.
 * Ele também mostra se o BD está conectado ou não está.
 * informações
 *
 * @author Evandson
 * @version 1.0
 */

public class TelaLogin extends javax.swing.JFrame {
    
   Connection conexao = null;
   PreparedStatement pst = null;
   ResultSet rs = null;
   
   public void logar(){
       String sql = "select * from tbusuarios where login = ? and senha = ?";
       try {
           //os pontos de interrogação acima são substituidos pelos conteúdos das variáveis
           //as linhas abaixo prepara a consulta ao banco em função do que foi digitado nas caisas de texto de login
           pst = conexao.prepareStatement(sql);
           pst.setString(1, txtUsuario.getText());
           String captura = new String(txtSenha.getPassword());
           pst.setString(2, captura);
           //a linha abaixo executa a query (consulta ao BD)
           rs = pst.executeQuery();
           //a linha abaxo se refere a caso exista usuário e senha correspondente
           if (rs.next()){
               // a linha abaixo obtem o conteúdo do campo perfil da tabela tbusuarios
               String perfil = rs.getString(6);
               // a estrutura abaixo faz o tratamento do perfil do usuário
               if (perfil.equals("administrador")){
                    TelaPrincipal principal = new TelaPrincipal();
                    principal.setVisible(true);
                    TelaPrincipal.menuRel.setEnabled(true);
                    TelaPrincipal.menuCadUsu.setEnabled(true);
                    //abaixo, mostra o nome do usuário
                    TelaPrincipal.lblUsuario.setText(rs.getString(2));
                    //abaixo, muda a cor do nome do usuário
                    TelaPrincipal.lblUsuario.setForeground (Color.red);
                    //abaixo, para fechar tela
                    this.dispose();
               } else {
                    TelaPrincipal principal = new TelaPrincipal();
                    principal.setVisible(true);
                    TelaPrincipal.lblUsuario.setText(rs.getString(2));
                    this.dispose();
               }
               //abaixo, para encerrar conexão com BD
               conexao.close();
           }else{
               JOptionPane.showMessageDialog(null, "usuário e/ou senha incorreto");
           }
       } catch (Exception e) {
           JOptionPane.showMessageDialog(null, e);
       }
   }

   public TelaLogin() {
        initComponents();
        conexao = ModuloConexao.conector();
        //linhaS abaixo informam status da conexão
        if (conexao != null) {
            lblStatus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/br/com/sistemaos/icones/ÍCONE BD ONN.png")));
            lblStatus.setText("");
        } else {
            lblStatus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/br/com/sistemaos/icones/ÍCONE BD OFF.png")));
            lblStatus.setText("");
        }
        //Cor de fundo do JFrame
        getContentPane().setBackground(new java.awt.Color(239,217,180));
    }

   @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txtUsuario = new javax.swing.JTextField();
        btnLogin = new javax.swing.JButton();
        txtSenha = new javax.swing.JPasswordField();
        lblStatus = new javax.swing.JLabel();
        lblLogotipo = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Sistema OS - Login");
        setBackground(new java.awt.Color(242, 206, 174));
        setBounds(new java.awt.Rectangle(0, 0, 0, 0));
        setPreferredSize(new java.awt.Dimension(560, 400));
        setResizable(false);

        jLabel1.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        jLabel1.setText("Usuário");

        jLabel2.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        jLabel2.setText("Senha");

        txtUsuario.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        txtUsuario.setToolTipText("seu login aqui");
        txtUsuario.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));
        txtUsuario.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtUsuarioActionPerformed(evt);
            }
        });

        btnLogin.setBackground(new java.awt.Color(253, 115, 0));
        btnLogin.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        btnLogin.setForeground(new java.awt.Color(253, 255, 255));
        btnLogin.setText("Login");
        btnLogin.setBorder(null);
        btnLogin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLoginActionPerformed(evt);
            }
        });

        txtSenha.setFont(new java.awt.Font("Geometr415 Blk BT", 0, 18)); // NOI18N
        txtSenha.setToolTipText("sua senha aqui");
        txtSenha.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(253, 115, 0), 2, true));

        lblStatus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/br/com/sistemaos/icones/ÍCONE BD OFF.png"))); // NOI18N
        lblStatus.setToolTipText("Status de Conexão");

        lblLogotipo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/br/com/sistemaos/icones/MONAHAN LOGOTIPO.png"))); // NOI18N
        lblLogotipo.setToolTipText("Monahan TI");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(59, 59, 59)
                .addComponent(lblLogotipo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 83, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(txtUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 205, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLogin, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtSenha, javax.swing.GroupLayout.PREFERRED_SIZE, 205, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(46, 46, 46))
            .addGroup(layout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addComponent(lblStatus)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(45, 45, 45)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(15, 15, 15)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtSenha, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnLogin, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblLogotipo)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 131, Short.MAX_VALUE)
                        .addComponent(lblStatus)
                        .addGap(14, 14, 14))))
        );

        setSize(new java.awt.Dimension(561, 414));
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void txtUsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtUsuarioActionPerformed
        
    }//GEN-LAST:event_txtUsuarioActionPerformed

    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginActionPerformed
        //ao clicar no botão login na tela inicial, o método 'logar' é chamado
        logar();
    }//GEN-LAST:event_btnLoginActionPerformed

    
    public static void main(String args[]) {
        
        
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new TelaLogin().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLogin;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel lblLogotipo;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JPasswordField txtSenha;
    private javax.swing.JTextField txtUsuario;
    // End of variables declaration//GEN-END:variables
}
