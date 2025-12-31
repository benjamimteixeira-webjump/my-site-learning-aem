# Melhores Práticas de Segurança - AEM

## ✅ Implementadas

### 1. **Não Logar Informações Sensíveis**
- ❌ **NUNCA** logue senhas, tokens, ou dados pessoais sensíveis
- ✅ Log apenas informações necessárias para debug (email, role, IDs)
```java
// ERRADO
LOG.info("Password: {}", password);

// CORRETO
LOG.info("Requisição de cadastro recebida - email: {}, role: {}", email, role);
```

### 2. **Sanitização de Input (XSS Protection)**
- ✅ Sanitizar todos os inputs do usuário
- ✅ Remover/escapar tags HTML e caracteres especiais
- ✅ Previne ataques XSS (Cross-Site Scripting)

### 3. **Validação de Email**
- ✅ Validar formato de email com regex
- ✅ Previne inputs inválidos no banco de dados

### 4. **CSRF Token**
- ✅ Token CSRF implementado no JavaScript
- ✅ Protege contra ataques Cross-Site Request Forgery

### 5. **Validação de Dados**
- ✅ Validação de tamanho mínimo/máximo
- ✅ Validação de roles permitidas
- ✅ Campos obrigatórios verificados

---

## 📋 Recomendações Adicionais

### 6. **Usar Service User ao invés de Admin**
**Por que?** Usar usuário `admin` é uma má prática de segurança.

**Como implementar:**
1. Criar um Service User específico para o componente
2. Dar apenas as permissões necessárias (princípio do menor privilégio)
3. Configurar no OSGi

```xml
<!-- Em ui.config/src/main/content/jcr_root/apps/mysite-serviceusers.xml -->
<serviceusers>
    <user name="mysite-registration-service">
        <permissions>
            <permission path="/content/mysite" actions="read"/>
        </permissions>
    </user>
</serviceusers>
```

```java
// No servlet, adicionar:
@Property(name = "sling.serviceuser.mapping", value = {
    "mysite.core:registration-service=mysite-registration-service"
})
```

### 7. **Rate Limiting**
Prevenir ataques de força bruta e spam.

**Opções:**
- Implementar contador de tentativas por IP
- Usar AEM Dispatcher para rate limiting
- Implementar CAPTCHA após X tentativas

```java
// Exemplo simples com cache em memória:
private static final Map<String, AttemptCounter> attemptCache = new ConcurrentHashMap<>();

private boolean isRateLimited(String ipAddress) {
    AttemptCounter counter = attemptCache.get(ipAddress);
    if (counter != null && counter.getAttempts() > 5) {
        return true; // bloqueado
    }
    return false;
}
```

### 8. **HTTPS Only**
- ✅ Sempre usar HTTPS em produção
- ✅ Configurar Dispatcher para redirecionar HTTP → HTTPS
- ✅ Usar HSTS (HTTP Strict Transport Security)

### 9. **Validação Server-Side**
- ✅ **NUNCA** confie apenas em validação client-side
- ✅ Sempre validar no servidor (já implementado)
- ✅ Client-side é apenas UX, não segurança

### 10. **Tratamento de Erros Genérico**
- ✅ Não exponha detalhes internos nas mensagens de erro
- ✅ Use mensagens genéricas para o usuário
- ✅ Log detalhado apenas server-side

```java
// ERRADO - expõe informação
catch (SQLException e) {
    return "Database error: " + e.getMessage();
}

// CORRETO
catch (Exception e) {
    LOG.error("Erro ao cadastrar usuário", e);
    return "Erro ao processar sua solicitação";
}
```

### 11. **Configuração de CORS**
Restringir origens permitidas para chamadas AJAX.

```xml
<!-- Em ui.config OSGi config -->
<cors.alloworigin>https://seudominio.com</cors.alloworigin>
<cors.allowedmethods>POST</cors.allowedmethods>
```

### 12. **Password Hashing**
Se você armazenar senhas no AEM (não recomendado), use:
- BCrypt
- PBKDF2
- Argon2

**Melhor prática:** Delegar autenticação para sistemas especializados (já está usando Spring Boot API ✅)

### 13. **Audit Logging**
Manter log de auditoria de operações importantes:
```java
LOG.info("User registration successful - email: {}, timestamp: {}, ip: {}", 
    email, System.currentTimeMillis(), request.getRemoteAddr());
```

### 14. **Input Length Limits**
Prevenir ataques de DoS com inputs muito grandes:
```java
if (name.length() > 100 || email.length() > 255) {
    sendErrorResponse(response, 400, "Input muito grande");
    return;
}
```

### 15. **Content Security Policy (CSP)**
Configure headers CSP no Dispatcher:
```
Content-Security-Policy: default-src 'self'; script-src 'self' 'unsafe-inline'
```

---

## 🔒 Checklist de Segurança

- [x] Inputs sanitizados (XSS)
- [x] Validação de email
- [x] CSRF token implementado
- [x] Não loga informações sensíveis
- [x] Validação server-side
- [x] Mensagens de erro genéricas
- [ ] Service User configurado (recomendado)
- [ ] Rate limiting implementado
- [ ] HTTPS configurado em produção
- [ ] CORS configurado
- [ ] Audit logging implementado
- [ ] Content Security Policy configurado

---

## 📚 Recursos

- [OWASP Top 10](https://owasp.org/www-project-top-ten/)
- [AEM Security Checklist](https://experienceleague.adobe.com/docs/experience-manager-65/administering/security/security-checklist.html)
- [Sling Service User Mapping](https://sling.apache.org/documentation/the-sling-engine/service-authentication.html)

---

## 🚨 Vulnerabilidades Comuns a Evitar

1. **SQL Injection** - Use PreparedStatements (Spring Boot já faz ✅)
2. **XSS** - Sanitize inputs (implementado ✅)
3. **CSRF** - Use tokens (implementado ✅)
4. **Sensitive Data Exposure** - Não logue senhas (corrigido ✅)
5. **Broken Authentication** - Use frameworks confiáveis (Spring Boot ✅)
6. **Security Misconfiguration** - Revise configurações OSGi
7. **Insufficient Logging** - Log operações importantes
8. **Insecure Direct Object References** - Valide permissões de acesso
