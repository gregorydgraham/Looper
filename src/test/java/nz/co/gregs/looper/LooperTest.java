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
import java.util.HashMap;
import java.util.Map;
import static org.hamcrest.MatcherAssert.assertThat;
import org.junit.Test;
import static org.hamcrest.Matchers.*;

/**
 * Tests for Looper functionality.
 *
 * @author Gregory Graham
 */
public class LooperTest {

  /**
   * Default constructor.
   */
  public LooperTest() {
  }

  /**
   * Check default values on {@link Looper#loopUntilSuccess()}.
   */
  @Test
  public void testLoopUntilSuccessHasDefaultValues() {
    Looper looper = Looper.loopUntilSuccess();
    assertThat(looper.attempts(), is(0));
    assertThat(looper.getIndex(), is(0));
    assertThat(looper.getLoopVariable().maxAttemptsAllowed(), is(1000));
    assertThat(looper.getLoopVariable().willPermitInfiniteLooping(), is(true));
    assertThat(looper.isLimited(), is(false));
    assertThat(looper.getEndTime(), nullValue());
    assertThat(looper.getStartTime(), nullValue());
    assertThat(looper.getFirstException(), nullValue());
    assertThat(looper.getLastException(), nullValue());
  }

  /**
   * Check default values on {@link Looper#loopUntilSuccessOrLimit()}.
   */
  @Test
  public void testLoopUntilSuccessOrLimitHasDefaultValues() {
    Looper looper = Looper.loopUntilSuccessOrLimit();
    assertThat(looper.attempts(), is(0));
    assertThat(looper.getIndex(), is(0));
    assertThat(looper.isInfiniteLoopsPermitted(), is(false));
    assertThat(looper.isLimited(), is(true));
    assertThat(looper.getEndTime(), nullValue());
    assertThat(looper.getStartTime(), nullValue());
  }

  /**
   * Check default values on loopUntilFailure().
   */
  @Test
  public void testLoopUntilFailureHasDefaultValues() {
    Looper looper = Looper.loopUntilFailure();
    assertThat(looper.attempts(), is(0));
    assertThat(looper.getIndex(), is(0));
    assertThat(looper.isInfiniteLoopsPermitted(), is(true));
    assertThat(looper.isLimited(), is(false));
    assertThat(looper.getEndTime(), nullValue());
    assertThat(looper.getStartTime(), nullValue());
  }

  /**
   * Check default values on loopUntilFailureOrLimit().
   */
  @Test
  public void testLoopUntilFailureOrLimitHasDefaultValues() {
    Looper looper = Looper.loopUntilFailureOrLimit();
    assertThat(looper.attempts(), is(0));
    assertThat(looper.getIndex(), is(0));
    assertThat(looper.isInfiniteLoopsPermitted(), is(false));
    assertThat(looper.isLimited(), is(true));
    assertThat(looper.getEndTime(), nullValue());
    assertThat(looper.getStartTime(), nullValue());
  }

  /**
   * Check that looping even once does change standard Looper values.
   */
  @Test
  public void testLoopChangesDefaultValues() {
    var then = Instant.now();
    Looper looper = Looper.loopUntilSuccessOrLimit(1);
    looper.loop((index) -> {
    });
    assertThat(looper.attempts(), is(1));
    assertThat(looper.getIndex(), is(1));
    assertThat(looper.isInfiniteLoopsPermitted(), is(false));
    assertThat(looper.isLimited(), is(true));
    assertThat(looper.getEndTime(), greaterThan(then));
    assertThat(looper.getStartTime(), greaterThan(then));
    assertThat(looper.getEndTime(), greaterThan(looper.getStartTime()));
    assertThat(looper.elapsedTime(), greaterThan(Duration.ZERO));
  }

