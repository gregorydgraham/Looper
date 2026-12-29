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

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

/**
 * Test for the LoopVariable class.
 *
 * @author Gregory Graham
 */
public class LoopVariableTest {

  /**
   * Default constructor.
   */
  public LoopVariableTest() {
  }

  /**
   * Test set up for all versions of LoopVariableTest.
   *
   * <p>
   * Currently empty.
   * </p>
   */
  @BeforeClass
  public static void setUpClass() {
  }

  /**
   * Test tear down for all versions of LoopVariableTest.
   *
   * <p>
   * Currently empty.
   * </p>
   */
  @AfterClass
  public static void tearDownClass() {
  }

  /**
   * Test set up for all versions of LoopVariable.
   *
   * <p>
   * Currently empty.
   * </p>
   */
  @Before
  public void setUp() {
  }

  /**
   * Test tear down for all versions of LoopVariable.
   *
   * <p>
   * Currently empty.
   * </p>
   */
  @After
  public void tearDown() {
  }

  /**
   * Test of get method, of class LoopVariable.
   */
  @Test
  public void testGet() {
    LoopVariable result = LoopVariable.get();
    assertThat(result, isA(LoopVariable.class));
    assertThat(result.failedTests.size(), is(0));
    assertThat(result.successfulTests.size(), is(0));
    assertThat(result.testResults.size(), is(0));
    assertThat(result.attempts(), is(0));
    assertThat(result.elapsedTime(), is(Duration.ZERO));
    assertThat(result.getEndTime(), nullValue());
    assertThat(result.getFirstException(), nullValue());
    assertThat(result.getIndex(), is(0));
    assertThat(result.maxAttemptsAllowed(), is(1000));
    assertThat(result.getStartTime(), nullValue());
    assertThat(result.hasFailed(), is(false));
    assertThat(result.hasHappened(), is(false));
    assertThat(result.hasNotHappened(), is(true));
    assertThat(result.hasSucceeded(), is(false));
    assertThat(result.index(), is(0));
    assertThat(result.hasHappened(), is(false));
  }

  /**
   * Test of copy method, of class LoopVariable.
   */
  @Test
  public void testCopy() {
    LoopVariable original = LoopVariable.get();
    assertThat(original.maxAttemptsAllowed(), is(1000));
    original.setMaxAttemptsAllowed(50);
    assertThat(original.maxAttemptsAllowed(), is(50));
    original.incrementIndex();
    assertThat(original.getIndex(), is(1));
    LoopVariable copy = original.copy();
    assertThat(copy.maxAttemptsAllowed(), is(50));
    assertThat(copy.getIndex(), is(1));
    copy.setMaxAttemptsAllowed(100);
    assertThat(copy.maxAttemptsAllowed(), is(100));
    assertThat(original.maxAttemptsAllowed(), is(50));

    original.incrementIndex();
    assertThat(original.getIndex(), is(2));
    assertThat(copy.getIndex(), is(1));
  }

  /**
   * Test of withMaxAttempts method, of class LoopVariable.
   */
  @Test
  public void testWithMaxAttempts() {
    final int maxAttempts = 10;
    LoopVariable result = LoopVariable.withMaxAttempts(maxAttempts);
    assertThat(result.maxAttemptsAllowed(), is(maxAttempts));
    assertThat(result.attempts(), is(0));
    for (int i = 0; i < maxAttempts - 2; i++) {
      assertThat(result.attempts(), is(i));
      assertThat(result.attempt(), is(true));
      assertThat(result.attempts(), is(i + 1));
    }
    assertThat(result.attempts(), is(maxAttempts - 2));
    assertThat(result.attempt(), is(true));
    assertThat(result.attempts(), is(maxAttempts - 1));
    assertThat(result.attempt(), is(true));
    assertThat(result.attempts(), is(maxAttempts));
    assertThat(result.attempt(), is(false));
    assertThat(result.attempts(), is(maxAttempts));
    assertThat(result.attempt(), is(false));
    assertThat(result.attempts(), is(maxAttempts));
  }

  /**
   * Test of withInfiniteLoopsPermitted method, of class LoopVariable.
   */
  @Test
  public void testWithInfiniteLoopsPermitted() {
    LoopVariable variable = LoopVariable.withInfiniteLoopsPermitted();
    assertThat(variable.willPermitInfiniteLooping(), is(true));
    variable.setTimeout(Duration.ofMillis(100));
    int index = 0;
    final int maxLoops = 2000;
    while (variable.attempt() && index < maxLoops) {
      index++;
    }
    assertThat(variable.attempts(), is(maxLoops + 1));
  }

