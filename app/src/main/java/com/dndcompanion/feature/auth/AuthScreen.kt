package com.dndcompanion.feature.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dndcompanion.R
import com.dndcompanion.core.audio.DndSfx
import com.dndcompanion.core.audio.LocalDndSoundManager
import com.dndcompanion.core.designsystem.BannerSeverity
import com.dndcompanion.core.designsystem.BevelPrimaryButton
import com.dndcompanion.core.designsystem.DndDimens
import com.dndcompanion.core.designsystem.DndTextStyles
import com.dndcompanion.core.designsystem.DndThemeTokens
import com.dndcompanion.core.designsystem.StatusFeedbackBanner
import com.dndcompanion.core.designsystem.ThreeD20RollerView
import kotlin.random.Random

/**
 * SCR-G01 — Unified Authentication Screen (Design v0.4).
 * Adapts automatically between single-column mobile/portrait and balanced 2-pane tablet landscape.
 * Roles (DM / Player) are assigned per campaign, never globally at signup (Decision 1).
 */
@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    onContinueDemoPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val soundManager = LocalDndSoundManager.current

    val isDark = DndThemeTokens.isDark

    var passwordVisible by rememberSaveable(state.mode) { mutableStateOf(false) }
    var confirmPasswordVisible by rememberSaveable(state.mode) { mutableStateOf(false) }
    var d20RollSeq by rememberSaveable { mutableIntStateOf(0) }
    var d20Result by rememberSaveable { mutableStateOf<Int?>(null) }

    val onRollD20: () -> Unit = {
        val rolled = Random.nextInt(1, 21)
        d20Result = rolled
        d20RollSeq += 1
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        soundManager?.play(DndSfx.DICE_ROLL)
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isTabletLandscape = maxWidth >= 760.dp && maxWidth > maxHeight

        val bgRes = when {
            isTabletLandscape && isDark -> R.drawable.bg_auth_tablet_obsidian
            isTabletLandscape -> R.drawable.bg_auth_tablet_vellum
            isDark -> R.drawable.bg_auth_obsidian
            else -> R.drawable.bg_auth_vellum
        }

        // Full-bleed topographic fantasy map background (Phone Portrait / Tablet Landscape)
        Image(
            painter = painterResource(id = bgRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Subtle scrim that preserves corner map illustrations (citadel, compass, coastline)
        // while keeping center text and form crisp in both Obsidian and Vellum themes.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isTabletLandscape) {
                        Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.background.copy(alpha = if (isDark) 0.10f else 0.06f),
                                MaterialTheme.colorScheme.background.copy(alpha = if (isDark) 0.34f else 0.22f),
                                MaterialTheme.colorScheme.background.copy(alpha = if (isDark) 0.14f else 0.08f),
                            ),
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.background.copy(alpha = if (isDark) 0.14f else 0.08f),
                                MaterialTheme.colorScheme.background.copy(alpha = if (isDark) 0.24f else 0.14f),
                                MaterialTheme.colorScheme.background.copy(alpha = if (isDark) 0.34f else 0.18f),
                            ),
                        )
                    },
                ),
        )

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
        ) { innerPadding ->
            if (isTabletLandscape) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                        .imePadding()
                        .padding(horizontal = 64.dp, vertical = 20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 1040.dp),
                        horizontalArrangement = Arrangement.spacedBy(40.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Left Hero & Role Context Pane
                        Column(
                            modifier = Modifier
                                .weight(0.95f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            AuthHeroEmblemBlock(
                                d20Result = d20Result,
                                d20RollSeq = d20RollSeq,
                                onRollD20 = onRollD20,
                                d20Size = 144.dp,
                                dividerMaxWidth = 300.dp,
                            )

                            Spacer(modifier = Modifier.height(DndDimens.md))

                            RolePreviewStrip(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 380.dp),
                            )

                            Spacer(modifier = Modifier.height(DndDimens.md))

                            AuthFooter(dividerMaxWidth = 220.dp)
                        }

                        // Right Authentication Form Pane
                        Column(
                            modifier = Modifier
                                .weight(1.05f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            if (!state.isBackendConfigured) {
                                StatusFeedbackBanner(
                                    severity = BannerSeverity.INFO,
                                    message = "Supabase keys are not set in local.properties yet. Add SUPABASE_URL & SUPABASE_PUBLISHABLE_KEY to enable live Auth & Realtime.",
                                    actionLabel = "Preview UI",
                                    onAction = onContinueDemoPreview,
                                    modifier = Modifier.widthIn(max = 460.dp),
                                )
                                Spacer(modifier = Modifier.height(DndDimens.md))
                            }

                            AuthFormCard(
                                state = state,
                                viewModel = viewModel,
                                passwordVisible = passwordVisible,
                                onTogglePasswordVisible = { passwordVisible = !passwordVisible },
                                confirmPasswordVisible = confirmPasswordVisible,
                                onToggleConfirmPasswordVisible = {
                                    confirmPasswordVisible = !confirmPasswordVisible
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 460.dp),
                            )
                        }
                    }
                }
            } else {
                // Single-column layout for phones & portrait tablets
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = DndDimens.lg, vertical = DndDimens.md),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top,
                ) {
                    Spacer(modifier = Modifier.height(DndDimens.xs))

                    AuthHeroEmblemBlock(
                        d20Result = d20Result,
                        d20RollSeq = d20RollSeq,
                        onRollD20 = onRollD20,
                        d20Size = 124.dp,
                        dividerMaxWidth = 360.dp,
                    )

                    Spacer(modifier = Modifier.height(DndDimens.md))

                    if (!state.isBackendConfigured) {
                        StatusFeedbackBanner(
                            severity = BannerSeverity.INFO,
                            message = "Supabase keys are not set in local.properties yet. Add SUPABASE_URL & SUPABASE_PUBLISHABLE_KEY to enable live Auth & Realtime.",
                            actionLabel = "Preview UI",
                            onAction = onContinueDemoPreview,
                            modifier = Modifier.widthIn(max = 480.dp),
                        )
                        Spacer(modifier = Modifier.height(DndDimens.md))
                    }

                    AuthFormCard(
                        state = state,
                        viewModel = viewModel,
                        passwordVisible = passwordVisible,
                        onTogglePasswordVisible = { passwordVisible = !passwordVisible },
                        confirmPasswordVisible = confirmPasswordVisible,
                        onToggleConfirmPasswordVisible = {
                            confirmPasswordVisible = !confirmPasswordVisible
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 480.dp),
                    )

                    Spacer(modifier = Modifier.height(DndDimens.md))

                    RolePreviewStrip(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 480.dp),
                    )

                    Spacer(modifier = Modifier.height(DndDimens.md))

                    AuthFooter(dividerMaxWidth = 260.dp)

                    Spacer(modifier = Modifier.height(DndDimens.sm))
                }
            }
        }
    }
}

