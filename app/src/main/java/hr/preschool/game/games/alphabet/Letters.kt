package hr.preschool.game.games.alphabet

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import hr.preschool.game.R

/** One letter of the Croatian alphabet with its picture and spoken word ("A – Auto"). */
data class Letter(
    val symbol: String,
    @DrawableRes val image: Int,
    @RawRes val sound: Int,
)

object Letters {
    val all = listOf(
        Letter("A", R.drawable.letter_a, R.raw.sound_letter_a),
        Letter("B", R.drawable.letter_b, R.raw.sound_letter_b),
        Letter("C", R.drawable.letter_c, R.raw.sound_letter_c),
        Letter("Č", R.drawable.letter_ch, R.raw.sound_letter_ch),
        Letter("Ć", R.drawable.letter_cj, R.raw.sound_letter_cj),
        Letter("D", R.drawable.letter_d, R.raw.sound_letter_d),
        Letter("Dž", R.drawable.letter_dz, R.raw.sound_letter_dz),
        Letter("Đ", R.drawable.letter_dj, R.raw.sound_letter_dj),
        Letter("E", R.drawable.letter_e, R.raw.sound_letter_e),
        Letter("F", R.drawable.letter_f, R.raw.sound_letter_f),
        Letter("G", R.drawable.letter_g, R.raw.sound_letter_g),
        Letter("H", R.drawable.letter_h, R.raw.sound_letter_h),
        Letter("I", R.drawable.letter_i, R.raw.sound_letter_i),
        Letter("J", R.drawable.letter_j, R.raw.sound_letter_j),
        Letter("K", R.drawable.letter_k, R.raw.sound_letter_k),
        Letter("L", R.drawable.letter_l, R.raw.sound_letter_l),
        Letter("Lj", R.drawable.letter_lj, R.raw.sound_letter_lj),
        Letter("M", R.drawable.letter_m, R.raw.sound_letter_m),
        Letter("N", R.drawable.letter_n, R.raw.sound_letter_n),
        Letter("Nj", R.drawable.letter_nj, R.raw.sound_letter_nj),
        Letter("O", R.drawable.letter_o, R.raw.sound_letter_o),
        Letter("P", R.drawable.letter_p, R.raw.sound_letter_p),
        Letter("R", R.drawable.letter_r, R.raw.sound_letter_r),
        Letter("S", R.drawable.letter_s, R.raw.sound_letter_s),
        Letter("Š", R.drawable.letter_sh, R.raw.sound_letter_sh),
        Letter("T", R.drawable.letter_t, R.raw.sound_letter_t),
        Letter("U", R.drawable.letter_u, R.raw.sound_letter_u),
        Letter("V", R.drawable.letter_v, R.raw.sound_letter_v),
        Letter("Z", R.drawable.letter_z, R.raw.sound_letter_z),
        Letter("Ž", R.drawable.letter_zh, R.raw.sound_letter_zh),
    )
}
