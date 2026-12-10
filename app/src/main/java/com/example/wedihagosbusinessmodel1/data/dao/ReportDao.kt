package com.example.wedihagosbusinessmodel1.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Report
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.ReportSubmission
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface ReportDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVariance(report: Report)

    @Update
    suspend fun updateVariance(report: Report)

    @Delete
    suspend fun deleteVariance(report: Report)

    @Query("SELECT * FROM report WHERE date = :date")
    fun getVarianceByDate(date: LocalDate): Flow<List<Report>>

    @Query("SELECT * FROM report")
    fun getAllVariance(): Flow<List<Report>>


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReportSubmission(reportSubmission: ReportSubmission)

    @Update
    suspend fun updateReportSubmission(reportSubmission: ReportSubmission)

    @Delete
    suspend fun deleteReportSubmission(reportSubmission: ReportSubmission)

    @Query("SELECT * FROM reportSubmission WHERE date = :date")
    fun getReportSubmissionByDate(date: LocalDate): Flow<ReportSubmission?>



}