  /**
   * Test of isNeeded method, of class LoopVariable.
   */
  @Test
  public void testIsNeeded() {
    LoopVariable variable = LoopVariable.withInfiniteLoopsPermitted();
    assertThat(variable.willPermitInfiniteLooping(), is(true));
    variable.setTimeout(Duration.ofMillis(100));
    int index = 0;
    final int maxLoops = 2000;
    while (index < maxLoops) {
      index++;
      assertThat(variable.isNeeded(), is(true));
      assertThat(variable.attempt(), is(true));
      assertThat(variable.isNeeded(), is(true));
    }
    assertThat(variable.attempts(), is(maxLoops));
    var copy = variable.copy();
    assertThat(copy.isNeeded(), is(true));
    copy.done();
    assertThat(copy.isNeeded(), is(false));

    copy = variable.copy();
    assertThat(copy.isNeeded(), is(true));
    copy.failed();
    assertThat(copy.isNeeded(), is(false));

    copy = LoopVariable.get();
    assertThat(copy.isNeeded(), is(true));
    for (int i = 0; i < 1000; i++) {
      assertThat(copy.attempt(), is(true));
    }
    assertThat(copy.attempts(), is(1000));
    assertThat(copy.isNeeded(), is(false));

    copy = LoopVariable.get();
    copy.setTimeout(Duration.ofMillis(10));
    assertThat(copy.isNeeded(), is(true));
    assertThat(copy.attempt(), is(true));
    TimeOut.of(Duration.ofMillis(20));
    assertThat(copy.attempts(), is(1));
    assertThat(copy.maxAttemptsAllowed(), is(1000));
    assertThat(copy.isNeeded(), is(false));
  }

  /**
   * Test of isNotNeeded method, of class LoopVariable.
   */
  @Test
  public void testIsNotNeeded() {
    LoopVariable variable = LoopVariable.withInfiniteLoopsPermitted();
    assertThat(variable.willPermitInfiniteLooping(), is(true));
    variable.setTimeout(Duration.ofMillis(100));
    int index = 0;
    final int maxLoops = 2000;
    while (index < maxLoops) {
      index++;
      assertThat(variable.isNotNeeded(), is(false));
      assertThat(variable.attempt(), is(true));
      assertThat(variable.isNotNeeded(), is(false));
    }
    assertThat(variable.attempts(), is(maxLoops));
    var copy = variable.copy();
    assertThat(copy.isNotNeeded(), is(false));
    copy.done();
    assertThat(copy.isNotNeeded(), is(true));

    copy = variable.copy();
    assertThat(copy.isNotNeeded(), is(false));
    copy.failed();
    assertThat(copy.isNotNeeded(), is(true));

    copy = LoopVariable.get();
    assertThat(copy.isNotNeeded(), is(false));
    for (int i = 0; i < 1000; i++) {
      assertThat(copy.attempt(), is(true));
    }
    assertThat(copy.attempts(), is(1000));
    assertThat(copy.isNotNeeded(), is(true));

    copy = LoopVariable.get();
    copy.setTimeout(Duration.ofMillis(10));
    assertThat(copy.isNotNeeded(), is(false));
    assertThat(copy.attempt(), is(true));
    TimeOut.of(Duration.ofMillis(20));
    assertThat(copy.attempts(), is(1));
    assertThat(copy.maxAttemptsAllowed(), is(1000));
    assertThat(copy.isNotNeeded(), is(true));
  }

