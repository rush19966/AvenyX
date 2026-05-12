package com.avenyx.app.ui.reports

import android.content.Context
import com.avenyx.app.ui.screens.LeaveAnalyticsItem
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import java.io.File

object LeaveAnalyticsPdfGenerator {

    fun generate(
        context: Context,
        items: List<LeaveAnalyticsItem>
    ): File {

        val (document, file) =

            BasePdfReportGenerator.createDocument(
                "Leave_Analytics_Report"
            )

        // HEADER
        BasePdfReportGenerator.addExecutiveHeader(

            document = document,

            title =
                "Leave Analytics Intelligence",

            subtitle =
                "Executive Leave Trends & Workforce Leave Analytics"
        )

        // SUMMARY
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Executive Summary"
        )

        val totalRequests =
            items.size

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

        val rejected =
            items.count {
                it.status.equals(
                    "rejected",
                    true
                )
            }

        val topLeaveType =
            items.groupBy {
                it.leaveType
            }
                .maxByOrNull {
                    it.value.size
                }?.key ?: "-"

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Total Leave Requests",
            totalRequests.toString()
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

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Rejected Requests",
            rejected.toString()
        )

        BasePdfReportGenerator.addAnalyticsRow(
            document,
            "Most Common Leave Type",
            topLeaveType
        )

        document.add(Paragraph("\n"))

        // TABLE TITLE
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Leave Intelligence Analytics"
        )

        // TABLE
        val table =

            BasePdfReportGenerator.createStyledTable(

                listOf(
                    "Staff",
                    "Leave Type",
                    "Status",
                    "Reason"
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
                    Paragraph(item.status)
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph(item.reason)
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