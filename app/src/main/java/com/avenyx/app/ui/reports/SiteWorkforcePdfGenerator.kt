package com.avenyx.app.ui.reports

import android.content.Context
import com.avenyx.app.ui.screens.SiteWorkforceItem
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import java.io.File

object SiteWorkforcePdfGenerator {

    fun generate(
        context: Context,
        items: List<SiteWorkforceItem>
    ): File {

        val (document, file) =

            BasePdfReportGenerator.createDocument(
                "Site_Workforce_Report"
            )

        // HEADER
        BasePdfReportGenerator.addExecutiveHeader(

            document = document,

            title =
                "Site Workforce Intelligence Report",

            subtitle =
                "Technician Attendance & Workforce Analytics"
        )

        // SUMMARY
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Executive Summary"
        )

        val totalSites =
            items.size

        val totalCheckins =
            items.sumOf {
                it.totalCheckIns
            }

        val activeSites =
            items.count {
                it.totalCheckIns > 0
            }

        val topSite =
            items.maxByOrNull {
                it.totalCheckIns
            }?.siteName ?: "-"

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Sites Analysed",
            totalSites.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Total Workforce Visits",
            totalCheckins.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Active Sites",
            activeSites.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Most Active Site",
            topSite
        )

        document.add(Paragraph("\n"))

        // TABLE TITLE
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Site Workforce Intelligence"
        )

        // TABLE
        val table =

            BasePdfReportGenerator.createStyledTable(

                listOf(
                    "Site",
                    "Check-Ins",
                    "Technicians",
                    "Operational Activity"
                )
            )

        items.forEach { item ->

            table.addCell(
                Cell().add(
                    Paragraph(item.siteName)
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph(
                        item.totalCheckIns.toString()
                    )
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph(
                        item.uniqueTechnicians.toString()
                    )
                )
            )

            table.addCell(
                Cell().add(

                    Paragraph(

                        when {

                            item.totalCheckIns >= 50 ->
                                "HIGH"

                            item.totalCheckIns >= 20 ->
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