  /**
   * Test of hasHappened method, of class LoopVariable.
   */
  @Test
  public void testHasHappened() {
    LoopVariable variable = LoopVariable.withInfiniteLoopsPermitted();
    assertThat(variable.willPermitInfiniteLooping(), is(true));
    variable.setTimeout(Duration.ofMillis(100));
    int index = 0;
    final int maxLoops = 2000;
    assertThat(variable.hasHappened(), is(false));
    while (index < maxLoops) {
      index++;
      assertThat(variable.attempt(), is(true));
      assertThat(variable.hasHappened(), is(true));
    }
    assertThat(variable.attempts(), is(maxLoops));
    var copy = variable.copy();
    assertThat(copy.hasHappened(), is(true));
    copy.done();
    assertThat(copy.hasHappened(), is(true));

    copy = variable.copy();
    assertThat(copy.hasHappened(), is(true));
    copy.failed();
    assertThat(copy.hasHappened(), is(true));

    copy = LoopVariable.get();
    assertThat(copy.hasHappened(), is(false));
    for (int i = 0; i < 1000; i++) {
      assertThat(copy.attempt(), is(true));
    }
    assertThat(copy.attempts(), is(1000));
    assertThat(copy.hasHappened(), is(true));

    copy = LoopVariable.get();
    copy.setTimeout(Duration.ofMillis(10));
    assertThat(copy.hasHappened(), is(false));
    assertThat(copy.attempt(), is(true));
    TimeOut.of(Duration.ofMillis(20));
    assertThat(copy.attempts(), is(1));
    assertThat(copy.maxAttemptsAllowed(), is(1000));
    assertThat(copy.hasHappened(), is(true));
  }

  /**
   * Test of hasNotHappened method, of class LoopVariable.
   */
  @Test
  public void testHasNotHappened() {
    LoopVariable variable = LoopVariable.withInfiniteLoopsPermitted();
    assertThat(variable.willPermitInfiniteLooping(), is(true));
    variable.setTimeout(Duration.ofMillis(100));
    int index = 0;
    final int maxLoops = 2000;
      assertThat(variable.hasNotHappened(), is(true));
    while (index < maxLoops) {
      index++;
      assertThat(variable.attempt(), is(true));
      assertThat(variable.hasNotHappened(), is(false));
    }
    assertThat(variable.attempts(), is(maxLoops));
    var copy = variable.copy();
    assertThat(copy.hasNotHappened(), is(false));
    copy.done();
    assertThat(copy.hasNotHappened(), is(false));

    copy = variable.copy();
    assertThat(copy.hasNotHappened(), is(false));
    copy.failed();
    assertThat(copy.hasNotHappened(), is(false));

    copy = LoopVariable.get();
    assertThat(copy.hasNotHappened(), is(true));
    for (int i = 0; i < 1000; i++) {
      assertThat(copy.attempt(), is(true));
    }
    assertThat(copy.attempts(), is(1000));
    assertThat(copy.hasNotHappened(), is(false));

    copy = LoopVariable.get();
    copy.setTimeout(Duration.ofMillis(10));
    assertThat(copy.hasNotHappened(), is(true));
    assertThat(copy.attempt(), is(true));
    TimeOut.of(Duration.ofMillis(20));
    assertThat(copy.attempts(), is(1));
    assertThat(copy.maxAttemptsAllowed(), is(1000));
    assertThat(copy.hasNotHappened(), is(false));
  }

  /**
   * Test of done method, of class LoopVariable.
   */
  @Test
  public void testDone_0args() {
    var copy = LoopVariable.get();
    assertThat(copy.isNeeded(), is(true));
    copy.done();
    assertThat(copy.isNeeded(), is(false));
  }

  /**
   * Test of done method, of class LoopVariable.
   */
  @Test
  public void testDone_boolean() {
    var copy = LoopVariable.get();
    assertThat(copy.isNeeded(), is(true));
    copy.done(true);
    assertThat(copy.isNeeded(), is(false));
    copy.done(false);
    assertThat(copy.isNeeded(), is(true));
  }

  /**
   * Test of attempt method, of class LoopVariable.
   */
  @Test
  public void testAttempt() {
    LoopVariable variable = LoopVariable.get();
    assertThat(variable.willPermitInfiniteLooping(), is(false));
    variable.setTimeout(Duration.ofMillis(100));
    int index = 0;
    final int maxLoops = 1000;
    while (index < maxLoops) {
      index++;
      assertThat(variable.isNeeded(), is(true));
      assertThat(variable.attempt(), is(true));
    }
    assertThat(variable.attempts(), is(maxLoops));
    assertThat(variable.isNeeded(), is(false));
  }

  /**
   * Test of attempts method, of class LoopVariable.
   */
  @Test
  public void testAttempts() {
    LoopVariable variable = LoopVariable.get();
    int index = 0;
    final int maxLoops = 1000;
    assertThat(variable.attempts(), is(0));
    while (index < maxLoops) {
      index++;
      assertThat(variable.isNeeded(), is(true));
      assertThat(variable.attempts(), is(index - 1));
      assertThat(variable.attempt(), is(true));
      assertThat(variable.attempts(), is(index));
    }
    assertThat(variable.attempts(), is(maxLoops));
    assertThat(variable.isNeeded(), is(false));
  }

