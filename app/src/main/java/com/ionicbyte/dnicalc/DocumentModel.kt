package com.ionicbyte.dnicalc

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class Page(val title: String) { CALC("Calcular"), CHECK("Validar"), GUIDE("Guía") }

data class Screen(
    val page: Page = Page.CALC,
    val nie: Boolean = false,
    val body: String = "",
    val attempt: Boolean = false,
    val document: String = ""
) {
    val bannerEligible get() = when (page) {
        Page.CALC -> result != null
        Page.CHECK -> Documents.check(document) != null
        Page.GUIDE -> false
    }
    val result get() = if (attempt) Documents.calculate(body)?.takeIf {
        it.first().isLetter() == nie
    } else null
}

// Keep identifiers in memory only, including across configuration changes.
class DocumentModel : ViewModel() {
    private val state = MutableStateFlow(Screen())
    val screen = state.asStateFlow()
    fun select(page: Page) = state.update { it.copy(page = page) }
    fun mode(nie: Boolean) = state.update { it.copy(nie = nie, body = "", attempt = false) }
    fun edit(input: String) {
        if (input.length > 64) return
        state.update {
            if (it.page == Page.CHECK) it.copy(document = input)
            else it.copy(body = input, attempt = false)
        }
    }
    fun calculate() = state.update { it.copy(attempt = true) }
}
