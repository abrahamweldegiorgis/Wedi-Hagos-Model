package com.example.wedihagosbusinessmodel1.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.wedihagosbusinessmodel1.data.converters.DataConverter
import com.example.wedihagosbusinessmodel1.data.dao.CodeDao
import com.example.wedihagosbusinessmodel1.data.dao.ExpenseDao
import com.example.wedihagosbusinessmodel1.data.dao.FarmerDealDao
import com.example.wedihagosbusinessmodel1.data.dao.LoanDao
import com.example.wedihagosbusinessmodel1.data.dao.NoteDao
import com.example.wedihagosbusinessmodel1.data.dao.ReportDao
import com.example.wedihagosbusinessmodel1.data.dao.SellsDao
import com.example.wedihagosbusinessmodel1.data.dao.TransactionDao
import com.example.wedihagosbusinessmodel1.data.dao.WorkFlowDao
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Commission
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Farmer
import com.example.wedihagosbusinessmodel1.data.entities.dealEntities.Product
import com.example.wedihagosbusinessmodel1.data.entities.loanEntities.FinalLoanSubmission
import com.example.wedihagosbusinessmodel1.data.entities.loanEntities.Loan
import com.example.wedihagosbusinessmodel1.data.entities.noteEntities.Note
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Code
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Expense
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerExpense
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.FarmerPayment
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.GeneralTransported
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Report
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.ReportSubmission
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.Sells
import com.example.wedihagosbusinessmodel1.data.entities.transaction.TokenFactur
import com.example.wedihagosbusinessmodel1.data.entities.workFlowEntity.Budget

@TypeConverters(value = [DataConverter::class])
@Database(
    entities = [
        Farmer::class,
        Commission::class,
        Product::class,
        Loan::class,
        GeneralTransported::class,
        Code::class,
        Sells::class,
        FarmerPayment::class,
        Expense::class,
        FarmerExpense::class,
        Report::class,
        ReportSubmission::class,
        FinalLoanSubmission::class,
        Note::class,
        Budget::class,
        TokenFactur::class
    ],
    version = 3,
    exportSchema = true
)
abstract class FarmerDatabase : RoomDatabase() {

    abstract fun farmerDealDao(): FarmerDealDao
    abstract fun loanDao(): LoanDao
    abstract fun codeDao(): CodeDao
    abstract fun sellsDao(): SellsDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun reportDao(): ReportDao
    abstract fun noteDao(): NoteDao
    abstract fun workFlowDao(): WorkFlowDao
    abstract fun transactionDao(): TransactionDao


    companion object {

        private val migration_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS `TokenFactur` (
                `tokenFacturId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `sellsDte` TEXT NOT NULL,
                `farmerName` TEXT NOT NULL,
                `sharedFarmerName` TEXT NOT NULL,
                `product` TEXT NOT NULL,
                `takerName` TEXT NOT NULL,
                `tokenDate` TEXT
            )
            """.trimIndent()
                )
            }
        }

        private val migration_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Step 1: Create new table with the new column + foreign key
                db.execSQL("""
            CREATE TABLE IF NOT EXISTS `FarmerPayment_new` (
                `farmerPaymentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `code` TEXT NOT NULL,
                `sharedFarmerName` TEXT NOT NULL,
                `farmerName` TEXT NOT NULL,
                `quantity` INTEGER NOT NULL,
                `pureKg` REAL NOT NULL,
                `farmerKg` REAL NOT NULL,
                `price` REAL NOT NULL,
                `farmerSells` REAL NOT NULL,
                `productTransportType` TEXT NOT NULL,
                `productTransport` REAL NOT NULL,
                `total` REAL NOT NULL,
                `status` TEXT NOT NULL,
                `date` TEXT NOT NULL,
                `product` TEXT NOT NULL,
                `address` TEXT NOT NULL,
                `sellIdFK` INTEGER NOT NULL,
                FOREIGN KEY(`sellIdFK`) REFERENCES `Sells`(`sellId`) ON DELETE CASCADE
            )
        """)

                // Step 2: Copy existing data into new table (set sellIdFK = 0 or some default)
                db.execSQL("""
            INSERT INTO FarmerPayment_new (
                farmerPaymentId, code, sharedFarmerName, farmerName, quantity, pureKg, farmerKg, 
                price, farmerSells, productTransportType, productTransport, total, status, date, 
                product, address, sellIdFK
            )
            SELECT farmerPaymentId, code, sharedFarmerName, farmerName, quantity, pureKg, farmerKg, 
                   price, farmerSells, productTransportType, productTransport, total, status, date, 
                   product, address, 0 as sellIdFK
            FROM FarmerPayment
        """)

                // Step 3: Drop old table
                db.execSQL("DROP TABLE FarmerPayment")

                // Step 4: Rename new table
                db.execSQL("ALTER TABLE FarmerPayment_new RENAME TO FarmerPayment")
            }
        }



        @Volatile
        var INSTANCE: FarmerDatabase? = null

        fun getInstance(context: Context): FarmerDatabase {
            synchronized(this) {
                return INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FarmerDatabase::class.java,
                    "farmerDeal_db"
                )
//                    .fallbackToDestructiveMigration() //use this to destroy the database and recreate it
//                    .addMigrations(migration_1_2)  // use to migrate the existing database to the new version without losing the data
//                    .setJournalMode(RoomDatabase.JournalMode.TRUNCATE) // to create a database
//                    .addMigrations(migration_2_3)
                    .build().also {
                        INSTANCE = it
                    }
            }
        }
    }
}