package com.example.digitalmemento.ui.organizer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Subject
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.digitalmemento.ui.components.PrimaryButton
import com.example.digitalmemento.ui.theme.DarkBackground
import com.example.digitalmemento.ui.theme.DarkSurface
import com.example.digitalmemento.ui.theme.DarkSurfaceBorder
import com.example.digitalmemento.ui.theme.ErrorRed
import com.example.digitalmemento.ui.theme.PrimaryBlue
import com.example.digitalmemento.ui.theme.TextMuted
import com.example.digitalmemento.ui.theme.TextPrimary
import com.example.digitalmemento.ui.theme.TextSecondary
import com.example.digitalmemento.utils.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEventScreen(
    viewModel: OrganizerViewModel,
    onNavigateBack: () -> Unit,
    onEventCreated: () -> Unit
) {
    val name by viewModel.eventName.collectAsState()
    val org by viewModel.organizationName.collectAsState()
    val date by viewModel.eventDate.collectAsState()
    val desc by viewModel.eventDescription.collectAsState()

    val nameError by viewModel.eventNameError.collectAsState()
    val orgError by viewModel.organizationNameError.collectAsState()
    val dateError by viewModel.eventDateError.collectAsState()
    val descError by viewModel.eventDescriptionError.collectAsState()

    val createState by viewModel.createEventState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(createState) {
        if (createState is UiState.Error) {
            snackbarHostState.showSnackbar((createState as UiState.Error).message)
            viewModel.resetCreateEventState()
        }
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Create Event", fontWeight = FontWeight.Bold, color = TextPrimary) },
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
                text = "Event Details",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "Add ceremony or conference information before issuing mementos",
                fontSize = 13.sp,
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
            )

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
                    // Event Name
                    Text("Event Name", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            viewModel.eventName.value = it
                            viewModel.eventNameError.value = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("e.g. BGI Hackathon 2026", color = TextMuted) },
                        leadingIcon = { Icon(Icons.Default.Event, contentDescription = null, tint = TextSecondary) },
                        isError = nameError != null,
                        supportingText = nameError?.let { { Text(it, color = ErrorRed) } },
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

                    // Organization Name
                    Text("Organization / Department", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = org,
                        onValueChange = {
                            viewModel.organizationName.value = it
                            viewModel.organizationNameError.value = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("e.g. SDBCT IEEE Student Branch", color = TextMuted) },
                        leadingIcon = { Icon(Icons.Default.Business, contentDescription = null, tint = TextSecondary) },
                        isError = orgError != null,
                        supportingText = orgError?.let { { Text(it, color = ErrorRed) } },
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

                    // Event Date
                    Text("Event Date", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = date,
                        onValueChange = {
                            viewModel.eventDate.value = it
                            viewModel.eventDateError.value = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("e.g. 05 October 2026", color = TextMuted) },
                        leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null, tint = TextSecondary) },
                        isError = dateError != null,
                        supportingText = dateError?.let { { Text(it, color = ErrorRed) } },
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

                    // Description
                    Text("Description", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = desc,
                        onValueChange = {
                            viewModel.eventDescription.value = it
                            viewModel.eventDescriptionError.value = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("e.g. 36-hour innovation and technology hackathon.", color = TextMuted) },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.Subject, contentDescription = null, tint = TextSecondary) },
                        isError = descError != null,
                        supportingText = descError?.let { { Text(it, color = ErrorRed) } },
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

                    Spacer(modifier = Modifier.height(24.dp))

                    PrimaryButton(
                        text = "Save Event",
                        onClick = {
                            viewModel.submitCreateEvent {
                                onEventCreated()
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