@Composable
private fun AuthHeroEmblemBlock(
    d20Result: Int?,
    d20RollSeq: Int,
    onRollD20: () -> Unit,
    d20Size: Dp,
    dividerMaxWidth: Dp,
    modifier: Modifier = Modifier,
) {
    val emeraldAccent = MaterialTheme.colorScheme.secondary

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(d20Size)
                .clip(CircleShape),
        ) {
            ThreeD20RollerView(
                rolledResult = d20Result,
                rollTriggerSeq = d20RollSeq,
                dieSides = 20,
                modifier = Modifier.fillMaxSize(),
            )
            // Transparent tap overlay above WebView so clicks always trigger a 3D roll
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(
                        role = Role.Button,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onRollD20,
                    ),
            )
        }

        val rollBadgeText = when (val roll = d20Result) {
            null -> "Tap the d20 to roll"
            20 -> "Natural 20! Critical Roll"
            1 -> "Natural 1 — Fate Awaits"
            else -> "Rolled a $roll"
        }
        val rollBadgeColor = when (d20Result) {
            20 -> emeraldAccent
            1 -> MaterialTheme.colorScheme.error
            null -> MaterialTheme.colorScheme.onSurfaceVariant
            else -> MaterialTheme.colorScheme.primary
        }
        Text(
            text = rollBadgeText,
            style = MaterialTheme.typography.labelSmall,
            color = rollBadgeColor,
            fontWeight = if (d20Result != null) FontWeight.SemiBold else FontWeight.Normal,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(DndDimens.xs))

        Text(
            text = "D&D CAMPAIGN\nCOMPANION",
            style = DndTextStyles.displayHero,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 420.dp),
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Plan, manage, and play D&D 5e (2024) at the table",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 360.dp),
        )

        Spacer(modifier = Modifier.height(DndDimens.sm))

        AuthEmeraldDivider(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = dividerMaxWidth),
        )
    }
}

