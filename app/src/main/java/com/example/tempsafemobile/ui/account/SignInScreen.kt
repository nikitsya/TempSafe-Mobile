package com.example.tempsafemobile.ui.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tempsafemobile.R
import com.example.tempsafemobile.ui.BackButton
import com.example.tempsafemobile.ui.theme.TempSafeTheme

@Composable
fun SignInScreen(
    state: SignInState,
    onSignIn: (String, String) -> Unit,
    onSignOut: () -> Unit = {},
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier
        .fillMaxSize()
        .imePadding(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.account == null) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        painterResource(R.drawable.ic_demo_container), contentDescription = null,
                        modifier = Modifier
                            .padding(14.dp)
                            .size(36.dp)
                    )
                }
                Text(
                    stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineLarge
                )
            } else {
                if (onBack != null) {
                    BackButton(onClick = onBack)
                }
                Text(
                    stringResource(R.string.account_title),
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            if (state.busy) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text(stringResource(if (state.account == null) R.string.account_signing_in else R.string.account_signing_out))
            }
            state.error?.let { error ->
                Text(
                    stringResource(error.messageResource()),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
            }

            val account = state.account
            if (account == null) {
                SignInForm(busy = state.busy, onSignIn = onSignIn)
            } else {
                Text(
                    stringResource(R.string.account_signed_in, account.username),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
                Text(
                    if (account.boxIds.isEmpty()) stringResource(R.string.account_no_containers)
                    else stringResource(
                        R.string.account_containers,
                        account.boxIds.joinToString(", ")
                    )
                )
                Button(
                    onClick = onSignOut,
                    enabled = !state.busy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.account_sign_out))
                }
            }
        }
    }
}

@Composable
private fun SignInForm(busy: Boolean, onSignIn: (String, String) -> Unit) {
    var username by rememberSaveable { mutableStateOf("") }
    // Keep the password out of saved instance state and persistent storage.
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val canSubmit = username.isNotBlank() && password.isNotEmpty() && !busy
    val submit = {
        if (canSubmit) {
            onSignIn(username, password)
            password = ""
            showPassword = false
            focusManager.clearFocus()
        }
    }

    Text(stringResource(R.string.account_instructions))
    OutlinedTextField(
        value = username,
        onValueChange = { username = it },
        label = { Text(stringResource(R.string.account_username)) },
        enabled = !busy,
        singleLine = true,
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Next),
        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = password,
        onValueChange = { password = it },
        label = { Text(stringResource(R.string.account_password)) },
        enabled = !busy,
        singleLine = true,
        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            TextButton(onClick = { showPassword = !showPassword }, enabled = !busy) {
                Text(stringResource(if (showPassword) R.string.account_hide_password else R.string.account_show_password))
            }
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(onDone = { submit() }),
        modifier = Modifier.fillMaxWidth()
    )
    Button(onClick = submit, enabled = canSubmit, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.account_sign_in))
    }
}

private fun SignInError.messageResource(): Int = when (this) {
    SignInError.CREDENTIALS -> R.string.account_credentials_error
    SignInError.CONNECTION -> R.string.account_connection_error
    SignInError.SERVER -> R.string.account_server_error
    SignInError.SESSION -> R.string.account_session_error
    SignInError.INVALID_RESPONSE -> R.string.account_response_error
    SignInError.SIGN_OUT -> R.string.account_sign_out_error
}

@Preview(showBackground = true)
@Composable
private fun SignInPreview() {
    TempSafeTheme {
        Surface {
            SignInScreen(SignInState(), onSignIn = { _, _ -> }, onSignOut = {}, onBack = {})
        }
    }
}
