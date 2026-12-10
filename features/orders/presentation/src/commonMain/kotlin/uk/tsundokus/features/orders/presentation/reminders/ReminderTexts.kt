package uk.tsundokus.features.orders.presentation.reminders

import org.jetbrains.compose.resources.getString
import org.koin.core.annotation.Single
import tsundokuapp.features.orders.presentation.generated.resources.Res
import tsundokuapp.features.orders.presentation.generated.resources.reminder_announced_body
import tsundokuapp.features.orders.presentation.generated.resources.reminder_announced_body_out
import tsundokuapp.features.orders.presentation.generated.resources.reminder_announced_title
import tsundokuapp.features.orders.presentation.generated.resources.reminder_delayed_body
import tsundokuapp.features.orders.presentation.generated.resources.reminder_delayed_title
import tsundokuapp.features.orders.presentation.generated.resources.reminder_out_body
import tsundokuapp.features.orders.presentation.generated.resources.reminder_out_title
import tsundokuapp.features.orders.presentation.generated.resources.reminder_overdue_body
import tsundokuapp.features.orders.presentation.generated.resources.reminder_overdue_body_estimated
import tsundokuapp.features.orders.presentation.generated.resources.reminder_overdue_title
import uk.tsundokus.core.domain.preferences.ReminderCategory
import uk.tsundokus.features.orders.presentation.components.fmtDate
import uk.tsundokus.features.orders.presentation.components.fmtMonth
import uk.tsundokus.features.orders.presentation.navigation.orderDeepLink
import uk.tsundokus.features.orders.presentation.navigation.seriesDeepLink

fun interface ReminderTexts {
    suspend fun reminderFor(planned: PlannedReminder): Reminder
}

@Single(binds = [ReminderTexts::class])
class ResourceReminderTexts : ReminderTexts {
    override suspend fun reminderFor(planned: PlannedReminder): Reminder =
        Reminder(
            id = planned.id,
            category = planned.kind,
            date = planned.date,
            title =
                when (planned.kind) {
                    ReminderCategory.OVERDUE -> {
                        getString(Res.string.reminder_overdue_title, planned.orderLabel)
                    }

                    ReminderCategory.DELAYED_DATE_REACHED -> {
                        getString(Res.string.reminder_delayed_title, planned.orderLabel)
                    }

                    ReminderCategory.NEW_VOLUME_ANNOUNCED -> {
                        getString(Res.string.reminder_announced_title, planned.orderLabel, planned.volumeNumber)
                    }

                    ReminderCategory.OUT_THIS_MONTH -> {
                        getString(Res.string.reminder_out_title, planned.orderLabel, planned.volumeNumber)
                    }
                },
            body =
                when (planned.kind) {
                    ReminderCategory.OVERDUE -> {
                        getString(
                            if (planned.isEstimate) {
                                Res.string.reminder_overdue_body_estimated
                            } else {
                                Res.string.reminder_overdue_body
                            },
                            fmtDate(planned.expectedDate),
                        )
                    }

                    ReminderCategory.DELAYED_DATE_REACHED -> {
                        getString(Res.string.reminder_delayed_body)
                    }

                    ReminderCategory.NEW_VOLUME_ANNOUNCED -> {
                        fmtMonth(planned.releaseMonth)?.let { getString(Res.string.reminder_announced_body, it) }
                            ?: getString(Res.string.reminder_announced_body_out)
                    }

                    ReminderCategory.OUT_THIS_MONTH -> {
                        getString(Res.string.reminder_out_body)
                    }
                },
            deepLink =
                when (planned.kind) {
                    ReminderCategory.NEW_VOLUME_ANNOUNCED, ReminderCategory.OUT_THIS_MONTH -> {
                        seriesDeepLink(
                            planned.seriesKey,
                        )
                    }

                    else -> {
                        orderDeepLink(planned.orderId)
                    }
                },
        )
}
