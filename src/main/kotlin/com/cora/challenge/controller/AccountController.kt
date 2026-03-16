package com.cora.challenge.controller

import com.cora.challenge.dto.AccountRequest
import com.cora.challenge.dto.AccountResponse
import com.cora.challenge.service.AccountService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/accounts")
class AccountController(private val accountService: AccountService) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: AccountRequest): AccountResponse =
        accountService.create(request)

    @GetMapping
    fun listAll(): List<AccountResponse> =
        accountService.listAll()
}
