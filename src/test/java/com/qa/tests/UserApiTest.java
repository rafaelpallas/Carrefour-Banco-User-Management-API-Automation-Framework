package com.qa.tests;

import com.qa.BaseTest;
import com.qa.utils.AuthUtils;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.json.JSONObject;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName; 

import org.junit.jupiter.api.TestMethodOrder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static io.restassured.RestAssured.given;

// Anotações Allure de alto nível para categorização no relatório
import io.qameta.allure.Description; 
import io.qameta.allure.Epic;       
import io.qameta.allure.Feature;   
import io.qameta.allure.Step;       


@Epic("Gestão de Usuários") // Categoria principal no relatório Allure
@Feature("Operações CRUD de Usuários") // Funcionalidade específica testada
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserApiTest extends BaseTest {

    private static String userId; // Armazena o ID do usuário criado para reuso nos testes subsequentes
    private static String createdUserEmail; // Armazena o email único do usuário criado
    private static String updatedUserEmail; // Armazena o email único do usuário atualizado

    // Teste 1: Criar um novo usuário
    @Test
    @Order(1)
    @DisplayName("Criar Novo Usuário - Teste Positivo") // Nome p/ relatório
    @Description("Verifica a criação de um novo usuário com dados válidos e email único.") // Descrição detalhada
    public void testCreateUser() {
        JSONObject userPayload = new JSONObject(); 
        createdUserEmail = "qa.teste." + System.currentTimeMillis() + "@test.com"; // Gera email único
        userPayload.put("nome", "QA Teste Criado");
        userPayload.put("email", createdUserEmail);
        userPayload.put("password", "teste123");
        userPayload.put("administrador", "true");

        // Define os passos do teste para o relatório Allure
        givenUserPayload(userPayload.toString());
        Response response = whenCreatingUser(userPayload.toString());
        thenUserIsCreatedSuccessfully(response);

        // Log para console
        System.out.println("Usuário criado com ID: " + userId + " e email: " + createdUserEmail);
    }

    @Step("Dado um payload de usuário para criação: {userPayload}")
    private void givenUserPayload(String userPayload) {
        // Este passo apenas documenta a entrada do teste
    }

    @Step("Quando uma requisição POST para /usuarios é enviada com o payload")
    private Response whenCreatingUser(String userPayload) {
        return given()
                .spec(spec)
                .body(userPayload)
                .log().all() // Loga toda a requisição e resposta para o console e Allure
                .post("/usuarios")
                .then()
                .log().all() // Loga toda a requisição e resposta para o console e Allure
                .extract().response();
    }

    @Step("Então o usuário é criado com sucesso e o ID é capturado")
    private void thenUserIsCreatedSuccessfully(Response response) {
        assertEquals(201, response.getStatusCode(), "Status code deveria ser 201 Created");
        assertEquals("Cadastro realizado com sucesso", response.jsonPath().getString("message"), "Mensagem de sucesso na criação");
        userId = response.jsonPath().getString("_id");
        assertNotNull(userId, "ID do usuário não deve ser nulo após a criação");
    }


    // Teste 2: Obter todos os usuários
    @Test
    @Order(2)
    @DisplayName("Listar Todos os Usuários - Teste Positivo")
    @Description("Verifica a obtenção de uma lista de todos os usuários cadastrados.")
    public void testGetAllUsers() {
        givenNoSpecificUserPayload();
        Response response = whenGettingAllUsers();
        thenAllUsersAreRetrievedSuccessfully(response);
    }

    @Step("Dado que não há payload específico para listagem")
    private void givenNoSpecificUserPayload() {
        
    }

    @Step("Quando uma requisição GET para /usuarios é enviada")
    private Response whenGettingAllUsers() {
        return given()
                .spec(spec)
                .log().all() // Loga toda a requisição e resposta
                .get("/usuarios")
                .then()
                .log().all() // Loga toda a requisição e resposta
                .extract().response();
    }

    @Step("Então todos os usuários são listados com sucesso e a lista não está vazia")
    private void thenAllUsersAreRetrievedSuccessfully(Response response) {
        assertEquals(200, response.getStatusCode(), "Status code deveria ser 200 OK");
        assertNotNull(response.jsonPath().getList("usuarios"), "A lista de usuários não deve ser nula");
        assertEquals(true, response.jsonPath().getList("usuarios").size() > 0, "Deveria haver pelo menos um usuário na lista");
    }

    // Teste 3: Obter usuário por ID
    @Test
    @Order(3)
    @DisplayName("Obter Usuário por ID - Teste Positivo")
    @Description("Verifica a busca de um usuário específico utilizando seu ID.")
    public void testGetUserById() {
        givenExistingUserId(userId);
        Response response = whenGettingUserById(userId);
        thenUserIsRetrievedSuccessfullyById(response);
    }

    @Step("Dado um ID de usuário existente: {userId}")
    private void givenExistingUserId(String userId) {
        assertNotNull(userId, "O ID do usuário é nulo. testCreateUser pode ter falhado.");
    }

    @Step("Quando uma requisição GET para /usuarios/{id} é enviada")
    private Response whenGettingUserById(String id) {
        return given()
                .spec(spec)
                .pathParam("id", id)
                .log().all() // Loga toda a requisição e resposta
                .get("/usuarios/{id}")
                .then()
                .log().all() // Loga toda a requisição e resposta
                .extract().response();
    }

    @Step("Então o usuário é obtido com sucesso pelo ID e os dados correspondem")
    private void thenUserIsRetrievedSuccessfullyById(Response response) {
        assertEquals(200, response.getStatusCode(), "Status code deveria ser 200 OK");
        assertEquals(userId, response.jsonPath().getString("_id"), "ID do usuário na resposta deve corresponder");
        assertEquals("QA Teste Criado", response.jsonPath().getString("nome"), "O nome do usuário deve corresponder");
        assertEquals(createdUserEmail, response.jsonPath().getString("email"), "O email do usuário deve corresponder ao criado");
    }

    // Teste 4: Atualizar informações do usuário
    @Test
    @Order(4)
    @DisplayName("Atualizar Usuário Existente - Teste Positivo")
    @Description("Verifica a atualização de informações de um usuário existente.")
    public void testUpdateUser() {
        JSONObject updatedUserPayload = new JSONObject(); // Usar nome diferente para não confundir com a variável de campo 'user'
        updatedUserEmail = "qa_updated." + System.currentTimeMillis() + "@test.com"; // Novo email único
        updatedUserPayload.put("nome", "QA Updated");
        updatedUserPayload.put("email", updatedUserEmail);
        updatedUserPayload.put("password", "newpass123");
        updatedUserPayload.put("administrador", "false");

        givenUpdatedUserPayload(updatedUserPayload.toString());
        Response updateResponse = whenUpdatingUser(userId, updatedUserPayload.toString());
        thenUserIsUpdatedSuccessfully(updateResponse);
        andUserChangesAreVerifiedWithGet(userId, "QA Updated", updatedUserEmail, "false");
    }

    @Step("Dado um payload de usuário para atualização: {updatedUserPayload}")
    private void givenUpdatedUserPayload(String updatedUserPayload) {
        assertNotNull(userId, "O ID do usuário é nulo. testCreateUser pode ter falhado.");
    }

    @Step("Quando uma requisição PUT para /usuarios/{id} é enviada com o payload")
    private Response whenUpdatingUser(String id, String updatedUserPayload) {
        return given()
                .spec(spec)
                .pathParam("id", id)
                .body(updatedUserPayload)
                .log().all() // Loga toda a requisição e resposta
                .put("/usuarios/{id}")
                .then()
                .log().all() // Loga toda a requisição e resposta
                .extract().response();
    }

    @Step("Então o usuário é atualizado com sucesso")
    private void thenUserIsUpdatedSuccessfully(Response response) {
        assertEquals("Registro alterado com sucesso", response.jsonPath().getString("message"), "Mensagem de sucesso na atualização");
        assertEquals(200, response.getStatusCode(), "Status code deveria ser 200 OK na atualização");
    }

    @Step("E as mudanças são verificadas com uma requisição GET")
    private void andUserChangesAreVerifiedWithGet(String id, String expectedName, String expectedEmail, String expectedAdminStatus) {
        Response verifyResponse = given()
                .spec(spec)
                .pathParam("id", id)
                .log().all() // Loga toda a requisição e resposta
                .get("/usuarios/{id}")
                .then()
                .log().all() // Loga toda a requisição e resposta
                .statusCode(200)
                .extract().response();

        assertEquals(expectedName, verifyResponse.jsonPath().getString("nome"), "Nome do usuário deveria ter sido atualizado");
        assertEquals(expectedEmail, verifyResponse.jsonPath().getString("email"), "Email do usuário deveria ter sido atualizado");
        assertEquals(expectedAdminStatus, verifyResponse.jsonPath().getString("administrador"), "Status de administrador deveria ter sido atualizado");
    }

    // Teste 5: Excluir usuário
    @Test
    @Order(5)
    @DisplayName("Excluir Usuário Existente - Teste Positivo")
    @Description("Verifica a exclusão de um usuário existente e a sua remoção do sistema.")
    public void testDeleteUser() {
        givenExistingUserIdForDeletion(userId);
        Response deleteResponse = whenDeletingUser(userId);
        thenUserIsDeletedSuccessfully(deleteResponse);
        andUserCannotBeFoundAfterDeletion(userId);
    }

    @Step("Dado um ID de usuário existente para exclusão: {userId}")
    private void givenExistingUserIdForDeletion(String userId) {
        assertNotNull(userId, "O ID do usuário é nulo. testCreateUser pode ter falhado.");
    }

    @Step("Quando uma requisição DELETE para /usuarios/{id} é enviada")
    private Response whenDeletingUser(String id) {
        return given()
                .spec(spec)
                .pathParam("id", id)
                .log().all() // Loga toda a requisição e resposta
                .delete("/usuarios/{id}")
                .then()
                .log().all() // Loga toda a requisição e resposta
                .statusCode(200)
                .extract().response();
    }

    @Step("Então o usuário é excluído com sucesso")
    private void  thenUserIsDeletedSuccessfully(Response response) { 
        assertEquals("Registro excluído com sucesso", response.jsonPath().getString("message"), "Mensagem de sucesso na exclusão");
    }

    @Step("E o usuário não pode mais ser encontrado no sistema")
    private void andUserCannotBeFoundAfterDeletion(String id) {
        given()
                .spec(spec)
                .pathParam("id", id)
                .log().all() // Loga toda a requisição e resposta
                .get("/usuarios/{id}")
                .then()
                .log().all() // Loga toda a requisição e resposta
                .statusCode(400); // A API serverest.dev retorna 400 para usuário não encontrado após delete
    }
}