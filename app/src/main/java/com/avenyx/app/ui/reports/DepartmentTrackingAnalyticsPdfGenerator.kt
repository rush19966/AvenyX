package com.avenyx.app.ui.reports

import android.content.Context
import com.avenyx.app.ui.screens.DepartmentTrackingItem
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import java.io.File

object DepartmentTrackingAnalyticsPdfGenerator {

    fun generate(
        context: Context,
        items: List<DepartmentTrackingItem>
    ): File {

        val (document, file) =

            BasePdfReportGenerator.createDocument(
                "Department_Tracking_Analytics"
            )

        // HEADER
        BasePdfReportGenerator.addExecutiveHeader(

            document = document,

            title =
                "Department Tracking Intelligence",

            subtitle =
                "Department Workforce Activity & Attendance Analytics"
        )

        // SUMMARY
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Executive Summary"
        )

        val totalDepartments =
            items.size

        val totalVisits =
            items.sumOf {
                it.totalVisits
            }

        val totalStaff =
            items.sumOf {
                it.uniqueStaff
            }

        val topDepartment =
            items.maxByOrNull {
                it.totalVisits
            }?.department ?: "-"

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Departments Analysed",
            totalDepartments.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Total Workforce Visits",
            totalVisits.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Total Staff Coverage",
            totalStaff.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Highest Activity Department",
            topDepartment
        )

        document.add(Paragraph("\n"))

        // TABLE TITLE
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Department Workforce Intelligence"
        )

        // TABLE
        val table =

            BasePdfReportGenerator.createStyledTable(

                listOf(
                    "Department",
                    "Visits",
                    "Staff",
                    "Operational Activity"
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
                        item.totalVisits.toString()
                    )
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph(
                        item.uniqueStaff.toString()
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