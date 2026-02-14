package com.example.mysql

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity // تأكد من صحة هذا الاستيراد
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.sql.Connection
import java.sql.DriverManager

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState) // التصحيح هنا: استخدام super مباشرة
        setContentView(R.layout.activity_main)

        // ربط العناصر
        val etHost = findViewById<EditText>(R.id.etHost)
        val etPort = findViewById<EditText>(R.id.etPort)
        val etDbName = findViewById<EditText>(R.id.etDbName)
        val etUser = findViewById<EditText>(R.id.etUser)
        val etPass = findViewById<EditText>(R.id.etPass)
        val etResult = findViewById<EditText>(R.id.etResult)
        val btnTest = findViewById<Button>(R.id.btnTest)

        btnTest.setOnClickListener {
            etResult.setText("جاري محاولة الاتصال...")
            etResult.setTextColor(Color.GRAY)

            lifecycleScope.launch {
                val host = etHost.text.toString()
                val port = etPort.text.toString()
                val db = etDbName.text.toString()
                val user = etUser.text.toString()
                val pass = etPass.text.toString()

                val result = testCustomConnection(host, port, db, user, pass)

                etResult.setText(result.first)
                if (result.second) {
                    etResult.setTextColor(Color.parseColor("#4CAF50")) // أخضر للنجاح
                } else {
                    etResult.setTextColor(Color.RED) // أحمر للفشل
                }
            }
        }
    }

    private suspend fun testCustomConnection(h: String, p: String, db: String, u: String, pass: String): Pair<String, Boolean> {
        return withContext(Dispatchers.IO) {
            val dbUrl = "jdbc:mysql://$h:$p/$db?useSSL=false&allowPublicKeyRetrieval=true"
            try {
                Class.forName("com.mysql.jdbc.Driver")
                DriverManager.setLoginTimeout(5)
                val connection = DriverManager.getConnection(dbUrl, u, pass)
                val isValid = !connection.isClosed
                connection.close()
                Pair("✅ نجح الاتصال بالسيرفر!\nالمضيف: $h\nالقاعدة: $db", true)
            } catch (e: Exception) {
                Log.e("DB_ERROR", e.stackTraceToString())
                Pair("❌ فشل الاتصال:\n${e.localizedMessage ?: e.toString()}", false)
            }
        }
    }
}