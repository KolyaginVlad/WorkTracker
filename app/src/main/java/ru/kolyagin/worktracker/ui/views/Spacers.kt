package ru.kolyagin.worktracker.ui.views

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp

@Composable
fun RowScope.Spacer(size: Dp) {
    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(size))
}

@Composable
fun ColumnScope.Spacer(size: Dp) {
    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(size))
}

/**
 * Нижний отступ под navigation bar внутри прокручиваемого контента.
 * Позволяет контенту уходить под системную панель, но оставляет последние элементы
 * доступными для нажатия после прокрутки.
 */
@Composable
fun NavigationBarsSpacer() {
    androidx.compose.foundation.layout.Spacer(
        modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars)
    )
}
