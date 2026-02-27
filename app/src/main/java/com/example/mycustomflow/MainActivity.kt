package com.example.mycustomflow

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val textView = findViewById<TextView>(R.id.textView)

        lifecycleScope.launch {
            //1 averageOfLastThree
            flowOf(1, 2, 3, 4, 5).onEach { delay(1000) }.averageOfLastThree().collect {
                    Log.d(TAG, "AverageOfThree: $it")
                    textView.text = "AverageOfThree: $it"
                }

            //2 connectStrings
            flowOf("H", "E", "L", "L", "0").onEach { delay(1000) }.connectStrings().collect {
                    Log.d(TAG, it)
                    textView.text = it
                }

            //3 concatWith
            flowOf(1, 2, 3).onEach { delay(1000) }.concatWith(
                    flowOf(4, 5, 6), flowOf(7, 8, 9)
                ).collect {
                    Log.d(TAG, "concatWith: $it")
                    textView.text = "concatWith: $it"
                }

            //4 Operator
            val flow5 = flowOf(1, 2, 3)
            val flow6 = flowOf(4, 5, 6)
            (flow5 + flow6).onEach { delay(1000) }.collect {
                    Log.d(TAG, "plus: $it")
                    textView.text = "plus: $it"
                }

            //5 mapIndexed
            flow { repeat(3) { emit(it + 1) } }.onEach { delay(1000) }
                .mapIndexed { index, value -> index to value }.collect {
                    Log.d(TAG, "mapIndexed: $it")
                    textView.text = "mapIndexed: $it"
                }

            //6 skipUntil
            flowOf(1, 2, 3).onEach { delay(1000) }.skipUntil(flow {
                    delay(2500)
                }).collect {
                    Log.d(TAG, "skipUntil: $it")
                    textView.text = "skipUntil: $it"
                }
        }
    }

    companion object {
        private const val TAG = "MainActivity"
    }
}