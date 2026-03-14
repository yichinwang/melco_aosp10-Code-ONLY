/*
 * @file      FwImages.java
 * @brief     This class is used to categorize the apis used for getting images.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.SiriusxmObjectConverter.convertToBitmap;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.SiriusxmObjectConverter.replaceString;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.SiriusxmObjectConverter.saveImage;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.ALBUM_ART;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.BACKGROUND;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.CATEGORY_LOGO_DIR_PATH;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.CHANNEL_LIST_LOGO_NAME;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.COLOR_CHANNEL_LOGO_HEIGHT;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.COLOR_CHANNEL_LOGO_WIDTH;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.FORMAT_JPG;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.HOME_LOGO;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.LEAGUE_LOGO_HEIGHT;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.LEAGUE_LOGO_WIDTH;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.NOW_PLAYING_DIRECTORY;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.SPORTS_DIRECTORY_PATH;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.SPORTS_LEAGUE;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.SPORTS_TEAM;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.SPORTS_TEAM_LOGO_HEIGHT;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.SPORTS_TEAM_LOGO_WIDTH;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.SUPER_CATEGORY_LOGO_DIR_PATH;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.SXM_IMAGES_DIRECTORY;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.VISITOR_LOGO;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.HYPHEN;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.ImageSelector.CATEGORY_ICON_ON_DARK;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.ImageSelector.CATEGORY_ICON_ON_DARK_MEDIUM;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.ImageSelector.CATEGORY_ICON_ON_LIGHT;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.ImageSelector.CATEGORY_ICON_ON_LIGHT_MEDIUM;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.ImageSelector.CHANNEL_COLOR_CHANNEL_LOGO_ON_DARK;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.ImageSelector.CHANNEL_COLOR_CHANNEL_LOGO_ON_LIGHT;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.ImageSelector.LEAGUE_LOGO_ON_DARK_MEDIUM;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.ImageSelector.LEAGUE_LOGO_ON_LIGHT_MEDIUM;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.ImageSelector.TEAM_LOGO_ON_DARK;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.ImageSelector.TEAM_LOGO_ON_LIGHT;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.ONE_VALUE;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.PATH_LITERAL;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.TAG;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.ZERO_VALUE;

import android.graphics.Bitmap;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.AsyncResult;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.FileUtils;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ILogBase;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.Category;
import com.siriusxm.emma.generated.ImageSelector;
import com.siriusxm.emma.generated.ImageSet;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.SportsLeague;
import com.siriusxm.emma.generated.SportsTeam;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.SuperCategory;
import com.siriusxm.emma.generated.VectorUnsignedChar;

import java.io.File;

/**
 * @brief his class is used to categorize the apis used for getting images.
 */
