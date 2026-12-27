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
import java.util.function.Function;
import java.util.function.Consumer;

/**
 * Implements a while/for loop combination with added timeout options and post-success and post-failure actions.
 *
 * <p>
 * Looper attempts to use functional interfaces to implement an improved looping system.</p>
 *
 * <p>
 * Kind of works but the exception handling is ... annoying.</p>
 *
 * @author Gregory Graham
 */
public class Looper {

  private final LoopVariable currentState = new LoopVariable();

  private Action action = doNothing();
  private Test test = returnFalse();
  private Boolean stopOnSuccess = true;
  private Boolean stopOnFailure = false;
  private Action allTestsSuccessfulAction;
  private Action someTestsSuccessfulAction;
  private Action allTestsFailedAction;
  private Action someTestsFailedAction;
  private Action successfulTestAction = doNothing();
  private Action failedTestAction = doNothing();
  private Duration pauseBetweenLoopDuration = Duration.ZERO;

  private Looper() {
  }

  private static Looper get() {
    return new Looper();
  }

  /**
   * Creates a new Looper that will loop forever until the Test succeeds.
   *
   * <p>
   * This is like a continuous polling loop with a time limit with a test and break statement. A great way to check if
   * the connection is finally live.</p>
   *
   * <p>
   * If you are making a polling loop, it's recommended that you set
   * {@link #withPauseBetweenLoopsOf(java.time.Duration)} to avoid saturating the CPU and disrupting other threads.</p>
   *
   * <p>
   * Use {@link #withTest(nz.co.gregs.looper.Looper.Test) } to set the Test and when it succeeds the loop will
   * immediately terminate.</p>
   *
   * @return an infinite loop.
   */
  public static Looper loopUntilSuccess() {
    Looper newLoop
            = Looper.get()
                    .withStopOnSuccess(true)
                    .withStopOnFailure(false)
                    .withInfiniteLoopsPermitted();
    return newLoop;
  }

  /**
   * Creates a new Looper that will loop for a specific number of times.
   *
   * <p>
   * This is essentially a for loop and works well with Looper.loopUntilLiimit(myArray.length).</p>
   *
   * @param limit the maximum number of loops
   * @return a for 1...n loop.
   */
  public static Looper loopUntilLimit(int limit) {
    Looper newLoop
            = Looper.get()
                    .withStopOnSuccess(false)
                    .withStopOnFailure(false)
                    .withMaxAttemptsAllowed(limit);
    return newLoop;
  }

  /**
   * Creates a new Looper that will loop for 1000 times or stop as soon as it succeeds.
   *
   * <p>
   * This is like a for 1..1000 loop with a test and break statement.</p>
   *
   * <p>
   * Use {@link #withTest(nz.co.gregs.looper.Looper.Test) } to set the Test and when it succeeds the loop will
   * immediately terminate.</p>
   *
   * @return a for 1...1000 loop with a break when a test succeeds.
   */
  public static Looper loopUntilSuccessOrLimit() {
    Looper result = loopUntilSuccess()
            .withMaxAttemptsAllowed(1000);
    return result;
  }

  /**
   * Creates a new Looper that will loop for a specific number of times or stop as soon as it succeeds.
   *
   * <p>
   * This is like a for 1..n loop with a test and break statement.</p>
   *
   * <p>
   * Use {@link #withTest(nz.co.gregs.looper.Looper.Test) } to set the Test and when it succeeds the loop will
   * immediately terminate.</p>
   *
   * @param limit the n of the for 1..n loop
   * @return a for 1...n loop with a break when a test succeeds.
   */
  public static Looper loopUntilSuccessOrLimit(int limit) {
    Looper result = loopUntilSuccess()
            .withMaxAttemptsAllowed(limit);
    return result;
  }