  /**
   * Test of index method, of class LoopVariable.
   */
  @Test
  public void testIndex() {
    LoopVariable variable = LoopVariable.get();
    int counter = 0;
    final int maxLoops = LoopVariable.DEFAULT_LIMIT;
    while (counter <= maxLoops) {
      counter++;
      assertThat(variable.index(), is(counter - 1));
      variable.incrementIndex();
      assertThat(variable.index(), is(counter));
    }
    assertThat(variable.index(), is(maxLoops + 1));
  }

  /**
   * Test of setMaxAttemptsAllowed method, of class LoopVariable.
   */
  @Test
  public void testSetMaxAttemptsAllowed() {
    LoopVariable variable = LoopVariable.get();

    int index = 0;
    final int maxLoops = 200;
    variable.setMaxAttemptsAllowed(maxLoops);
    assertThat(variable.hasNotHappened(), is(true));
    while (index < maxLoops) {
      index++;
      assertThat(variable.attempt(), is(true));
      assertThat(variable.hasNotHappened(), is(false));
    }
    assertThat(variable.attempts(), is(maxLoops));
    assertThat(variable.isNeeded(), is(false));
    variable.setMaxAttemptsAllowed(400);
    assertThat(variable.isNeeded(), is(true));
  }

  /**
   * Test of setInfiniteLoopPermitted method, of class LoopVariable.
   */
  @Test
  public void testSetInfiniteLoopPermitted() {
    LoopVariable variable = LoopVariable.get();
    final int maxLoops = 200;
    variable.setMaxAttemptsAllowed(maxLoops);
    variable.setInfiniteLoopPermitted();
    int index = 0;
    assertThat(variable.hasNotHappened(), is(true));
    assertThat(variable.isNeeded(), is(true));
    while (index < maxLoops * 2) {
      index++;
      variable.attempt();
      assertThat(variable.hasNotHappened(), is(false));
    }
    assertThat(index, is(maxLoops*2));
    assertThat(variable.attempts(), is(maxLoops*2));
    assertThat(variable.isNeeded(), is(true));

    //Check that we can turn it off and on at will.
    variable.setInfiniteLoopPermitted(false);
    assertThat(variable.isNeeded(), is(false));
    variable.setInfiniteLoopPermitted(true);
    assertThat(variable.isNeeded(), is(true));
  }

  /**
   * Test of willPermitInfiniteLooping method, of class LoopVariable.
   */
  @Test
  public void testWillPermitInfiniteLooping() {
    LoopVariable variable = LoopVariable.get();
    variable.setInfiniteLoopPermitted();
    assertThat(variable.willPermitInfiniteLooping(), is(true));

    //Check that we can turn it off and on at will.
    variable.setInfiniteLoopPermitted(false);
    assertThat(variable.willPermitInfiniteLooping(), is(false));
    variable.setInfiniteLoopPermitted(true);
    assertThat(variable.willPermitInfiniteLooping(), is(true));
  }

  /**
   * Test of getStartTime method, of class LoopVariable.
   */
  @Test
  public void testGetStartTime() {
    LoopVariable variable = LoopVariable.get();
    Instant result = variable.getStartTime();
    assertThat(result, nullValue());
    var before = Instant.now();
    // some mucking about to make time pass
    TimeOut.of(Duration.ofMillis(10));
    variable.attempt();
    // more mucking about
    TimeOut.of(Duration.ofMillis(10));
    var after = Instant.now();
    assertThat(variable.getStartTime(), is(not(nullValue(Instant.class))));
    assertThat(variable.getStartTime().isAfter(before), is(true));
    assertThat(variable.getStartTime().isBefore(after), is(true));
  }

