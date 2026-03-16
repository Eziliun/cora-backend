package com.cora.challenge.integration

import com.cora.challenge.dto.AccountRequest
import com.cora.challenge.repository.AccountRepository
import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*

@SpringBootTest
@AutoConfigureMockMvc
class AccountIntegrationTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var objectMapper: ObjectMapper

    @Autowired
    lateinit var accountRepository: AccountRepository

    @BeforeEach
    fun setUp() {
        accountRepository.deleteAll()
    }

    @Test
    fun `full flow - POST then GET returns created account`() {
        val request = AccountRequest(name = "Integration User", cpf = "11122233344")

        mockMvc.perform(
            post("/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.name").value("Integration User"))
            .andExpect(jsonPath("$.cpf").value("11122233344"))
            .andExpect(jsonPath("$.id").isNumber)

        mockMvc.perform(get("/accounts"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].name").value("Integration User"))
            .andExpect(jsonPath("$[0].cpf").value("11122233344"))
    }

    @Test
    fun `POST duplicate CPF returns 409 Conflict`() {
        val request = AccountRequest(name = "First User", cpf = "99988877766")

        mockMvc.perform(
            post("/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isCreated)

        val duplicateRequest = AccountRequest(name = "Second User", cpf = "99988877766")

        mockMvc.perform(
            post("/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(duplicateRequest))
        )
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.errorType").value("DUPLICATE_RESOURCE"))
    }

    @Test
    fun `GET accounts when empty returns empty list`() {
        mockMvc.perform(get("/accounts"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(0))
    }

    @Test
    fun `POST with blank CPF returns 400`() {
        val request = AccountRequest(name = "Test User", cpf = "")

        mockMvc.perform(
            post("/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.errorType").value("INVALID_REQUEST"))
    }
}
