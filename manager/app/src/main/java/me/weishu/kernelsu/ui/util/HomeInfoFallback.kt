package me.weishu.kernelsu.ui.util

import me.weishu.kernelsu.ui.util.module.LatestVersionInfo

/** Safe local fallbacks for upstream home info helpers not backed by this build's ksud. */
fun getKpmVersion(): String = ""
fun getKpmModuleCount(): Int = 0
fun checkNewCiVersion(): LatestVersionInfo = LatestVersionInfo()
