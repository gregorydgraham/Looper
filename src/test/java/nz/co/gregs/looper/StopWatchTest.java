/*
 * Copyright 2026 Gregory Graham.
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
import org.junit.Test;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 *
 * @author Gregory Graham
 */
public class StopWatchTest {

  /**
   * Test of stopwatch method, of class StopWatch.
   */
  @Test
  public void testStopwatch() {
    var stop = StopWatch.stopwatch();
    assertThat(stop, is(not(nullValue())));
    assertThat(stop.startTime(), is(not(nullValue())));
  }

  /**
   * Test of started method, of class StopWatch.
   */
  @Test
  public void testStarted() {
    var stop = StopWatch.started();
    assertThat(stop, is(not(nullValue())));
    assertThat(stop.startTime(), is(not(nullValue())));
  }

  /**
   * Test of unstarted method, of class StopWatch.
   */
  @Test
  public void testUnstarted() {
    var stop = StopWatch.unstarted();
    assertThat(stop, is(not(nullValue())));
    assertThat(stop.startTime(), is(nullValue()));
  }

  /**
   * Test of end method, of class StopWatch.
   */
  @Test
  public void testEnd() {
    var stop = StopWatch.started();
    assertThat(stop.endTime(), is(nullValue()));
    stop.end();
    assertThat(stop, is(not(nullValue())));
    assertThat(stop.startTime(), is(not(nullValue())));
    assertThat(stop.endTime(), is(not(nullValue())));
  }

  /**
   * Test of stop method, of class StopWatch.
   */
  @Test
  public void testStop() {
    var stop = StopWatch.started();
    assertThat(stop.endTime(), is(nullValue()));
    stop.stop();
    assertThat(stop, is(not(nullValue())));
    assertThat(stop.startTime(), is(not(nullValue())));
    assertThat(stop.endTime(), is(not(nullValue())));
  }

  /**
   * Test of setTimeout method, of class StopWatch.
   */
  @Test
  public void testSetTimeout_Instant() {
    var stop = StopWatch.started();
    assertThat(stop.endTime(), is(nullValue()));
    final Instant stopTime = Instant.now().plus(Duration.ofMillis(10));
    stop.setTimeout(stopTime);
    assertThat(stop.getTimeout().equals(stopTime), is(true));
    assertThat(stop.timedOut(), is(TimeOut.StillGood));
    TimeOut.of(Duration.ofMillis(15));
    assertThat(stop.timedOut(), is(TimeOut.TimedOut));

  }

  /**
   * Test of setTimeout method, of class StopWatch.
   */
  @Test
  public void testSetTimeout_Duration() {
    var stop = StopWatch.started();
    assertThat(stop.endTime(), is(nullValue()));
    final Duration stopTime = Duration.ofMillis(10);
    stop.setTimeout(stopTime);
    assertThat(stop.getTimeout().equals(stop.startTime().plus(stopTime)), is(true));
    assertThat(stop.timedOut(), is(TimeOut.StillGood));
    TimeOut.of(Duration.ofMillis(15));
    assertThat(stop.timedOut(), is(TimeOut.TimedOut));
  }

  /**
   * Test of splitTime method, of class StopWatch.
   */
  @Test
  public void testSplitTime() {
  }

  /**
   * Test of lapTime method, of class StopWatch.
   */
  @Test
  public void testLapTime() {
    var stop = StopWatch.started();
    TimeOut.shortTimeout();
    long firstTime = stop.lapTime();
    TimeOut.shortTimeout();
    long secondTime = stop.lapTime();
    TimeOut.shortTimeout();
    long thirdTime = stop.lapTime();
    assertThat(firstTime, lessThan(secondTime));
    assertThat(secondTime, lessThan(thirdTime));
  }

  /**
   * Test of duration method, of class StopWatch.
   */
  @Test
  public void testDuration() {
    var stop = StopWatch.started();
    TimeOut.shortTimeout();
    Duration firstTime = stop.duration();
    TimeOut.shortTimeout();
    Duration secondTime = stop.duration();
    TimeOut.shortTimeout();
    Duration thirdTime = stop.duration();
    assertThat(firstTime, lessThan(secondTime));
    assertThat(secondTime, lessThan(thirdTime));
    stop.stop();
    TimeOut.shortTimeout();
    Duration fourthTime = stop.duration();
    TimeOut.shortTimeout();
    Duration fifthTime = stop.duration();
    assertThat(fourthTime.equals(fifthTime), is(true));
  }

  /**
   * Test of restart method, of class StopWatch.
   */
  @Test
  public void testRestart() {
    var stop = StopWatch.started();
    Instant startTime = stop.startTime();
    TimeOut.shortTimeout();
    stop.stop();
    assertThat(stop.endTime(), is(not(nullValue())));
    stop.restart();
    assertThat(stop.startTime().equals(startTime), is(false));
    assertThat(stop.endTime(), is(nullValue()));
    stop.stop();
    assertThat(stop.endTime(), is(not(nullValue())));
  }