  /**
   * Creates a new Looper that will loop for a specific amount of time or stop as soon as it succeeds.
   *
   * <p>
   * This is like a continuous polling loop with a time limit with a test and break statement. A great way to check if
   * the connection is finally live.</p>
   *
   * <p>
   * If you are making a polling loop, it's recommended that you set
   * {@link #withPauseBetweenLoopsOf(java.time.Duration)} to avoid saturating the CPU and disrupting other threads.</p>
   *
   * <p>
   * Use {@link #withTest(nz.co.gregs.looper.Looper.Test) } to set the Test and when it succeeds the loop will
   * immediately terminate.</p>
   *
   * @param limit the duration to try for
   * @return a for x minutes loop with a break when a test succeeds.
   */
  public static Looper loopUntilSuccessOrLimit(Duration limit) {
    Looper result = loopUntilSuccess()
            .withInfiniteLoopsPermitted()
            .withTimeout(limit);
    return result;
  }

  /**
   * Creates a new Looper that will loop for a specific amount of time or stop as soon as it succeeds.
   *
   * <p>
   * This is like a continuous polling loop with a time limit with a test and break statement. A great way to check if
   * the connection is finally live.</p>
   *
   * <p>
   * If you are making a polling loop, it's recommended that you set
   * {@link #withPauseBetweenLoopsOf(java.time.Duration)} to avoid saturating the CPU and disrupting other threads.</p>
   *
   * <p>
   * Use {@link #withTest(nz.co.gregs.looper.Looper.Test) } to set the Test and when it succeeds the loop will
   * immediately terminate.</p>
   *
   * @param limit the time to give up
   * @return a for x minutes loop with a break when a test succeeds.
   */
  public static Looper loopUntilSuccessOrLimit(Instant limit) {
    Looper result = loopUntilSuccess()
            .withInfiniteLoopsPermitted()
            .withTimeout(limit);
    return result;
  }

  /**
   * Creates a new Looper that will loop forever until the Test FAILS.
   *
   * <p>
   * This is like a continuous polling loop with a time limit with a test and break statement. A great way to check if
   * the connection has died.</p>
   *
   * <p>
   * If you are making a polling loop, it's recommended that you set
   * {@link #withPauseBetweenLoopsOf(java.time.Duration)} to avoid saturating the CPU and disrupting other threads.</p>
   *
   * <p>
   * Use {@link #withTest(nz.co.gregs.looper.Looper.Test) } to set the Test and when it succeeds the loop will
   * immediately terminate.</p>
   *
   * @return an infinite loop.
   */
  public static Looper loopUntilFailure() {
    Looper newLoop
            = Looper.get()
                    .withStopOnSuccess(false)
                    .withStopOnFailure(true)
                    .withInfiniteLoopsPermitted();
    return newLoop;
  }

  /**
   * Creates a new Looper that will loop forever until the Test FAILS.
   *
   * <p>
   * This is like a continuous polling loop with a time limit with a test and break statement. A great way to check if
   * the connection has died.</p>
   *
   * <p>
   * If you are making a polling loop, it's recommended that you set
   * {@link #withPauseBetweenLoopsOf(java.time.Duration)} to avoid saturating the CPU and disrupting other threads.</p>
   *
   * <p>
   * Use {@link #withTest(nz.co.gregs.looper.Looper.Test) } to set the Test and when it succeeds the loop will
   * immediately terminate.</p>
   *
   * @param limit the maximum number of loops
   * @return an loop intrinsically limited a maximum number of loops that immediately stops if the Test fails.
   */
  public static Looper loopUntilFailureOrLimit(int limit) {
    Looper result = loopUntilFailure()
            .withMaxAttemptsAllowed(limit);
    return result;
  }

