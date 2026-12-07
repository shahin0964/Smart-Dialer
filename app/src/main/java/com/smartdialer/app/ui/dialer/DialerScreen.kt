package com.smartdialer.app.ui.dialer

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.smartdialer.app.data.callerid.CallerIdResult
import com.smartdialer.app.ui.components.IpCallConfigDialog
import com.smartdialer.app.ui.contacts.AddNewContactDialog
import com.smartdialer.app.ui.dialogs.ImeiInfoDialog
import com.smartdialer.app.utils.WhatsAppHelper
import com.smartdialer.app.utils.TelegramHelper
import androidx.compose.material.icons.filled.Send
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.smartdialer.app.data.repository.AppSettingsPreferences
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartdialer.app.data.model.ContactItem
import com.smartdialer.app.telecom.CallManager
import com.smartdialer.app.ui.theme.BgLight
import com.smartdialer.app.ui.theme.IpCallPurple
import com.smartdialer.app.ui.theme.LocalAppTheme
import com.smartdialer.app.ui.theme.PurplePrimary
import com.smartdialer.app.ui.theme.PurpleUltraLight
import com.smartdialer.app.ui.theme.Sim1Blue
import com.smartdialer.app.ui.theme.Sim2Green
import com.smartdialer.app.ui.theme.TextDark
import com.smartdialer.app.ui.theme.TextLightGray
import com.smartdialer.app.ui.theme.TextMuted

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DialerScreen(
    viewModel: DialerViewModel
) {
    val theme = LocalAppTheme.current
    val context = LocalContext.current
    val view = LocalView.current
    val clipboardManager = LocalClipboardManager.current
    val inputNumber by viewModel.inputNumber.collectAsState()
    val matchedContacts by viewModel.matchedContacts.collectAsState()
    val callerIdResult by viewModel.callerIdResult.collectAsState()
    val isCallerIdLoading by viewModel.isCallerIdLoading.collectAsState()
    val showIpDialog by viewModel.showIpDialog.collectAsState()
    val showAddContactDialog by viewModel.showAddContactDialog.collectAsState()
    val availableDestinations by viewModel.availableDestinations.collectAsState()
    val addContactInitialName by viewModel.addContactInitialName.collectAsState()
    val addContactInitialPhone by viewModel.addContactInitialPhone.collectAsState()
    val isSavingContact by viewModel.isSavingContact.collectAsState()
    val appSettings: AppSettingsPreferences = remember { AppSettingsPreferences(context) }

    val pasteFromClipboard = {
        val clipData = clipboardManager.getText()?.text
        if (!clipData.isNullOrBlank()) {
            val clean = clipData.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
            if (clean.isNotEmpty()) {
                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                viewModel.setNumber(inputNumber + clean)
            }
        }
    }

    if (showIpDialog) {
        IpCallConfigDialog(
            ipPreferences = viewModel.ipPreferences,
            onDismiss = { viewModel.dismissIpDialog() },
            onSaved = {
                if (inputNumber.isNotBlank()) {
                    viewModel.makeIpCall(context)
                }
            }
        )
    }

    val showImeiDialog by viewModel.showImeiDialog.collectAsState()
    val imeiInfoList by viewModel.imeiInfoList.collectAsState()

    if (showImeiDialog) {
        ImeiInfoDialog(
            infoList = imeiInfoList,
            onDismiss = { viewModel.dismissImeiDialog() }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Flexible Area (Suggestions & Caller ID)
        // Uses .weight(1f) so the Keypad and Number card below remain 100% fixed and never wobble
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(bottom = 6.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            if (matchedContacts.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(matchedContacts) { contact ->
                        ContactChip(contact = contact) {
                            viewModel.setNumber(contact.phoneNumber)
                        }
                    }
                }
            } else if (inputNumber.isNotBlank() && inputNumber.length >= 3) {
                // Live Truecaller & Operator Caller ID Banner
                CallerIdBanner(
                    callerId = callerIdResult,
                    isLoading = isCallerIdLoading,
                    inputNumber = inputNumber,
                    onSaveContact = {
                        viewModel.openAddContactDialog(
                            initialName = callerIdResult?.name ?: "",
                            initialPhone = inputNumber
                        )
                    },
                    onWhatsApp = {
                        WhatsAppHelper.openWhatsAppChat(context, inputNumber)
                    },
                    onTelegram = {
                        TelegramHelper.openTelegramChat(context, inputNumber)
                    }
                )
            }
        }

        // Bottom Fixed Area: Number Display Card + Keypad + Call Buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Number Display Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .shadow(elevation = 2.dp, shape = RoundedCornerShape(16.dp))
                    .combinedClickable(
                        onClick = { },
                        onLongClick = { pasteFromClipboard() }
                    ),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = theme.cardBackground)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (inputNumber.isEmpty()) {
                        Text(
                            text = "Enter number...",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Normal,
                            color = theme.textMuted,
                            modifier = Modifier.weight(1f)
                        )

                        // Quick Paste Button when empty
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { pasteFromClipboard() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentPaste,
                                contentDescription = "Paste",
                                tint = theme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Paste",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = theme.primary
                            )
                        }
                    } else {
                        Text(
                            text = inputNumber,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = theme.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Paste Icon Button
                            IconButton(
                                onClick = { pasteFromClipboard() },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentPaste,
                                    contentDescription = "Paste",
                                    tint = TextMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(4.dp))

                            // Backspace / Clear All Button (Single click = 1 digit, Long press = Clear all)
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .combinedClickable(
                                        onClick = {
                                            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                                            viewModel.onBackspaceClick()
                                        },
                                        onLongClick = {
                                            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                            viewModel.onClearAll()
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Backspace,
                                    contentDescription = "Backspace (Long press to clear all)",
                                    tint = TextMuted,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 3x4 Dialpad Keypad Grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
            // Row 1: 1, 2, 3
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                KeypadButton(
                    digit = "1",
                    subtext = "o_o",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        viewModel.onDigitClick("1")
                    },
                    onLongClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        val vm = appSettings.voicemailNumber
                        if (vm.isNotBlank()) {
                            CallManager.initiateCall(context, vm, 0)
                        }
                    }
                )
                Spacer(modifier = Modifier.width(14.dp))
                KeypadButton(
                    digit = "2",
                    subtext = "ABC",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        viewModel.onDigitClick("2")
                    },
                    onLongClick = {
                        val sd = appSettings.getSpeedDial(2)
                        if (sd != null && sd.first.isNotBlank()) {
                            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                            CallManager.initiateCall(context, sd.first, 0)
                        }
                    }
                )
                Spacer(modifier = Modifier.width(14.dp))
                KeypadButton(
                    digit = "3",
                    subtext = "DEF",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        viewModel.onDigitClick("3")
                    },
                    onLongClick = {
                        val sd = appSettings.getSpeedDial(3)
                        if (sd != null && sd.first.isNotBlank()) {
                            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                            CallManager.initiateCall(context, sd.first, 0)
                        }
                    }
                )
            }

            // Row 2: 4, 5, 6
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                KeypadButton(
                    digit = "4",
                    subtext = "GHI",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        viewModel.onDigitClick("4")
                    },
                    onLongClick = {
                        val sd = appSettings.getSpeedDial(4)
                        if (sd != null && sd.first.isNotBlank()) {
                            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                            CallManager.initiateCall(context, sd.first, 0)
                        }
                    }
                )
                Spacer(modifier = Modifier.width(14.dp))
                KeypadButton(
                    digit = "5",
                    subtext = "JKL",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        viewModel.onDigitClick("5")
                    },
                    onLongClick = {
                        val sd = appSettings.getSpeedDial(5)
                        if (sd != null && sd.first.isNotBlank()) {
                            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                            CallManager.initiateCall(context, sd.first, 0)
                        }
                    }
                )
                Spacer(modifier = Modifier.width(14.dp))
                KeypadButton(
                    digit = "6",
                    subtext = "MNO",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        viewModel.onDigitClick("6")
                    },
                    onLongClick = {
                        val sd = appSettings.getSpeedDial(6)
                        if (sd != null && sd.first.isNotBlank()) {
                            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                            CallManager.initiateCall(context, sd.first, 0)
                        }
                    }
                )
            }

            // Row 3: 7, 8, 9
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                KeypadButton(
                    digit = "7",
                    subtext = "PQRS",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        viewModel.onDigitClick("7")
                    },
                    onLongClick = {
                        val sd = appSettings.getSpeedDial(7)
                        if (sd != null && sd.first.isNotBlank()) {
                            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                            CallManager.initiateCall(context, sd.first, 0)
                        }
                    }
                )
                Spacer(modifier = Modifier.width(14.dp))
                KeypadButton(
                    digit = "8",
                    subtext = "TUV",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        viewModel.onDigitClick("8")
                    },
                    onLongClick = {
                        val sd = appSettings.getSpeedDial(8)
                        if (sd != null && sd.first.isNotBlank()) {
                            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                            CallManager.initiateCall(context, sd.first, 0)
                        }
                    }
                )
                Spacer(modifier = Modifier.width(14.dp))
                KeypadButton(
                    digit = "9",
                    subtext = "WXYZ",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        viewModel.onDigitClick("9")
                    },
                    onLongClick = {
                        val sd = appSettings.getSpeedDial(9)
                        if (sd != null && sd.first.isNotBlank()) {
                            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                            CallManager.initiateCall(context, sd.first, 0)
                        }
                    }
                )
            }

            // Row 4: *, 0, #
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                KeypadButton(
                    digit = "*",
                    subtext = "",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        viewModel.onDigitClick("*")
                    }
                )
                Spacer(modifier = Modifier.width(14.dp))
                KeypadButton(
                    digit = "0",
                    subtext = "+",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        viewModel.onDigitClick("0")
                    },
                    onLongClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        viewModel.onZeroLongClick()
                    }
                )
                Spacer(modifier = Modifier.width(14.dp))
                KeypadButton(
                    digit = "#",
                    subtext = "",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        viewModel.onDigitClick("#")
                    }
                )
            }
        }

        // Bottom Action Call Buttons: SIM 1, SIM 2, IP Call
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // SIM 1 (Blue)
            CallPillButton(
                title = "SIM 1",
                icon = Icons.Default.SimCard,
                backgroundColor = Sim1Blue,
                modifier = Modifier.weight(1f),
                onClick = {
                    view.performHapticFeedback(com.smartdialer.app.utils.HapticCompat.CONFIRM)
                    viewModel.callWithSim(context, 0)
                }
            )

            // SIM 2 (Green)
            CallPillButton(
                title = "SIM 2",
                icon = Icons.Default.SimCard,
                backgroundColor = Sim2Green,
                modifier = Modifier.weight(1f),
                onClick = {
                    view.performHapticFeedback(com.smartdialer.app.utils.HapticCompat.CONFIRM)
                    viewModel.callWithSim(context, 1)
                }
            )

            // IP Call (Purple)
            CallPillButton(
                title = "IP Call",
                icon = Icons.Default.Language,
                backgroundColor = IpCallPurple,
                modifier = Modifier.weight(1f),
                onClick = {
                    view.performHapticFeedback(com.smartdialer.app.utils.HapticCompat.CONFIRM)
                    viewModel.makeIpCall(context)
                },
                onLongClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    viewModel.openIpSettings()
                }
            )
        }
    }
}

    // In-App Built-in Add Contact Dialog (Phone, SIM, or Google Account)
    if (showAddContactDialog) {
        AddNewContactDialog(
            destinations = availableDestinations,
            initialName = addContactInitialName,
            initialPhone = addContactInitialPhone,
            isSaving = isSavingContact,
            onDismiss = { viewModel.closeAddContactDialog() },
            onSave = { name, phone, secPhone, email, company, dest ->
                viewModel.saveContact(
                    name = name,
                    phoneNumber = phone,
                    secondaryNumber = secPhone,
                    email = email,
                    company = company,
                    destination = dest
                )
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KeypadButton(
    digit: String,
    subtext: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    val theme = LocalAppTheme.current
    Surface(
        modifier = modifier
            .height(64.dp)
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(32.dp)),
        shape = RoundedCornerShape(32.dp),
        color = theme.dialpadButtonBg,
        // Neon rim on AMOLED skins, hairline rim on the rest – keeps keys visible on pure black
        border = androidx.compose.foundation.BorderStroke(
            width = if (theme.isAmoled) 1.dp else 0.5.dp,
            color = if (theme.isAmoled) theme.primary.copy(alpha = 0.35f) else theme.divider.copy(alpha = 0.6f)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = digit,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.dialpadText
                )
                if (subtext.isNotEmpty()) {
                    Text(
                        text = subtext,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = theme.dialpadSubText
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CallPillButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .height(52.dp)
            .shadow(elevation = 3.dp, shape = RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick
                )
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
fun ContactChip(
    contact: ContactItem,
    onClick: () -> Unit
) {
    val theme = LocalAppTheme.current

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = theme.primaryUltraLight,
        modifier = Modifier.clickable { onClick() }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = theme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = contact.name,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = theme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (contact.phoneNumber.isNotBlank()) {
                    Text(
                        text = contact.phoneNumber,
                        fontSize = 10.sp,
                        color = theme.textMuted,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun CallerIdBanner(
    callerId: CallerIdResult?,
    isLoading: Boolean,
    inputNumber: String,
    onSaveContact: () -> Unit,
    onWhatsApp: () -> Unit,
    onTelegram: () -> Unit
) {
    val theme = LocalAppTheme.current
    val isSpam = callerId?.isSpam == true

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isSpam) Color(0xFFFEE2E2).copy(alpha = 0.15f) else theme.cardBackground,
        border = BorderStroke(1.dp, if (isSpam) Color(0xFFFCA5A5) else theme.divider),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isSpam) Color(0xFFFEE2E2) else theme.primaryUltraLight,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = theme.primary
                            )
                        } else {
                            Icon(
                                imageVector = if (isSpam) Icons.Default.Warning else Icons.Default.Person,
                                contentDescription = null,
                                tint = if (isSpam) Color(0xFFDC2626) else theme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val hasName = !callerId?.name.isNullOrBlank()
                        Text(
                            text = if (hasName) callerId!!.name!! else if (isLoading) "Looking up caller..." else "${callerId?.carrier ?: "Mobile"} Subscriber",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSpam) Color(0xFFDC2626) else theme.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isSpam) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color(0xFFFEE2E2)
                            ) {
                                Text(
                                    text = "SPAM",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFDC2626),
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        } else if (callerId?.isVerified == true) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color(0xFFDCFCE7)
                            ) {
                                Text(
                                    text = "VERIFIED",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF16A34A),
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "${callerId?.carrier ?: "Searching"} • ${callerId?.location ?: "Bangladesh"}",
                        fontSize = 11.sp,
                        color = theme.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Quick Actions: WhatsApp, Telegram & Save Contact
            Row(verticalAlignment = Alignment.CenterVertically) {
                // WhatsApp Icon Button (Green)
                IconButton(
                    onClick = onWhatsApp,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = "WhatsApp",
                        tint = Color(0xFF25D366),
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Telegram Icon Button (Telegram Blue)
                IconButton(
                    onClick = onTelegram,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Telegram",
                        tint = Color(0xFF229ED9),
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Add to Contacts Button
                IconButton(
                    onClick = onSaveContact,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = "Save Contact",
                        tint = theme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

