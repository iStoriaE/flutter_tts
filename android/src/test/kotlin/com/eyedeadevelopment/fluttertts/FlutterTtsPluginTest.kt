package com.eyedeadevelopment.fluttertts

import android.app.Application
import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.test.core.app.ApplicationProvider
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.plugin.common.BinaryMessenger
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowTextToSpeech

@RunWith(RobolectricTestRunner::class)
class FlutterTtsPluginTest {
    private val context: Application = ApplicationProvider.getApplicationContext()

    private fun attachedPlugin(): FlutterTtsPlugin {
        val binding = mock(FlutterPlugin.FlutterPluginBinding::class.java)
        `when`(binding.applicationContext).thenReturn(context as Context)
        `when`(binding.binaryMessenger).thenReturn(mock(BinaryMessenger::class.java))
        val plugin = FlutterTtsPlugin()
        plugin.onAttachedToEngine(binding)
        return plugin
    }

    private fun ttsOf(plugin: FlutterTtsPlugin): TextToSpeech? {
        val field = FlutterTtsPlugin::class.java.getDeclaredField("tts")
        field.isAccessible = true
        return field.get(plugin) as TextToSpeech?
    }

    @Test
    fun onAttachedToEngine_doesNotConnectToTheTtsService() {
        val plugin = attachedPlugin()

        assertNull("TextToSpeech must not be created when the engine starts", ttsOf(plugin))
        assertNull(ShadowTextToSpeech.getLastTextToSpeechInstance())
    }

    @Test
    fun firstMethodCall_createsTextToSpeech() {
        val plugin = attachedPlugin()

        plugin.onMethodCall(MethodCall("getLanguages", null), mock(MethodChannel.Result::class.java))

        assertNotNull(ttsOf(plugin))
        assertNotNull(ShadowTextToSpeech.getLastTextToSpeechInstance())
    }
}
