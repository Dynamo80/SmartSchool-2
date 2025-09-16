package com.dbsnHealth.models

import com.google.firebase.Timestamp
import java.util.Date

data class appointmentsModel(
    val id: String,
    val clinicName: String,
    val rpTime: Date?,
    var isCancelled: Boolean = false
)