  /**
   * Test of elapsedTime method, of class LoopVariable.
   */
  @Test
  public void testElapsedTime() {
    LoopVariable variable = LoopVariable.get();
    // check that the default is ZERO
    var elapsed = variable.elapsedTime();
    assertThat(elapsed, is(Duration.ZERO));

    // "start" the loop and check that the elapsed time changes.
    variable.attempt();
    TimeOut.shortTimeout();
    var splitTime1 = variable.elapsedTime();
    assertThat(splitTime1, Matchers.greaterThan(Duration.ZERO));
    TimeOut.shortTimeout();
    var splitTime2 = variable.elapsedTime();
    assertThat(splitTime2, Matchers.greaterThan(splitTime1));

    // stop the variable and check that the elapsed time stops changing
    TimeOut.shortTimeout();
    variable.stopTimer();
    var splitTime3 = variable.elapsedTime();
    assertThat(splitTime3, Matchers.greaterThan(splitTime2));
    TimeOut.shortTimeout();
    var splitTime4 = variable.elapsedTime();
    assertThat(splitTime4.compareTo(splitTime3), is(0));
  }

  /**
   * Test of reset method, of class LoopVariable.
   */
  @Test
  public void testReset() {
    LoopVariable instance = LoopVariable.get();
    instance.attempt();
    instance.attempt();
    instance.attempt();
    instance.done();
    instance.reset();

    assertThat(instance.attempts(), is(0));
    assertThat(instance.hasHappened(), is(false));
    assertThat(instance.getStopWatch().startTime(), nullValue());

    assertThat(instance.index(), is(0));
    assertThat(instance.isAllTestsSuccessful(), is(true));
    assertThat(instance.hasSucceeded(), is(false));
    assertThat(instance.hasFailed(), is(false));
    assertThat(instance.isAllTestsFailed(), is(true));
    assertThat(instance.testResults.size(), is(0));
    assertThat(instance.successfulTests.size(), is(0));
    assertThat(instance.failedTests.size(), is(0));
    assertThat(instance.getFirstException(), nullValue());
    assertThat(instance.getLastException(), nullValue());
  }

  /**
   * Test of isLimited method, of class LoopVariable.
   */
  @Test
  public void testIsLimited() {
    LoopVariable variable = LoopVariable.get();
    variable.setInfiniteLoopPermitted();
    assertThat(variable.isLimited(), is(false));

    //Check that we can turn it off and on at will.
    variable.setInfiniteLoopPermitted(false);
    assertThat(variable.isLimited(), is(true));
    variable.setInfiniteLoopPermitted(true);
    assertThat(variable.isLimited(), is(false));
  }

  /**
   * Test of maxAttemptsAllowed method, of class LoopVariable.
   */
  @Test
  public void testMaxAttemptsAllowed() {
    LoopVariable instance = LoopVariable.get();
    int defaultValue = LoopVariable.DEFAULT_LIMIT;
    int result = instance.maxAttemptsAllowed();
    assertThat(result, is(defaultValue));
    final int newMax = 2000;
    instance.setMaxAttemptsAllowed(newMax);
    assertThat(instance.maxAttemptsAllowed(), is(newMax));
    while (instance.attempt()) {
      // do nothing
    }
    assertThat(instance.attempts(), is(newMax));
  }

  /**
   * Test of getIndex method, of class LoopVariable.
   */
  @Test
  public void testGetIndex() {
    LoopVariable instance = LoopVariable.get();
    int defaultValue = 0;
    int result = instance.index();
    assertThat(result, is(defaultValue));
    while (instance.attempt()) {
      instance.incrementIndex();
    }
    assertThat(instance.index(), is(LoopVariable.DEFAULT_LIMIT));
  }

  /**
   * Test of incrementIndex method, of class LoopVariable.
   */
  @Test
  public void testIncrementIndex() {
    LoopVariable instance = LoopVariable.get();
    int defaultValue = 0;
    assertThat(instance.index(), is(defaultValue));
    instance.incrementIndex();
    assertThat(instance.index(), is(defaultValue + 1));
    instance.incrementIndex();
    assertThat(instance.index(), is(defaultValue + 2));
  }

  /**
   * Test of getEndTime method, of class LoopVariable.
   */
  @Test
  public void testGetEndTime() {
    LoopVariable variable = LoopVariable.get();
    Instant result = variable.getEndTime();
    assertThat(result, nullValue());
    variable.attempt();
    assertThat(variable.getEndTime(), nullValue());
    var before = Instant.now();
    // some mucking about to make time pass
    TimeOut.of(Duration.ofMillis(10));
    variable.stopTimer();
    // more mucking about
    TimeOut.of(Duration.ofMillis(10));
    var after = Instant.now();
    assertThat(variable.getEndTime(), is(not(nullValue(Instant.class))));
    assertThat(variable.getEndTime().isAfter(before), is(true));
    assertThat(variable.getEndTime().isBefore(after), is(true));
  }

