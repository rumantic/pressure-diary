package ru.sitebill.pressurediary.ui.navigation

/**
 * Route strings for Navigation Compose. See the navigation map artifact for the
 * full picture of entry/exit triggers per screen.
 */
object Routes {
    const val HOME = "home"
    const val DIARY = "diary"
    const val STATS = "stats"
    const val SETTINGS = "settings"

    const val ENTRY_DETAIL_PATTERN = "entry/{entryId}?origin={origin}"
    fun entryDetail(entryId: Long, origin: String) = "entry/$entryId?origin=$origin"

    /** Nested graph — steps share one graph-scoped MeasurementViewModel keyed off origin/entryId. */
    const val MEASUREMENT_GRAPH_PATTERN = "measurement?origin={origin}&entryId={entryId}"
    fun measurementGraph(origin: String, entryId: Long = NO_ENTRY_ID) =
        "measurement?origin=$origin&entryId=$entryId"

    const val STEP_1 = "measurement/step1"
    const val STEP_2 = "measurement/step2"
    const val STEP_3 = "measurement/step3"
    const val STEP_4 = "measurement/step4"
    const val SAVED = "measurement/saved"

    const val EXPORT = "export"
    const val PDF_PREVIEW = "export/preview"

    /** Sentinel meaning "new entry" rather than "editing entryId". */
    const val NO_ENTRY_ID = -1L

    const val ORIGIN_HOME = "home"
    const val ORIGIN_DIARY = "diary"
}
