package com.mysite.core.servlets;

import com.mysite.core.services.UserApiService;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.json.JSONObject;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Servlet;
import java.io.IOException;

/**
 * Servlet para processar o cadastro de usuários
 * 
 * CONCEITO SLING SERVLET:
 * - Sling é o framework web do AEM que mapeia URLs para recursos/servlets
 * - @Component com service=Servlet.class registra este servlet
 * - Servlets podem ser mapeados por:
 * 1. resourceTypes: Para processar tipos específicos de recursos
 * 2. paths: Para URLs fixas
 * 3. selectors/extensions: Para variações de uma mesma URL
 * 
 * MAPEAMENTO:
 * Este servlet responde em: /bin/mysite/register
 * - /bin: Prefixo padrão para servlets públicos
 * - methods=POST: Só aceita requisições POST
 */
@Component(service = Servlet.class, property = {
        "sling.servlet.methods=POST",
        "sling.servlet.paths=/bin/mysite/register"
})
public class UserRegistrationServlet extends SlingAllMethodsServlet {

    private static final Logger LOG = LoggerFactory.getLogger(UserRegistrationServlet.class);

    /**
     * @Reference: Injeção de dependência OSGi
     *             O serviço UserApiService será automaticamente injetado
     *             Isso demonstra o poder do OSGi: serviços desacoplados e
     *             reutilizáveis
     */
    @Reference
    private UserApiService userApiService;

    /**
     * Processa requisições POST
     * 
     * FLUXO:
     * 1. Recebe dados do formulário
     * 2. Valida os dados
     * 3. Chama o serviço OSGi para enviar para a API
     * 4. Retorna resposta JSON
     */
    @Override
    protected void doPost(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws IOException {

        LOG.info("===== INÍCIO - Processando requisição de cadastro de usuário =====");

        // Configurar response como JSON
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            // Obter parâmetros do request
            String name = request.getParameter("name");
            String email = request.getParameter("email");
            String password = request.getParameter("password");
            String role = request.getParameter("role");

            LOG.info("Requisição de cadastro recebida - email: {}, role: {}", email, role);

            // Sanitizar inputs (prevenir XSS e injection attacks)
            name = sanitizeInput(name);
            email = sanitizeInput(email);

            // Validar campos obrigatórios
            if (isNullOrEmpty(name) || isNullOrEmpty(email) ||
                    isNullOrEmpty(password) || isNullOrEmpty(role)) {

                LOG.warn("Campos obrigatórios não preenchidos");
                sendErrorResponse(response, 400, "Todos os campos são obrigatórios");
                return;
            }

            // Validar formato de email
            if (!isValidEmail(email)) {
                LOG.warn("Email inválido fornecido");
                sendErrorResponse(response, 400, "Email inválido");
                return;
            }

            // Sanitizar inputs (prevenir XSS)
            name = sanitizeInput(name);
            email = sanitizeInput(email);

            // Validar formato de email
            if (!isValidEmail(email)) {
                LOG.warn("Email inválido fornecido: {}", email);
                sendErrorResponse(response, 400, "Email inválido");
                return;
            }

            // Validar tamanho do nome
            if (name.length() < 3 || name.length() > 100) {
                sendErrorResponse(response, 400, "Nome deve ter entre 3 e 100 caracteres");
                return;
            }

            // Validar tamanho da senha
            if (password.length() < 6) {
                sendErrorResponse(response, 400, "Senha deve ter no mínimo 6 caracteres");
                return;
            }

            // Validar role
            if (!isValidRole(role)) {
                sendErrorResponse(response, 400, "Role inválida. Use: ADMIN, USER ou MANAGER");
                return;
            }

            // Validar formato de email (básico)
            if (!isValidEmail(email)) {
                sendErrorResponse(response, 400, "Email inválido");
                return;
            }

            LOG.info("Criando usuário: {} com email: {}", name, email);

            // Chamar serviço para criar usuário na API
            JSONObject apiResponse = userApiService.createUser(name, email, password, role);

            if (apiResponse != null) {
                // Sucesso
                LOG.info("Usuário criado com sucesso: {}", apiResponse.toString());

                JSONObject successResponse = new JSONObject();
                successResponse.put("success", true);
                successResponse.put("message", "Usuário cadastrado com sucesso!");
                successResponse.put("data", apiResponse);

                response.setStatus(201);
                response.getWriter().write(successResponse.toString());
            } else {
                // Erro na API
                LOG.error("Falha ao criar usuário na API");
                sendErrorResponse(response, 500, "Erro ao cadastrar usuário. Tente novamente.");
            }

        } catch (Exception e) {
            LOG.error("Erro inesperado ao processar cadastro", e);
            sendErrorResponse(response, 500, "Erro interno do servidor");
        }
    }

    /**
     * Envia resposta de erro padronizada
     */
    private void sendErrorResponse(SlingHttpServletResponse response, int statusCode, String message)
            throws IOException {
        JSONObject errorResponse = new JSONObject();
        errorResponse.put("success", false);
        errorResponse.put("message", message);

        response.setStatus(statusCode);
        response.getWriter().write(errorResponse.toString());
    }

    /**
     * Valida se string é nula ou vazia
     */
    private boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * Sanitiza input removendo caracteres potencialmente perigosos
     * Previne XSS e injection attacks
     */
    private String sanitizeInput(String input) {
        if (input == null) {
            return null;
        }
        // Remove tags HTML e caracteres especiais perigosos
        return input.replaceAll("<", "&lt;")
                .replaceAll(">", "&gt;")
                .replaceAll("&", "&amp;")
                .replaceAll("\"", "&quot;")
                .replaceAll("'", "&#x27;")
                .replaceAll("/", "&#x2F;")
                .trim();
    }

    /**
     * Valida formato de email usando regex
     */
    private boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        // Regex básico para validação de email
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }

    /**
     * Valida se a role é válida
     */
    private boolean isValidRole(String role) {
        return "ADMIN".equals(role) || "USER".equals(role) || "MANAGER".equals(role);
    }
}
