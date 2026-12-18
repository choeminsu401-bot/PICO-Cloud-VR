package com.picocloudvr

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val executor = Executors.newSingleThreadExecutor()
    private val prefs by lazy { getSharedPreferences("host_settings", MODE_PRIVATE) }
    private lateinit var hostInput: EditText
    private lateinit var portInput: EditText
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 36, 28, 24)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        root.addView(TextView(this).apply {
            text = "PICO Cloud VR"
            textSize = 28f
        })

        root.addView(TextView(this).apply {
            text = "Windows VR 호스트 연결 설정"
            textSize = 16f
            setPadding(0, 12, 0, 24)
        })

        hostInput = EditText(this).apply {
            hint = "서버 주소 (예: 192.168.0.10)"
            setSingleLine(true)
            setText(prefs.getString("host", ""))
        }
        root.addView(hostInput, matchWidth())

        portInput = EditText(this).apply {
            hint = "포트 (예: 9943)"
            setSingleLine(true)
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setText(prefs.getString("port", "9943"))
        }
        root.addView(portInput, matchWidth())

        root.addView(Button(this).apply {
            text = "설정 저장"
            setOnClickListener { saveSettings() }
        }, matchWidth())

        root.addView(Button(this).apply {
            text = "네트워크 연결 테스트"
            setOnClickListener { testConnection() }
        }, matchWidth())

        status = TextView(this).apply {
            text = "상태: 서버 주소를 입력해 주세요."
            textSize = 16f
            setPadding(0, 20, 0, 12)
        }
        root.addView(status, matchWidth())

        root.addView(TextView(this).apply {
            text = "안내: 이 앱은 현재 주소 저장과 TCP 연결 확인용 초기 버전입니다. 클라우드 PC, GPU, SteamVR 또는 영상 스트리밍 기능은 아직 포함되어 있지 않습니다."
            textSize = 14f
        }, matchWidth())

        setContentView(root)
    }

    private fun matchWidth() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun saveSettings(): Pair<String, Int>? {
        val host = hostInput.text.toString().trim()
        val port = portInput.text.toString().trim().toIntOrNull()

        if (host.isBlank() || port == null || port !in 1..65535) {
            Toast.makeText(this, "서버 주소와 1~65535 사이의 포트를 확인해 주세요.", Toast.LENGTH_LONG).show()
            return null
        }

        prefs.edit().putString("host", host).putString("port", port.toString()).apply()
        Toast.makeText(this, "설정을 저장했어요.", Toast.LENGTH_SHORT).show()
        return host to port
    }

    private fun testConnection() {
        val settings = saveSettings() ?: return
        val (host, port) = settings
        status.text = "상태: 연결 확인 중..."

        executor.execute {
            val result = try {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(host, port), 4000)
                }
                "연결 성공: " + host + ":" + port + " 에 TCP 접속할 수 있습니다."
            } catch (e: Exception) {
                "연결 실패: 주소·포트·서버 실행 상태를 확인해 주세요. (" + e.javaClass.simpleName + ")"
            }

            runOnUiThread {
                status.text = "상태: " + result
            }
        }
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }
}
