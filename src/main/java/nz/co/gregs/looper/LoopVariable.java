/*
 * Copyright 2021 Gregory Graham.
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
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Implements the variables need for a while/for loop combination with start and end times, counting of loop attempts
 * and successes, and more.
 *
 * @author Gregory Graham
 */
public class LoopVariable {

  /**
   * The dafault maximum attempts limit
   */
  public static final int DEFAULT_LIMIT = 1000;

  private boolean done = false;
  private int maxAttemptsAllowed = DEFAULT_LIMIT;
  private boolean limitMaxAttempts = true;
  private int tries = 0;
  private int index = 0;
  private boolean allTestsSuccessful = true;
  private boolean someTestSuccessful = false;
  private boolean allTestsFailed = true;
  private boolean someTestFailed = false;
  ArrayList<Boolean> testResults = new ArrayList<Boolean>(0);
  HashMap<Integer, Boolean> successfulTests = new HashMap<Integer, Boolean>(0);
  HashMap<Integer, Boolean> failedTests = new HashMap<Integer, Boolean>(0);
  private transient StopWatch stopWatch = StopWatch.unstarted();
  private boolean failed = false;
  private Exception lastException = null;
  private Exception firstException = null;

  private LoopVariable() {

  }

  /**
   * Creates a new, unused, LoopVariable.
   *
   * @return a default LoopVariable
   */
  public static LoopVariable get() {
    return new LoopVariable();
  }

  /**
   * Creates a duplicate of this LoopVariable.
   *
   * @return an identical LoopVariable
   */
  protected LoopVariable copy() {
    LoopVariable result = new LoopVariable();
    result.done = done;
    result.failed = failed;
    result.maxAttemptsAllowed = maxAttemptsAllowed;
    result.limitMaxAttempts = limitMaxAttempts;
    result.tries = tries;
    result.stopWatch = stopWatch.copy();
    result.index = index;
    result.allTestsSuccessful = allTestsSuccessful;
    result.someTestSuccessful = someTestSuccessful;
    result.allTestsFailed = allTestsFailed;
    result.someTestFailed = someTestFailed;
    result.testResults.addAll(testResults);
    result.firstException = this.firstException;
    result.lastException = lastException;

    return result;
  }

  /**
   * Creates a new LoopVariable with a limit of size attempts.
   *
   * @param size the expected number of loops
   * @return a new LoopVariable.
   */
  public static LoopVariable withMaxAttempts(int size) {
    LoopVariable newLoop = LoopVariable.get();
    newLoop.setMaxAttemptsAllowed(size);
    return newLoop;
  }

  /**
   * Creates a new LoopVariable without any protection against infinite loops.
   *
   * @return a new, unsafe, LoopVariable.
   */
  public static LoopVariable withInfiniteLoopsPermitted() {
    LoopVariable newLoop = LoopVariable.get();
    newLoop.setInfiniteLoopPermitted();
    return newLoop;
  }

  /**
   * Checks the whether the loop is still done (that is {@link #done()} has not been called) and if the loop has
   * exceeded the maximum attempts (if a max is defined).
   *
   * @return true if the loop is still done.
   */
  public boolean isNeeded() {
    boolean needed;
    if (limitMaxAttempts) {
      needed = !done && !failed && !tooManyAttempts() && !stopWatch.timedOut().hasTimedOut();
    } else {
      needed = !done && !failed && !stopWatch.timedOut().hasTimedOut();
    }
    return needed;
  }

  /**
   * Checks the whether the loop is still done (that is {@link #done()} has not been called) and if the loop has
   * exceeded the maximum attempts (if a max is defined).
   *
   * @return true if the loop is no longer done.
   */
  public boolean isNotNeeded() {
    return !isNeeded();
  }

  /**
   * Synonym for {@link #isNotNeeded() }.
   *
   * @return true if at least one attempt has been made.
   */
  public boolean hasHappened() {
    return attempts() > 0;
  }

  /**
   * Synonym for {@link #isNeeded() }.
   *
   * @return true if no attempts have been made.
   */
  public boolean hasNotHappened() {
    return attempts() == 0;
  }

  /**
   * Informs the LoopVariable that the loop has been successful and is no longer needed.
   * <p>
   * This method is used to indicate that a loop that takes multiple attempts to complete one task, has successfully
   * completed that task.</p>
   */
  public void done() {
    done(true);
  }

  /**
   * Decides whether the LoopVariable has been successful and is no longer needed.
   * <p>
   * This method is used to indicate that a loop, that takes multiple attempts to complete one task, has successfully
   * completed that task.</p>
   *
   * @param done the value to set done to, if the expression is TRUE then the loo is done and no longer done.
   */
  public void done(boolean done) {
    this.done = done;
  }

