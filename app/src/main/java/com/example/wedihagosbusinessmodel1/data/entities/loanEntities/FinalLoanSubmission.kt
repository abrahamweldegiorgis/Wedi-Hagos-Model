package com.example.wedihagosbusinessmodel1.data.entities.loanEntities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Farmer
import java.time.LocalDate

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = Farmer::class,
            parentColumns = ["farmerId"],
            childColumns = ["farmerIdLoanFk"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class FinalLoanSubmission(
    @PrimaryKey(autoGenerate = true)
    val finalLoanSubmissionId: Int = 0,
    val investorDate: LocalDate? = null,
    val investorName: String = "",
    val investorSignature: ByteArray? = null,
    val farmerDate: LocalDate? = null ,
    val farmerName: String = "",
    val farmerSignature: ByteArray? = null,
    val description: String = "",
    val farmerIdLoanFk: Int
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as FinalLoanSubmission

        if (finalLoanSubmissionId != other.finalLoanSubmissionId) return false
        if (investorDate != other.investorDate) return false
        if (investorName != other.investorName) return false
        if (investorSignature != null) {
            if (other.investorSignature == null) return false
            if (!investorSignature.contentEquals(other.investorSignature)) return false
        } else if (other.investorSignature != null) return false
        if (farmerDate != other.farmerDate) return false
        if (farmerName != other.farmerName) return false
        if (farmerSignature != null) {
            if (other.farmerSignature == null) return false
            if (!farmerSignature.contentEquals(other.farmerSignature)) return false
        } else if (other.farmerSignature != null) return false
        if (description != other.description) return false
        if (farmerIdLoanFk != other.farmerIdLoanFk) return false

        return true
    }

    override fun hashCode(): Int {
        var result = finalLoanSubmissionId
        result = 31 * result + (investorDate?.hashCode() ?: 0)
        result = 31 * result + investorName.hashCode()
        result = 31 * result + (investorSignature?.contentHashCode() ?: 0)
        result = 31 * result + (farmerDate?.hashCode() ?: 0)
        result = 31 * result + farmerName.hashCode()
        result = 31 * result + (farmerSignature?.contentHashCode() ?: 0)
        result = 31 * result + description.hashCode()
        result = 31 * result + farmerIdLoanFk
        return result
    }
}



