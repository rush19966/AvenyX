package com.avenyx.app.ui.reports

import android.content.Context
import com.avenyx.app.ui.screens.SiteInventoryUsageItem
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import java.io.File

object SiteInventoryUsagePdfGenerator {

    fun generate(
        context: Context,
        items: List<SiteInventoryUsageItem>
    ): File {

        val (document, file) =

            BasePdfReportGenerator.createDocument(
                "Site_Inventory_Usage_Report"
            )

        // HEADER
        BasePdfReportGenerator.addExecutiveHeader(

            document = document,

            title =
                "Site Inventory Usage Report",

            subtitle =
                "Project Consumption & Site Usage Intelligence"
        )

        // SUMMARY
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Executive Summary"
        )

        val totalSites =
            items.size

        val totalRequests =
            items.sumOf {
                it.totalRequests
            }

        val totalQuantity =
            items.sumOf {
                it.totalQuantity
            }

        val topSite =
            items.maxByOrNull {
                it.totalQuantity
            }?.siteName ?: "-"

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Total Active Sites",
            totalSites.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Total Site Requests",
            totalRequests.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Total Site Consumption",
            totalQuantity.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Highest Consuming Site",
            topSite
        )

        document.add(Paragraph("\n"))

        // TABLE TITLE
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Site Usage Intelligence"
        )

        // TABLE
        val table =

            BasePdfReportGenerator.createStyledTable(

                listOf(
                    "Site",
                    "Requests",
                    "Quantity Used",
                    "Operational Status"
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
                        item.totalRequests.toString()
                    )
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph(
                        item.totalQuantity.toString()
                    )
                )
            )

            table.addCell(
                Cell().add(

                    Paragraph(

                        when {

                            item.totalQuantity >= 100 ->
                                "HIGH CONSUMPTION"

                            item.totalQuantity >= 50 ->
                                "MODERATE"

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