package lk.dinadasuna.calendar.data.model

import androidx.annotation.DrawableRes
import lk.dinadasuna.calendar.R

data class MonthlyThemeInfo(
    val monthNumber: Int,
    @DrawableRes val photoRes: Int,
    val titleSi: String,
    val titleEn: String,
    val titleTa: String,
    val locationSi: String,
    val locationEn: String,
    val locationTa: String,
    val accentLightHex: Long,
    val accentDarkHex: Long,
    val tintScrimHex: Long
) {
    fun localizedTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.SINHALA -> titleSi
        AppLanguage.ENGLISH -> titleEn
        AppLanguage.TAMIL -> titleTa
    }

    fun localizedLocation(lang: AppLanguage): String = when (lang) {
        AppLanguage.SINHALA -> locationSi
        AppLanguage.ENGLISH -> locationEn
        AppLanguage.TAMIL -> locationTa
    }
}

object MonthlyThemeCatalog {
    val themes: List<MonthlyThemeInfo> = listOf(
        MonthlyThemeInfo(
            monthNumber = 1,
            photoRes = R.drawable.month_01_january,
            titleSi = "නුවරඑළියේ උදෑසන මීදුම",
            titleEn = "Misty Nuwara Eliya Sunrise",
            titleTa = "நுவரெலியா காலை பனிமூட்டம்",
            locationSi = "නුවරඑළිය තේ වතු",
            locationEn = "Nuwara Eliya Tea Plantations",
            locationTa = "நுவரெலியா தேயிலைத் தோட்டங்கள்",
            accentLightHex = 0xFF0E6B4E,
            accentDarkHex = 0xFF56D1A4,
            tintScrimHex = 0xFF0C2B1E
        ),
        MonthlyThemeInfo(
            monthNumber = 2,
            photoRes = R.drawable.month_02_february,
            titleSi = "නිදහස් ශ්‍රී ලංකා අභිමානය",
            titleEn = "Sri Lankan Independence Heritage",
            titleTa = "இலங்கை சுதந்திரப் பெருமை",
            locationSi = "නිදහස් චතුරශ්‍රය, කොළඹ",
            locationEn = "Independence Square, Colombo",
            locationTa = "சுதந்திர சதுக்கம், கொழும்பு",
            accentLightHex = 0xFF8B2635,
            accentDarkHex = 0xFFE8915C,
            tintScrimHex = 0xFF2E1216
        ),
        MonthlyThemeInfo(
            monthNumber = 3,
            photoRes = R.drawable.month_03_march,
            titleSi = "සීගිරි සිංහගිරි පව්ව",
            titleEn = "Sigiriya Lion Rock Fortress",
            titleTa = "சிகிரியா சிங்கக் கோட்டை",
            locationSi = "සීගිරිය, මාතලේ",
            locationEn = "Sigiriya, Matale",
            locationTa = "சிகிரியா, மாத்தளை",
            accentLightHex = 0xFF216944,
            accentDarkHex = 0xFF72CA8F,
            tintScrimHex = 0xFF15291D
        ),
        MonthlyThemeInfo(
            monthNumber = 4,
            photoRes = R.drawable.month_04_april,
            titleSi = "සිංහල හා දෙමළ අලුත් අවුරුදු සිරිය",
            titleEn = "Sinhala & Tamil New Year Festivities",
            titleTa = "சிங்கள, தமிழ் புத்தாண்டு கோலாகலம்",
            locationSi = "බක් මහ අවුරුදු චාරිත්‍ර",
            locationEn = "Traditional Avurudu Celebrations",
            locationTa = "பாரம்பரிய புத்தாண்டு கொண்டாட்டம்",
            accentLightHex = 0xFFB06D14,
            accentDarkHex = 0xFFF2BE5C,
            tintScrimHex = 0xFF33200B
        ),
        MonthlyThemeInfo(
            monthNumber = 5,
            photoRes = R.drawable.month_05_may,
            titleSi = "වෙසක් ආලෝක පූජා",
            titleEn = "Illuminated Vesak Lanterns",
            titleTa = "வெசாக் ஒளி விளக்குகள்",
            locationSi = "වෙසක් අසිරිය, ශ්‍රී ලංකාව",
            locationEn = "Vesak Evening Glow, Sri Lanka",
            locationTa = "வெசாக் மாலை ஒளி, இலங்கை",
            accentLightHex = 0xFF9C5D18,
            accentDarkHex = 0xFFF5C35A,
            tintScrimHex = 0xFF1A1730
        ),
        MonthlyThemeInfo(
            monthNumber = 6,
            photoRes = R.drawable.month_06_june,
            titleSi = "මිහින්තලේ පුණ්‍ය භූමිය",
            titleEn = "Sacred Mihintale Stupas",
            titleTa = "புனித மிஹிந்தலை தூபி",
            locationSi = "මිහින්තලය, අනුරාධපුර",
            locationEn = "Mihintale, Anuradhapura",
            locationTa = "மிஹிந்தலை, அநுராதபுரம்",
            accentLightHex = 0xFF286C52,
            accentDarkHex = 0xFF7BD3AE,
            tintScrimHex = 0xFF182921
        ),
        MonthlyThemeInfo(
            monthNumber = 7,
            photoRes = R.drawable.month_07_july,
            titleSi = "මිරිස්ස රන්වන් වෙරළ",
            titleEn = "Mirissa Golden Tropical Coast",
            titleTa = "மிரிஸ்ஸா பொன் கடற்கரை",
            locationSi = "මිරිස්ස, දකුණු වෙරළ",
            locationEn = "Mirissa, Southern Coast",
            locationTa = "மிரிஸ்ஸா, தென் கடற்கரை",
            accentLightHex = 0xFF0E6E7C,
            accentDarkHex = 0xFF63D0DE,
            tintScrimHex = 0xFF0D272E
        ),
        MonthlyThemeInfo(
            monthNumber = 8,
            photoRes = R.drawable.month_08_august,
            titleSi = "මහනුවර දළදා අසිරිය",
            titleEn = "Kandy Royal Cultural Heritage",
            titleTa = "கண்டி பாரம்பரிய அழகு",
            locationSi = "ශ්‍රී දළදා මාලිගාව, මහනුවර",
            locationEn = "Temple of the Tooth, Kandy",
            locationTa = "தலதா மாளிகை, கண்டி",
            accentLightHex = 0xFF8C6220,
            accentDarkHex = 0xFFEBC06D,
            tintScrimHex = 0xFF211C18
        ),
        MonthlyThemeInfo(
            monthNumber = 9,
            photoRes = R.drawable.month_09_september,
            titleSi = "ඇල්ල ආරුක්කු නවයේ පාලම",
            titleEn = "Ella Nine Arch Bridge",
            titleTa = "எல்ல ஒன்பது வளைவுப் பாலம்",
            locationSi = "ඇල්ල, බදුල්ල",
            locationEn = "Ella, Badulla",
            locationTa = "எல்ல, பதுளை",
            accentLightHex = 0xFF166A46,
            accentDarkHex = 0xFF5FD19B,
            tintScrimHex = 0xFF11291D
        ),
        MonthlyThemeInfo(
            monthNumber = 10,
            photoRes = R.drawable.month_10_october,
            titleSi = "දීපවාලී පහන් ආලෝකය",
            titleEn = "Deepavali Oil Lamps & Radiance",
            titleTa = "தீபாவளி தீப ஒளி",
            locationSi = "දීපවාලී උත්සව අසිරිය",
            locationEn = "Festival of Lights, Sri Lanka",
            locationTa = "தீபாவளி திருநாள், இலங்கை",
            accentLightHex = 0xFFA45716,
            accentDarkHex = 0xFFF4B75B,
            tintScrimHex = 0xFF2B180E
        ),
        MonthlyThemeInfo(
            monthNumber = 11,
            photoRes = R.drawable.month_11_november,
            titleSi = "ශ්‍රී ලංකාවේ කඳුකර දියඇලි",
            titleEn = "Cascading Highland Waterfalls",
            titleTa = "இலங்கை மலைநாட்டு நீர்வீழ்ச்சிகள்",
            locationSi = "මධ්‍යම කඳුකර වැසි වනාන්තර",
            locationEn = "Central Highlands Rainforest",
            locationTa = "மத்திய மலைநாட்டு மழைக்காடு",
            accentLightHex = 0xFF0E6856,
            accentDarkHex = 0xFF5CD0B8,
            tintScrimHex = 0xFF0E2621
        ),
        MonthlyThemeInfo(
            monthNumber = 12,
            photoRes = R.drawable.month_12_december,
            titleSi = "කඳුකර නත්තල් සිසිලස",
            titleEn = "Hill-Country Christmas Serenity",
            titleTa = "மலைநாட்டு நத்தார் அமைதி",
            locationSi = "නුවරඑළිය කඳුකරය",
            locationEn = "Nuwara Eliya Hill Country",
            locationTa = "நுவரெலியா மலைநாடு",
            accentLightHex = 0xFF155E4B,
            accentDarkHex = 0xFF66CCA8,
            tintScrimHex = 0xFF13222A
        )
    )

    fun forMonth(monthNumber: Int): MonthlyThemeInfo =
        themes[(monthNumber.coerceIn(1, 12)) - 1]
}
