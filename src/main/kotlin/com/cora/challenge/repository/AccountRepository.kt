package com.cora.challenge.repository

import com.cora.challenge.model.Account
import org.springframework.data.jpa.repository.JpaRepository

interface AccountRepository : JpaRepository<Account, Long> {
    fun existsByCpf(cpf: String): Boolean
}
