package com.example.shieldup.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import com.example.shieldup.R
import com.example.shieldup.ui.theme.PrimaryText
import com.google.i18n.phonenumbers.PhoneNumberUtil

@Composable
fun CountryCodePicker(
    selectedCode: String,
    onCodeSelected: (String) -> Unit,
    arrowDownColor: Color = PrimaryText,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    val countryCodes = listOf( "+1", "+7", "+20", "+27", "+30", "+31", "+32",
        "+33", "+34", "+36", "+39", "+40", "+41", "+43", "+44", "+45", "+46",
        "+47", "+48", "+49", "+51", "+52", "+53", "+54", "+55", "+56", "+57",
        "+58", "+60", "+61", "+62", "+63", "+64", "+65", "+66", "+81", "+82",
        "+84", "+86", "+90", "+91", "+92", "+93", "+94", "+95", "+98", "+212",
        "+213", "+216", "+218", "+220", "+221", "+222", "+223", "+224", "+225",
        "+226", "+227", "+228", "+229", "+230", "+231", "+232", "+233", "+234",
        "+235", "+236", "+237", "+238", "+239", "+240", "+241", "+242", "+243",
        "+244", "+245", "+246", "+248", "+249", "+250", "+251", "+252", "+253",
        "+254", "+255", "+256", "+257", "+258", "+260", "+261", "+262", "+263",
        "+264", "+265", "+266", "+267", "+268", "+269", "+290", "+291", "+297",
        "+298", "+299", "+350", "+351", "+352", "+353", "+354", "+355", "+356",
        "+357", "+358", "+359", "+370", "+371", "+372", "+373", "+374", "+375",
        "+376", "+377", "+378", "+380", "+381", "+382", "+383", "+385", "+386",
        "+387", "+389", "+420", "+421", "+423", "+500", "+501", "+502", "+503",
        "+504", "+505", "+506", "+507", "+508", "+509", "+590", "+591", "+592",
        "+593", "+594", "+595", "+596", "+597", "+598", "+599", "+670", "+672",
        "+673", "+674", "+675", "+676", "+677", "+678", "+679", "+680", "+681",
        "+682", "+683", "+685", "+686", "+687", "+688", "+689", "+690", "+691",
        "+692", "+850", "+852", "+853", "+855", "+856", "+880", "+886", "+960",
        "+961", "+962", "+963", "+964", "+965", "+966", "+967", "+968", "+970",
        "+971", "+972", "+973", "+974", "+975", "+976", "+977", "+992", "+993",
        "+994", "+995", "+996", "+998" )

    Box(modifier = modifier) {

        Row(
            modifier = Modifier
                .width(85.dp)
                .height(60.dp)
                .border(
                    width = 1.dp,
                    color = Color(0x8A01366D),
                    shape = RoundedCornerShape(24.dp)
                )
                .background(Color.White, shape = RoundedCornerShape(24.dp))
                .clickable { expanded = true }
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = selectedCode,
                fontSize = 14.sp,
                color = PrimaryText
            )
            Icon(
                painter = painterResource(R.drawable.arrow_down),
                contentDescription = null,
                tint = arrowDownColor,
                modifier = Modifier.size(23.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            Modifier.background(Color.White)
        ) {
            Box(
                modifier = Modifier
                    .height(300.dp)
                    .width(120.dp)
                    .background(Color.White)
            ) {
                LazyColumn {
                    items(countryCodes) { code ->
                        DropdownMenuItem(
                            text = { Text(code) },
                            onClick = {
                                onCodeSelected(code)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}