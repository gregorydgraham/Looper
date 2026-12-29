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
import java.time.Instant;
import java.util.function.Supplier;

/**
 * A class to manage timing.
 *
 * @author gregorygraham
 */
public class StopWatch implements Cloneable {

  private Instant startTime = Instant.now();
  private Instant endTime = null;
  private Instant timeOutInstant = null;
  private Duration timeOutDuration;

  StopWatch() {
  }

  /**
   * Creates and starts a new StopWatch.
   *
   * @return a new running StopWatch.
   */
  public static StopWatch stopwatch() {
    return new StopWatch();
  }

  /**
   * Creates a new StopWatch and starts it.
   *
   * <p>
   * Started is the default state of StopWatch so this just returns a new StopWatch.</p>
   *
   * @return a new stopped StopWatch.
   */
  public static StopWatch started() {
    return new StopWatch();
  }

  /**
   * Creates a new StopWatch but does not start it.
   *
   * @return a new stopped StopWatch.
   */
  public static StopWatch unstarted() {
    StopWatch unstarted = new StopWatch();
    unstarted.startTime = null;
    return unstarted;
  }

  /**
   * Tell the StopWatch to record an end time.
   */
  public void end() {
    if (endTime == null) {
      endTime = Instant.now();
    }
  }

  private void end(Instant now) {
    if (endTime == null) {
      endTime = now;
    }
  }

  /**
   * Tell the StopWatch to record an end time.
   */
  public void stop() {
    end();
  }

  /**
   * Tell the StopWatch timeout at the specified instant.
   *
   * <p>
   * A timed out StopWatch will always return true when {@link #timedOut() } is called.</p>
   *
   * @param timeout the Instant to time out at.
   */
  public void setTimeout(Instant timeout) {
    timeOutInstant = timeout;
    if (startTime != null) {
      timeOutDuration = startTime.until(timeOutInstant);
    }
  }

  /**
   * Tell the StopWatch timeout at the specified instant.
   *
   * <p>
   * A timed out StopWatch will always return true when {@link #timedOut() } is called.</p>
   *
   * @param timeout the Duration for the StopWatch to persist for.
   */
  public void setTimeout(Duration timeout) {
    timeOutDuration = timeout;
    if (startTime != null) {
      timeOutInstant = startTime.plus(timeOutDuration);
    }
  }

  /**
   * The current duration in milliseconds.
   *
   * @return the elapsed time in milliseconds
   */
  public long splitTime() {
    return Instant.now().toEpochMilli() - startTime.toEpochMilli();
  }

  /**
   * The current duration in milliseconds.
   *
   * @return the elapsed time in milliseconds
   */
  public long lapTime() {
    return splitTime();
  }

  /**
   * The entire, or split time, duration in as a Duration.
   *
   * @return the elapsed time.
   */
  public Duration duration() {
    Duration duration = Duration.ZERO;
    if (startTime != null) {
      if (endTime != null) {
        duration = startTime.until(endTime);
      } else {
        duration = startTime.until(Instant.now());
      }
    }
    return duration;
  }

  /**
   * Restart the StopWatch with no end time and a start time of now.
   *
   */
  public void restart() {
    endTime = null;
    startTime = Instant.now();
  }

  /**
   * stop the StopWatch with no end time and no start time.
   *
   */
  protected void blank() {
    endTime = null;
    startTime = null;
  }

  /**
   * Use this StopWatch to time a particular operation.
   *
   * @param <RESULT> the type of result of the operation
   * @param operation the operation that is to be timed.
   * @return the result of the operation.
   */
  public <RESULT> RESULT time(Supplier<RESULT> operation) {
    restart();
    RESULT result = operation.get();
    stop();
    return result;
  }

  /**
   * Use this StopWatch to time a particular operation.
   *
   * @param operation the operation that is to be timed.
   */
  public void time(Runnable operation) {
    restart();
    operation.run();
    stop();
  }

  /**
   * Use this StopWatch to time a particular operation.
   *
   * @param <RESULT> the class that will be returned by the operation
   * @param operation the operation that is to be timed.
   * @return the StopWatch that timed the operation
   */
  public static <RESULT> WithResult<RESULT> timer(Supplier<RESULT> operation) {
    WithResult<RESULT> stop = new WithResult<RESULT>();
    RESULT result = operation.get();
    stop.stop();
    stop.setResult(result);
    return stop;
  }

  /**
   * Use this StopWatch to time a particular operation.
   *
   * @param operation the operation that is to be timed.
   * @return the StopWatch that timed the operation
   */
  public static StopWatch timed(Runnable operation) {
    StopWatch stop = StopWatch.started();
    operation.run();
    stop.stop();
    return stop;
  }

  /**
   * Returns the time at which this StopWatch started.
   *
   * @return the StopWatch start time
   */
  public Instant startTime() {
    return startTime;
  }

  /**
   * Returns the time at which this StopWatch was stopped.
   *
   * @return the StopWatch end time
   */
  public Instant endTime() {
    return endTime;
  }

  /**
   * If a timeout has been set with {@link #setTimeout(java.time.Duration) } or {@link #setTimeout(java.time.Instant) },
   * and the timeout has been exceeded, this method will return {@link TimeOut#TimedOut}.
   *
   * <p>
   * Otherwise it will return {@link TimeOut#StillGood} or {@link TimeOut#NotLimited}.</p>
   *
   * <p>
   * us <code>myTimer.timedOut().hasTimedOut()</code> to easily check for a timeout.</p>
   *
   * @return a TimeOut value representing the current time out status including {@link TimeOut#NotLimited}
   */
  public TimeOut timedOut() {
    if (timeOutInstant == null) {
      return TimeOut.NotLimited;
    }
    final Instant now = Instant.now();
    final boolean timedOut = now.isAfter(timeOutInstant);
    if (timedOut) {
      end(now);
    }
    return timedOut ? TimeOut.TimedOut : TimeOut.StillGood;
  }

  /**
   * Copy this StopWatch.
   *
   * @return a new StopWatch based on the original object.
   */
  public StopWatch copy() {
    try {
      return clone();
    } catch (CloneNotSupportedException ex) {
      StopWatch copy = new StopWatch();
      copy.endTime = this.endTime;
      copy.startTime = this.startTime;
      copy.timeOutDuration = this.timeOutDuration;
      copy.timeOutInstant = this.timeOutInstant;
      return copy;
    }
  }

  @Override
  public StopWatch clone() throws CloneNotSupportedException {
    return (StopWatch) super.clone();
  }

  /**
   * Starts the StopWatch.
   *
   * <p>
   * Only required for unstarted StopWatches and changes nothig if the StopWatch is already running.</p>
   */
  protected void start() {
    if (startTime == null) {
      startTime = Instant.now();
      if (timeOutDuration != null && timeOutInstant == null) {
        timeOutInstant = startTime.plus(timeOutDuration);
      }
    }
  }

  /**
   * Return the instant set to be the time out instant.
   * <p>
   * This value may have been calculated from the start time and the time out duration.</p>
   *
   * @return the time out Instant
   */
  public Instant getTimeout() {
    return timeOutInstant;
  }

  /**
   * A version of StopWatch that can contain the result of an operation.
   *
   * <p>
   * Use it via the {@link StopWatch#timer(java.util.function.Supplier) } method.</p>
   *
   * @param <T> the class of the operations result.
   */
  public static class WithResult<T> extends StopWatch {

    private T result;

    private WithResult() {
    }

    private void setResult(T value) {
      result = value;
    }

    /**
     * Returns the results of the operation.
     * 
     * @return the result of the operation.
     */
    public T getResult() {
      return result;
    }
  }

}
