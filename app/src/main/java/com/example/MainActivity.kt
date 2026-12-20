package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.GameRepository
import com.example.data.local.YankiDatabase
import com.example.game.ActiveOverlay
import com.example.game.CloudLoadState
import com.example.game.GameViewModel
import com.example.game.HubTab
import com.example.ui.DungeonGateOverlay
import com.example.ui.DungeonSummaryOverlay
import com.example.ui.GameCanvas
import com.example.ui.GameHud
import com.example.ui.HubOverlay
import com.example.ui.IdleOverlay
import com.example.ui.PauseOverlay
import com.example.ui.WorldMapOverlay
import com.example.ui.theme.EchoCyan
import com.example.ui.theme.MistSilver
import com.example.ui.theme.NightIndigo
import com.example.ui.theme.StarWhite
import com.example.ui.theme.YankiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            YankiTheme {
                YankiGameScreen()
            }
        }
    }
}

@Composable
private fun YankiGameScreen() {
    val viewModel: GameViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = YankiDatabase.getInstance(app)
                GameViewModel(
                    repository = GameRepository(db.playerProgressDao())
                )
            }
        }
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Save progress immediately when app goes to background
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                viewModel.persistOnPause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // 60fps simulation loop
    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    viewModel.stepFrame(dt)
                }
                lastNanos = frameNanos
            }
        }
    }

    // Handle Android Back button cleanly for all modal overlays
    BackHandler(enabled = state.overlay != ActiveOverlay.NONE) {
        viewModel.closeOverlay()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightIndigo)
    ) {
        when (val load = state.loadState) {
            is CloudLoadState.Loading -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(
                        color = EchoCyan,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Yankı dünyası yükleniyor…",
                        style = MaterialTheme.typography.titleSmall,
                        color = MistSilver
                    )
                }
            }
            is CloudLoadState.Error -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(28.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Kayıt Hatası",
                        style = MaterialTheme.typography.headlineMedium,
                        color = StarWhite
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = load.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistSilver,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = { viewModel.loadProgress() },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EchoCyan, contentColor = NightIndigo)
                    ) {
                        Text("Tekrar Dene", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            is CloudLoadState.Ready -> {
                GameCanvas(
                    state = state,
                    onArenaTap = { x, y -> viewModel.handleArenaTap(x, y) }
                )

                GameHud(
                    state = state,
                    onJoystickChange = { x, y -> viewModel.setJoystickInput(x, y) },
                    onEchoClick = { viewModel.triggerCenterEcho() },
                    onDashClick = { viewModel.triggerDash() },
                    onPauseClick = { viewModel.openOverlay(ActiveOverlay.PAUSE) },
                    onBagClick = { viewModel.openOverlay(ActiveOverlay.HUB, HubTab.UPGRADES) },
                    onMapClick = { viewModel.openOverlay(ActiveOverlay.MAP) },
                    onIdleClick = { viewModel.openOverlay(ActiveOverlay.IDLE) },
                    onSoundToggle = { viewModel.toggleSound() }
                )

                when (state.overlay) {
                    ActiveOverlay.NONE -> Unit
                    ActiveOverlay.HUB -> HubOverlay(
                        state = state,
                        onSelectTab = { viewModel.selectHubTab(it) },
                        onUpgrade = { viewModel.purchaseUpgrade(it) },
                        onEquipItem = { viewModel.equipItem(it) },
                        onSellItem = { viewModel.sellItem(it) },
                        onOpenChest = { viewModel.openTreasureChest() },
                        onUseRune = { viewModel.activateRuneBoost() },
                        onConvertShard = { viewModel.convertShard(it) },
                        onClaimAchievement = { viewModel.claimAchievement(it) },
                        onClose = { viewModel.closeOverlay() }
                    )
                    ActiveOverlay.MAP -> WorldMapOverlay(
                        state = state,
                        onSelectDungeon = { viewModel.openDungeonGate(it) },
                        onClose = { viewModel.closeOverlay() }
                    )
                    ActiveOverlay.DUNGEON_GATE -> {
                        val target = state.selectedDungeon
                        if (target != null) {
                            DungeonGateOverlay(
                                state = state,
                                dungeon = target,
                                onEnter = { viewModel.enterDungeon(it) },
                                onClose = { viewModel.closeOverlay() }
                            )
                        }
                    }
                    ActiveOverlay.DUNGEON_SUMMARY -> {
                        val sum = state.dungeonSummary
                        if (sum != null) {
                            DungeonSummaryOverlay(
                                summary = sum,
                                onReturnHub = { viewModel.closeOverlay() }
                            )
                        }
                    }
                    ActiveOverlay.IDLE -> IdleOverlay(
                        state = state,
                        isOfflineWelcome = false,
                        onCollect = { viewModel.collectIdleEnergy() },
                        onUpgradeSpeed = { viewModel.openOverlay(ActiveOverlay.HUB, HubTab.UPGRADES) },
                        onClose = { viewModel.closeOverlay() }
                    )
                    ActiveOverlay.OFFLINE_WELCOME -> IdleOverlay(
                        state = state,
                        isOfflineWelcome = true,
                        onCollect = { viewModel.collectIdleEnergy() },
                        onUpgradeSpeed = { viewModel.openOverlay(ActiveOverlay.HUB, HubTab.UPGRADES) },
                        onClose = { viewModel.closeOverlay() }
                    )
                    ActiveOverlay.PAUSE -> PauseOverlay(
                        state = state,
                        onResume = { viewModel.closeOverlay() },
                        onReturnHub = { viewModel.returnToHubFromDungeon(voluntary = true) },
                        onToggleSound = { viewModel.toggleSound() },
                        onResetProgress = { viewModel.resetProgress() }
                    )
                }
            }
        }
    }
}
