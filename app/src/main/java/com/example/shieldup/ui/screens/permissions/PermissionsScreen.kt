package com.example.shieldup.ui.screens.permissions

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.shieldup.R
import com.example.shieldup.domain.model.Game
import com.example.shieldup.domain.model.PermissionType
import com.example.shieldup.ui.components.TopBarState
import com.example.shieldup.ui.components.TopBarUiState
import com.example.shieldup.ui.theme.HomeHeaderTextStyle
import com.example.shieldup.ui.theme.gameTextStyle
import com.example.shieldup.ui.theme.tableHeaderTextStyle
import androidx.compose.ui.draw.paint
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.example.shieldup.domain.model.gamesPackages
import com.example.shieldup.ui.components.PermissionsIcons

@Composable
fun PermissionsScreen() {
    LaunchedEffect(Unit) {
        TopBarState.update(
            TopBarUiState(
                showLogo = true
            )
        )
    }
    val context = LocalContext.current
    val gamesList = remember {
        getRealGamesList(context)
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(PaddingValues(start = 12.dp, end = 12.dp, top = 0.dp, bottom = 150.dp))
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = stringResource(R.string.permissions),
            style = HomeHeaderTextStyle,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(40.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(24.dp))
                .background(Color.White, RoundedCornerShape(24.dp))
                .border(1.dp, Color(0x8A01366D), RoundedCornerShape(24.dp))
                .padding(horizontal = 12.dp, vertical = 25.dp)
        ) {
            Column {

                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min) // 👈 مهم جدًا
                        .padding(bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "اسم اللعبة",
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                        style = tableHeaderTextStyle
                    )

                    // خط
                    Spacer(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(1.dp)
                            .background(Color(0xFFBDBDBD))
                    )
                    Text(
                        text = stringResource(R.string.permissions),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                        style = tableHeaderTextStyle
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                // Rows
                gamesList.forEach { game ->
                    GameRow(game = game)
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
fun GameRow(game: Game) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // اسم اللعبة
        Text(
            text = game.name,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
            style = gameTextStyle
        )

        // الأذونات
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            PermissionsIcons(game.permissions)
        }

    }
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
                Manifest.permission.WRITE_EXTERNAL_STORAGE -> {
                    permissionsList.add(PermissionType.STORAGE)
                }
            }
        }

    } catch (e: Exception) {
        e.printStackTrace()
    }

    return permissionsList
}

fun getRealGamesList(context: Context): List<Game> {

    return gamesPackages.map { game ->
        val permissions = getAppPermissions(context, game.packageName)

        game.copy(
            permissions = permissions,
            isInstalled = try {
                context.packageManager.getPackageInfo(game.packageName, 0)
                true
            } catch (e: Exception) {
                false
            }
        )
    }
    .filter { it.isInstalled }
}

@Composable
@Preview(showBackground = true)
fun PermissionsScreenPreview(){
    PermissionsScreen()
}