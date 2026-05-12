package com.avenyx.app.ui.reports

import android.content.Context
import com.avenyx.app.ui.screens.AttendanceSummaryItem
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import java.io.File

object AttendanceSummaryPdfGenerator {

    fun generate(
        context: Context,
        items: List<AttendanceSummaryItem>
    ): File {

        val (document, file) =

            BasePdfReportGenerator.createDocument(
                "Attendance_Summary_Report"
            )

        // HEADER
        BasePdfReportGenerator.addExecutiveHeader(

            document = document,

            title =
                "Attendance Summary Intelligence",

            subtitle =
                "Attendance Compliance & Workforce Presence Analytics"
        )

        // SUMMARY
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Executive Summary"
        )

        val totalEmployees =
            items.size

        val totalSessions =
            items.sumOf {
                it.totalSessions
            }

        val totalCompleted =
            items.sumOf {
                it.completedSessions
            }

        val topEmployee =
            items.maxByOrNull {
                it.totalSessions
            }?.staffName ?: "-"

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Employees Analysed",
            totalEmployees.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Total Attendance Sessions",
            totalSessions.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Completed Sessions",
            totalCompleted.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Most Active Employee",
            topEmployee
        )

        document.add(Paragraph("\n"))

        // TABLE TITLE
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Attendance Intelligence Table"
        )

        // TABLE
        val table =

            BasePdfReportGenerator.createStyledTable(

                listOf(
                    "Employee",
                    "Sessions",
                    "Completed",
                    "Attendance Level"
                )
            )

        items.forEach { item ->

            table.addCell(
                Cell().add(
                    Paragraph(item.staffName)
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph(
                        item.totalSessions.toString()
                    )
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph(
                        item.completedSessions.toString()
                    )
                )
            )

            table.addCell(
                Cell().add(

                    Paragraph(

                        when {

                            item.totalSessions >= 50 ->
                                "HIGH"

                            item.totalSessions >= 20 ->
                                "MEDIUM"

                            else ->
                                "NORMAL"
                        }
                    )
                )
            )
        }

        document.add(table)

        // FOOTER
        BasePdfReportGenerator.addFooter(
            document
        )

        document.close()

        // AUTO OPEN PDF
        BasePdfReportGenerator.openPdf(
            context,
            file
        )

        return file
    }
}