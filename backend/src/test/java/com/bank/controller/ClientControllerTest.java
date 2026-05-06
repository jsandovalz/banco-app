package com.bank.controller;

import com.bank.dto.ClientRequestDTO;
import com.bank.dto.ClientResponseDTO;
import com.bank.exception.ResourceNotFoundException;
import com.bank.service.ClientService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@WebMvcTest(controllers = ClientController.class)
@DisplayName("ClientController (slice MockMvc)")
public class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClientService clientService;

    @Autowired
    private ObjectMapper mapper;

    @Test
    @DisplayName("GET /clientes retorna 200 con la lista de clientes")
    void GET_clients_return_list() throws Exception {

        when(clientService.list()).thenReturn(List.of(
                new ClientResponseDTO(1L, "Jose Lema", "M", 30, "0102",
                        "dir", "tel", "joselema", true)));
        mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].clientId").value("joselema"));
    }

    @Test
    @DisplayName("GET /clientes/{id} retorna 404 cuando el cliente no existe")
    void GET_client_non_existent_return_404() throws Exception {

        when(clientService.findByClientId("xxx"))
                .thenThrow(new ResourceNotFoundException("Cliente no encontrado: xxx"));
        mockMvc.perform(get("/clientes/xxx"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("POST /clientes crea el cliente y retorna 201 con el recurso")
    void POST_client_create_and_return_201() throws Exception {

        ClientRequestDTO req = new ClientRequestDTO("Jose Lema", "M", 30, "0102030405",
                "Otavalo", "098254785", "joselema", "1234",true);
        when(clientService.create(any())).thenReturn(
                new ClientResponseDTO(1L, "Jose Lema", "M", 30, "0102030405",
                        "Otavalo", "098254785", "joselema", true));

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clientId").value("joselema"));
    }

    @Test
    @DisplayName("POST /clientes con payload invalido retorna 400")
    void POST_client_invalid_return_400() throws Exception {
        // Missing name and others required fields
        String body = "{\"gender\":\"M\"}";
        mockMvc.perform(post("/clientes")
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isBadRequest());
    }
}
