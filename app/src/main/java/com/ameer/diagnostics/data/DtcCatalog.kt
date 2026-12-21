package com.ameer.diagnostics.data

data class DtcInfo(
    val code: String,
    val titleAr: String,
    val explanationAr: String,
    val cautionAr: String
)

/** Small illustrative starter catalogue; not a complete or OEM-validated database. */
object DtcCatalog {
    private val entries = listOf(
        DtcInfo("P0101", "نطاق/أداء حساس تدفق الهواء", "قد يرتبط بقياس الهواء أو تسرب أو توصيلات الحساس.", "افحص الأسلاك والتسربات والقراءات قبل استبدال القطعة."),
        DtcInfo("P0115", "خلل دائرة حرارة سائل التبريد", "قد يرتبط بالحساس أو الأسلاك أو الدائرة الكهربائية.", "تحقق من الحرارة الفعلية إذا ظهرت علامات ارتفاع حرارة."),
        DtcInfo("P0300", "اختلال احتراق عشوائي أو متعدد", "قد يرتبط بالاشتعال أو الوقود أو الضغط أو تسرب الهواء.", "إذا كان الاهتزاز شديداً أو ضوء المحرك يومض، أوقف القيادة وافحص السيارة."),
        DtcInfo("P0420", "كفاءة المحول الحفاز أقل من الحد", "قد يرتبط بالمحول الحفاز أو حساس الأكسجين أو تسرب العادم.", "الكود وحده لا يثبت تلف المحول الحفاز.")
    )

    fun find(code: String): DtcInfo? = entries.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) }
}