  /**
   * Test of addTestResult method, of class LoopVariable.
   */
  @Test
  public void testAddTestResult() {
    System.out.println("addTestResult");
    LoopVariable variable = LoopVariable.get();
    assertThat(variable.testResults.size(), is(0));
    variable.addTestResult(true);
    variable.incrementIndex();
    variable.addTestResult(true);
    variable.incrementIndex();
    variable.addTestResult(false);
    assertThat(variable.testResults.size(), is(3));
    assertThat(variable.testResults.get(0), is(true));
    assertThat(variable.testResults.get(1), is(true));
    assertThat(variable.testResults.get(2), is(false));
  }

  /**
   * Test of isAllTestsSuccessful method, of class LoopVariable.
   */
  @Test
  public void testIsAllTestsSuccessful() {
    LoopVariable variable = LoopVariable.get();
    assertThat(variable.isAllTestsSuccessful(), is(true));
    variable.addTestResult(true);
    assertThat(variable.isAllTestsSuccessful(), is(true));
    variable.addTestResult(false);
    assertThat(variable.isAllTestsSuccessful(), is(false));
  }

  /**
   * Test of isSomeTestsSuccessful method, of class LoopVariable.
   */
  @Test
  public void testIsSomeTestsSuccessful() {
    LoopVariable variable = LoopVariable.get();
    assertThat(variable.isSomeTestsSuccessful(), is(false));
    variable.addTestResult(true);
    assertThat(variable.isSomeTestsSuccessful(), is(true));
    variable.addTestResult(false);
    assertThat(variable.isSomeTestsSuccessful(), is(true));
  }

  /**
   * Test of isAllTestsFailed method, of class LoopVariable.
   */
  @Test
  public void testIsAllTestsFailed() {
    LoopVariable variable = LoopVariable.get();
    assertThat(variable.isAllTestsFailed(), is(true));
    variable.addTestResult(false);
    assertThat(variable.isAllTestsFailed(), is(true));
    variable.addTestResult(true);
    assertThat(variable.isAllTestsFailed(), is(false));

  }

  /**
   * Test of isSomeTestsFailed method, of class LoopVariable.
   */
  @Test
  public void testIsSomeTestsFailed() {
    LoopVariable variable = LoopVariable.get();
    assertThat(variable.isSomeTestsFailed(), is(false));
    variable.addTestResult(false);
    assertThat(variable.isSomeTestsFailed(), is(true));
    variable.addTestResult(true);
    assertThat(variable.isSomeTestsFailed(), is(true));
  }

  /**
   * Test of stopTimer method, of class LoopVariable.
   */
  @Test
  public void testStopTimer() {
    LoopVariable variable = LoopVariable.get();
    Instant result = variable.getEndTime();
    assertThat(result, nullValue());
    variable.attempt();
    assertThat(variable.getEndTime(), nullValue());
    var before = Instant.now();
    // some mucking about to make time pass
    TimeOut.of(Duration.ofMillis(10));
    variable.stopTimer();
    // more mucking about
    TimeOut.of(Duration.ofMillis(10));
    var after = Instant.now();
    assertThat(variable.getEndTime(), is(not(nullValue(Instant.class))));
    assertThat(variable.getEndTime().isAfter(before), is(true));
    assertThat(variable.getEndTime().isBefore(after), is(true));
  }

  /**
   * Test of failed method, of class LoopVariable.
   */
  @Test
  public void testFailed() {
    LoopVariable variable = LoopVariable.get();
    assertThat(variable.hasFailed(), is(false));
    variable.failed();
    assertThat(variable.hasFailed(), is(true));
  }

  /**
   * Test of setTimeout method, of class LoopVariable.
   */
  @Test
  public void testSetTimeout_Duration() {
    Duration limit = Duration.ofMillis(50);
    LoopVariable variable = LoopVariable.get();
    variable.setTimeout(limit);
    variable.attempt();
    assertThat(variable.getStopWatch().getTimeout(), is(variable.getStartTime().plus(limit)));
  }

  /**
   * Test of setTimeout method, of class LoopVariable.
   */
  @Test
  public void testSetTimeout_Instant() {
    Instant limit = Instant.now().plus(Duration.ofMillis(50));
    LoopVariable variable = LoopVariable.get();
    variable.setTimeout(limit);
    variable.attempt();
    assertThat(variable.getStopWatch().getTimeout(), is(limit));
  }

