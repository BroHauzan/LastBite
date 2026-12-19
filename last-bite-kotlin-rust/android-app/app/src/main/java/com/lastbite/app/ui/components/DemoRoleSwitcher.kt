package com.lastbite.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lastbite.app.core.DemoRole
import com.lastbite.app.motion.MotionTokens
import com.lastbite.app.motion.fluidPress
import com.lastbite.app.theme.LastBiteColors

/**
 * Discreet floating frosted Demo Role Switcher pill.
 * Expands smoothly using Apple critically damped springs so presenters can jump
 * directly between Auth, Buyer, Vendor, and Admin flows mid-demo.
 */
@Composable
fun DemoRoleSwitcher(
    activeRole: DemoRole,
    onSwitchRole: (DemoRole) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .statusBarsPadding()
            .padding(top = 8.dp, end = 14.dp)
            .shadow(10.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.12f))
            .clip(CircleShape)
            .background(Color(0xD9181D13))
            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = expandHorizontally(MotionTokens.defaultSpring(0.32f)) + fadeIn(),
            exit = shrinkHorizontally(MotionTokens.defaultSpring(0.28f)) + fadeOut()
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 6.dp)
            ) {
                DemoRole.entries.forEach { role ->
                    val selected = role == activeRole
                    val interaction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .fluidPress(interaction, pressedScale = 0.92f, enableHaptic = true)
                            .clip(CircleShape)
                            .background(if (selected) LastBiteColors.PrimaryBright else Color.White.copy(alpha = 0.10f))
                            .clickable(
                                interactionSource = interaction,
                                indication = null
                            ) {
                                onSwitchRole(role)
                                expanded = false
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = role.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }

        val toggleInteraction = remember { MutableInteractionSource() }
        Row(
            modifier = Modifier
                .fluidPress(toggleInteraction, pressedScale = 0.92f, enableHaptic = true)
                .clip(CircleShape)
                .clickable(
                    interactionSource = toggleInteraction,
                    indication = null
                ) { expanded = !expanded }
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (expanded) Icons.Rounded.Close else Icons.Rounded.SwapHoriz,
                contentDescription = "Switch demo role",
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            if (!expanded) {
                Text(
                    text = activeRole.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }
}
