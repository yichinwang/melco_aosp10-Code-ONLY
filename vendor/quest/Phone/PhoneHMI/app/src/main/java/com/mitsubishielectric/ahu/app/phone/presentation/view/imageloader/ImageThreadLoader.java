/**
 * @file      ImageThreadLoader.java
 * @brief     Lazy image loading class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Nikhil Raj
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view.imageloader;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.Thread.State;
import java.lang.ref.SoftReference;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

public class ImageThreadLoader {

    /**
     * Static instance of ImageThreadLoader.
     */
    private static ImageThreadLoader sInstance = null;

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Field used to store cache images
     */
    private final ConcurrentHashMap<Integer, SoftReference<ImageBitmap>> mCache = new ConcurrentHashMap<>();

    /**
     * Field used to store Image loading requests as queue
     */
    private final ArrayList<ImageQueueItem> mQueue = new ArrayList<ImageQueueItem>();

    /**
     * Handler to send back callbacks to UI thread
     */
    private final Handler mMainHandler = new Handler(Looper.getMainLooper());

    /**
     * Background thread instance to load images
     */
    private Thread mImageThread;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Runnable instance for image loading
     */
    private QueueRunnable mQueueRunnable = new QueueRunnable();

    /**
     * Enum represents image loading status
     */
    public enum ImageLoadingStatus {
        CACHED, SUCCESS
    }

    /**
     * @brief Creates a new instance of the ImageThreadLoader
     */
    private ImageThreadLoader() {
        mImageThread = new Thread(mQueueRunnable);
    }

    /**
     * @brief Method used for singleton class creation.
     */
    public static ImageThreadLoader getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new ImageThreadLoader();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to set context
     * @param context context
     */
    public void setContext(Context context) {
        TraceLog.entryLog();
        this.mContext = context;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset all tasks and caches
     * @param includeCache : boolean to check whether cache to be cleared or not
     */
    public void clearTasks(boolean includeCache) {
        TraceLog.entryLog();
        mQueue.clear();
        // CACDF-128383 : On Switching Module,to clear image caches
        if (includeCache) {
            clearImageCache();
        }

        if (mImageThread != null) {
            try {
                mImageThread.interrupt();
            } catch (SecurityException securityException) {
                TraceLog.exceptionLog("ImageLoader Exception", securityException);
                sLogUtility.error(PhoneHmiLogIds.IMG_LOADER_SECURITY_EXCEPTION, securityException.getMessage());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clear image caches
     */
    public void clearImageCache() {
        TraceLog.entryLog();
        mCache.clear();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset context and imageloader instance
     */
    public void resetImageLoader() {
        TraceLog.entryLog();
        mContext = null;
        sInstance = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Runnable instance to execute the image loading queue
     */
    private class QueueRunnable implements Runnable {
        public void run() {
            synchronized (this) {
                while (mQueue.size() > PhoneHmiConstants.DEFAULT_ZERO) {
                    final ImageQueueItem item = mQueue.remove(PhoneHmiConstants.DEFAULT_ZERO);
                    mMainHandler.post(() -> {
                        if (item != null) {
                            if (mCache.containsKey(item.getContactId())
                                    && mCache.get(item.getContactId()) != null
                                    && mCache.get(item.getContactId()).get() != null
                                    && mCache.get(item.getContactId()).get().getImageBitmap() != null) {
                                SoftReference<ImageBitmap> imageCache = mCache.get(item.getContactId());
                                if (item.getListener() != null && imageCache != null) {
                                    item.getListener().imageLoaded(item.getContactId(), item.getPosition(),
                                            ImageLoadingStatus.CACHED, imageCache.get().getImageBitmap());
                                }
                            } else {
                                final Bitmap bmp = PhoneUtilities.getContactImage(mContext, item.getContactId());
                                ImageBitmap imageBitmap = new ImageBitmap(bmp);
                                mCache.put(item.getContactId(), new SoftReference<>(imageBitmap));
                                if (item.getListener() != null) {
                                    item.getListener().imageLoaded(item.getContactId(), item.getPosition(),
                                            ImageLoadingStatus.SUCCESS, bmp);
                                }
                            }
                        }
                    });
                }
            }
        }
    }

    /**
     * @brief Method to load image as asynchronous
     * @param contactId ContactId
     * @param position position of the list item
     * @param listener  The listener class to call when the image is loaded
     */
    public void loadImage(int contactId, int position, ImageLoadedListener listener) {
        TraceLog.entryLog();
        ImageQueueItem item = new ImageQueueItem(contactId, position, listener);
        mQueue.add(item);
        //CACDF-97753 : Checking whether the thread is started or not, if not, then start.
        // If its terminated, then creating a new thread
        if (mImageThread.getState() == State.NEW) {
            mImageThread.start();
        } else if (mImageThread.getState() == State.TERMINATED) {
            mImageThread = new Thread(mQueueRunnable);
            mImageThread.start();
        } else {
            // Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get cached contact image
     * @param contactId : contact Id to get cached contact image
     * @return Bitmap : Cached Image bitmap associated with contactId
     */
    @Nullable
    public Bitmap getBitmap(int contactId) {
        TraceLog.entryLog();
        Bitmap bitmap = null;
        if (mCache.containsKey(contactId)) {
            SoftReference<ImageBitmap> reference = mCache.get(contactId);
            if (reference != null && reference.get() != null && reference.get().getImageBitmap() != null) {
                bitmap = reference.get().getImageBitmap();
            }
        }
        TraceLog.exitLog();
        return bitmap;
    }
}