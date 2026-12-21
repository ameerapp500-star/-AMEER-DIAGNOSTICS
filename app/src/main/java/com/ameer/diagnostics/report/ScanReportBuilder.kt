package com.ameer.diagnostics.report

import com.ameer.diagnostics.obd.ScanSession
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ScanReportBuilder {
    fun toArabicText(session: ScanSession): String {
        val date = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
            .format(Date(session.startedAtEpochMs))
        return buildString {
            appendLine("AMEER DIAGNOSTICS")
            appendLine("تقرير تشخيص السيارة")
            appendLine("رقم الفحص: ${session.id}")
            appendLine("التاريخ: $date")
            appendLine("VIN: ${session.vehicle.vin ?: "غير متوفر"}")
            appendLine("المركبة: ${listOfNotNull(session.vehicle.make, session.vehicle.model, session.vehicle.modelYear?.toString()).joinToString(" ").ifBlank { "غير محددة" }}")
            appendLine("جهاز الاتصال: ${session.adapterName ?: "غير محدد"}")
            appendLine("البروتوكول: ${session.protocolName ?: "غير محدد"}")
            appendLine()
            appendLine("أكواد الأعطال:")
            if (session.dtcs.isEmpty()) appendLine("لم تُسجل أكواد ضمن البيانات المستلمة.")
            session.dtcs.forEach { appendLine("${it.code} — ${it.status}") }
            appendLine()
            appendLine("البيانات المباشرة:")
            session.liveValues.forEach { appendLine("${it.labelAr}: ${it.value} ${it.unit}") }
            if (session.warnings.isNotEmpty()) {
                appendLine()
                appendLine("ملاحظات:")
                session.warnings.forEach { appendLine("- $it") }
            }
            appendLine()
            appendLine("تنبيه: التقرير مساعد فني، ولا يثبت وحده تلف أي قطعة. يجب التحقق من القياسات وإجراءات الشركة المصنعة.")
        }
    }
}
