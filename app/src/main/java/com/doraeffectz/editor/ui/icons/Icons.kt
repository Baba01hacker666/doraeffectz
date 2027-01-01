package com.doraeffectz.editor.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Doraeffectz line-icon set. Hand-built 24dp stroke glyphs used instead of the
 * Material icon font so the chrome keeps a quiet, monochrome studio look.
 */
private fun lineIcon(vararg paths: String): ImageVector {
    val builder = ImageVector.Builder(
        name = "DoraeffectzIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    )
    paths.forEach { data ->
        builder.addPath(
            pathData = addPathNodes(data),
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.6f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }
    return builder.build()
}

object Icons {
    val Default: DoraeffectzIcons = DoraeffectzIcons
    val Filled: DoraeffectzIcons = DoraeffectzIcons
    val Outlined: DoraeffectzIcons = DoraeffectzIcons
    val AutoMirrored: AutoMirroredIcons = AutoMirroredIcons
}

object AutoMirroredIcons {
    val Filled: DoraeffectzIcons = DoraeffectzIcons
}

object DoraeffectzIcons {
    val AcUnit: ImageVector by lazy { lineIcon("M12 3L12 21", "M4 7L20 17", "M4 17L20 7", "M9 4L12 7", "M15 4L12 7", "M9 20L12 17", "M15 20L12 17") }
    val Add: ImageVector by lazy { lineIcon("M12 5L12 19", "M5 12L19 12") }
    val AddPhotoAlternate: ImageVector by lazy { lineIcon("M5 5H19A1 1 0 0 1 20 6V18A1 1 0 0 1 19 19H5A1 1 0 0 1 4 18V6A1 1 0 0 1 5 5Z", "M7.2 10a1.3 1.3 0 1 0 2.6 0a1.3 1.3 0 1 0 -2.6 0Z", "M5 17L10 12L14 16L17 13L20 17", "M18 4L18 8", "M16 6L20 6") }
    val Adjust: ImageVector by lazy { lineIcon("M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z", "M12 3.5L12 20.5") }
    val Analytics: ImageVector by lazy { lineIcon("M4 19L4 5", "M4 19L20 19", "M8 15L12 10", "M12 10L16 13", "M16 13L20 7") }
    val Archive: ImageVector by lazy { lineIcon("M4 4H20A1 1 0 0 1 21 5V8A1 1 0 0 1 20 9H4A1 1 0 0 1 3 8V5A1 1 0 0 1 4 4Z", "M6 9H18A1 1 0 0 1 19 10V20A1 1 0 0 1 18 21H6A1 1 0 0 1 5 20V10A1 1 0 0 1 6 9Z", "M9 13L15 13", "M9 16L13 16") }
    val ArrowBack: ImageVector by lazy { lineIcon("M19 12L5 12", "M11 6L5 12L11 18") }
    val ArrowDownward: ImageVector by lazy { lineIcon("M12 5L12 19", "M6 13L12 19L18 13") }
    val ArrowDropDown: ImageVector by lazy { lineIcon("M7 10L12 15L17 10") }
    val ArrowForward: ImageVector by lazy { lineIcon("M5 12L19 12", "M13 6L19 12L13 18") }
    val ArrowUpward: ImageVector by lazy { lineIcon("M12 19L12 5", "M6 11L12 5L18 11") }
    val AspectRatio: ImageVector by lazy { lineIcon("M4 5H20A1 1 0 0 1 21 6V18A1 1 0 0 1 20 19H4A1 1 0 0 1 3 18V6A1 1 0 0 1 4 5Z", "M7 9L7 12", "M7 9L10 9", "M17 15L17 12", "M17 15L14 15") }
    val AutoAwesome: ImageVector by lazy { lineIcon("M12 4L14 10", "M14 10L20 12", "M20 12L14 14", "M14 14L12 20", "M12 20L10 14", "M10 14L4 12", "M4 12L10 10", "M10 10L12 4") }
    val AutoAwesomeMosaic: ImageVector by lazy { lineIcon("M3 3h7v8h-7Z", "M3 14h7v7h-7Z", "M13 3h8v5h-8Z", "M13 11h8v10h-8Z") }
    val AutoFixHigh: ImageVector by lazy { lineIcon("M12 3L12 9", "M9 6L15 6", "M6 11L18 17", "M18 11L6 17", "M18 5a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z", "M4 18a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z") }
    val AutoMode: ImageVector by lazy { lineIcon("M12 4L14 10L20 12L14 14L12 20L10 14L4 12L10 10L12 4", "M18 5a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z") }
    val AutoStories: ImageVector by lazy { lineIcon("M4 5L10 6L12 8L14 6L20 5L20 18L14 18L12 20L10 18L4 18L4 5", "M12 8L12 20") }
    val Autorenew: ImageVector by lazy { lineIcon("M19 8L17 5L12 4L7 6L4 11", "M19 4L19 8L15 8", "M5 16L7 19L12 20L17 18L20 13", "M5 20L5 16L9 16") }
    val Backup: ImageVector by lazy { lineIcon("M6 20L6 8L12 3L18 8L18 20", "M12 20L12 11", "M9 14L12 11L15 14") }
    val BlurCircular: ImageVector by lazy { lineIcon("M4 12a8 8 0 1 0 16 0a8 8 0 1 0 -16 0Z", "M8 12a4 4 0 1 0 8 0a4 4 0 1 0 -8 0Z", "M11 12a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z") }
    val BlurLinear: ImageVector by lazy { lineIcon("M4 8L20 8", "M4 12L20 12", "M4 16L20 16", "M3 8a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z", "M3 16a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z") }
    val BlurOn: ImageVector by lazy { lineIcon("M4 12a8 8 0 1 0 16 0a8 8 0 1 0 -16 0Z", "M8 12a4 4 0 1 0 8 0a4 4 0 1 0 -8 0Z") }
    val Bookmark: ImageVector by lazy { lineIcon("M6 3L18 3L18 21L12 17L6 21L6 3") }
    val BookmarkAdd: ImageVector by lazy { lineIcon("M6 3L18 3L18 21L12 17L6 21L6 3", "M12 7L12 13", "M9 10L15 10") }
    val BookmarkAdded: ImageVector by lazy { lineIcon("M6 3L18 3L18 21L12 17L6 21L6 3", "M8 10L11 13L16 7") }
    val BookmarkBorder: ImageVector by lazy { lineIcon("M6 3L18 3L18 21L12 17L6 21L6 3") }
    val Bookmarks: ImageVector by lazy { lineIcon("M7 5L17 5L17 20L12 17L7 20L7 5", "M4 8L4 21", "M20 8L20 21") }
    val BrokenImage: ImageVector by lazy { lineIcon("M5 5H19A1 1 0 0 1 20 6V18A1 1 0 0 1 19 19H5A1 1 0 0 1 4 18V6A1 1 0 0 1 5 5Z", "M4 19L9 12", "M9 12L13 17", "M13 17L17 10", "M17 10L20 14", "M6.8 9a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0Z") }
    val BugReport: ImageVector by lazy { lineIcon("M12 6H12A4 4 0 0 1 16 10V15A4 4 0 0 1 12 19H12A4 4 0 0 1 8 15V10A4 4 0 0 1 12 6Z", "M12 6L12 2", "M6 10L3 8", "M18 10L21 8", "M6 14L2 14", "M18 14L22 14", "M7 19L4 21", "M17 19L20 21") }
    val Build: ImageVector by lazy { lineIcon("M9 12a3 3 0 1 0 6 0a3 3 0 1 0 -6 0Z", "M12 3L13 6L16 5L18 8L17 11L20 12L19 15L16 16L15 19L12 18L9 20L7 17L4 16L5 13L3 11L6 8L8 6L12 3") }
    val CallSplit: ImageVector by lazy { lineIcon("M12 3L12 10", "M6 21L6 15L12 10", "M18 21L18 15L12 10", "M9 6L12 3L15 6", "M15 18L18 21L21 18", "M3 18L6 21L9 18") }
    val CameraAlt: ImageVector by lazy { lineIcon("M5 7H19A2 2 0 0 1 21 9V18A2 2 0 0 1 19 20H5A2 2 0 0 1 3 18V9A2 2 0 0 1 5 7Z", "M8 13a4 4 0 1 0 8 0a4 4 0 1 0 -8 0Z", "M8 7L10 4L14 4L16 7") }
    val CameraRoll: ImageVector by lazy { lineIcon("M5 6H19A1 1 0 0 1 20 7V17A1 1 0 0 1 19 18H5A1 1 0 0 1 4 17V7A1 1 0 0 1 5 6Z", "M8 6L8 18", "M12 6L12 18", "M16 6L16 18", "M4 11L20 11") }
    val Campaign: ImageVector by lazy { lineIcon("M4 10L4 14L8 14L12 19L12 5L8 10L4 10", "M16 9L18 12L16 15", "M19 6L22 12L19 18") }
    val Cancel: ImageVector by lazy { lineIcon("M6 6L18 18", "M18 6L6 18") }
    val Check: ImageVector by lazy { lineIcon("M5 12L9.5 16.5L19 7") }
    val CheckCircle: ImageVector by lazy { lineIcon("M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z", "M8 12L11 15L16 9") }
    val ChevronRight: ImageVector by lazy { lineIcon("M9 6L15 12L9 18") }
    val CinematicBlur: ImageVector by lazy { lineIcon("M4 12a8 8 0 1 0 16 0a8 8 0 1 0 -16 0Z", "M9 12a3 3 0 1 0 6 0a3 3 0 1 0 -6 0Z", "M12 4L12 9", "M12 15L12 20") }
    val Circle: ImageVector by lazy { lineIcon("M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z") }
    val CleaningServices: ImageVector by lazy { lineIcon("M6 20L18 20L18 15L6 15L6 20", "M8 15L8 10", "M16 15L16 10", "M12 3L12 10", "M8 10L16 10") }
    val Clear: ImageVector by lazy { lineIcon("M6 6L18 18", "M18 6L6 18") }
    val Close: ImageVector by lazy { lineIcon("M6 6L18 18", "M18 6L6 18") }
    val ClosedCaption: ImageVector by lazy { lineIcon("M5 5H19A2 2 0 0 1 21 7V17A2 2 0 0 1 19 19H5A2 2 0 0 1 3 17V7A2 2 0 0 1 5 5Z", "M10 10L8 9L6 11L6 14L8 15L10 14", "M18 10L16 9L14 11L14 14L16 15L18 14") }
    val Cloud: ImageVector by lazy { lineIcon("M7 18L5 16L5 12L7 9L10 9L12 5L16 5L19 8L19 12L17 15L17 18L7 18") }
    val CloudOff: ImageVector by lazy { lineIcon("M7 18L5 16L5 12L7 9L10 9L12 5L16 5L19 8L19 12L17 15L17 18", "M3 3L21 21") }
    val CloudSync: ImageVector by lazy { lineIcon("M7 18L5 16L5 12L7 9L10 9L12 5L16 5L19 8L19 12L17 15", "M12 15L12 21", "M9 18L12 21L15 18", "M9 11L12 8L15 11") }
    val Code: ImageVector by lazy { lineIcon("M8 7L3 12L8 17", "M16 7L21 12L16 17", "M14 5L10 19") }
    val CollectionsBookmark: ImageVector by lazy { lineIcon("M5 4H19A1 1 0 0 1 20 5V19A1 1 0 0 1 19 20H5A1 1 0 0 1 4 19V5A1 1 0 0 1 5 4Z", "M8 4L8 12L11 10L14 12L14 4") }
    val ColorLens: ImageVector by lazy { lineIcon("M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z", "M8.8 9a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0Z", "M12.8 9a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0Z", "M7.8 13a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0Z", "M13.8 13a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0Z") }
    val Colorize: ImageVector by lazy { lineIcon("M5 19L5 15L15 5L19 9L9 19L5 19", "M13 7L17 11", "M3.5 5a1.5 1.5 0 1 0 3.0 0a1.5 1.5 0 1 0 -3.0 0Z") }
    val Compare: ImageVector by lazy { lineIcon("M3 4h8v16h-8Z", "M13 4h8v16h-8Z", "M7 8L7 16", "M17 8L17 16") }
    val Compress: ImageVector by lazy { lineIcon("M4 4L20 4", "M4 20L20 20", "M8 9L12 5L16 9", "M8 15L12 19L16 15") }
    val Computer: ImageVector by lazy { lineIcon("M3 4h18v12h-18Z", "M8 20L16 20", "M12 16L12 20") }
    val ContentCopy: ImageVector by lazy { lineIcon("M9 8H18A1 1 0 0 1 19 9V19A1 1 0 0 1 18 20H9A1 1 0 0 1 8 19V9A1 1 0 0 1 9 8Z", "M16 8L16 4L5 4L5 16L8 16") }
    val ContentCut: ImageVector by lazy { lineIcon("M4.5 7a2.5 2.5 0 1 0 5.0 0a2.5 2.5 0 1 0 -5.0 0Z", "M4.5 17a2.5 2.5 0 1 0 5.0 0a2.5 2.5 0 1 0 -5.0 0Z", "M9 8L20 17", "M9 16L20 7") }
    val ContentPaste: ImageVector by lazy { lineIcon("M6 5H18A1 1 0 0 1 19 6V20A1 1 0 0 1 18 21H6A1 1 0 0 1 5 20V6A1 1 0 0 1 6 5Z", "M9 3h6v4h-6Z", "M8 12L16 12", "M8 16L14 16") }
    val Contrast: ImageVector by lazy { lineIcon("M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z", "M12 3.5L12 20.5", "M12 3.5L18 6L20.5 12L18 18L12 20.5") }
    val Copyright: ImageVector by lazy { lineIcon("M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z", "M15 10L13 8L10 9L9 12L10 15L13 16L15 14") }
    val Crop: ImageVector by lazy { lineIcon("M6 3L6 19L21 19", "M3 6L18 6L18 21") }
    val CropRotate: ImageVector by lazy { lineIcon("M6 6L18 6L18 18L6 18L6 6", "M3 9L6 6L9 9", "M15 15L18 18L15 21") }
    val CropSquare: ImageVector by lazy { lineIcon("M6 5H18A1 1 0 0 1 19 6V18A1 1 0 0 1 18 19H6A1 1 0 0 1 5 18V6A1 1 0 0 1 6 5Z") }
    val Cyclone: ImageVector by lazy { lineIcon("M10 12a2 2 0 1 0 4 0a2 2 0 1 0 -4 0Z", "M12 4L16 5L18 8L17 11", "M20 12L19 16L16 18L13 17", "M12 20L8 19L6 16L7 13", "M4 12L5 8L8 6L11 7") }
    val Dashboard: ImageVector by lazy { lineIcon("M3 3h7v7h-7Z", "M14 3h7v7h-7Z", "M3 14h7v7h-7Z", "M14 14h7v7h-7Z") }
    val DashboardCustomize: ImageVector by lazy { lineIcon("M3 3h7v7h-7Z", "M14 3h7v7h-7Z", "M3 14h7v7h-7Z", "M17.5 14L17.5 21", "M14 17.5L21 17.5") }
    val Deblur: ImageVector by lazy { lineIcon("M4 12a8 8 0 1 0 16 0a8 8 0 1 0 -16 0Z", "M8 12L16 12", "M12 8L12 16") }
    val Delete: ImageVector by lazy { lineIcon("M4 7L20 7", "M9 7L9 4", "M15 7L15 4", "M6 7L7 20L17 20L18 7", "M10 11L10 16", "M14 11L14 16") }
    val DeleteForever: ImageVector by lazy { lineIcon("M4 7L20 7", "M9 7L9 4", "M15 7L15 4", "M6 7L7 20L17 20L18 7", "M10 11L14 16", "M14 11L10 16") }
    val DeleteOutline: ImageVector by lazy { lineIcon("M4 7L20 7", "M9 7L9 4", "M15 7L15 4", "M6 7L7 20L17 20L18 7", "M10 11L10 16", "M14 11L14 16") }
    val DeleteSweep: ImageVector by lazy { lineIcon("M3 6L17 6", "M5 6L6 19L14 19L15 6", "M9 3L13 3", "M19 9L21 9", "M19 13L21 13") }
    val Description: ImageVector by lazy { lineIcon("M6 3L15 3L19 7L19 21L6 21L6 3", "M9 10L16 10", "M9 14L16 14", "M9 18L13 18") }
    val DesktopWindows: ImageVector by lazy { lineIcon("M3 4h18v12h-18Z", "M8 20L16 20", "M12 16L12 20", "M7 8L17 8") }
    val Download: ImageVector by lazy { lineIcon("M12 4L12 15", "M7 10L12 15L17 10", "M5 19L19 19") }
    val DragHandle: ImageVector by lazy { lineIcon("M7 9L17 9", "M7 15L17 15") }
    val Draw: ImageVector by lazy { lineIcon("M4 20L7 13L16 4L20 8L11 17L4 20", "M14 6L18 10") }
    val DynamicFeed: ImageVector by lazy { lineIcon("M3 5h12v10h-12Z", "M7 8L11 8", "M7 11L11 11", "M18 8L21 11L21 18L14 18L14 16", "M8 15L8 21L15 21") }
    val DynamicForm: ImageVector by lazy { lineIcon("M3 4h18v6h-18Z", "M3 14h18v6h-18Z", "M6 7L10 7", "M6 17L10 17") }
    val Edit: ImageVector by lazy { lineIcon("M4 20L5 15L16 4L20 8L9 19L4 20", "M14 6L18 10") }
    val EmojiEmotions: ImageVector by lazy { lineIcon("M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z", "M8 10a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z", "M14 10a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z", "M8 14L10 17L14 17L16 14") }
    val Equalizer: ImageVector by lazy { lineIcon("M6 4L6 20", "M12 8L12 20", "M18 5L18 20", "M4 15L8 15", "M10 11L14 11", "M16 13L20 13") }
    val Error: ImageVector by lazy { lineIcon("M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z", "M12 7L12 13", "M11 17a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z") }
    val ErrorOutline: ImageVector by lazy { lineIcon("M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z", "M12 7L12 13", "M11 17a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z") }
    val ExpandLess: ImageVector by lazy { lineIcon("M7 14L12 9L17 14") }
    val ExpandMore: ImageVector by lazy { lineIcon("M7 10L12 15L17 10") }
    val Extension: ImageVector by lazy { lineIcon("M4 8L8 8L8 5L10 3L13 5L13 8L20 8L20 12L17 12L17 15L13 20L10 17L10 12L4 12L4 8") }
    val Face: ImageVector by lazy { lineIcon("M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z", "M8 10a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z", "M14 10a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z", "M8 14L10 17L14 17L16 14") }
    val FastForward: ImageVector by lazy { lineIcon("M4 6L12 12L4 18L4 6", "M12 6L20 12L12 18L12 6") }
    val Favorite: ImageVector by lazy { lineIcon("M12 20L4 13L3 8L6 4L10 4L12 7L14 4L18 4L21 8L20 13L12 20") }
    val FiberManualRecord: ImageVector by lazy { lineIcon("M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z", "M7 12a5 5 0 1 0 10 0a5 5 0 1 0 -10 0Z") }
    val FileCopy: ImageVector by lazy { lineIcon("M9 8H18A1 1 0 0 1 19 9V19A1 1 0 0 1 18 20H9A1 1 0 0 1 8 19V9A1 1 0 0 1 9 8Z", "M16 8L16 4L5 4L5 16L8 16") }
    val FileDownload: ImageVector by lazy { lineIcon("M6 3L15 3L19 7L19 21L6 21L6 3", "M12 8L12 16", "M9 13L12 16L15 13") }
    val FileOpen: ImageVector by lazy { lineIcon("M4 7L4 20L18 20L21 10L8 10L4 20", "M4 7L8 7L8 4L16 4L16 10") }
    val FileUpload: ImageVector by lazy { lineIcon("M6 3L15 3L19 7L19 21L6 21L6 3", "M12 16L12 8", "M9 11L12 8L15 11") }
    val FilterList: ImageVector by lazy { lineIcon("M4 6L20 6", "M7 11L17 11", "M10 16L14 16") }
    val FilterVintage: ImageVector by lazy { lineIcon("M9 12a3 3 0 1 0 6 0a3 3 0 1 0 -6 0Z", "M9.5 6a2.5 2.5 0 1 0 5.0 0a2.5 2.5 0 1 0 -5.0 0Z", "M9.5 18a2.5 2.5 0 1 0 5.0 0a2.5 2.5 0 1 0 -5.0 0Z", "M3.5 12a2.5 2.5 0 1 0 5.0 0a2.5 2.5 0 1 0 -5.0 0Z", "M15.5 12a2.5 2.5 0 1 0 5.0 0a2.5 2.5 0 1 0 -5.0 0Z") }
    val Fingerprint: ImageVector by lazy { lineIcon("M5 12a7 7 0 1 0 14 0a7 7 0 1 0 -14 0Z", "M8 12a4 4 0 1 0 8 0a4 4 0 1 0 -8 0Z", "M11 12a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z", "M12 5L12 2", "M12 19L12 22") }
    val FitScreen: ImageVector by lazy { lineIcon("M3 4h18v16h-18Z", "M7 8L10 8", "M7 12L7 8", "M17 16L14 16", "M17 12L17 16") }
    val FlashOff: ImageVector by lazy { lineIcon("M13 3L5 13L11 13L9 21L19 10L13 10L13 3", "M3 3L21 21") }
    val FlashOn: ImageVector by lazy { lineIcon("M13 3L5 13L11 13L9 21L19 10L13 10L13 3") }
    val Flip: ImageVector by lazy { lineIcon("M4 8L8 4L16 4L20 8L20 16L16 20", "M12 3L12 21", "M8 12L4 12L4 16") }
    val FolderOpen: ImageVector by lazy { lineIcon("M3 7L3 20L19 20L22 10L7 10L3 20", "M3 7L3 4L10 4L12 7") }
    val FormatAlignCenter: ImageVector by lazy { lineIcon("M4 6L20 6", "M7 10L17 10", "M4 14L20 14", "M7 18L17 18") }
    val FormatAlignLeft: ImageVector by lazy { lineIcon("M4 6L20 6", "M4 10L14 10", "M4 14L20 14", "M4 18L14 18") }
    val FormatAlignRight: ImageVector by lazy { lineIcon("M4 6L20 6", "M10 10L20 10", "M4 14L20 14", "M10 18L20 18") }
    val Forward5: ImageVector by lazy { lineIcon("M19 12L16 7L10 6L5 10L5 15L10 19L16 18", "M12 9L10 11", "M10 11L10 15", "M10 11L14 11") }
    val Fullscreen: ImageVector by lazy { lineIcon("M4 9L4 4L9 4", "M15 4L20 4L20 9", "M20 15L20 20L15 20", "M9 20L4 20L4 15") }
    val FullscreenExit: ImageVector by lazy { lineIcon("M4 9L9 9L9 4", "M15 4L15 9L20 9", "M20 15L15 15L15 20", "M9 20L9 15L4 15") }
    val Gesture: ImageVector by lazy { lineIcon("M4 15L8 10L10 13L13 6L17 12L20 9") }
    val Gestures: ImageVector by lazy { lineIcon("M4 10L9 4L13 8L11 13L15 16L20 13", "M5 15a2 2 0 1 0 4 0a2 2 0 1 0 -4 0Z") }
    val GifBox: ImageVector by lazy { lineIcon("M5 5H19A2 2 0 0 1 21 7V17A2 2 0 0 1 19 19H5A2 2 0 0 1 3 17V7A2 2 0 0 1 5 5Z", "M10 10L8 9L6 11L6 14L8 15L10 14L10 12L8 12", "M12 9L14 9", "M13 9L13 15", "M14 15L16 15", "M16 9L16 15", "M18 9L18 15") }
    val GpsFixed: ImageVector by lazy { lineIcon("M5 12a7 7 0 1 0 14 0a7 7 0 1 0 -14 0Z", "M9.5 12a2.5 2.5 0 1 0 5.0 0a2.5 2.5 0 1 0 -5.0 0Z", "M12 2L12 5", "M12 19L12 22", "M2 12L5 12", "M19 12L22 12") }
    val Gradient: ImageVector by lazy { lineIcon("M5 4H19A1 1 0 0 1 20 5V19A1 1 0 0 1 19 20H5A1 1 0 0 1 4 19V5A1 1 0 0 1 5 4Z", "M4 12L20 12") }
    val GraphicEq: ImageVector by lazy { lineIcon("M4 10L4 14", "M8 6L8 18", "M12 3L12 21", "M16 7L16 17", "M20 10L20 14") }
    val GridOn: ImageVector by lazy { lineIcon("M5 4H19A1 1 0 0 1 20 5V19A1 1 0 0 1 19 20H5A1 1 0 0 1 4 19V5A1 1 0 0 1 5 4Z", "M4 9.3L20 9.3", "M4 14.6L20 14.6", "M9.3 4L9.3 20", "M14.6 4L14.6 20") }
    val GridView: ImageVector by lazy { lineIcon("M4.5 4H9.5A0.5 0.5 0 0 1 10 4.5V9.5A0.5 0.5 0 0 1 9.5 10H4.5A0.5 0.5 0 0 1 4 9.5V4.5A0.5 0.5 0 0 1 4.5 4Z", "M14.5 4H19.5A0.5 0.5 0 0 1 20 4.5V9.5A0.5 0.5 0 0 1 19.5 10H14.5A0.5 0.5 0 0 1 14 9.5V4.5A0.5 0.5 0 0 1 14.5 4Z", "M4.5 14H9.5A0.5 0.5 0 0 1 10 14.5V19.5A0.5 0.5 0 0 1 9.5 20H4.5A0.5 0.5 0 0 1 4 19.5V14.5A0.5 0.5 0 0 1 4.5 14Z", "M14.5 14H19.5A0.5 0.5 0 0 1 20 14.5V19.5A0.5 0.5 0 0 1 19.5 20H14.5A0.5 0.5 0 0 1 14 19.5V14.5A0.5 0.5 0 0 1 14.5 14Z") }
    val GroupWork: ImageVector by lazy { lineIcon("M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z", "M10 8a2 2 0 1 0 4 0a2 2 0 1 0 -4 0Z", "M6 15a2 2 0 1 0 4 0a2 2 0 1 0 -4 0Z", "M14 15a2 2 0 1 0 4 0a2 2 0 1 0 -4 0Z") }
    val Hd: ImageVector by lazy { lineIcon("M4 5H20A1 1 0 0 1 21 6V18A1 1 0 0 1 20 19H4A1 1 0 0 1 3 18V6A1 1 0 0 1 4 5Z", "M7 8L7 16", "M7 12L11 12", "M11 8L11 16", "M14 8L14 16", "M14 8L17 8", "M17 8L17 16", "M14 16L17 16") }
    val Hearing: ImageVector by lazy { lineIcon("M4 14L6 9L10 6L15 6L19 9L20 14L18 18L14 20", "M12 11L14 14", "M14 14L12 17") }
    val HideImage: ImageVector by lazy { lineIcon("M5 5H19A1 1 0 0 1 20 6V18A1 1 0 0 1 19 19H5A1 1 0 0 1 4 18V6A1 1 0 0 1 5 5Z", "M4 20L20 4", "M5 17L10 12L14 16L17 13L20 17") }
    val HighQuality: ImageVector by lazy { lineIcon("M6 5H18A2 2 0 0 1 20 7V17A2 2 0 0 1 18 19H6A2 2 0 0 1 4 17V7A2 2 0 0 1 6 5Z", "M8 12a4 4 0 1 0 8 0a4 4 0 1 0 -8 0Z", "M17 14L20 19") }
    val History: ImageVector by lazy { lineIcon("M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z", "M12 7L12 12L16 14", "M4 12L1 12L2.5 9", "M4 12L1 12L2.5 15") }
    val Image: ImageVector by lazy { lineIcon("M5 5H19A1 1 0 0 1 20 6V18A1 1 0 0 1 19 19H5A1 1 0 0 1 4 18V6A1 1 0 0 1 5 5Z", "M7.5 10a1.5 1.5 0 1 0 3.0 0a1.5 1.5 0 1 0 -3.0 0Z", "M5 17L10 12L14 16L17 13L20 17") }
    val ImportExport: ImageVector by lazy { lineIcon("M8 4L8 20", "M5 7L8 4L11 7", "M16 20L16 4", "M13 17L16 20L19 17") }
    val Info: ImageVector by lazy { lineIcon("M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z", "M12 11L12 17", "M11 7.5a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z") }
    val Insights: ImageVector by lazy { lineIcon("M4 19L4 5L20 5", "M7 15L11 11", "M11 11L14 14", "M14 14L19 8") }
    val Inventory2: ImageVector by lazy { lineIcon("M4 6L20 6L18 20L6 20L4 6", "M5.5 3H18.5A0.5 0.5 0 0 1 19 3.5V6.5A0.5 0.5 0 0 1 18.5 7H5.5A0.5 0.5 0 0 1 5 6.5V3.5A0.5 0.5 0 0 1 5.5 3Z", "M9 12L15 12") }
    val InvertColors: ImageVector by lazy { lineIcon("M4 12a8 8 0 1 0 16 0a8 8 0 1 0 -16 0Z", "M12 4L17 9L17 15L12 20L12 4") }
    val IosShare: ImageVector by lazy { lineIcon("M12 4L12 15", "M8 8L12 4L16 8", "M6 12L6 20L18 20L18 12") }
    val KeyboardArrowDown: ImageVector by lazy { lineIcon("M7 10L12 15L17 10") }
    val KeyboardArrowLeft: ImageVector by lazy { lineIcon("M14 7L9 12L14 17") }
    val KeyboardArrowRight: ImageVector by lazy { lineIcon("M10 7L15 12L10 17") }
    val KeyboardArrowUp: ImageVector by lazy { lineIcon("M7 14L12 9L17 14") }
    val Label: ImageVector by lazy { lineIcon("M3 12L9 4L20 4L20 15L12 21L3 12", "M14.5 8a1.5 1.5 0 1 0 3.0 0a1.5 1.5 0 1 0 -3.0 0Z") }
    val Layers: ImageVector by lazy { lineIcon("M12 3L21 8L12 13L3 8L12 3", "M3 12L12 17L21 12", "M3 16L12 21L21 16") }
    val LayersClear: ImageVector by lazy { lineIcon("M12 3L21 8L12 13L3 8L12 3", "M3 12L8 15", "M16 15L21 12", "M5 18L19 6") }
    val LensBlur: ImageVector by lazy { lineIcon("M4 12a8 8 0 1 0 16 0a8 8 0 1 0 -16 0Z", "M10 12a2 2 0 1 0 4 0a2 2 0 1 0 -4 0Z", "M12 4L12 6", "M12 18L12 20", "M4 12L6 12", "M18 12L20 12") }
    val LibraryAdd: ImageVector by lazy { lineIcon("M4 4h10v10h-10Z", "M9 7L9 11", "M7 9L11 9", "M18 9L22 12L18 15L18 9") }
    val LibraryMusic: ImageVector by lazy { lineIcon("M3 4h12v12h-12Z", "M9 7L9 13", "M6.0 13.5a1.5 1.5 0 1 0 3.0 0a1.5 1.5 0 1 0 -3.0 0Z", "M9 7L12 6", "M18 9L21 11L21 16") }
    val Link: ImageVector by lazy { lineIcon("M10 14L14 10", "M8 16L5 19L5 15L8 12L11 12", "M16 8L19 5L19 9L16 12L13 12") }
    val LinkOff: ImageVector by lazy { lineIcon("M10 14L14 10", "M8 16L5 19L5 15L8 12", "M16 8L19 5L19 9L16 12", "M4 4L20 20") }
    val LocalFireDepartment: ImageVector by lazy { lineIcon("M12 21L6 16L5 11L9 7L10 11L12 8L13 3L17 8L19 13L18 18L12 21") }
    val Lock: ImageVector by lazy { lineIcon("M6 10H18A1 1 0 0 1 19 11V20A1 1 0 0 1 18 21H6A1 1 0 0 1 5 20V11A1 1 0 0 1 6 10Z", "M8 10L8 6L12 3L16 6L16 10", "M10.5 15a1.5 1.5 0 1 0 3.0 0a1.5 1.5 0 1 0 -3.0 0Z", "M12 15L12 18") }
    val LockOpen: ImageVector by lazy { lineIcon("M6 10H18A1 1 0 0 1 19 11V20A1 1 0 0 1 18 21H6A1 1 0 0 1 5 20V11A1 1 0 0 1 6 10Z", "M8 10L8 5L12 3L16 5L16 7", "M10.5 15a1.5 1.5 0 1 0 3.0 0a1.5 1.5 0 1 0 -3.0 0Z", "M12 15L12 18") }
    val Memory: ImageVector by lazy { lineIcon("M6 6h12v12h-12Z", "M9 9h6v6h-6Z", "M9 2L9 6", "M15 2L15 6", "M9 18L9 22", "M15 18L15 22", "M2 9L6 9", "M2 15L6 15", "M18 9L22 9", "M18 15L22 15") }
    val Mic: ImageVector by lazy { lineIcon("M12 3H12A3 3 0 0 1 15 6V11A3 3 0 0 1 12 14H12A3 3 0 0 1 9 11V6A3 3 0 0 1 12 3Z", "M5 11L5 15L8 18L12 19L16 18L19 15L19 11", "M12 19L12 22", "M8 22L16 22") }
    val MoreHoriz: ImageVector by lazy { lineIcon("M3.5 12a1.5 1.5 0 1 0 3.0 0a1.5 1.5 0 1 0 -3.0 0Z", "M10.5 12a1.5 1.5 0 1 0 3.0 0a1.5 1.5 0 1 0 -3.0 0Z", "M17.5 12a1.5 1.5 0 1 0 3.0 0a1.5 1.5 0 1 0 -3.0 0Z") }
    val MoreVert: ImageVector by lazy { lineIcon("M10.5 5a1.5 1.5 0 1 0 3.0 0a1.5 1.5 0 1 0 -3.0 0Z", "M10.5 12a1.5 1.5 0 1 0 3.0 0a1.5 1.5 0 1 0 -3.0 0Z", "M10.5 19a1.5 1.5 0 1 0 3.0 0a1.5 1.5 0 1 0 -3.0 0Z") }
    val Movie: ImageVector by lazy { lineIcon("M4 5H20A1 1 0 0 1 21 6V18A1 1 0 0 1 20 19H4A1 1 0 0 1 3 18V6A1 1 0 0 1 4 5Z", "M3 9L21 9", "M7 5L7 9", "M12 5L12 9", "M17 5L17 9") }
    val MusicNote: ImageVector by lazy { lineIcon("M9 17L9 5L18 3L18 15", "M4.0 17a2.5 2.5 0 1 0 5.0 0a2.5 2.5 0 1 0 -5.0 0Z", "M13.0 15a2.5 2.5 0 1 0 5.0 0a2.5 2.5 0 1 0 -5.0 0Z") }
    val MyLocation: ImageVector by lazy { lineIcon("M6 12a6 6 0 1 0 12 0a6 6 0 1 0 -12 0Z", "M10 12a2 2 0 1 0 4 0a2 2 0 1 0 -4 0Z", "M12 2L12 5", "M12 19L12 22", "M2 12L5 12", "M19 12L22 12") }
    val NewReleases: ImageVector by lazy { lineIcon("M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z", "M12 7L12 13", "M11.2 16.5a0.8 0.8 0 1 0 1.6 0a0.8 0.8 0 1 0 -1.6 0Z") }
    val Notes: ImageVector by lazy { lineIcon("M5 6L19 6", "M5 11L19 11", "M5 16L14 16") }
    val NotificationsActive: ImageVector by lazy { lineIcon("M6 16L6 10L8 6L12 4L16 6L18 10L18 16L20 18L4 18L6 16", "M10 21L14 21", "M4 6L2 4", "M20 6L22 4") }
    val NotificationsOff: ImageVector by lazy { lineIcon("M6 16L6 10L8 6L12 4L16 6L18 10L18 16L20 18L4 18L6 16", "M10 21L14 21", "M3 3L21 21") }
    val Opacity: ImageVector by lazy { lineIcon("M4 12a8 8 0 1 0 16 0a8 8 0 1 0 -16 0Z", "M12 4L18 13L12 20L6 13L12 4") }
    val OpenInNew: ImageVector by lazy { lineIcon("M14 4L20 4L20 10", "M20 4L11 13", "M10 5L5 5L5 19L19 19L19 14") }
    val Palette: ImageVector by lazy { lineIcon("M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z", "M7.3 10a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0Z", "M10.8 8a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0Z", "M14.3 10a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0Z", "M12.8 14a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0 -2.4 0Z", "M12 20.5L12 16L15 16") }
    val Pause: ImageVector by lazy { lineIcon("M9 5L9 19", "M15 5L15 19") }
    val PendingActions: ImageVector by lazy { lineIcon("M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z", "M12 7L12 12L15 14", "M8 3L16 3") }
    val PermMedia: ImageVector by lazy { lineIcon("M5 7H19A1 1 0 0 1 20 8V19A1 1 0 0 1 19 20H5A1 1 0 0 1 4 19V8A1 1 0 0 1 5 7Z", "M4 7L4 4L14 4L14 7", "M7 11a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z", "M6 17L11 13L15 17") }
    val PersonOff: ImageVector by lazy { lineIcon("M9 7a3 3 0 1 0 6 0a3 3 0 1 0 -6 0Z", "M5 20L5 16L10 13L15 13L19 16L19 20", "M4 4L20 20") }
    val PhoneAndroid: ImageVector by lazy { lineIcon("M9 2H15A2 2 0 0 1 17 4V20A2 2 0 0 1 15 22H9A2 2 0 0 1 7 20V4A2 2 0 0 1 9 2Z", "M11 18L13 18", "M10 5L14 5") }
    val PhotoFilter: ImageVector by lazy { lineIcon("M8 12a4 4 0 1 0 8 0a4 4 0 1 0 -8 0Z", "M12 3L12 6", "M12 18L12 21", "M3 12L6 12", "M18 12L21 12") }
    val PhotoLibrary: ImageVector by lazy { lineIcon("M9 8H19A1 1 0 0 1 20 9V19A1 1 0 0 1 19 20H9A1 1 0 0 1 8 19V9A1 1 0 0 1 9 8Z", "M4 16L4 4L16 4", "M10 12a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z", "M9 18L13 14L17 18") }
    val PictureInPicture: ImageVector by lazy { lineIcon("M4 5H20A1 1 0 0 1 21 6V18A1 1 0 0 1 20 19H4A1 1 0 0 1 3 18V6A1 1 0 0 1 4 5Z", "M13 11H18A1 1 0 0 1 19 12V15A1 1 0 0 1 18 16H13A1 1 0 0 1 12 15V12A1 1 0 0 1 13 11Z") }
    val PlayArrow: ImageVector by lazy { lineIcon("M8 5L19 12L8 19L8 5") }
    val Preview: ImageVector by lazy { lineIcon("M5 5H19A2 2 0 0 1 21 7V17A2 2 0 0 1 19 19H5A2 2 0 0 1 3 17V7A2 2 0 0 1 5 5Z", "M10 9L15 12L10 15L10 9") }
    val PrivacyTip: ImageVector by lazy { lineIcon("M12 3L20 6L20 12L17 18L12 21L7 18L4 12L4 6L12 3", "M12 11L12 16", "M11.2 8a0.8 0.8 0 1 0 1.6 0a0.8 0.8 0 1 0 -1.6 0Z") }
    val RecordVoiceOver: ImageVector by lazy { lineIcon("M10 3H10A4 4 0 0 1 14 7V7A4 4 0 0 1 10 11H10A4 4 0 0 1 6 7V7A4 4 0 0 1 10 3Z", "M4 21L4 16L8 13L14 13L17 16L17 21", "M18 4L21 7L21 11L18 14") }
    val Redo: ImageVector by lazy { lineIcon("M20 10L16 6L10 6L5 10L5 15L9 19L15 19", "M20 6L20 10L16 10") }
    val Refresh: ImageVector by lazy { lineIcon("M20 8L17 5L12 5L7 8L5 12L5 15L8 19L13 20L18 18", "M20 4L20 8L16 8") }
    val Remove: ImageVector by lazy { lineIcon("M5 12L19 12") }
    val Repeat: ImageVector by lazy { lineIcon("M6 7L19 7L17 5", "M19 7L17 9", "M18 17L5 17L7 15", "M5 17L7 19") }
    val Replay5: ImageVector by lazy { lineIcon("M5 12L8 7L14 6L19 10L19 15L14 19L8 18", "M12 9L10 11", "M10 11L10 15", "M10 11L14 11") }
    val ReportProblem: ImageVector by lazy { lineIcon("M12 3L22 20L2 20L12 3", "M12 9L12 14", "M11.2 17a0.8 0.8 0 1 0 1.6 0a0.8 0.8 0 1 0 -1.6 0Z") }
    val Restore: ImageVector by lazy { lineIcon("M4 12L8 8L13 7L18 10L20 15L17 19L12 20L7 18", "M4 7L4 12L9 12") }
    val RestoreFromTrash: ImageVector by lazy { lineIcon("M4 7L20 7", "M9 7L9 4", "M15 7L15 4", "M6 7L7 20L17 20L18 7", "M12 17L12 10", "M9 13L12 10L15 13") }
    val RocketLaunch: ImageVector by lazy { lineIcon("M10 14L5 15L3 18L7 18", "M14 10L13 15L10 17L10 13", "M9 15L10 18L15 20L17 17L14 14", "M12.5 9a2.5 2.5 0 1 0 5.0 0a2.5 2.5 0 1 0 -5.0 0Z", "M6 18L3 21") }
    val RotateRight: ImageVector by lazy { lineIcon("M19 8L16 4L10 4L5 8L4 13L6 18L11 20L17 18L20 13", "M19 4L19 8L15 8") }
    val Save: ImageVector by lazy { lineIcon("M5 4L17 4L20 7L20 20L5 20L5 4", "M8 4H15A0 0 0 0 1 15 4V9A0 0 0 0 1 15 9H8A0 0 0 0 1 8 9V4A0 0 0 0 1 8 4Z", "M8 13H16A0 0 0 0 1 16 13V19A0 0 0 0 1 16 19H8A0 0 0 0 1 8 19V13A0 0 0 0 1 8 13Z") }
    val SaveAlt: ImageVector by lazy { lineIcon("M5 4L17 4L20 7L20 20L5 20L5 4", "M12 8L12 16", "M9 13L12 16L15 13") }
    val SaveAs: ImageVector by lazy { lineIcon("M5 4L16 4L20 8L20 13L5 13L5 4", "M8 20L21 20", "M15 16L20 11", "M18 9L21 12") }
    val Schedule: ImageVector by lazy { lineIcon("M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z", "M12 7L12 12L16 14") }
    val School: ImageVector by lazy { lineIcon("M2 9L12 4L22 9L12 14L2 9", "M6 11L6 17L12 20L18 17L18 11", "M22 9L22 15") }
    val ScreenLockPortrait: ImageVector by lazy { lineIcon("M8 3H16A1 1 0 0 1 17 4V20A1 1 0 0 1 16 21H8A1 1 0 0 1 7 20V4A1 1 0 0 1 8 3Z", "M10 8L14 8", "M12 18L12 18.2") }
    val Sd: ImageVector by lazy { lineIcon("M4 5H20A1 1 0 0 1 21 6V18A1 1 0 0 1 20 19H4A1 1 0 0 1 3 18V6A1 1 0 0 1 4 5Z", "M6 10L9 9L9 11L6 12L6 14L9 15", "M12 9L12 15", "M12 9L15 12", "M15 12L12 15") }
    val Search: ImageVector by lazy { lineIcon("M4.0 10.5a6.5 6.5 0 1 0 13.0 0a6.5 6.5 0 1 0 -13.0 0Z", "M15.5 15.5L21 21") }
    val SelectAll: ImageVector by lazy { lineIcon("M5 4H19A1 1 0 0 1 20 5V19A1 1 0 0 1 19 20H5A1 1 0 0 1 4 19V5A1 1 0 0 1 5 4Z", "M8 12L11 15L16 9") }
    val Settings: ImageVector by lazy { lineIcon("M9 12a3 3 0 1 0 6 0a3 3 0 1 0 -6 0Z", "M12 3L13 6L16 5L18 8L17 11L20 12L19 15L16 16L15 19L12 18L9 20L7 17L4 16L5 13L3 11L6 8L8 6L12 3") }
    val Share: ImageVector by lazy { lineIcon("M3.5 12a2.5 2.5 0 1 0 5.0 0a2.5 2.5 0 1 0 -5.0 0Z", "M15.5 6a2.5 2.5 0 1 0 5.0 0a2.5 2.5 0 1 0 -5.0 0Z", "M15.5 18a2.5 2.5 0 1 0 5.0 0a2.5 2.5 0 1 0 -5.0 0Z", "M8 11L16 7", "M8 13L16 17") }
    val Shield: ImageVector by lazy { lineIcon("M12 3L20 6L20 12L17 18L12 21L7 18L4 12L4 6L12 3", "M8 12L11 15L16 9") }
    val SkipNext: ImageVector by lazy { lineIcon("M6 5L15 12L6 19L6 5", "M18 5L18 19") }
    val SkipPrevious: ImageVector by lazy { lineIcon("M18 5L9 12L18 19L18 5", "M6 5L6 19") }
    val SlowMotionVideo: ImageVector by lazy { lineIcon("M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z", "M10 9L15 12L10 15L10 9", "M4 4L4 8", "M4 8L8 8") }
    val Source: ImageVector by lazy { lineIcon("M4 5h16v14h-16Z", "M8 10L16 10", "M8 14L13 14") }
    val Speed: ImageVector by lazy { lineIcon("M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z", "M12 12L16 8", "M10.5 12a1.5 1.5 0 1 0 3.0 0a1.5 1.5 0 1 0 -3.0 0Z", "M4 18L7 18") }
    val SquareFoot: ImageVector by lazy { lineIcon("M5 4H19A1 1 0 0 1 20 5V19A1 1 0 0 1 19 20H5A1 1 0 0 1 4 19V5A1 1 0 0 1 5 4Z", "M8 8L8 11", "M12 8L12 11", "M16 8L16 11") }
    val Stop: ImageVector by lazy { lineIcon("M7 6H17A1 1 0 0 1 18 7V17A1 1 0 0 1 17 18H7A1 1 0 0 1 6 17V7A1 1 0 0 1 7 6Z") }
    val StopCircle: ImageVector by lazy { lineIcon("M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z", "M9 9h6v6h-6Z") }
    val Storage: ImageVector by lazy { lineIcon("M3 4h18v6h-18Z", "M3 14h18v6h-18Z", "M6 7a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z", "M6 17a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z", "M11 7L18 7", "M11 17L18 17") }
    val Straighten: ImageVector by lazy { lineIcon("M3 8H21A1 1 0 0 1 22 9V15A1 1 0 0 1 21 16H3A1 1 0 0 1 2 15V9A1 1 0 0 1 3 8Z", "M6 8L6 12", "M10 8L10 12", "M14 8L14 12", "M18 8L18 12") }
    val Style: ImageVector by lazy { lineIcon("M5 5H19A1 1 0 0 1 20 6V18A1 1 0 0 1 19 19H5A1 1 0 0 1 4 18V6A1 1 0 0 1 5 5Z", "M7.7 10a1.3 1.3 0 1 0 2.6 0a1.3 1.3 0 1 0 -2.6 0Z", "M5 17L11 12L17 17") }
    val Subject: ImageVector by lazy { lineIcon("M4 6L20 6", "M4 11L20 11", "M4 16L14 16") }
    val Subtitles: ImageVector by lazy { lineIcon("M5 5H19A2 2 0 0 1 21 7V17A2 2 0 0 1 19 19H5A2 2 0 0 1 3 17V7A2 2 0 0 1 5 5Z", "M6 10L12 10", "M6 14L18 14", "M15 10L18 10") }
    val SwapHoriz: ImageVector by lazy { lineIcon("M5 8L19 8", "M16 5L19 8L16 11", "M19 16L5 16", "M8 13L5 16L8 19") }
    val SwapVert: ImageVector by lazy { lineIcon("M8 5L8 19", "M5 8L8 5L11 8", "M16 19L16 5", "M13 16L16 19L19 16") }
    val SwipeLeft: ImageVector by lazy { lineIcon("M10 8L5 12L10 16", "M5 12L20 12", "M6 5L3 12L6 19") }
    val Sync: ImageVector by lazy { lineIcon("M5 8L8 5L15 5L19 9L19 13", "M19 16L16 19L9 19L5 15L5 11", "M2 5L5 8L8 5", "M22 19L19 16L16 19") }
    val SystemUpdate: ImageVector by lazy { lineIcon("M12 4L12 15", "M7 10L12 15L17 10", "M5 17H19A1 1 0 0 1 20 18V20A1 1 0 0 1 19 21H5A1 1 0 0 1 4 20V18A1 1 0 0 1 5 17Z") }
    val Tag: ImageVector by lazy { lineIcon("M3 12L9 4L20 4L20 15L12 21L3 12", "M14.5 8a1.5 1.5 0 1 0 3.0 0a1.5 1.5 0 1 0 -3.0 0Z") }
    val TaskAlt: ImageVector by lazy { lineIcon("M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z", "M8 12L11 15L16 9") }
    val TextFields: ImageVector by lazy { lineIcon("M4 6L20 6", "M12 6L12 19", "M8 19L16 19", "M18 10L20 10", "M19 10L19 16", "M17 16L21 16") }
    val Timeline: ImageVector by lazy { lineIcon("M4 18L7 13L11 16L14 8L20 5", "M6 13a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z", "M10 16a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z", "M13 8a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z", "M19 5a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z") }
    val Timer: ImageVector by lazy { lineIcon("M4.5 13a7.5 7.5 0 1 0 15.0 0a7.5 7.5 0 1 0 -15.0 0Z", "M12 9L12 13L15 15", "M9 3L15 3", "M12 3L12 5.5", "M18 6L19.5 4.5") }
    val Title: ImageVector by lazy { lineIcon("M4 7L20 7", "M12 7L12 20", "M8 20L16 20", "M18 4L20 4", "M19 4L19 10") }
    val TouchApp: ImageVector by lazy { lineIcon("M8 12L8 5L10 3L12 5L12 12L14 10L16 11L18 15L18 20L7 20L5 16L6 14L8 14") }
    val Transform: ImageVector by lazy { lineIcon("M5 7H15A1 1 0 0 1 16 8V18A1 1 0 0 1 15 19H5A1 1 0 0 1 4 18V8A1 1 0 0 1 5 7Z", "M4 4L20 4", "M20 4L20 20", "M20 20L4 20", "M14 10L20 10L20 16") }
    val Translate: ImageVector by lazy { lineIcon("M4 5L12 5", "M8 3L8 5L6 10L3 13", "M5 8L10 13", "M14 20L18 10L22 20", "M15.5 17L20.5 17") }
    val Tune: ImageVector by lazy { lineIcon("M4 7L20 7", "M4 12L20 12", "M4 17L20 17", "M6 7a2 2 0 1 0 4 0a2 2 0 1 0 -4 0Z", "M13 12a2 2 0 1 0 4 0a2 2 0 1 0 -4 0Z", "M8 17a2 2 0 1 0 4 0a2 2 0 1 0 -4 0Z") }
    val Undo: ImageVector by lazy { lineIcon("M4 10L8 6L14 6L19 10L19 15L15 19L9 19", "M4 6L4 10L8 10") }
    val UnfoldLess: ImageVector by lazy { lineIcon("M8 5L12 9L16 5", "M8 19L12 15L16 19") }
    val UnfoldMore: ImageVector by lazy { lineIcon("M8 9L12 5L16 9", "M8 15L12 19L16 15") }
    val Upload: ImageVector by lazy { lineIcon("M12 19L12 6", "M7 11L12 6L17 11", "M5 4L19 4") }
    val Verified: ImageVector by lazy { lineIcon("M3.5 12a8.5 8.5 0 1 0 17.0 0a8.5 8.5 0 1 0 -17.0 0Z", "M8 12L11 15L16 9", "M12 3.5L12 5.5") }
    val VideoFile: ImageVector by lazy { lineIcon("M6 3L14 3L19 8L19 21L6 21L6 3", "M14 3L14 8L19 8", "M10 11L15 14L10 17L10 11") }
    val VideoLibrary: ImageVector by lazy { lineIcon("M5 5H15A1 1 0 0 1 16 6V16A1 1 0 0 1 15 17H5A1 1 0 0 1 4 16V6A1 1 0 0 1 5 5Z", "M4 20L4 17", "M8 20L14 20L14 17", "M18 8L22 11L18 14L18 8") }
    val Videocam: ImageVector by lazy { lineIcon("M5 6H14A2 2 0 0 1 16 8V16A2 2 0 0 1 14 18H5A2 2 0 0 1 3 16V8A2 2 0 0 1 5 6Z", "M16 10L21 7L21 17L16 14") }
    val ViewInAr: ImageVector by lazy { lineIcon("M12 3L20 7.5L20 16.5L12 21L4 16.5L4 7.5L12 3", "M4 7.5L12 12", "M20 7.5L12 12", "M12 12L12 21") }
    val ViewList: ImageVector by lazy { lineIcon("M3 5h18v3h-18Z", "M3 10.5h18v3h-18Z", "M3 16h18v3h-18Z") }
    val ViewModule: ImageVector by lazy { lineIcon("M3 4h7v7h-7Z", "M13 4h7v7h-7Z", "M3 14h7v7h-7Z", "M13 14h7v7h-7Z") }
    val ViewStream: ImageVector by lazy { lineIcon("M3 5h18v5h-18Z", "M3 14h18v5h-18Z") }
    val ViewTimeline: ImageVector by lazy { lineIcon("M3 4h7v5h-7Z", "M10 4h11v5h-11Z", "M6 10h8v5h-8Z", "M12 10h9v5h-9Z", "M4 16h10v5h-10Z", "M14 16h6v5h-6Z") }
    val Visibility: ImageVector by lazy { lineIcon("M2 12L6 8L12 6L18 8L22 12L18 16L12 18L6 16L2 12", "M9 12a3 3 0 1 0 6 0a3 3 0 1 0 -6 0Z") }
    val VisibilityOff: ImageVector by lazy { lineIcon("M2 12L6 8L12 6L18 8L22 12L18 16L12 18L6 16L2 12", "M4 4L20 20", "M9.5 12a2.5 2.5 0 1 0 5.0 0a2.5 2.5 0 1 0 -5.0 0Z") }
    val VoiceOver: ImageVector by lazy { lineIcon("M9.5 3H9.5A3.5 3.5 0 0 1 13 6.5V7.5A3.5 3.5 0 0 1 9.5 11H9.5A3.5 3.5 0 0 1 6 7.5V6.5A3.5 3.5 0 0 1 9.5 3Z", "M4 21L4 16L8 13L13 13L16 16L16 21", "M20 8L22 11", "M22 11L20 14") }
    val VolumeOff: ImageVector by lazy { lineIcon("M4 9L8 9L12 5L12 19L8 15L4 15L4 9", "M16 9L21 15", "M21 9L16 15") }
    val VolumeUp: ImageVector by lazy { lineIcon("M4 9L8 9L12 5L12 19L8 15L4 15L4 9", "M15 9L17 12L15 15", "M18 6L21 12L18 18") }
    val Wallpaper: ImageVector by lazy { lineIcon("M5 4H19A1 1 0 0 1 20 5V19A1 1 0 0 1 19 20H5A1 1 0 0 1 4 19V5A1 1 0 0 1 5 4Z", "M7.6 9a1.4 1.4 0 1 0 2.8 0a1.4 1.4 0 1 0 -2.8 0Z", "M5 18L11 12L15 16L18 13L20 15") }
    val Warning: ImageVector by lazy { lineIcon("M12 3L22 20L2 20L12 3", "M12 9L12 14", "M11.2 17a0.8 0.8 0 1 0 1.6 0a0.8 0.8 0 1 0 -1.6 0Z") }
    val WarningAmber: ImageVector by lazy { lineIcon("M12 3L22 20L2 20L12 3", "M12 9L12 14", "M11.2 17a0.8 0.8 0 1 0 1.6 0a0.8 0.8 0 1 0 -1.6 0Z") }
    val Water: ImageVector by lazy { lineIcon("M12 3L6 12L4 17L7 21L12 22L17 21L20 17L18 12L12 3") }
    val Waves: ImageVector by lazy { lineIcon("M3 9L7 6L11 9L15 6L21 9", "M3 15L7 12L11 15L15 12L21 15") }
    val Wifi: ImageVector by lazy { lineIcon("M3 8L8 5L12 4L16 5L21 8", "M6 12L9 10L12 9L15 10L18 12", "M9 16L12 15L15 16", "M11 19a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z") }
    val Workspaces: ImageVector by lazy { lineIcon("M3 3h8v8h-8Z", "M13 3h8v8h-8Z", "M8 13h8v8h-8Z") }
    val ZoomIn: ImageVector by lazy { lineIcon("M4 10a6 6 0 1 0 12 0a6 6 0 1 0 -12 0Z", "M15 15L21 21", "M10 7L10 13", "M7 10L13 10") }
}
