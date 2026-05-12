package com.avenyx.app.ui.reports

import android.content.Context
import com.avenyx.app.ui.screens.TechnicianActivityItem
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import java.io.File

object TechnicianActivityPdfGenerator {

    fun generate(
        context: Context,
        items: List<TechnicianActivityItem>
    ): File {

        val (document, file) =

            BasePdfReportGenerator.createDocument(
                "Technician_Activity_Report"
            )

        // HEADER
        BasePdfReportGenerator.addExecutiveHeader(

            document = document,

            title =
                "Technician Activity Intelligence",

            subtitle =
                "Workforce Productivity & Technician Analytics"
        )

        // SUMMARY
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Executive Summary"
        )

        val totalTechnicians =
            items.size

        val totalVisits =
            items.sumOf {
                it.totalVisits
            }

        val totalSitesCovered =
            items.sumOf {
                it.sitesCovered
            }

        val topTechnician =
            items.maxByOrNull {
                it.totalVisits
            }?.staffName ?: "-"

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Technicians Analysed",
            totalTechnicians.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Total Workforce Visits",
            totalVisits.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Total Site Coverage",
            totalSitesCovered.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Top Performing Technician",
            topTechnician
        )

        document.add(Paragraph("\n"))

        // TABLE TITLE
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Technician Workforce Analytics"
        )

        // TABLE
        val table =

            BasePdfReportGenerator.createStyledTable(

                listOf(
                    "Technician",
                    "Visits",
                    "Sites Covered",
                    "Performance"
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
                        item.totalVisits.toString()
                    )
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph(
                        item.sitesCovered.toString()
                    )
                )
            )

            table.addCell(
                Cell().add(

                    Paragraph(

                        when {

                            item.totalVisits >= 50 ->
                                "HIGH"

                            item.totalVisits >= 20 ->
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