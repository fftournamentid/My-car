package com.example.ui.screens.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.UserRole
import com.example.data.model.UserSession
import com.example.ui.components.DemoPillBadge
import com.example.ui.components.RedPrimaryButton
import com.example.ui.components.RedRouteBrandMark
import com.example.ui.theme.BorderGray
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.LightBlushBackground
import com.example.ui.theme.MainText
import com.example.ui.theme.PrimaryRed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryRed
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftRoseSurface
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    isSeeded: Boolean,
    session: UserSession,
    appDisplayName: String = "RedRoute",
    onNavigateToWelcome: () -> Unit,
    onNavigateToRoleSelection: () -> Unit,
    onNavigateToCustomerHome: () -> Unit,
    onNavigateToDriverHome: () -> Unit,
    onNavigateToAdminDashboard: () -> Unit
) {
    val scale = remember { Animatable(0.75f) }

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    LaunchedEffect(isSeeded, session.activeUserId, session.activeRole, session.hasSeenWelcome) {
        if (!isSeeded) return@LaunchedEffect
        delay(1150)
        when {
            session.activeUserId != null && session.activeRole == UserRole.ADMIN -> onNavigateToAdminDashboard()
            session.activeUserId != null && session.activeRole == UserRole.CUSTOMER -> onNavigateToCustomerHome()
            session.activeUserId != null && session.activeRole == UserRole.DRIVER -> onNavigateToDriverHome()
            session.hasSeenWelcome -> onNavigateToRoleSelection()
            else -> onNavigateToWelcome()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(PrimaryRed, SecondaryRed, DeepCrimson)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scale.value)
                .padding(horizontal = 32.dp)
        ) {
            Surface(
                modifier = Modifier.size(104.dp),
                shape = RoundedCornerShape(28.dp),
                color = PureWhite,
                shadowElevation = 12.dp
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_launcher_redroute_1796922266020),
                    contentDescription = "$appDisplayName logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = appDisplayName,
                style = MaterialTheme.typography.displayLarge,
                color = PureWhite,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Fast, reliable city rides on demand",
                style = MaterialTheme.typography.bodyLarge,
                color = PureWhite.copy(alpha = 0.88f),
                textAlign = TextAlign.Center
            )
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp),
            shape = RoundedCornerShape(999.dp),
            color = PureWhite.copy(alpha = 0.16f)
        ) {
            Text(
                text = "DEMO RIDE PLATFORM",
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite,
                letterSpacing = 1.2.sp,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
                .background(LightBlushBackground)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_welcome_hero_1796922265480),
                contentDescription = "RedRoute sleek crimson sedan city mobility illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, PureWhite)
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RedRouteBrandMark(size = 40.dp, showText = true)
                DemoPillBadge("DEMO APP")
            }
        }

        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Move across the city with confidence",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                color = MainText
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Book Bikes, Autos, Hatchbacks, Sedans & SUVs in seconds with upfront demo fares and live trip progress.",
                style = MaterialTheme.typography.bodyLarge,
                color = SecondaryText
            )
            Spacer(modifier = Modifier.height(24.dp))

            WelcomeFeatureRow(
                icon = Icons.Filled.Schedule,
                title = "2–6 Min Pickups",
                subtitle = "15+ verified fictional fleet vehicles ready across 5 categories"
            )
            Spacer(modifier = Modifier.height(14.dp))
            WelcomeFeatureRow(
                icon = Icons.Filled.VerifiedUser,
                title = "Verified Demo Partners",
                subtitle = "Only approved, active, and subscribed drivers appear in search"
            )
            Spacer(modifier = Modifier.height(14.dp))
            WelcomeFeatureRow(
                icon = Icons.Filled.Shield,
                title = "Live Tracking & In-App Chat",
                subtitle = "Simulated booking progress, driver chat, call, and saved history"
            )

            Spacer(modifier = Modifier.height(32.dp))
            RedPrimaryButton(
                text = "Get Started",
                onClick = onGetStarted,
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                modifier = Modifier.fillMaxWidth(),
                testTag = "welcome_get_started_button"
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun WelcomeFeatureRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            modifier = Modifier.size(44.dp),
            shape = RoundedCornerShape(12.dp),
            color = SoftRoseSurface
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = PrimaryRed,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MainText
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText
            )
        }
    }
}

@Composable
fun RoleSelectionScreen(
    onContinueCustomer: () -> Unit,
    onContinueDriver: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBlushBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RedRouteBrandMark(size = 44.dp)
                DemoPillBadge("LOCAL DEMO")
            }
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = "Choose Your Experience",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MainText
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Sign in as a Customer to book rides or as a Driver Partner to accept trips and earn.",
                style = MaterialTheme.typography.bodyMedium,
                color = SecondaryText
            )
            Spacer(modifier = Modifier.height(26.dp))

            RoleOptionCard(
                title = "Customer",
                subtitle = "Search verified vehicles, book instant rides, track trips & chat with drivers",
                badgeText = "BOOK RIDES",
                badgeColor = SuccessGreen,
                icon = Icons.Filled.Person,
                highlighted = true,
                testTag = "role_customer_card",
                onClick = onContinueCustomer
            )
            Spacer(modifier = Modifier.height(16.dp))
            RoleOptionCard(
                title = "Driver",
                subtitle = "Manage incoming ride requests, vehicle profile, subscriptions & daily earnings",
                badgeText = "DRIVE & EARN",
                badgeColor = PrimaryRed,
                icon = Icons.Filled.LocalTaxi,
                highlighted = true,
                testTag = "role_driver_card",
                onClick = onContinueDriver
            )

            Spacer(modifier = Modifier.height(28.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, BorderGray)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Demo Credentials (Password: 123456)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MainText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Customer: customer@demo.com\nDriver: driver@demo.com",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                }
            }
        }
    }
}

@Composable
private fun RoleOptionCard(
    title: String,
    subtitle: String,
    badgeText: String,
    badgeColor: Color,
    icon: ImageVector,
    highlighted: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(
            width = if (highlighted) 1.8.dp else 1.dp,
            color = if (highlighted) PrimaryRed else BorderGray
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (highlighted) 4.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (highlighted) PrimaryRed else SoftRoseSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (highlighted) PureWhite else PrimaryRed,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MainText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = CircleShape,
                color = if (highlighted) SoftRoseSurface else LightBlushBackground,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = PrimaryRed,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
