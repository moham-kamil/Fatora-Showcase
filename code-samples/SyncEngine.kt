// Production excerpt from SyncStorage.kt. Package, imports and supporting types omitted.

internal class SyncEngine(private val local: SyncLocal, private val remote: SyncRemote) {
    suspend fun run() {
        local.initialize()
        val verifying = local.needsCloudCheck()
        val anchor = if (verifying) local.latestRemote() else null
        val cloudHead = if (verifying) remote.recoveryHead() else 0
        if (verifying) {
            val cursor = local.cursor()
            val sequence = anchor?.sequence ?: 0
            if (sequence !in cursor..cloudHead ||
                (anchor != null && remote.pull(sequence - 1, 1).singleOrNull() != anchor)) {
                throw BackupCloudHistoryException()
            }
        }
        pull()
        if (verifying) {
            if (local.cursor() < cloudHead) throw BackupCloudHistoryException()
            local.cloudChecked()
        }
        var pushed = false
        while (true) {
            val batch = local.pending(20)
            if (batch.isEmpty()) break
            for (row in batch) {
                try {
                    SyncValue.decode(checkNotNull(row.pending)).validateIncoming()
                    local.acknowledge(row, remote.push(row))
                    pushed = true
                } catch (conflict: SyncConflict) {
                    local.conflict(row, conflict)
                } catch (failure: Exception) {
                    val rejected = failure is FirebaseFirestoreException &&
                        failure.code == FirebaseFirestoreException.Code.INVALID_ARGUMENT
                    if (!rejected && failure !is IllegalArgumentException && failure !is JSONException &&
                        failure !is SQLiteConstraintException) throw failure
                    local.conflict(row, SyncConflict(SyncConflictReason.REJECTED, null))
                }
            }
        }
        if (pushed) pull()
    }

    private suspend fun pull() {
        do {
            val cursor = local.cursor()
            val changes = remote.pull(cursor, 50)
            if (changes.withIndex().any { (index, event) -> event.sequence != cursor + index + 1 }) {
                throw BackupCloudHistoryException()
            }
            for (event in changes) {
                try {
                    local.ingest(event)
                } catch (failure: Exception) {
                    if (failure !is SyncConflict && failure !is IllegalArgumentException &&
                        failure !is JSONException && failure !is SQLiteConstraintException) throw failure
                    local.holdEvent(event)
                }
            }
        } while (changes.size == 50)
    }
}
