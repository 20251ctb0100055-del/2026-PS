# BiblioTech

Sistema de empréstimo de livros para a biblioteca do campus.

## 1. O projeto

Hoje, a Dona Marli controla os empréstimos na ponta do lápis, o que gera atrasos e perda de controle do acervo. Do outro lado, alunos como o Pedro precisam ir até o balcão só para saber se um livro está na estante. O BiblioTech resolve isso automatizando o cadastro de livros, leitores e empréstimos, permitindo que qualquer pessoa consulte a disponibilidade do acervo em segundos, direto de onde estiver.

## 2. Histórias de usuário

| # | História de usuário |
|---|---|
| HU01 | Como leitor, quero consultar a disponibilidade de um livro, para saber se posso pegá-lo emprestado sem ir até o balcão. |
| HU02 | Como leitor, quero devolver um livro, para não ficar com pendência na biblioteca. |
| HU03 | Como bibliotecária, quero registrar um empréstimo, para saber quem está com cada exemplar. |
| HU04 | Como bibliotecária, quero cadastrar um livro novo, para que ele possa ser encontrado no sistema. |
| HU05 | Como bibliotecária, quero ver os empréstimos atrasados, para cobrar a devolução. |
| HU06 | Como leitor, quero reservar um livro que está emprestado, para garantir que serei o próximo a retirá-lo assim que voltar. |

## 3. Requisitos

### Requisitos funcionais

| # | Requisito funcional | Veio da |
|---|---|---|
| RF01 | O sistema deve permitir que a bibliotecária cadastre um livro no acervo. | HU04 |
| RF02 | O sistema deve permitir que a bibliotecária cadastre um leitor. | regra de acesso: só quem tem cadastro leva livro |
| RF03 | O sistema deve permitir que o leitor consulte a disponibilidade de um livro. | HU01 |
| RF04 | O sistema deve permitir que a bibliotecária registre a devolução de um livro. | HU02 |
| RF05 | O sistema deve permitir que a bibliotecária registre o empréstimo de um livro. | HU03 |
| RF06 | O sistema deve permitir que o leitor reserve um livro que esteja emprestado. | HU06 |

### Requisitos não funcionais

| # | Requisito não funcional |
|---|---|
| RNF01 | A consulta de disponibilidade deve responder em menos de 3 segundos. |
| RNF02 | Somente usuários identificados como bibliotecários podem alterar o acervo. |

## 4. Diagramas (feitos em APS)

### Casos de uso

![Diagrama de casos de uso do BiblioTech](docs/casos-de-uso.svg)

### Classes

![Diagrama de classes do BiblioTech](docs/classes.svg)
## 5. O que o codigo devolveu ao diagrama (Aula 37)

- Livro ganhou o atributo disponivel: boolean, porque estaDisponivel() precisa guardar o estado.
- Leitor ganhou livrosEmMaos: int, porque podePegarEmprestado() compara com o limite.

## 6. Como executar

No Codespace, dntro da pasta 'bibliotech':

'''
javac *.java
java TesteRequisitos
java TelaBiblioteca
'''

'TesteRequisitos'' confere os requisitos no terminal. 'TelaBiblioteca' abre a janla na area de trabalho do Codespace (porta 6080)


## 7. Requisitos e verificacoes

| # | Onde esta no codigo | Como verifico |
|---|---|---|
| RF01 | `Biblioteca.cadastrarLivro()` | TesteRequisitos: 1 verificacao RF01 |
| RF02 | `Biblioteca.cadastrarLeitor()` | TesteRequisitos: 1 verificacao RF02 |
| RF03 | `Biblioteca.buscarLivro()` e `Livro.estaDisponivel()`; area do acervo na janela | TesteRequisitos: 2 verificacoes RF03 |
| RF04 | `Biblioteca.devolver()`, que chama `Emprestimo.registrarDevolucao()`; botao Devolver | TesteRequisitos: 3 verificacoes RF04 |
| RF05 | `Biblioteca.emprestar()`, que chama `Emprestimo.realizarEmprestimo()`; botao Emprestar | TesteRequisitos: 5 verificacoes RF05 |
| RF06 | (o seu RF: onde esta, ou "ainda nao implementado") | (a verificacao, ou "sem verificacao") |

