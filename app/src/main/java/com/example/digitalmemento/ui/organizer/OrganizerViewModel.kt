package com.example.digitalmemento.ui.organizer

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.digitalmemento.data.model.Event
import com.example.digitalmemento.data.model.Memento
import com.example.digitalmemento.data.repository.AuthRepository
import com.example.digitalmemento.data.repository.EventRepository
import com.example.digitalmemento.data.repository.MementoRepository
import com.example.digitalmemento.utils.Constants
import com.example.digitalmemento.utils.QrCodeGenerator
import com.example.digitalmemento.utils.UiState
import com.example.digitalmemento.utils.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OrganizerViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val eventRepository: EventRepository = EventRepository(),
    private val mementoRepository: MementoRepository = MementoRepository()
) : ViewModel() {

    // Dashboard Data Lists
    private val _eventsState = MutableStateFlow<UiState<List<Event>>>(UiState.Idle)
    val eventsState: StateFlow<UiState<List<Event>>> = _eventsState.asStateFlow()

    private val _mementosState = MutableStateFlow<UiState<List<Memento>>>(UiState.Idle)
    val mementosState: StateFlow<UiState<List<Memento>>> = _mementosState.asStateFlow()

    // Create Event Form
    var eventName = MutableStateFlow("")
    var organizationName = MutableStateFlow("")
    var eventDate = MutableStateFlow("")
    var eventDescription = MutableStateFlow("")

    var eventNameError = MutableStateFlow<String?>(null)
    var organizationNameError = MutableStateFlow<String?>(null)
    var eventDateError = MutableStateFlow<String?>(null)
    var eventDescriptionError = MutableStateFlow<String?>(null)
    val createEventState = MutableStateFlow<UiState<Event>>(UiState.Idle)

    // Create Memento Form
    var selectedEvent = MutableStateFlow<Event?>(null)
    var recipientName = MutableStateFlow("")
    var recipientDesignation = MutableStateFlow("")
    var appreciationMessage = MutableStateFlow("")
    var selectedTrophy = MutableStateFlow(Constants.TROPHY_GOLD)

    var recipientNameError = MutableStateFlow<String?>(null)
    var recipientDesignationError = MutableStateFlow<String?>(null)
    var appreciationMessageError = MutableStateFlow<String?>(null)
    var selectedEventError = MutableStateFlow<String?>(null)
    val createMementoState = MutableStateFlow<UiState<Memento>>(UiState.Idle)

    // Preview Screen State
    private val _previewMementoState = MutableStateFlow<UiState<Pair<Memento, Bitmap?>>>(UiState.Loading)
    val previewMementoState: StateFlow<UiState<Pair<Memento, Bitmap?>>> = _previewMementoState.asStateFlow()

    /**
     * Loads events and mementos created by the logged-in organizer.
     * Called explicitly from the home screen LaunchedEffect — NOT in init{}
     * to avoid double-loading on first navigation.
     */
    fun loadDashboardData() {
        val organizerId = authRepository.getCurrentUserId()
        if (organizerId == null) {
            _eventsState.value = UiState.Error("Session expired. Please log in again.")
            _mementosState.value = UiState.Error("Session expired. Please log in again.")
            return
        }

        viewModelScope.launch {
            _eventsState.value = UiState.Loading
            _mementosState.value = UiState.Loading

            val eventsResult = eventRepository.getEventsByOrganizer(organizerId)
            _eventsState.value = if (eventsResult.isSuccess) {
                UiState.Success(eventsResult.getOrDefault(emptyList()))
            } else {
                UiState.Error(eventsResult.exceptionOrNull()?.message ?: "Failed to load events.")
            }

            val mementosResult = mementoRepository.getMementosByOrganizer(organizerId)
            _mementosState.value = if (mementosResult.isSuccess) {
                UiState.Success(mementosResult.getOrDefault(emptyList()))
            } else {
                UiState.Error(mementosResult.exceptionOrNull()?.message ?: "Failed to load mementos.")
            }
        }
    }

    /**
     * Resets the create-event submission state to Idle.
     * Call this in the screen after the error snackbar is shown or after success navigation,
     * so LaunchedEffect does not re-fire the old state on recomposition.
     */
    fun resetCreateEventState() {
        createEventState.value = UiState.Idle
    }

    /**
     * Resets the create-memento submission state to Idle.
     * Call this in the screen after the error snackbar is shown or after success navigation.
     */
    fun resetCreateMementoState() {
        createMementoState.value = UiState.Idle
    }

    /**
     * Creates a new event record after validating form fields.
     */
    fun submitCreateEvent(onSuccess: (Event) -> Unit) {
        val name = eventName.value.trim()
        val org = organizationName.value.trim()
        val date = eventDate.value.trim()
        val desc = eventDescription.value.trim()

        val nameErr = Validators.validateEventName(name)
        val orgErr = Validators.validateOrganization(org)
        val dateErr = Validators.validateEventDate(date)
        val descErr = Validators.validateEventDescription(desc)

        eventNameError.value = nameErr
        organizationNameError.value = orgErr
        eventDateError.value = dateErr
        eventDescriptionError.value = descErr

        if (nameErr != null || orgErr != null || dateErr != null || descErr != null) {
            return
        }

        val organizerId = authRepository.getCurrentUserId() ?: run {
            createEventState.value = UiState.Error("Session expired. Please log in again.")
            return
        }

        viewModelScope.launch {
            createEventState.value = UiState.Loading
            val result = eventRepository.createEvent(
                name = name,
                organizationName = org,
                description = desc,
                date = date,
                organizerId = organizerId
            )
            if (result.isSuccess) {
                val created = result.getOrThrow()
                // Clear form fields
                eventName.value = ""
                organizationName.value = ""
                eventDate.value = ""
                eventDescription.value = ""
                // Reset state BEFORE calling onSuccess so navigation doesn't re-trigger the state
                createEventState.value = UiState.Idle
                loadDashboardData()
                onSuccess(created)
            } else {
                createEventState.value = UiState.Error(
                    result.exceptionOrNull()?.message ?: "Could not create event. Please try again."
                )
            }
        }
    }

    /**
     * Creates a new Memento and transitions directly to preview.
     */
    fun submitCreateMemento(onSuccess: (Memento) -> Unit) {
        val event = selectedEvent.value
        val name = recipientName.value.trim()
        val designation = recipientDesignation.value.trim()
        val message = appreciationMessage.value.trim()
        val trophy = selectedTrophy.value

        val eventErr = if (event == null) "Please select an event first." else null
        val nameErr = Validators.validateRecipientName(name)
        val desigErr = Validators.validateDesignation(designation)
        val msgErr = Validators.validateAppreciationMessage(message)

        selectedEventError.value = eventErr
        recipientNameError.value = nameErr
        recipientDesignationError.value = desigErr
        appreciationMessageError.value = msgErr

        if (eventErr != null || nameErr != null || desigErr != null || msgErr != null || event == null) {
            return
        }

        val organizerId = authRepository.getCurrentUserId() ?: run {
            createMementoState.value = UiState.Error("Session expired. Please log in again.")
            return
        }

        viewModelScope.launch {
            createMementoState.value = UiState.Loading
            val result = mementoRepository.createMemento(
                eventId = event.id,
                eventName = event.name,
                organizationName = event.organizationName,
                organizerId = organizerId,
                recipientName = name,
                recipientDesignation = designation,
                appreciationMessage = message,
                trophyModelUrl = trophy
            )

            if (result.isSuccess) {
                val createdMemento = result.getOrThrow()
                // Reset form fields
                recipientName.value = ""
                recipientDesignation.value = ""
                appreciationMessage.value = ""
                selectedEvent.value = null
                // Reset state BEFORE navigation to avoid re-trigger
                createMementoState.value = UiState.Idle
                loadDashboardData()
                onSuccess(createdMemento)
            } else {
                createMementoState.value = UiState.Error(
                    result.exceptionOrNull()?.message ?: "Could not create memento. Please try again."
                )
            }
        }
    }

    /**
     * Loads a memento by ID and prepares its QR code bitmap for presentation preview.
     */
    fun loadMementoForPreview(mementoId: String) {
        viewModelScope.launch {
            _previewMementoState.value = UiState.Loading
            val result = mementoRepository.getMementoById(mementoId)
            if (result.isSuccess) {
                val memento = result.getOrThrow()
                val qrBitmap = QrCodeGenerator.generateQrBitmap(memento.qrToken)
                _previewMementoState.value = UiState.Success(Pair(memento, qrBitmap))
            } else {
                _previewMementoState.value = UiState.Error(
                    result.exceptionOrNull()?.message ?: "Could not load memento preview."
                )
            }
        }
    }
}