  /**
   * Creates a new Looper that will loop forever until the Test FAILS.
   *
   * <p>
   * This is like a continuous polling loop with a time limit with a test and break statement. A great way to check if
   * the connection has died.</p>
   *
   * <p>
   * If you are making a polling loop, it's recommended that you set
   * {@link #withPauseBetweenLoopsOf(java.time.Duration)} to avoid saturating the CPU and disrupting other threads.</p>
   *
   * <p>
   * Use {@link #withTest(nz.co.gregs.looper.Looper.Test) } to set the Test and when it succeeds the loop will
   * immediately terminate.</p>
   *
   * @return an loop intrinsically limited to 1000 loops that immediately stops if the Test fails.
   */
  public static Looper loopUntilFailureOrLimit() {
    Looper result = loopUntilFailure()
            .withMaxAttemptsAllowed(1000);
    return result;
  }

  /**
   * The default Action that does nothing.
   *
   * @return an actionless Action
   */
  private static Action doNothing() {
    return (index) -> {
    };
  }

  /**
   * The default test which always fails.
   *
   * @return a failing Test.
   */
  private static Test returnFalse() {
    return (d) -> {
      return false;
    };
  }

  /**
   * Set the Looper back to it's starting state ready for re-use.
   */
  public void reset() {
    currentState.reset();
  }

  /**
   * The number of loops attempted.
   *
   * <p>
   * This may be different from the number of loops successfully completed, use {@link #getIndex()
   * } to for that.</p>
   *
   * <p>
   * Attempts is a zero-based index of the processing but is incremented BEFORE the loop starts so is 1 during the loop
   * and equal to the limit during the last loop.</p>
   *
   * <p>
   * {@link LoopVariable} also uses "index" which is incremented AFTER the loop is completed, maintaining the for(0..n)
   * experience. Both index and attempts should equal the limit after all loops have completed.</p>
   *
   * @return the number of attempts started.
   */
  public int attempts() {
    return currentState.attempts();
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
    return currentState.elapsedTime();
  }

  /**
   * Sets the maximum attempts allowed for this loop variable.
   *
   * <p>
   * Maximum attempts will stop looping after trying this many times</p>
   *
   * @param maxAttemptsAllowed the number of attempts after which the loop will abort.
   * @return this object with the configuration changed
   */
  public Looper withMaxAttemptsAllowed(int maxAttemptsAllowed) {
    currentState.setMaxAttemptsAllowed(maxAttemptsAllowed);
    return this;
  }

  /**
   * If the loop is a implementing continuous polling, use this duration to prevent excessively tight looping.
   *
   * <p>
   * Continuously checking for success is a valid use of Looper but if the loop is continuously checking for an external
   * response, it can hog the CPU and prevent other parts of the application working.</p>
   *
   * <p>
   * to prevent this, set the pause between loops to something reasonable like 50 milliseconds, 1 second, or 5 minutes
   * depending on your needs.</p>
   *
   * <p>
   * Pausing uses the appropriate thread sleeping and is recommended over unrestrained polling. Pause time is
   * approximate and there is nothing that can be done about that.</p>
   *
   * @param duration the time gap between loops.
   * @return this Looper
   */
  public Looper withPauseBetweenLoopsOf(Duration duration) {
    this.pauseBetweenLoopDuration = duration.abs();
    return this;
  }

  /**
   * Removes the default limit from the loop.
   *
   * <p>
   * By default the loop will terminate after 1000 attempts. Use this method to remove the limit and permit infinite
   * loops.</p>
   *
   * <p>
   * Alternatively you can set a different limit with {@link #withMaxAttemptsAllowed(int)
   * } or set a time based limit with {@link #withTimeout(java.time.Duration)} or
   * {@link #withTimeout(java.time.Instant)}.</p>
   *
   * @deprecated use {@link #withInfiniteLoopsPermitted() } instead.
   * @return this object with the configuration changed
   */
  @Deprecated
  public Looper withInfiniteLoopPermitted() {
    currentState.setInfiniteLoopPermitted();
    return this;
  }

