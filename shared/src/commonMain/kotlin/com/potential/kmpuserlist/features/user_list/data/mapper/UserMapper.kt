package com.potential.kmpuserlist.features.user_list.data.mapper

import com.potential.kmpuserlist.features.userlist.data.local.UserEntry
import com.potential.kmpuserlist.features.user_list.domain.entity.UserEntity

/** Database row to domain entity, so the rest of the app never sees SQLDelight types. */
fun UserEntry.toDomain() = UserEntity(
    localId = localId,
    remoteId = remoteId,
    name = name,
    age = age.toInt(), // SQLite integers are Long
    isSynced = isSynced
)
