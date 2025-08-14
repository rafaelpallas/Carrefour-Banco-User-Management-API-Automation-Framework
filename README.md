# Carrefour Banco - User Management API Automation Framework

Este projeto apresenta um framework de automação de testes de API desenvolvido em Java, utilizando Rest Assured e JUnit 5, com relatórios gerados via Allure Report. O objetivo é validar as operações CRUD (Create, Read, Update, Delete) de usuários em uma API RESTful, conforme o desafio técnico proposto pelo Carrefour Banco.

## 1. Visão Geral da Solução

O framework foi construído com foco em **Clean Code**, **modularidade** e **escalabilidade**, seguindo as melhores práticas de automação de testes de API. A arquitetura visa a reusabilidade de componentes e a facilidade de manutenção.

### 1.1. Arquitetura e Estrutura do Projeto

A estrutura do projeto Maven é organizada em camadas para separar as responsabilidades, garantindo clareza e manutenibilidade:

*   **`pom.xml`**: Arquivo central do Maven que gerencia as dependências do projeto (bibliotecas como Rest Assured, JUnit 5, Allure) e configura os plugins de build e execução.
*   **`src/test/java/com/qa`**: Contém o código-fonte dos testes automatizados:
    *   **`BaseTest.java`**: Classe base que estabelece as configurações globais do Rest Assured (URI base, filtros de log) e gerencia a autenticação inicial com o token JWT.
    *   **`tests/UserApiTest.java`**: Classe que implementa os cenários de teste para as operações CRUD da API de usuários, utilizando as configurações do `BaseTest`.
    *   **`utils/AuthUtils.java`**: Classe utilitária responsável pela lógica de obtenção e armazenamento do token de autenticação JWT, garantindo que o login seja feito de forma eficiente e única por execução.
*   **`src/test/resources`**: Contém recursos e arquivos de configuração para os testes:
    *   **`config.properties`**: (Atualmente não utilizado diretamente no código deste MVP, mas pode ser estendido para gerenciar URLs de ambiente, credenciais, etc.).
    *   **`features`**: (Pastas vazias para futura implementação de cenários BDD com Cucumber, se o escopo for expandido).

**Principais Tecnologias Utilizadas:**

*   **Java 11 (JDK):** Linguagem de programação.
*   **Apache Maven:** Ferramenta de automação de build e gerenciamento de dependências.
*   **Rest Assured:** Biblioteca robusta para testes de API REST.
*   **JUnit 5:** Framework de testes unitários para Java.
*   **Allure Report:** Ferramenta para geração de relatórios de testes ricos e interativos.
*   **`org.json`:** Biblioteca para manipulação de objetos JSON (necessária para criar payloads e parsear respostas).

### 1.2. Casos de Teste Cobertos (MVP)

O MVP foca nos seguintes cenários da API de Gerenciamento de Usuários, com autenticação via token JWT. Os nomes abaixo correspondem aos exibidos no relatório Allure, detalhando as operações CRUD:

*   **Criar Novo Usuário - Teste Positivo:**
    *   Verifica a criação de um novo usuário com dados válidos e email único.
    *   Valida status code 201 (Created) e captura o ID do usuário para uso em testes subsequentes.
*   **Listar Todos os Usuários - Teste Positivo:**
    *   Verifica a obtenção de uma lista de todos os usuários cadastrados.
    *   Valida status code 200 (OK) e que a lista retornada não está vazia.
*   **Obter Usuário por ID - Teste Positivo:**
    *   Verifica a busca de um usuário específico utilizando o ID obtido na criação.
    *   Valida status code 200 (OK) e que os dados do usuário retornados na resposta correspondem aos dados esperados.
*   **Atualizar Usuário Existente - Teste Positivo:**
    *   Verifica a atualização de informações (nome, email, senha, administrador) de um usuário existente.
    *   Valida status code 200 (OK) para a operação de PUT e, crucialmente, verifica os dados atualizados realizando uma nova requisição GET para o mesmo usuário.
*   **Excluir Usuário Existente - Teste Positivo:**
    *   Verifica a exclusão bem-sucedida de um usuário existente.
    *   Valida status code 200 (OK) para a operação de DELETE e, posteriormente, tenta buscar o usuário deletado esperando um status 400 (Bad Request), conforme o comportamento da API `serverest.dev` para recursos não encontrados após exclusão.

## 2. Configuração do Ambiente e Execução

Para configurar e rodar este projeto, siga os passos abaixo.

### 2.1. Pré-requisitos

Certifique-se de ter as seguintes ferramentas instaladas e configuradas em seu sistema. É altamente recomendado um ambiente "limpo" (recém-instalado ou com poucas configurações) para evitar conflitos:

*   **Java Development Kit (JDK) 11:**
    *   **Verificação:** Abra um terminal e execute `java -version` e `javac -version` (ambos devem exibir "11.x.x").
    *   **Configuração:** A variável de ambiente `JAVA_HOME` deve apontar para a pasta raiz do seu JDK 11 (ex: `C:\Java\jdk-11`). No `Path` do sistema, `%JAVA_HOME%\bin` deve ser a **primeira entrada**.
*   **Apache Maven 3.9.x:**
    *   **Verificação:** No terminal, execute `mvn -v` (deve exibir "Apache Maven 3.9.x").
    *   **Configuração:** A variável de ambiente `M2_HOME` deve apontar para a raiz da sua instalação Maven (ex: `C:\Maven\apache-maven-3.9.11`). No `Path` do sistema, `%M2_HOME%\bin` deve ser a **segunda entrada** (imediatamente após `%JAVA_HOME%\bin`).
