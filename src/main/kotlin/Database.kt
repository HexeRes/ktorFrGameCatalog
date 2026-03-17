package com.example

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.sql.Database as ExposedDatabase
import org.jetbrains.exposed.sql.transactions.transaction

object Database {
    private lateinit var dataSource: HikariDataSource

    fun init() {
        val config = HikariConfig().apply {
            driverClassName = "org.postgresql.Driver"
            jdbcUrl = "jdbc:postgresql://localhost:5432/games_katalog_db"
            username = "postgres"
            password = "Viktorzayaz1"

            maximumPoolSize = 10
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"

            validate()
        }

        dataSource = HikariDataSource(config)
        ExposedDatabase.connect(dataSource)
    }

    // Обертка для транзакций
    fun <T> dbQuery(block: () -> T): T = transaction { block() }
}
