package com.fenix.reels.desktop.worker

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    println("Fénix Reels worker iniciado")
    println("Cola local: pendiente de conectar a SQLDelight")
    var tick = 0
    while (true) {
        tick += 1
        println("worker tick=$tick — esperando tareas")
        delay(5_000)
    }
}
