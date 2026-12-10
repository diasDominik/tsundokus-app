package uk.tsundokus.core.presentation.notifications

import org.jetbrains.compose.resources.StringResource
import tsundokuapp.core.presentation.generated.resources.Res
import tsundokuapp.core.presentation.generated.resources.reminder_category_delayed
import tsundokuapp.core.presentation.generated.resources.reminder_category_delayed_caption
import tsundokuapp.core.presentation.generated.resources.reminder_category_new_volume
import tsundokuapp.core.presentation.generated.resources.reminder_category_new_volume_caption
import tsundokuapp.core.presentation.generated.resources.reminder_category_out_this_month
import tsundokuapp.core.presentation.generated.resources.reminder_category_out_this_month_caption
import tsundokuapp.core.presentation.generated.resources.reminder_category_overdue
import tsundokuapp.core.presentation.generated.resources.reminder_category_overdue_caption
import uk.tsundokus.core.domain.preferences.ReminderCategory

// Here rather than in settings: the Android notification channels are named with the same words.
val ReminderCategory.titleRes: StringResource
    get() =
        when (this) {
            ReminderCategory.OVERDUE -> Res.string.reminder_category_overdue
            ReminderCategory.DELAYED_DATE_REACHED -> Res.string.reminder_category_delayed
            ReminderCategory.NEW_VOLUME_ANNOUNCED -> Res.string.reminder_category_new_volume
            ReminderCategory.OUT_THIS_MONTH -> Res.string.reminder_category_out_this_month
        }

val ReminderCategory.captionRes: StringResource
    get() =
        when (this) {
            ReminderCategory.OVERDUE -> Res.string.reminder_category_overdue_caption
            ReminderCategory.DELAYED_DATE_REACHED -> Res.string.reminder_category_delayed_caption
            ReminderCategory.NEW_VOLUME_ANNOUNCED -> Res.string.reminder_category_new_volume_caption
            ReminderCategory.OUT_THIS_MONTH -> Res.string.reminder_category_out_this_month_caption
        }
