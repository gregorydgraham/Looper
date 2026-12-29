/*
 * Copyright 2023 Gregory Graham.
 *
 * Commercial licenses are available, please contact info@gregs.co.nz for details.
 * 
 * This work is licensed under the Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International License. 
 * To view a copy of this license, visit http://creativecommons.org/licenses/by-nc-sa/4.0/ 
 * or send a letter to Creative Commons, PO Box 1866, Mountain View, CA 94042, USA.
 * 
 * You are free to:
 *     Share - copy and redistribute the material in any medium or format
 *     Adapt - remix, transform, and build upon the material
 * 
 *     The licensor cannot revoke these freedoms as long as you follow the license terms.               
 *     Under the following terms:
 *                 
 *         Attribution - 
 *             You must give appropriate credit, provide a link to the license, and indicate if changes were made. 
 *             You may do so in any reasonable manner, but not in any way that suggests the licensor endorses you or your use.
 *         NonCommercial - 
 *             You may not use the material for commercial purposes.
 *         ShareAlike - 
 *             If you remix, transform, or build upon the material, 
 *             you must distribute your contributions under the same license as the original.
 *         No additional restrictions - 
 *             You may not apply legal terms or technological measures that legally restrict others from doing anything the 
 *             license permits.
 * 
 * Check the Creative Commons website for any details, legalese, and updates.
 */
package nz.co.gregs.looper;

import java.time.Duration;
import java.util.function.Consumer;

/**
 * An enum to indicate that a StopWatch has timed out.
 *
 * @author Gregory Graham
 */
public enum TimeOut {
  /**
   * The value the reflects a StopWatch that has exceeded it's timeout value.
   */
  TimedOut,
  /**
   * Before a StopWatch has timed out, or it has no time out set, it will report this value.
   */
  StillGood,
  /**
   * A potential option representing a StopWatch is in the timeout period but has not yet timed out.
   */
  WithinMargin,
  /**
   * A value for StopWatches that have exceeded the timeout by a ridiculous amount of time.
   */
  MassivelyOver,
  /**
   * If no time-based limit has been set this value should be used.
   */
  NotLimited;

  /**
   * Method that correctly implements {@link Thread#sleep(Duration)} with proper handling handling of
   * InterruptedException.
   *
   * @param sleepTime the duration to sleep for.
   */
  public static void of(Duration sleepTime) {
    of(sleepTime, null);
  }

  /**
   * Method that correctly implements {@link Thread#sleep(Duration)} with proper handling handling of
   * InterruptedException.
   *
   * <p>
   * You probably don't need this method.</p>
   *
   * @param sleepTime the duration to sleep for.
   * @param interruptedAction the action to perform after being interrupted, if any.
   */
  public static void of(Duration sleepTime, Consumer<InterruptedException> interruptedAction) {
    if (sleepTime == null || sleepTime.equals(Duration.ZERO) || sleepTime.isNegative()) {
      return;
    }
    try {
      Thread.sleep(sleepTime);
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
      if(interruptedAction!=null){
        interruptedAction.accept(ex);
      }
    }
  }

  /**
   * Sleeps the current thread for 10 milliseconds.
   */
  public static void shortTimeout() {
    TimeOut.of(Duration.ofMillis(10));
  }

  /**
   * Sleeps the current thread for 3 seconds.
   */
  public static void longTimeout() {
    TimeOut.of(Duration.ofSeconds(3));
  }

  /**
   * The recommended method for ascertaining if the status is "timedout".
   *
   * @return true if the time limit has been exceeded.
   */
  public boolean hasTimedOut() {
    return this.equals(TimedOut) || this.equals(MassivelyOver);
  }

  /**
   * The recommended method for ascertaining if the status is "still good".
   *
   * @return true if this TimeOut is not one of the timed out versions.
   */
  public boolean hasNotTimedOut() {
    return !hasTimedOut();
  }

}
