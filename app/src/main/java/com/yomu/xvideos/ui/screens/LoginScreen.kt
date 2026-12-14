package com.yomu.xvideos.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yomu.xvideos.ui.components.AppBackground
import com.yomu.xvideos.ui.components.glass
import com.yomu.xvideos.ui.theme.Accent
import com.yomu.xvideos.ui.theme.AccentBright
import com.yomu.xvideos.ui.theme.BackgroundBottom
import com.yomu.xvideos.ui.theme.TextMuted
import com.yomu.xvideos.ui.theme.TextPrimary
import com.yomu.xvideos.ui.theme.TextSecondary

private enum class AuthMode { LOGIN, REGISTER }

@Composable
fun LoginScreen(
    loading: Boolean,
    error: String?,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String) -> Unit,
    onClearError: () -> Unit,
) {
    var mode by remember { mutableStateOf(AuthMode.LOGIN) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val shownError = localError ?: error

    fun switchMode(newMode: AuthMode) {
        if (mode == newMode) return
        mode = newMode
        localError = null
        onClearError()
    }

    AppBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .imePadding(),
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Xvideos",
                    color = AccentBright,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1.5).sp,
                )
                Text(
                    text = "Todos tus videos",
                    color = TextSecondary.copy(alpha = 0.8f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 2.sp,
                )
                Spacer(modifier = Modifier.height(28.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glass(
                            RoundedCornerShape(28.dp),
                            topAlpha = 0.14f,
                            bottomAlpha = 0.05f,
                            elevation = 24,
                        )
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                ) {
                    ModeSelector(mode = mode, onSelect = ::switchMode)
                    Spacer(modifier = Modifier.height(20.dp))

                    GlassField(
                        value = username,
                        onValueChange = {
                            username = it.take(24)
                            localError = null
                            onClearError()
                        },
                        label = "Usuario",
                        placeholder = "Escribe tu nombre",
                        icon = Icons.Filled.Person,
                        imeAction = ImeAction.Next,
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    GlassField(
                        value = password,
                        onValueChange = {
                            password = it
                            localError = null
                            onClearError()
                        },
                        label = "Contraseña",
                        placeholder = "Al menos 4 caracteres",
                        icon = Icons.Filled.Lock,
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardType = KeyboardType.Password,
                        imeAction = if (mode == AuthMode.LOGIN) {
                            ImeAction.Done
                        } else {
                            ImeAction.Next
                        },
                        trailing = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) {
                                        Icons.Filled.VisibilityOff
                                    } else {
                                        Icons.Filled.Visibility
                                    },
                                    contentDescription = if (passwordVisible) {
                                        "Ocultar contraseña"
                                    } else {
                                        "Mostrar contraseña"
                                    },
                                    tint = TextMuted,
                                )
                            }
                        },
                    )

                    if (mode == AuthMode.REGISTER) {
                        Spacer(modifier = Modifier.height(14.dp))
                        GlassField(
                            value = confirm,
                            onValueChange = {
                                confirm = it
                                localError = null
                                onClearError()
                            },
                            label = "Repetir contraseña",
                            placeholder = "Vuelve a escribirla",
                            icon = Icons.Filled.Lock,
                            visualTransformation = if (passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                        )
                    }

                    if (shownError != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = shownError,
                            color = Color(0xFFFCA5A5),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    val canSubmit = username.isNotBlank() && password.isNotEmpty() && !loading
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (canSubmit) {
                                    Brush.linearGradient(listOf(AccentBright, Accent))
                                } else {
                                    Brush.linearGradient(
                                        listOf(
                                            Color.White.copy(alpha = 0.10f),
                                            Color.White.copy(alpha = 0.06f),
                                        )
                                    )
                                }
                            )
                            .clickable(enabled = canSubmit) {
                                localError = null
                                if (mode == AuthMode.LOGIN) {
                                    onLogin(username, password)
                                } else if (password != confirm) {
                                    localError = "Las contraseñas no coinciden."
                                } else {
                                    onRegister(username, password)
                                }
                            }
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                                color = BackgroundBottom,
                            )
                        } else {
                            Text(
                                text = if (mode == AuthMode.LOGIN) "Entrar" else "Crear cuenta",
                                color = if (canSubmit) BackgroundBottom else TextMuted,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Tu cuenta, favoritos e historial se guardan solo en este dispositivo.",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun ModeSelector(mode: AuthMode, onSelect: (AuthMode) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.06f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        ModeTab(
            text = "Entrar",
            selected = mode == AuthMode.LOGIN,
            modifier = Modifier.weight(1f),
            onClick = { onSelect(AuthMode.LOGIN) },
        )
        ModeTab(
            text = "Crear cuenta",
            selected = mode == AuthMode.REGISTER,
            modifier = Modifier.weight(1f),
            onClick = { onSelect(AuthMode.REGISTER) },
        )
    }
}

@Composable
private fun ModeTab(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) Accent.copy(alpha = 0.20f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (selected) AccentBright else TextSecondary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun GlassField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: ImageVector,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    trailing: (@Composable () -> Unit)? = null,
) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glass(RoundedCornerShape(18.dp), topAlpha = 0.12f, bottomAlpha = 0.05f)
            .padding(horizontal = 14.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(20.dp),
        )
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary),
            cursorBrush = SolidColor(Accent),
            visualTransformation = visualTransformation,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction,
            ),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 10.dp, vertical = 14.dp),
            decorationBox = { innerTextField ->
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = TextMuted,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                innerTextField()
            },
        )
        if (trailing != null) trailing?.invoke()
    }
}
