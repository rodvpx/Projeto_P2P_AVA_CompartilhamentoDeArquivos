# Projeto P2P - AVA (Ambiente Virtual de Aprendizagem)

Este projeto implementa um sistema distribuído Peer-to-Peer (P2P) para fins educacionais, permitindo chat em grupo e compartilhamento descentralizado de arquivos (materiais de aula).

## 📂 Estrutura

O pacote do projeto é `arquiteturap2p`.

## 🚀 Como Compilar e Rodar

Como você já está dentro da pasta do pacote no terminal:
`D:\Dev\IdeaProjects\Projeto P2P - AVA Compartilhamento de Arquivos\src\arquiteturap2p>`

Siga exatamente estes passos para evitar erros de "Classe não encontrada":

### 1\. Compilar

Estando dentro da pasta `arquiteturap2p`, compile todos os arquivos:

```powershell
javac *.java
```

### 2\. Rodar (Importante\!)

Para rodar, você **precisa voltar um nível** (para a pasta `src`), pois o Java precisa enxergar o pacote `arquiteturap2p` inteiro.

1.  Volte para a pasta `src`:

    ```powershell
    cd ..
    ```

    *(Agora você deve estar em `...\src>`)*

2.  Inicie o primeiro Peer (Ex: Professor):

    ```powershell
    java arquiteturap2p.Peer 5000 Professor
    ```

3.  Abra um **segundo terminal**, navegue até a pasta `src` novamente e inicie o segundo Peer (Ex: Aluno):

    ```powershell
    java arquiteturap2p.Peer 6000 Aluno
    ```

-----

## 🧪 Roteiro de Teste (Passo a Passo)

Para simular o ambiente de aula, siga este roteiro nos dois terminais abertos:

### Passo 1: Conectar

No terminal do **Aluno (6000)**, conecte-se ao Professor:

```text
c localhost 5000
```

*Digite uma mensagem de teste para ver se o chat funciona.*

### Passo 2: Preparar Arquivo (Simulação)

Crie um arquivo de teste manualmente na pasta onde você executou o comando (na pasta `src`):

1.  Crie um arquivo chamado `aula1.txt`.
2.  Escreva "Conteúdo da prova" dentro dele e salve.

### Passo 3: Ofertar Material (Professor)

No terminal do **Professor (5000)**, avise que o arquivo existe:

```text
/ofertar aula1.txt
```

*(Você verá a confirmação e o Aluno receberá o aviso no chat)*

### Passo 4: Baixar Material (Aluno)

No terminal do **Aluno (6000)**, use o comando para baixar. O sistema pedirá a porta do chat do professor (5000).

```text
/baixar localhost aula1.txt
```

Quando o sistema perguntar `Informe a porta de CHAT do peer`, digite:

```text
5000
```

### ✅ Resultado Esperado

No terminal do Aluno aparecerá:
`>> Download CONCLUÍDO: baixado_aula1.txt`

Verifique a pasta `src`, o arquivo `baixado_aula1.txt` deve estar lá.

-----

## 📋 Lista de Comandos

| Comando | Descrição | Exemplo |
| :--- | :--- | :--- |
| `c <host> <porta>` | Conecta a outro peer (chat) | `c localhost 5000` |
| `/ofertar <arquivo>` | Disponibiliza um arquivo para a rede | `/ofertar lista.pdf` |
| `/baixar <host> <arquivo>` | Baixa um arquivo de um peer | `/baixar localhost lista.pdf` |
| `e` | Sair e fechar conexões | `e` |