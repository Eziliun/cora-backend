package com.cora.challenge.controller

import com.cora.challenge.dto.AccountRequest
import com.cora.challenge.dto.AccountResponse
import com.cora.challenge.exception.ApiException
import com.cora.challenge.exception.ErrorType
import com.cora.challenge.service.AccountService
import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*

@WebMvcTest(AccountController::class)
class AccountControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var objectMapper: ObjectMapper

    @MockBean
    lateinit var accountService: AccountService

    @Test
    fun `POST accounts - creates account and returns 201`() {
        val request = AccountRequest(name = "Jane Doe", cpf = "12345678901")
        val response = AccountResponse(id = 1L, name = "Jane Doe", cpf = "12345678901")
        whenever(accountService.create(any())).thenReturn(response)

        mockMvc.perform(
            post("/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.name").value("Jane Doe"))
            .andExpect(jsonPath("$.cpf").value("12345678901"))
    }

    @Test
    fun `GET accounts - returns account list with 200`() {
        val accounts = listOf(AccountResponse(id = 1L, name = "Jane Doe", cpf = "12345678901"))
        whenever(accountService.listAll()).thenReturn(accounts)

        mockMvc.perform(get("/accounts"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].name").value("Jane Doe"))
    }

    @Test
    fun `POST accounts - blank name returns 400`() {
        val request = AccountRequest(name = "", cpf = "12345678901")

        mockMvc.perform(
            post("/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.errorType").value("INVALID_REQUEST"))
    }

    @Test
    fun `POST accounts - duplicate CPF returns 409`() {
        val request = AccountRequest(name = "Jane Doe", cpf = "12345678901")
        whenever(accountService.create(any())).thenThrow(
            ApiException(ErrorType.DUPLICATE_RESOURCE, "An account with CPF 12345678901 already exists")
        )

        mockMvc.perform(
            post("/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.errorType").value("DUPLICATE_RESOURCE"))
    }

    @Test
    fun `POST accounts - missing body returns 400`() {
        mockMvc.perform(
            post("/accounts")
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.errorType").value("INVALID_REQUEST"))
    }
}
