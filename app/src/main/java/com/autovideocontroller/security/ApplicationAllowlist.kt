package com.autovideocontroller.security

object ApplicationAllowlist {
    // Package IDs are configurable only in-memory so forks/variants can be calibrated safely.
    private val targets = setOf("com.imaginstudio.imagetools.pixellab", "com.camerasideas.instashot")
    fun isTarget(packageName: String?) = packageName in targets
    fun isApprovedSystemSurface(packageName: String?) = packageName == "com.android.documentsui" || packageName == "com.google.android.documentsui"
    fun isAllowed(packageName: String?) = isTarget(packageName) || isApprovedSystemSurface(packageName)
}
