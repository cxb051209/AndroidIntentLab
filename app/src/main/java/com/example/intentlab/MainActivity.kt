package com.example.intentlab

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.intentlab.databinding.ActivityMainBinding

/**
 * 实验入口页：显式 Intent 的直观示例。
 * 通过 startActivity(Intent(this, XxxActivity::class.java)) 指定目标组件。
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.cardLab1.setOnClickListener {
            // 显式 Intent：直接指定要启动的 Activity 类
            startActivity(Intent(this, PhotoPickerActivity::class.java))
        }

        binding.cardLab2.setOnClickListener {
            startActivity(Intent(this, IntentToolboxActivity::class.java))
        }
    }
}