@Composable
private fun AuthFormCard(
    state: AuthUiState,
    viewModel: AuthViewModel,
    passwordVisible: Boolean,
    onTogglePasswordVisible: () -> Unit,
    confirmPasswordVisible: Boolean,
    onToggleConfirmPasswordVisible: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val isDark = DndThemeTokens.isDark

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer.copy(
            alpha = if (isDark) 0.90f else 0.93f,
        ),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.78f),
        ),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(DndDimens.lg),
            verticalArrangement = Arrangement.spacedBy(DndDimens.sm),
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = state.mode == AuthMode.SIGN_IN,
                    onClick = { viewModel.setMode(AuthMode.SIGN_IN) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                ) {
                    Text(
                        text = "Sign In",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                SegmentedButton(
                    selected = state.mode == AuthMode.REGISTER,
                    onClick = { viewModel.setMode(AuthMode.REGISTER) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.PersonAdd,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                ) {
                    Text(
                        text = "Create Account",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            state.errorMessage?.let { err ->
                StatusFeedbackBanner(
                    severity = BannerSeverity.ERROR,
                    message = err,
                )
            }

            state.infoMessage?.let { info ->
                StatusFeedbackBanner(
                    severity = BannerSeverity.INFO,
                    message = info,
                )
            }

            AnimatedVisibility(
                visible = state.mode == AuthMode.REGISTER,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                OutlinedTextField(
                    value = state.displayName,
                    onValueChange = viewModel::onDisplayNameChanged,
                    label = { Text("Display Name") },
                    placeholder = { Text("How your party knows you") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    isError = state.displayNameError != null,
                    supportingText = state.displayNameError?.let { msg ->
                        { Text(msg) }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) },
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            OutlinedTextField(
                value = state.email,
                onValueChange = viewModel::onEmailChanged,
                label = { Text("Email Address") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Email,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                },
                isError = state.emailError != null,
                supportingText = state.emailError?.let { msg ->
                    { Text(msg) }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) },
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChanged,
                label = { Text("Password") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                },
                isError = state.passwordError != null,
                supportingText = state.passwordError?.let { msg ->
                    { Text(msg) }
                },
                singleLine = true,
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(onClick = onTogglePasswordVisible) {
                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Rounded.Visibility
                            } else {
                                Icons.Rounded.VisibilityOff
                            },
                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = if (state.mode == AuthMode.REGISTER) ImeAction.Next else ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) },
                    onDone = {
                        focusManager.clearFocus()
                        viewModel.submit()
                    },
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            // Live password strength indicator during Create Account
            AnimatedVisibility(
                visible = state.mode == AuthMode.REGISTER && state.password.isNotEmpty(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                PasswordStrengthMeter(
                    strength = state.passwordStrength,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                )
            }

            // Confirm Password field during Create Account
            AnimatedVisibility(
                visible = state.mode == AuthMode.REGISTER,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                OutlinedTextField(
                    value = state.confirmPassword,
                    onValueChange = viewModel::onConfirmPasswordChanged,
                    label = { Text("Confirm Password") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    isError = state.confirmPasswordError != null,
                    supportingText = state.confirmPasswordError?.let { msg ->
                        { Text(msg) }
                    },
                    singleLine = true,
                    visualTransformation = if (confirmPasswordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        IconButton(onClick = onToggleConfirmPasswordVisible) {
                            Icon(
                                imageVector = if (confirmPasswordVisible) {
                                    Icons.Rounded.Visibility
                                } else {
                                    Icons.Rounded.VisibilityOff
                                },
                                contentDescription = if (confirmPasswordVisible) {
                                    "Hide confirm password"
                                } else {
                                    "Show confirm password"
                                },
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            viewModel.submit()
                        },
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            BevelPrimaryButton(
                text = if (state.mode == AuthMode.SIGN_IN) "Enter Guild Hall" else "Create Account",
                onClick = {
                    focusManager.clearFocus()
                    viewModel.submit()
                },
                enabled = state.isBackendConfigured,
                loading = state.isSubmitting,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun AuthFooter(
    dividerMaxWidth: Dp,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AuthEmeraldDivider(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = dividerMaxWidth),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "D&D 5e (2024) · Real-Time Table Sync",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun AuthEmeraldDivider(
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(id = R.drawable.ui_divider_auth_emerald),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier.height(22.dp),
    )
}

@Composable
private fun PasswordStrengthMeter(
    strength: PasswordStrength,
    modifier: Modifier = Modifier,
) {
    val emeraldAccent = MaterialTheme.colorScheme.secondary
    val activeColor by animateColorAsState(
        targetValue = when (strength) {
            PasswordStrength.NONE -> MaterialTheme.colorScheme.outlineVariant
            PasswordStrength.WEAK -> MaterialTheme.colorScheme.error
            PasswordStrength.FAIR -> MaterialTheme.colorScheme.primary
            PasswordStrength.STRONG -> emeraldAccent
        },
        label = "passwordStrengthColor",
    )
    val trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            repeat(3) { index ->
                val filled = index < strength.score
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (filled) activeColor else trackColor),
                )
            }
        }
        if (strength.label.isNotEmpty()) {
            Text(
                text = strength.label,
                style = MaterialTheme.typography.labelSmall,
                color = activeColor,
            )
        }
    }
}

@Composable
private fun RolePreviewStrip(
    modifier: Modifier = Modifier,
) {
    val isDark = DndThemeTokens.isDark
    val emeraldAccent = MaterialTheme.colorScheme.secondary

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DndDimens.sm),
        ) {
            RoleCrestBadge(
                iconRes = R.drawable.ic_gi_crown,
                title = "Host as DM",
                subtitle = "Run combat & rooms",
                accentColor = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(
                    alpha = if (isDark) 0.84f else 0.88f,
                ),
                modifier = Modifier.weight(1f),
            )
            RoleCrestBadge(
                iconRes = R.drawable.ic_gi_helmet,
                title = "Play as Hero",
                subtitle = "Track sheets & gear",
                accentColor = emeraldAccent,
                containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(
                    alpha = if (isDark) 0.84f else 0.88f,
                ),
                modifier = Modifier.weight(1f),
            )
        }
        Text(
            text = "One account — switch roles per campaign room.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun RoleCrestBadge(
    iconRes: Int,
    title: String,
    subtitle: String,
    accentColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = containerColor,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.30f)),
                modifier = Modifier.size(32.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
