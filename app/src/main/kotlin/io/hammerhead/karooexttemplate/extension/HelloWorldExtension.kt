package io.github.fbruxel.karoohello.extension

import io.hammerhead.karooext.KarooSystemService
import io.hammerhead.karooext.extension.KarooExtension

/**
 * Hello World extension for the Hammerhead Karoo.
 *
 * Registers one custom data field ("Hello Speed") that shows
 * "Hello World" together with the rider's live speed.
 */
class HelloWorldExtension : KarooExtension("hello-world", "1.0.0") {

    private lateinit var karooSystem: KarooSystemService

    override val types by lazy {
        listOf(HelloSpeedDataType(karooSystem, extension))
    }

    override fun onCreate() {
        super.onCreate()
        karooSystem = KarooSystemService(applicationContext)
        karooSystem.connect { }
    }

    override fun onDestroy() {
        if (::karooSystem.isInitialized) {
            karooSystem.disconnect()
        }
        super.onDestroy()
    }
}
