package com.cora.challenge.service

import com.cora.challenge.dto.AccountRequest
import com.cora.challenge.dto.AccountResponse
import com.cora.challenge.exception.ApiException
import com.cora.challenge.exception.ErrorType
import com.cora.challenge.model.Account
import com.cora.challenge.repository.AccountRepository
import org.springframework.stereotype.Service

@Service
class AccountService(private val accountRepository: AccountRepository) {

    fun create(request: AccountRequest): AccountResponse {
        if (accountRepository.existsByCpf(request.cpf)) {
            throw ApiException(ErrorType.DUPLICATE_RESOURCE, "An account with CPF ${request.cpf} already exists")
        }
        val account = accountRepository.save(Account(name = request.name, cpf = request.cpf))
        return account.toResponse()
    }

    fun listAll(): List<AccountResponse> =
        accountRepository.findAll().map { it.toResponse() }

    private fun Account.toResponse() = AccountResponse(id = id, name = name, cpf = cpf)
}
