# MOGGER BASE MVC

Sistema MOGGER BASE desenvolvido em Java com Spring Boot, Spring MVC, Thymeleaf, Spring Security, JPA e banco H2.

O projeto possui gerenciamento de alunos, educadores físicos, nutricionistas, psicólogos, fisioterapeutas, responsáveis legais e instituições parceiras. Também inclui a jornada inicial do aluno: questionário adaptativo, geração de propostas inteligentes e validação obrigatória por um profissional da área correspondente.

As propostas automáticas são apenas um apoio à decisão. Elas permanecem bloqueadas para o aluno até serem analisadas e aprovadas por um profissional habilitado.

## Tecnologias usadas

- Java 17
- Spring Boot 3.5.9
- Spring MVC
- Thymeleaf
- Spring Data JPA
- Spring Security
- H2 Database
- Bootstrap 5
- jQuery Mask
- Maven

O projeto não usa Lombok. Os atributos, construtores, getters e setters estão escritos de forma tradicional para deixar o código mais fácil de estudar.

## Estrutura MVC

```text
src/main/java/br/com/moggerbase
├── config       -> carga inicial para teste
├── controller   -> recebe as requisições das telas
├── model        -> representa os dados do sistema
├── repository   -> realiza o acesso ao banco de dados
└── service      -> contém as regras e operações do cadastro

src/main/resources
├── static/css   -> estilo das telas
└── templates    -> páginas Thymeleaf (View)
```

O projeto `escolaMVCSR` foi usado como referência para os formulários, listagem, rotas e páginas com Thymeleaf. A estrutura foi completada com as classes Java que não estavam no ZIP de referência.

## Como executar no IntelliJ IDEA

1. Abra o IntelliJ IDEA.
2. Clique em **Open** e selecione a pasta `mogger-base-mvc`.
3. Aguarde o Maven baixar as dependências.
4. Confirme que o projeto está usando o **JDK 17**.
5. Execute a classe `MoggerBaseApplication`.
6. Acesse `http://localhost:8080` no navegador.

## Acesso inicial

Os cadastros são protegidos e somente o perfil **Administrador** pode acessá-los.

| Perfil de demonstração | E-mail | Senha |
| --- | --- | --- |
| Administrador | `admin@moggerbase.com.br` | `Mogger@123` |
| Aluno | `aluno@moggerbase.com.br` | `Aluno@123` |
| Educador físico | `educador@moggerbase.com.br` | `Profissional@123` |

Troque a senha depois do primeiro acesso pelo cadastro do usuário administrador. Para não manter a credencial padrão em outro ambiente, defina `MOGGER_ADMIN_EMAIL` e `MOGGER_ADMIN_SENHA` antes de iniciar a aplicação.

O aluno acessa **Minha jornada** para responder ao questionário e acompanhar os planos. O profissional acessa **Área profissional** para analisar somente os planos de sua especialidade. Para vincular uma conta a um aluno ou profissional, o e-mail do usuário deve ser igual ao e-mail do respectivo cadastro.

Também é possível executar pelo terminal:

```bash
mvn spring-boot:run
```

## Rotas de gerenciamento de usuários

| Ação | Método | Rota |
| --- | --- | --- |
| Listar usuários | GET | `/usuario/listar` |
| Abrir cadastro | GET | `/usuario/form-inserir` |
| Abrir alteração | GET | `/usuario/form-alterar/{id}` |
| Salvar cadastro ou alteração | POST | `/usuario/salvar` |
| Excluir usuário | POST | `/usuario/excluir/{id}` |

## Áreas disponíveis

| Cadastro | Rota da listagem |
| --- | --- |
| Alunos | `/aluno/listar` |
| Educadores físicos | `/personal/listar` |
| Nutricionistas | `/nutricionista/listar` |
| Psicólogos | `/psicologo/listar` |
| Fisioterapeutas | `/fisioterapeuta/listar` |
| Responsáveis legais | `/responsavel/listar` |
| Instituições parceiras | `/parceiro/listar` |

