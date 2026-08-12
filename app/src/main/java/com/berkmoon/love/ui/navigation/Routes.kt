package com.berkmoon.love.ui.navigation

object Routes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val EDIT = "anniversary/edit?id={id}"
    const val BACKGROUND = "background"
    const val SETTINGS = "settings"
    const val WIDGET_GUIDE = "settings/widget_guide"

    fun edit(id: Long? = null): String =
        if (id == null) "anniversary/edit?id=-1" else "anniversary/edit?id=$id"
}
