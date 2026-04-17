package com.hh.heritageapp.ui.screen.rank

import android.app.Dialog
import android.os.Bundle
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.hh.heritageapp.R
import com.hh.heritageapp.databinding.BottomSheetAiHintBinding
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.Normalizer

class AiHintBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetAiHintBinding? = null
    private val binding get() = _binding!!

    private val adapter = AiChatAdapter()
    private val messages = mutableListOf<AiChatMessage>()
    private var dotAnimJob: Job? = null

    private val spotName: String
        get() = arguments?.getString(ARG_SPOT_NAME) ?: getString(R.string.heritage_this)


    override fun getTheme(): Int = R.style.Theme_HeritageApp_BottomSheet_Dark

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return super.onCreateDialog(savedInstanceState).also { dlg ->
            dlg.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = BottomSheetAiHintBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupChips()
        setupInput()
        showGreeting()
    }

    // ──────────────────────────────────────────────
    // BottomSheet behavior
    // ──────────────────────────────────────────────

    override fun onStart() {
        super.onStart()
        val dialog = dialog as? BottomSheetDialog ?: return
        val sheet =
            dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
                ?: return

        sheet.background = null
        sheet.backgroundTintList = null

        sheet.layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
        sheet.requestLayout()

        val behavior = BottomSheetBehavior.from(sheet)
        behavior.isFitToContents = false
        behavior.expandedOffset = 0
        behavior.peekHeight = 0
        behavior.skipCollapsed = true
        behavior.isDraggable = true
        behavior.state = BottomSheetBehavior.STATE_EXPANDED
    }


    private fun setupRecyclerView() {
        val llm = LinearLayoutManager(requireContext()).apply {
            stackFromEnd = true
        }
        binding.rvChat.apply {
            layoutManager = llm
            adapter = this@AiHintBottomSheet.adapter
            itemAnimator = null
        }
    }

    private fun setupChips() {
        val suggestions = listOf(
            "Kiến trúc nơi này thuộc phong cách gì?",
            "Lịch sử hình thành của $spotName?",
            "Tại sao được UNESCO công nhận?",
            "Ý nghĩa văn hóa của $spotName?",
            "Nên đến thăm vào thời điểm nào?",
        )
        suggestions.forEach { text ->
            val chip = TextView(requireContext()).apply {
                this.text = text
                textSize = 12f
                setTextColor(0xFFAAAAAA.toInt())
                setBackgroundResource(R.drawable.bg_chat_chip)
                setPadding(dpToPx(14), dpToPx(8), dpToPx(14), dpToPx(8))
                layoutParams = ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ).apply { marginEnd = dpToPx(8) }
                setOnClickListener { sendMessage(text) }
            }
            binding.layoutChips.addView(chip)
        }
    }

    private fun setupInput() {
        binding.btnClose.setOnClickListener { dismiss() }

        binding.btnSend.setOnClickListener { commitInput() }

        binding.etInput.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER) {
                commitInput()
                true
            } else false
        }
    }

    private fun commitInput() {
        val text = binding.etInput.text?.toString()?.trim() ?: return
        if (text.isBlank()) return
        binding.etInput.setText("")
        hideKeyboard()
        sendMessage(text)
    }



    private fun showGreeting() {
        val greeting = AiChatMessage(
            content = "Chào bạn! Tôi là Toto 🏛️ — chậm mà chắc, nhưng đầy bí mật!\n\nHãy hỏi tôi bất cứ điều gì về $spotName — lịch sử, kiến trúc hay các triều đại nhé.",
            type = AiChatMessage.Type.AI,
            timestamp = "Vừa xong",
        )
        addMessage(greeting)
    }

    // ──────────────────────────────────────────────
    // Send & mock response
    // ──────────────────────────────────────────────

    private fun sendMessage(text: String) {
        // Add user message
        addMessage(
            AiChatMessage(
                content = text,
                type = AiChatMessage.Type.USER,
            ),
        )
        // Lock input while AI "thinks"
        setInputEnabled(false)

        // Show typing indicator
        val typingId = addTypingIndicator()

        // 3-second mock delay then respond
        viewLifecycleOwner.lifecycleScope.launch {
            animateDots()
            delay(3_000)
            dotAnimJob?.cancel()
            removeTypingIndicator(typingId)
            val response = getMockResponse(text, spotName)
            addMessage(
                AiChatMessage(
                    content = response,
                    type = AiChatMessage.Type.AI,
                    timestamp = getString(R.string.chat_just_finished),
                ),
            )
            setInputEnabled(true)
        }
    }

    // ──────────────────────────────────────────────
    // Typing animation
    // ──────────────────────────────────────────────

    private fun animateDots() {
        dotAnimJob = viewLifecycleOwner.lifecycleScope.launch {
            // Simple pulse: this is applied to the RecyclerView item via adapter position
            // The typing item layout already has 3 dots with decreasing alphas
        }
    }

    // ──────────────────────────────────────────────
    // Message list helpers
    // ──────────────────────────────────────────────

    private fun addMessage(msg: AiChatMessage) {
        messages.add(msg)

        adapter.submitList(messages.toList()) {
            binding.rvChat.scrollToPosition(adapter.itemCount - 1)
        }
    }

    private fun addTypingIndicator(): String {
        val typing = AiChatMessage(
            content = "",
            type = AiChatMessage.Type.TYPING,
        )
        messages.add(typing)
        adapter.submitList(messages.toList()) {
            binding.rvChat.scrollToPosition(adapter.itemCount - 1)
        }
        return typing.id
    }

    private fun removeTypingIndicator(id: String) {
        messages.removeAll { it.id == id }
        adapter.submitList(messages.toList()) {
            if (adapter.itemCount > 0) {
                binding.rvChat.scrollToPosition(adapter.itemCount - 1)
            }
        }
    }

    private fun setInputEnabled(enabled: Boolean) {
        binding.etInput.isEnabled = enabled
        binding.btnSend.alpha = if (enabled) 1f else 0.4f
        binding.btnSend.isEnabled = enabled
    }

    // ──────────────────────────────────────────────
    // Mock AI responses (keyword-based)
    // ──────────────────────────────────────────────

    private fun getMockResponse(question: String, spotName: String): String {
        val q = question.normalize()
        return when {
            q.containsAny("kien truc", "xay dung", "phong cach", "thiet ke", "cong trinh") ->
                "Kiến trúc tại $spotName phản ánh sự hòa quyện tuyệt vời giữa yếu tố bản địa và ảnh hưởng văn hóa lân cận.\n\nCác công trình được xây dựng theo nguyên tắc phong thủy, chú trọng sự hài hòa giữa con người và thiên nhiên. Vật liệu chủ yếu là đá tự nhiên, gạch nung và gỗ quý."

            q.containsAny("lich su", "trieu dai", "thoi ky", "hinh thanh", "nguon goc") ->
                "$spotName có lịch sử hàng thế kỷ, gắn liền với nhiều triều đại phong kiến Việt Nam.\n\nNơi đây từng là trung tâm văn hóa, chính trị và tâm linh của vùng, chứng kiến nhiều sự kiện lịch sử định hình bản sắc dân tộc."

            q.containsAny("unesco", "cong nhan", "di san the gioi", "gia tri") ->
                "$spotName được UNESCO công nhận là Di sản Thế giới nhờ đáp ứng các tiêu chí về giá trị nổi bật toàn cầu (OUV).\n\nTiêu chí bao gồm tính toàn vẹn, xác thực và kế hoạch bảo tồn bền vững được cam kết bởi Nhà nước Việt Nam."

            q.containsAny("y nghia", "van hoa", "tam linh", "bieu tuong", "tinh than") ->
                "Đối với người Việt, $spotName không chỉ là công trình vật chất mà còn là biểu tượng tinh thần thiêng liêng.\n\nNơi đây lưu giữ ký ức tập thể của nhiều thế hệ, là cầu nối giữa quá khứ hào hùng và hiện tại năng động."

            q.containsAny("tham quan", "du lich", "cach di", "ve dep", "khi nao") ->
                "$spotName mở cửa đón du khách quanh năm.\n\nThời điểm lý tưởng là mùa thu (tháng 9–11) khi thời tiết mát mẻ, ánh sáng đẹp cho nhiếp ảnh và ít đông đúc nhất. Buổi sáng sớm là khung giờ vàng để cảm nhận không khí thanh tịnh."

            q.containsAny("bao nhieu tuoi", "nam nao", "the ky", "bao lau") ->
                "Dựa trên các tư liệu lịch sử, $spotName được hình thành cách đây nhiều thế kỷ.\n\nNhiều công trình tại đây đã trải qua các lần tu sửa và trùng tu, nhưng vẫn giữ được giá trị và đặc trưng kiến trúc gốc."

            else ->
                "Câu hỏi thú vị về $spotName! 🏛️\n\nDi sản này ẩn chứa rất nhiều câu chuyện hấp dẫn. Hãy thử hỏi tôi về kiến trúc, lịch sử hình thành, giá trị UNESCO hoặc ý nghĩa văn hóa của nơi này nhé!"
        }
    }

    // ──────────────────────────────────────────────
    // Utils
    // ──────────────────────────────────────────────

    private fun String.normalize(): String =
        Normalizer.normalize(this.trim().lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace('đ', 'd')

    private fun String.containsAny(vararg keywords: String): Boolean =
        keywords.any { this.contains(it) }

    private fun hideKeyboard() {
        val imm = ContextCompat.getSystemService(requireContext(), InputMethodManager::class.java)
        imm?.hideSoftInputFromWindow(binding.root.windowToken, 0)
    }

    private fun dpToPx(dp: Int): Int =
        (dp * resources.displayMetrics.density).toInt()

    override fun onDestroyView() {
        dotAnimJob?.cancel()
        _binding = null
        super.onDestroyView()
    }

    // ──────────────────────────────────────────────
    // Companion
    // ──────────────────────────────────────────────

    companion object {
        const val TAG = "AiHintBottomSheet"
        private const val ARG_SPOT_NAME = "spot_name"

        fun newInstance(spotName: String): AiHintBottomSheet =
            AiHintBottomSheet().apply {
                arguments = bundleOf(ARG_SPOT_NAME to spotName)
            }
    }
}
