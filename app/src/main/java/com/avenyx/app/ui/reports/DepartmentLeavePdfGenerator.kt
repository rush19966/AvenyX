package com.avenyx.app.ui.reports

import android.content.Context
import com.avenyx.app.ui.screens.DepartmentLeaveItem
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import java.io.File

object DepartmentLeavePdfGenerator {

    fun generate(
        context: Context,
        items: List<DepartmentLeaveItem>
    ): File {

        val (document, file) =

            BasePdfReportGenerator.createDocument(
                "Department_Leave_Report"
            )

        // HEADER
        BasePdfReportGenerator.addExecutiveHeader(

            document = document,

            title =
                "Department Leave Intelligence",

            subtitle =
                "Department Leave Distribution & Workforce Availability Analytics"
        )

        // SUMMARY
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Executive Summary"
        )

        val totalRequests =
            items.size

        val departments =
            items.map {
                it.department
            }.distinct().size

        val approved =
            items.count {
                it.status.equals(
                    "approved",
                    true
                )
            }

        val pending =
            items.count {
                it.status.equals(
                    "pending",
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
            "Departments Analysed",
            departments.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Approved Requests",
            approved.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Pending Requests",
            pending.toString()
        )

        document.add(Paragraph("\n"))

        // TABLE TITLE
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Department Leave Analytics"
        )

        // TABLE
        val table =

            BasePdfReportGenerator.createStyledTable(

                listOf(
                    "Department",
                    "Staff",
                    "Leave Type",
                    "Status"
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
                    Paragraph(item.staffName)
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