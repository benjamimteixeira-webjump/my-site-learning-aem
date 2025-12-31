/**
 * JavaScript do Componente de Cadastro de Usuário
 * 
 * CONCEITO: ClientLibs (Client Libraries)
 * - Sistema de gerenciamento de CSS/JS do AEM
 * - Minificação e concatenação automática
 * - Controle de dependências
 * - Cache eficiente
 * 
 * Este script:
 * 1. Captura o submit do formulário
 * 2. Valida os campos
 * 3. Envia dados via AJAX para o servlet
 * 4. Exibe feedback ao usuário
 */

(function () {
    'use strict';

    // Constantes
    const COMPONENT_SELECTOR = '[data-component="user-registration"]';
    const FORM_SELECTOR = '.user-registration__form';
    const SUBMIT_BUTTON_SELECTOR = '#submitButton';
    const SUCCESS_MESSAGE_SELECTOR = '#successMessage';
    const ERROR_MESSAGE_SELECTOR = '#errorMessage';
    const LOADING_SPINNER_SELECTOR = '#loadingSpinner';

    /**
     * Inicializa o componente quando o DOM estiver pronto
     */
    function init() {
        const components = document.querySelectorAll(COMPONENT_SELECTOR);

        components.forEach(function (component) {
            const form = component.querySelector(FORM_SELECTOR);

            if (form) {
                initializeForm(form, component);
            }
        });
    }

    /**
     * Inicializa um formulário específico
     */
    function initializeForm(form, component) {
        const submitButton = component.querySelector(SUBMIT_BUTTON_SELECTOR);
        const successMessage = component.querySelector(SUCCESS_MESSAGE_SELECTOR);
        const errorMessage = component.querySelector(ERROR_MESSAGE_SELECTOR);
        const loadingSpinner = component.querySelector(LOADING_SPINNER_SELECTOR);

        // Handler do submit
        form.addEventListener('submit', function (e) {
            e.preventDefault();

            // Limpar mensagens anteriores
            hideMessage(successMessage);
            hideMessage(errorMessage);
            clearFieldErrors(form);

            // Validar formulário
            if (!validateForm(form)) {
                return;
            }

            // Mostrar loading
            setLoading(true, submitButton, loadingSpinner, form);

            // Coletar dados do formulário
            const formData = new FormData(form);
            const servletUrl = form.getAttribute('data-servlet-url');

            // Buscar CSRF token e enviar dados via AJAX
            fetch('/libs/granite/csrf/token.json')
                .then(function (response) {
                    return response.json();
                })
                .then(function (csrfData) {
                    // Adicionar CSRF token ao FormData
                    formData.append('_charset_', 'UTF-8');
                    formData.append(':cq_csrf_token', csrfData.token);

                    // Enviar dados via AJAX
                    return fetch(servletUrl, {
                        method: 'POST',
                        body: formData,
                        credentials: 'include'
                    });
                })
                .then(function (response) {
                    return response.json().then(function (data) {
                        return {
                            status: response.status,
                            data: data
                        };
                    });
                })
                .then(function (result) {
                    setLoading(false, submitButton, loadingSpinner, form);

                    if (result.data.success) {
                        // Sucesso
                        showMessage(successMessage);
                        form.reset();

                        // Log para debug
                        console.log('Usuário criado:', result.data.data);

                        // Opcional: Redirecionar após sucesso
                        // setTimeout(function() {
                        //     window.location.href = '/content/mysite/success.html';
                        // }, 2000);

                    } else {
                        // Erro
                        const errorText = result.data.message ||
                            errorMessage.getAttribute('data-error-text');
                        errorMessage.textContent = errorText;
                        showMessage(errorMessage);
                    }
                })
                .catch(function (error) {
                    setLoading(false, submitButton, loadingSpinner, form);

                    console.error('Erro na requisição:', error);
                    const errorText = errorMessage.getAttribute('data-error-text');
                    errorMessage.textContent = errorText;
                    showMessage(errorMessage);
                });
        });

        // Validação em tempo real
        const inputs = form.querySelectorAll('input, select');
        inputs.forEach(function (input) {
            input.addEventListener('blur', function () {
                validateField(input);
            });

            input.addEventListener('input', function () {
                clearFieldError(input);
            });
        });
    }

    /**
     * Valida todo o formulário
     */
    function validateForm(form) {
        let isValid = true;
        const inputs = form.querySelectorAll('input[required], select[required]');

        inputs.forEach(function (input) {
            if (!validateField(input)) {
                isValid = false;
            }
        });

        return isValid;
    }

    /**
     * Valida um campo específico
     */
    function validateField(field) {
        const value = field.value.trim();
        const fieldName = field.name;
        let errorMessage = '';

        // Validação de campo vazio
        if (field.hasAttribute('required') && !value) {
            errorMessage = 'Este campo é obrigatório';
        }

        // Validações específicas por tipo
        if (value) {
            if (fieldName === 'name') {
                if (value.length < 3) {
                    errorMessage = 'Nome deve ter no mínimo 3 caracteres';
                } else if (value.length > 100) {
                    errorMessage = 'Nome deve ter no máximo 100 caracteres';
                }
            }

            if (fieldName === 'email') {
                const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
                if (!emailRegex.test(value)) {
                    errorMessage = 'Email inválido';
                }
            }

            if (fieldName === 'password') {
                if (value.length < 6) {
                    errorMessage = 'Senha deve ter no mínimo 6 caracteres';
                }
            }

            if (fieldName === 'role' && !value) {
                errorMessage = 'Selecione um tipo de usuário';
            }
        }

        // Mostrar ou limpar erro
        if (errorMessage) {
            showFieldError(field, errorMessage);
            return false;
        } else {
            clearFieldError(field);
            return true;
        }
    }

    /**
     * Mostra erro em um campo específico
     */
    function showFieldError(field, message) {
        const errorSpan = document.querySelector('[data-error-for="' + field.id + '"]');
        if (errorSpan) {
            errorSpan.textContent = message;
            errorSpan.style.display = 'block';
        }
        field.classList.add('error');
    }

    /**
     * Limpa erro de um campo específico
     */
    function clearFieldError(field) {
        const errorSpan = document.querySelector('[data-error-for="' + field.id + '"]');
        if (errorSpan) {
            errorSpan.textContent = '';
            errorSpan.style.display = 'none';
        }
        field.classList.remove('error');
    }

    /**
     * Limpa todos os erros do formulário
     */
    function clearFieldErrors(form) {
        const errorSpans = form.querySelectorAll('.user-registration__error');
        errorSpans.forEach(function (span) {
            span.textContent = '';
            span.style.display = 'none';
        });

        const errorInputs = form.querySelectorAll('.error');
        errorInputs.forEach(function (input) {
            input.classList.remove('error');
        });
    }

    /**
     * Controla estado de loading
     */
    function setLoading(isLoading, button, spinner, form) {
        if (isLoading) {
            button.disabled = true;
            button.textContent = 'Processando...';
            spinner.style.display = 'block';
            form.style.opacity = '0.6';
        } else {
            button.disabled = false;
            button.textContent = button.getAttribute('data-original-text') || 'Cadastrar';
            spinner.style.display = 'none';
            form.style.opacity = '1';
        }
    }

    /**
     * Mostra uma mensagem
     */
    function showMessage(element) {
        if (element) {
            element.style.display = 'block';

            // Auto-hide após 5 segundos
            setTimeout(function () {
                hideMessage(element);
            }, 5000);
        }
    }

    /**
     * Esconde uma mensagem
     */
    function hideMessage(element) {
        if (element) {
            element.style.display = 'none';
        }
    }

    // Inicializar quando o DOM estiver pronto
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }

})();
