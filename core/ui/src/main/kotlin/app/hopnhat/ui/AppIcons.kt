package app.hopnhat.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/** Only the icons used by the app are included, keeping debug and release builds small. */
object AppIcons {
    object Outlined {
        val ArrowBack = icon("ArrowBack", "M19,12 H5 M12,5 L5,12 L12,19")
        val ArrowUpward = icon("ArrowUpward", "M12,20 V4 M5,11 L12,4 L19,11")
        val Search = icon("Search", "M15.5,15.5 L21,21 M18,10 A8,8 0,1 1,2,10 A8,8 0,1 1,18,10")
        val Inbox = icon("Inbox", "M3,4 H21 V20 H3 Z M3,13 H8 L10,16 H14 L16,13 H21")
        val CheckCircleOutline = icon("Tasks", "M22,11 V12 A10,10 0,1 1,16,3 M22,4 L12,14 L9,11")
        val Power = icon("Connections", "M8,2 V7 M16,2 V7 M6,7 H18 V11 A6,6 0,0 1,6,11 Z M12,17 V22")
        val Palette = icon("Appearance", "M12,3 A9,9 0,1 0,21,12 Q21,9 18,9 H16 Q13,9 14,12 Q15,15 12,15 Q10,15 10,13 M7,8 H7.1 M11,6 H11.1 M6,12 H6.1")
        val ExpandMore = icon("Expand", "M6,9 L12,15 L18,9")
        val ChevronRight = icon("Expand", "M9,6 L15,12 L9,18")
        val Image = icon("Photo", "M3,3 H21 V21 H3 Z M3,16 L8,11 L13,16 L17,12 L21,16 M8,7 H8.1")
        val Videocam = icon("Video", "M3,6 H16 V18 H3 Z M16,10 L22,6 V18 L16,14")
        val MusicNote = icon("Music", "M9,18 V5 L20,3 V16 M9,9 L20,7 M9,18 A3,2 0,1 1,3,18 A3,2 0,1 1,9,18 M20,16 A3,2 0,1 1,14,16 A3,2 0,1 1,20,16")
        val InsertDriveFile = icon("File", "M5,2 H14 L20,8 V22 H5 Z M14,2 V8 H20")
        val Description = icon("Document", "M5,2 H14 L20,8 V22 H5 Z M14,2 V8 H20 M8,13 H16 M8,17 H16")
        val LocationOn = icon("Location", "M20,10 Q20,16 12,22 Q4,16 4,10 A8,8 0,1 1,20,10 M15,10 A3,3 0,1 1,9,10 A3,3 0,1 1,15,10")
        val PersonOutline = icon("Contact", "M16,7 A4,4 0,1 1,8,7 A4,4 0,1 1,16,7 M4,22 V19 Q4,14 12,14 Q20,14 20,19 V22")
        val PlayCircle = icon("Play", "M22,12 A10,10 0,1 1,2,12 A10,10 0,1 1,22,12 M10,8 L16,12 L10,16 Z")
        val AttachFile = icon("Attach", "M21,11 L12,20 A6,6 0,0 1,4,12 L14,2 A4,4 0,0 1,20,8 L10,18 A2,2 0,0 1,7,15 L16,6")
    }

    private fun icon(name: String, path: String): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            addPath(PathParser().parsePathString(path).toNodes(), fill = null,
                stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
        }.build()
}
