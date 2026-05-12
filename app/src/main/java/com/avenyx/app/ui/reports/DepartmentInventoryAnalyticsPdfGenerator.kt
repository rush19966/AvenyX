package com.avenyx.app.ui.reports

import android.content.Context
import com.avenyx.app.ui.screens.DepartmentInventoryAnalyticsItem
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import java.io.File

object DepartmentInventoryAnalyticsPdfGenerator {

    fun generate(
        context: Context,
        items: List<DepartmentInventoryAnalyticsItem>
    ): File {

        val (document, file) =

            BasePdfReportGenerator.createDocument(
                "Department_Inventory_Analytics"
            )

        // HEADER
        BasePdfReportGenerator.addExecutiveHeader(

            document = document,

            title =
                "Department Inventory Analytics",

            subtitle =
                "Department Consumption & Usage Intelligence"
        )

        // SUMMARY
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Executive Summary"
        )

        val totalDepartments =
            items.size

        val totalRequests =
            items.sumOf {
                it.totalRequests
            }

        val totalConsumption =
            items.sumOf {
                it.totalQuantity
            }

        val topDepartment =
            items.maxByOrNull {
                it.totalQuantity
            }?.department ?: "-"

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Departments Analysed",
            totalDepartments.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Total Requests",
            totalRequests.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Total Consumption",
            totalConsumption.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Highest Consuming Department",
            topDepartment
        )

        document.add(Paragraph("\n"))

        // TABLE TITLE
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Department Intelligence Table"
        )

        // TABLE
        val table =

            BasePdfReportGenerator.createStyledTable(

                listOf(
                    "Department",
                    "Requests",
                    "Quantity Used",
                    "Consumption Level"
                )
            )

        items.forEach { item ->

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

            table.addCell(
                Cell().add(

                    Paragraph(

                        when {

                            item.totalQuantity >= 100 ->
                                "HIGH"

                            item.totalQuantity >= 50 ->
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