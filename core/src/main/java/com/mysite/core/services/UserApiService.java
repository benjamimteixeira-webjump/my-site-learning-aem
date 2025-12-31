package com.mysite.core.services;

import org.json.JSONObject;

/**
 * Interface do serviço OSGi para integração com a API de Usuários
 * 
 * CONCEITO OSGi: Framework de componentes modulares para Java
 * - Permite criar serviços reutilizáveis
 * - Suporta injeção de dependência
 * - Facilita configuração e gerenciamento de serviços
 */
public interface UserApiService {

    /**
     * Cria um novo usuário através da API externa
     * 
     * @param name     Nome do usuário
     * @param email    Email do usuário
     * @param password Senha do usuário
     * @param role     Role/função do usuário (ADMIN, USER, MANAGER)
     * @return JSONObject com a resposta da API ou null em caso de erro
     */
    JSONObject createUser(String name, String email, String password, String role);

    /**
     * Busca um usuário por ID
     * 
     * @param userId ID do usuário
     * @return JSONObject com os dados do usuário ou null se não encontrado
     */
    JSONObject getUserById(Long userId);

    /**
     * Lista todos os usuários
     * 
     * @return JSONArray com todos os usuários
     */
    org.json.JSONArray getAllUsers();
}
