package com.codexdroid.officetoffice.utils

object OnClickEvents {
    /** Click events when user clicks on any UI element */
    const val EVENT_INSTRUCTION_DIALOG_OPEN = "INSTRUCTION_DIALOG_OPEN"
    const val EVENT_CLEAR_CHECK_IN_OUT_TIME = "CLEAR_CHECK_IN_CHECK_OUT_TIME"
    const val EVENT_CHECK_IN = "CHECK_IN"
    const val EVENT_CHECK_OUT = "CHECK_OUT"
    const val EVENT_TASK_DIALOG_OPEN = "TASK_DIALOG_OPEN"
    const val EVENT_TASK_ADDED = "TASK_ADDED"
    const val EVENT_TASK_UPDATED = "TASK_UPDATED"
    const val EVENT_TASK_EDITING = "TASK_EDITING"
    const val EVENT_TASK_DELETED = "TASK_DELETED"
    const val EVENT_TASK_COMPLETED = "TASK_COMPLETED"
    const val EVENT_TASK_RENEWED = "TASK_RENEWED"

    // Reminders / Notifications DataLake events
    const val EVENT_REMINDER_SCREEN_OPEN = "REMINDER_SCREEN_OPEN"
    const val EVENT_REMINDER_CREATED = "REMINDER_CREATED"
    const val EVENT_REMINDER_PERIODIC_CREATED = "REMINDER_PERIODIC_CREATED"
    const val EVENT_REMINDER_CANCELLED = "REMINDER_CANCELLED"

    // Voice, Menu, Username, and Office Items events
    const val EVENT_VOICE_TO_TEXT_USED = "VOICE_TO_TEXT_USED"
    const val EVENT_BOTTOM_MENU_OPEN = "BOTTOM_MENU_OPEN"
    const val EVENT_USERNAME_SAVED = "USERNAME_SAVED"
    const val EVENT_OFFICE_ITEM_ADDED = "OFFICE_ITEM_ADDED"
    const val EVENT_OFFICE_ITEM_PACKED = "OFFICE_ITEM_PACKED"
    const val EVENT_OFFICE_ITEM_DELETED = "OFFICE_ITEM_DELETED"
}