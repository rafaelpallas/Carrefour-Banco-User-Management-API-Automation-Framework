package com.qa.utils;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.json.JSONObject;

public class AuthUtils {

    private static String token;

    // Método para obter o token de autenticação
    public static String getAuthToken() {
        // Se o token já foi obtido e não está vazio, retorna-o para evitar múltiplas chamadas de login
        if (token != null && !token.isEmpty()) {
            return token;
        }

        System.out.println("\n--- INICIANDO PROCESSO DE AUTENTICAÇÃO ---");
        JSONObject loginData = new JSONObject();
        // Credenciais de login para a API serverest.dev
        loginData.put("email", "fulano@qa.com");
        loginData.put("password", "teste");

        Response response = null;
        try {
            // Realiza a requisição POST para o endpoint de login
            // log().all() aqui para garantir que a requisição de login seja sempre logada
            response = RestAssured.given()
                    .contentType("application/json")
                    .body(loginData.toString())
                    .log().all() // Loga a requisição de login e a resposta para depuração
                    .post("/login");

            // Valida o status code da resposta do login
            response.then().statusCode(200);

            // Extrai o valor do campo 'authorization' da resposta JSON
            String rawToken = response.jsonPath().getString("authorization");

            if (rawToken != null && rawToken.startsWith("Bearer ")) {
                token = rawToken.substring(7); 
                System.out.println("Token de autenticação obtido com sucesso!");
            } else {
                token = null; // Garante que o token é nulo se a extração falhar
                System.err.println("ERRO: O campo 'authorization' não foi encontrado ou não está no formato 'Bearer <token>'.");
            }

        } catch (Exception e) {
            // Captura qualquer exceção durante o login (rede, status code diferente de 200, etc.)
            System.err.println("ERRO CRÍTICO na autenticação: " + e.getMessage());
            if (response != null) {
                System.err.println("Status Code da Resposta de Login: " + response.getStatusCode());
                System.err.println("Corpo da Resposta de Login: " + response.getBody().asString());
            }
            // Garante que o token seja nulo para que os testes falhem corretamente
            token = null;
          
            
        } finally {
            System.out.println("--- FIM DO PROCESSO DE AUTENTICAÇÃO ---\n");
        }
        return token;
    }

    // Método para resetar o token, útil para cenários de teste específicos ou para debugging
    public static void resetToken() {
        token = null;
    }
}