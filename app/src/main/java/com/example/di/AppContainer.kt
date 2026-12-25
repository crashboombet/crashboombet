package com.example.di

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.remote.BankIdentityService
import com.example.data.remote.ProvablyFairCrashEngine
import com.example.data.remote.SportsApiService
import com.example.data.remote.TelegramBotService
import com.example.data.repository.CrashboomRepository

class AppContainer(context: Context) {
    private val database: AppDatabase by lazy { AppDatabase.getInstance(context) }
    private val telegramBotService: TelegramBotService by lazy { TelegramBotService() }
    private val sportsApiService: SportsApiService by lazy { SportsApiService() }
    private val bankIdentityService: BankIdentityService by lazy { BankIdentityService() }
    private val crashEngineService: ProvablyFairCrashEngine by lazy { ProvablyFairCrashEngine() }

    val repository: CrashboomRepository by lazy {
        CrashboomRepository(
            database = database,
            telegramBotService = telegramBotService,
            sportsApiService = sportsApiService,
            bankIdentityService = bankIdentityService,
            crashEngineService = crashEngineService
        )
    }
}
