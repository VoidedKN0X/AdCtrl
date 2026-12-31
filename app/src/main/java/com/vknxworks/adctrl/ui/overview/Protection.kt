package com.vknxworks.adctrl.ui.overview

import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.PaddingValues
import com.vknxworks.adctrl.ui.components.CtrlCard
import com.vknxworks.adctrl.ui.components.CtrlDot
import com.vknxworks.adctrl.ui.components.CtrlLabel
import com.vknxworks.adctrl.ui.components.CtrlSecondaryButton
import com.vknxworks.adctrl.ui.theme.CtrlColors
import com.vknxworks.adctrl.ui.theme.CtrlType
import com.vknxworks.adctrl.ui.components.CtrlSheet
import com.vknxworks.adctrl.ui.components.CtrlSwitch
import com.vknxworks.adctrl.ui.components.CtrlTextButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GppBad
import androidx.compose.material.icons.outlined.GppMaybe
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.vknxworks.adctrl.ui.theme.EggKind
import com.vknxworks.adctrl.ui.theme.secretTaps
import com.vknxworks.adctrl.ui.theme.rememberEgg
import com.vknxworks.adctrl.ui.theme.CtrlShapes
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vknxworks.adctrl.R
import com.vknxworks.adctrl.data.overview.PauseDuration
import com.vknxworks.adctrl.ui.components.formatCountdown
import com.vknxworks.adctrl.ui.theme.Gutter
import com.vknxworks.adctrl.ui.theme.Health

/** What protection is doing right now, from the last status. */
sealed class ProtectionState {
    data object On : ProtectionState()
    data class Paused(val leftMs: Long) : ProtectionState()
    data object Off : ProtectionState()
    data object Unknown : ProtectionState()
}

/**
 * The big protection switch. Switching it off opens the pause menu (nothing is changed until a
 * duration is picked); switching it on, or "Resume now", turns protection back on at once.
 * In read-only mode the state is shown without any controls.
 */
@Composable
fun ProtectionCard(
    state: ProtectionState,
    serverName: String,
    readOnly: Boolean,
    busy: Boolean,
    onPause: () -> Unit,
    onResume: () -> Unit,
) {
    val on = state is ProtectionState.On
    val (icon, tint) = when (state) {
        ProtectionState.On -> Icons.Outlined.Shield to Health.ok
        is ProtectionState.Paused -> Icons.Outlined.GppMaybe to Health.warn
        ProtectionState.Off -> Icons.Outlined.GppBad to Health.critical
        ProtectionState.Unknown -> Icons.Outlined.Shield to Health.idle
    }
    val stateWord = stringResource(
        when (state) {
            ProtectionState.On -> R.string.state_on
            is ProtectionState.Paused -> R.string.state_paused
            ProtectionState.Off -> R.string.state_off
            ProtectionState.Unknown -> R.string.state_waiting
        },
    )
    // Ctrl Tonal: a block of the accent while protected; a quiet card in the state's colour otherwise.
    val container by animateColorAsState(if (on) CtrlColors.Container else CtrlColors.Surface, label = "protection-bg")
    val ink by animateColorAsState(if (on) CtrlColors.OnContainer else CtrlColors.Text, label = "protection-ink")
    CtrlCard(
        Modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 6.dp).animateContentSize(),
        color = container,
        contentPadding = PaddingValues(start = 20.dp, end = 16.dp, top = 18.dp, bottom = 18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (!on) {
                Box(Modifier.size(40.dp).clip(CtrlShapes.Avatar).background(tint.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                    Icon(icon, null, Modifier.size(20.dp), tint = tint)
                }
                Spacer(Modifier.width(14.dp))
            }
            // Easter egg: tap the card's text 7 times quickly.
            val egg = rememberEgg()
            val trick = stringResource(R.string.egg_ads_trick)
            Column(Modifier.weight(1f).secretTaps { egg.fire(trick, EggKind.Confetti) }.semantics(mergeDescendants = true) { stateDescription = stateWord }) {
                Text(
                    stringResource(
                        when (state) {
                            ProtectionState.On -> R.string.protection_on
                            is ProtectionState.Paused -> R.string.protection_paused
                            ProtectionState.Off -> R.string.protection_off
                            ProtectionState.Unknown -> R.string.protection_unknown
                        },
                    ),
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                    color = ink,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    when (state) {
                        ProtectionState.On -> stringResource(R.string.protection_on_body, serverName)
                        is ProtectionState.Paused -> stringResource(R.string.protection_paused_body, formatCountdown(state.leftMs))
                        ProtectionState.Off -> stringResource(R.string.protection_off_body)
                        ProtectionState.Unknown -> stringResource(R.string.protection_unknown_body)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = ink.copy(alpha = 0.8f),
                )
            }
            if (!readOnly && state != ProtectionState.Unknown) {
                Spacer(Modifier.width(12.dp))
                CtrlSwitch(
                    checked = on,
                    enabled = !busy,
                    onCheckedChange = { if (it) onResume() else onPause() },
                )
            }
        }
        if (!readOnly && (state is ProtectionState.Paused || state == ProtectionState.Off)) {
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                CtrlSecondaryButton(onClick = onResume, enabled = !busy) { Text(stringResource(R.string.resume_now)) }
                if (state is ProtectionState.Paused) {
                    CtrlTextButton(onClick = onPause, enabled = !busy) { Text(stringResource(R.string.pause_change)) }
                }
            }
        }
    }
}

/**
 * The pause menu: how long protection stays off. With more than one writable server, "All servers"
 * pauses the primary and secondary together.
 */
@Composable
fun PauseSheet(
    writableServers: Int,
    onDismiss: () -> Unit,
    onPick: (PauseDuration, allServers: Boolean) -> Unit,
) {
    var all by remember { mutableStateOf(false) }
    CtrlSheet(onDismissRequest = onDismiss) {
        Column(Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding().padding(bottom = 16.dp)) {
            Text(stringResource(R.string.pause_title), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp))
            Text(
                stringResource(R.string.pause_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Spacer(Modifier.height(8.dp))
            PauseDuration.entries.forEach { d ->
                Row(
                    Modifier.fillMaxWidth().clickable { onPick(d, all) }.padding(horizontal = 24.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Timer, null, Modifier.size(20.dp), tint = if (d == PauseDuration.UNTIL_ON) Health.critical else CtrlColors.AccentText)
                    Spacer(Modifier.width(16.dp))
                    Text(stringResource(pauseLabel(d)), style = MaterialTheme.typography.bodyLarge)
                }
            }
            if (writableServers > 1) {
                HorizontalDivider(Modifier.padding(vertical = 8.dp), color = CtrlColors.Divider)
                Row(
                    Modifier.fillMaxWidth().clickable { all = !all }.padding(horizontal = 24.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.apply_all_servers), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            stringResource(R.string.apply_all_servers_body, writableServers),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    CtrlSwitch(checked = all, onCheckedChange = { all = it })
                }
            }
        }
    }
}

fun pauseLabel(d: PauseDuration): Int = when (d) {
    PauseDuration.S30 -> R.string.pause_30s
    PauseDuration.M1 -> R.string.pause_1m
    PauseDuration.M5 -> R.string.pause_5m
    PauseDuration.M10 -> R.string.pause_10m
    PauseDuration.H1 -> R.string.pause_1h
    PauseDuration.H8 -> R.string.pause_8h
    PauseDuration.UNTIL_ON -> R.string.pause_until_on
}
