package com.google.android.projection.logging;

import static android.util.Log.DEBUG;
import static android.util.Log.ERROR;
import static android.util.Log.INFO;
import static android.util.Log.VERBOSE;
import static android.util.Log.WARN;

import androidx.annotation.GuardedBy;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Wraps standard Android logging to provide additional functionality.
 *
 * <p>In particular it provides {@link #dumpRecentLogs(PrintWriter)} to access to the most recent
 * logs. It also keeps warning and error logs entries in separate ring buffer.
 */
public class Log {
  // Maximum number of all logs entries that will be kept in the ring buffer.
  @VisibleForTesting static final int MAX_LOGS_ENTRIES = 100;

  // Maximum number of error and warning logs entries.
  private static final int MAX_ERROR_LOGS_ENTRIES = 10;

  private static final Log INSTANCE = new Log();

  private final Object lock = new Object();

  @GuardedBy("lock")
  private final ArrayDeque<LogEntry> stdLogBuffer = new ArrayDeque<>();

  @GuardedBy("lock")
  private final ArrayDeque<LogEntry> errLogBuffer = new ArrayDeque<>();

  private Log() {}

  public static void v(String tag, String msg) {
    addLog(VERBOSE, tag, msg);
  }

  public static void d(String tag, String msg) {
    addLog(DEBUG, tag, msg);
  }

  public static void i(String tag, String msg) {
    addLog(INFO, tag, msg);
  }

  public static void w(String tag, String msg) {
    addLog(WARN, tag, msg);
  }

  public static void w(String tag, String msg, Throwable tr) {
    addLog(WARN, tag, msg, tr);
  }

  public static void e(String tag, String msg) {
    addLog(ERROR, tag, msg);
  }

  public static void e(String tag, String msg, Throwable tr) {
    addLog(ERROR, tag, msg, tr);
  }

  public static void dumpRecentLogs(PrintWriter writer) {
    getInstance().internalDumpRecentLogs(writer);
  }

  private static void addLog(int severity, String tag, String message) {
    addLog(severity, tag, message, null /* exception */);
  }

  private static void addLog(
      int severity, String tag, String message, @Nullable Throwable exception) {
    getInstance().addLogEntry(LogEntry.create(severity, tag, message, exception));
  }

  private static Log getInstance() {
    return INSTANCE;
  }

  private void addLogEntry(LogEntry entry) {
    toLogcat(entry);

    synchronized (lock) {
      addLogEntryToRingBuffer(entry, stdLogBuffer, MAX_LOGS_ENTRIES);
      if (entry.severity >= WARN) {
        addLogEntryToRingBuffer(entry, errLogBuffer, MAX_ERROR_LOGS_ENTRIES);
      }
    }
  }

  private static void addLogEntryToRingBuffer(
      LogEntry entry, ArrayDeque<LogEntry> buffer, int maxSize) {
    while (buffer.size() >= maxSize) {
      buffer.removeFirst();
    }
    buffer.addLast(entry);
  }

  private void internalDumpRecentLogs(PrintWriter writer) {
    List<LogEntry> stdBuff;
    List<LogEntry> errBuff;
    synchronized (lock) {
      stdBuff = new ArrayList<>(stdLogBuffer);
      errBuff = new ArrayList<>(errLogBuffer);
    }
    writer.println();
    writer.println("*** Recent Logs: warnings and errors ***");
    internalDumpRecentLogs(writer, errBuff);
    writer.println();
    writer.println("*** Recent Logs: all ***");
    internalDumpRecentLogs(writer, stdBuff);
  }

  private static void internalDumpRecentLogs(PrintWriter writer, List<LogEntry> buffer) {
    for (LogEntry entry : buffer) {
      String time =
          new SimpleDateFormat("MM:dd HH:mm:ss.SSS", Locale.US).format(new Date(entry.timestamp));
      // Highlight the main thread with 'main' string
      String thread = entry.mainThread ? " main" : " " + entry.threadId;
      String severity = severityToString(entry.severity);
      String msg =
          entry.exception == null
              ? entry.message
              : entry.message + '\n' + android.util.Log.getStackTraceString(entry.exception);
      writer.println(time + thread + " " + severity + " " + entry.tag + ": " + msg);
    }
  }

  private static String severityToString(int severity) {
    switch (severity) {
      case VERBOSE:
        return "V";
      case DEBUG:
        return "D";
      case INFO:
        return "I";
      case WARN:
        return "W";
      case ERROR:
        return "E";
      default:
        throw new IllegalArgumentException("Unexpected severity: " + severity);
    }
  }

  private static void toLogcat(LogEntry entry) {
    switch (entry.severity) {
      case VERBOSE:
        android.util.Log.v(entry.tag, entry.message);
        break;
      case DEBUG:
        android.util.Log.d(entry.tag, entry.message);
        break;
      case INFO:
        android.util.Log.i(entry.tag, entry.message);
        break;
      case WARN:
        if (entry.exception == null) {
          android.util.Log.w(entry.tag, entry.message);
        } else {
          android.util.Log.w(entry.tag, entry.message, entry.exception);
        }
        break;
      case ERROR:
        if (entry.exception == null) {
          android.util.Log.e(entry.tag, entry.message);
        } else {
          android.util.Log.e(entry.tag, entry.message, entry.exception);
        }
        break;
      default:
        throw new IllegalArgumentException("Unexpected severity: " + entry.severity);
    }
  }

  private static class LogEntry {
    final long timestamp;
    final int severity;
    final String tag;
    final String message;
    final long threadId;
    final boolean mainThread;
    @Nullable final Throwable exception;

    LogEntry(
        long timestamp,
        int severity,
        String tag,
        String message,
        long threadId,
        boolean isMainThread,
        @Nullable Throwable ex) {
      this.timestamp = timestamp;
      this.severity = severity;
      this.tag = tag;
      this.message = message;
      this.threadId = threadId;
      this.mainThread = isMainThread;
      this.exception = ex;
    }

    static LogEntry create(
        int severity, String tag, String message, @Nullable Throwable exception) {
      int tid = android.os.Process.myTid();
      int pid = android.os.Process.myPid();

      return new LogEntry(new Date().getTime(), severity, tag, message, tid, tid == pid, exception);
    }
  }
}
