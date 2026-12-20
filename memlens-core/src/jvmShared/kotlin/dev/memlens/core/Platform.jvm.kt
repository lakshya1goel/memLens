package dev.memlens.core

import java.util.UUID

internal actual fun newSessionId(): String = UUID.randomUUID().toString()

internal actual fun currentTimeMillis(): Long = System.currentTimeMillis()
