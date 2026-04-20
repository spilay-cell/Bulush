import androidx.compose.ui.window.WindowScope
import androidx.compose.ui.window.WindowDraggableArea

fun test(scope: WindowScope) {
    scope.WindowDraggableArea {
        println("test")
    }
}
