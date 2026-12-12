package com.arkivanov.minesweeper

inline fun <T> T.runUnless(condition: Boolean, block: T.() -> T): T =
    if (condition) {
        this
    } else {
        block()
    }
