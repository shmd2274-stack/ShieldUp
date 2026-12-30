// AppUtils.kt
package com.example.shieldup.ui.screens.games

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import com.example.shieldup.domain.model.Game
import com.example.shieldup.domain.model.PermissionType
import com.example.shieldup.domain.model.gamesPackages

fun getInstalledGamesWithPermissions(context: Context): List<Game> {
    val installedGames = mutableListOf<Game>()
    val packageManager = context.packageManager

    for (game in gamesPackages) {
        try {
            packageManager.getPackageInfo(game.packageName, 0)

            val permissions = getAppPermissions(context, game.packageName)

            installedGames.add(
                game.copy(
                    isInstalled = true,
                    permissions = permissions
                )
            )
        } catch (e: Exception) {
            // اللعبة غير مثبتة
        }
    }

    return installedGames
}

fun getAppPermissions(context: Context, packageName: String): List<PermissionType> {
    val pm = context.packageManager
    val permissionsList = mutableListOf<PermissionType>()

    try {
        val packageInfo = pm.getPackageInfo(
            packageName,
            PackageManager.GET_PERMISSIONS
        )

        val requestedPermissions = packageInfo.requestedPermissions ?: emptyArray()

        requestedPermissions.forEach { permission ->
            when (permission) {
                Manifest.permission.CAMERA -> {
                    permissionsList.add(PermissionType.CAMERA)
                }
                Manifest.permission.RECORD_AUDIO -> {
                    permissionsList.add(PermissionType.MICROPHONE)
                }
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION -> {
                    permissionsList.add(PermissionType.LOCATION)
                }
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_AUDIO -> {
                    if (!permissionsList.contains(PermissionType.STORAGE)) {
                        permissionsList.add(PermissionType.STORAGE)
                    }
                }
            }
        }

    } catch (e: Exception) {
        e.printStackTrace()
    }

    return permissionsList
}