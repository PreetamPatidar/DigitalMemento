package com.example.digitalmemento.ui.organizer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.digitalmemento.data.model.Event
import com.example.digitalmemento.ui.components.PrimaryButton
import com.example.digitalmemento.ui.components.SecondaryButton
import com.example.digitalmemento.ui.theme.AccentCyan
import com.example.digitalmemento.ui.theme.AccentGold
import com.example.digitalmemento.ui.theme.AccentSilver
import com.example.digitalmemento.ui.theme.DarkBackground
import com.example.digitalmemento.ui.theme.DarkSurface
import com.example.digitalmemento.ui.theme.DarkSurfaceBorder
import com.example.digitalmemento.ui.theme.DarkSurfaceElevated
import com.example.digitalmemento.ui.theme.ErrorRed
import com.example.digitalmemento.ui.theme.PrimaryBlue
import com.example.digitalmemento.ui.theme.TextMuted
import com.example.digitalmemento.ui.theme.TextPrimary
import com.example.digitalmemento.ui.theme.TextSecondary
import com.example.digitalmemento.utils.Constants
import com.example.digitalmemento.utils.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateMementoScreen(
    viewModel: OrganizerViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToCreateEvent: () -> Unit,
    onMementoCreated: (String) -> Unit
) {
    val eventsState by viewModel.eventsState.collectAsState()
    val selectedEvent by viewModel.selectedEvent.collectAsState()
    val recipientName by viewModel.recipientName.collectAsState()
    val recipientDesignation by viewModel.recipientDesignation.collectAsState()
    val appreciationMessage by viewModel.appreciationMessage.collectAsState()
    val selectedTrophy by viewModel.selectedTrophy.collectAsState()

    val selectedEventError by viewModel.selectedEventError.collectAsState()
    val recipientNameError by viewModel.recipientNameError.collectAsState()
    val recipientDesignationError by viewModel.recipientDesignationError.collectAsState()
    val appreciationMessageError by viewModel.appreciationMessageError.collectAsState()

    val createState by viewModel.createMementoState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var isEventDropdownExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(createState) {
        if (createState is UiState.Error) {
            snackbarHostState.showSnackbar((createState as UiState.Error).message)
            viewModel.resetCreateMementoState()
        }
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Create Digital Memento", fontWeight = FontWeight.Bold, color = TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Text(
                text = "Memento Configuration",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "Personalize this award with recipient role, citation, and 3D trophy model",
                fontSize = 13.sp,
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
            )

            // Form Container
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.SolidColor(DarkSurfaceBorder)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    // Event Selector
                    Text("Select Event", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))

                    val events = (eventsState as? UiState.Success)?.data ?: emptyList()
                    if (events.isEmpty()) {
                        Text(
                            text = "No events available. Please create an event first.",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SecondaryButton(
                            text = "+ Create An Event",
                            onClick = onNavigateToCreateEvent
                        )
                    } else {
                        ExposedDropdownMenuBox(
                            expanded = isEventDropdownExpanded,
                            onExpandedChange = { isEventDropdownExpanded = !isEventDropdownExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedEvent?.name ?: "",
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(androidx.compose.material3.ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true),
                                placeholder = { Text("Choose ceremony/event", color = TextMuted) },
                                leadingIcon = { Icon(Icons.Default.Event, contentDescription = null, tint = TextSecondary) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isEventDropdownExpanded) },
                                isError = selectedEventError != null,
                                supportingText = selectedEventError?.let { { Text(it, color = ErrorRed) } },
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryBlue,
                                    unfocusedBorderColor = DarkSurfaceBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                )
                            )

                            ExposedDropdownMenu(
                                expanded = isEventDropdownExpanded,
                                onDismissRequest = { isEventDropdownExpanded = false },
                                modifier = Modifier.background(DarkSurfaceElevated)
                            ) {
                                events.forEach { event ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(event.name, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                                Text(event.organizationName, fontSize = 12.sp, color = TextSecondary)
                                            }
                                        },
                                        onClick = {
                                            viewModel.selectedEvent.value = event
                                            viewModel.selectedEventError.value = null
                                            isEventDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Recipient Name
                    Text("Recipient Name", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = recipientName,
                        onValueChange = {
                            viewModel.recipientName.value = it
                            viewModel.recipientNameError.value = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("e.g. Dr. XYZ Sharma", color = TextMuted) },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = TextSecondary) },
                        isError = recipientNameError != null,
                        supportingText = recipientNameError?.let { { Text(it, color = ErrorRed) } },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryBlue,
                            unfocusedBorderColor = DarkSurfaceBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Recipient Designation
                    Text("Recipient Designation / Role", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = recipientDesignation,
                        onValueChange = {
                            viewModel.recipientDesignation.value = it
                            viewModel.recipientDesignationError.value = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("e.g. Chief Guest / 1st Place / Keynote", color = TextMuted) },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, tint = TextSecondary) },
                        isError = recipientDesignationError != null,
                        supportingText = recipientDesignationError?.let { { Text(it, color = ErrorRed) } },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryBlue,
                            unfocusedBorderColor = DarkSurfaceBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Appreciation Message
                    Text("Appreciation Citation / Message", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = appreciationMessage,
                        onValueChange = {
                            viewModel.appreciationMessage.value = it
                            viewModel.appreciationMessageError.value = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                "e.g. In recognition of your valuable presence, guidance and contribution to our event.",
                                color = TextMuted
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.FormatQuote, contentDescription = null, tint = TextSecondary) },
                        isError = appreciationMessageError != null,
                        supportingText = appreciationMessageError?.let { { Text(it, color = ErrorRed) } },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryBlue,
                            unfocusedBorderColor = DarkSurfaceBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // 3D Trophy Selection Section
                    Text("Select 3D Trophy Model", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text("Interactive 3D model presented to the recipient", fontSize = 12.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(12.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Constants.TROPHY_OPTIONS.forEach { trophy ->
                            val isSelected = selectedTrophy == trophy.id
                            val accentColor = when (trophy.id) {
                                Constants.TROPHY_SILVER -> AccentSilver
                                Constants.TROPHY_APPRECIATION -> AccentCyan
                                else -> AccentGold
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isSelected) DarkSurfaceElevated else DarkSurface)
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) accentColor else DarkSurfaceBorder,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { viewModel.selectedTrophy.value = trophy.id }
                                    .padding(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEvents,
                                        contentDescription = null,
                                        tint = accentColor,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = trophy.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = if (isSelected) accentColor else TextPrimary
                                        )
                                        Text(
                                            text = trophy.description,
                                            fontSize = 12.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    PrimaryButton(
                        text = "Generate Memento & QR Code",
                        onClick = {
                            viewModel.submitCreateMemento { memento ->
                                onMementoCreated(memento.id)
                            }
                        },
                        isLoading = createState is UiState.Loading
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