  /**
   * Test of blank method, of class StopWatch.
   */
  @Test
  public void testBlank() {
    var stop = StopWatch.started();
    TimeOut.shortTimeout();
    stop.stop();
    assertThat(stop.endTime(), is(not(nullValue())));
    stop.blank();
    assertThat(stop.startTime(), is(nullValue()));
    assertThat(stop.endTime(), is(nullValue()));
    stop.start();
    assertThat(stop.startTime(), is(not(nullValue())));
    stop.stop();
    assertThat(stop.endTime(), is(not(nullValue())));
  }

  /**
   * Test of time method, of class StopWatch.
   */
  @Test
  public void testTime_Supplier() {
    Instant before = Instant.now();
    final StopWatch stop = StopWatch.unstarted();
    Boolean result = stop.time(() -> {
      TimeOut.shortTimeout();
      return true;
    });
    assertThat(result, is(true));
    final Duration timeTaken = stop.duration();
    assertThat(timeTaken, greaterThan(Duration.ofMillis(9)));
    assertThat(timeTaken, lessThan(Duration.ofMillis(15)));
  }

  /**
   * Test of time method, of class StopWatch.
   */
  @Test
  public void testTime_Runnable() {
    Instant before = Instant.now();
    final StopWatch stop = StopWatch.unstarted();
    stop.time(() -> {
      TimeOut.shortTimeout();
    });
    final Duration timeTaken = stop.duration();
    assertThat(timeTaken, greaterThan(Duration.ofMillis(9)));
    assertThat(timeTaken, lessThan(Duration.ofMillis(20)));
  }

  /**
   * Test of startTime method, of class StopWatch.
   */
  @Test
  public void testStartTime() {
  }

  /**
   * Test of endTime method, of class StopWatch.
   */
  @Test
  public void testEndTime() {
  }

  /**
   * Test of timedOut method, of class StopWatch.
   */
  @Test
  public void testTimedOut() {
  }

  /**
   * Test of copy method, of class StopWatch.
   */
  @Test
  public void testCopy() {
    StopWatch stop = StopWatch.started();
    TimeOut.shortTimeout();
    stop.end();
    assertThat(stop.copy().startTime().equals(stop.startTime()), is(true));
    assertThat(stop.copy().endTime().equals(stop.endTime()), is(true));

    // even if clone() won't work, copy() should produce a good StopWatch
    StopWatch badClone = new BadClone();
    TimeOut.shortTimeout();
    badClone.stop();
      final StopWatch badCopy = badClone.copy();
    assertThat(badCopy.startTime().equals(badClone.startTime()), is(true));
    assertThat(badCopy.copy().endTime().equals(badClone.endTime()), is(true));
  }

  /**
   * Test of clone method, of class StopWatch.
   */
  @Test
  public void testClone() {
    StopWatch stop = StopWatch.started();
    try {
      assertThat(stop.clone().startTime().equals(stop.startTime()), is(true));
    } catch (CloneNotSupportedException ex) {
      assertThat(true, is(false)); // should never happen
    }

    StopWatch badClone = new StopWatch() {
      @Override
      public StopWatch clone() throws CloneNotSupportedException {
        throw new CloneNotSupportedException();
      }
    };
    try {
      final StopWatch badCopy = badClone.clone();
      assertThat(badCopy, is(stop));// should never reach the test because of the exception
    } catch (Exception ex) {
      assertThat(ex, instanceOf(CloneNotSupportedException.class));
    }
  }

  /**
   * Test of start method, of class StopWatch.
   */
  @Test
  public void testStart() {
  }

  /**
   * Test of getTimeout method, of class StopWatch.
   */
  @Test
  public void testGetTimeout() {
  }

  private static class BadClone extends StopWatch {

    public BadClone() {
    }

    @Override
    public StopWatch clone() throws CloneNotSupportedException {
      throw new CloneNotSupportedException();
    }
  }

  /**
   * Test of timed method, of class StopWatch.
   */
  @Test
  public void testTimed_Supplier() {
    var timed = StopWatch.timed(()->{
      TimeOut.shortTimeout();
      return 5;
    });
    assertThat(timed.getResult(), is(5));
    assertThat(timed.duration(), greaterThan(Duration.ofMillis(9)));
    assertThat(timed.duration(), lessThan(Duration.ofMillis(20)));
  }

  /**
   * Test of timed method, of class StopWatch.
   */
  @Test
  public void testTimed_Runnable() {
    var timed = StopWatch.timed(()->{
      TimeOut.shortTimeout();
    });
    assertThat(timed.duration(), greaterThan(Duration.ofMillis(9)));
    assertThat(timed.duration(), lessThan(Duration.ofMillis(20)));
  }

}
