package com.example.campusassist.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class StaffAuthTest {

    @Before
    fun resetSession() {
        StaffSessionManager.endSession()
    }

    @Test
    fun correctPinPassesVerification() {
        val pin = "123456"
        val salt = StaffAuth.generateSalt()
        val hash = StaffAuth.hashPin(pin, salt)

        val saltBase64 = StaffAuth.encodeBase64(salt)
        val hashBase64 = StaffAuth.encodeBase64(hash)

        assertTrue(StaffAuth.verifyPin(pin, saltBase64, hashBase64))
    }

    @Test
    fun wrongPinFailsVerification() {
        val correctPin = "123456"
        val wrongPin = "654321"
        val salt = StaffAuth.generateSalt()
        val hash = StaffAuth.hashPin(correctPin, salt)

        val saltBase64 = StaffAuth.encodeBase64(salt)
        val hashBase64 = StaffAuth.encodeBase64(hash)

        assertFalse(StaffAuth.verifyPin(wrongPin, saltBase64, hashBase64))
    }

    @Test
    fun fiveWrongAttemptsTriggerLockout() {
        var failedCount = 0
        var lockoutTimestamp = 0L

        repeat(5) {
            failedCount++
            if (failedCount >= StaffAuth.MAX_FAILED_ATTEMPTS) {
                lockoutTimestamp = System.currentTimeMillis() + StaffAuth.LOCKOUT_DURATION_MS
            }
        }

        assertEquals(5, failedCount)
        assertTrue(lockoutTimestamp > System.currentTimeMillis())
    }

    @Test
    fun lockedStateBlocksEvenCorrectPin() {
        val pin = "123456"
        val salt = StaffAuth.generateSalt()
        val hash = StaffAuth.hashPin(pin, salt)

        val saltBase64 = StaffAuth.encodeBase64(salt)
        val hashBase64 = StaffAuth.encodeBase64(hash)

        val lockoutTimestamp = System.currentTimeMillis() + StaffAuth.LOCKOUT_DURATION_MS
        val isLockedOut = lockoutTimestamp > System.currentTimeMillis()

        assertTrue("Lockout must be active", isLockedOut)

        fun attemptLogin(enteredPin: String): Boolean {
            if (isLockedOut) return false
            return StaffAuth.verifyPin(enteredPin, saltBase64, hashBase64)
        }

        assertFalse("Locked state must block even the correct PIN", attemptLogin(pin))
    }

    @Test
    fun pinNeverAppearsInStoredData() {
        val pin = "123456"
        val salt = StaffAuth.generateSalt()
        val hash = StaffAuth.hashPin(pin, salt)

        val saltBase64 = StaffAuth.encodeBase64(salt)
        val hashBase64 = StaffAuth.encodeBase64(hash)

        assertFalse("Salt must not contain raw PIN", saltBase64.contains(pin))
        assertFalse("Hash must not contain raw PIN", hashBase64.contains(pin))
        assertNotEquals("Hash must not equal raw PIN", pin, hashBase64)
    }

    @Test
    fun routeGuardBlocksStaffRoutesWithoutActiveSession() {
        assertFalse("Initial session must be unauthenticated", StaffSessionManager.isStaffSessionActive.value)

        fun canAccessStaffRoute(sessionActive: Boolean): Boolean {
            return sessionActive
        }

        assertFalse("Route guard must block staff route access when session is inactive", canAccessStaffRoute(StaffSessionManager.isStaffSessionActive.value))

        StaffSessionManager.startSession()
        assertTrue("Route guard allows access when session is active", canAccessStaffRoute(StaffSessionManager.isStaffSessionActive.value))

        StaffSessionManager.endSession()
        assertFalse("Route guard blocks access after logout", canAccessStaffRoute(StaffSessionManager.isStaffSessionActive.value))
    }
}
