package com.example

import com.example.ai.ParentCareGeminiService
import com.example.audio.VoiceAudioRecorder
import com.example.data.ParentCareRepository
import com.example.model.AiModelTier
import com.example.model.CheckInOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiRoutingAndAudioTest {

  private val service = ParentCareGeminiService()

  @Test
  fun resolveModelTier_routesSearchKeywordsToSearchGroundedHydrogen() {
    val tier = service.resolveModelTier("What are the latest Medicare vaccine guidelines?", AiModelTier.AUTO)
    assertEquals(AiModelTier.SEARCH_GROUNDED, tier)
    assertEquals("gemini-4-hydrogen", tier.modelId)
  }

  @Test
  fun resolveModelTier_routesPlanningKeywordsToDeepReasoningCarbon() {
    val tier = service.resolveModelTier("Create a long-term emergency care plan for Dad", AiModelTier.AUTO)
    assertEquals(AiModelTier.DEEP_REASONING, tier)
    assertEquals("gemini-4-carbon", tier.modelId)
  }

  @Test
  fun resolveModelTier_routesInteractiveKeywordsToArgon() {
    val tier = service.resolveModelTier("Build a step by step checklist for tomorrow's appointment", AiModelTier.AUTO)
    assertEquals(AiModelTier.COMPLEX_INTERACTIVE, tier)
    assertEquals("gemini-4-argon", tier.modelId)
  }

  @Test
  fun resolveModelTier_routesShortPromptsToFlashLite() {
    val tier = service.resolveModelTier("Hi, status?", AiModelTier.AUTO)
    assertEquals(AiModelTier.FAST, tier)
    assertEquals("gemini-3.1-flash-lite", tier.modelId)
  }

  @Test
  fun resolveModelTier_respectsExplicitUserSelection() {
    val tier = service.resolveModelTier("Hi", AiModelTier.SEARCH_GROUNDED)
    assertEquals(AiModelTier.SEARCH_GROUNDED, tier)
  }

  @Test
  fun wrapPcmAsWav_producesValidRiffWaveHeader() {
    val pcm = ByteArray(320) { 1 }
    val wav = VoiceAudioRecorder.wrapPcmAsWav(pcm)
    assertEquals(44 + 320, wav.size)
    assertEquals("RIFF", String(wav.copyOfRange(0, 4), Charsets.US_ASCII))
    assertEquals("WAVE", String(wav.copyOfRange(8, 12), Charsets.US_ASCII))
    assertEquals("fmt ", String(wav.copyOfRange(12, 16), Charsets.US_ASCII))
    assertEquals("data", String(wav.copyOfRange(36, 40), Charsets.US_ASCII))
  }

  @Test
  fun applyCloudProfile_updatesRepositoryCheckInAndFamilyName() {
    val repo = ParentCareRepository(null)
    repo.applyCloudProfile(
      cloudFamilyName = "Patel Family",
      cloudSelectedPlan = "Family Plus",
      cloudMomCheckedIn = true,
      cloudMomOption = CheckInOption.DOING_GOOD,
      cloudMomLastUpdated = "May 18 • 8:00 AM",
      cloudDadCheckedIn = false,
      cloudDadOption = null,
      cloudDadLastUpdated = "No check-in yet"
    )
    assertEquals("Patel Family", repo.familyName.value)
    assertEquals("Family Plus", repo.selectedPlanName.value)
    assertTrue(repo.momCheckedIn.value)
    assertEquals(CheckInOption.DOING_GOOD, repo.momCheckInOption.value)
  }
}
