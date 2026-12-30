package com.example.shieldup.ui.screens.welcome

import androidx.compose.foundation.Image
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.shieldup.R
import com.example.shieldup.ui.components.AppButton
import com.example.shieldup.ui.components.TopBarState
import com.example.shieldup.ui.components.TopBarUiState
import com.example.shieldup.ui.theme.PrimaryText
import com.example.shieldup.ui.theme.WelcomeTextStyle

@Composable
fun WelcomeScreen(onStartClick: () -> Unit) {
    LaunchedEffect(Unit) {
        TopBarState.update(
            TopBarUiState()
        )
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(95.dp))

        Text(
            text = stringResource(id = R.string.welcome),
            style = WelcomeTextStyle,
            color = PrimaryText,
        )

        Spacer(modifier = Modifier.height(50.dp))

        Image(
            painter = painterResource(id = R.drawable.logo1_edit),
            contentDescription = "App Logo",
            modifier = Modifier.size(width = 218.dp, height = 201.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(50.dp))

        AppButton(
            onClick = onStartClick,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(255.dp)
                .height(60.dp),
        )
    }
}
@Preview(showBackground = true)
@Composable
fun WelcomeScreenPreview() {
    WelcomeScreen(onStartClick = {})
}