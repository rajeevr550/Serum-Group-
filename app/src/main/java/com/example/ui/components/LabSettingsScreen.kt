package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import kotlin.math.roundToInt
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.net.Uri
import com.example.R
import com.example.model.LabProfile
import com.example.model.LabWorkspaceDoc
import com.example.model.TestPanelId
import com.example.ui.theme.NormalTeal
import com.example.ui.theme.NormalTealContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabSettingsScreen(
    labProfile: LabProfile,
    userDisplayName: String,
    userEmail: String,
    activeLab: LabWorkspaceDoc?,
    userLabs: List<LabWorkspaceDoc>,
    isJoiningLab: Boolean,
    onJoinLabCode: (String) -> Unit,
    onSwitchLab: (String) -> Unit,
    onCopiedLabCode: (String) -> Unit,
    onSignOut: () -> Unit,
    onSaveProfile: (LabProfile) -> Unit,
    onResetProfile: () -> Unit,
    onPickLogo: (Uri) -> Unit = {},
    onClearLogo: () -> Unit = {},
    onPickSignature: (Uri) -> Unit = {},
    onClearSignature: () -> Unit = {},
    onSavePanelRates: (Map<TestPanelId, Int>) -> Unit = {},
    onResetPanelRates: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var draft by remember(labProfile) { mutableStateOf(labProfile) }
    var joinCodeInput by remember { mutableStateOf("") }

    LaunchedEffect(labProfile) {
        draft = labProfile
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 3-Device Cloud Sync & Account Card
            item {
                SettingsGroupCard(title = "3-Device Live Cloud Sync & Account") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userDisplayName.ifBlank { "Lab Account" },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (userEmail.isNotBlank()) {
                                Text(
                                    text = userEmail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sign Out")
                        }
                    }

                    HorizontalDivider(
                        thickness = 0.6.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    )

                    if (activeLab != null) {
                        Surface(
                            color = NormalTealContainer.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudDone,
                                        contentDescription = null,
                                        tint = NormalTeal,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Active Lab Sync Code: ${activeLab.id}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = NormalTeal
                                        )
                                        Text(
                                            text = "Connected accounts: ${activeLab.memberUids.size}/10 • Instant live sync",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(activeLab.id))
                                        onCopiedLabCode(activeLab.id)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = "Copy Lab Sync Code",
                                        tint = NormalTeal
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "3 devices sync: Sabhi devices par same Google account se sign in karein, YA alag Google account par neeche Lab Sync Code dalkar Join karein.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = joinCodeInput,
                            onValueChange = { joinCodeInput = it.uppercase() },
                            label = { Text("Enter Lab Sync Code") },
                            placeholder = { Text("e.g. LAB-XXXXXX") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("join_lab_code_input")
                        )
                        Button(
                            onClick = {
                                if (joinCodeInput.isNotBlank()) {
                                    onJoinLabCode(joinCodeInput)
                                    joinCodeInput = ""
                                }
                            },
                            enabled = joinCodeInput.trim().length >= 4 && !isJoiningLab,
                            modifier = Modifier.testTag("join_lab_button")
                        ) {
                            if (isJoiningLab) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.GroupAdd,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Join")
                        }
                    }

                    if (userLabs.size > 1) {
                        Text(
                            text = "Switch Connected Lab:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            userLabs.forEach { lab ->
                                FilterChip(
                                    selected = activeLab?.id == lab.id,
                                    onClick = { onSwitchLab(lab.id) },
                                    label = { Text("${lab.id} (${lab.memberUids.size})") }
                                )
                            }
                        }
                    }
                }
            }

            item {
                SettingsGroupCard(title = "PDF Header & Footer Visibility") {
                    VisibilityToggleRow(
                        title = "Show Header on PDF",
                        subtitle = "Turn off when printing on pre-printed letterhead",
                        checked = draft.showHeader,
                        onCheckedChange = { draft = draft.copy(showHeader = it) },
                        testTag = "switch_show_header"
                    )
                    HorizontalDivider(
                        thickness = 0.6.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    )
                    VisibilityToggleRow(
                        title = "Show Footer on PDF",
                        subtitle = "Wish line, badge, collection note & disclaimer",
                        checked = draft.showFooter,
                        onCheckedChange = { draft = draft.copy(showFooter = it) },
                        testTag = "switch_show_footer"
                    )
                    HorizontalDivider(
                        thickness = 0.6.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    )
                    VisibilityToggleRow(
                        title = "Show Signature on PDF",
                        subtitle = "Lab technician & doctor signature block",
                        checked = draft.showSignature,
                        onCheckedChange = { draft = draft.copy(showSignature = it) },
                        testTag = "switch_show_signature"
                    )
                    HorizontalDivider(
                        thickness = 0.6.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Print Header Height / Top Space",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = "Kam (-12mm) ya zyada (+45mm) karein; pre-printed pad fit ke liye",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = NormalTealContainer
                            ) {
                                Text(
                                    text = if (draft.headerOffsetMm > 0) "+${draft.headerOffsetMm} mm" else "${draft.headerOffsetMm} mm",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NormalTeal,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Slider(
                            value = draft.headerOffsetMm.toFloat(),
                            onValueChange = {
                                draft = draft.copy(headerOffsetMm = it.roundToInt().coerceIn(-12, 45))
                            },
                            valueRange = -12f..45f,
                            modifier = Modifier.testTag("slider_header_offset")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    draft = draft.copy(headerOffsetMm = (draft.headerOffsetMm - 2).coerceIn(-12, 45))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("-2 mm")
                            }
                            OutlinedButton(
                                onClick = { draft = draft.copy(headerOffsetMm = 0) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Reset 0")
                            }
                            OutlinedButton(
                                onClick = {
                                    draft = draft.copy(headerOffsetMm = (draft.headerOffsetMm + 2).coerceIn(-12, 45))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("+2 mm")
                            }
                        }
                    }
                }
            }

            item {
                SettingsGroupCard(title = "Header & Contact") {
                    SettingField("Lab Name", draft.labName) { draft = draft.copy(labName = it) }
                    SettingField("Auth Line", draft.authLine) { draft = draft.copy(authLine = it) }
                    SettingField("Banner Subtitle", draft.centreSubtitle) { draft = draft.copy(centreSubtitle = it) }
                    SettingField("Address", draft.address) { draft = draft.copy(address = it) }
                    SettingField("Mobile", draft.mobile) { draft = draft.copy(mobile = it) }
                }
            }

            item {
                SettingsGroupCard(title = "Doctors & Signatures") {
                    SettingField("Sample Collection Note", draft.collectionNote) { draft = draft.copy(collectionNote = it) }
                    SettingField("Center Signature Label", draft.technicianLabel) { draft = draft.copy(technicianLabel = it) }
                    SettingField("Right Doctor Name", draft.rightDoctorName) { draft = draft.copy(rightDoctorName = it) }
                    SettingField("Right Doctor Qualification", draft.rightDoctorQualification) {
                        draft = draft.copy(rightDoctorQualification = it)
                    }
                    SettingField("Registration Number", draft.rightDoctorReg) { draft = draft.copy(rightDoctorReg = it) }
                }
            }

            item {
                SettingsGroupCard(title = "Footer & Notes") {
                    SettingField("Wish Line", draft.wishLine) { draft = draft.copy(wishLine = it) }
                    SettingField("Footer Badge", draft.footerBadge) { draft = draft.copy(footerBadge = it) }
                    SettingField("Footer Tagline", draft.footerTagline) { draft = draft.copy(footerTagline = it) }
                    OutlinedTextField(
                        value = draft.disclaimer,
                        onValueChange = { draft = draft.copy(disclaimer = it) },
                        label = { Text("Disclaimer Note") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onResetProfile,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reset_lab_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset Default")
                    }

                    Button(
                        onClick = { onSaveProfile(draft) },
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("save_lab_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Save,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_save_lab_settings))
                    }
                }
            }

            // Real Lab Logo & Doctor Signature Upload (Zero-Permission Android Photo Picker)
            item(key = "lab_branding_images") {
                LabBrandingImagesCard(
                    logoImagePath = labProfile.logoImagePath,
                    signatureImagePath = labProfile.signatureImagePath,
                    onPickLogo = onPickLogo,
                    onClearLogo = onClearLogo,
                    onPickSignature = onPickSignature,
                    onClearSignature = onClearSignature
                )
            }

            // Editable 23-Panel Test Rate List (₹)
            item(key = "test_rate_list") {
                TestRateListCard(
                    currentRatesEncoded = labProfile.customRatesEncoded,
                    onSaveRates = onSavePanelRates,
                    onResetRates = onResetPanelRates
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun VisibilityToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}

@Composable
private fun SettingField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}
