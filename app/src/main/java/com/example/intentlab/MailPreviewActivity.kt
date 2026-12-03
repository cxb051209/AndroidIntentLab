package com.example.intentlab

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.intentlab.databinding.ActivityMailPreviewBinding

/**
 * 临时验证用 Activity（验证完可删除）。
 *
 * 声明为可接收 mailto: 的 ACTION_SENDTO，于是在「编辑邮件」弹出的 Chooser 中
 * 会多出一个 "Intent 验证器" 选项。选中后本页会把 Intent 携带的
 * 收件人 / 主题 / 正文原样显示出来，用于确认隐式 Intent 的预填数据是否正确。
 *
 * 注意：这是本地验证工具，不会真的发送邮件。
 */
class MailPreviewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMailPreviewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMailPreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Intent 验证器（不会发送邮件）"

        val intent: Intent = getIntent()
        val data: Uri? = intent.data

        // 收件人：优先取 EXTRA_EMAIL，其次从 mailto URI 解析
        val extraEmail = intent.getStringArrayExtra(Intent.EXTRA_EMAIL)?.joinToString(", ")
        val to = extraEmail?.takeIf { it.isNotBlank() }
            ?: data?.schemeSpecificPart?.takeIf { it.isNotBlank() }
            ?: "（无）"

        // 主题：优先取 EXTRA_SUBJECT，其次从 URI 的 subject 查询参数解析
        val subject = intent.getStringExtra(Intent.EXTRA_SUBJECT)
            ?: data?.getQueryParameter("subject")
            ?: "（无）"

        // 正文：优先取 EXTRA_TEXT，其次从 URI 的 body 查询参数解析
        val body = intent.getStringExtra(Intent.EXTRA_TEXT)
            ?: data?.getQueryParameter("body")
            ?: "（无）"

        binding.textTo.text = "收件人：$to"
        binding.textSubject.text = "主题：$subject"
        binding.textBody.text = "正文：$body"
        binding.textUri.text = "Data URI：$data"
        binding.textAction.text = "Action：${intent.action}"
    }
}