  /**
   * Test of getStopWatch method, of class LoopVariable.
   */
  @Test
  public void testGetStopWatch() {
    LoopVariable variable = LoopVariable.get();
    StopWatch stopWatch = variable.getStopWatch();
    assertThat(stopWatch.startTime(), nullValue());
    assertThat(stopWatch.endTime(), nullValue());
    variable.attempt();
    assertThat(stopWatch.startTime(), not(nullValue()));
    assertThat(stopWatch.endTime(), nullValue());
    variable.stopTimer();
    assertThat(stopWatch.startTime(), not(nullValue()));
    assertThat(stopWatch.endTime(), not(nullValue()));
  }

  /**
   * Test of hasFailed method, of class LoopVariable.
   */
  @Test
  public void testHasFailed() {
    LoopVariable variable = LoopVariable.get();
    assertThat(variable.hasFailed(), is(false));
    variable.attempt();
    assertThat(variable.hasFailed(), is(false));
    variable.done();
    assertThat(variable.hasFailed(), is(false));
    variable.failed();
    assertThat(variable.hasFailed(), is(true));
  }

  /**
   * Test of hasSucceeded method, of class LoopVariable.
   */
  @Test
  public void testHasSucceeded() {
    LoopVariable variable = LoopVariable.get();
    assertThat(variable.hasSucceeded(), is(false));
    variable.attempt();
    assertThat(variable.hasSucceeded(), is(false));
    variable.addTestResult(true);
    assertThat(variable.hasSucceeded(), is(true));
    variable.addTestResult(false);
    assertThat(variable.hasSucceeded(), is(true));
    variable.failed();
    assertThat(variable.hasSucceeded(), is(true));
  }

  /**
   * Test of failedWithException method, of class LoopVariable.
   */
  @Test
  public void testFailedWithException() {
    LoopVariable variable = LoopVariable.get();
    assertThat(variable.hasFailed(), is(false));
    assertThat(variable.getFirstException(), nullValue());
    variable.failedWithException(new NullPointerException());
    assertThat(variable.hasFailed(), is(true));
    assertThat(variable.getFirstException(), instanceOf(NullPointerException.class));
    assertThat(variable.getLastException(), instanceOf(NullPointerException.class));
  }

  /**
   * Test of logException method, of class LoopVariable.
   */
  @Test
  public void testLogException() {
    LoopVariable variable = LoopVariable.get();
    assertThat(variable.hasFailed(), is(false));
    assertThat(variable.getFirstException(), nullValue());
    variable.logException(new NullPointerException());
    assertThat(variable.getFirstException(), instanceOf(NullPointerException.class));
    assertThat(variable.getLastException(), instanceOf(NullPointerException.class));
    variable.logException(new IOException());
    assertThat(variable.getFirstException(), instanceOf(NullPointerException.class));
    assertThat(variable.getLastException(), instanceOf(IOException.class));
  }

  /**
   * Test of getLastException method, of class LoopVariable.
   */
  @Test
  public void testGetLastException() {
    LoopVariable variable = LoopVariable.get();
    assertThat(variable.hasFailed(), is(false));
    assertThat(variable.getFirstException(), nullValue());
    variable.logException(new NullPointerException());
    assertThat(variable.getFirstException(), instanceOf(NullPointerException.class));
    assertThat(variable.getLastException(), instanceOf(NullPointerException.class));
    variable.logException(new IOException());
    assertThat(variable.getFirstException(), instanceOf(NullPointerException.class));
    assertThat(variable.getLastException(), instanceOf(IOException.class));
  }

  /**
   * Test of getFirstException method, of class LoopVariable.
   */
  @Test
  public void testGetFirstException() {
    LoopVariable variable = LoopVariable.get();
    assertThat(variable.hasFailed(), is(false));
    assertThat(variable.getFirstException(), nullValue());
    variable.logException(new NullPointerException());
    assertThat(variable.getFirstException(), instanceOf(NullPointerException.class));
    assertThat(variable.getLastException(), instanceOf(NullPointerException.class));
    variable.logException(new IOException());
    assertThat(variable.getFirstException(), instanceOf(NullPointerException.class));
    assertThat(variable.getLastException(), instanceOf(IOException.class));
  }

}
