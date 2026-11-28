# Sistema-de-locacao-Rota-Segura
**Trabalho de Técnicas de Programação II de DSM na Fatec**

# 🚗 Rota Segura - Sistema de Locação de Veículos

Sistema desktop desenvolvido em **Java** com **Swing** e **JDBC (MySQL)** para gerenciamento de locadora de veículos. A aplicação controla veículos divididos por categoria (`Popular`, `Sedan` e `SUV`), cadastro e consulta de clientes, abertura e encerramento de locações com sincronização de disponibilidade da frota, emissão de relatórios e persistência relacional em banco de dados.

---

## 👨‍💻 Autoria
- **Nome:** João Victor Felix Perfeito da Costa
- **Matrícula / RA:** 1301392611001
- **Instituição / Curso:** DSM / FATEC

---

## 🏗️ Arquitetura e Conceitos Aplicados
O projeto é organizado em camadas para separar interface, regras de negócio, acesso a dados, exceções e filtros de entrada:
- **Pacote `Model`:** Classes de domínio (`Carro`, `Popular`, `Sedan`, `SUV`, `Marca`, `Cliente`, `Locacao`), conexão singleton (`GestorDeConexao`) e camada de persistência genérica e especializada (`DAO<T>`, `DAOCarro`, `DAOCliente`, `DAOLocacao`).
- **Pacote `GUI`:** Interface gráfica em Swing com `TelaPrincipal` (`JDesktopPane`), telas internas (`CadastroCarro`, `ListaCarro`, `CadastroCliente`, `ListaCliente`, `CadastroLocacao`, `ListaLocacao`), `TableModel` customizados e interface `GeradorRelatorio`.
- **Pacote `excecoes`:** Exceções específicas da aplicação, como `ConfigNaoEncontradaExcecao`.
- **Pacote `filtrosDeCampo`:** Filtros de entrada para campos Swing, como `CampoSoNumeros`.
- **Herança e Polimorfismo:** `Carro` define o contrato base e os cálculos padrão, enquanto `Popular`, `Sedan` e `SUV` sobrescrevem comportamento e valores de diária, seguro e manutenção.
- **Persistência Relacional e Transações:** Uso de `PreparedStatement` e controle transacional (`commit` e `rollback`) em `DAOLocacao` para manter a consistência entre locações e o status `ocupado` dos veículos no banco MySQL.

---

## 🗄️ Estrutura do Banco de Dados (MySQL)

Execute o script abaixo no MySQL (via phpMyAdmin do XAMPP ou cliente SQL) para criar o banco e as tabelas:

```sql
CREATE DATABASE IF NOT EXISTS rota_segura;
USE rota_segura;

CREATE TABLE IF NOT EXISTS carro (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tipo VARCHAR(20) NOT NULL DEFAULT 'Popular',
    marca VARCHAR(100) NOT NULL,
    modelo VARCHAR(100) NOT NULL,
    ano INT NOT NULL,
    cor VARCHAR(50),
    ocupado BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS cliente (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    cpf VARCHAR(20) NOT NULL,
    email VARCHAR(120) NOT NULL
);

CREATE TABLE IF NOT EXISTS locacao (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cliente_id INT NOT NULL,
    carro_id INT NOT NULL,
    dias INT NOT NULL,
    valor_total DOUBLE NOT NULL,
    encerrada BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_locacao_cliente FOREIGN KEY (cliente_id) REFERENCES cliente(id),
    CONSTRAINT fk_locacao_carro FOREIGN KEY (carro_id) REFERENCES carro(id)
);

```

---

## ⚙️ Configuração do Ambiente (`configs.txt` e JDBC)

1. **Iniciar o MySQL:** Abra o **XAMPP Control Panel** e inicie o serviço **MySQL**.
2. **Adicionar o Driver JDBC:** No **IntelliJ IDEA**, vá em **File > Project Structure > Modules > Dependencies** e adicione o arquivo `.jar` do `mysql-connector-j`.
3. **Criar o `configs.txt` na raiz do projeto:** O arquivo deve conter exatamente 4 linhas (deixando a 4ª linha vazia caso a senha do `root` no XAMPP seja em branco):

```text
com.mysql.cj.jdbc.Driver
jdbc:mysql://localhost:3306/rota_segura?useSSL=false&serverTimezone=UTC
root

```

---

## 🚀 Como Executar no IntelliJ IDEA

1. **Abrir o Projeto:** Abra o **IntelliJ IDEA**, clique em **File > Open** e selecione a pasta raiz do projeto.
2. **Configurar o SDK:** Verifique o JDK do projeto em **File > Project Structure > Project SDK**.
3. **Executar a Interface Gráfica:** Abra a classe **`GUI.TelaPrincipal`** e execute o método `main`.

---

## 📋 Funcionalidades do Sistema

1. **Gestão de Veículos (`CadastroCarro`, `ListaCarro`, `CarroTableModel`):** Cadastro, edição, exclusão, busca por modelo e listagem de veículos (`Popular`, `Sedan` e `SUV`) com indicação de disponibilidade.
2. **Gestão de Clientes (`CadastroCliente`, `ListaCliente`, `ClienteTableModel`):** Cadastro, edição, exclusão, busca por nome e listagem de clientes.
3. **Locações e Fechamento (`CadastroLocacao`, `ListaLocacao`, `LocacaoTableModel`):** Abertura de locações para veículos disponíveis, cálculo do valor total por categoria e período, marcação do veículo como ocupado, encerramento/devolução liberando o veículo e visualização do relatório de fechamento.

---

*Trabalho para fins acadêmicos*

*Projeto desenvolvido para fins acadêmicos.*
