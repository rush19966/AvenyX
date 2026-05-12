package com.avenyx.app.ui.reports

import android.content.Context
import com.avenyx.app.ui.screens.LeaveCalendarItem
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import java.io.File

object LeaveCalendarIntelligencePdfGenerator {

    fun generate(
        context: Context,
        items: List<LeaveCalendarItem>
    ): File {

        val (document, file) =

            BasePdfReportGenerator.createDocument(
                "Leave_Calendar_Intelligence_Report"
            )

        // HEADER
        BasePdfReportGenerator.addExecutiveHeader(

            document = document,

            title =
                "Leave Calendar Intelligence",

            subtitle =
                "Leave Scheduling & Workforce Availability Analytics"
        )

        // SUMMARY
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Executive Summary"
        )

        val totalLeaves =
            items.size

        val uniqueStaff =
            items.map {
                it.staffName
            }.distinct().size

        val approvedLeaves =
            items.count {
                it.status.equals(
                    "approved",
                    true
                )
            }

        val leaveTypes =
            items.map {
                it.leaveType
            }.distinct().size

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Total Leave Events",
            totalLeaves.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Employees Scheduled",
            uniqueStaff.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Approved Leave Events",
            approvedLeaves.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Leave Categories",
            leaveTypes.toString()
        )

        document.add(Paragraph("\n"))

        // TABLE TITLE
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Leave Calendar Analytics"
        )

        // TABLE
        val table =

            BasePdfReportGenerator.createStyledTable(

                listOf(
                    "Staff",
                    "Leave Type",
                    "Start Date",
                    "End Date",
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
                    Paragraph(item.leaveType)
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph(item.startDate)
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph(item.endDate)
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