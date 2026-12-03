package com.example.intentlab

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.intentlab.databinding.ActivityPhotoPickerBinding

/**
 * 实验一：Photo Picker 图片选择与预览
 *
 * 知识点：
 * 1. Activity Result API：以「契约 + 回调」取代旧的 startActivityForResult/onActivityResult。
 * 2. PickVisualMedia 契约：系统照片选择器，Android 13+ 为系统内置；
 *    低版本通过 androidx.activity + Google Play 服务向后兼容。
 * 3. URI 与媒体访问：返回的 content:// URI 由系统临时授权，无需申请
 *    READ_MEDIA_IMAGES / READ_EXTERNAL_STORAGE 运行时权限，更好保护隐私。
 * 4. 再次选择时直接更新 ImageView 内容，实现「重新选择」。
 */
class PhotoPickerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPhotoPickerBinding
    private var currentUri: Uri? = null

    /**
     * 注册图片选择契约。必须在 Activity 创建（STARTED 之前）阶段注册，
     * 因此作为属性初始化，而不是等到点击事件里再注册。
     */
    private val pickMedia = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri == null) {
            // 用户取消选择，保留原有预览
            Toast.makeText(this, getString(R.string.toast_no_image), Toast.LENGTH_SHORT).show()
            return@registerForActivityResult
        }

        currentUri = uri
        // 用 URI 直接预览：系统已随结果授予临时读取权限，无需申请存储权限，
        // 这正是 Photo Picker「隐私保护」机制的体现。
        runCatching {
            binding.imagePreview.setImageURI(uri)
            binding.imagePreview.visibility = android.view.View.VISIBLE
            binding.textPlaceholder.visibility = android.view.View.GONE
            binding.textStatus.setText(R.string.photo_selected)
            binding.textUri.text = getString(R.string.photo_uri_label) + uri.toString()
            binding.btnPick.setText(R.string.btn_repick_image)
        }.onFailure { e ->
            Toast.makeText(
                this,
                getString(R.string.toast_load_failed, e.message ?: "未知错误"),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPhotoPickerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnPick.setOnClickListener {
            // 启动系统照片选择器，只选择图片（ImageOnly）
            pickMedia.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
    }
}
