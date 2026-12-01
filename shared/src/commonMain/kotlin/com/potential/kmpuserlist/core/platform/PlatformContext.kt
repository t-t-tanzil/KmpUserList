package com.potential.kmpuserlist.core.platform

/**
 * What a platform needs to open its database: Context on Android, nothing
 * elsewhere. `abstract` because Android's Context is abstract and the typealias that
 * implements this must match.
 */
expect abstract class PlatformContext
