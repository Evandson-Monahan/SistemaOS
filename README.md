# 🚀 Sistema OS - Controle e Gerenciamento de Ordem de Serviço e Clientes

Este é um sistema desktop para gerenciamento de Ordens de Serviço (OS) e controle de clientes, desenvolvido com foco na automação/inovação de processos e integridade de dados.
Ele foi criado seguindo as orientações do Professor José de Assis, através de suas aulas no Youtube: https://youtu.be/rB66EC0VXTA?si=ZeYmdKcg6StNe51k

## 📋 Sobre o Projeto
O sistema foi desenvolvido para substituir um fluxo de trabalho arcaico em uma empresa de comunicação visual. Anteriormente, o controle de OS e cadastros era realizado manualmente em blocos de notas de papel, o que gerava perda de informações e dificuldade na consulta de históricos.

### 💡 Motivação e Gratidão
Criei este projeto como forma de gratidão ao meu antigo chefe. Durante o período em que trabalhei com ele, tive o privilégio de receber apoio para estudar durante o horário de serviço. Com a ajuda de Deus e esse incentivo, concluí meu **Curso Técnico em Desenvolvimento de Sistemas**. Este software é o resultado prático desse ciclo e o pontapé inicial para a minha graduação na área, a qual estou há 2 meses de terminar.

## 🛠️ Tecnologias Utilizadas
- **Linguagem:** Java (Java SE)
- **Interface Gráfica:** Java Swing (Componentes customizados e responsividade interna)
- **Banco de Dados:** MySQL (Servidor Local)
- **Persistência de Dados:** JDBC (Java Database Connectivity)
- **Relatórios:** JasperReports / Jaspersoft Studio (Integração para geração de PDFs)
- **Driver:** MySQL Connector/J
- **Bibliotecas Adicionais:** `rs2xml` (para preenchimento dinâmico de tabelas)

## 🖥️ Telas do Sistema
- **Tela de Login:** Acesso restrito com ícones de status de conexão com o banco de dados.
<img width="545" height="408" alt="TelaLogin" src="https://github.com/user-attachments/assets/6f04aa40-7e71-40eb-89b7-6482cf23b5e6" />

- **Tela Principal:** Dashboard com acesso aos menus e exibição de usuário logado e data.
<img width="1276" height="739" alt="TelaPrincipal" src="https://github.com/user-attachments/assets/ce05ffdc-0e15-425f-8a38-d4530aed7b40" />

- **CRUD de Usuários:** Gerenciamento de operadores do sistema (Admin/User).
  <img width="1277" height="740" alt="TelaCadastroUsuário" src="https://github.com/user-attachments/assets/924c81a7-1f4e-4c41-9a6f-131406852030" />

- **CRUD de Clientes:** Cadastro completo com busca dinâmica em tempo real.
  <img width="1277" height="739" alt="TelaCadastroCliente" src="https://github.com/user-attachments/assets/a65b10db-a0e0-40f9-90b0-afeebf3bee77" />

- **CRUD de Ordem de Serviço:** Emissão de orçamentos e vendas, vinculados ao cliente por ID.
  <img width="1275" height="738" alt="TelaCadastroOS" src="https://github.com/user-attachments/assets/85900851-13fb-4025-8169-7f2982f70bdd" />

- **Relatórios Analíticos:** Relatório geral de Clientes e de Serviços Prestados.
  <img width="1275" height="741" alt="TelaPrincipal-Rel Serviços" src="https://github.com/user-attachments/assets/f72f4672-fa3c-479c-b8ba-9cc4fcf90df2" />
  <img width="1276" height="739" alt="TelaPrincipal-Rel Clientes" src="https://github.com/user-attachments/assets/929e9a49-3f08-4ff5-aa6e-d26c09ab580c" />

- **Impressão de OS:** Gerador de documento formatado para entrega ao cliente via JasperViewer.
  <img width="1275" height="738" alt="TelaCadastroOSImpressão" src="https://github.com/user-attachments/assets/9902ad91-25af-4d06-8c7f-fb62d2e942ef" />

---
*Desenvolvido por [Evandson Monahan]*
