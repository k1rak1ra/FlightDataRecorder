package net.k1ra.flight_data_recorder_server.viewmodel.housekeeping

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import net.k1ra.flight_data_recorder_server.model.dao.logging.LogsDao
import net.k1ra.flight_data_recorder_server.utils.Constants
import org.jetbrains.exposed.v1.core.less
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.toKotlinInstant

object HousekeepingViewModel {
    fun pruneOldLogs() = transaction {
        println("Pruning old logs!")
        val deletedCount = LogsDao.LogsTable
            .deleteWhere { LogsDao.LogsTable.datetime less Clock.systemUTC().instant().toKotlinInstant().minus(
                Constants.DEFAULT_LOG_RETENTION_POLICY_HOURS.hours
            ).toLocalDateTime(TimeZone.UTC) }

        println("Deleted $deletedCount old logs")
    }
}