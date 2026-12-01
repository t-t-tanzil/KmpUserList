package com.potential.kmpuserlist.features.user_list.domain.entity

/**
 * What one sync pass did. Without `stillPending` a caller cannot tell "all sent" from
 * "every request failed", so it cannot decide whether to retry.
 */
data class SyncResult(val synced: Int, val stillPending: Int)
