package com.avenyx.app.services

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class LeaveBalanceResetWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    private val firestore =
        FirebaseFirestore.getInstance()

    override fun doWork(): Result {

        val calendar =
            Calendar.getInstance()

        val month =
            calendar.get(Calendar.MONTH)

        val day =
            calendar.get(Calendar.DAY_OF_MONTH)

        // January = 0
        val isNewYear =
            month == 0 && day == 1

        if (!isNewYear) {
            return Result.success()
        }

        firestore.collection("users")
            .get()

            .addOnSuccessListener { result ->

                result.documents.forEach { doc ->

                    firestore.collection("users")
                        .document(doc.id)
                        .update(
                            mapOf(

                                "annualLeaveBalance" to 14,

                                "casualLeaveBalance" to 7,

                                "medicalLeaveUsed" to 0
                            )
                        )
                }
            }

        return Result.success()
    }
}