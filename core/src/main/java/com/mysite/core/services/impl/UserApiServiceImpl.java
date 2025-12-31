package com.mysite.core.services.impl;

import com.mysite.core.services.UserApiService;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Implementação do serviço de integração com API de Usuários
 * 
 * CONCEITO OSGi SERVICE:
 * - @Component: Registra esta classe como um serviço OSGi
 * - service: Define qual interface este serviço implementa
 * - immediate: Inicia o serviço imediatamente (não lazy)
 * 
 * CONFIGURAÇÃO OSGi:
 * - @Designate: Liga o serviço a uma configuração
 * - @ObjectClassDefinition: Define a estrutura da configuração
 * - Configurações podem ser alteradas via Felix Console
 * (/system/console/configMgr)
 */
@Component(service = UserApiService.class, immediate = true)
@Designate(ocd = UserApiServiceImpl.Config.class)
public class UserApiServiceImpl implements UserApiService {

    private static final Logger LOG = LoggerFactory.getLogger(UserApiServiceImpl.class);

    /**
     * Interface de configuração OSGi
     * Permite configurar o serviço via Felix Console
     */
    @ObjectClassDefinition(name = "User API Service Configuration", description = "Configuração para integração com API de Usuários")
    public @interface Config {

        @AttributeDefinition(name = "API Base URL", description = "URL base da API de usuários (ex: http://localhost:8080)")
        String api_base_url() default "http://localhost:8080";

        @AttributeDefinition(name = "Connection Timeout", description = "Timeout de conexão em milissegundos")
        int connection_timeout() default 5000;

        @AttributeDefinition(name = "Enable Logging", description = "Habilitar logs detalhados")
        boolean enable_logging() default true;
    }

    private String apiBaseUrl;
    private int connectionTimeout;
    private boolean enableLogging;

    /**
     * @Activate: Chamado quando o serviço é ativado
     * @Modified: Chamado quando a configuração é modificada
     *            Permite recarregar configurações sem reiniciar o bundle
     */
    @Activate
    @Modified
    protected void activate(Config config) {
        this.apiBaseUrl = config.api_base_url();
        this.connectionTimeout = config.connection_timeout();
        this.enableLogging = config.enable_logging();

        if (enableLogging) {
            LOG.info("UserApiService ativado com URL: {}", apiBaseUrl);
        }
    }

    @Override
    public JSONObject createUser(String name, String email, String password, String role) {
        String endpoint = apiBaseUrl + "/api/users";

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(endpoint);

            // Criar JSON do request
            JSONObject requestBody = new JSONObject();
            requestBody.put("name", name);
            requestBody.put("email", email);
            requestBody.put("password", password);
            requestBody.put("role", role);

            // Configurar request com charset explícito
            StringEntity entity = new StringEntity(requestBody.toString(), "UTF-8");
            entity.setContentType("application/json; charset=UTF-8");
            httpPost.setEntity(entity);
            httpPost.setHeader("Content-Type", "application/json; charset=UTF-8");
            httpPost.setHeader("Accept", "application/json");

            if (enableLogging) {
                LOG.info("Enviando requisição POST para: {}", endpoint);
                LOG.info("Request body: {}", requestBody.toString());
            }

            // Executar request
            HttpResponse response = httpClient.execute(httpPost);
            int statusCode = response.getStatusLine().getStatusCode();
            String responseBody = EntityUtils.toString(response.getEntity(), "UTF-8");

            if (enableLogging) {
                LOG.info("Status Code: {}", statusCode);
                LOG.info("Response body: {}", responseBody);
            }

            // Processar resposta
            if (statusCode == 201) {
                LOG.info("Usuário criado com sucesso na API");
                return new JSONObject(responseBody);
            } else {
                LOG.error("Erro ao criar usuário. Status: {}, Response: {}", statusCode, responseBody);
                return null;
            }

        } catch (IOException e) {
            LOG.error("Erro ao comunicar com API de usuários: {}", e.getMessage(), e);
            return null;
        } catch (Exception e) {
            LOG.error("Erro inesperado ao criar usuário: {}", e.getMessage(), e);
            return null;
        }
    }

    @Override
    public JSONObject getUserById(Long userId) {
        String endpoint = apiBaseUrl + "/api/users/" + userId;

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet httpGet = new HttpGet(endpoint);
            httpGet.setHeader("Accept", "application/json");

            if (enableLogging) {
                LOG.info("Buscando usuário: {}", endpoint);
            }

            HttpResponse response = httpClient.execute(httpGet);
            int statusCode = response.getStatusLine().getStatusCode();
            String responseBody = EntityUtils.toString(response.getEntity());

            if (statusCode == 200) {
                return new JSONObject(responseBody);
            } else if (statusCode == 404) {
                LOG.warn("Usuário não encontrado: {}", userId);
                return null;
            } else {
                LOG.error("Erro ao buscar usuário. Status: {}", statusCode);
                return null;
            }

        } catch (IOException e) {
            LOG.error("Erro ao comunicar com API de usuários", e);
            return null;
        }
    }

    @Override
    public JSONArray getAllUsers() {
        String endpoint = apiBaseUrl + "/api/users";

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet httpGet = new HttpGet(endpoint);
            httpGet.setHeader("Accept", "application/json");

            if (enableLogging) {
                LOG.info("Listando todos os usuários: {}", endpoint);
            }

            HttpResponse response = httpClient.execute(httpGet);
            int statusCode = response.getStatusLine().getStatusCode();
            String responseBody = EntityUtils.toString(response.getEntity());

            if (statusCode == 200) {
                return new JSONArray(responseBody);
            } else {
                LOG.error("Erro ao listar usuários. Status: {}", statusCode);
                return new JSONArray();
            }

        } catch (IOException e) {
            LOG.error("Erro ao comunicar com API de usuários", e);
            return new JSONArray();
        }
    }
}
