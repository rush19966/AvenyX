package com.avenyx.app.ui.reports

import android.content.Context
import com.avenyx.app.ui.screens.LowStockItem
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import java.io.File

object LowStockPdfGenerator {

    fun generate(
        context: Context,
        items: List<LowStockItem>
    ): File {

        val (document, file) =

            BasePdfReportGenerator.createDocument(
                "Low_Stock_Report"
            )

        // HEADER
        BasePdfReportGenerator.addExecutiveHeader(

            document = document,

            title =
                "Inventory Intelligence Report",

            subtitle =
                "Low Stock Inventory Analytics"
        )

        // SUMMARY
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Executive Summary"
        )

        val criticalItems =
            items.count {
                it.quantity == 0L
            }

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Total Low Stock Items",
            items.size.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Critical Out Of Stock Items",
            criticalItems.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Operational Risk Level",

            when {

                criticalItems >= 10 ->
                    "HIGH"

                criticalItems >= 5 ->
                    "MEDIUM"

                else ->
                    "LOW"
            }
        )

        document.add(Paragraph("\n"))

        // TABLE TITLE
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Inventory Intelligence Table"
        )

        // TABLE
        val table =

            BasePdfReportGenerator.createStyledTable(

                listOf(
                    "Item",
                    "Department",
                    "Category",
                    "Current Stock",
                    "Minimum"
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
                    Paragraph(item.category)
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph(
                        "${item.quantity} ${item.unit}"
                    )
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph(
                        item.minimumStock.toString()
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