*   **Allure Commandline 2.x:**
    *   **Verificação:** No terminal, execute `allure --version` (deve exibir "2.x.x").
    *   **Configuração:** O diretório `bin` da sua instalação Allure (ex: `C:\Allure\allure-2.x.x\bin`) deve estar configurado no seu `Path` do sistema.

### 2.2. Configuração do Projeto

1.  **Obter o Projeto:**
    *   **Clone o repositório Git deste projeto:**
     
        git clone https://github.com/rafaelpallas/Carrefour-Banco-User-Management-API-Automation-Framework.git
        cd Carrefour-Banco-User-Management-API-Automation-Framework
    
    *   *(Nota: Se você tem o projeto localmente, apenas navegue até a pasta raiz no seu terminal, ex: `H:\PROJETO PARA VAGA QA\automacao_api`)*

2.  **Importar no VS Code:**
    *   Abra o VS Code.
    *   Vá em `File` > `Open Folder...` e selecione a pasta raiz do projeto.
    *   O VS Code e as extensões Java/Maven devem detectar o projeto e baixar as dependências automaticamente. Caso contrário, abra a paleta de comandos (`Ctrl + Shift + P`), digite `Maven: Update` e selecione `Maven: Update Project Configuration`.

### 2.3. Execução dos Testes

1.  **Abra um novo terminal no VS Code** (ou seu terminal de preferência).
2.  **Navegue para o diretório raiz do projeto** (ex: `H:\PROJETO PARA VAGA QA\automacao_api`).
3.  **Execute os testes via Maven:**
    
    mvn clean test
   
    Este comando irá limpar o projeto, compilar o código e executar todos os testes. Os resultados brutos do Allure serão gerados na pasta `target/allure-results`.

### 2.4. Geração e Visualização do Relatório Allure

Após a execução dos testes, você pode gerar e visualizar o relatório Allure:

1.  **Gerar o relatório HTML e abrir no navegador:**
    
    mvn allure:report allure:serve
    
    Este comando combinado irá primeiro processar os resultados brutos de `target/allure-results` e gerar o relatório HTML na pasta `target/site/allure-maven-report`, e em seguida, iniciará um servidor web local para abri-lo automaticamente no seu navegador padrão.

    *   **Nota:** Se o comando `mvn allure:report allure:serve` não funcionar como um único comando em seu terminal, execute-os separadamente:
      
        mvn allure:report
        allure serve
        
        (Garanta que `allure serve` é executado na raiz do projeto).

## 3. Considerações Adicionais e Melhorias Futuras

*   **Credenciais da API:** Para a autenticação, o `AuthUtils.java` utiliza as credenciais `fulano@qa.com` e `teste`, que são credenciais de exemplo válidas na API `https://serverest.dev`. Em um ambiente real, estas credenciais seriam gerenciadas de forma mais segura (ex: variáveis de ambiente, HashiCorp Vault, etc.).

*   **Dados de Teste:** Os emails são gerados dinamicamente com `System.currentTimeMillis()` para garantir unicidade, um padrão simples e eficaz para este MVP.

*   **Integração com CI/CD:**
    Este framework está preparado para ser integrado a uma pipeline de Integração Contínua (CI/CD) para automação da execução dos testes e geração de relatórios como artefatos.
    *   **Exemplo de Fluxo em Pipeline:** Em ferramentas como Jenkins, GitLab CI ou GitHub Actions, a configuração da pipeline incluiria etapas como:
        1.  **`Checkout`:** Obter o código-fonte do repositório Git.
        2.  **`Setup Environment`:** Garantir que as versões corretas de Java, Maven e Allure Commandline estejam instaladas e configuradas no agente de build.
        3.  **`Run Tests & Collect Allure Results`:** Executar os testes usando `mvn clean test`. Esta etapa geraria os arquivos de resultados do Allure na pasta `target/allure-results`.
        4.  **`Generate Allure Report`:** Executar `mvn allure:report` para transformar os resultados brutos em um relatório HTML completo na pasta `target/site/allure-maven-report`.
        5.  **`Publish Artifacts`:** Publicar a pasta `target/site/allure-maven-report` como um artefato da build, permitindo que o relatório seja acessado diretamente da interface da ferramenta de CI/CD, oferecendo visibilidade imediata sobre a qualidade da API.

*   **Extensibilidade do Framework:** Este framework pode ser expandido para:
    *   **Aumentar a Cobertura:** Adicionar cenários de teste negativos, de validação de dados inválidos e de casos de borda, visando uma cobertura mais abrangente da API.
    *   **BDD com Cucumber:** Integrar Cucumber (Gherkin) para a escrita de cenários de teste mais legíveis e facilitar a colaboração com stakeholders não-técnicos.
    *   **Relatórios Mais Ricos:** Anexar payloads de requisição/resposta como arquivos nos passos do Allure para uma depuração ainda mais profunda.
    *   **Performance e Segurança:** Implementar testes de performance (ex: com JMeter) ou de segurança (ex: com OWASP ZAP) para uma validação mais abrangente da API.

---

**Desenvolvido por:**
Rafael Pala Nunes
rafael.pallass@gmail.com 
https://www.linkedin.com/in/rafael-palla/