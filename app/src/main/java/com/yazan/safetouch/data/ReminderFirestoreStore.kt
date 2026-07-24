package com.yazan.safetouch.data

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.yazan.safetouch.model.FirestoreReminder
import com.yazan.safetouch.model.ReminderItem
import com.yazan.safetouch.model.toFirestoreReminder
import com.yazan.safetouch.model.toReminderItemOrNull

private const val REMINDER_FIRESTORE_LOG_TAG =
    "SafeTouchReminders"

fun saveReminderToFirestore(
    firebaseFirestore: FirebaseFirestore,
    userId: String,
    reminder: ReminderItem,
    onSuccess: () -> Unit = {},
    onFailure: (Exception) -> Unit = {}
) {
    if (userId.isBlank()) {
        return
    }

    firebaseFirestore
        .collection("users")
        .document(userId)
        .collection("reminders")
        .document(reminder.id)
        .set(
            reminder.toFirestoreReminder()
        )
        .addOnSuccessListener {
            onSuccess()
        }
        .addOnFailureListener { exception ->
            Log.e(
                REMINDER_FIRESTORE_LOG_TAG,
                "Failed to save reminder ${reminder.id}.",
                exception
            )

            onFailure(
                exception
            )
        }
}

fun loadRemindersFromFirestore(
    firebaseFirestore: FirebaseFirestore,
    userId: String,
    onSuccess: (List<ReminderItem>) -> Unit,
    onFailure: (Exception) -> Unit = {}
) {
    if (userId.isBlank()) {
        onSuccess(
            emptyList()
        )

        return
    }

    firebaseFirestore
        .collection("users")
        .document(userId)
        .collection("reminders")
        .get()
        .addOnSuccessListener { querySnapshot ->
            val reminders =
                querySnapshot
                    .documents
                    .mapNotNull { documentSnapshot ->
                        try {
                            documentSnapshot
                                .toObject(
                                    FirestoreReminder::class.java
                                )
                                ?.toReminderItemOrNull()
                        } catch (exception: Exception) {
                            Log.e(
                                REMINDER_FIRESTORE_LOG_TAG,
                                "Failed to map reminder ${documentSnapshot.id}.",
                                exception
                            )

                            null
                        }
                    }

            onSuccess(
                reminders
            )
        }
        .addOnFailureListener { exception ->
            Log.e(
                REMINDER_FIRESTORE_LOG_TAG,
                "Failed to load reminders.",
                exception
            )

            onFailure(
                exception
            )
        }
}

fun deleteReminderFromFirestore(
    firebaseFirestore: FirebaseFirestore,
    userId: String,
    reminderId: String,
    onSuccess: () -> Unit = {},
    onFailure: (Exception) -> Unit = {}
) {
    if (
        userId.isBlank() ||
        reminderId.isBlank()
    ) {
        return
    }

    firebaseFirestore
        .collection("users")
        .document(userId)
        .collection("reminders")
        .document(reminderId)
        .delete()
        .addOnSuccessListener {
            onSuccess()
        }
        .addOnFailureListener { exception ->
            Log.e(
                REMINDER_FIRESTORE_LOG_TAG,
                "Failed to delete reminder $reminderId.",
                exception
            )

            onFailure(
                exception
            )
        }
}