  /**
   * Indicates that an attempt has been started.
   *
   * <p>
   * This method is used to indicate that a loop that takes multiple attempts to complete one task, has started an
   * attempt to complete that task. Each cvall of {@link #attempt() } counts towards the
   * {@link #setMaxAttemptsAllowed(int) maximum attempts} if a maximum has been set.</p>
   *
   * @return true if the attempt should be continued, false if a limit has been exceeded
   */
  public boolean attempt() {
    stopWatch.start();
    final boolean needed = isNeeded(); // check if it's allowed
    if (needed) {
      tries++; // increment the counter as we will make an attempt
    } else {
      stopWatch.end();
    }
    return needed;
  }

  /**
   * The number of attempts recorded using {@link #attempt() }.
   *
   * @return the number of attempts started.
   */
  public int attempts() {
    return tries;
  }

  /**
   * The index of the loop.
   *
   * <p>
   * Intended for use with arrays so this is the same as attempts()-1 and will be zero(0) during the first loop.</p>
   *
   * <p>
   * Index is incremented at the end of the loop, whereas attempts is incremented at the beginning</p>
   *
   * @return the number of attempts started.
   */
  public int index() {
    return index;
  }

  /**
   * Sets the maximum attempts allowed for this loop variable.
   *
   * <p>
   * Maximum attempts will stop a correctly used LoopVariable after the maximum attempts by changing {@link #isNeeded()
   * } to false. Setting a maximum attempts limit automatically turns on infinite loop prevention.</p>
   *
   * <p>
   * Attempts are registered by calling {@link #attempt() } at the start of each loop.</p>
   *
   * @param maxAttemptsAllowed the number of attempts after which the loop will abort.
   * @return this object with the configuration changed
   */
  public LoopVariable setMaxAttemptsAllowed(int maxAttemptsAllowed) {
    if (maxAttemptsAllowed > 0) {
      limitMaxAttempts = true;
      this.maxAttemptsAllowed = maxAttemptsAllowed;
    } else {
      limitMaxAttempts = false;
    }
    return this;
  }

  /**
   * Removes the default limit from the LoopVariable.
   *
   * <p>
   * By default {@link #isNeeded() } will return false after 1000 attempts. Use this method to remove the limit and
   * permit infinite loops.</p>
   *
   * <p>
   * Alternatively you can set a higher, or lower, limit with {@link #setMaxAttemptsAllowed(int)
   * }.</p>
   *
   * @return this object with the configuration changed
   */
  public LoopVariable setInfiniteLoopPermitted() {
    return setInfiniteLoopPermitted(true);
  }

  /**
   * Removes or restores the infinite loop prevention LoopVariable.
   *
   * <p>
   * By default {@link #isNeeded() } will return false after 1000 attempts. Use this method to remove the limit and
   * permit infinite loops.</p>
   *
   * <p>
   * Alternatively you can set a higher, or lower, limit with {@link #setMaxAttemptsAllowed(int)
   * }.</p>
   *
   * @param removeInfiniteLoopProtection pass {@code true} if infinite loops are appropriate, or {@code false} if you
   * want to restore infinite loop prevention.
   * @return this object with the configuration changed
   */
  public LoopVariable setInfiniteLoopPermitted(boolean removeInfiniteLoopProtection) {
    limitMaxAttempts = !removeInfiniteLoopProtection;
    return this;
  }

  /**
   * Return true if the LoopVariable will not enforce the attempt limit.
   *
   * @return True if infinte loops are possible, false otherwise.
   */
  public boolean willPermitInfiniteLooping() {
    return !limitMaxAttempts;
  }

  /**
   * Returns the time recorded at the start of the loop
   *
   * @return the time that the loop was initiated
   */
  public Instant getStartTime() {
    return stopWatch.startTime();
  }

  /**
   * Returns the time the loop has taken.
   *
   * <p>
   * If the loop has ended, this is the duration of the loop. If called during the loop, it will report the partial
   * duration.</p>
   *
   * @return the time that the loop was finished
   */
  public Duration elapsedTime() {
    return stopWatch.duration();
  }

  /**
   * Resets all the loop variables to their default settings so the loop can be re-run.
   *
   * Max attempts is not reset.
   */
  public final void reset() {
    tries = 0;
    done = false;
    stopWatch.blank();
    index = 0;
    allTestsSuccessful = true;
    someTestSuccessful = false;
    allTestsFailed = true;
    someTestFailed = false;
    testResults.clear();
    successfulTests.clear();
    failedTests.clear();
    stopWatch = StopWatch.unstarted();
    failed = false;
    lastException = null;
    firstException = null;
  }

  /**
   * Returns TRUE if the loop will stop after a maximum number of attempts or a set amount of time.
   *
   * @return return true is the number of loop attempts is limited but index or time.
   */
  protected boolean isLimited() {
    return limitMaxAttempts || stopWatch.getTimeout() != null;
  }

  /**
   * the number of times the loop will be attempted
   *
   * <p>
   * Maybe zero (0) if the loop is set to allow infinite loops</p>
   *
   * @return the maximum number of loops
   */
  protected int maxAttemptsAllowed() {
    return maxAttemptsAllowed;
  }