  /**
   * Check basic reset() behaviour.
   */
  @Test
  public void testResetRestoresDefaultValues() {
    Looper looper = Looper.loopUntilSuccessOrLimit(1);
    looper.loop((index) -> {
    });
    assertThat(looper.attempts(), is(1));
    assertThat(looper.getIndex(), is(1));
    assertThat(looper.isInfiniteLoopsPermitted(), is(false));
    assertThat(looper.isLimited(), is(true));
    assertThat(looper.getEndTime(), greaterThan(Instant.now().minusSeconds(10)));
    assertThat(looper.getStartTime(), greaterThan(Instant.now().minusSeconds(20)));
    assertThat(looper.elapsedTime(), greaterThan(Duration.ZERO));

    looper.reset();
    // should all be default values
    assertThat(looper.attempts(), is(0));
    assertThat(looper.getIndex(), is(0));
    assertThat(looper.getEndTime(), nullValue());
    assertThat(looper.getStartTime(), nullValue());
    assertThat(looper.getFirstException(), nullValue());
    assertThat(looper.getLastException(), nullValue());

    // should all be the set values
    assertThat(looper.isInfiniteLoopsPermitted(), is(false));
    assertThat(looper.isLimited(), is(true));
    assertThat(looper.getLoopVariable().maxAttemptsAllowed(), is(1));

  }

  /**
   * Check that Looper stops correctly when it has a limit.
   */
  @Test
  public void testLoopReachesIntendedMax() {
    final int intendedAttempts = 10;

    Looper looper = Looper.loopUntilSuccessOrLimit(intendedAttempts);
    assertThat(looper.attempts(), is(0));

    looper.loop((index) -> {
      // do nothing 10 times
    });
    assertThat(looper.attempts(), is(intendedAttempts));
  }

  /**
   * Check that Looper defaults to stopping after a thousand attempts.
   */
  @Test
  public void testLoopDefaultStopsAt1000Attempts() {
    Looper looper = Looper.loopUntilSuccessOrLimit();
    assertThat(looper.attempts(), is(0));

    looper.loop((index) -> {
    });
    assertThat(looper.attempts(), is(1000));
  }

  /**
   * Check that Action can be used with Looper.
   *
   */
  @Test
  public void testLoopWithSupplierAction() {
    final int intendedAttempts = 10;
    // Create the Looper
    Looper looper = Looper.loopUntilSuccessOrLimit(intendedAttempts);
    // Create the method to loop over
    Looper.Action action = (state) -> {
    };
    // loop over the action
    looper.loop(action);
    assertThat(looper.attempts(), is(intendedAttempts));

    // check that it works with actual actions
    looper = Looper.loopUntilSuccessOrLimit(intendedAttempts);
    Map<String, Integer> map = new HashMap<>(10);
    // Create the method to loop over
    action = (state) -> {
      map.put("" + state.index(), state.index());
    };
    // loop over the action
    looper.loop(action);
    assertThat(looper.attempts(), is(intendedAttempts));
    assertThat(map.size(), is(10));
  }

  /**
   * Check that the loop will be stopped by a successful Test check.
   */
  @Test
  public void testLoopWithTest() {
    final int intendedAttempts = 10;
    // test default behaviour
    Looper looper = Looper
            .loopUntilSuccessOrLimit(intendedAttempts * 2);
    looper.loop(
            (state) -> {
            },
            (state) -> {
              return state.attempts() >= intendedAttempts;
            }
    );
    assertThat(looper.attempts(), is(intendedAttempts));

    // test that eithStopOnSuccess(true) will stop the loop on success
    looper = Looper
            .loopUntilSuccessOrLimit(intendedAttempts * 2)
            .withStopOnSuccess(true);
    looper.loop(
            (state) -> {
            },
            (state) -> {
              return state.attempts() >= intendedAttempts;
            }
    );
    assertThat(looper.attempts(), is(intendedAttempts));
  }

