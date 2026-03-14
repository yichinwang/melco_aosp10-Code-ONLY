/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

import static java.nio.file.StandardWatchEventKinds.ENTRY_CREATE;
import static java.nio.file.StandardWatchEventKinds.ENTRY_DELETE;
import static java.nio.file.StandardWatchEventKinds.ENTRY_MODIFY;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

public abstract class FileObserver {
    public static final int ACCESS = 1;
    public static final int MODIFY = 2;
    public static final int ATTRIB = 4;
    public static final int CLOSE_WRITE = 8;
    public static final int CLOSE_NOWRITE = 16;
    public static final int OPEN = 32;
    public static final int MOVED_FROM = 64;
    public static final int MOVED_TO = 128;
    public static final int CREATE = 256;
    public static final int DELETE = 512;
    public static final int DELETE_SELF = 1024;
    public static final int MOVE_SELF = 2048;
    public static final int ALL_EVENTS = 4095;
    private final int mMask;
    private boolean mRun = false;
    private boolean mRegistered = false;
    private WatchService mWatcher;
    private Map<WatchKey, Path> mWatchKeyPathMap;
    private final Thread mObservingThread = new Thread(this::processEvents);

    protected FileObserver(String path) {
        throw new UnsupportedOperationException();
    }

    protected FileObserver(@NonNull File file) {
        throw new UnsupportedOperationException();
    }

    protected FileObserver(@NonNull List<File> files) {
        throw new UnsupportedOperationException();
    }

    protected FileObserver(@NonNull List<File> files, int mask) {
        throw new UnsupportedOperationException();
    }

    protected FileObserver(String path, int mask) {
        this(new File(path), mask);
    }

    protected FileObserver(@NonNull File file, int mask) {
        mMask = mask;
        try {
            mWatcher = FileSystems.getDefault().newWatchService();
            if (mWatcher != null) {
                mWatchKeyPathMap = new HashMap<>();
                registerTree(mWatcher, file.toPath());
                mRegistered = true;
            }
        } catch (IOException | NullPointerException e) {
            mRegistered = false;
        }
    }

    public void startWatching() {
        if (mRegistered) {
            mRun = true;
            mObservingThread.start();
        }
    }

    public void stopWatching() {
        mRun = false;
        mObservingThread.interrupt();
        if (mWatcher != null) {
            try {
                mWatcher.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public abstract void onEvent(int event, @Nullable String path);

    private void registerTree(@NonNull WatchService watchService, @NonNull Path start)
            throws IOException {
        Objects.requireNonNull(watchService);
        Objects.requireNonNull(start);
        Files.walkFileTree(
                start,
                new SimpleFileVisitor<Path>() {
                    @Override
                    public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                        try {
                            WatchKey key =
                                    dir.register(
                                            watchService, ENTRY_CREATE, ENTRY_MODIFY, ENTRY_DELETE);
                            mWatchKeyPathMap.put(key, dir);
                        } catch (IOException e) {
                            mRegistered = false;
                        }
                        return FileVisitResult.CONTINUE;
                    }
                });
    }

    private void processEvents() {
        while (mRun) {
            WatchKey key;
            try {
                key = mWatcher.poll(500L, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                break;
            }
            if (key != null) {
                for (WatchEvent<?> event : key.pollEvents()) {
                    WatchEvent.Kind<?> kind = event.kind();
                    Path eventPath = (Path) event.context();
                    Path child = mWatchKeyPathMap.get(key).resolve(eventPath);

                    onEvent(kind, child);

                    if (kind == ENTRY_CREATE && Files.isDirectory(child)) {
                        try {
                            registerTree(mWatcher, child);
                        } catch (IOException e) {
                            break;
                        }
                    }
                }

                boolean valid = key.reset();
                if (!valid) {
                    mWatchKeyPathMap.remove(key);
                    if (mWatchKeyPathMap.isEmpty()) {
                        break;
                    }
                }
            }
        }
    }

    private void onEvent(WatchEvent.Kind<?> event, Path path) {
        if ((event == ENTRY_CREATE) && ((mMask & CREATE) > 0)) {
            onEvent(CREATE, path.toString());
        } else if ((event == ENTRY_MODIFY) && ((mMask & (MODIFY | CLOSE_WRITE)) > 0)) {
            onEvent(MODIFY, path.toString());
        } else if ((event == ENTRY_DELETE) && ((mMask & (DELETE | DELETE_SELF)) > 0)) {
            onEvent(DELETE, path.toString());
        }
    }
}
