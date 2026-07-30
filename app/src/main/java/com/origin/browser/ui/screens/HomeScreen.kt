package com.origin.browser.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.origin.browser.R
import com.origin.browser.ui.theme.*
import java.util.Calendar
import kotlin.math.absoluteValue
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userName: String,
    isAdBlockEnabled: Boolean,
    isStealthMode: Boolean,
    tabsCount: Int = 0,
    onSearch: (String) -> Unit,
    onChangeName: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenTabs: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleStealthMode: () -> Unit,
    onToggleAdBlock: () -> Unit
) {
    var textInput by remember { mutableStateOf("") }
    var isMoreMenuOpen by remember { mutableStateOf(false) }

    val calendar = remember { Calendar.getInstance() }
    val hour = remember { calendar.get(Calendar.HOUR_OF_DAY) }
    val dayOfWeek = remember { calendar.get(Calendar.DAY_OF_WEEK) }
    val seed = remember { Random.nextInt() }
    val greetingTitle = remember(hour, dayOfWeek, seed) {
        fun pick(vararg options: String) = options[seed.absoluteValue % options.size]

        val morning = arrayOf("Good Morning", "Morning", "Rise and Shine", "Morning Sunshine", "Hello There")
        val afternoon = arrayOf("Good Afternoon", "Happy Afternoon", "Afternoon Vibes", "Stay Productive", "Hope Your Day Is Going Well")
        val evening = arrayOf("Good Evening", "Evening", "Hope You Had a Good Day", "Wind Down Time", "Evening Chill")
        val night = arrayOf("Hey Night Owl", "Late Night Browsing", "Still Up?", "Moonlight Browsing", "Midnight Mode")
        val weekend = arrayOf("Happy Weekend", "Weekend Vibes", "Enjoy Your Weekend", "Weekend Mode", "Time to Relax")
        val sunday = arrayOf("Happy Sunday", "Sunday Vibes", "Relax and Recharge", "Slow Sunday", "Easy Like Sunday Morning")
        val monday = arrayOf("Happy Monday", "New Week New Goals", "Monday Motivation", "Rise and Grind", "Fresh Start")
        val friday = arrayOf("Happy Friday", "Friday Feels", "Weekend Loading...", "TGIF", "Friday Vibes")

        val slot = when (hour) {
            in 0..3 -> 0
            in 4..5 -> 1
            in 6..7 -> 2
            in 8..9 -> 3
            in 10..11 -> 4
            in 12..13 -> 5
            in 14..15 -> 6
            in 16..17 -> 7
            in 18..19 -> 8
            in 20..21 -> 9
            else -> 10
        }

        when (slot) {
            0 -> when (dayOfWeek) {
                Calendar.SATURDAY, Calendar.SUNDAY -> pick("Late Night Weekend", "Weekend Night Owl", "After Hours")
                else -> pick(*night)
            }
            1 -> when (dayOfWeek) {
                Calendar.SATURDAY, Calendar.SUNDAY -> pick("Weekend Early Bird", "Early Riser", "Up Before the Sun")
                Calendar.FRIDAY -> pick("Early Start", "TGIF!", "Weekend Bound")
                else -> pick("Rise and Shine", "Early Bird", "Daybreak", "Up Before the Sun")
            }
            2 -> when (dayOfWeek) {
                Calendar.SATURDAY, Calendar.SUNDAY -> pick("Good Morning", "Happy Weekend", "Peaceful Morning", "Weekend Sunshine")
                Calendar.FRIDAY -> pick("TGIF!", "Friday Morning", "Good Morning")
                else -> pick("Good Morning", "Morning Sunshine", "Sunrise Mode", "Fresh Start", "Another Beautiful Day")
            }
            3 -> when (dayOfWeek) {
                Calendar.SATURDAY, Calendar.SUNDAY -> pick(*weekend)
                Calendar.MONDAY -> pick(*monday)
                Calendar.FRIDAY -> pick(*friday)
                Calendar.WEDNESDAY -> pick("Happy Hump Day", "Midweek Momentum", "Over the Hump")
                else -> pick(*morning)
            }
            4 -> when (dayOfWeek) {
                Calendar.SATURDAY, Calendar.SUNDAY -> pick("Weekend Bliss", "No Plans? Perfect", "Sip Back and Relax")
                Calendar.MONDAY -> pick("Go Get 'Em", "Week Ahead", "Monday Hustle", "Crush This Week")
                Calendar.FRIDAY -> pick("Friday Energy", "Weekend Eve", "Let the Weekend Begin")
                Calendar.WEDNESDAY -> pick("Midweek Hustle", "Keep the Pace", "Wednesday Momentum")
                else -> pick("Stay Productive", "Keep Going", "You're on a Roll")
            }
            5 -> when (dayOfWeek) {
                Calendar.SATURDAY, Calendar.SUNDAY -> pick("Weekend Lunch", "Enjoy Your Day", "Weekend Chill", "Good Times")
                Calendar.FRIDAY -> pick("Happy Friday", "Lunch and Celebrate", "Weekend Starts Now")
                Calendar.SUNDAY -> pick(*sunday)
                else -> pick("Happy Lunch Hour", "Fuel Up", "Midday Break", "Lunch Time", "Recharge")
            }
            6 -> when (dayOfWeek) {
                Calendar.SATURDAY, Calendar.SUNDAY -> pick("Weekend Vibes", "Afternoon Relaxation", "Weekend Reset")
                Calendar.FRIDAY -> pick("Friday Frenzy", "Weekend's Calling", "Freedom Friday", "Last Push")
                Calendar.THURSDAY -> pick("Almost Friday", "The End Is Near", "Final Stretch")
                else -> pick(*afternoon)
            }
            7 -> when (dayOfWeek) {
                Calendar.SATURDAY, Calendar.SUNDAY -> pick("Enjoy Your Weekend", "Easy Afternoon", "Weekend Browsing")
                Calendar.FRIDAY -> pick("Weekend Is Here", "Let the Weekend Begin", "Celebrate Good Times")
                Calendar.THURSDAY -> pick("Weekend Loading...", "Almost Weekend")
                else -> pick(*afternoon)
            }
            8 -> when (dayOfWeek) {
                Calendar.SATURDAY, Calendar.SUNDAY -> pick("Good Evening", "Weekend Nights", "Evening Enjoyment")
                Calendar.FRIDAY -> pick("Weekend Mode", "Happy Friday Night", "Weekend Begins")
                else -> pick(*evening)
            }
            9 -> when (dayOfWeek) {
                Calendar.SATURDAY -> pick("Weekend Vibes", "Saturday Night", "Evening Chill")
                Calendar.SUNDAY -> pick("Hope You Had a Nice Weekend", "Sunday Night Feels", "Ready for the Week?")
                Calendar.FRIDAY -> pick("Happy Friday Night", "Friday Night Feels", "Weekend Mode")
                Calendar.MONDAY -> pick("Hope You Had a Great Day", "Good Night", "Monday Done")
                else -> pick("Hope You Had a Good Day", "Evening Relaxation", "How Was Your Day")
            }
            else -> when (dayOfWeek) {
                Calendar.SATURDAY -> pick("Weekend Nights", "Late Weekend Browsing")
                Calendar.SUNDAY -> pick("Sunday Night Feels", "Late Sunday", "Calm Before the Week")
                Calendar.FRIDAY -> pick("Friday Night Feels", "Weekend Begins", "Late Night Friday")
                else -> pick("Getting Late", "Time to Rest", "Good Night", "Wind Down")
            }
        }
    }

    val displayName = userName.ifBlank { "Explorer" }
    val interBold = FontFamily(Font(R.font.inter_variable, FontWeight.Bold))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OriginDarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "W",
                fontFamily = interBold,
                fontWeight = FontWeight.Bold,
                fontSize = 40.sp,
                color = OriginWhite,
                letterSpacing = (-1).sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "$greetingTitle, $displayName",
                fontFamily = interBold,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = OriginWhite,
                letterSpacing = (-1).sp,
                lineHeight = 34.sp,
                modifier = Modifier
                    .clickable { onChangeName() }
                    .padding(horizontal = 4.dp, vertical = 6.dp)
            )

            Spacer(modifier = Modifier.weight(1f))
        }

        OriginPillBar(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
            searchValue = textInput,
            onSearchValueChange = { textInput = it },
            onSearch = {
                if (textInput.isNotBlank()) {
                    onSearch(textInput.trim())
                }
            },
            onOpenTabs = onOpenTabs,
            onMoreClick = { isMoreMenuOpen = true }
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 100.dp)
        ) {
            DropdownMenu(
                expanded = isMoreMenuOpen,
                onDismissRequest = { isMoreMenuOpen = false },
                modifier = Modifier
                    .background(OriginDarkBackground.copy(alpha = 0.95f))
                    .border(1.dp, OriginOutline, RoundedCornerShape(8.dp))
            ) {
                DropdownMenuItem(
                    text = { Text("Bookmarks", color = OriginWhite) },
                    leadingIcon = {
                        Image(
                            painter = painterResource(id = R.drawable.ic_bookmark),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    onClick = {
                        isMoreMenuOpen = false
                        onOpenBookmarks()
                    }
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            if (isAdBlockEnabled) "Ad Blocker: ON" else "Ad Blocker: OFF",
                            color = if (isAdBlockEnabled) Color(0xFF6BFFB8) else OriginWhite
                        )
                    },
                    leadingIcon = {
                        Image(
                            painter = painterResource(id = R.drawable.ic_ad_blocker),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    onClick = {
                        isMoreMenuOpen = false
                        onToggleAdBlock()
                    }
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            if (isStealthMode) "Stealth Mode: ON" else "Stealth Mode: OFF",
                            color = if (isStealthMode) Color(0xFF6BFFB8) else OriginWhite
                        )
                    },
                    leadingIcon = {
                        Image(
                            painter = painterResource(id = R.drawable.ic_stealth_mode),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    onClick = {
                        isMoreMenuOpen = false
                        onToggleStealthMode()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Settings", color = OriginWhite) },
                    leadingIcon = {
                        Image(
                            painter = painterResource(id = R.drawable.ic_settings),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    onClick = {
                        isMoreMenuOpen = false
                        onOpenSettings()
                    }
                )
            }
        }
    }
}

@Composable
private fun OriginPillBar(
    modifier: Modifier = Modifier,
    searchValue: String,
    onSearchValueChange: (String) -> Unit,
    onSearch: () -> Unit,
    onOpenTabs: () -> Unit,
    onMoreClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(OriginBlack.copy(alpha = 0.5f))
                .border(1.dp, OriginWhite, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_search),
                    contentDescription = "Search",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                OutlinedTextField(
                    value = searchValue,
                    onValueChange = onSearchValueChange,
                    placeholder = {
                        Text(
                            text = "Search here...",
                            color = OriginWhite.copy(alpha = 0.5f),
                            fontSize = 14.sp
                        )
                    },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = OriginWhite,
                        fontSize = 14.sp
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        cursorColor = OriginWhite
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(OriginBlack.copy(alpha = 0.5f))
                .border(1.dp, OriginWhite, CircleShape)
                .clickable { onOpenTabs() },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_tabs),
                contentDescription = "Tabs",
                modifier = Modifier.size(22.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(OriginBlack.copy(alpha = 0.5f))
                .border(1.dp, OriginWhite, CircleShape)
                .clickable { onMoreClick() },
            contentAlignment = Alignment.Center
        ) {
            ThreeDotsIcon()
        }
    }
}

@Composable
private fun ThreeDotsIcon() {
    Canvas(modifier = Modifier.size(4.dp, 20.dp)) {
        val dotRadius = 2.dp.toPx()
        val dotSpacing = 8.dp.toPx()
        val startY = (size.height - (dotRadius * 2 + dotSpacing * 2)) / 2 + dotRadius
        drawCircle(
            color = Color.White,
            radius = dotRadius,
            center = Offset(size.width / 2, startY)
        )
        drawCircle(
            color = Color.White,
            radius = dotRadius,
            center = Offset(size.width / 2, startY + dotSpacing)
        )
        drawCircle(
            color = Color.White,
            radius = dotRadius,
            center = Offset(size.width / 2, startY + dotSpacing * 2)
        )
    }
}
