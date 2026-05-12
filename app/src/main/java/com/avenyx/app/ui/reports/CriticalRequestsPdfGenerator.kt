package com.avenyx.app.ui.reports

import android.content.Context
import com.avenyx.app.ui.screens.CriticalRequestItem
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import java.io.File

object CriticalRequestsPdfGenerator {

    fun generate(
        context: Context,
        items: List<CriticalRequestItem>
    ): File {

        val (document, file) =

            BasePdfReportGenerator.createDocument(
                "Critical_Requests_Report"
            )

        // HEADER
        BasePdfReportGenerator.addExecutiveHeader(

            document = document,

            title =
                "Critical Inventory Requests Report",

            subtitle =
                "Priority Escalation & Operational Risk Analytics"
        )

        // SUMMARY
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Executive Summary"
        )

        val criticalCount =
            items.count {
                it.priority.equals(
                    "Critical",
                    true
                )
            }

        val highCount =
            items.count {
                it.priority.equals(
                    "High",
                    true
                )
            }

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Total Escalated Requests",
            items.size.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Critical Priority Requests",
            criticalCount.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "High Priority Requests",
            highCount.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Operational Risk Level",

            when {

                criticalCount >= 15 ->
                    "HIGH"

                criticalCount >= 7 ->
                    "MEDIUM"

                else ->
                    "LOW"
            }
        )

        document.add(Paragraph("\n"))

        // TABLE TITLE
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Critical Request Intelligence"
        )

        // TABLE
        val table =

            BasePdfReportGenerator.createStyledTable(

                listOf(
                    "Item",
                    "Requested By",
                    "Site",
                    "Priority",
                    "Quantity",
                    "Status"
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
                    Paragraph(item.requestedBy)
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph(item.siteName)
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph(item.priority)
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph(item.quantity.toString())
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph(item.status)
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