  /**
   * Similar to {@link #attempts() }, this reports the number of loops that have been successfully completed.
   *
   * <p>
   * Attempts should be incremented at the start of a loop and index should be incremented at the end, so attempts and
   * index may not be the same.
   *
   * @return the number of successful loops
   */
  public int getIndex() {
    return index;
  }

  /**
   * increments the successful loop counter
   */
  protected void incrementIndex() {
    index++;
  }

  /**
   * Returns the end time of the loop
   *
   * @return and instant recorded at the end of the loop
   */
  public Instant getEndTime() {
    return stopWatch.endTime();
  }

  /**
   * record the tests results.
   * 
   * @param testSuccessful true or fast depending on the test result.
   */
  protected void addTestResult(boolean testSuccessful) {
    allTestsSuccessful &= testSuccessful;
    someTestSuccessful |= testSuccessful;
    allTestsFailed &= !testSuccessful;
    someTestFailed |= !testSuccessful;
    testResults.add(this.index, testSuccessful);
    if (testSuccessful) {
      successfulTests.put(this.index, testSuccessful);
    } else {
      failedTests.put(this.index, testSuccessful);
    }
  }

  /**
   * Reports whether every Test check reported success/{@code true}.
   *
   * @return true if ALL Test checks reported success/{@code true}, otherwise false.
   */
  public boolean isAllTestsSuccessful() {
    return allTestsSuccessful;
  }

  /**
   * Reports whether at least one Test check reported success/{@code true}.
   *
   * @return true if SOME Test checks reported success/{@code true}, otherwise false.
   */
  public boolean isSomeTestsSuccessful() {
    return someTestSuccessful;
  }

  /**
   * Reports whether every Test check reported failure/{@code false}.
   *
   * @return true if ALL Test checks reported failure/{@code false}, otherwise false.
   */
  public boolean isAllTestsFailed() {
    return allTestsFailed;
  }

  /**
   * Reports whether SOME Test check reported failure/{@code false}.
   *
   * @return true if SOME Test checks reported failure/{@code false}, otherwise false.
   */
  public boolean isSomeTestsFailed() {
    return someTestFailed;
  }

  /**
   * Stops the LoopVariables timer, if it is running of course.
   */
  public void stopTimer() {
    stopWatch.end();
  }

  private boolean tooManyAttempts() {
    if (limitMaxAttempts) {
      return attempts() >= maxAttemptsAllowed;
    } else {
      return false;
    }
  }

  /**
   * When a Test check has failed, call this method to set the LoopVariable's failure flag.
   */
  public void failed() {
    this.failed = true;
  }

  /**
   * This method sets the LoopVariable's time-based limit using a Duration.
   *
   * <p>
   * Please note all times are approximate and there is nothing to be done about that.</p>
   *
   * @param limit the Duration after which this Looper will stop as soon as possible.
   */
  public void setTimeout(Duration limit) {
    stopWatch.setTimeout(limit);
  }

  /**
   * This method sets the LoopVariable's time-based limit using a Instant.
   *
   * <p>
   * Please note all times are approximate and there is nothing to be done about that.</p>
   *
   * @param limit the Instant after which this Looper will stop as soon as possible.
   */
  public void setTimeout(Instant limit) {
    stopWatch.setTimeout(limit);
  }

  /**
   * Returns the StopWatch used internally in this LoopVariable.
   *
   * @return the StopWatch of this LoopVariable.
   */
  public StopWatch getStopWatch() {
    return stopWatch;
  }

  /**
   * Returns whether the LoopVariable's failed flag has been set.
   *
   * @return true if the failed flag has been set.
   */
  public boolean hasFailed() {
    return failed;
  }

  /**
   * Returns true if a Test result has reported success.
   *
   * @return true if a successful test has been indicated using {@link #addTestResult(boolean) }
   */
  public boolean hasSucceeded() {
    return someTestSuccessful;
  }

  /**
   * A convenient way to indicate that the loop has failed because of an exception.
   *
   * @param ex the exception that indicates failure.
   */
  public void failedWithException(Exception ex) {
    logException(ex);
    addTestResult(false);
    failed();
  }

  /**
   * If it is necessary to report an exception during a loop, use this method.
   *
   * <p>
   * Use {@link #failedWithException(java.lang.Exception) } if the loop has failed because of the exception.</p>
   *
   * @param ex the exception that needs to be reported.
   */
  public synchronized void logException(Exception ex) {
    lastException = ex;
    if (firstException == null) {
      firstException = ex;
    }
  }

  /**
   * Returns the last excption to be logged, if any.
   *
   * @return the last exception from the exception log.
   */
  public Exception getLastException() {
    return lastException;
  }

  /**
   * Returns the first exception found in the log.
   *
   * @return the first exception logged.
   */
  public Exception getFirstException() {
    return firstException;
  }
}
