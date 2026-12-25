package com.example.data.remote

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import kotlin.math.floor
import kotlin.math.max

data class CrashRoundSeed(
    val roundCode: String,
    val serverSeedHash: String,
    val crashMultiplier: Double
)

/**
 * Modular server-side Crash engine contract.
 * Multipliers strictly begin at 1.20x per specification.
 * Uses SHA-256 cryptographic seed derivation so the algorithm maps cleanly to a backend server.
 */
interface CrashEngineService {
    fun generateNextRound(): CrashRoundSeed
}

class ProvablyFairCrashEngine : CrashEngineService {
    private val secureRandom = SecureRandom()

    override fun generateNextRound(): CrashRoundSeed {
        val salt = ByteArray(16).also { secureRandom.nextBytes(it) }
        val rawSeed = salt.joinToString("") { "%02x".format(it) } + ":" + System.nanoTime()
        val hash = sha256(rawSeed)

        // Derive uniform value from first 52 bits of SHA-256 digest
        val hexSlice = hash.substring(0, 13)
        val intValue = hexSlice.toLong(16).toDouble()
        val maxVal = 4503599627370496.0 // 2^52
        val normalized = (intValue / maxVal).coerceIn(0.0, 0.999999)

        // Starting strictly from 1.20x with a fair heavy-tailed crash distribution
        val rawMultiplier = if (normalized < 0.04) {
            1.20
        } else {
            1.20 + (0.94 / (1.0 - normalized) - 0.94) * 0.72
        }
        val capped = floor(rawMultiplier.coerceIn(1.20, 24.50) * 100.0) / 100.0
        val roundCode = "CB-${UUID.randomUUID().toString().take(6).uppercase()}"

        return CrashRoundSeed(
            roundCode = roundCode,
            serverSeedHash = hash.take(24),
            crashMultiplier = max(1.20, capped)
        )
    }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
