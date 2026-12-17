package com.example.dailyzen.feature.appblocking.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyzen.domain.model.AppPolicy
import com.example.dailyzen.domain.model.BlockScheduleType
import com.example.dailyzen.domain.repository.AppPolicyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppBlocklistViewModel @Inject constructor(
    private val appPolicyRepository: AppPolicyRepository,
) : ViewModel() {

    private val preferredScheduleMode = MutableStateFlow<BlockScheduleMode?>(null)
    private var latestPolicies: List<AppPolicy> = emptyList()

    val uiState: StateFlow<AppBlocklistUiState> = combine(
        appPolicyRepository.observeAllPolicies(),
        preferredScheduleMode,
    ) { policies, overrideMode ->
        latestPolicies = policies
        val derivedMode = overrideMode
            ?: policies.firstOrNull()?.scheduleType?.toUiMode()
            ?: BlockScheduleMode.FocusOnly

        val appItems = policies
            .distinctBy { it.packageName }
            .map { policy ->
                BlockableAppUi(
                    packageName = policy.packageName,
                    appName = policy.appLabel,
                    isBlocked = policy.isBlocked,
                )
            }

        AppBlocklistUiState(
            scheduleMode = derivedMode,
            hasUsageAccess = false,
            hasOverlayPermission = false,
            apps = appItems,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppBlocklistUiState(),
    )

    fun selectScheduleMode(mode: BlockScheduleMode) {
        preferredScheduleMode.value = mode
        val domainType = mode.toDomainType()
        viewModelScope.launch {
            latestPolicies.forEach { policy ->
                if (policy.scheduleType != domainType) {
                    appPolicyRepository.upsertPolicy(policy.copy(scheduleType = domainType))
                }
            }
        }
    }

    fun toggleApp(packageName: String) {
        val currentMode = uiState.value.scheduleMode.toDomainType()
        val matching = latestPolicies.filter { it.packageName == packageName }
        viewModelScope.launch {
            if (matching.isEmpty()) {
                appPolicyRepository.upsertPolicy(
                    AppPolicy(
                        packageName = packageName,
                        appLabel = packageName,
                        isBlocked = true,
                        scheduleType = currentMode,
                    )
                )
            } else {
                val targetBlocked = !matching.any { it.isBlocked }
                matching.forEach { policy ->
                    appPolicyRepository.upsertPolicy(policy.copy(isBlocked = targetBlocked))
                }
            }
        }
    }

    private fun BlockScheduleType.toUiMode(): BlockScheduleMode = when (this) {
        BlockScheduleType.FOCUS_ONLY -> BlockScheduleMode.FocusOnly
        BlockScheduleType.DAILY_WINDOW -> BlockScheduleMode.DailyWindow
    }

    private fun BlockScheduleMode.toDomainType(): BlockScheduleType = when (this) {
        BlockScheduleMode.FocusOnly -> BlockScheduleType.FOCUS_ONLY
        BlockScheduleMode.DailyWindow -> BlockScheduleType.DAILY_WINDOW
    }
}