  /**
   * Check that Test can be used without stopping the loop.
   */
  @Test
  public void testLoopWithTestButDontStopOnSuccess() {
    final int intendedAttempts = 10;
    final int intendedAttemptsTimesTwo = intendedAttempts * 2;
    // check default behaviour
    Looper looper = Looper
            .loopUntilSuccessOrLimit(intendedAttemptsTimesTwo);
    looper.loop(
            (state) -> {
            },
            (state) -> {
              // replicates the limiting the loop at intendedAttempts
              return state.attempts() >= intendedAttempts;
            }
    );
    assertThat(looper.attempts(), is(intendedAttempts));

    // check that "success" doesn't have to stop the loop
    looper = Looper
            .loopUntilSuccessOrLimit(intendedAttempts)
            .withStopOnSuccess(false);
    looper.loop(
            (state) -> {
            },
            (state) -> {
              // replicates the limiting the loop at intendedAttempts
              return state.attempts() >= intendedAttemptsTimesTwo;
            }
    );
    assertThat(looper.attempts(), is(intendedAttempts));
  }
  /**
   * Check that Test can be used without stopping the loop.
   */
  @Test
  public void testLoopWithStopOnFailure() {
    final int intendedAttempts = 10;
    final int intendedAttemptsTimesTwo = intendedAttempts * 2;
    // check default behaviour
    Looper looper = Looper
            .loopUntilFailureOrLimit(intendedAttemptsTimesTwo);
    looper.loop(
            (state) -> {
            },
            (state) -> {
              // replicates the limiting the loop at intendedAttempts
              return state.attempts() < intendedAttempts;
            }
    );
    assertThat(looper.attempts(), is(intendedAttempts));

    // check that "failure" doesn't have to stop the loop
    looper = Looper
            .loopUntilFailureOrLimit(intendedAttempts);
    looper.loop(
            (state) -> {
            },
            (state) -> {
              // replicates the limiting the loop at intendedAttempts
              return state.attempts() < intendedAttemptsTimesTwo;
            }
    );
    assertThat(looper.attempts(), is(intendedAttempts));
  }

  /**
   * Check that a loop can't be accidentally run twice.
   */
  @Test
  public void testReloopingWithoutReset() {
    final int intendedAttempts = 10;
    Looper looper = Looper.loopUntilSuccessOrLimit(intendedAttempts * 2);
    looper.loop(
            (state) -> {
            },
            (state) -> {
              return state.attempts() == intendedAttempts;
            }
    );
    assertThat(looper.attempts(), is(intendedAttempts));
    looper.loop(
            (state) -> {
              System.out.println("YOU SHOULD NOT SEE THIS");
              assertThat("ALREADY EXHAUSTED THE ATTEMPTS", false);
            },
            (state) -> {
              return looper.attempts() >= intendedAttempts;
            });
    assertThat(looper.attempts(), is(intendedAttempts));
  }

  /**
   * Check that reset() will allow the looper to be re-used.
   */
  @Test
  public void testReloopingWithReset() {
    final int intendedAttempts = 10;
    Looper looper = Looper.loopUntilSuccessOrLimit(intendedAttempts * 2);
    looper.loop(
            (state) -> {
            },
            (state) -> {
              return looper.attempts() >= intendedAttempts;
            }
    );
    assertThat(looper.attempts(), is(intendedAttempts));

    looper.reset();
    assertThat(looper.attempts(), is(0));
    looper.loop(
            (index) -> {
            },
            (index) -> {
              return looper.attempts() >= intendedAttempts;
            });
    assertThat(looper.attempts(), is(intendedAttempts));
  }

  /**
   * Check that limiting via an integer stops the loop after that many attempts.
   */
  @Test
  public void testLoopStoppedByExceedingMaxAttemptsAllowed() {
    Looper looper = Looper.loopUntilSuccessOrLimit(20);
    looper.loop((state) -> {
    });
    assertThat(looper.attempts(), is(20));
  }