public class FwImages implements ILogBase {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief The default constructor for tha class.
     */
    public FwImages() {
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "FwImages constructor.");
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
    }

    /**
     * @brief This method is used to get the channel logo uri at the specified index.
     * @param channelNumber : The channel number.
     * @return Uri           : The uri path of the channel logo.
     */
    public static Uri getChannelLogoUri(long channelNumber) {
        TraceLog.entryLog();
        Uri contentUri =
                SiriusxmObjectConverter.getUriFromFile(CHANNEL_LIST_LOGO_NAME + channelNumber + FORMAT_JPG);
        TraceLog.exitLog();
        return contentUri;
    }

    /**
     * @brief This method is used to get the channel logo uri at the specified index.
     * @param type          : The type of image to be displayed(SiriusxmConstants.ImageType).
     * @param channelNumber : The channel number.
     * @return Uri           : The uri path of the requested image.
     */
    public Uri getImageUriString(int type, long channelNumber) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.FW_IMAGES_GET_IMAGE_URI_STRING,
                new Integer[]{type, (int) channelNumber});
        String fileName;
        String directory = NOW_PLAYING_DIRECTORY;
        switch (type) {
            case SiriusxmConstants.ImageType.BACKGROUND:
                fileName = BACKGROUND + FORMAT_JPG;
                break;
            case SiriusxmConstants.ImageType.ALBUM_ART:
                fileName = ALBUM_ART + FORMAT_JPG;
                break;
            case SiriusxmConstants.ImageType.CHANNEL_LOGO:
                fileName = CHANNEL_LIST_LOGO_NAME + channelNumber + FORMAT_JPG;
                directory = SXM_IMAGES_DIRECTORY;
                break;
            case SiriusxmConstants.ImageType.HOME_LOGO:
                fileName = HOME_LOGO + FORMAT_JPG;
                break;
            case SiriusxmConstants.ImageType.VISITOR_LOGO:
                fileName = VISITOR_LOGO + FORMAT_JPG;
                break;
            default:
                fileName = null;
                break;
        }
        return SiriusxmObjectConverter.getUriFromFile(fileName, directory);
    }

    /**
     * @brief This method is used to get the channel logo uri at the specified index.
     * @param fileName : The channel number.
     * @return Uri      : The uri path of the requested image.
     */
    public Uri getImageUriString(String fileName) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.FW_IMAGES_FILENAME_FOR_IMAGE_URI_STRING,
                fileName);
        Uri contentUri =
                SiriusxmObjectConverter.getUriFromFile(fileName);
        TraceLog.exitLog();
        return contentUri;
    }

    /**
     * @brief This method is called to save image.
     * @param imageSet    : EMMA image set object.
     * @param selector    : EMMA image selector.
     * @param fileName    : The file name to be saved.
     * @param directory   : The directory file to be saved.
     * @param asyncResult : The result call back object.
     */
    public static void getImage(ImageSet imageSet,
                                ImageSelector selector,
                                final String fileName,
                                final String directory,
                                final AsyncResult<String> asyncResult) {
        getImage(imageSet, selector, fileName, directory, null, asyncResult);
    }

    /**
     * @brief This method is called to save image.
     * @param imageSet     : EMMA image set object.
     * @param selector     : EMMA image selector.
     * @param fileName     : The file name to be saved.
     * @param directory    : The directory file to be saved.
     * @param forceReplace : Logic to force replace target.
     * @param asyncResult  : The result call back object.
     */
    public static void getImage(ImageSet imageSet,
                                ImageSelector selector,
                                final String fileName,
                                final String directory,
                                boolean forceReplace,
                                final AsyncResult<String> asyncResult) {
        getImage(imageSet, selector, fileName, directory, forceReplace, null, asyncResult);
    }

    /**
     * @brief This method is called to save image.
     * @param imageSet     : EMMA image set object.
     * @param selector     : EMMA image selector.
     * @param fileName     : The file name to be saved.
     * @param directory    : The directory file to be saved.
     * @param data         : Saved data will be returned with result.
     * @param asyncResult  : The result call back object.
     */
    public static void getImage(ImageSet imageSet,
                                 ImageSelector selector,
                                 final String fileName,
                                 final String directory,
                                 Object data,
                                 final AsyncResult<String> asyncResult) {
        getImage(imageSet, selector, fileName, directory, true, data, asyncResult);
    }

    /**
     * @brief This method is called to save image.
     * @param imageSet     : EMMA image set object.
     * @param selector     : EMMA image selector.
     * @param fileName     : The file name to be saved.
     * @param directory    : The directory file to be saved.
     * @param forceReplace : Logic to force replace target.
     * @param data         : Saved data will be returned with result.
     * @param asyncResult  : The result call back object.
     */
    private static void getImage(ImageSet imageSet,
                                 ImageSelector selector,
                                 final String fileName,
                                 final String directory,
                                 boolean forceReplace,
                                 Object data,
                                 final AsyncResult<String> asyncResult) {
        final LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        // This will ensure the file path be always filled with valid uri.
        boolean fileExist;
        File imagePath = SiriusxmObjectConverter.getDirectoryFile(directory);
        File newFile = new File(imagePath, fileName);
        fileExist = newFile.exists();
        String fwImages = "FwImages.getImage dir[" + directory + "] file[" + fileName + "]";
        String uriString = SiriusxmObjectConverter.getUriFromFile(newFile).toString();
        String forceUpdate = "forceUpdate: " + forceReplace + "file Exist: " + fileExist;
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, fwImages + forceUpdate);
        logUtility.info(SiriusServiceLogIds.FW_IMAGES_GET_IMAGE, fwImages + forceUpdate);
        boolean canFetchImageData = imageSet != null && selector != null;
        if (!forceReplace && fileExist) {
            // whenever the image need to be cleared on fallback cases when force replace is false.
            if (!canFetchImageData) {
                FileUtils.forceDelete(newFile);
            }
            logUtility.info(SiriusServiceLogIds.FW_IMAGES_GET_IMAGE,
                    String.format("asyncResultNotify file: %s", fileName));
            asyncResultNotify(asyncResult, uriString, data);
        } else {
            FileUtils.forceDelete(newFile);
            if (canFetchImageData) {
                VectorUnsignedChar imageData = new VectorUnsignedChar() {
                    @Override
                    public void onResult() {
                        super.onResult();
                        try {
                            String result = status().toString();
                            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, fileName + HYPHEN + result);
                            logUtility.info(SiriusServiceLogIds.FW_IMAGES_GET_IMAGE, fileName + HYPHEN + result);

                            if (status() == AsyncStatus.OK) {
                                Bitmap image = convertToBitmap(this);
                                saveImage(image, fileName, directory);
                            }
                            asyncResultNotify(asyncResult, uriString, data);
                        } catch (IllegalStateException e) {
                            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                                    "getImageDataForSelectorAsync Exception: " + e);
                        }
                    }
                };
                AsyncStatus asyncStatus = imageSet.getImageDataForSelectorAsync(selector, imageData);

                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        fileName + HYPHEN + "status" + asyncStatus.toString());
            } else {
                logUtility.info(SiriusServiceLogIds.FW_IMAGES_GET_IMAGE,
                        uriString + "status: method param null");
                asyncResultNotify(asyncResult, uriString, data);
            }
        }
    }

    /**
     * @brief This method used to check whether the asyncresult is not null.
     * @param  uriString : Stores the uri in the file
     * @param  asyncResult : The result call back object
     */
    private static void asyncResultNotify(AsyncResult<String> asyncResult, String uriString, Object data) {
        if (asyncResult != null) {
            asyncResult.notifySuccess(uriString, data);
        }
    }

    /**
     * @brief This method is used to get Image selector.
     * @param type : Image selector type.
     */
    public static ImageSelector getImageSelector(int type) {
        ImageSelector imageSelector;
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getImageSelector theme " + type);
        switch (type) {
            case CATEGORY_ICON_ON_DARK_MEDIUM:
                imageSelector = new ImageSelector(ImageSelector.Image.CategoryIconOnDark,
                        SxmConstants.CATEGORY_ICON_ON_DARK_WIDTH, SxmConstants
                        .CATEGORY_ICON_ON_DARK_HEIGHT, false);
                // For SuperCategoryIcon
                break;
            case CATEGORY_ICON_ON_LIGHT_MEDIUM:
                imageSelector = new ImageSelector(ImageSelector.Image.CategoryIconOnLight,
                        SxmConstants.CATEGORY_ICON_ON_DARK_WIDTH, SxmConstants
                        .CATEGORY_ICON_ON_DARK_HEIGHT, false);
                break;

            case CATEGORY_ICON_ON_LIGHT:
                imageSelector = new ImageSelector(ImageSelector.Image.CategoryIconOnLight,
                        SxmConstants.CATEGORY_ICON_ON_DARK_WIDTH, SxmConstants.CATEGORY_ICON_ON_DARK_HEIGHT);
                // For SuperCategoryIcon
                break;
            case CATEGORY_ICON_ON_DARK:
                imageSelector = new ImageSelector(ImageSelector.Image.CategoryIconOnDark,
                        SxmConstants.CATEGORY_ICON_ON_DARK_WIDTH, SxmConstants.CATEGORY_ICON_ON_DARK_HEIGHT);
                // For CategoryIcon, SxmObjectConverter
                break;
            case SiriusxmConstants.ImageSelector.CATEGORY_BACKGROUND:
                imageSelector = new ImageSelector(ImageSelector.Image.CategoryBackground,
                        SxmConstants.TILE_CATEGORY_BACKGROUND_WIDTH, SxmConstants.TILE_CATEGORY_BACKGROUND_HEIGHT);
                break;
            // Related
            case CHANNEL_COLOR_CHANNEL_LOGO_ON_DARK:
                imageSelector = new ImageSelector(ImageSelector.Image.ChannelColorChannelLogoOnDark,
                        COLOR_CHANNEL_LOGO_WIDTH, COLOR_CHANNEL_LOGO_HEIGHT, false);
                break;

            case CHANNEL_COLOR_CHANNEL_LOGO_ON_LIGHT:
                imageSelector = new ImageSelector(ImageSelector.Image.ChannelListViewLogo,
                        COLOR_CHANNEL_LOGO_WIDTH, COLOR_CHANNEL_LOGO_HEIGHT, false);
                break;
            // LogoDownloadTask, Preset
            case LEAGUE_LOGO_ON_DARK_MEDIUM:
                imageSelector = new ImageSelector(ImageSelector.Image.LeagueLogoOnDark,
                        LEAGUE_LOGO_WIDTH, LEAGUE_LOGO_HEIGHT);
                break;

            case LEAGUE_LOGO_ON_LIGHT_MEDIUM:
                imageSelector = new ImageSelector(ImageSelector.Image.LeagueLogoOnLight,
                        LEAGUE_LOGO_WIDTH, LEAGUE_LOGO_HEIGHT);
                break;
            // Alert
            case SiriusxmConstants.ImageSelector.CATEGORY_BACKGROUND_LANDSCAPE:
                imageSelector = new ImageSelector(ImageSelector.Image.CategoryBackground,
                        SxmConstants.CATEGORY_BACKGROUND_LANDSCAPE_WIDTH,
                        SxmConstants.CATEGORY_BACKGROUND_LANDSCAPE_HEIGHT);
                break;
            // SxmObjectConverter
            case SiriusxmConstants.ImageSelector.TEAM_LOGO_ON_DARK_MEDIUM:
            case TEAM_LOGO_ON_DARK:
                imageSelector = new ImageSelector(ImageSelector.Image.TeamLogoOnDark,
                        SPORTS_TEAM_LOGO_WIDTH, SPORTS_TEAM_LOGO_HEIGHT, false);
                // Preset, Alert, UserDataServiceListener, SxmObjectConverter
                break;

            case TEAM_LOGO_ON_LIGHT:
                imageSelector = new ImageSelector(ImageSelector.Image.TeamLogoOnWhite,
                        SPORTS_TEAM_LOGO_WIDTH, SPORTS_TEAM_LOGO_HEIGHT, false);
                // Preset, Alert, UserDataServiceListener, SxmObjectConverter
                break;
            case SiriusxmConstants.ImageSelector.ALBUM_IMAGE_MEDIUM:
                imageSelector = new ImageSelector(ImageSelector.Image.AlbumImage,
                        ImageSelector.Size.Medium);
                // SxmObjectConverter
                break;
            case SiriusxmConstants.ImageSelector.IVSM_ICON:
                imageSelector = new ImageSelector(ImageSelector.Image.IvsmLogo,
                        LEAGUE_LOGO_WIDTH, LEAGUE_LOGO_HEIGHT);
                break;
            default:
                imageSelector = new ImageSelector(ImageSelector.Image.InvalidType);
                break;
        }
        return imageSelector;
    }


    /**
     * @brief This method is called to clear the temp image files for given folder.
     */
    public static void clearDirectory(String directory) {
        TraceLog.entryLog();
        final LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        String clearDirectioryString;
        if (TextUtils.isEmpty(directory)) {
            clearDirectioryString = "clearDirectory called with null";
        } else {
            String defaultPath = SiriusxmServiceManager.getInstance()
                    .getContext().getFilesDir().getPath() + PATH_LITERAL;
            if (FileUtils.cleanDirectory(new File(defaultPath + directory))) {
                clearDirectioryString = "clearDirectory success : " + defaultPath + directory;
            } else {
                clearDirectioryString = "clearDirectory failed : " + defaultPath + directory;
            }
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, clearDirectioryString);
        logUtility.info(SiriusServiceLogIds.SXM_FWIMAGE_CLEAR_DIRECTORY,
                clearDirectioryString);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to clear the temp image files for given folder.
     */
    private static void deleteFile(String directory, String fileName) {
        TraceLog.entryLog();
        String deleteFileLogString;
        final LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        if (TextUtils.isEmpty(fileName)) {
            deleteFileLogString = "clearDirectory called with null";
        } else {
            String defaultPath = SiriusxmServiceManager.getInstance()
                    .getContext().getFilesDir().getPath()
                    + PATH_LITERAL + directory + PATH_LITERAL;
            if (FileUtils.forceDelete(new File(defaultPath + fileName))) {
                deleteFileLogString = "deleteFile success : " + defaultPath + fileName;
            } else {
                deleteFileLogString = "deleteFile failed : " + defaultPath + fileName;
            }
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, deleteFileLogString);
        logUtility.info(SiriusServiceLogIds.SXM_FWIMAGE_DELETE_DIRECTORY,
                deleteFileLogString);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to handle logo update event for live channel.
     * @param liveChannel : Emma live channel object.
     * @param callBack    : Callback object or async result.
     */
    public static String logoUpdateEvent(LiveChannel liveChannel, AsyncResult<String> callBack, int mode) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "liveChannel logo");
        final LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        String message = "success get image set liveChannel";
        ImageSet imageSet = new ImageSet();
        if (liveChannel != null && liveChannel.getImageSet(imageSet) == Status.OK) {
            String fileName = CHANNEL_LIST_LOGO_NAME + liveChannel.channelNumber() + FORMAT_JPG;
            deleteFile(SXM_IMAGES_DIRECTORY, fileName);
            getImage(imageSet,
                    getImageSelector(mode),
                    fileName,
                    SXM_IMAGES_DIRECTORY, callBack);
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "liveChannel logoUpdateEvent failed get image set");
            message = "liveChannel logoUpdateEvent failed get image set";
        }
        logUtility.info(SiriusServiceLogIds.SXM_FWIMAGE_LOGO_UPDATE_EVENT,
                message);
        TraceLog.exitLog();
        return message;
    }


    /**
     * @brief This method is used to handle logo update event for sports team.
     * @param sportsTeam : Emma sports team object.
     * @param callBack   : Callback object or async result.
     */
    public static String logoUpdateEvent(SportsTeam sportsTeam, AsyncResult<String> callBack, int mode) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "sports team logo");
        final LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        String message = "success get image set sportsTeam";
        ImageSet imageSet = new ImageSet();
        if (sportsTeam != null && sportsTeam.getImageSet(imageSet) == Status.OK) {
            String fileName = SPORTS_TEAM + sportsTeam.leagueId() + sportsTeam.teamId() + FORMAT_JPG;
            deleteFile(SPORTS_DIRECTORY_PATH, fileName);
            getImage(imageSet,
                    getImageSelector(mode),
                    fileName,
                    SPORTS_DIRECTORY_PATH, callBack);
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "sportsTeam logoUpdateEvent failed get image set");
            message = "sportsTeam logoUpdateEvent failed get image set";
        }
        logUtility.info(SiriusServiceLogIds.SXM_FWIMAGE_LOGO_UPDATE_EVENT,
                message);
        TraceLog.exitLog();
        return message;
    }

    /**
     * @brief This method is used to handle logo update event for sports league.
     * @param sportsLeague : Emma sports league object.
     * @param callBack     : Callback object or async result.
     */
    public static String logoUpdateEvent(SportsLeague sportsLeague, AsyncResult<String> callBack, int mode) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "legue logo");
        final LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        String message = "success get image set sportsLeague";
        ImageSet imageSet = new ImageSet();
        if (sportsLeague != null && sportsLeague.getImageSet(imageSet) == Status.OK) {
            String fileName = SPORTS_LEAGUE + sportsLeague.leagueId() + FORMAT_JPG;
            deleteFile(SPORTS_DIRECTORY_PATH, fileName);
            getImage(imageSet,
                    getImageSelector(mode),
                    fileName,
                    SPORTS_DIRECTORY_PATH, callBack);
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "sportsLeague logoUpdateEvent failed get image set");
            message = "sportsLeague logoUpdateEvent failed get image set";
        }
        logUtility.info(SiriusServiceLogIds.SXM_FWIMAGE_LOGO_UPDATE_EVENT,
                message);
        TraceLog.exitLog();
        return message;
    }

    /**
     * @brief This method is used to handle logo update event for super category.
     * @param superCategory : Emma super category object.
     * @param callBack      : Callback object or async result.
     */
    public static String logoUpdateEvent(SuperCategory superCategory, AsyncResult<String> callBack, int mode) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "supercategory logo");
        final LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        String message = "success get image set superCategory";
        ImageSet imageSet = new ImageSet();
        if (superCategory != null && superCategory.getImageSet(imageSet) == Status.OK) {
            String fileName =
                    SxmConstants.SUPER_CATEGORY + replaceString(superCategory.name()) + SxmConstants.FORMAT_JPG;
            deleteFile(SUPER_CATEGORY_LOGO_DIR_PATH, fileName);
            getImage(imageSet,
                    getImageSelector(mode),
                    fileName,
                    SUPER_CATEGORY_LOGO_DIR_PATH, callBack);
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "superCategory logoUpdateEvent failed get image set");
            message = "superCategory logoUpdateEvent failed get image set";
        }
        logUtility.info(SiriusServiceLogIds.SXM_FWIMAGE_LOGO_UPDATE_EVENT,
                message);
        TraceLog.exitLog();
        return message;
    }

    /**
     * @brief This method is used to handle logo update event for category.
     * @param category : Emma category object.
     * @param callBack : Callback object or async result.
     */
    public static String logoUpdateEvent(Category category, AsyncResult<String> callBack, int mode) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "category logo");
        final LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        String message = "success get image set category";
        ImageSet imageSet = new ImageSet();
        if (category != null && category.getImageSet(imageSet) == Status.OK) {
            String fileName = SxmConstants.CATEGORY + replaceString(category.name()) + SxmConstants.FORMAT_JPG;
            deleteFile(CATEGORY_LOGO_DIR_PATH, fileName);
            getImage(imageSet,
                    getImageSelector(mode),
                    fileName,
                    CATEGORY_LOGO_DIR_PATH, callBack);
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "category logoUpdateEvent failed get image set");
            message = "category logoUpdateEvent failed get image set";
        }
        logUtility.info(SiriusServiceLogIds.SXM_FWIMAGE_LOGO_UPDATE_EVENT,
                message);
        TraceLog.exitLog();
        return message;
    }

    /**
     * @brief This method is used to get sports team logo.
     * @param league         : Emma sports team object.
     * @param sportsCallBack : Async callback.
     * @param dataToBeReturned : Data object.
     */
    public static void getSportsLeagueLogo(@NonNull SportsLeague league,
                                           @Nullable AsyncResult<String> sportsCallBack,
                                           @Nullable Object dataToBeReturned) {
        ImageSet imageSet = new ImageSet();
        Status status = league.getImageSet(imageSet);
        if (status != Status.OK) {
            TraceLog.log(Log.INFO, TAG, "league.getImageSet failed for : " + league.shortName());
            imageSet = null;
        } else {
            TraceLog.log(Log.INFO, TAG, "league.getImageSet success for : " + league.shortName());
        }
        LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        logUtility.info(SiriusServiceLogIds.SXM_FWIMAGE_GET_SPORTS_LEAGUE_LOGO,
                (status != Status.OK ? "FAILED" : "SUCCESS"));
        int leagueTheme;
        int modeValue = SiriusxmCommonInfo.getInstance().getThemeModeValue();
        if (modeValue == SiriusxmConstants.ONE_VALUE) {
            leagueTheme = SiriusxmConstants.ImageSelector.LEAGUE_LOGO_ON_LIGHT_MEDIUM;
        } else {
            leagueTheme = SiriusxmConstants.ImageSelector.LEAGUE_LOGO_ON_DARK_MEDIUM;
        }
        ImageSelector imageSelector = FwImages.getImageSelector(
               leagueTheme);
        getImage(imageSet,
                imageSelector,
                SPORTS_LEAGUE + league.leagueId() + FORMAT_JPG,
                SPORTS_DIRECTORY_PATH, dataToBeReturned, sportsCallBack);
    }

    /**
     * @brief This method is used to get sports team logo.
     * @param sportsTeam     : Emma sports team object.
     * @param sportsCallBack : Async callback.
     * @param dataToBeReturned : Data object.
     */
    public static void getSportsTeamLogo(@NonNull SportsTeam sportsTeam,
                                         @NonNull AsyncResult<String> sportsCallBack,
                                         @Nullable Object dataToBeReturned) {
        LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        SportsLeague sportsLeague = new SportsLeague() {
            @Override
            public void onResult() {
                swigTakeOwnership();
                super.onResult();
                String logMessage = "SportsLeague onResult status(): " + status().toString();
                if (status() == AsyncStatus.OK) {
                    ImageSet teamImageSet = new ImageSet();
                    ImageSet leagueImageSet = new ImageSet();
                    int leagueTheme;
                    int teamTheme;
                    int modeValue = SiriusxmCommonInfo.getInstance().getThemeModeValue();
                    if (modeValue == SiriusxmConstants.ONE_VALUE) {
                        leagueTheme = SiriusxmConstants.ImageSelector.LEAGUE_LOGO_ON_LIGHT_MEDIUM;
                        teamTheme = SiriusxmConstants.ImageSelector.TEAM_LOGO_ON_LIGHT;
                    } else {
                        leagueTheme = SiriusxmConstants.ImageSelector.LEAGUE_LOGO_ON_DARK_MEDIUM;
                        teamTheme = SiriusxmConstants.ImageSelector.TEAM_LOGO_ON_DARK_MEDIUM;
                    }
                    ImageSelector leagueImageSelector = FwImages.getImageSelector(
                            leagueTheme);
                    ImageSelector teamImageSelector = FwImages.getImageSelector(
                            teamTheme);
                    getImageSet(leagueImageSet);
                    Status status = sportsTeam.getImageSet(teamImageSet);
                    logMessage += "sportsTeam.getImageSet " + status.toString();
                    String leagueUrl = leagueImageSet.urlForSelector(leagueImageSelector);
                    String teamUrl = teamImageSet.urlForSelector(teamImageSelector);
                    String[] leagueLogoName = new String[ZERO_VALUE];
                    String[] teamLogoName = new String[ZERO_VALUE];
                    if (!TextUtils.isEmpty(leagueUrl) && !TextUtils.isEmpty(teamUrl)) {
                        leagueLogoName = leagueUrl.split(PATH_LITERAL);
                        teamLogoName = teamUrl.split(PATH_LITERAL);
                    }
                    boolean urlsEqual = false;
                    if (leagueLogoName.length > ZERO_VALUE && teamLogoName.length > ZERO_VALUE) {
                        urlsEqual = teamLogoName[teamLogoName.length - ONE_VALUE]
                                .equalsIgnoreCase(leagueLogoName[leagueLogoName.length - ONE_VALUE]);
                    }
                    if (status != Status.OK || urlsEqual) {
                        logMessage += " failed for ";
                        logMessage += sportsTeam.name();
                        TraceLog.log(Log.INFO, TAG, logMessage);
                        logUtility.info(SiriusServiceLogIds.SXM_FWIMAGE_GET_SPORTS_TEAM_LOGO, logMessage);
                        teamImageSet = null;
                    }
                    getImage(teamImageSet,
                            teamImageSelector,
                            getSportsLogoFileName(sportsTeam.leagueId(), sportsTeam.teamId()),
                            SPORTS_DIRECTORY_PATH, dataToBeReturned, sportsCallBack);
                } else {
                    String fileName = getSportsLogoFileName(sportsTeam.leagueId(), sportsTeam.teamId());
                    String directory = SPORTS_DIRECTORY_PATH;
                    File imagePath = SiriusxmObjectConverter.getDirectoryFile(directory);
                    File newFile = new File(imagePath, fileName);
                    logMessage += "getSportsTeamLogo dir[" + directory
                            + "] file[" + fileName + "]";
                    String uriString = SiriusxmObjectConverter.getUriFromFile(newFile).toString();
                    logUtility.info(SiriusServiceLogIds.SXM_FWIMAGE_GET_SPORTS_TEAM_LOGO, logMessage);
                    sportsCallBack.notifySuccess(uriString, dataToBeReturned);
                }
            }
        };
        sportsLeague.swigReleaseOwnership();
        AsyncStatus status = sportsTeam.getSportsLeagueAsync(sportsLeague);
        String apiResult = "getSportsLeagueAsync AsyncStatus " + status.toString();
        TraceLog.log(Log.INFO, TAG, apiResult);
        logUtility.info(SiriusServiceLogIds.SXM_FWIMAGE_GET_SPORTS_TEAM_LOGO, apiResult);
    }


    /**
     * @brief This method is called to get the file name for sports team.
     * @param leagueId : Sports team league id.
     * @param teamId   : Sports team id.
     * @return String  : Name for sports team logo file.
     */
    public static String getSportsLogoFileName(int leagueId, int teamId) {
        return SxmConstants.SPORTS_TEAM + leagueId + teamId + SxmConstants.FORMAT_JPG;
    }

    /**
     * @brief This method is called to get the sports directory name.
     * @return String : Sports directory name.
     */
    public static String getSportsDirectoryName() {
        return SPORTS_DIRECTORY_PATH;
    }

    /**
     * @brief This method is used to get super category images.
     * @param superCategory    : Emma super category object.
     * @param data        : Data needed to be consumed, returned on async callback.
     * @param asyncResult : Async callback object.
     */
    public static void getSuperCategoryImage(SuperCategory superCategory, Object data, AsyncResult<String>
            asyncResult, int mode) {
        ImageSet imageSet = null;
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getCategoryImage theme " + mode);
        String fileName = "";
        if (superCategory != null) {
            imageSet = new ImageSet();
            fileName = SxmConstants.SUPER_CATEGORY + replaceString(superCategory.name()) + SxmConstants.FORMAT_JPG;
            if (superCategory.getImageSet(imageSet) != Status.OK) {
                imageSet = null;
            }
        }
        getImage(imageSet,
                getImageSelector(mode),
                fileName,
                SUPER_CATEGORY_LOGO_DIR_PATH,
                data,
                asyncResult);
    }

    /**
     * @brief This method is used to get category images.
     * @param category    : Emma category object.
     * @param data        : Data needed to be consumed, returned on async callback.
     * @param asyncResult : Async callback object.
     */
    public static void getCategoryImage(Category category, Object data, AsyncResult<String>
            asyncResult, int mode) {
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getCategoryImage theme " + mode);
        ImageSet imageSet = null;
        String fileName = "";
        if (category != null) {
            imageSet = new ImageSet();
            fileName = SxmConstants.CATEGORY + replaceString(category.name()) + SxmConstants.FORMAT_JPG;
            if (category.getImageSet(imageSet) != Status.OK) {
                imageSet = null;
            }
        }
        getImage(imageSet,
                getImageSelector(mode),
                fileName,
                CATEGORY_LOGO_DIR_PATH,
                data,
                asyncResult);
    }

    /**
     * @brief This method is used to get category background image for tiles.
     *        Note : This method will not rewrite the image if it already exist.
     *        'forceReplace' param in 'getImage' set a 'false' for this purpose.
     * @param category    : Emma category object.
     * @param data        : Data needed to be consumed, returned on async callback.
     * @param asyncResult : Async callback object.
     */
    public static void getCategoryBackground(Category category, Object data,
                                             AsyncResult<String> asyncResult) {
        ImageSet imageSet = null;
        String fileName = SxmConstants.EMPTY_STRING;
        if (category != null) {
            imageSet = new ImageSet();
            fileName = SxmConstants.CATEGORY + replaceString(category.name()) + SxmConstants.FORMAT_JPG;
            if (category.getImageSet(imageSet) != Status.OK) {
                imageSet = null;
            }
        }
        getImage(imageSet,
                getImageSelector(SiriusxmConstants.ImageSelector.CATEGORY_BACKGROUND),
                fileName,
                SxmConstants.CATEGORY_BG_TILE_PATH,
                false,
                data,
                asyncResult);
    }

    /**
     * @brief This method is used to get sportst team logo.
     * @param liveChannel : Emma live channel object.
     * @param channelCallBack : Async callback.
     * @param dataToBeReturned : data to be returned.
     */
    public static void getChannelLogo(@NonNull LiveChannel liveChannel,
                                      @Nullable AsyncResult<String> channelCallBack,
                                      @Nullable Object dataToBeReturned) {
        ImageSet imageSet = new ImageSet();
        String channelName = liveChannel.name();
        if (liveChannel.getImageSet(imageSet) != Status.OK) {
            TraceLog.log(Log.INFO, TAG, "liveChannel.getImageSet failed for : " + channelName);
            imageSet = null;
        } else {
            TraceLog.log(Log.INFO, TAG, "liveChannel.getImageSet success for : " + channelName);
        }
        int modeTheme;
        int modeValue = SiriusxmCommonInfo.getInstance().getThemeModeValue();
        if (modeValue == SiriusxmConstants.ONE_VALUE) {
            modeTheme = SiriusxmConstants.ImageSelector.CHANNEL_COLOR_CHANNEL_LOGO_ON_LIGHT;
        } else {
            modeTheme = SiriusxmConstants.ImageSelector.CHANNEL_COLOR_CHANNEL_LOGO_ON_DARK;
        }
        getImage(imageSet,
                FwImages.getImageSelector(modeTheme),
                getChannelLogoFileName(liveChannel.channelNumber()),
                SXM_IMAGES_DIRECTORY, dataToBeReturned, channelCallBack);
    }

    /**
     * @brief This method is used to get sportst team logo.
     * @param liveChannel : Emma live channel object.
     * @param channelCallBack : Async callback.
     * @param forceReplace : Need force replace the file or not.
     * @param dataToBeReturned : data to be returned.
     */
    public static void getChannelLogo(@NonNull LiveChannel liveChannel,
                                      @Nullable AsyncResult<String> channelCallBack,
                                      boolean forceReplace,
                                      @Nullable Object dataToBeReturned) {
        ImageSet imageSet = new ImageSet();
        if (liveChannel.getImageSet(imageSet) != Status.OK) {
            TraceLog.log(Log.INFO, TAG, "liveChannel.getImageSet failed for : " + liveChannel.name());
            imageSet = null;
        } else {
            TraceLog.log(Log.INFO, TAG, "liveChannel.getImageSet success for : " + liveChannel.name());
        }
        int modeTheme;
        int modeValue = SiriusxmCommonInfo.getInstance().getThemeModeValue();
        if (modeValue == SiriusxmConstants.ONE_VALUE) {
            modeTheme = SiriusxmConstants.ImageSelector.CHANNEL_COLOR_CHANNEL_LOGO_ON_LIGHT;
        } else {
            modeTheme = SiriusxmConstants.ImageSelector.CHANNEL_COLOR_CHANNEL_LOGO_ON_DARK;
        }
        getImage(imageSet,
                FwImages.getImageSelector(modeTheme),
                getChannelLogoFileName(liveChannel.channelNumber()),
                SXM_IMAGES_DIRECTORY, forceReplace, dataToBeReturned, channelCallBack);
    }

    /**
     * @brief This method is called to get the file name for Channel.
     * @param channelNumber : live channel number.
     * @return String  : Name for live channel logo file.
     */
    public static String getChannelLogoFileName(long channelNumber) {
        return SxmConstants.CHANNEL_LIST_LOGO_NAME + channelNumber + SxmConstants.FORMAT_JPG;
    }
}