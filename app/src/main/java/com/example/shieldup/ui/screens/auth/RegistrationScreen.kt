package com.example.shieldup.ui.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.shieldup.R
import com.example.shieldup.navigation.Screen
import com.example.shieldup.ui.components.AppButton
import com.example.shieldup.ui.components.TopBarState
import com.example.shieldup.ui.components.TopBarUiState
import com.example.shieldup.ui.theme.AboutUsTextStyle
import com.example.shieldup.ui.theme.PrimaryBlue
import com.example.shieldup.ui.theme.PrimaryText

@Composable
fun RegistrationScreen(navController: NavHostController) {
    LaunchedEffect(Unit) {
        TopBarState.update(
            TopBarUiState()
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(100.dp))

        Image(
            painter = painterResource(id = R.drawable.logo1_edit),
            contentDescription = "App Logo",
            modifier = Modifier.size(width = 218.dp, height = 201.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(35.dp))

        AppButton(
            text = stringResource(id = R.string.sign_in),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(300.dp)
                .height(60.dp),
            onClick = {
                navController.navigate(Screen.Login.route)
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        AppButton(
            text = stringResource(id = R.string.add_New_account),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(300.dp)
                .height(60.dp),
            onClick = {
                navController.navigate(Screen.SignUp.route)
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(id = R.string.about_us),
            modifier = Modifier
                .padding(top = 16.dp)
                .clickable {
                    navController.navigate(Screen.About.route)
                },
            color = PrimaryBlue,
            style = AboutUsTextStyle
        )

    }
}