  /**
   * Removes the default limit from the LoopVariable.
   *
   * <p>
   * By default the loop will terminate after 1000 attempts. Use this method to remove the limit and permit infinite
   * loops.</p>
   *
   * <p>
   * Alternatively you can set a different limit with {@link #withMaxAttemptsAllowed(int)
   * } or set a time based limit with {@link #withTimeout(java.time.Duration)} or
   * {@link #withTimeout(java.time.Instant)}.</p>
   *
   * @return this object with the configuration changed
   */
  public Looper withInfiniteLoopsPermitted() {
    currentState.setInfiniteLoopPermitted();
    return this;
  }

  /**
   * Performs action until test returns true.
   *
   * <p>
   * This is a re-implementation of the while loop mechanism. Probably not as good as the actual while loop but it was
   * fun to do.</p>
   *
   * <pre>{@literal
   * Looper looper = new Looper().withMaxAttemptsAllowed(10);
   * looper.loop( () -> { /* do your processing here * / });
   * }</pre>
   *
   * @param action the action to perform with a loop
   */
  public void loop(Action action) {
    loop(action, returnFalse());
  }

  /**
   * Performs action until test returns true.
   *
   * <p>
   * This is a re-implementation of the while loop mechanism. Probably not as good as the actual while loop but it was
   * fun to do.</p>
   *
   * <pre>
   * Looper looper = new Looper();
   * looper.loop(
   * (index) -&gt; {
   *     // do your processing here
   *   },
   *   (index) -&gt; {
   *     // Check for termination conditions here
   *     return trueIfTaskCompletedOtherwiseFalse();
   *   }
   * );
   * </pre>
   *
   * @param action the action to perform with a loop
   * @param test the test to check, if TRUE the loop will be terminated, if FALSE the loop will continue
   */
  public void loop(Action action, Test test) {
    loop(action, test, doNothing(), doNothing());
  }

  /**
   * Performs action until test returns true.
   *
   * <p>
   * This is a re-implementation of the while loop mechanism. Probably not as good as the actual while loop but it was
   * fun to do.</p>
   *
   * <pre>
   * Looper looper = new Looper();
   * looper.loop(
   *   (index) -&gt; {
   *     // do your processing here
   *   },
   *   (index) -&gt; {
   *     // Check for termination conditions here
   *     return trueIfTaskCompletedOtherwiseFalse();
   *   },
   *   (index) -&gt; {
   *     // perform any post loop operations here
   *     System.out.println("Completed loop after "+attempts()+" attempts");
   *   }
   * );
   * </pre>
   *
   * @param action the action to perform with a loop
   * @param test the test to check, if TRUE the loop will be terminated, if FALSE the loop will continue
   * @param completion the action to perform immediately after the loop
   */
  public void loop(Action action, Test test, Action completion) {
    loop(action, test, completion, completion);
  }

  /**
   * Performs action until test returns true.
   *
   * <p>
   * This is a re-implementation of the while loop mechanism. Probably not as good as the actual while loop but it was
   * fun to do.</p>
   *
   * <p>
   * This method is particularly good for re-attempting operations that failed but may have been affected by transient
   * issues (network packet loss, broken database, etc).</p>
   *
   * <pre>
   * Looper looper = new Looper();
   * looper.loop(
   * (index) -&gt; {
   *					// do your processing here
   *				},
   *				(index) -&gt; {
   *					// Check for termination conditions here
   *					return trueIfTaskCompletedOtherwiseFalse();
   *				},
   *				(index) -&gt; {
   *					// perform any post successful loop operations here
   *					System.out.println("Completed loop successfully after "+attempts()+" attempts");
   *				}
   *				(index) -&gt; {
   *					// perform any post failed loop operations here
   *					System.out.println("Completed loop without success after "+attempts()+" attempts");
   *				}
   *		);
   * </pre>
   *
   * @param action the action to perform with a loop
   * @param test the test to check, if TRUE the loop will be terminated, if FALSE the loop will continue
   * @param successfulCompletion the action to perform immediately after the loop if the test is true after completion
   * @param unsuccessfulCompletion the action to perform immediately after the loop if the test fails after completion
   */
  public void loop(Action action, Test test, Action successfulCompletion, Action unsuccessfulCompletion) {
    this.withAction(action)
            .withTest(test)
            .withSomeTestsSuccessfulAction(successfulCompletion)
            .withAllTestsFailedAction(unsuccessfulCompletion)
            .loop();
  }