  /**
   * Check that the loop can be time limited using an Instant.
   *
   */
  @Test
  public void testLoopStoppedByExceedingTimeoutInstant() {
    final int millis = 50;
    final Instant fiftyMillisInTheFuture = Instant.now().plusMillis(millis);

    Looper looper = Looper.loopUntilSuccessOrLimit(fiftyMillisInTheFuture);
    looper.loop((state) -> {
    });

    final Instant now = Instant.now();
    final StopWatch stopWatch = looper.getLoopVariable().getStopWatch();
    final Instant timeout = stopWatch.getTimeout();

    assertThat(now, is(greaterThanOrEqualTo(timeout)));
    assertThat(looper.getEndTime(), greaterThanOrEqualTo(timeout));
    assertThat(looper.getLoopVariable().hasSucceeded(), is(false));
    assertThat(looper.getLoopVariable().hasFailed(), is(false));

    var durationOfLoop = stopWatch.startTime().until(stopWatch.endTime());
    var aBitLongerThanTheTimeout = Duration.ofMillis(millis + 1);
    assertThat(durationOfLoop, lessThan(aBitLongerThanTheTimeout));

    assertThat(looper.getLoopVariable().getStopWatch().timedOut(), is(TimeOut.TimedOut));
  }

  /**
   * Check that the loop can be time limited using a Duration.
   *
   */
  @Test
  public void testLoopStoppedByExceedingTimeoutDuration() {
    final int millis = 50;
    Looper looper = Looper.loopUntilSuccessOrLimit(Duration.ofMillis(millis));
    looper.loop((state) -> {
    });
    final Instant now = Instant.now();
    final StopWatch stopWatch = looper.getLoopVariable().getStopWatch();
    final Instant timeout = stopWatch.getTimeout();
    assertThat(now, is(greaterThanOrEqualTo(timeout)));
    assertThat(looper.getEndTime(), greaterThanOrEqualTo(timeout));
    assertThat(looper.getLoopVariable().hasSucceeded(), is(false));
    assertThat(looper.getLoopVariable().hasFailed(), is(false));

    final Duration durationOfLoop = stopWatch.startTime().until(stopWatch.endTime());
    final Duration aBitLongerThanTheTimeout = Duration.ofMillis(millis + 1);
    assertThat(durationOfLoop, lessThan(aBitLongerThanTheTimeout));

    assertThat(looper.getLoopVariable().getStopWatch().timedOut(), is(TimeOut.TimedOut));
    assertThat(looper.getLoopVariable().getStopWatch().timedOut().hasTimedOut(), is(true));
  }

  /**
   * Check that index() is accessible and related to attempts().
   */
  @Test
  public void testIndexMethod() {
    String[] values = {"10\\00", "117090058", "117970084", "170,9 + 58", "179,7 + 84", "Flensburg Weiche, W 203 - Flensburg Grenze", "Flensburg-Weiche - Flensb. Gr", "Albert \"The Pain\" Hallsburg"};
    Looper looper = Looper.loopUntilLimit(values.length);
    looper.loop(
            (in) -> {
              assertThat(values[in.index()], is(values[in.index()]));
              assertThat(in.index(), is(in.attempts() - 1));
            });
    assertThat(looper.attempts(), is(values.length));
  }

  /**
   * Check that exceptions can be logged and retrieved.
   */
  @Test
  public void testExceptionLoggingAndRetrieval() {
    String[] values = {"10\\00", "117090058", "117970084", "170,9 + 58", "179,7 + 84", "Flensburg Weiche, W 203 - Flensburg Grenze", "Flensburg-Weiche - Flensb. Gr", "Albert \"The Pain\" Hallsburg"};
    Looper looper = Looper.loopUntilLimit(values.length);
    looper.loop(
            (in) -> {
              in.logException(new Exception("" + in.attempts()));
            });
    assertThat(looper.attempts(), is(values.length));
    assertThat(looper.hasFailed(), is(false));
    assertThat(looper.getLoopVariable().getFirstException().getMessage(), is("1"));
    assertThat(looper.getLoopVariable().getLastException().getMessage(), is("" + looper.attempts()));
  }
}
