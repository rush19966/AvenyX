package com.avenyx.app.ui.reports

import android.content.Context
import com.avenyx.app.ui.screens.LeaveApprovalModel
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import java.io.File
import kotlin.math.roundToInt

object LeaveApprovalIntelligencePdfGenerator {

    fun generate(
        context: Context,
        items: List<LeaveApprovalModel>
    ): File {

        val (document, file) =

            BasePdfReportGenerator.createDocument(
                "Leave_Approval_Intelligence_Report"
            )

        // HEADER
        BasePdfReportGenerator.addExecutiveHeader(

            document = document,

            title =
                "Leave Approval Intelligence Report",

            subtitle =
                "Approval Efficiency & Leave Processing Analytics"
        )

        // SUMMARY
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Executive Summary"
        )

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

        val pending =
            items.count {
                it.status.equals(
                    "pending",
                    true
                )
            }

        val validApprovals =
            items.filter {

                it.approvedTime > it.requestTime &&
                        it.requestTime > 0
            }

        val avgApprovalHours =
            if (validApprovals.isNotEmpty()) {

                validApprovals.map {

                    val hours =
                        ((it.approvedTime - it.requestTime)
                                / (1000 * 60 * 60)).toFloat()

                    if (hours in 0f..168f)
                        hours
                    else
                        0f

                }.average().roundToInt()

            } else 0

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
            "Average Approval Time",
            "${avgApprovalHours} hours"
        )

        document.add(Paragraph("\n"))

        // TABLE TITLE
        BasePdfReportGenerator.addSectionTitle(

            document,

            "Approval Processing Intelligence"
        )

        // TABLE
        val table =

            BasePdfReportGenerator.createStyledTable(

                listOf(
                    "Staff",
                    "Status",
                    "Request Time",
                    "Approved Time",
                    "Processing Hours"
                )
            )

        items.forEach { item ->

            val approvalHours =
                if (
                    item.approvedTime > 0 &&
                    item.requestTime > 0
                ) {

                    ((item.approvedTime - item.requestTime)
                            / (1000 * 60 * 60))

                } else 0

            table.addCell(
                Cell().add(
                    Paragraph(item.staffName)
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph(item.status.uppercase())
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph(
                        item.requestTime.toString()
                    )
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph(
                        if (item.approvedTime > 0)
                            item.approvedTime.toString()
                        else
                            "-"
                    )
                )
            )

            table.addCell(
                Cell().add(
                    Paragraph(
                        if (item.status.equals("approved", true))
                            "$approvalHours h"
                        else
                            "-"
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

        BasePdfReportGenerator.openPdf(
            context,
            file
        )

        return file
    }
}