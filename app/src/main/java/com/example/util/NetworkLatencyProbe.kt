package com.example.util

import com.example.data.NetworkProbeResult
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

object NetworkLatencyProbe {

  val presetHosts = listOf("1.1.1.1", "8.8.8.8", "cloudflare.com")

  /**
   * Performs genuine TCP socket handshake RTT measurements on port 443 (or custom port).
   * Returns real samples, RFC-style jitter (mean |RTT[i]-RTT[i-1]|), and packet-loss percentage.
   */
  suspend fun runProbe(
    rawHost: String,
    sampleCount: Int = 6,
    onProgress: (samplesSoFar: List<Int>, completedAttempts: Int) -> Unit = { _, _ -> },
  ): NetworkProbeResult =
    withContext(Dispatchers.IO) {
      val cleaned =
        rawHost
          .trim()
          .removePrefix("https://")
          .removePrefix("http://")
          .substringBefore("/")
          .trim()

      val host = cleaned.substringBefore(":").ifBlank { "1.1.1.1" }
      val port =
        cleaned.substringAfter(":", "").toIntOrNull()?.takeIf { it in 1..65535 } ?: 443

      val successfulSamples = mutableListOf<Int>()
      var failures = 0
      var lastErrorMessage: String? = null

      for (attempt in 1..sampleCount) {
        val result =
          runCatching {
            val socket = Socket()
            val startNs = System.nanoTime()
            try {
              socket.connect(InetSocketAddress(host, port), 2400)
              val elapsedMs = ((System.nanoTime() - startNs) / 1_000_000.0).roundToInt().coerceAtLeast(1)
              elapsedMs
            } finally {
              runCatching { socket.close() }
            }
          }

        result
          .onSuccess { rttMs -> successfulSamples.add(rttMs) }
          .onFailure { err ->
            failures++
            lastErrorMessage = err.localizedMessage ?: err.javaClass.simpleName
          }

        onProgress(successfulSamples.toList(), attempt)
        if (attempt < sampleCount) delay(160L)
      }

      if (successfulSamples.isEmpty()) {
        return@withContext NetworkProbeResult(
          host = host,
          port = port,
          packetLossPercent = 100,
          timestampMs = System.currentTimeMillis(),
          errorBn =
            "হোস্ট '$host:$port'-এ সংযোগ করা যায়নি (${lastErrorMessage ?: "অফলাইন"})। ইন্টারনেট সংযোগ বা হোস্ট নাম যাচাই করুন।",
        )
      }

      val jitter =
        if (successfulSamples.size >= 2) {
          successfulSamples.zipWithNext { a, b -> abs(b - a) }.average().roundToInt()
        } else {
          0
        }

      val lossPct = ((failures.toFloat() / sampleCount.toFloat()) * 100f).roundToInt().coerceIn(0, 100)

      NetworkProbeResult(
        host = host,
        port = port,
        samplesMs = successfulSamples,
        avgMs = successfulSamples.average().roundToInt(),
        minMs = successfulSamples.minOrNull() ?: 0,
        maxMs = successfulSamples.maxOrNull() ?: 0,
        jitterMs = jitter,
        packetLossPercent = lossPct,
        timestampMs = System.currentTimeMillis(),
      )
    }

  suspend fun runMultiHostBenchmark(
    hosts: List<String> = presetHosts,
    samplesPerHost: Int = 4,
    onHostComplete: (completed: List<NetworkProbeResult>) -> Unit = {},
  ): List<NetworkProbeResult> {
    val results = mutableListOf<NetworkProbeResult>()
    for (host in hosts) {
      val result = runProbe(rawHost = host, sampleCount = samplesPerHost)
      results.add(result)
      onHostComplete(results.toList())
    }
    return results
  }
}