  /**
   * having set all the conditions, actually do the loop.
   */
  public void loop() {
    while (currentState.attempt()) {
      final LoopVariable currentLoop = currentState.copy();
      action.accept(currentLoop);
      currentState.addTestResult(test.apply(currentLoop));
      if (currentLoop.getLastException() != null) {
        currentState.logException(currentLoop.getLastException());
        currentState.addTestResult(false);
      }
      currentState.addTestResult(currentLoop.hasSucceeded());
      if (currentState.hasSucceeded()) {
        if (stopOnSuccess) {
          currentState.done();
        }
        if (successfulTestAction != null) {
          successfulTestAction.accept(currentState.copy());
        }
      } else {
        if (stopOnFailure) {
          currentState.failed();
        }
        if (failedTestAction != null) {
          failedTestAction.accept(currentState.copy());
        }
      }
      incrementIndex();
      pauseBetweenLoops();
    }
    currentState.stopTimer();
    if (currentState.isAllTestsSuccessful() && (allTestsSuccessfulAction != null)) {
      allTestsSuccessfulAction.accept(currentState.copy());
    }
    if (currentState.isAllTestsFailed() && (allTestsFailedAction != null)) {
      allTestsFailedAction.accept(currentState.copy());
    }
    if (currentState.isSomeTestsSuccessful() && (someTestsSuccessfulAction != null)) {
      someTestsSuccessfulAction.accept(currentState.copy());
    }
    if (currentState.isSomeTestsFailed() && (someTestsFailedAction != null)) {
      someTestsFailedAction.accept(currentState.copy());
    }
  }

  /**
   * Returns the number of loops that have been completed.
   *
   * <p>
   * This reports the index of the loop. The index which is incremented at the end of the loop rather than the beginning
   * so this will be a different number from {@link attempts()} except at the very start or end.</p>
   *
   * <p>
   * Index is general attempts()-1 and can be used like index of standard for loop.</p>
   *
   * @return the current index
   */
  public int getIndex() {
    return currentState.getIndex();
  }

  private void incrementIndex() {
    currentState.incrementIndex();
  }

  /**
   * Set the Action to be performed within the loop.
   *
   * <p>
   * <code>Action</code> is a <code>{@literal Consumer<LoopVariable>}</code> function that does all the work of the
   * loop.</p>
   *
   * <p>
   * For instance
   * <pre>{@literal
   * looper = Looper.loopUntilSuccessOrLimit(intendedAttempts);
   * Map<String, Integer> map = new HashMap<>(10);
   * // Create the method to loop over
   * action = (state) -> {map.put("" + state.index(), state.index());};
   * // loop over the action
   * looper.loop(action);}
   * </pre>
   *
   * @param action the main body of the loop as a Consumer function
   * @return this Looper
   */
  public Looper withAction(Action action) {
    this.action = action;
    return this;
  }

  /**
   * An added feature of Looper over normal loops is being able to perform an Action after any successful test.
   *
   * <p>
   * After the main Action has been performed, Looper will check the Test that has been supplied and, if it is
   * successful, execute any SuccessfulTestAction provided with this method.</p>
   *
   * <p>
   * If you need post-processing for any of your successful processing, this is where it goes.</p>
   *
   * @param action a <code>{@literal Consumer<LoopVariable>}</code> that will be executed after each successful Test.
   * @return this Looper
   */
  public Looper withSuccessfulTestAction(Action action) {
    this.successfulTestAction = action;
    return this;
  }

