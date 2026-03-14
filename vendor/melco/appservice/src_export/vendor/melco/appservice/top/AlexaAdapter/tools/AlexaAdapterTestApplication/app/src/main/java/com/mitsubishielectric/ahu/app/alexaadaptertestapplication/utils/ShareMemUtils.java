/**
 * @file       ShareMemUtils.java
 * @brief      Utils class for shared memory operations.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Vivek Mampilly.
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Process;
import android.os.SharedMemory;
import android.system.ErrnoException;
import android.system.OsConstants;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.R;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.ImageType;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.HashMap;

public class ShareMemUtils {
    /**
     * Tag string for log.
     */
    private static final String TAG = ShareMemUtils.class.getSimpleName();
    /**
     * Variable to hold static instance.
     */
    private static ShareMemUtils sInstance;
    private final Handler mUpdateHandler;
    /**
     * Hashmap to hold SharedMemory instances of logo and cover art.
     */
    private final HashMap<ImageType, SharedMemory> mSharedMemoryMap = new HashMap<>();

    private ShareMemUtils() {
        HandlerThread workerThread = new HandlerThread("thread",
                Process.THREAD_PRIORITY_BACKGROUND);
        workerThread.start();
        mUpdateHandler = new Handler(workerThread.getLooper());
    }

    /**
     * @brief  Method to get ShareMemUtils instance.
     * @return returns instance of ShareMemUtils.
     */
    public static synchronized ShareMemUtils getInstance() {
        if (sInstance == null) {
            sInstance = new ShareMemUtils();
        }
        return sInstance;
    }

    /**
     * @brief Method to write MSPLogo according to provided action.
     * @param action : 0 for image not available. 1 for image available.
     */
    public void writeMspLogo(final Context context, final int action,
                             final ISharedMemoryUpdateCallback callback) {
        Runnable runnable = () -> {
            callback.onMspLogoUpdated(false);
            try {
                if (action == 0) {
                    writeBitMap(context, mSharedMemoryMap.get(ImageType.MSP_LOGO_DAY),
                            0);
                    writeBitMap(context, mSharedMemoryMap.get(ImageType.MSP_LOGO_NIGHT),
                            0);
                } else if (action == 1) {
                    writeBitMap(context, mSharedMemoryMap.get(ImageType.MSP_LOGO_DAY),
                            R.drawable.music_logo);
                    writeBitMap(context, mSharedMemoryMap.get(ImageType.MSP_LOGO_NIGHT),
                            R.drawable.music_logo_dark);
                } else if (action == 2) {
                    writeBitMap(context, mSharedMemoryMap.get(ImageType.MSP_LOGO_DAY),
                            -1);
                    writeBitMap(context, mSharedMemoryMap.get(ImageType.MSP_LOGO_NIGHT),
                            -1);
                } else {
                    //AlexaAdapterLog.log(TAG, "writeMspLogo : Unhandled case");
                }
            } catch (ErrnoException e) {
                //AlexaAdapterLog.log(TAG, "writeMspLogo : ErrnoException");
            } catch (IOException e) {
                //AlexaAdapterLog.log(TAG, "writeMspLogo : IOException");
            }
            callback.onMspLogoUpdated(true);
        };
        mUpdateHandler.post(runnable);
    }

    /**
     * @brief Method to write cover art according to provided action.
     * @param action : 0 for image not available. 1 for image available.
     */
    public void writeCoverArt(final Context context, final int action,
                              final ISharedMemoryUpdateCallback callback) {
        Runnable runnable = () -> {
            callback.onCoverArtUpdated(false);
            try {
                if (action == 0) {
                    writeBitMap(context, mSharedMemoryMap.get(ImageType.COVER_ART),
                            0);
                } else if (action == 1) {
                    writeBitMap(context, mSharedMemoryMap.get(ImageType.COVER_ART),
                            R.drawable.music_cover_art);
                } else if (action == 2) {
                    writeBitMap(context, mSharedMemoryMap.get(ImageType.COVER_ART),
                            -1);
                } else {
                    //AlexaAdapterLog.log(TAG, "writeCoverArt : Unhandled case");
                }
            } catch (ErrnoException e) {
                //AlexaAdapterLog.log(TAG, "writeCoverArt : ErrnoException");
            } catch (IOException e) {
                //AlexaAdapterLog.log(TAG, "writeCoverArt : IOException");
            }
            callback.onCoverArtUpdated(true);
        };
        mUpdateHandler.post(runnable);
    }

    /**
     * @brief  Method to get MspLogo.
     * @return Returns image bitmap.
     */
    public Bitmap getMspLogo(SharedMemory sharedMemory) throws ErrnoException {
        return readFromSharedMemory(sharedMemory);
    }

    /**
     * @brief  Method to get Cover art.
     * @return Returns image bitmap.
     */
    public Bitmap getCoverArt(SharedMemory sharedMemory) throws ErrnoException {
        return readFromSharedMemory(sharedMemory);
    }

    /**
     * @brief  Method to write bitmap to shared memory.
     * @param context  : Resources instance.
     * @param sharedMemory : SharedMemory instance.
     * @param resourceId : image file name.
     */
    private void writeBitMap(Context context, SharedMemory sharedMemory,
                             int resourceId) throws IOException, ErrnoException {
        if (sharedMemory != null) {
            InputStream file = null;
            if (resourceId > 0) {
                file = getInputStreamFromBitmap(context.getResources(), resourceId);
            } else if (resourceId == -1) {
                file = getCacheFileMemory(context);
            }
            ByteBuffer buffer;
            sharedMemory.setProtect(OsConstants.PROT_READ | OsConstants.PROT_WRITE);
            buffer = sharedMemory.mapReadWrite();
            if (file != null) {
                int fileSize = file.available();
                if (fileSize != 0 && fileSize <= buffer.capacity()) {
                    while (true) {
                        int b = file.read();
                        if (b == -1) {
                            break;
                        }
                        buffer.put((byte) b);
                    }
                } else {
                    for (int i = 0; i < buffer.capacity(); i++) {
                        buffer.put(i, (byte) 0);
                    }
                }
            } else {
                for (int i = 0; i < buffer.capacity(); i++) {
                    buffer.put(i, (byte) 0);
                }
            }
        }
    }

    /**
     * Method to convert bitmap to byteArray
     * @param resources : resources.
     * @param resourceId :  resource id.
     * @return inputStream
     */
    public static InputStream getInputStreamFromBitmap(Resources resources, int resourceId) {
        Bitmap bitmap;
        Drawable drawable = resources.getDrawable(resourceId, null);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        if (drawable instanceof BitmapDrawable) {
            bitmap = ((BitmapDrawable) drawable).getBitmap();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream);
        }
        return new ByteArrayInputStream(outputStream.toByteArray());
    }

    /**
     * @brief  Method to convert bitmap to byte.
     * @param  byteArray : byte array.
     * @param  reqHeight : height.
     * @param  reqWidth : width.
     * @return Return bitmap.
     */
    @NonNull
    private Bitmap convertBitmap(@NonNull byte[] byteArray, int reqHeight, int reqWidth) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length, options);
        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);
        options.inJustDecodeBounds = false;
        return BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length, options);
    }

    /**
     * @brief  Method to calculate size.
     * @param  options : BitmapFactory option.
     * @param  reqWidth : Required width.
     * @param  reqHeight : Required height.
     * @return Returns size.
     */
    private int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        int height = options.outHeight;
        int width = options.outWidth;
        int stretchWidth = Math.round((float) width / (float) reqWidth);
        int stretchHeight = Math.round((float) height / (float) reqHeight);
        return Math.max(stretchWidth, stretchHeight);
    }

    private Bitmap readFromSharedMemory(SharedMemory sharedMemory) throws ErrnoException {
        ByteBuffer buffer = sharedMemory.mapReadWrite();
        byte[] imageBytes = new byte[buffer.remaining()];
        buffer.get(imageBytes);
        return convertBitmap(imageBytes, 1024, 1024);
    }

    /**
     * @brief Method to set SharedMemory.
     * @param imageType : Image type enum.
     * @param sharedMemory : Instance of SharedMemory.
     */
    public void setSharedMemory(ImageType imageType, SharedMemory sharedMemory) {
        mSharedMemoryMap.put(imageType, sharedMemory);
    }

    /**
     * Method to get the cache file.
     */
    private static InputStream getCacheFileMemory(Context context) throws FileNotFoundException {
        InputStream stream = null;
        File cacheDir = context.getCacheDir();
        File jpgFile = new File(cacheDir, "test_image");
        if (jpgFile.exists()) {
            stream = new FileInputStream(jpgFile);
        }
        return stream;
    }

    /**
     * Interface used to handle msp logo and cover-art update.
     */
    public interface ISharedMemoryUpdateCallback {
        /**
         * Method to notify cover-art.
         * @param status status.
         */
        void onCoverArtUpdated(boolean status);

        /**
         * Method to notify mspLogo update.
         * @param status : status.
         */
        void onMspLogoUpdated(boolean status);
    }
}