## 8. O que o BiblioTech ainda nao faz

- HU05: ver os emprestimos atrasados. O emprestimo ainda nao tem prazo.
- RNF02: qualquer pessoa que abre a janela pode emprestar e devolver; nao ha login de bibliotecario.
- Cadastrar livro e leitor pela janela: hoje o cadastro esta no `main` de `TelaBiblioteca`.
- Guardar os dados: ao fechar o programa, os emprestimos se perdem.

## Persistência de Dados com MariaDB

- **Banco de dados utilizado:** MariaDB / MySQL.
- **Classe Conexao:** Responsável por gerenciar a conexão JDBC com o banco `bibliotech` usando variáveis de ambiente.
- **Classe LivroDAO:** Responsável pelas operações CRUD na tabela `livros` usando `PreparedStatement`.
- **Métodos Implementados:**
  - `adicionarLivro()`: Insere um novo registro no banco.
  - `atualizarLivro()`: Atualiza dados de um livro existente através do seu ID.
  - `excluirLivro()`: Remove um livro do banco através do seu ID.

### Configuração de Variáveis de Ambiente
Antes de rodar a aplicação, defina no terminal:
```bash

## Leitores (Aula 48)

O cadastro de leitores passou a morar no banco. O caminho de um leitor, da tabela ate a janela:

| Camada | Arquivo | O que faz |
|---|---|---|
| tabela | `banco.sql` (tabela `leitores`) | guarda nome, matricula (sem repeticao) e limite de emprestimos |
| classe | `Leitor.java` | o leitor em Java, agora com o `id` que o banco deu |
| DAO | `LeitorDAO.java` | cadastra, busca por matricula, lista e exclui |
| regras | `ValidadorLeitor.java` | nome e matricula obrigatorios, limite de 1 a 5 |
| janela | `TelaLeitores.java` | formulario de cadastro, tabela dos leitores e botao para excluir selecionado com confirmacao |
| teste | `TesteLeitores.java` | 10 verificacoes do RF02 e do validador contra o banco |

Para conferir:
sudo mariadb < banco.sql
javac -cp ".:lib/" .java
java -cp ".:lib/" TesteLeitores
java -cp ".:lib/" TelaLeitores

O que ainda falta: registrar emprestimo e devolucao no banco (hoje eles so existem na memoria, na `TelaBiblioteca`) e os relatorios.


## Empréstimos e Devoluções (Aula 49)

O empréstimo e a devolução deixaram a memória e passaram a morar no banco de dados:

| Camada | Arquivo | O que faz |
|---|---|---|
| tabela | `banco.sql` (tabela `emprestimos`) | liga `livros` e `leitores` via `FOREIGN KEY` e guarda retirada, prazo (7 dias) e devolução (`NULL` enquanto em aberto) |
| modelo | `Emprestimo.java` | representa o empréstimo na memória e também o registro vindo do banco com `id` e `prazo` |
| regra | `EmprestimoInvalidoException.java` | sinaliza quando uma das 4 regras de empréstimo é violada |
| DAO | `EmprestimoDAO.java` | valida as 4 regras, grava o empréstimo, registra a devolução e consulta com `JOIN` |
| janela | `TelaEmprestimos.java` | balcão de empréstimos e devoluções com filtro de registros em aberto |
| teste | `TesteEmprestimos.java` | 12 verificações das regras, chaves estrangeiras, `JOIN`, prazo e devolução |

Para conferir:
sudo mariadb < banco.sql
javac -cp ".:lib/" .java
java -cp ".:lib/" TesteEmprestimos
java -cp ".:lib/" TelaEmprestimos

export DB_USER=bibliotech
export DB_PASSWORD=SUA_SENHA_FORTE