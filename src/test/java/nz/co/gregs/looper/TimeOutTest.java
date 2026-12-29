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
import java.util.function.Consumer;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.junit.Test;

/**
 * Tests for the TimeOut enum.
 *
 * @author Gregory Graham
 */
public class TimeOutTest {

  /**
   * Default constructor.
   */
  public TimeOutTest() {
  }

  /**
   * Test of values method, of class TimeOut.
   */
  @Test
  public void testValues() {
    assertThat(TimeOut.values(),
            arrayContainingInAnyOrder(
                    TimeOut.StillGood,
                    TimeOut.TimedOut,
                    TimeOut.WithinMargin,
                    TimeOut.MassivelyOver,
                    TimeOut.NotLimited
            ));
  }

  /**
   * Test of of method, of class TimeOut.
   */
  @Test
  public void testOf_Duration() {
    var before = Instant.now();
    TimeOut.of(null);
    var after = Instant.now();
    assertThat(before.until(after).abs(), lessThan(Duration.ofMillis(5)));

    before = Instant.now();
    TimeOut.of(Duration.ZERO);
    after = Instant.now();
    assertThat(before.until(after).abs(), lessThan(Duration.ofMillis(5)));

    before = Instant.now();
    TimeOut.of(null);
    after = Instant.now();
    assertThat(before.until(after).abs(), lessThan(Duration.ofMillis(5)));

    before = Instant.now();
    TimeOut.of(Duration.ofMillis(10));
    after = Instant.now();
    assertThat(before.until(after).abs(), greaterThan(Duration.ofMillis(9)));
    assertThat(before.until(after).abs(), lessThan(Duration.ofMillis(15)));
  }

  /**
   * Test of of method, of class TimeOut.
   */
  @Test
  public void testOf_Duration_Consumer() {
    var before = Instant.now();
    var variable = LoopVariable.get();
    TimeOut.of(null, (ex) -> {
      variable.attempt();
    });
    var after = Instant.now();
    assertThat(before.until(after).abs(), lessThan(Duration.ofMillis(5)));
    assertThat(variable.attempts(),is(0));

    before = Instant.now();
    TimeOut.of(Duration.ZERO, (ex)->{});
    after = Instant.now();
    assertThat(before.until(after).abs(), lessThan(Duration.ofMillis(5)));

    before = Instant.now();
    TimeOut.of(null,(ex)->{});
    after = Instant.now();
    assertThat(before.until(after).abs(), lessThan(Duration.ofMillis(5)));

    before = Instant.now();
    TimeOut.of(Duration.ofMillis(10),(ex)->{});
    after = Instant.now();
    assertThat(before.until(after).abs(), greaterThan(Duration.ofMillis(9)));
    assertThat(before.until(after).abs(), lessThan(Duration.ofMillis(15)));
  }

  /**
   * Test of shortTimeout method, of class TimeOut.
   */
  @Test
  public void testShortTimeout() {
    var before = Instant.now();
    TimeOut.shortTimeout();
    var after = Instant.now();
    assertThat(before.until(after).abs(), greaterThan(Duration.ofMillis(9)));
    assertThat(before.until(after).abs(), lessThan(Duration.ofMillis(15)));
  }

  /**
   * Test of longTimeout method, of class TimeOut.
   */
  @Test
  public void testLongTimeout() {
    var before = Instant.now();
    TimeOut.longTimeout();
    var after = Instant.now();
    assertThat(before.until(after).abs(), greaterThan(Duration.ofSeconds(2)));
    assertThat(before.until(after).abs(), lessThan(Duration.ofSeconds(4)));
  }

  /**
   * Test of hasTimedOut method, of class TimeOut.
   */
  @Test
  public void testHasTimedOut() {
    assertThat(TimeOut.MassivelyOver.hasTimedOut(), is(true));
    assertThat(TimeOut.TimedOut.hasTimedOut(), is(true));
    assertThat(TimeOut.StillGood.hasTimedOut(), is(false));
    assertThat(TimeOut.WithinMargin.hasTimedOut(), is(false));
    assertThat(TimeOut.NotLimited.hasTimedOut(), is(false));
  }

  /**
   * Test of hasNotTimedOut method, of class TimeOut.
   */
  @Test
  public void testHasNotTimedOut() {
    assertThat(TimeOut.MassivelyOver.hasNotTimedOut(), is(false));
    assertThat(TimeOut.TimedOut.hasNotTimedOut(), is(false));
    assertThat(TimeOut.StillGood.hasNotTimedOut(), is(true));
    assertThat(TimeOut.WithinMargin.hasNotTimedOut(), is(true));
    assertThat(TimeOut.NotLimited.hasNotTimedOut(), is(true));
  }

}
