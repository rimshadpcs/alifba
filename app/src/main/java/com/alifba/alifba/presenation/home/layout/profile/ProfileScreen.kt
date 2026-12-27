package com.alifba.alifba.presenation.home.layout.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.border
import com.alifba.alifba.R
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.ui_components.widgets.AnswerCard
import com.alifba.alifba.ui_components.widgets.AnswerState
import com.alifba.alifba.ui_components.widgets.AuthTextField
import com.alifba.alifba.ui_components.widgets.LessonCircleButton
import com.alifba.alifba.ui_components.widgets.LessonPrimaryButton
import com.alifba.alifba.ui_components.theme.black
import com.alifba.alifba.ui_components.theme.white
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager

/** The ages a child can be set to; the last one reads "13+" */
private val EditProfileAges = (4..13).toList()

@Composable
internal fun EditProfileSheetContent(
    avatar: String?,
    name: String,
    onNameChange: (String) -> Unit,
    nameError: String?,
    age: Int?,
    onAgeChange: (Int) -> Unit,
    canRemove: Boolean,
    onChangeBuddy: () -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
    onRemove: () -> Unit,
    isTablet: Boolean
) {
    val k = LessonTheme.scale()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .navigationBarsPadding()
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Title centred, round close button on the right
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 12.dp)
        ) {
            Text(
                text = "Edit profile",
                style = LessonTheme.question().copy(fontSize = (28 * k).sp),
                modifier = Modifier.align(Alignment.Center)
            )
            LessonCircleButton(
                modifier = Modifier.align(Alignment.CenterEnd),
                onClick = onClose
            ) {
                androidx.compose.material3.Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.Close,
                    contentDescription = "Close",
                    tint = LessonTheme.primary,
                    modifier = Modifier.size((20 * k).dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = LessonTheme.margin)
                .padding(top = 8.dp, bottom = 16.dp)
        ) {
            // Avatar and "Change buddy" both open the avatar picker
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ProfileAvatar(
                    avatar = avatar,
                    size = (120 * k).dp,
                    ringWidth = if (isTablet) 8.dp else 5.dp,
                    badgeSize = (40 * k).dp,
                    modifier = Modifier.clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) {
                        SoundEffectManager.playClickSound()
                        onChangeBuddy()
                    }
                )
                Text(
                    text = "Change buddy",
                    style = LessonTheme.answer().copy(fontSize = (17 * k).sp, color = LessonTheme.primaryEdge),
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .clickable(
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null
                        ) {
                            SoundEffectManager.playClickSound()
                            onChangeBuddy()
                        }
                )
            }

            AuthTextField(
                value = name,
                onValueChange = onNameChange,
                placeholder = "Enter name",
                icon = null,
                modifier = Modifier.padding(top = 24.dp),
                label = "Child\u2019s name",
                hint = nameError,
                hintStyle = com.alifba.alifba.ui_components.widgets.AuthHintStyle.Bad,
                isError = nameError != null,
                capitalization = androidx.compose.ui.text.input.KeyboardCapitalization.Words,
                imeAction = androidx.compose.ui.text.input.ImeAction.Done,
                focusHalo = true
            )

            Text(
                text = "Age",
                style = LessonTheme.answer().copy(fontSize = (17 * k).sp),
                modifier = Modifier.padding(start = 4.dp, top = 24.dp, bottom = 8.dp)
            )

            // Two rows of five
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                EditProfileAges.chunked(5).forEach { rowAges ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowAges.forEach { value ->
                            Box(modifier = Modifier.weight(1f)) {
                                AnswerCard(
                                    state = if (age == value) AnswerState.Selected else AnswerState.Normal,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height((52 * k).dp),
                                    onClick = { onAgeChange(value) }
                                ) { labelColor ->
                                    Text(
                                        text = if (value == EditProfileAges.last()) "$value+" else "$value",
                                        style = LessonTheme.answer().copy(fontSize = (22 * k).sp, color = labelColor)
                                    )
                                }
                            }
                        }
                        repeat(5 - rowAges.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(horizontal = LessonTheme.margin)
                .padding(top = 8.dp, bottom = if (canRemove) 4.dp else 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LessonPrimaryButton(title = "Save", onClick = onSave)

            if (canRemove) {
                Text(
                    text = "Remove this profile",
                    style = LessonTheme.answer().copy(fontSize = (17 * k).sp, color = LessonTheme.wrongEdge),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .clickable(
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null
                        ) {
                            SoundEffectManager.playClickSound()
                            onRemove()
                        }
                        .wrapContentHeight(Alignment.CenterVertically)
                )
            }
        }
    }
}

/**
 * The child's avatar in a black ring with the blue pencil badge, at the top of the Edit
 * profile sheet.
 */
@Composable
private fun ProfileAvatar(
    avatar: String?,
    size: Dp,
    ringWidth: Dp,
    badgeSize: Dp,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(size)) {
        Image(
            painter = painterResource(
                id = if (avatar != null) getAvatarHeadShots(avatar) else R.drawable.avatar9
            ),
            contentDescription = "User Avatar",
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(white)
                .border(ringWidth, black, CircleShape),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 2.dp, y = 6.dp)
                .size(badgeSize)
                .background(LessonTheme.primary, CircleShape)
                .border(3.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.Edit,
                contentDescription = "Edit profile",
                tint = Color.White,
                modifier = Modifier.size(badgeSize * 0.5f)
            )
        }
    }
}

// Avatar helper function
fun getAvatarHeadShots(avatarName: String): Int {
    return when (avatarName) {
        "Deenasaur" -> R.drawable.deenasaur_head
        "Duallama" -> R.drawable.duallama_head
        "Firdawsaur" -> R.drawable.firdawsaur_head
        "Ihsaninguin" -> R.drawable.ihsaninguin_head
        "Imamoth" -> R.drawable.imamoth_head
        "Khilafox" -> R.drawable.khilafox_head
        "Shukraf" -> R.drawable.shukraf_head
        "Jannah Bee", "Jannahbee" -> R.drawable.jannahbee_head
        "Qadragon" -> R.drawable.qadragon_head
        "Sabracorn" -> R.drawable.sabracorn_head
        "Sadiqling" -> R.drawable.sadiqling_head
        "Sidqhog" -> R.drawable.sidqhog_head
        else -> R.drawable.avatar9 // Default fallback
    }
}
