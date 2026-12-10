package uk.tsundokus.features.settings.presentation.reminders

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import uk.tsundokus.core.domain.preferences.ReminderCategory
import uk.tsundokus.core.domain.preferences.ReminderPreferences
import uk.tsundokus.core.domain.preferences.ReminderSettings
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private class StoredReminders : ReminderPreferences {
    val settings = MutableStateFlow(ReminderSettings())

    override fun settings(): Flow<ReminderSettings> = settings

    override suspend fun update(settings: ReminderSettings) {
        this.settings.value = settings
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class RemindersViewModelTest {
    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val reminders = StoredReminders()

    private fun viewModel() = RemindersViewModel(reminderPreferences = reminders)

    @Test
    fun `reminders start off`() =
        runTest {
            viewModel().state.test {
                assertFalse(expectMostRecentItem().reminders.enabled)
            }
        }

    @Test
    fun `switching on once permission is granted stores it`() =
        runTest {
            val sut = viewModel()
            sut.state.test {
                sut.onAction(RemindersAction.SetEnabled(true))

                assertTrue(expectMostRecentItem().reminders.enabled)
                assertTrue(reminders.settings.value.enabled)
            }
        }

    @Test
    fun `a refusal keeps them off and says notifications are blocked`() =
        runTest {
            val sut = viewModel()
            sut.state.test {
                sut.onAction(RemindersAction.NotificationsBlocked)

                val state = expectMostRecentItem()
                assertFalse(state.reminders.enabled)
                assertTrue(state.notificationsBlocked)
            }
        }

    @Test
    fun `granting permission later clears the blocked notice`() =
        runTest {
            val sut = viewModel()
            sut.state.test {
                sut.onAction(RemindersAction.NotificationsBlocked)
                sut.onAction(RemindersAction.SetEnabled(true))

                assertFalse(expectMostRecentItem().notificationsBlocked)
            }
        }

    @Test
    fun `each category and the time are kept`() =
        runTest {
            val sut = viewModel()
            sut.onAction(RemindersAction.SetEnabled(true))
            sut.onAction(RemindersAction.SetCategory(ReminderCategory.OVERDUE, on = false))
            sut.onAction(RemindersAction.SetCategory(ReminderCategory.OUT_THIS_MONTH, on = false))
            sut.onAction(RemindersAction.SetTime(hour = 18, minute = 45))

            assertEquals(
                ReminderSettings(
                    enabled = true,
                    overdue = false,
                    delayedDateReached = true,
                    newVolumes = true,
                    outThisMonth = false,
                    hour = 18,
                    minute = 45,
                ),
                reminders.settings.value,
            )
        }

    @Test
    fun `every category can be switched on its own`() =
        runTest {
            val sut = viewModel()
            ReminderCategory.entries.forEach { category ->
                sut.onAction(RemindersAction.SetCategory(category, on = false))

                ReminderCategory.entries.forEach { other ->
                    assertEquals(other != category, reminders.settings.value.isOn(other), "$category off")
                }

                sut.onAction(RemindersAction.SetCategory(category, on = true))
            }
        }

    @Test
    fun `switching off keeps the categories and time for next time`() =
        runTest {
            val sut = viewModel()
            sut.onAction(RemindersAction.SetEnabled(true))
            sut.onAction(RemindersAction.SetCategory(ReminderCategory.DELAYED_DATE_REACHED, on = false))
            sut.onAction(RemindersAction.SetTime(hour = 7, minute = 5))
            sut.onAction(RemindersAction.SetEnabled(false))

            assertEquals(
                ReminderSettings(enabled = false, delayedDateReached = false, hour = 7, minute = 5),
                reminders.settings.value,
            )

            sut.onAction(RemindersAction.SetEnabled(true))

            assertEquals(
                ReminderSettings(enabled = true, delayedDateReached = false, hour = 7, minute = 5),
                reminders.settings.value,
            )
        }
}
