package com.example.soulspaceapp.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import com.example.soulspaceapp.models.SoulspaceRecord
import com.example.soulspaceapp.models.UserProfile
import com.example.soulspaceapp.repository.UserRepository
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val rantSeparator = "\n<<<RANT_SEP>>>\n"

    private val _usrList = MutableStateFlow<List<SoulspaceRecord>>(emptyList())
    val usrList: StateFlow<List<SoulspaceRecord>> = _usrList.asStateFlow()

    private val _currentUsername = MutableStateFlow("")
    val currentUsername: StateFlow<String> = _currentUsername.asStateFlow()

    private val _mood = MutableStateFlow("")
    val mood: StateFlow<String> = _mood.asStateFlow()

    private val _petName = MutableStateFlow("")
    val petName: StateFlow<String> = _petName.asStateFlow()

    private val _catName = MutableStateFlow("")
    val catName: StateFlow<String> = _catName.asStateFlow()

    private val _dogName = MutableStateFlow("")
    val dogName: StateFlow<String> = _dogName.asStateFlow()

    private val _petMessage = MutableStateFlow("")
    val petMessage: StateFlow<String> = _petMessage.asStateFlow()

    // Active input box on RantScreen (always cleared after save & logout, never pre-filled with history)
    private val _rant = MutableStateFlow("")
    val rant: StateFlow<String> = _rant.asStateFlow()

    // All saved rants piled up in order (1st rant -> latest rant)
    private val _rantHistory = MutableStateFlow<List<String>>(emptyList())
    val rantHistory: StateFlow<List<String>> = _rantHistory.asStateFlow()

    private val _message = MutableStateFlow("")
    val message: StateFlow<String> = _message.asStateFlow()

    private val _profileImageUri = MutableStateFlow<Uri?>(null)
    val profileImageUri: StateFlow<Uri?> = _profileImageUri.asStateFlow()

    private val dailyQuotes = listOf(
        "\"Be gentle with yourself. You are doing the best you can.\"",
        "\"Breathe in peace, breathe out worry. Today is a fresh start.\"",
        "\"Small steps every day still lead to big healing.\"",
        "\"Your feelings are valid, and your sanctuary is always here for you.\"",
        "\"Rest is not a reward; it is a requirement for your soul.\"",
        "\"You are allowed to take up space and move at your own pace.\"",
        "\"Even quiet progress on hard days is still progress.\""
    )

    private var lastQuote: String = ""

    private fun pickDistinctQuote(): String {
        val candidates = dailyQuotes.filter { it != lastQuote }
        val chosen = if (candidates.isNotEmpty()) candidates.random() else dailyQuotes.random()
        lastQuote = chosen
        return chosen
    }

    private val _showQuoteDialog = MutableStateFlow(true)
    val showQuoteDialog: StateFlow<Boolean> = _showQuoteDialog.asStateFlow()

    private val _currentQuote = MutableStateFlow(pickDistinctQuote())
    val currentQuote: StateFlow<String> = _currentQuote.asStateFlow()

    private var userListener: ListenerRegistration? = null
    private var lastSyncedUsername: String = ""

    init {
        getUser()
    }

    private fun parseRants(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return if (raw.contains(rantSeparator)) {
            raw.split(rantSeparator).map { it.trim() }.filter { it.isNotEmpty() }
        } else {
            listOf(raw.trim())
        }
    }

    private fun joinRants(items: List<String>): String {
        return items.map { it.trim() }.filter { it.isNotEmpty() }.joinToString(rantSeparator)
    }

    private fun parsePetNames(raw: String): Pair<String, String> {
        if (raw.isBlank()) return "" to ""
        var cat = ""
        var dog = ""
        if (raw.contains("Cat:") || raw.contains("Dog:")) {
            raw.split("|").forEach { part ->
                when {
                    part.startsWith("Cat:") -> cat = part.removePrefix("Cat:").trim()
                    part.startsWith("Dog:") -> dog = part.removePrefix("Dog:").trim()
                }
            }
        }
        return cat to dog
    }

    private fun encodePetNames(cat: String, dog: String): String {
        val parts = mutableListOf<String>()
        if (cat.isNotBlank()) parts.add("Cat:$cat")
        if (dog.isNotBlank()) parts.add("Dog:$dog")
        return parts.joinToString("|")
    }

    private fun syncPetStatesFromRaw(raw: String) {
        val (cat, dog) = parsePetNames(raw)
        _catName.value = cat
        _dogName.value = dog
        _petName.value = cat.ifBlank { dog }
    }

    private fun upsertRecordInHistory(updatedRecord: SoulspaceRecord) {
        val currentList = _usrList.value
        val index = currentList.indexOfFirst { existing ->
            (updatedRecord.id.isNotBlank() && existing.id == updatedRecord.id) ||
                    (updatedRecord.username.isNotBlank() &&
                            existing.username.equals(updatedRecord.username, ignoreCase = true))
        }
        _usrList.value = if (index >= 0) {
            currentList.mapIndexed { i, item -> if (i == index) updatedRecord else item }
        } else {
            currentList + updatedRecord
        }
    }

    fun setProfileImageUri(uri: Uri?) {
        _profileImageUri.value = uri
    }

    fun dismissQuoteDialog() {
        _showQuoteDialog.value = false
    }

    fun rotateQuoteOnLogin() {
        _currentQuote.value = pickDistinctQuote()
        _showQuoteDialog.value = true
    }

    fun resetQuoteForNewLogin() {
        rotateQuoteOnLogin()
    }

    fun findUserRecord(identifier: String): SoulspaceRecord? {
        val clean = identifier.trim()
        if (clean.isBlank()) return null
        return _usrList.value.find { record ->
            record.username.equals(clean, ignoreCase = true) ||
                    record.profile.gender.equals(clean, ignoreCase = true)
        }
    }

    private fun getActiveUser(): SoulspaceRecord? {
        return findUserRecord(_currentUsername.value)
    }

    fun setCurrentUser(username: String) {
        val cleanUsername = username.trim()
        if (cleanUsername.isBlank()) {
            logout()
            return
        }

        val previousUser = getActiveUser()
        val matchedUser = findUserRecord(cleanUsername)
        val resolvedUsername = matchedUser?.username?.takeIf { it.isNotBlank() } ?: cleanUsername

        val isSameAccount = previousUser != null && matchedUser != null &&
                previousUser.username.equals(matchedUser.username, ignoreCase = true)
        val isSameIdentifier = _currentUsername.value.equals(resolvedUsername, ignoreCase = true) ||
                _currentUsername.value.equals(cleanUsername, ignoreCase = true)
        val isNewSession = !isSameAccount && !isSameIdentifier

        _currentUsername.value = resolvedUsername

        if (matchedUser != null) {
            _mood.value = matchedUser.mood
            syncPetStatesFromRaw(matchedUser.petName)
            _petMessage.value = matchedUser.petMessage
            _rantHistory.value = parseRants(matchedUser.rant)
            _rant.value = ""
            _message.value = ""
            lastSyncedUsername = resolvedUsername
        } else if (isNewSession) {
            _mood.value = ""
            _petName.value = ""
            _catName.value = ""
            _dogName.value = ""
            _petMessage.value = ""
            _rantHistory.value = emptyList()
            _rant.value = ""
            _message.value = ""
            lastSyncedUsername = ""
        }

        rotateQuoteOnLogin()
    }

    fun setCurrentUserByEmailOrUsername(identifier: String) {
        val clean = identifier.trim()
        if (clean.isBlank()) {
            logout()
            return
        }
        val matched = findUserRecord(clean)
        if (matched != null && matched.username.isNotBlank()) {
            setCurrentUser(matched.username)
        } else {
            val isNewIdentifier = !_currentUsername.value.equals(clean, ignoreCase = true)
            _currentUsername.value = clean
            if (isNewIdentifier) {
                _mood.value = ""
                _petName.value = ""
                _catName.value = ""
                _dogName.value = ""
                _petMessage.value = ""
                _rantHistory.value = emptyList()
                _rant.value = ""
                _message.value = ""
                lastSyncedUsername = ""
            }
            rotateQuoteOnLogin()
        }
    }

    fun logout() {
        val activeUser = getActiveUser()
        val mergedHistory = if (activeUser != null) {
            val fromRecord = parseRants(activeUser.rant)
            if (fromRecord.size >= _rantHistory.value.size) fromRecord else _rantHistory.value
        } else {
            _rantHistory.value
        }

        if (activeUser != null) {
            val preservedRecord = activeUser.copy(
                mood = _mood.value.ifBlank { activeUser.mood },
                petName = encodePetNames(_catName.value, _dogName.value).ifBlank { activeUser.petName },
                petMessage = _petMessage.value.ifBlank { activeUser.petMessage },
                rant = joinRants(mergedHistory)
            )
            upsertRecordInHistory(preservedRecord)
            if (preservedRecord.id.isNotBlank()) {
                userRepository.update(preservedRecord)
            }
        }

        _currentUsername.value = ""
        _mood.value = ""
        _petName.value = ""
        _catName.value = ""
        _dogName.value = ""
        _petMessage.value = ""
        _rant.value = ""
        _rantHistory.value = emptyList()
        _message.value = ""
        _profileImageUri.value = null
        lastSyncedUsername = ""
        _showQuoteDialog.value = false
    }

    fun getUser() {
        userListener?.remove()
        userListener = userRepository.getUser { records ->
            _usrList.value = records
            val currentUser = getActiveUser()
            if (currentUser != null && _currentUsername.value.isNotBlank()) {
                val resolvedName = currentUser.username.ifBlank { _currentUsername.value }
                if (currentUser.username.isNotBlank()) {
                    _currentUsername.value = currentUser.username
                }
                val parsed = parseRants(currentUser.rant)
                if (parsed.isNotEmpty()) {
                    _rantHistory.value = parsed
                }
                if (!lastSyncedUsername.equals(resolvedName, ignoreCase = true)) {
                    _mood.value = currentUser.mood
                    syncPetStatesFromRaw(currentUser.petName)
                    _petMessage.value = currentUser.petMessage
                    _rant.value = ""
                    lastSyncedUsername = resolvedName
                }
            }
        }
    }

    fun insertUser(
        username: String,
        password: String = "",
        email: String = "",
        firstName: String = "",
        middleName: String = "",
        lastName: String = "",
        age: String = "",
        gender: String = ""
    ) {
        val cleanUsername = username.trim()
        val cleanEmail = email.trim()
        val storedEmailOrGender = cleanEmail.ifBlank { gender.trim() }

        val existingRecord = _usrList.value.find {
            it.username.equals(cleanUsername, ignoreCase = true) ||
                    (cleanEmail.isNotBlank() && it.profile.gender.equals(cleanEmail, ignoreCase = true))
        }

        val recordToSave = SoulspaceRecord(
            id = existingRecord?.id ?: "",
            username = cleanUsername,
            password = password.ifBlank { existingRecord?.password ?: "" },
            mood = existingRecord?.mood ?: "",
            petName = existingRecord?.petName ?: "",
            petMessage = existingRecord?.petMessage ?: "",
            rant = existingRecord?.rant ?: "",
            profile = UserProfile(
                firstName = firstName.trim(),
                middleName = middleName.trim(),
                lastName = lastName.trim(),
                age = age.trim(),
                gender = storedEmailOrGender
            )
        )

        if (existingRecord != null && existingRecord.id.isNotBlank()) {
            userRepository.update(recordToSave)
        } else {
            userRepository.insert(recordToSave)
        }

        upsertRecordInHistory(recordToSave)
        setCurrentUser(cleanUsername)
    }

    fun selectMood(selectedMood: String) {
        _mood.value = selectedMood
        val currentUser = getActiveUser()
        if (currentUser != null) {
            val updated = currentUser.copy(mood = selectedMood)
            upsertRecordInHistory(updated)
            if (updated.id.isNotBlank()) {
                userRepository.update(updated)
            }
        }
    }

    fun setPetName(name: String) {
        _petName.value = name
        val currentUser = getActiveUser()
        if (currentUser != null) {
            val updated = currentUser.copy(petName = name)
            upsertRecordInHistory(updated)
            if (updated.id.isNotBlank()) {
                userRepository.update(updated)
            }
        }
    }

    fun setCatName(name: String) {
        val clean = name.trim()
        _catName.value = clean
        _petName.value = clean
        val encoded = encodePetNames(clean, _dogName.value)
        val currentUser = getActiveUser()
        if (currentUser != null) {
            val updated = currentUser.copy(petName = encoded)
            upsertRecordInHistory(updated)
            if (updated.id.isNotBlank()) {
                userRepository.update(updated)
            }
        }
    }

    fun setDogName(name: String) {
        val clean = name.trim()
        _dogName.value = clean
        _petName.value = clean
        val encoded = encodePetNames(_catName.value, clean)
        val currentUser = getActiveUser()
        if (currentUser != null) {
            val updated = currentUser.copy(petName = encoded)
            upsertRecordInHistory(updated)
            if (updated.id.isNotBlank()) {
                userRepository.update(updated)
            }
        }
    }

    fun onRantChange(text: String) {
        _rant.value = text
    }

    fun saveRant() {
        val newRant = _rant.value.trim()
        if (newRant.isNotBlank()) {
            val currentUser = getActiveUser()
            val baseList = if (_rantHistory.value.isNotEmpty()) {
                _rantHistory.value
            } else if (currentUser != null) {
                parseRants(currentUser.rant)
            } else {
                emptyList()
            }

            val updatedList = baseList + newRant
            val encodedHistory = joinRants(updatedList)

            _rantHistory.value = updatedList
            _rant.value = ""
            _message.value = "Your rant was saved successfully! ♡"

            if (currentUser != null) {
                val updatedRecord = currentUser.copy(rant = encodedHistory)
                upsertRecordInHistory(updatedRecord)
                if (updatedRecord.id.isNotBlank()) {
                    userRepository.update(updatedRecord)
                }
            } else if (_currentUsername.value.isNotBlank()) {
                val newRecord = SoulspaceRecord(
                    username = _currentUsername.value,
                    rant = encodedHistory
                )
                upsertRecordInHistory(newRecord)
                userRepository.insert(newRecord)
            }
        } else {
            _message.value = "Please write something before saving."
        }
    }

    fun getComfortMessage(activePetName: String = _petName.value) {
        val pet = activePetName.ifEmpty { "Your pet" }
        val comfortMessages = listOf(
            "Take a deep breath. $pet is right here with you.",
            "It's okay to feel overwhelmed. $pet gives you a soft cuddle.",
            "You don't have to carry everything alone. $pet is listening.",
            "Sending you warmth and love. $pet rests beside you softly."
        )
        val msg = comfortMessages.random()
        _petMessage.value = msg
        val currentUser = getActiveUser()
        if (currentUser != null) {
            val updated = currentUser.copy(petMessage = msg)
            upsertRecordInHistory(updated)
            if (updated.id.isNotBlank()) {
                userRepository.update(updated)
            }
        }
    }

    fun getEncouragingMessage(activePetName: String = _petName.value) {
        val pet = activePetName.ifEmpty { "Your pet" }
        val encouragingMessages = listOf(
            "$pet says: You are doing amazing! Keep going!",
            "$pet believes in you! You've got this!",
            "$pet wags tail happily: I'm so proud of you today!",
            "$pet cheers for you: Every small step counts!"
        )
        val msg = encouragingMessages.random()
        _petMessage.value = msg
        val currentUser = getActiveUser()
        if (currentUser != null) {
            val updated = currentUser.copy(petMessage = msg)
            upsertRecordInHistory(updated)
            if (updated.id.isNotBlank()) {
                userRepository.update(updated)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        userListener?.remove()
    }
}