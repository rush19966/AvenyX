package com.avenyx.app.ui.reports

import android.content.Context
import com.avenyx.app.ui.screens.StaffLeaveAnalyticsItem
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import java.io.File

object StaffLeaveAnalyticsPdfGenerator {

    fun generate(
        context: Context,
        items: List<StaffLeaveAnalyticsItem>
    ): File {

        val (document, file) =

            BasePdfReportGenerator.createDocument(
                "Staff_Leave_Analytics_Report"
            )

        // HEADER
        BasePdfReportGenerator.addExecutiveHeader(

            document = document,

            title =
                "Staff Leave Intelligence Report",

            subtitle =
                "Employee Leave Behaviour & Workforce Availability Analytics"
        )

        // SUMMARY
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Executive Summary"
        )

        val totalRequests =
            items.size

        val uniqueStaff =
            items.map {
                it.staffName
            }.distinct().size

        val approved =
            items.count {
                it.status.equals(
                    "approved",
                    true
                )
            }

        val rejected =
            items.count {
                it.status.equals(
                    "rejected",
                    true
                )
            }

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Total Leave Requests",
            totalRequests.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Employees Analysed",
            uniqueStaff.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Approved Requests",
            approved.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Rejected Requests",
            rejected.toString()
        )

        document.add(Paragraph("\n"))

        // TABLE TITLE
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Staff Leave Analytics"
        )

        // TABLE
        val table =

            BasePdfReportGenerator.createStyledTable(

                listOf(
                    "Staff",
                    "Department",
                    "Leave Type",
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
                    Paragraph(item.leaveType)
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