O menu com todos os cadastros pode ser acessado em `http://localhost:8080/cadastros`.

## Questionário e propostas inteligentes

O questionário do aluno reúne informações sobre:

- rotina, nível de atividade, local, equipamentos e objetivos de treino;
- sono, hidratação, refeições, preferências e restrições alimentares;
- deficiências, reabilitação, condições clínicas, medicamentos e limitações;
- estresse, interesse em apoio psicológico e recursos de acessibilidade;
- consentimento para o tratamento das informações fornecidas.

Ao finalizar, o sistema prepara três propostas iniciais: atividade física, alimentação e apoio psicológico. Casos com deficiência, reabilitação, condição clínica relevante ou idade igual ou superior a 60 anos recebem prioridade na fila profissional. Quando necessário, a proposta de atividade física é encaminhada à fisioterapia.

Nesta versão, a inteligência funciona localmente, com regras transparentes baseadas nas respostas do questionário. Não é necessário configurar uma chave externa. A estrutura permite conectar futuramente um provedor de inteligência artificial sem alterar o fluxo de validação profissional.

## Gerenciamento profissional

Cada profissional visualiza apenas a fila correspondente à sua especialidade e pode:

- consultar o questionário e a justificativa da prioridade;
- revisar e ajustar o conteúdo proposto;
- aprovar, rejeitar ou solicitar mais informações;
- registrar uma observação técnica;
- consultar a situação e a versão do plano.

O sistema confirma que o cadastro profissional está ativo, registra nome, e-mail, conselho profissional, decisão e data no histórico de validação. O administrador pode acompanhar todas as filas, mas não aprova planos no lugar do especialista.

Somente o conteúdo aprovado fica disponível ao aluno. Propostas pendentes, rejeitadas ou aguardando informações não são apresentadas como plano final.

## Validação dos formulários

Todos os formulários possuem limites de caracteres no HTML e no Java. CPF, CNPJ e telefones recebem máscaras enquanto o usuário digita. E-mails, datas, registros profissionais e sigla do estado também são conferidos antes de salvar.

O sistema não salva textos ou números maiores que os limites definidos. Também impede a repetição de e-mail e dos documentos principais dentro de cada cadastro.

## Banco de dados

O H2 cria um banco local na pasta `data` quando o sistema é executado. Assim, os cadastros continuam salvos depois que o programa é fechado.

Console do banco: `http://localhost:8080/h2-console`

- JDBC URL: `jdbc:h2:file:./data/moggerbase`
- Usuário: `sa`
- Senha: deixe em branco

## Testes automatizados

Os testes verificam:

1. entrada e saída segura da plataforma e restrição do painel ao administrador;
2. cadastro, consulta, alteração e exclusão de usuários;
3. cadastro, consulta, alteração e exclusão de fisioterapeutas;
4. exigência de responsável legal para menores de idade;
5. proteção contra a exclusão de um responsável ligado a um aluno;
6. gravação do questionário e geração das três propostas inteligentes;
7. priorização dos casos que exigem maior atenção;
8. separação da fila por especialidade profissional;
9. aprovação com identificação profissional e histórico de auditoria;
10. bloqueio do conteúdo enquanto não houver validação;
11. proteção da área profissional contra perfis sem autorização.

Para executar:

```bash
mvn test
```

## Próximas etapas sugeridas

1. envio seguro de laudos e exames pelo aluno;
2. integração com um provedor externo de inteligência artificial;
3. acompanhamento de metas, medidas e evolução;
4. notificações sobre solicitações e planos aprovados;
5. reforço de consentimento, retenção e anonimização de dados para produção.

Esta versão é um protótipo educacional e não substitui avaliação, diagnóstico, prescrição ou acompanhamento realizados por profissionais habilitados.
