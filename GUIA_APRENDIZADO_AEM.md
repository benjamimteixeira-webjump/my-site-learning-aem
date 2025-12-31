# 📚 Guia Completo de Aprendizado AEM

## Índice
1. [O que é AEM?](#o-que-é-aem)
2. [Conceitos Fundamentais](#conceitos-fundamentais)
3. [Arquitetura do Projeto](#arquitetura-do-projeto)
4. [Componente de Cadastro de Usuário](#componente-de-cadastro-de-usuário)
5. [Código Detalhado](#código-detalhado)
6. [Fluxo Completo da Aplicação](#fluxo-completo-da-aplicação)
7. [Conceitos Avançados](#conceitos-avançados)
8. [Próximos Passos](#próximos-passos)

---

## O que é AEM?

**Adobe Experience Manager (AEM)** é uma plataforma enterprise de gerenciamento de conteúdo (CMS) e experiências digitais. Ele permite que empresas criem, gerenciem e entreguem conteúdo personalizado através de diferentes canais (web, mobile, IoT).

### Por que AEM?

- ✅ **Enterprise-grade**: Escalabilidade e performance para grandes volumes
- ✅ **Gestão de Conteúdo**: Interface visual para autores não-técnicos
- ✅ **Componentização**: Construir UIs através de componentes reutilizáveis
- ✅ **Multi-site**: Gerenciar múltiplos sites de uma única instalação
- ✅ **Integração**: Conecta-se facilmente com outras soluções Adobe e terceiros

---

## Conceitos Fundamentais

### 1. 🌳 JCR (Java Content Repository)

**O que é?** O JCR é o "banco de dados" do AEM. Mas diferente de bancos relacionais (MySQL, PostgreSQL), ele é **hierárquico** como um sistema de arquivos.

```
/content
  /mysite
    /us
      /en
        - jcr:title = "Homepage"
        - jcr:description = "Welcome"
```

**Por que usamos?**
- Armazena tanto conteúdo quanto estrutura
- Versionamento integrado
- Busca poderosa
- Hierarquia natural para sites

**Analogia:** Pense no JCR como uma árvore de diretórios onde cada "pasta" pode ter propriedades e arquivos associados.

---

### 2. 🎯 Apache Sling

**O que é?** Sling é o framework web que mapeia URLs para recursos no JCR.

**Mapeamento de URL:**
```
URL: /content/mysite/en/homepage.html

Sling procura:
1. /content/mysite/en/homepage (recurso no JCR)
2. Encontra o resourceType: mysite/components/page
3. Renderiza usando o script: /apps/mysite/components/page/page.html
```

**Por que é importante?**
- Você não precisa configurar rotas manualmente
- O conteúdo define sua própria URL
- RESTful por natureza

---

### 3. 🔧 OSGi (Open Service Gateway Initiative)

**O que é?** Sistema de módulos e serviços para Java. O AEM roda em OSGi (especificamente Apache Felix).

**Conceitos principais:**
- **Bundle**: Um arquivo JAR com metadados OSGi
- **Service**: Componente Java registrado que pode ser injetado em outros
- **Component**: Classe Java gerenciada pelo OSGi lifecycle

**Benefícios:**
```java
// Injeção de dependência automática
@Reference
private UserApiService userApiService;
// OSGi cuida de encontrar e injetar a implementação
```

**Por que OSGi?**
- Módulos independentes (bundles) podem ser atualizados sem reiniciar
- Injeção de dependência nativa
- Configuração centralizada
- Facilita testes

---

### 4. 🧩 Componentes AEM

**O que são?** Blocos de construção reutilizáveis da UI. Pense em componentes como LEGO: cada peça faz uma coisa, mas juntas constroem algo complexo.

**Estrutura de um componente:**
```
/apps/mysite/components/userregistration/
  ├── .content.xml          (metadados)
  ├── userregistration.html (template HTL)
  ├── _cq_dialog/          (configuração para autores)
  └── clientlibs/          (CSS/JS)
```

---

### 5. 📝 HTL (HTML Template Language)

**O que é?** Linguagem de template do AEM. É HTML com superpoderes!

**Sintaxe:**
```html
<!-- Usar variável -->
<h1>${properties.title}</h1>

<!-- Condicional -->
<p data-sly-test="${properties.description}">
  ${properties.description}
</p>

<!-- Loop -->
<ul data-sly-list="${items}">
  <li>${item.name}</li>
</ul>

<!-- Carregar Java Model -->
<div data-sly-use.model="com.mysite.core.models.MyModel">
  ${model.title}
</div>
```

**Por que HTL e não JSP?**
- Segurança: Escape automático de XSS
- Separação de lógica e apresentação
- Performance
- Mais simples e legível

---

### 6. 🎨 Sling Models

**O que são?** Classes Java que expõem dados para o HTL. São o "controller" do padrão MVC.

**Como funcionam?**
```java
@Model(adaptables = Resource.class)
public class MyModel {
    @ValueMapValue
    private String title; // Pega do JCR
    
    public String getTitle() {
        return title;
    }
}
```

No HTL:
```html
<div data-sly-use.model="com.mysite.core.models.MyModel">
  ${model.title}
</div>
```

**Por que usar?**
- Separa lógica de negócio da apresentação
- Testável (unit tests)
- Type-safe (vs scripts soltos)

---

### 7. 📦 Client Libraries (ClientLibs)

**O que são?** Sistema de gerenciamento de CSS/JS do AEM.

**Recursos:**
- Minificação automática
- Concatenação de arquivos
- Controle de dependências
- Cache inteligente
- Embeds (incluir outras clientlibs)

**Estrutura:**
```
clientlibs/
  ├── .content.xml    (configuração)
  ├── css.txt         (lista de arquivos CSS)
  ├── js.txt          (lista de arquivos JS)
  ├── css/
  └── js/
```

---

## Arquitetura do Projeto

### 📂 Estrutura Maven Multi-módulo

O projeto AEM segue o **arquétipo oficial da Adobe**, dividido em módulos especializados:

```
mysite/
├── pom.xml                    (Reactor POM - orquestra build)
├── core/                      (Java: Servlets, Models, Services)
├── ui.apps/                   (Componentes, Templates, ClientLibs)
├── ui.content/                (Conteúdo exemplo)
├── ui.frontend/               (Frontend Build - Webpack)
├── ui.config/                 (Configurações OSGi)
├── ui.apps.structure/         (Estrutura repositório)
├── all/                       (Pacote final - tudo junto)
├── it.tests/                  (Testes de integração)
└── dispatcher/                (Configuração Apache/Dispatcher)
```

### Por que essa divisão?

| Módulo | Propósito | Deploy |
|--------|-----------|--------|
| **core** | Lógica Java (backend) | Bundle OSGi |
| **ui.apps** | Interface (componentes, HTL) | Pacote de conteúdo |
| **ui.content** | Conteúdo inicial/exemplo | Pacote de conteúdo |
| **ui.config** | Configs ambiente-específicas | Pacote de conteúdo |
| **all** | Combina tudo | Pacote único para deploy |

**Benefício:** Separação clara de responsabilidades, facilitando:
- Desenvolvimento paralelo
- Testes isolados
- Deploy seletivo
- Reuso de código

---

## Componente de Cadastro de Usuário

### 🎯 Objetivo

Criar um componente que permite cadastrar usuários em uma API externa, demonstrando:
- Integração frontend-backend
- Comunicação com APIs externas
- Validação de dados
- Feedback ao usuário
- Configuração por autores

### 🏗️ Arquitetura da Solução

```
┌─────────────────────────────────────────────────────────────┐
│                         FRONTEND                             │
├─────────────────────────────────────────────────────────────┤
│  Componente HTL (userregistration.html)                     │
│    ↓                                                         │
│  Sling Model (UserRegistrationModel.java)                   │
│    - Fornece dados de configuração para o template          │
│                                                              │
│  ClientLib JavaScript (userregistration.js)                 │
│    - Captura submit do form                                 │
│    - Valida campos                                          │
│    - Faz requisição AJAX                                    │
│                                                              │
│  ClientLib CSS (userregistration.css)                       │
│    - Estiliza o formulário                                  │
└─────────────────────────────────────────────────────────────┘
                            ↓ AJAX POST
┌─────────────────────────────────────────────────────────────┐
│                         BACKEND                              │
├─────────────────────────────────────────────────────────────┤
│  Servlet (UserRegistrationServlet.java)                     │
│    - Recebe dados do form                                   │
│    - Valida inputs                                          │
│    - Chama serviço OSGi                                     │
│    ↓                                                         │
│  OSGi Service (UserApiService)                              │
│    - Interface do serviço                                   │
│    ↓                                                         │
│  Service Impl (UserApiServiceImpl.java)                     │
│    - Faz HTTP request para API externa                      │
│    - Configurável via OSGi Config                           │
└─────────────────────────────────────────────────────────────┘
                            ↓ HTTP
┌─────────────────────────────────────────────────────────────┐
│                      API EXTERNA                             │
│                  (Spring Boot REST API)                      │
│                  POST /api/users                             │
└─────────────────────────────────────────────────────────────┘
```

---

## Código Detalhado

### 1️⃣ `.content.xml` - Metadados do Componente

**Localização:** `ui.apps/src/main/content/jcr_root/apps/mysite/components/userregistration/.content.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<jcr:root xmlns:cq="http://www.day.com/jcr/cq/1.0" 
          xmlns:jcr="http://www.jcp.org/jcr/1.0"
    jcr:primaryType="cq:Component"
    jcr:title="Cadastro de Usuário"
    jcr:description="Componente para cadastro de novos usuários com integração à API"
    componentGroup="My Site - Content"/>
```

#### 📖 Explicação:

- **`jcr:primaryType="cq:Component"`**: Diz ao JCR que este nó é um componente AEM
- **`jcr:title`**: Nome exibido no seletor de componentes do editor
- **`jcr:description`**: Descrição que aparece ao passar o mouse
- **`componentGroup`**: Grupo no seletor (agrupa componentes similares)

#### ❓ Por que fizemos isso?

Sem este arquivo, o AEM não reconhece a pasta como um componente válido. É como registrar o componente no sistema.

---

### 2️⃣ Sling Model - Camada de Dados

**Localização:** `core/src/main/java/com/mysite/core/models/UserRegistrationModel.java`

```java
@Model(adaptables = { SlingHttpServletRequest.class, Resource.class }, 
       defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class UserRegistrationModel {
    
    @ValueMapValue
    private String title;
    
    @ValueMapValue
    private Boolean showNameField;
    
    @PostConstruct
    protected void init() {
        if (title == null) {
            title = "Cadastro de Usuário";
        }
        if (showNameField == null) {
            showNameField = true;
        }
    }
    
    public String getTitle() {
        return title;
    }
    
    public Boolean getShowNameField() {
        return showNameField;
    }
}
```

#### 📖 Explicação Linha por Linha:

**`@Model`**
- Marca a classe como Sling Model
- `adaptables`: De onde os dados vêm (Request ou Resource)
- `defaultInjectionStrategy = OPTIONAL`: Não quebra se propriedades não existirem

**`@ValueMapValue`**
- Injeta valores do JCR automaticamente
- O nome da variável (`title`) corresponde ao nome da propriedade no JCR
- Se o autor configurou `./title` no dialog, esse valor é injetado aqui

**`@PostConstruct`**
- Executado após todas as injeções
- Usado para valores padrão e inicialização
- Similar a um construtor, mas executado depois das injeções

**Getters**
- HTL só acessa métodos públicos
- Convenção: `getTitle()` vira `${model.title}` no HTL

#### ❓ Por que fizemos isso?

1. **Separação de responsabilidades**: Lógica Java separada do HTML
2. **Reutilização**: Múltiplos HTLs podem usar o mesmo Model
3. **Testabilidade**: Podemos criar unit tests para o Model
4. **Type-safety**: Validação em tempo de compilação
5. **Valores padrão**: Garante que sempre há valores, mesmo sem configuração

#### 🔄 Fluxo de Dados:

```
Autor configura no Dialog → Salvo no JCR → @ValueMapValue injeta → HTL acessa
```

---

### 3️⃣ Template HTL - Camada de Apresentação

**Localização:** `ui.apps/src/main/content/jcr_root/apps/mysite/components/userregistration/userregistration.html`

```html
<div data-sly-use.model="com.mysite.core.models.UserRegistrationModel" 
     class="user-registration-component"
     data-component="user-registration">

    <div class="user-registration__header">
        <h2>${model.title}</h2>
        <p data-sly-test="${model.description}">
            ${model.description}
        </p>
    </div>

    <form class="user-registration__form" id="userRegistrationForm" 
          data-servlet-url="/bin/mysite/register">
          
        <div data-sly-test="${model.showNameField}" class="user-registration__field">
            <label for="userName">Nome <span class="required">*</span></label>
            <input type="text" id="userName" name="name" required>
        </div>
        
        <!-- Mais campos... -->
        
        <button type="submit">${model.submitButtonText}</button>
    </form>
</div>
```

#### 📖 Explicação dos Atributos HTL:

**`data-sly-use.model`**
```html
data-sly-use.model="com.mysite.core.models.UserRegistrationModel"
```
- Carrega o Sling Model
- Cria variável `model` disponível no template
- Sling adapta automaticamente o recurso atual para o Model

**`data-sly-test`**
```html
<p data-sly-test="${model.description}">
```
- Renderiza o elemento **apenas se a condição for verdadeira**
- Se `description` for null, o `<p>` inteiro não aparece no HTML final
- Útil para conteúdo opcional

**`${model.title}`**
- Expressão HTL
- Chama `model.getTitle()` automaticamente
- **XSS-safe**: Escapa HTML por padrão

**`data-servlet-url`**
```html
data-servlet-url="/bin/mysite/register"
```
- Atributo customizado para o JavaScript
- Indica onde o form será submetido via AJAX

#### ❓ Por que HTL e não JSP?

| Aspecto | JSP | HTL |
|---------|-----|-----|
| Segurança | Manual | Auto-escape XSS |
| Sintaxe | `<% %>` scriptlets | `data-sly-*` atributos |
| Lógica | Qualquer Java | Limitada (boa prática) |
| Legibilidade | Média | Alta |
| Performance | Boa | Melhor |

**HTL força boas práticas**: Lógica complexa fica no Model, não no template.

---

### 4️⃣ Dialog de Autor - Configuração

**Localização:** `ui.apps/.../userregistration/_cq_dialog/.content.xml`

```xml
<jcr:root xmlns:sling="http://sling.apache.org/jcr/sling/1.0"
    jcr:primaryType="nt:unstructured"
    jcr:title="Configurações do Cadastro de Usuário"
    sling:resourceType="cq/gui/components/authoring/dialog">
    
    <content jcr:primaryType="nt:unstructured"
             sling:resourceType="granite/ui/components/coral/foundation/container">
        <items jcr:primaryType="nt:unstructured">
            <tabs sling:resourceType="granite/ui/components/coral/foundation/tabs">
                <items jcr:primaryType="nt:unstructured">
                    
                    <!-- Aba de Textos -->
                    <textSettings jcr:primaryType="nt:unstructured"
                                  jcr:title="Textos">
                        <items jcr:primaryType="nt:unstructured">
                            
                            <!-- Campo Título -->
                            <title jcr:primaryType="nt:unstructured"
                                   sling:resourceType="granite/ui/components/coral/foundation/form/textfield"
                                   fieldLabel="Título"
                                   name="./title"/>
                                   
                        </items>
                    </textSettings>
                    
                </items>
            </tabs>
        </items>
    </content>
</jcr:root>
```

#### 📖 Explicação da Estrutura:

**Granite UI Framework**
- Interface do AEM Author é construída com Granite UI (baseado em Coral UI)
- Cada campo é um componente Granite

**`sling:resourceType`**
- Define qual componente Granite renderizar
- `granite/ui/components/coral/foundation/form/textfield` = campo de texto
- `granite/ui/components/coral/foundation/form/checkbox` = checkbox
- `granite/ui/components/coral/foundation/form/select` = dropdown

**`name="./title"`**
- O prefixo `./` salva no nó atual (relativo)
- Sem `./` salvaria em path absoluto
- Valor salvo em: `[nó do componente]/title`

**Estrutura de Tabs**
```
dialog
  └─ content (container)
      └─ items
          └─ tabs
              └─ items
                  ├─ textSettings (aba)
                  │   └─ items
                  │       └─ title (campo)
                  └─ fieldsSettings (outra aba)
```

#### ❓ Por que Dialog?

**Sem Dialog:** Componente estático, sempre igual

**Com Dialog:** Autores de conteúdo podem:
- Mudar textos sem tocar em código
- Habilitar/desabilitar campos
- Personalizar mensagens
- Reutilizar o mesmo componente de formas diferentes

**Exemplo:**
- Página A: Título "Cadastre-se Agora"
- Página B: Título "Junte-se a Nós"
- Mesmo componente, configuração diferente!

---

### 5️⃣ ClientLib - CSS

**Localização:** `ui.apps/.../clientlibs/.content.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<jcr:root xmlns:cq="http://www.day.com/jcr/cq/1.0"
    jcr:primaryType="cq:ClientLibraryFolder"
    allowProxy="{Boolean}true"
    categories="[mysite.userregistration]"
    embed="[core.wcm.components.commons.datalayer.v1]"/>
```

#### 📖 Explicação:

**`jcr:primaryType="cq:ClientLibraryFolder"`**
- Identifica como ClientLib

**`categories="[mysite.userregistration]"`**
- Nome único da biblioteca
- Usado para incluir em páginas: `<sly data-sly-use.clientlib="${'core/wcm/components/commons/v1/templates/clientlib.html'}" data-sly-call="${clientlib.css @ categories='mysite.userregistration'}"/>`

**`allowProxy="{Boolean}true"`**
- Permite acesso via `/etc.clientlibs/` (público)
- **Importante:** Por padrão `/apps` não é acessível via HTTP

**`embed`**
- Inclui automaticamente outras clientlibs
- Evita incluir manualmente múltiplas vezes

**`css.txt` e `js.txt`**
```
# css.txt
css/userregistration.css

# js.txt
js/userregistration.js
```
- Lista arquivos na ordem de inclusão
- Suporta comentários (#)

#### ❓ Por que ClientLibs e não tags `<link>` diretas?

**Vantagens:**

1. **Minificação automática**: `.css` vira `.min.css` em produção
2. **Concatenação**: Múltiplos arquivos viram 1 (menos requests HTTP)
3. **Versionamento**: Cache-busting automático
4. **Dependências**: Garante ordem de carregamento
5. **Ambiente-específico**: Dev vs Prod configs

**Comparação:**

```html
<!-- Sem ClientLib (ruim) -->
<link rel="stylesheet" href="/apps/mysite/components/.../style.css">
<script src="/apps/mysite/components/.../script.js"></script>

<!-- Com ClientLib (bom) -->
<sly data-sly-call="${clientlib.all @ categories='mysite.userregistration'}"/>
<!-- Resultado: Minificado, concatenado, cached -->
```

---

### 6️⃣ JavaScript - Interatividade

**Localização:** `ui.apps/.../clientlibs/js/userregistration.js`

```javascript
(function () {
    'use strict';

    const COMPONENT_SELECTOR = '[data-component="user-registration"]';

    function init() {
        const components = document.querySelectorAll(COMPONENT_SELECTOR);
        components.forEach(function (component) {
            const form = component.querySelector('.user-registration__form');
            if (form) {
                initializeForm(form, component);
            }
        });
    }

    function initializeForm(form, component) {
        form.addEventListener('submit', function (e) {
            e.preventDefault();
            
            // 1. Validar
            if (!validateForm(form)) {
                return;
            }
            
            // 2. Preparar dados
            const formData = new FormData(form);
            const servletUrl = form.getAttribute('data-servlet-url');
            
            // 3. Obter CSRF token
            fetch('/libs/granite/csrf/token.json')
                .then(response => response.json())
                .then(csrfData => {
                    formData.append(':cq_csrf_token', csrfData.token);
                    
                    // 4. Enviar via AJAX
                    return fetch(servletUrl, {
                        method: 'POST',
                        body: formData,
                        credentials: 'include'
                    });
                })
                .then(response => response.json())
                .then(data => {
                    if (data.success) {
                        showSuccessMessage(component);
                        form.reset();
                    } else {
                        showErrorMessage(component, data.message);
                    }
                })
                .catch(error => {
                    showErrorMessage(component, 'Erro ao processar requisição');
                });
        });
    }

    // Inicializar quando DOM estiver pronto
    if (document.readyState !== 'loading') {
        init();
    } else {
        document.addEventListener('DOMContentLoaded', init);
    }
})();
```

#### 📖 Explicação Detalhada:

**IIFE (Immediately Invoked Function Expression)**
```javascript
(function () {
    // código aqui
})();
```
- Cria escopo privado
- Evita poluir namespace global
- Previne conflitos com outros scripts

**`'use strict'`**
- Ativa modo estrito do JavaScript
- Previne erros comuns (variáveis não declaradas, etc)

**Inicialização Múltipla**
```javascript
const components = document.querySelectorAll(COMPONENT_SELECTOR);
components.forEach(...)
```
- **Por que?** Pode haver múltiplas instâncias do componente na página
- Cada instância precisa de seu próprio listener

**CSRF Token**
```javascript
fetch('/libs/granite/csrf/token.json')
```
- **CSRF** = Cross-Site Request Forgery
- Token previne ataques de sites maliciosos
- AEM requer token em todas as requisições POST

**FormData API**
```javascript
const formData = new FormData(form);
```
- Coleta automaticamente todos os campos do form
- Mantém tipos corretos (file uploads, etc)
- Fácil de enviar via fetch

**Promises e Fetch API**
```javascript
fetch(url)
    .then(response => response.json())
    .then(data => { /* usar data */ })
    .catch(error => { /* tratar erro */ })
```
- Moderna alternativa ao XMLHttpRequest
- Assíncrono e baseado em Promises
- Mais limpo que callbacks

#### ❓ Por que AJAX e não submit normal?

| Submit Normal | AJAX |
|---------------|------|
| Recarrega página | Sem reload |
| Perde estado do form | Mantém estado |
| Flash de tela | Smooth |
| Difícil dar feedback | Fácil (spinners, mensagens) |

---

### 7️⃣ Servlet - Backend Request Handler

**Localização:** `core/src/main/java/com/mysite/core/servlets/UserRegistrationServlet.java`

```java
@Component(service = Servlet.class, property = {
    "sling.servlet.methods=POST",
    "sling.servlet.paths=/bin/mysite/register"
})
public class UserRegistrationServlet extends SlingAllMethodsServlet {
    
    @Reference
    private UserApiService userApiService;
    
    @Override
    protected void doPost(SlingHttpServletRequest request, 
                          SlingHttpServletResponse response) throws IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        try {
            // 1. Obter parâmetros
            String name = request.getParameter("name");
            String email = request.getParameter("email");
            String password = request.getParameter("password");
            String role = request.getParameter("role");
            
            // 2. Validar
            if (isNullOrEmpty(name) || isNullOrEmpty(email)) {
                sendErrorResponse(response, 400, "Campos obrigatórios faltando");
                return;
            }
            
            if (!isValidEmail(email)) {
                sendErrorResponse(response, 400, "Email inválido");
                return;
            }
            
            // 3. Sanitizar (prevenir XSS)
            name = sanitizeInput(name);
            email = sanitizeInput(email);
            
            // 4. Chamar serviço
            JSONObject apiResponse = userApiService.createUser(name, email, password, role);
            
            // 5. Responder
            if (apiResponse != null) {
                JSONObject successResponse = new JSONObject();
                successResponse.put("success", true);
                successResponse.put("message", "Usuário cadastrado!");
                successResponse.put("data", apiResponse);
                
                response.setStatus(201);
                response.getWriter().write(successResponse.toString());
            } else {
                sendErrorResponse(response, 500, "Erro ao criar usuário");
            }
            
        } catch (Exception e) {
            LOG.error("Erro no servlet", e);
            sendErrorResponse(response, 500, "Erro interno");
        }
    }
}
```

#### 📖 Explicação:

**Anotação `@Component`**
```java
@Component(service = Servlet.class, property = {
    "sling.servlet.methods=POST",
    "sling.servlet.paths=/bin/mysite/register"
})
```
- Registra servlet no OSGi
- `service = Servlet.class`: Tipo do serviço
- `methods=POST`: Apenas aceita POST
- `paths=/bin/mysite/register`: URL do servlet

**Injeção de Dependência**
```java
@Reference
private UserApiService userApiService;
```
- OSGi injeta automaticamente a implementação
- Sem `new`, sem factory
- Facilita mocking em testes

**Validação em Camadas**
1. **Campos obrigatórios**: Previne null pointer
2. **Formato**: Email válido, senha mínima
3. **Sanitização**: Remove caracteres perigosos (XSS)
4. **Business logic**: No serviço

**Response JSON**
```java
response.setContentType("application/json");
JSONObject successResponse = new JSONObject();
successResponse.put("success", true);
response.getWriter().write(successResponse.toString());
```
- Frontend espera JSON
- Estrutura padronizada: `{success, message, data}`

#### ❓ Por que Servlet?

**Alternativas:**
1. **Sling Model com POST.jsp**: Mistura view com lógica
2. **Custom OSGi Service**: Não exposto via HTTP
3. **Servlet**: ✅ Perfeito para endpoints HTTP

**Quando usar Servlet:**
- Processar forms
- APIs RESTful
- Uploads de arquivos
- Qualquer request HTTP customizado

---

### 8️⃣ OSGi Service - Lógica de Negócio

**Interface:**
```java
public interface UserApiService {
    JSONObject createUser(String name, String email, String password, String role);
    JSONObject getUserById(Long userId);
    JSONArray getAllUsers();
}
```

**Implementação:**
```java
@Component(service = UserApiService.class, immediate = true)
@Designate(ocd = UserApiServiceImpl.Config.class)
public class UserApiServiceImpl implements UserApiService {
    
    @ObjectClassDefinition(name = "User API Service Configuration")
    public @interface Config {
        @AttributeDefinition(name = "API Base URL")
        String api_base_url() default "http://localhost:8080";
        
        @AttributeDefinition(name = "Connection Timeout")
        int connection_timeout() default 5000;
    }
    
    private String apiBaseUrl;
    private int connectionTimeout;
    
    @Activate
    @Modified
    protected void activate(Config config) {
        this.apiBaseUrl = config.api_base_url();
        this.connectionTimeout = config.connection_timeout();
    }
    
    @Override
    public JSONObject createUser(String name, String email, 
                                  String password, String role) {
        String endpoint = apiBaseUrl + "/api/users";
        
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(endpoint);
            
            JSONObject requestBody = new JSONObject();
            requestBody.put("name", name);
            requestBody.put("email", email);
            requestBody.put("password", password);
            requestBody.put("role", role);
            
            StringEntity entity = new StringEntity(requestBody.toString(), "UTF-8");
            entity.setContentType("application/json");
            httpPost.setEntity(entity);
            
            HttpResponse response = httpClient.execute(httpPost);
            int statusCode = response.getStatusLine().getStatusCode();
            String responseBody = EntityUtils.toString(response.getEntity());
            
            if (statusCode == 201) {
                return new JSONObject(responseBody);
            } else {
                LOG.error("API error: Status {}, Body: {}", statusCode, responseBody);
                return null;
            }
        } catch (IOException e) {
            LOG.error("Connection error", e);
            return null;
        }
    }
}
```

#### 📖 Explicação:

**Interface vs Implementação**
- **Interface**: Contrato (o quê)
- **Implementação**: Código real (como)
- **Benefício**: Múltiplas implementações (mock, produção, test)

**Configuração OSGi**
```java
@ObjectClassDefinition(name = "User API Service Configuration")
public @interface Config {
    @AttributeDefinition(name = "API Base URL")
    String api_base_url() default "http://localhost:8080";
}
```
- Cria interface de configuração no Felix Console
- Autor pode mudar URL sem redeploy
- Valores padrão definidos

**`@Activate` e `@Modified`**
```java
@Activate
@Modified
protected void activate(Config config) {
    this.apiBaseUrl = config.api_base_url();
}
```
- `@Activate`: Chamado quando serviço inicia
- `@Modified`: Chamado quando config muda
- **Benefit**: Hot-reload de configurações

**Apache HttpClient**
```java
try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
    HttpPost httpPost = new HttpPost(endpoint);
    // ...
}
```
- Try-with-resources fecha conexão automaticamente
- HttpPost para enviar dados
- HttpGet para buscar dados

**Error Handling**
```java
if (statusCode == 201) {
    return new JSONObject(responseBody);
} else {
    LOG.error("API error: Status {}", statusCode);
    return null;
}
```
- HTTP 201 = Created (sucesso)
- Outros códigos = erro
- Retorna null em caso de falha (servlet trata)

#### ❓ Por que criar um Service separado?

**Vantagens:**

1. **Reutilização**: Múltiplos servlets podem usar
2. **Testabilidade**: Unit test sem HTTP
3. **Manutenção**: Lógica centralizada
4. **Separação**: Servlet = HTTP, Service = negócio
5. **Configuração**: Cada ambiente sua URL

**Exemplo de reuso:**
```java
// Servlet 1: Criar usuário
@Reference private UserApiService userApiService;
userApiService.createUser(...);

// Servlet 2: Listar usuários
@Reference private UserApiService userApiService;
userApiService.getAllUsers();

// Scheduled Job: Sincronizar
@Reference private UserApiService userApiService;
userApiService.getAllUsers();
```

---

## Fluxo Completo da Aplicação

### 🔄 Fluxo de Criação de Usuário (End-to-End)

```
┌─────────────────────────────────────────────────────────────────┐
│ FASE 1: CONFIGURAÇÃO (Autor de Conteúdo)                        │
└─────────────────────────────────────────────────────────────────┘

1. Autor arrasta componente "Cadastro de Usuário" para a página
2. Clica no componente → Abre Dialog
3. Configura:
   - Título: "Junte-se a Nós"
   - Descrição: "Crie sua conta em segundos"
   - Mensagem de sucesso: "Bem-vindo!"
4. Salva
   └─→ Valores salvos no JCR:
       /content/mysite/en/register/jcr:content/root/container/userregistration
           ├─ title = "Junte-se a Nós"
           ├─ description = "Crie sua conta em segundos"
           └─ successMessage = "Bem-vindo!"

┌─────────────────────────────────────────────────────────────────┐
│ FASE 2: RENDERIZAÇÃO (Visitante acessa página)                  │
└─────────────────────────────────────────────────────────────────┘

5. Visitante acessa: http://localhost:4502/content/mysite/en/register.html

6. Sling processa request:
   a) Encontra recurso: /content/mysite/en/register
   b) Vê que tem componente userregistration
   c) Carrega: /apps/mysite/components/userregistration/userregistration.html

7. HTL processa template:
   <div data-sly-use.model="com.mysite.core.models.UserRegistrationModel">
   
   a) Sling cria instância de UserRegistrationModel
   b) @ValueMapValue injeta valores do JCR:
      - title = "Junte-se a Nós" (do JCR)
      - description = "Crie sua conta em segundos"
   c) @PostConstruct init() roda
   d) HTL acessa via ${model.title}

8. HTML renderizado é enviado ao browser:
   <div class="user-registration-component">
       <h2>Junte-se a Nós</h2>
       <p>Crie sua conta em segundos</p>
       <form id="userRegistrationForm">...</form>
   </div>

9. ClientLib é incluída:
   <link rel="stylesheet" href="/etc.clientlibs/mysite/clientlibs/userregistration.min.css">
   <script src="/etc.clientlibs/mysite/clientlibs/userregistration.min.js"></script>

10. JavaScript executa:
    - DOMContentLoaded event
    - init() encontra componentes
    - Adiciona listener ao form

┌─────────────────────────────────────────────────────────────────┐
│ FASE 3: INTERAÇÃO (Visitante preenche form)                     │
└─────────────────────────────────────────────────────────────────┘

11. Visitante preenche:
    - Nome: "João Silva"
    - Email: "joao@example.com"
    - Senha: "senha123"
    - Role: "USER"

12. Visitante clica "Cadastrar"

13. JavaScript captura submit:
    - e.preventDefault() (impede submit normal)
    - validateForm(form) valida campos
    - Cria FormData com os valores

14. JavaScript busca CSRF token:
    fetch('/libs/granite/csrf/token.json')
    ← { "token": "abc123xyz..." }

15. JavaScript envia AJAX POST:
    fetch('/bin/mysite/register', {
        method: 'POST',
        body: formData (com CSRF token),
        credentials: 'include'
    })

┌─────────────────────────────────────────────────────────────────┐
│ FASE 4: BACKEND (Servlet processa)                              │
└─────────────────────────────────────────────────────────────────┘

16. Sling roteia POST /bin/mysite/register
    → UserRegistrationServlet.doPost()

17. Servlet extrai parâmetros:
    String name = request.getParameter("name");     // "João Silva"
    String email = request.getParameter("email");   // "joao@example.com"
    String password = request.getParameter("password");
    String role = request.getParameter("role");     // "USER"

18. Servlet valida:
    - isNullOrEmpty() ✓ Todos preenchidos
    - isValidEmail() ✓ Email válido
    - sanitizeInput() ✓ Remove caracteres perigosos

19. Servlet chama serviço OSGi:
    JSONObject apiResponse = userApiService.createUser(name, email, password, role);

┌─────────────────────────────────────────────────────────────────┐
│ FASE 5: INTEGRAÇÃO (Service chama API externa)                  │
└─────────────────────────────────────────────────────────────────┘

20. UserApiServiceImpl.createUser() executa:
    a) Lê configuração OSGi:
       apiBaseUrl = "http://localhost:8080" (do Felix Console)
       
    b) Monta endpoint:
       String endpoint = "http://localhost:8080/api/users"
       
    c) Cria JSON:
       {
           "name": "João Silva",
           "email": "joao@example.com",
           "password": "senha123",
           "role": "USER"
       }
       
    d) Envia HTTP POST:
       HttpPost httpPost = new HttpPost(endpoint);
       httpPost.setEntity(new StringEntity(jsonBody));
       HttpResponse response = httpClient.execute(httpPost);

21. API externa (Spring Boot) processa:
    - Valida dados
    - Salva no banco (PostgreSQL/MySQL)
    - Retorna 201 Created:
      {
          "id": 42,
          "name": "João Silva",
          "email": "joao@example.com",
          "role": "USER",
          "createdAt": "2025-12-31T10:30:00"
      }

22. UserApiServiceImpl recebe response:
    int statusCode = response.getStatusLine().getStatusCode();  // 201
    String responseBody = EntityUtils.toString(response.getEntity());
    
    if (statusCode == 201) {
        return new JSONObject(responseBody);  // Sucesso!
    }

┌─────────────────────────────────────────────────────────────────┐
│ FASE 6: RESPOSTA (Servlet responde ao AJAX)                     │
└─────────────────────────────────────────────────────────────────┘

23. Servlet recebe JSONObject do service:
    if (apiResponse != null) {
        JSONObject successResponse = new JSONObject();
        successResponse.put("success", true);
        successResponse.put("message", "Usuário cadastrado com sucesso!");
        successResponse.put("data", apiResponse);
        
        response.setStatus(201);
        response.getWriter().write(successResponse.toString());
    }

24. Response enviada ao browser:
    HTTP/1.1 201 Created
    Content-Type: application/json
    
    {
        "success": true,
        "message": "Usuário cadastrado com sucesso!",
        "data": {
            "id": 42,
            "name": "João Silva",
            "email": "joao@example.com",
            "role": "USER"
        }
    }

┌─────────────────────────────────────────────────────────────────┐
│ FASE 7: FEEDBACK (JavaScript atualiza UI)                       │
└─────────────────────────────────────────────────────────────────┘

25. JavaScript recebe resposta no .then():
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            showSuccessMessage(component);
            form.reset();
        }
    })

26. showSuccessMessage() executa:
    - Esconde loading spinner
    - Mostra mensagem verde: "Bem-vindo!" (do Sling Model)
    - Limpa form
    - Focus no primeiro campo

27. Visitante vê feedback visual instantâneo!
```

### 📊 Diagrama de Sequência Simplificado

```
Visitante    Browser JS    AEM Servlet    OSGi Service    API Externa
    |            |              |               |              |
    |--Submit--->|              |               |              |
    |            |--POST------->|               |              |
    |            |              |--createUser-->|              |
    |            |              |               |--HTTP POST-->|
    |            |              |               |<--201 OK-----|
    |            |              |<--JSONObject--|              |
    |            |<--200 OK-----|               |              |
    |<--Success--|              |               |              |
```

---

## Conceitos Avançados

### 🔐 Segurança

#### 1. CSRF Protection
```javascript
// Obrigatório em todas as requisições POST
fetch('/libs/granite/csrf/token.json')
    .then(res => res.json())
    .then(csrf => {
        formData.append(':cq_csrf_token', csrf.token);
    });
```
**Por quê?** Previne que sites maliciosos enviem requests em nome do usuário.

#### 2. XSS Prevention
```java
// Sanitizar inputs
name = sanitizeInput(name);
```
```html
<!-- HTL escapa automaticamente -->
<p>${user.input}</p>  <!-- <script> vira &lt;script&gt; -->
```

#### 3. Validação em Múltiplas Camadas
1. **Cliente (JS)**: UX rápido, mas pode ser bypassado
2. **Servidor (Servlet)**: Obrigatório, seguro
3. **API Externa**: Última linha de defesa

#### 4. Permissões OSGi
```java
// Limitar acesso ao servlet
@Component(service = Servlet.class, property = {
    "sling.servlet.paths=/bin/mysite/register",
    "sling.auth.requirements=-/bin/mysite/register"  // Público
    // Ou: "+/bin/mysite/register"  // Requer login
})
```

---

### 🎨 Componentização e Reuso

#### Herança de Componentes
```xml
<!-- Componente filho herda do pai -->
<jcr:root xmlns:sling="http://sling.apache.org/jcr/sling/1.0"
    jcr:primaryType="cq:Component"
    sling:resourceSuperType="mysite/components/userregistration"/>
```

**Benefícios:**
- Componente filho sobrescreve apenas o necessário
- Mudanças no pai afetam filhos
- DRY (Don't Repeat Yourself)

#### Core Components
```xml
<!-- Reutilizar componentes oficiais da Adobe -->
<jcr:root
    sling:resourceSuperType="core/wcm/components/button/v1/button"/>
```

**Por quê?**
- Testados extensivamente
- Atualizados pela Adobe
- Acessibilidade (WCAG)
- Performance otimizada

---

### 🧪 Testes

#### Unit Test - Sling Model
```java
@ExtendWith(AemContextExtension.class)
class UserRegistrationModelTest {
    
    private final AemContext context = new AemContext();
    
    @Test
    void testDefaultTitle() {
        context.build()
            .resource("/content/test",
                "sling:resourceType", "mysite/components/userregistration")
            .commit();
        
        UserRegistrationModel model = context.resourceResolver()
            .getResource("/content/test")
            .adaptTo(UserRegistrationModel.class);
        
        assertEquals("Cadastro de Usuário", model.getTitle());
    }
}
```

#### Integration Test - Servlet
```java
@Test
void testServletPost() {
    MockSlingHttpServletRequest request = new MockSlingHttpServletRequest(context);
    request.setMethod("POST");
    request.addRequestParameter("name", "Test User");
    request.addRequestParameter("email", "test@example.com");
    
    MockSlingHttpServletResponse response = new MockSlingHttpServletResponse();
    
    servlet.doPost(request, response);
    
    assertEquals(201, response.getStatus());
    assertTrue(response.getOutputAsString().contains("success"));
}
```

---

### 📦 Deploy e Ambientes

#### Estrutura de Ambientes
```
DEV (localhost:4502)
  ↓ build + deploy
QA (qa.mysite.com)
  ↓ testes automatizados
STAGE (stage.mysite.com)
  ↓ aprovação
PROD (www.mysite.com)
```

#### Build e Deploy
```bash
# Build completo
mvn clean install

# Deploy no AEM local
mvn clean install -PautoInstallPackage

# Deploy apenas bundle core
cd core
mvn clean install -PautoInstallBundle

# Deploy apenas ui.apps
cd ui.apps
mvn clean install -PautoInstallPackage
```

#### Configurações por Ambiente
```
ui.config/
  src/main/content/jcr_root/apps/mysite/osgiconfig/
    ├── config/              (padrão)
    ├── config.dev/          (dev)
    ├── config.stage/        (stage)
    └── config.prod/         (produção)
```

---

### 🔍 Debugging e Troubleshooting

#### 1. Logs
```java
// No código
private static final Logger LOG = LoggerFactory.getLogger(MyClass.class);
LOG.info("Mensagem: {}", variavel);
LOG.error("Erro", exception);
```

```bash
# Ver logs em tempo real
tail -f crx-quickstart/logs/error.log
```

#### 2. Felix Console
```
http://localhost:4502/system/console/configMgr
```
- Ver bundles instalados
- Configurar serviços OSGi
- Ver logs
- Status de componentes

#### 3. CRXDE Lite
```
http://localhost:4502/crx/de
```
- Explorar JCR
- Ver propriedades dos nós
- Testar queries
- Editar conteúdo

#### 4. Query Debugger
```
http://localhost:4502/libs/cq/search/content/querydebug.html
```
- Testar queries JCR SQL2
- Ver performance
- Analisar índices

---

## Próximos Passos

### 📚 Aprendizado Adicional

#### 1. Core Concepts (Aprofundar)
- [ ] Sling Resource Resolution
- [ ] JCR Node Types customizados
- [ ] Workflows do AEM
- [ ] Experience Fragments
- [ ] Content Fragments

#### 2. Componentes Avançados
- [ ] Componente com AJAX Lazy Load
- [ ] Componente com Drag & Drop
- [ ] Componente com Web Components
- [ ] Integração com React/Angular

#### 3. Backend Avançado
- [ ] Scheduled Jobs (Sling Scheduler)
- [ ] Event Listeners
- [ ] Replication Agents customizados
- [ ] Custom Indexes (Oak)

#### 4. Integrações
- [ ] Adobe Target (personalização)
- [ ] Adobe Analytics
- [ ] APIs externas (GraphQL)
- [ ] Headless CMS (Content Services)

### 🛠️ Exercícios Práticos

#### Exercício 1: Adicionar Campo
Adicione um campo "telefone" ao formulário:
1. Atualizar Sling Model
2. Atualizar Dialog
3. Atualizar HTL
4. Atualizar JavaScript
5. Atualizar Servlet
6. Atualizar Service

#### Exercício 2: Lista de Usuários
Crie um componente que lista usuários cadastrados:
1. Novo componente `userlist`
2. Sling Model que chama `getAllUsers()`
3. HTL com loop
4. Paginação

#### Exercício 3: Editar Usuário
Permitir edição de usuários:
1. Adicionar método `updateUser()` no Service
2. Novo servlet PUT
3. JavaScript para popular form
4. Modo "criar" vs "editar"

#### Exercício 4: Autenticação
Adicionar login:
1. Componente de login
2. Servlet de autenticação
3. Guardar sessão
4. Mostrar/esconder baseado em auth

---

## 🎓 Recursos de Estudo

### Documentação Oficial
- **Adobe Experience Manager**: https://experienceleague.adobe.com/docs/experience-manager-cloud-service.html
- **HTL Spec**: https://github.com/adobe/htl-spec
- **Sling Documentation**: https://sling.apache.org/documentation.html
- **Core Components**: https://www.aemcomponents.dev/

### Tutoriais
- **AEM Guides WKND Tutorial**: Projeto completo step-by-step
- **Adobe Experience League**: Cursos gratuitos
- **AEM Community**: https://experienceleaguecommunities.adobe.com/

### Ferramentas
- **AEM Developer Tools (Chrome Extension)**
- **AEM CRXDE Lite**
- **AEM Package Manager**
- **Repo Tool** (linha de comando)

---

## 🎯 Resumo: O Que Aprendemos

### Arquitetura AEM
✅ JCR como repositório hierárquico
✅ Sling para mapeamento URL → Recurso
✅ OSGi para modularidade e serviços

### Componentização
✅ Estrutura de componentes (.content.xml, HTL, dialog)
✅ Sling Models para dados
✅ ClientLibs para CSS/JS
✅ Reutilização e herança

### Backend
✅ Servlets para endpoints HTTP
✅ OSGi Services para lógica de negócio
✅ Configuração via Felix Console
✅ Integração com APIs externas

### Frontend
✅ HTL para templates seguros
✅ JavaScript vanilla (AJAX, Fetch API)
✅ Validação e feedback ao usuário
✅ CSRF protection

### Boas Práticas
✅ Separação de responsabilidades
✅ Validação em múltiplas camadas
✅ Sanitização de inputs
✅ Logging apropriado
✅ Configuração externa
✅ Error handling robusto

---

## 🎊 Parabéns!

Você criou uma aplicação AEM completa que demonstra:
- **Frontend**: Componente com UI interativa
- **Backend**: Servlet e serviço OSGi
- **Integração**: Comunicação com API externa
- **Configuração**: Dialog para autores
- **Segurança**: CSRF, XSS, validações

Esta é uma base sólida para construir aplicações enterprise com AEM!

---

## 📞 Próximos Desafios

1. **Performance**: Adicione cache aos requests da API
2. **Testes**: Escreva unit tests completos
3. **Acessibilidade**: Melhore ARIA labels e keyboard navigation
4. **i18n**: Adicione suporte a múltiplos idiomas
5. **Monitoramento**: Integre com ferramentas de APM

**Continue explorando e construindo! 🚀**

---

*Este guia foi criado para auxiliar no aprendizado prático de AEM através do projeto de cadastro de usuários desenvolvido.*