  /**
   * An added feature of Looper over normal loops is being able to perform an Action after any FAILED test.
   *
   * <p>
   * After the main Action has been performed, Looper will check the Test that has been supplied and, if it FAILED,
   * execute any FailedTestAction provided with this method.</p>
   *
   * <p>
   * If you need post-processing for any of your unsuccessful processing, this is where it goes.</p>
   *
   * @param action a <code>{@literal Consumer<LoopVariable>}</code> that will be executed after each FAILED Test.
   * @return this Looper
   */
  public Looper withFailedTestAction(Action action) {
    this.failedTestAction = action;
    return this;
  }

  /**
   * Sets the Looper to stop looping once the Test has reported success.
   *
   * <p>
   * No further loops will be attempted, though all normal parts of the current loop will be completed.</p>
   *
   * @param stopOnSuccess True to stop on success, otherwise continue processing all loops.
   * @return this Looper
   */
  public Looper withStopOnSuccess(boolean stopOnSuccess) {
    this.stopOnSuccess = stopOnSuccess;
    return this;
  }

  /**
   * Sets the Looper to stop looping once the Test has reported FAILURE.
   *
   * <p>
   * No further loops will be attempted, though all normal parts of the current loop will be completed.</p>
   *
   * @param stopOnFailure True to stop on Test FAILURE, otherwise continue processing all loops.
   * @return this Looper
   */
  public Looper withStopOnFailure(boolean stopOnFailure) {
    this.stopOnFailure = stopOnFailure;
    return this;
  }

  /**
   * Set the Test to be checked after Action has completed.
   *
   * <p>
   * Looper allows short-circuiting the loop and for branched processing after the Action and this is provided by a
   * Test.</p>
   *
   * <p>
   * The Test is a <code>{@literal Function<LoopVariable, Boolean>}</code> that returns true for success and false for
   * failure.
   *
   * @param test The Test that will define success or failure.
   * @return this Looper
   */
  public Looper withTest(Test test) {
    this.test = test;
    return this;
  }

  /**
   * Sets the Action that will be performed after the loop if all tests succeeded.
   *
   * <p>
   * Looper has multiple post-processing options available, use this you want to perform an action only if ALL tests
   * returned success</p>
   *
   * @param action the Action to be perform if ALL tests were successful
   * @return this Looper
   */
  public Looper withAllTestsSuccessfulAction(Action action) {
    this.allTestsSuccessfulAction = action;
    return this;
  }

  /**
   * Sets the Action that will be performed after the loop if any tests succeeded.
   *
   * <p>
   * Looper has multiple post-processing options available, use this you want to perform an action if ANY tests returned
   * success</p>
   *
   * @param action the Action to be perform if only some tests were successful, not all and certainly not none.
   * @return this Looper
   */
  public Looper withSomeTestsSuccessfulAction(Action action) {
    this.someTestsSuccessfulAction = action;
    return this;
  }

  /**
   * Sets the Action that will be performed after the loop if NO tests succeeded.
   *
   * <p>
   * Looper has multiple post-processing options available, use this you want to perform an action if NONE of the tests
   * returned success</p>
   *
   * @param action the Action to be perform if absolutely NONE tests were successful, the complete failure action.
   * @return this Looper
   */
  public Looper withAllTestsFailedAction(Action action) {
    this.allTestsFailedAction = action;
    return this;
  }

  /**
   * Sets the Action that will be performed after the loop if any tests FAILED.
   *
   * <p>
   * Looper has multiple post-processing options available, use this you want to perform an action if ANY tests returned
   * FAILURE</p>
   *
   * @param action the Action to be perform if only SOME tests were FAILED.
   * @return this Looper
   */
  public Looper withSomeTestsFailedAction(Action action) {
    this.someTestsFailedAction = action;
    return this;
  }

  /**
   * Returns true if this Looper is protected from an accidental infinity loop.
   *
   * <p>
   * This is the normal case for Looper.</p>
   *
   * @return true if loop protection is configured.
   */
  public Boolean isLimited() {
    return currentState.isLimited();
  }

