/**
 * @file      RadioLogoManager.java
 * @brief     This class is used to handle radio logo - station logo / album art
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Karthika K S
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.DAB_IMAGES_DIRECTORY;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.ByteArrayOutputStream;
import java.io.File;

/**
 * @brief Class for handling all radio logo related operations
 */
public class RadioLogoManager {

    /**
     * Member variable for keeping the instance of RadioLogoManager.
     */
    private static RadioLogoManager sRadioLogoManagerInstance;

    /**
     * Member variable for keeping the instance of path delimiter.
     */
    private static final String PATH_DELIMITER = "/";

    /**
     * Member variable to store object of application context.
     */
    private Context mContext;

    /**
     * Member variable to store cover art bitmap image
     */
    private Bitmap mAlbumArtBitmap;

    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;

    /**
     * @brief This is the default constructor for RadioLogoManager.
     */
    private RadioLogoManager() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to get the RadioLogoManager instance
     * @return RadioLogoManager : Returns the RadioLogoManager instance
     */
    public static synchronized RadioLogoManager getInstance() {
        TraceLog.entryLog();
        if (sRadioLogoManagerInstance == null) {
            synchronized (RadioLogoManager.class) {
                if (sRadioLogoManagerInstance == null) {
                    sRadioLogoManagerInstance = new RadioLogoManager();
                }
            }
        }
        TraceLog.exitLog();
        return sRadioLogoManagerInstance;
    }

    /**
     * @brief This method is used to set application context
     * @param context : Instance for storing application context
     */
    public void setContext(Context context) {
        mContext = context;
    }

    /**
     * @brief  This method is used to get the logo image exist status
     * @param  fileName : Image file name
     * @return boolean  : Status indicating the image exist status
     */
    public boolean getLogoImageExistStatus(String fileName) {
        TraceLog.entryLog();
        boolean status = false;
        File mediaFile = new File(mContext.getCacheDir().getPath()
                + PATH_DELIMITER + DAB_IMAGES_DIRECTORY, fileName);
        if (mediaFile.exists()) {
            status = true;
        }
        TraceLog.log(RadioConstants.TAG, "File exist status = " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is used to get the image bitmap
     * @return Bitmap : Bitmap image
     */
    public Bitmap getImageBitmap() {
        return mAlbumArtBitmap;
    }

    /**
     * @brief This method is used to save image logo
     * @param image    : Bitmap object of image
     */
    public void saveImageLogo(Bitmap image) {
        TraceLog.entryLog();
        if (image != null) {
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            image.compress(Bitmap.CompressFormat.JPEG, RadioConstants.ALBUM_ART_COMPRESSION_RATE, stream);
            byte[] byteArray = stream.toByteArray();
            mAlbumArtBitmap = BitmapFactory.decodeByteArray(byteArray, RadioConstants.ZERO_VALUE,
                    byteArray.length);
            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG,
                    " mAlbumArtBitmap size" + mAlbumArtBitmap.getByteCount());
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Error creating bitmap");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to delete image logo from cache directory
     * @param fileName : Image file name
     */
    public void deleteImageLogo(String fileName) {
        File file = new File(mContext.getCacheDir().getPath()
                + PATH_DELIMITER + DAB_IMAGES_DIRECTORY, fileName);
        if (file.exists()) {
            boolean deleteStatus = file.delete();
            if (!deleteStatus) {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "Not able to delete file");
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "File does not exist");
        }
    }
}
