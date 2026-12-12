package app.hopnhat.testing

import app.hopnhat.model.ChatMessage
import app.hopnhat.model.Conversation
import app.hopnhat.model.Platform

object DemoFixtures {
    val conversations = listOf(
        Conversation("tg-dev", Platform.TELEGRAM, "Nhóm Dev Android VN", "Hùng: ai dùng TDLib bản mới chưa?", "09:26", 566, 12),
        Conversation("tg-minh", Platform.TELEGRAM, "Minh Anh", "Tối nay 7h gặp ở chỗ cũ nhé", "09:12", 552, 1),
        Conversation("tg-tech", Platform.TELEGRAM, "Tech Daily", "Android có gì mới", "08:40", 520, 0),
        Conversation("tg-tuan", Platform.TELEGRAM, "Anh Tuấn", "Video · 0:42", "08:21", 501, 1),
        Conversation("tg-music", Platform.TELEGRAM, "Kênh Nhạc Chill", "lofi-chill-12.mp3 · 3:24", "07:55", 475, 0),
        Conversation("tg-saved", Platform.TELEGRAM, "Ghi chú của tôi", "ke-hoach-q1.pdf", "", -90, 0),
        Conversation("zl-mom", Platform.ZALO, "Mẹ", "Con ăn sáng chưa? Nhớ mặc ấm nha", "09:20", 560, 2),
        Conversation("zl-class", Platform.ZALO, "Lớp 12A3", "Lan: Ai đi họp lớp cuối tháng?", "08:55", 535, 5),
        Conversation("zl-sales", Platform.ZALO, "Phòng Kinh doanh", "Tệp: bao-gia-thang-12.xlsx", "08:33", 505, 0),
        Conversation("zl-dad", Platform.ZALO, "Bố", "Đã gửi 3 ảnh", "", -95, 0),
        Conversation("wa-david", Platform.WHATSAPP, "David Chen", "Invoice sent. Hóa đơn đã gửi", "09:05", 545, 1),
        Conversation("wa-ops", Platform.WHATSAPP, "Team Ops", "Anna: deploy done", "08:30", 510, 0),
        Conversation("ms-thao", Platform.MESSENGER, "Thảo Vy", "Ok cuối tuần mình đi nha", "08:10", 490, 0),
        Conversation("ms-travel", Platform.MESSENGER, "Phượt Tây Bắc", "Quân: đã đặt homestay rồi", "", -100, 3),
        Conversation("em-bill", Platform.EMAIL, "Hóa đơn điện", "Thông báo tiền điện tháng 12, hóa đơn đến hạn ngày 20", "07:42", 462, 1),
        Conversation("em-news", Platform.EMAIL, "Bản tin Tuần", "5 công cụ mã nguồn mở nên thử", "07:10", 430, 0),
    )

    val messages = conversations.flatMap { conversation ->
        if (conversation.id == "tg-minh") listOf(
            ChatMessage("m1", conversation.id, "Cảnh chiều qua nè", false, "IMAGE", "09:02"),
            ChatMessage("m2", conversation.id, "lofi-chill-12.mp3", true, "AUDIO", "09:05", durationLabel = "1:08 / 3:24"),
            ChatMessage("m3", conversation.id, "Video · 0:42", false, "VIDEO", "09:12"),
            ChatMessage("m4", conversation.id, "62% · 18 / 29 MB", true, "UPLOAD", "", transferProgress = 0.62f),
            ChatMessage("m5", conversation.id, "ke-hoach-q1.pdf", false, "FILE", "09:26"),
        ) else listOf(ChatMessage("m-${conversation.id}", conversation.id, conversation.preview, false, timeLabel = conversation.timeLabel))
    }
}
