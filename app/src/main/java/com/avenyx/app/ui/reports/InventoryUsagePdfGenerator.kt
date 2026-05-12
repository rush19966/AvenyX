package com.avenyx.app.ui.reports

import android.content.Context
import com.avenyx.app.ui.screens.InventoryUsageModel
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import java.io.File

object InventoryUsagePdfGenerator {

    fun generate(
        context: Context,
        items: List<InventoryUsageModel>
    ): File {

        val (document, file) =

            BasePdfReportGenerator.createDocument(
                "Inventory_Usage_Report"
            )

        // HEADER
        BasePdfReportGenerator.addExecutiveHeader(

            document = document,

            title =
                "Inventory Usage Intelligence Report",

            subtitle =
                "Inventory Consumption & Usage Analytics"
        )

        // SUMMARY
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Executive Summary"
        )

        val totalRequests =
            items.sumOf {
                it.totalRequests
            }

        val totalQuantity =
            items.sumOf {
                it.totalQuantity
            }

        val topItem =
            items.maxByOrNull {
                it.totalQuantity
            }?.itemName ?: "-"

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Inventory Items Analysed",
            items.size.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Total Requests",
            totalRequests.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Total Inventory Consumption",
            totalQuantity.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Most Consumed Item",
            topItem
        )

        document.add(Paragraph("\n"))

        // TABLE TITLE
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Inventory Usage Analytics"
        )

        // TABLE
        val table =

            BasePdfReportGenerator.createStyledTable(

                listOf(
                    "Inventory Item",
                    "Department",
                    "Total Requests",
                    "Quantity Used"
                )
            )

        items.forEach { item ->

            table.addCell(
                Cell().add(
                    Paragraph(item.itemName)
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph(item.department)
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