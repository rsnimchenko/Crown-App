package com.f2.crownapp.ui.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import com.f2.crownapp.data.GamePreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import androidx.core.net.toUri

@HiltViewModel
class ProfileViewModel @Inject constructor(
	private val gamePreferences: GamePreferences
) : ViewModel() {

	private val _username = MutableStateFlow(gamePreferences.getUsername())
	val username: StateFlow<String> = _username.asStateFlow()

	private val _avatarUri = MutableStateFlow(
		gamePreferences.getAvatarPath()?.toUri()
	)
	val avatarUri: StateFlow<Uri?> = _avatarUri.asStateFlow()

	// Pending changes (not yet saved)
	private var pendingUsername: String = _username.value
	private var pendingAvatarUri: Uri? = _avatarUri.value

	fun onUsernameChanged(name: String) {
		pendingUsername = name
		_username.value = name
	}

	fun onAvatarPicked(uri: Uri?) {
		pendingAvatarUri = uri
		_avatarUri.value = uri
	}

	fun saveChanges() {
		gamePreferences.setUsername(pendingUsername)
		gamePreferences.setAvatarPath(pendingAvatarUri?.toString())
	}

	fun deleteProgress() {
		gamePreferences.deleteProgress()
		_username.value = "NAME"
		_avatarUri.value = null
		pendingUsername = "NAME"
		pendingAvatarUri = null
	}
}
