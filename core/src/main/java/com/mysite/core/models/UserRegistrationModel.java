package com.mysite.core.models;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import javax.annotation.PostConstruct;

/**
 * Sling Model para o componente de Registro de Usuário
 * 
 * CONCEITO: Sling Models permitem mapear recursos JCR para objetos Java
 * - @Model: Define que esta classe é um Sling Model
 * - adaptables: Define de onde o modelo pode ser adaptado (Resource ou Request)
 * - defaultInjectionStrategy: OPTIONAL evita erros se propriedades não
 * existirem
 */
@Model(adaptables = { SlingHttpServletRequest.class,
        Resource.class }, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class UserRegistrationModel {

    /**
     * @ValueMapValue: Injeta valores do JCR (Content Repository)
     *                 O JCR é como um banco de dados hierárquico onde o AEM
     *                 armazena conteúdo
     */
    @ValueMapValue
    private String title;

    @ValueMapValue
    private String description;

    @ValueMapValue
    private String submitButtonText;

    @ValueMapValue
    private String successMessage;

    @ValueMapValue
    private String errorMessage;

    @ValueMapValue
    private Boolean showNameField;

    @ValueMapValue
    private Boolean showEmailField;

    @ValueMapValue
    private Boolean showPasswordField;

    @ValueMapValue
    private Boolean showRoleField;

    /**
     * @PostConstruct: Executado após todas as injeções
     *                 Usado para inicialização e valores padrão
     */
    @PostConstruct
    protected void init() {
        // Valores padrão se não configurados no dialog
        if (title == null) {
            title = "Cadastro de Usuário";
        }
        if (submitButtonText == null) {
            submitButtonText = "Cadastrar";
        }
        if (successMessage == null) {
            successMessage = "Usuário cadastrado com sucesso!";
        }
        if (errorMessage == null) {
            errorMessage = "Erro ao cadastrar usuário. Tente novamente.";
        }
        // Por padrão, mostrar todos os campos
        if (showNameField == null) {
            showNameField = true;
        }
        if (showEmailField == null) {
            showEmailField = true;
        }
        if (showPasswordField == null) {
            showPasswordField = true;
        }
        if (showRoleField == null) {
            showRoleField = true;
        }
    }

    // Getters para serem usados no HTL
    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getSubmitButtonText() {
        return submitButtonText;
    }

    public String getSuccessMessage() {
        return successMessage;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public Boolean getShowNameField() {
        return showNameField;
    }

    public Boolean getShowEmailField() {
        return showEmailField;
    }

    public Boolean getShowPasswordField() {
        return showPasswordField;
    }

    public Boolean getShowRoleField() {
        return showRoleField;
    }
}
