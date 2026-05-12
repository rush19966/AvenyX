package com.avenyx.app.ui.reports

import android.content.Context
import com.avenyx.app.ui.screens.MissedCheckInItem
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import java.io.File

object MissedCheckInReportPdfGenerator {

    fun generate(
        context: Context,
        items: List<MissedCheckInItem>
    ): File {

        val (document, file) =

            BasePdfReportGenerator.createDocument(
                "Missed_CheckIn_Report"
            )

        // HEADER
        BasePdfReportGenerator.addExecutiveHeader(

            document = document,

            title =
                "Missed Check-In Intelligence Report",

            subtitle =
                "Attendance Compliance & Workforce Exception Analytics"
        )

        // SUMMARY
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Executive Summary"
        )

        val totalMissed =
            items.size

        val uniqueStaff =
            items.map {
                it.staffName
            }.distinct().size

        val affectedSites =
            items.map {
                it.siteName
            }.distinct().size

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Missed Check-In Records",
            totalMissed.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Affected Staff",
            uniqueStaff.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Affected Sites",
            affectedSites.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Compliance Risk Level",

            when {

                totalMissed >= 25 ->
                    "HIGH"

                totalMissed >= 10 ->
                    "MEDIUM"

                else ->
                    "LOW"
            }
        )

        document.add(Paragraph("\n"))

        // TABLE TITLE
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Attendance Exception Intelligence"
        )

        // TABLE
        val table =

            BasePdfReportGenerator.createStyledTable(

                listOf(
                    "Staff",
                    "Department",
                    "Site",
                    "Status"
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
                    Paragraph(item.department)
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph(item.siteName)
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph("Missed Check-In")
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