  /**
   * Returns true if this Looper is NOT protected from an accidental infinity loop.
   *
   * <p>
   * This is the normal case for Looper.</p>
   *
   * @return true if loop protection is configured.
   */
  public Boolean isInfiniteLoopsPermitted() {
    return currentState.willPermitInfiniteLooping();
  }

  /**
   * Returns the time at which the loop was started.
   *
   * @return the Instant that the Looper was invoked. All times are approximate.
   */
  public Instant getStartTime() {
    return currentState.getStartTime();
  }

  /**
   * Returns the time at which the loop was finished.
   *
   * @return the Instant that the Looper was finally finished. All times are approximate.
   */
  public Instant getEndTime() {
    return currentState.getEndTime();
  }

  /**
   * Sets a time out on the Looper so that it will stop within reasonable time.
   *
   * <p>
   * Remember to set {@link #withInfiniteLoopsPermitted() } to avoid being limited to only a thousand loops.</p>
   *
   * <p>
   * All times are approximate.</p>
   *
   * @param limit the maximum amout of time that the loop can take.
   * @return this Looper
   */
  public Looper withTimeout(Duration limit) {
    this.currentState.setTimeout(limit);
    return this;
  }

  /**
   * Sets a time out on the Looper so that it will stop within reasonable time.
   *
   * <p>
   * Remember to set {@link #withInfiniteLoopsPermitted() } to avoid being limited to only a thousand loops.</p>
   *
   * <p>
   * All times are approximate.</p>
   *
   * @param limit the time after which the Looper will stop as soon as possible.
   * @return this Looper
   */
  public Looper withTimeout(Instant limit) {
    this.currentState.setTimeout(limit);
    return this;
  }

  /**
   * Internally the Looper uses a {@link LoopVariable} to maintain state, this method returns that LoopVariable.
   *
   * @return the LoopVariable
   */
  public LoopVariable getLoopVariable() {
    return this.currentState;
  }

  /**
   * When Looper is set to {@link #withStopOnFailure(boolean) stop after any failure}, {@code hasFailed()} will report
   * {@code TRUE} if the loop was stopped because of a failure.
   *
   * @return TRUE if the Test reported FAILURE when the Looper was set to stop on failure.
   */
  public boolean hasFailed() {
    return currentState.hasFailed();
  }

  /**
   * If any exceptions have been {@link LoopVariable#logException(java.lang.Exception) logged}, this method returns the
   * FIRST logged exception.
   *
   * @return the first exception logged during the loop, or null.
   */
  public Exception getFirstException() {
    return currentState.getFirstException();
  }

  /**
   * If any exceptions have been {@link LoopVariable#logException(java.lang.Exception) logged}, this method returns the
   * LAST logged exception.
   *
   * @return the last exception logged during the loop, or null.
   */
  public Exception getLastException() {
    return currentState.getLastException();
  }

  private void pauseBetweenLoops() {
    if (pauseBetweenLoopDuration != null) {
      try {
        Thread.sleep(pauseBetweenLoopDuration);
      } catch (InterruptedException ex) {
        Thread.currentThread().interrupt();
      }
    }
  }

  /**
   * Test is used to enable short-circuiting loops and targeted post-processing.
   *
   * <p>
   * Test is a simple {@code Function<LoopVariable, Boolean>}, LoopVariable provides information about the loop and the
   * Boolean defines success or failure.
   */
  public static interface Test extends Function<LoopVariable, Boolean> {

  }

  /**
   * Action is the type used by Looper to implement active parts of the loop.
   *
   * <p>
   * Its actual type is {@code Consumer<LoopVariable>} with {@code Consumer} being the STANDARD java functional class
   * and {@code LoopVariable} being the class used to pass loop data into the Consumer.</p>
   */
  public static interface Action extends Consumer<LoopVariable> {

  }
}
