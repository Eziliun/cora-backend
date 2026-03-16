package com.cora.challenge.service

import com.cora.challenge.dto.AccountRequest
import com.cora.challenge.exception.ApiException
import com.cora.challenge.exception.ErrorType
import com.cora.challenge.model.Account
import com.cora.challenge.repository.AccountRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever

@ExtendWith(MockitoExtension::class)
class AccountServiceTest {

    @Mock
    lateinit var accountRepository: AccountRepository

    @InjectMocks
    lateinit var accountService: AccountService

    @Test
    fun `create - saves account and returns response`() {
        val request = AccountRequest(name = "Jane Doe", cpf = "12345678901")
        val saved = Account(id = 1L, name = "Jane Doe", cpf = "12345678901")

        whenever(accountRepository.existsByCpf("12345678901")).thenReturn(false)
        whenever(accountRepository.save(any<Account>())).thenReturn(saved)

        val result = accountService.create(request)

        assertEquals(1L, result.id)
        assertEquals("Jane Doe", result.name)
        assertEquals("12345678901", result.cpf)
    }

    @Test
    fun `create - throws DUPLICATE_RESOURCE when CPF already exists`() {
        val request = AccountRequest(name = "Jane Doe", cpf = "12345678901")
        whenever(accountRepository.existsByCpf("12345678901")).thenReturn(true)

        val ex = assertThrows(ApiException::class.java) {
            accountService.create(request)
        }

        assertEquals(ErrorType.DUPLICATE_RESOURCE, ex.errorType)
    }

    @Test
    fun `listAll - returns mapped responses`() {
        val accounts = listOf(
            Account(id = 1L, name = "Jane Doe", cpf = "12345678901"),
            Account(id = 2L, name = "John Smith", cpf = "98765432100")
        )
        whenever(accountRepository.findAll()).thenReturn(accounts)

        val result = accountService.listAll()

        assertEquals(2, result.size)
        assertEquals("Jane Doe", result[0].name)
        assertEquals("John Smith", result[1].name)
    }
}
