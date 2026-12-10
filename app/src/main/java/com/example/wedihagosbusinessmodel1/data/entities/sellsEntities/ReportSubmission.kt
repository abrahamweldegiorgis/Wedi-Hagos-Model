package com.example.wedihagosbusinessmodel1.data.entities.sellsEntities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity
data class ReportSubmission (
    @PrimaryKey(autoGenerate = true)
    val reportSubmissionId: Int = 0,
    val reporterName: String = "",
    val reviewerName: String = "",
    val reporterSignature: ByteArray? = null,
    val reviewerSignature: ByteArray? = null,
    val date: LocalDate
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as ReportSubmission

        if (reportSubmissionId != other.reportSubmissionId) return false
        if (reporterName != other.reporterName) return false
        if (reviewerName != other.reviewerName) return false
        if (reporterSignature != null) {
            if (other.reporterSignature == null) return false
            if (!reporterSignature.contentEquals(other.reporterSignature)) return false
        } else if (other.reporterSignature != null) return false
        if (reviewerSignature != null) {
            if (other.reviewerSignature == null) return false
            if (!reviewerSignature.contentEquals(other.reviewerSignature)) return false
        } else if (other.reviewerSignature != null) return false
        if (date != other.date) return false

        return true
    }

    override fun hashCode(): Int {
        var result = reportSubmissionId
        result = 31 * result + reporterName.hashCode()
        result = 31 * result + reviewerName.hashCode()
        result = 31 * result + (reporterSignature?.contentHashCode() ?: 0)
        result = 31 * result + (reviewerSignature?.contentHashCode() ?: 0)
        result = 31 * result + date.hashCode()
        return result
    }
}