package hr.preschool.game.ui.settings

import androidx.annotation.DrawableRes
import hr.preschool.game.R

/** Languages the app is translated to. Languages without a flag picture get a drawn flag. */
enum class AppLanguage(
    val tag: String,
    val nativeName: String,
    @DrawableRes val flag: Int?,
) {
    CROATIAN("hr", "Hrvatski", R.drawable.flag_hr),
    ENGLISH("en", "English", R.drawable.flag_en),
    GERMAN("de", "Deutsch", R.drawable.flag_de),
    FRENCH("fr", "Français", R.drawable.flag_fr),
    ITALIAN("it", "Italiano", null),
    SPANISH("es", "Español", null),
    ;

    companion object {
        fun fromTag(tag: String?): AppLanguage = entries.firstOrNull { it.tag == tag } ?: ENGLISH
    }
}
