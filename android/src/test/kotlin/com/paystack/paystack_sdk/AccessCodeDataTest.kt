package com.paystack.paystack_sdk

import com.paystack.android.core.api.models.AccessCodeData
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

internal class AccessCodeDataTest {
  private val json = Json { ignoreUnknownKeys = true }

  @Test
  fun readsNumericIdWithoutLosingPrecision() {
    val id = "18446744073709551615"

    assertEquals(id, decodeAccessCode(id).id)
  }

  @Test
  fun preservesQuotedId() {
    assertEquals("000123", decodeAccessCode("\"000123\"").id)
  }

  @Test
  fun rejectsInvalidIds() {
    for (id in listOf("null", "true", "12.5", "{}", "[]")) {
      assertFailsWith<SerializationException>("id = $id") {
        decodeAccessCode(id)
      }
    }
  }

  private fun decodeAccessCode(id: String): AccessCodeData = json.decodeFromString(
    """
      {
        "id": $id,
        "access_code": "test-access-code",
        "amount": 10000,
        "channels": ["card"],
        "currency": "ZAR",
        "domain": "test",
        "email": "buyer@example.com",
        "merchant_name": "Test merchant",
        "reference": "test-reference",
        "public_encryption_key": "test-encryption-key",
        "channel_options": {}
      }
    """.trimIndent()
  )
}
