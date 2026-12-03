package com.example.intentlab

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.intentlab.databinding.ActivityIntentToolboxBinding

/**
 * 实验二：使用隐式 Intent 调用系统应用
 *
 * 每个功能都体现了 Intent 四大组成部分的组合：
 * - Action：要执行的动作（ACTION_VIEW / ACTION_DIAL / ACTION_SENDTO ...）
 * - Data  ：操作对象，以 URI 表示（https: / tel: / smsto: / geo: / mailto:）
 * - Category：附加类别（浏览器常用 BROWSABLE）
 * - MIME  ：数据类型（分享文本用 text/plain）
 *
 * 统一通过 safeStart() 做两件事：
 * 1. resolveActivity() 预先判断是否存在可处理的应用，避免崩溃；
 * 2. try/catch 兜底 ActivityNotFoundException，处理目标应用缺失的异常。
 */
class IntentToolboxActivity : AppCompatActivity() {

    private lateinit var binding: ActivityIntentToolboxBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIntentToolboxBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnOpenWeb.setOnClickListener { openWeb() }
        binding.btnOpenDial.setOnClickListener { openDial() }
        binding.btnEditSms.setOnClickListener { editSms() }
        binding.btnOpenMap.setOnClickListener { openMap() }
        binding.btnEditEmail.setOnClickListener { editEmail() }
        binding.btnShareText.setOnClickListener { shareText() }
        binding.btnOpenSettings.setOnClickListener { openSettings() }
    }

    /** 打开网页：Action=VIEW，Data=https URI */
    private fun openWeb() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://developer.android.com/guide/components/intents-filters"))
        intent.addCategory(Intent.CATEGORY_BROWSABLE)
        safeStart(intent)
    }

    /** 拨号：Action=DIAL，Data=tel URI，只填号码不直接拨打 */
    private fun openDial() {
        safeStart(Intent(Intent.ACTION_DIAL, Uri.parse("tel:10086")))
    }

    /** 短信：Action=SENDTO，Data=smsto URI，预填收件人与内容，不自动发送 */
    private fun editSms() {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:10086")).apply {
            putExtra("sms_body", "你好，这是通过隐式 Intent 预填的短信内容。")
        }
        safeStart(intent)
    }

    /** 地图：Action=VIEW，Data=geo URI，按经纬度+关键词搜索地点 */
    private fun openMap() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:39.9042,116.4074?q=天安门"))
        safeStart(intent)
    }

    /** 邮件：Action=SENDTO，Data=mailto URI，预填收件人/主题/正文，不自动发送 */
    private fun editEmail() {
        val to = "student@example.com"
        val subject = "Intent 实验作业"
        val body = "老师您好，这是通过隐式 Intent 预填的邮件正文。"

        // 方式一（更兼容）：把主题和正文按 RFC 6068 编码进 mailto URI 的查询参数。
        // 部分邮件应用不读 Intent extra，但会解析 URI 中的 subject/body。
        val mailto = Uri.parse("mailto:$to").buildUpon()
            .appendQueryParameter("subject", subject)
            .appendQueryParameter("body", body)
            .build()

        // 方式二（标准）：同时放入 Intent extra，覆盖 Gmail 等主流客户端。
        val intent = Intent(Intent.ACTION_SENDTO, mailto).apply {
            putExtra(Intent.EXTRA_EMAIL, arrayOf(to))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        // 用 Chooser 列出所有可处理的邮件应用；当前仅 Gmail 时仍会进入 Gmail。
        // 注意：Chooser 本身总能被系统解析，所以先检查原始 Intent 是否有应用接收。
        if (intent.resolveActivity(packageManager) != null) {
            startActivity(Intent.createChooser(intent, "选择邮件应用"))
        } else {
            Toast.makeText(this, getString(R.string.toast_no_app), Toast.LENGTH_SHORT).show()
        }
    }

    /** 分享文本：Action=SEND，MIME=text/plain，用 createChooser 展示选择器 */
    private fun shareText() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "分享")
            putExtra(Intent.EXTRA_TEXT, "我在学习 Android Intent，这是分享的文本内容。")
        }
        // createChooser 始终弹出系统分享面板；在 Activity 中启动无需 FLAG_ACTIVITY_NEW_TASK
        safeStart(Intent.createChooser(intent, "分享文本到"))
    }

    /** 系统设置：Action=SETTINGS，进入设备设置主页 */
    private fun openSettings() {
        safeStart(Intent(Settings.ACTION_SETTINGS))
    }

    /**
     * 安全启动隐式 Intent：
     * - resolveActivity() 在 Android 11+ 依赖 manifest 中的 <queries> 声明；
     * - 即使检查通过，仍用 try/catch 兜底并发场景下的 ActivityNotFoundException。
     */
    private fun safeStart(intent: Intent) {
        try {
            if (intent.resolveActivity(packageManager) != null) {
                startActivity(intent)
            } else {
                Toast.makeText(this, getString(R.string.toast_no_app), Toast.LENGTH_SHORT).show()
            }
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, getString(R.string.toast_no_app), Toast.LENGTH_SHORT).show()
        }
    }
}
