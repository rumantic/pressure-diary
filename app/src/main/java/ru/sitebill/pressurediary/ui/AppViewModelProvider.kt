package ru.sitebill.pressurediary.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import ru.sitebill.pressurediary.PressureDiaryApplication
import ru.sitebill.pressurediary.data.AppContainer

/** Pulls the app-wide [AppContainer] out of the [CreationExtras] every ViewModel factory receives. */
fun CreationExtras.appContainer(): AppContainer =
    (this[APPLICATION_KEY] as PressureDiaryApplication).container
