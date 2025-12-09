package com.example.gestordetarefasandroid

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Uma versão "Parcelable" da AppInfo, segura para ser passada entre atividades.
 * Contém apenas os dados de texto.
 */
@Parcelize
data class AppInfoParcelable(
    val appName: String,
    val packageName: String
) : Parcelable {
    companion object {
        fun fromAppInfo(appInfo: AppInfo): AppInfoParcelable {
            return AppInfoParcelable(appInfo.appName, appInfo.packageName)
        }
    }
}