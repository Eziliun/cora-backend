package com.cora.challenge.dto

import jakarta.validation.constraints.NotBlank

data class AccountRequest(

    @field:NotBlank(message = "Name must not be blank")
    val name: String,

    @field:NotBlank(message = "CPF must not be blank")
    val cpf: String
)
