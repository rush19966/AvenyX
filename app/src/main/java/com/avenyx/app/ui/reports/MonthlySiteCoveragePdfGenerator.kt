package com.avenyx.app.ui.reports

import android.content.Context
import com.avenyx.app.ui.screens.MonthlyCoverageItem
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import java.io.File

object MonthlySiteCoveragePdfGenerator {

    fun generate(
        context: Context,
        items: List<MonthlyCoverageItem>
    ): File {

        val (document, file) =

            BasePdfReportGenerator.createDocument(
                "Monthly_Site_Coverage_Report"
            )

        // HEADER
        BasePdfReportGenerator.addExecutiveHeader(

            document = document,

            title =
                "Monthly Site Coverage Intelligence",

            subtitle =
                "Site Visit Frequency & SLA Coverage Analytics"
        )

        // SUMMARY
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Executive Summary"
        )

        val totalSites =
            items.size

        val totalVisits =
            items.sumOf {
                it.totalVisits
            }

        val topSite =
            items.maxByOrNull {
                it.totalVisits
            }?.siteName ?: "-"

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Sites Analysed",
            totalSites.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Total Site Visits",
            totalVisits.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Highest Coverage Site",
            topSite
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Coverage Status",

            when {

                totalVisits >= 100 ->
                    "HIGH"

                totalVisits >= 40 ->
                    "MEDIUM"

                else ->
                    "LOW"
            }
        )

        document.add(Paragraph("\n"))

        // TABLE TITLE
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Site Coverage Intelligence"
        )

        // TABLE
        val table =

            BasePdfReportGenerator.createStyledTable(

                listOf(
                    "Site",
                    "Visits",
                    "Technicians",
                    "Coverage Level"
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
                        item.totalVisits.toString()
                    )
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph(
                        item.technicians.toString()
                    )
                )
            )

            table.addCell(
                Cell().add(

                    Paragraph(

                        when {

                            item.totalVisits >= 20 ->
                                "HIGH"

                            item.totalVisits >= 10 ->
                                "MEDIUM"

                            else ->
                                "LOW"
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