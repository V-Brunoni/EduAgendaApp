package br.edu.unoesc.eduagenda.utils

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import br.edu.unoesc.eduagenda.model.AvaliacaoDTO
import java.io.File
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.UUID

object IcsExporter {

    private val ISO = DateTimeFormatter.ISO_LOCAL_DATE
    private val ICS_DATE = DateTimeFormatter.ofPattern("yyyyMMdd")
    private val ICS_TS = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'")

    private fun esc(s: String?): String =
        (s ?: "").replace("\\", "\\\\")
            .replace(";", "\\;")
            .replace(",", "\\,")
            .replace("\n", "\\n")

    private fun buildVEvent(av: AvaliacaoDTO, tz: ZoneId): String {
        val start = LocalDate.parse(av.data, ISO)
        val endExclusive = start.plusDays(1)
        val nowUtc = java.time.Instant.now()

        val summary = esc("${av.componente} • ${av.tipo} ${av.nome}".trim())
        val description = esc(buildString {
            append("Peso: ${av.peso}")
            if (!av.descricao.isNullOrBlank()) append("\n${av.descricao}")
        })

        val uid = UUID.randomUUID().toString() + "@eduagenda"
        return buildString {
            appendLine("BEGIN:VEVENT")
            appendLine("UID:$uid")
            appendLine("DTSTAMP:${ICS_TS.format(nowUtc.atZone(ZoneId.of("UTC")))}")
            appendLine("SUMMARY:$summary")
            appendLine("DESCRIPTION:$description")
            // All-day:
            appendLine("DTSTART;VALUE=DATE:${ICS_DATE.format(start)}")
            appendLine("DTEND;VALUE=DATE:${ICS_DATE.format(endExclusive)}")
            // Alarme 7 dias antes
            appendLine("BEGIN:VALARM")
            appendLine("TRIGGER:-P7D")
            appendLine("ACTION:DISPLAY")
            appendLine("DESCRIPTION:Lembrete")
            appendLine("END:VALARM")
            appendLine("END:VEVENT")
        }
    }

    private fun buildCalendar(avaliacoes: List<AvaliacaoDTO>, tz: ZoneId): String {
        val prod = "-//EduAgenda//Importador de Avaliações//PT"
        return buildString {
            appendLine("BEGIN:VCALENDAR")
            appendLine("PRODID:$prod")
            appendLine("VERSION:2.0")
            appendLine("CALSCALE:GREGORIAN")
            appendLine("METHOD:PUBLISH")
            avaliacoes.forEach { append(buildVEvent(it, tz)) }
            appendLine("END:VCALENDAR")
        }
    }

    fun exportAndShare(context: Context, avaliacoes: List<AvaliacaoDTO>) {
        require(avaliacoes.isNotEmpty()) { "Lista vazia" }

        val tz = ZoneId.systemDefault()
        val ics = buildCalendar(avaliacoes, tz)

        val file = File(context.cacheDir, "eduagenda_${System.currentTimeMillis()}.ics")
        file.writeText(ics, Charsets.UTF_8)

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        fun tryOpenWith(mime: String, packageName: String? = null): Boolean {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mime)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                packageName?.let { setPackage(it) }
            }
            packageName?.let {
                context.grantUriPermission(it, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            return intent.resolveActivity(context.packageManager) != null &&
                    runCatching { context.startActivity(intent) }.isSuccess
        }

        val opened =
            tryOpenWith("text/calendar", "com.google.android.calendar") ||
                    tryOpenWith("text/calendar") ||
                    tryOpenWith("application/ics") ||
                    tryOpenWith("text/x-vcalendar")

        if (!opened) {
            val share = Intent(Intent.ACTION_SEND).apply {
                type = "text/calendar"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(share, "Importar no Google Agenda"))
        }
    }

}
