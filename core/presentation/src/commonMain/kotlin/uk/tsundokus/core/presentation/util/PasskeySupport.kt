package uk.tsundokus.core.presentation.util

/**
 * Nothing passkey-related may be touched when this is false: the check keeps those classes from ever loading
 * below API 28, where the app still runs and signs in with a password.
 */
expect fun isPasskeySupported(): Boolean
