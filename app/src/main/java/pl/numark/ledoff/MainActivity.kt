package pl.numark.ledoff

import android.app.Activity
import android.media.midi.MidiDevice
import android.media.midi.MidiDeviceInfo
import android.media.midi.MidiInputPort
import android.media.midi.MidiManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.io.IOException

class MainActivity : Activity() {
    private lateinit var midiManager: MidiManager
    private lateinit var status: TextView
    private lateinit var deviceList: LinearLayout
    private val openDevices = mutableListOf<MidiDevice>()
    private var selectedPort: MidiInputPort? = null
    private var selectedLabel: String = ""

    // Reported by Mixtrack Platinum FX users as the Demo Mode exit SysEx.
    // This is community-reported, not an official Numark command.
    private val ledOffSysEx = byteArrayOf(
        0xF0.toByte(), 0x00, 0x20, 0x7F, 0x04, 0x01,
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0xF7.toByte()
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        midiManager = getSystemService(MIDI_SERVICE) as MidiManager

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
        }
        val title = TextView(this).apply {
            text = "NUMARK LED OFF"
            textSize = 25f
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "Podłącz Numark przez USB OTG i naciśnij Skanuj."
            textSize = 16f
            setPadding(0, 24, 0, 16)
        }
        val scan = Button(this).apply {
            text = "Skanuj urządzenia MIDI"
            setOnClickListener { scanDevices() }
        }
        val send = Button(this).apply {
            text = "WYŚLIJ LED OFF"
            textSize = 18f
            setOnClickListener { sendLedOff() }
        }
        val note = TextView(this).apply {
            text = "Wysyła jeden komunikat SysEx do wybranego portu MIDI IN kontrolera. Komenda jest zgłaszana przez użytkowników Platinum FX; Numark nie publikuje jej jako oficjalnej funkcji."
            textSize = 13f
            setPadding(0, 16, 0, 16)
        }
        deviceList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val scroll = ScrollView(this).apply { addView(deviceList) }
        root.addView(title)
        root.addView(status)
        root.addView(scan)
        root.addView(send)
        root.addView(note)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        scanDevices()
    }

    private fun scanDevices() {
        selectedPort?.close()
        selectedPort = null
        openDevices.forEach { try { it.close() } catch (_: Exception) {} }
        openDevices.clear()
        deviceList.removeAllViews()

        val devices = midiManager.devices
        if (devices.isEmpty()) {
            status.text = "Android nie widzi urządzenia MIDI. Sprawdź kabel OTG, zasilanie i zamknij WaveCoreDJ."
            return
        }
        status.text = "Znaleziono ${devices.size} urządzeń MIDI. Wybierz wejście MIDI kontrolera."
        devices.forEach { info ->
            val props = info.properties
            val name = props.getString(MidiDeviceInfo.PROPERTY_NAME)
                ?: props.getString(MidiDeviceInfo.PROPERTY_PRODUCT)
                ?: "Urządzenie MIDI ${info.id}"
            val inputPorts = info.ports.filter { it.type == MidiDeviceInfo.PortInfo.TYPE_INPUT }
            val outputPorts = info.ports.filter { it.type == MidiDeviceInfo.PortInfo.TYPE_OUTPUT }
            val header = TextView(this).apply {
                text = "$name\nPorty wejściowe urządzenia: ${inputPorts.size}; wyjściowe: ${outputPorts.size}"
                textSize = 15f
                setPadding(8, 18, 8, 8)
            }
            deviceList.addView(header)
            if (inputPorts.isEmpty()) {
                deviceList.addView(TextView(this).apply {
                    text = "Brak portu MIDI IN urządzenia. Nie można wysłać komunikatu."
                    setPadding(8, 4, 8, 8)
                })
            } else {
                inputPorts.forEach { portInfo ->
                    val button = Button(this).apply {
                        text = "Wybierz: ${portInfo.name.ifBlank { "MIDI IN ${portInfo.portNumber}" }}"
                        setOnClickListener { openForSending(info, portInfo.portNumber, name) }
                    }
                    deviceList.addView(button)
                }
            }
        }
    }

    private fun openForSending(info: MidiDeviceInfo, portNumber: Int, name: String) {
        status.text = "Otwieranie portu MIDI w $name…"
        midiManager.openDevice(info, { device ->
            if (device == null) {
                status.text = "Nie udało się otworzyć urządzenia MIDI. Zamknij inne aplikacje korzystające z Numarka i spróbuj ponownie."
                return@openDevice
            }
            openDevices.add(device)
            val port = device.openInputPort(portNumber)
            if (port == null) {
                status.text = "Nie udało się otworzyć wejścia MIDI. Wybierz inny port."
                return@openDevice
            }
            selectedPort?.close()
            selectedPort = port
            selectedLabel = name
            status.text = "Gotowe: $name. Naciśnij WYŚLIJ LED OFF jeden raz."
        }, Handler(Looper.getMainLooper()))
    }

    private fun sendLedOff() {
        val port = selectedPort
        if (port == null) {
            status.text = "Najpierw zeskanuj urządzenia i wybierz port MIDI IN Numarka."
            return
        }
        try {
            port.send(ledOffSysEx, 0, ledOffSysEx.size)
            status.text = "Wysłano SysEx do $selectedLabel. Sprawdź, czy miganie ustało."
        } catch (e: IOException) {
            status.text = "Błąd wysyłania MIDI: ${e.message ?: "nieznany błąd"}"
        } catch (e: Exception) {
            status.text = "Nie udało się wysłać: ${e.message ?: e.javaClass.simpleName}"
        }
    }

    override fun onDestroy() {
        selectedPort?.close()
        openDevices.forEach { try { it.close() } catch (_: Exception) {} }
        super.onDestroy()
    }
}
