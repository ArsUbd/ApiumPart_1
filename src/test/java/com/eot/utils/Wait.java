// java
package com.eot.utils;

/**
 * Utility class that provides a simple blocking wait method for tests.
 *
 * <p>This class contains a single static helper:
 * - waitFor(int durationInSec): sleeps the current thread for the specified number of seconds.
 *
 * Example usage:
 *   Wait.waitFor(2); // pause execution for 2 seconds
 *
 * Notes:
 * - The method uses Thread.sleep(...) which accepts milliseconds. This helper converts seconds to milliseconds.
 * - InterruptedException is caught and logged; the interrupt status is restored to allow callers to react if needed.
 * - Passing a non-positive value results in no sleep (method returns immediately). This avoids negative sleep durations.
 */
public class Wait {

    /**
     * Pause execution for the specified number of seconds.
     *
     * Steps performed (detailed):
     * 1. Validate the requested duration (\`durationInSec\`).
     *    - If duration is less than or equal to 0, the method returns immediately (no sleep).
     *      Example: Wait.waitFor(0) -> returns immediately.
     * 2. Print a short informational message to stdout with the requested duration.
     *    - Useful in simple test logs to indicate intentional delays.
     * 3. Convert seconds to milliseconds for Thread.sleep(...) by multiplying by 1000.
     *    - Be mindful of potential overflow for very large values; this helper assumes reasonable test timeouts.
     * 4. Call Thread.sleep(...) to block the current thread.
     * 5. If the thread is interrupted while sleeping, catch InterruptedException:
     *    - Print the stack trace for debugging.
     *    - Restore the thread's interrupted status by calling Thread.currentThread().interrupt()
     *      so higher-level code can detect the interruption if necessary.
     *
     * Example:
     *   // Pause test execution for 5 seconds
     *   Wait.waitFor(5);
     *
     * @param durationInSec number of seconds to sleep (non-positive -> no-op)
     */
    public static void waitFor(int durationInSec) {
        // Defensive: do nothing for non-positive durations to avoid negative sleep behavior.
        if (durationInSec <= 0) {
            // Example: calling Wait.waitFor(0) returns immediately (no sleep).
            System.out.println(String.format("No sleep requested (durationInSec=%d). Returning immediately.", durationInSec));
            return;
        }

        try {
            // Log the intended sleep duration to make test logs clearer.
            System.out.println(String.format("Sleep for %d sec", durationInSec));

            // Thread.sleep expects milliseconds. Multiply seconds by 1000.
            // Note: for very large values this multiplication could overflow an int,
            // but for typical test durations (seconds) this is not a concern.
            Thread.sleep((long) durationInSec * 1000L);

        } catch (InterruptedException e) {
            // InterruptedException indicates the current thread was interrupted while sleeping.
            // Print stack trace for visibility in logs.
            e.printStackTrace();

            // Restore the interrupted status so callers higher up the call stack can observe it.
            // This is a best-practice when catching InterruptedException if you don't rethrow.
            Thread.currentThread().interrupt();
        }
    }
}
