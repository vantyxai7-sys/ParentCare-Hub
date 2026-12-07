package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AiModelTier
import com.example.model.GroundingSource
import com.example.model.LiveVoiceUiState
import com.example.model.MockupScreen
import com.example.model.VoiceConnectionStatus
import com.example.ui.ParentCareViewModel
import com.example.ui.theme.*

private enum class PendingAudioAction {
  NONE,
  TRANSCRIBE,
  LIVE_VOICE
}

@Composable
fun AiAssistantScreen(
  viewModel: ParentCareViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val uriHandler = LocalUriHandler.current

  val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
  val isLoading by viewModel.isChatLoading.collectAsStateWithLifecycle()
  val selectedTier by viewModel.selectedAiTier.collectAsStateWithLifecycle()
  val isRecording by viewModel.isRecordingAudio.collectAsStateWithLifecycle()
  val recordingAmplitude by viewModel.recordingAmplitude.collectAsStateWithLifecycle()
  val isTranscribing by viewModel.isTranscribingAudio.collectAsStateWithLifecycle()
  val transcribedDraft by viewModel.transcribedDraftEvent.collectAsStateWithLifecycle()
  val aiError by viewModel.aiErrorMessage.collectAsStateWithLifecycle()
  val liveVoiceState by viewModel.liveVoiceState.collectAsStateWithLifecycle()

  var inputMessage by remember { mutableStateOf("") }
  var pendingAudioAction by remember { mutableStateOf(PendingAudioAction.NONE) }
  var permissionDeniedBanner by remember { mutableStateOf(false) }
  val listState = rememberLazyListState()

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { isGranted ->
    if (isGranted) {
      permissionDeniedBanner = false
      when (pendingAudioAction) {
        PendingAudioAction.TRANSCRIBE -> viewModel.startAudioTranscription(context)
        PendingAudioAction.LIVE_VOICE -> viewModel.startLiveVoiceConversation()
        PendingAudioAction.NONE -> Unit
      }
    } else {
      permissionDeniedBanner = true
    }
    pendingAudioAction = PendingAudioAction.NONE
  }

  fun requestMicThenRun(action: PendingAudioAction) {
    val hasPermission = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.RECORD_AUDIO
    ) == PackageManager.PERMISSION_GRANTED
    if (hasPermission) {
      permissionDeniedBanner = false
      when (action) {
        PendingAudioAction.TRANSCRIBE -> viewModel.startAudioTranscription(context)
        PendingAudioAction.LIVE_VOICE -> viewModel.startLiveVoiceConversation()
        PendingAudioAction.NONE -> Unit
      }
    } else {
      pendingAudioAction = action
      permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }
  }

  LaunchedEffect(transcribedDraft) {
    val draft = transcribedDraft
    if (!draft.isNullOrBlank()) {
      inputMessage = if (inputMessage.isBlank()) draft else "$inputMessage $draft"
      viewModel.consumeTranscribedDraft()
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      viewModel.cancelAudioTranscription()
      viewModel.stopLiveVoiceConversation()
    }
  }

  val quickPrompts = listOf(
    "Summarize my family's status" to AiModelTier.GENERAL,
    "What tasks are pending?" to AiModelTier.FAST,
    "Create a weekly care plan for parents" to AiModelTier.DEEP_REASONING,
    "Latest CDC guidelines for senior flu shots" to AiModelTier.SEARCH_GROUNDED
  )

  val lastMessageTextLen = messages.lastOrNull()?.text?.length ?: 0
  LaunchedEffect(messages.size, lastMessageTextLen, isLoading) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.size - 1)
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(AppBg)
  ) {
    Spacer(modifier = Modifier.height(8.dp))

    // Top Header: Back, Title, Live Voice Button, Reset Chat Button
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(
        onClick = { viewModel.navigateTo(MockupScreen.HOME) },
        modifier = Modifier
          .size(48.dp)
          .testTag("ai_assistant_back_btn")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = "Back",
          tint = TextDark
        )
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "AI Assistant",
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = TextDark,
          modifier = Modifier.testTag("ai_assistant_title")
        )
        Text(
          text = "${selectedTier.label} • Search, Chat & Live Voice",
          fontSize = 11.sp,
          color = TextMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      val isVoiceActive = liveVoiceState.status == VoiceConnectionStatus.ACTIVE ||
        liveVoiceState.status == VoiceConnectionStatus.CONNECTING

      FilledTonalIconButton(
        onClick = {
          if (isVoiceActive) {
            viewModel.stopLiveVoiceConversation()
          } else {
            requestMicThenRun(PendingAudioAction.LIVE_VOICE)
          }
        },
        colors = IconButtonDefaults.filledTonalIconButtonColors(
          containerColor = if (isVoiceActive) Color(0xFFFEE2E2) else AppTealContainer,
          contentColor = if (isVoiceActive) Color(0xFFDC2626) else AppTeal
        ),
        modifier = Modifier
          .size(48.dp)
          .testTag("ai_voice_call_btn")
      ) {
        Icon(
          imageVector = if (isVoiceActive) Icons.Default.CallEnd else Icons.Default.RecordVoiceOver,
          contentDescription = if (isVoiceActive) "End live voice conversation" else "Start live voice conversation"
        )
      }

      Spacer(modifier = Modifier.width(4.dp))

      IconButton(
        onClick = { viewModel.resetChatSession() },
        enabled = messages.isNotEmpty() && !isLoading,
        modifier = Modifier
          .size(48.dp)
          .testTag("ai_reset_chat_btn")
      ) {
        Icon(
          imageVector = Icons.Default.Refresh,
          contentDescription = "New conversation",
          tint = if (messages.isNotEmpty() && !isLoading) TextDark else TextLight
        )
      }
    }

    // Model / Mode Selector Strip (Chatbot Tiers + Search Grounding)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      AiModelTier.entries.forEach { tier ->
        val isSelected = selectedTier == tier
        FilterChip(
          selected = isSelected,
          onClick = { viewModel.setSelectedAiTier(tier) },
          leadingIcon = {
            val chipIcon = when (tier) {
              AiModelTier.AUTO -> Icons.Default.AutoAwesome
              AiModelTier.SEARCH_GROUNDED -> Icons.Default.TravelExplore
              AiModelTier.DEEP_REASONING -> Icons.Default.Psychology
              AiModelTier.COMPLEX_INTERACTIVE -> Icons.Default.Tune
              AiModelTier.GENERAL -> Icons.Default.ChatBubbleOutline
              AiModelTier.FAST -> Icons.Default.Bolt
            }
            Icon(
              imageVector = chipIcon,
              contentDescription = null,
              modifier = Modifier.size(16.dp)
            )
          },
          label = {
            Text(
              text = tier.label,
              fontSize = 12.sp,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
          },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = if (tier == AiModelTier.SEARCH_GROUNDED) AppTealContainer else PurpleSparkleBg,
            selectedLabelColor = if (tier == AiModelTier.SEARCH_GROUNDED) AppTeal else PurpleSparkle,
            selectedLeadingIconColor = if (tier == AiModelTier.SEARCH_GROUNDED) AppTeal else PurpleSparkle
          ),
          modifier = Modifier.testTag("ai_mode_chip_${tier.name.lowercase()}")
        )
      }
    }

    // Live Voice Conversation Panel (Gemini Live API: gemini-3.8-live)
    AnimatedVisibility(
      visible = liveVoiceState.status != VoiceConnectionStatus.IDLE
    ) {
      LiveVoicePanel(
        state = liveVoiceState,
        onStop = { viewModel.stopLiveVoiceConversation() },
        onRetry = { requestMicThenRun(PendingAudioAction.LIVE_VOICE) }
      )
    }

    // Permission / AI Error Banner
    if (permissionDeniedBanner) {
      Surface(
        color = Color(0xFFFEF3C7),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFF59E0B)),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 6.dp)
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Default.MicOff,
            contentDescription = null,
            tint = Color(0xFFB45309),
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Microphone permission was denied. Allow audio access to use Voice Conversations or Speech Transcription.",
            fontSize = 12.sp,
            color = Color(0xFF92400E),
            modifier = Modifier.weight(1f)
          )
          TextButton(onClick = { permissionDeniedBanner = false }) {
            Text("Dismiss", fontSize = 12.sp)
          }
        }
      }
    }

    aiError?.let { errText ->
      Surface(
        color = Color(0xFFFEE2E2),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 6.dp)
          .testTag("ai_error_banner")
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Default.ErrorOutline,
            contentDescription = null,
            tint = Color(0xFFDC2626),
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = errText,
            fontSize = 12.sp,
            color = Color(0xFF991B1B),
            modifier = Modifier.weight(1f)
          )
          TextButton(onClick = { viewModel.dismissAiError() }) {
            Text("Dismiss", fontSize = 12.sp, color = Color(0xFF991B1B))
          }
        }
      }
    }

    // Chat Thread or Empty Quick Starters
    if (messages.isEmpty()) {
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Box(
            modifier = Modifier
              .size(64.dp)
              .clip(CircleShape)
              .background(PurpleSparkleBg),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = null,
              tint = PurpleSparkle,
              modifier = Modifier.size(30.dp)
            )
          }

          Spacer(modifier = Modifier.height(14.dp))

          Text(
            text = "Your Personal Care Assistant",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark,
            textAlign = TextAlign.Center
          )

          Spacer(modifier = Modifier.height(6.dp))

          Text(
            text = "Chat across Gemini reasoning models, search live web guidance, transcribe voice notes, or tap the voice icon to talk in real time.",
            fontSize = 13.sp,
            color = TextMuted,
            textAlign = TextAlign.Center,
            lineHeight = 19.sp
          )

          Spacer(modifier = Modifier.height(18.dp))

          Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            quickPrompts.forEach { (prompt, suggestedTier) ->
              Surface(
                color = Color.White,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, AppBorder),
                modifier = Modifier.clickable {
                  viewModel.setSelectedAiTier(suggestedTier)
                  viewModel.sendChatMessage(prompt)
                }
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    imageVector = if (suggestedTier == AiModelTier.SEARCH_GROUNDED) {
                      Icons.Default.TravelExplore
                    } else {
                      Icons.Default.AutoAwesome
                    },
                    contentDescription = null,
                    tint = AppTeal,
                    modifier = Modifier.size(16.dp)
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = prompt,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppTeal
                  )
                }
              }
            }
          }
        }
      }
    } else {
      LazyColumn(
        state = listState,
        modifier = Modifier
          .weight(1f)
          .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        items(messages, key = { it.id }) { msg ->
          if (msg.isUser) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.End
            ) {
              Surface(
                color = UserBubbleBg,
                shape = RoundedCornerShape(18.dp).copy(
                  bottomEnd = CornerSize(4.dp)
                ),
                modifier = Modifier.widthIn(max = 285.dp)
              ) {
                Text(
                  text = msg.text,
                  fontSize = 14.sp,
                  color = UserBubbleText,
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
              }
            }
          } else {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.Top
            ) {
              Box(
                modifier = Modifier
                  .size(34.dp)
                  .clip(CircleShape)
                  .background(if (msg.isError) Color(0xFFFEE2E2) else PurpleSparkleBg),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = if (msg.isError) Icons.Default.ErrorOutline else Icons.Default.AutoAwesome,
                  contentDescription = null,
                  tint = if (msg.isError) Color(0xFFDC2626) else PurpleSparkle,
                  modifier = Modifier.size(18.dp)
                )
              }

              Spacer(modifier = Modifier.width(10.dp))

              Surface(
                color = Color.White,
                shape = RoundedCornerShape(18.dp).copy(
                  topStart = CornerSize(4.dp)
                ),
                border = BorderStroke(
                  1.dp,
                  if (msg.isError) Color(0xFFFCA5A5) else AppBorder
                ),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  msg.modelBadge?.let { badge ->
                    Text(
                      text = badge,
                      fontSize = 10.sp,
                      fontWeight = FontWeight.SemiBold,
                      color = AppTeal
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                  }

                  Text(
                    text = if (msg.text.isBlank()) "Thinking..." else msg.text,
                    fontSize = 14.sp,
                    color = if (msg.isError) Color(0xFF991B1B) else TextDark,
                    lineHeight = 20.sp
                  )

                  if (msg.sources.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                      text = "Google Search Sources",
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    GroundingSourcesRow(
                      sources = msg.sources,
                      onOpenUri = { uri ->
                        runCatching { uriHandler.openUri(uri) }
                      }
                    )
                  }
                }
              }
            }
          }
        }

        if (isLoading) {
          item {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(vertical = 4.dp)
            ) {
              CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                color = PurpleSparkle,
                strokeWidth = 2.dp
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = "Streaming response...",
                fontSize = 12.sp,
                color = TextMuted
              )
            }
          }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
      }
    }

    // Recording / Transcribing Indicator above Input Bar
    AnimatedVisibility(visible = isRecording || isTranscribing) {
      Surface(
        color = if (isRecording) Color(0xFFFEE2E2) else PurpleSparkleBg,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          if (isRecording) {
            Icon(
              imageVector = Icons.Default.GraphicEq,
              contentDescription = null,
              tint = Color(0xFFDC2626),
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Recording audio... Tap stop to transcribe",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF991B1B)
              )
              Spacer(modifier = Modifier.height(4.dp))
              LinearProgressIndicator(
                progress = { recordingAmplitude.coerceIn(0.08f, 1f) },
                color = Color(0xFFDC2626),
                trackColor = Color(0xFFFECACA),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(4.dp)
                  .clip(RoundedCornerShape(2.dp))
              )
            }
            TextButton(onClick = { viewModel.cancelAudioTranscription() }) {
              Text("Cancel", fontSize = 12.sp, color = Color(0xFF991B1B))
            }
          } else {
            CircularProgressIndicator(
              modifier = Modifier.size(16.dp),
              color = PurpleSparkle,
              strokeWidth = 2.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = "Transcribing audio with Gemini (gemini-3.5-transcribe)...",
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
              color = PurpleSparkle
            )
          }
        }
      }
    }

    // Bottom Input Bar (Mic Transcribe + Input Field + Send)
    Surface(
      color = Color.White,
      border = BorderStroke(1.dp, AppBorder),
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .imePadding()
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = {
            if (isRecording) {
              viewModel.stopAudioAndTranscribe()
            } else {
              requestMicThenRun(PendingAudioAction.TRANSCRIBE)
            }
          },
          enabled = !isTranscribing && !isLoading,
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (isRecording) Color(0xFFFEE2E2) else Color(0xFFF1F5F9))
            .testTag("ai_mic_transcribe_btn")
        ) {
          Icon(
            imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
            contentDescription = if (isRecording) "Stop and transcribe audio" else "Record audio to transcribe",
            tint = if (isRecording) Color(0xFFDC2626) else AppTeal
          )
        }

        Spacer(modifier = Modifier.width(8.dp))

        OutlinedTextField(
          value = inputMessage,
          onValueChange = { inputMessage = it },
          placeholder = {
            Text(
              text = if (selectedTier == AiModelTier.SEARCH_GROUNDED) {
                "Ask a question with Google Search..."
              } else {
                "Ask anything about your family care..."
              },
              color = TextLight,
              fontSize = 14.sp
            )
          },
          shape = RoundedCornerShape(24.dp),
          maxLines = 3,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AppTeal,
            unfocusedBorderColor = AppBorder,
            focusedContainerColor = Color(0xFFF8FAFC),
            unfocusedContainerColor = Color(0xFFF8FAFC)
          ),
          modifier = Modifier
            .weight(1f)
            .testTag("ai_assistant_input")
        )

        Spacer(modifier = Modifier.width(8.dp))

        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (inputMessage.isNotBlank() && !isLoading && !isRecording) AppTeal else Color(0xFFCBD5E1))
            .clickable(enabled = inputMessage.isNotBlank() && !isLoading && !isRecording) {
              val text = inputMessage
              inputMessage = ""
              viewModel.sendChatMessage(text)
            }
            .testTag("ai_assistant_send_btn"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Send,
            contentDescription = "Send",
            tint = Color.White,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun GroundingSourcesRow(
  sources: List<GroundingSource>,
  onOpenUri: (String) -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    sources.forEachIndexed { index, source ->
      Surface(
        color = AppTealContainer,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MintBorder),
        modifier = Modifier
          .clickable { onOpenUri(source.uri) }
          .testTag("ai_grounding_source_$index")
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Default.Public,
            contentDescription = null,
            tint = AppTeal,
            modifier = Modifier.size(13.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = source.title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = OnAppTealContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 160.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = "Open source",
            tint = AppTeal,
            modifier = Modifier.size(12.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun LiveVoicePanel(
  state: LiveVoiceUiState,
  onStop: () -> Unit,
  onRetry: () -> Unit
) {
  Surface(
    color = Color.White,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.dp, AppTeal),
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 8.dp)
      .testTag("ai_live_voice_panel")
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(
              when (state.status) {
                VoiceConnectionStatus.ERROR -> Color(0xFFFEE2E2)
                VoiceConnectionStatus.ACTIVE -> AppTealContainer
                else -> PurpleSparkleBg
              }
            ),
          contentAlignment = Alignment.Center
        ) {
          if (state.status == VoiceConnectionStatus.CONNECTING) {
            CircularProgressIndicator(
              modifier = Modifier.size(20.dp),
              color = PurpleSparkle,
              strokeWidth = 2.dp
            )
          } else {
            Icon(
              imageVector = if (state.status == VoiceConnectionStatus.ERROR) Icons.Default.ErrorOutline else Icons.Default.GraphicEq,
              contentDescription = null,
              tint = if (state.status == VoiceConnectionStatus.ERROR) Color(0xFFDC2626) else AppTeal,
              modifier = Modifier.size(22.dp)
            )
          }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Gemini Live Voice Call",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
          )
          Text(
            text = state.errorMessage ?: state.statusMessage,
            fontSize = 12.sp,
            color = if (state.status == VoiceConnectionStatus.ERROR) Color(0xFFDC2626) else AppTeal
          )
        }

        if (state.status == VoiceConnectionStatus.ERROR) {
          TextButton(onClick = onRetry) {
            Text("Retry", color = AppTeal, fontWeight = FontWeight.SemiBold)
          }
        }

        Button(
          onClick = onStop,
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .heightIn(min = 40.dp)
            .testTag("ai_end_voice_btn")
        ) {
          Icon(
            imageVector = Icons.Default.CallEnd,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("End", fontSize = 12.sp, color = Color.White)
        }
      }

      if (state.transcripts.isNotEmpty()) {
        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = AppBorder)
        Spacer(modifier = Modifier.height(8.dp))
        state.transcripts.takeLast(4).forEach { entry ->
          Text(
            text = if (entry.isUser) "You: ${entry.text}" else "Assistant: ${entry.text}",
            fontSize = 12.sp,
            color = if (entry.isUser) TextMuted else TextDark,
            fontWeight = if (entry.isUser) FontWeight.Normal else FontWeight.Medium,
            modifier = Modifier.padding(vertical = 2.dp)
          )
        }
      }
    }
  }
}
