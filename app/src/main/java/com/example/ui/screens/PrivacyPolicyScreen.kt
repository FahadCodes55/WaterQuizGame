package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

@Composable
fun PrivacyPolicyScreen(
    onBackClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackClicked)

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = 24.dp)
            .testTag("privacy_policy_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Bar: Back button + Privacy Policy title badge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .shadow(5.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color(0xFFFFFFFF))
                    .border(2.5.dp, Color(0xFF81D4FA), CircleShape)
                    .clickable(onClick = onBackClicked)
                    .testTag("privacy_policy_back_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(id = R.string.privacy_policy_back_desc),
                    tint = Color(0xFF003366),
                    modifier = Modifier.size(26.dp)
                )
            }

            Box(
                modifier = Modifier
                    .shadow(5.dp, RoundedCornerShape(22.dp))
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF0288D1), Color(0xFF01579B))
                        )
                    )
                    .border(2.dp, Color(0xFF80DEEA), RoundedCornerShape(22.dp))
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.privacy_policy_title),
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Scrollable light frosted card over the sea background (plain text, zero external links)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .weight(1f, fill = false)
                .shadow(10.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xEBFFFFFF))
                .border(3.dp, Color(0xFF4FC3F7), RoundedCornerShape(28.dp))
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 22.dp)
                .testTag("privacy_policy_card"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(id = R.string.privacy_policy_doc_title),
                    color = Color(0xFF003366),
                    fontSize = 22.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = stringResource(id = R.string.privacy_policy_last_updated),
                    color = Color(0xFF0277BD),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = stringResource(id = R.string.privacy_policy_intro),
                color = Color(0xFF003366),
                fontSize = 15.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Medium
            )

            HorizontalDivider(color = Color(0xFFD4EEFC), thickness = 1.5.dp)

            PrivacyPolicySection(
                heading = stringResource(id = R.string.privacy_policy_h_collect),
                body = stringResource(id = R.string.privacy_policy_b_collect)
            )

            PrivacyPolicySection(
                heading = stringResource(id = R.string.privacy_policy_h_device),
                body = stringResource(id = R.string.privacy_policy_b_device)
            )

            PrivacyPolicySection(
                heading = stringResource(id = R.string.privacy_policy_h_no_ads),
                body = stringResource(id = R.string.privacy_policy_b_no_ads)
            )

            PrivacyPolicySection(
                heading = stringResource(id = R.string.privacy_policy_h_permissions),
                body = stringResource(id = R.string.privacy_policy_b_permissions)
            )

            PrivacyPolicySection(
                heading = stringResource(id = R.string.privacy_policy_h_third_parties),
                body = stringResource(id = R.string.privacy_policy_b_third_parties)
            )

            PrivacyPolicySection(
                heading = stringResource(id = R.string.privacy_policy_h_children),
                body = stringResource(id = R.string.privacy_policy_b_children)
            )

            PrivacyPolicySection(
                heading = stringResource(id = R.string.privacy_policy_h_changes),
                body = stringResource(id = R.string.privacy_policy_b_changes)
            )

            HorizontalDivider(color = Color(0xFFD4EEFC), thickness = 1.5.dp)

            PrivacyPolicySection(
                heading = stringResource(id = R.string.privacy_policy_h_contact),
                body = stringResource(id = R.string.privacy_policy_b_contact)
            )
        }
    }
}

@Composable
private fun PrivacyPolicySection(
    heading: String,
    body: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            text = heading,
            color = Color(0xFF01579B),
            fontSize = 19.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Black
        )
        Text(
            text = body,
            color = Color(0xFF003366),
            fontSize = 15.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
