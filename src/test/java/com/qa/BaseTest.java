package com.qa;

import com.qa.utils.AuthUtils; // Importa a classe utilitária de autenticação
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;  // Para logs detalhados de requisição
import io.restassured.filter.log.ResponseLoggingFilter; // Para logs detalhados de resposta
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll; // Anotação JUnit 5 para configurar antes de todos os testes

public class BaseTest {

    protected static RequestSpecification spec; // Especificação de requisição a ser usada por todos os testes

    @BeforeAll // Este método é executado uma única vez antes de todos os testes na suíte
    public static void setup() {
        // Define a URI base para todas as requisições RestAssured
        RestAssured.baseURI = "https://serverest.dev";

        // Adiciona filtros de log para imprimir requisições e respostas no console
        // Isso é essencial para depuração e para ver o fluxo da API
        RestAssured.filters(new RequestLoggingFilter(), new ResponseLoggingFilter());

        // Obtém o token de autenticação através do AuthUtils.
        // O AuthUtils garantirá que o login seja feito apenas uma vez por execução.
        String authToken = AuthUtils.getAuthToken();

        // Constrói a especificação de requisição padrão
        // Inclui Content-Type e o cabeçalho Authorization com o token obtido
        spec = new RequestSpecBuilder()
                .setContentType("application/json") // Define o Content-Type padrão para JSON
                .addHeader("Authorization", "Bearer " + authToken) // Adiciona o cabeçalho Authorization com o token
                .build();

        // Configura o RestAssured para usar esta especificação para todas as requisições
        RestAssured.requestSpecification = spec;
    }
}