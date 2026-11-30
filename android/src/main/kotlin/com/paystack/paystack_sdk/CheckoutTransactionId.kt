package com.paystack.paystack_sdk

import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.CompositeDecoder
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonPrimitive

internal object CheckoutTransactionId : DeserializationStrategy<String> {
  override val descriptor: SerialDescriptor = String.serializer().descriptor
  private val integer = Regex("-?(0|[1-9][0-9]*)")

  // Called from the patched Paystack 1.0.0 access-code response serializer.
  @JvmStatic
  fun decodeElement(decoder: CompositeDecoder, descriptor: SerialDescriptor, index: Int): String =
    decoder.decodeSerializableElement(descriptor, index, this)

  override fun deserialize(decoder: Decoder): String {
    if (decoder !is JsonDecoder) return decoder.decodeString()

    val id = decoder.decodeJsonElement()
    if (id is JsonPrimitive && (id.isString || integer.matches(id.content))) {
      return id.content
    }
    throw SerializationException("Expected a string or integer transaction ID")
  }
}
