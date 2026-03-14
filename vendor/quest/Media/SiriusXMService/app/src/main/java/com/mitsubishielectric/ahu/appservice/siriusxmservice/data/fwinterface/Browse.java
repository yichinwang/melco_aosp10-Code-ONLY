/*
 * @file      Browse.java
 * @brief     This class is used to categorize the apis used for browse features.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.FwImages.getSportsDirectoryName;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.FwImages.getSportsLogoFileName;

import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.AsyncResult;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ChannelListDownloadTask;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.Counter;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ILogBase;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.BrowseChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfoList;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ForYouInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.Album;
import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.Bool;
import com.siriusxm.emma.generated.Category;
import com.siriusxm.emma.generated.Cut;
import com.siriusxm.emma.generated.ISportsService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.LiveChannelAttribute;
import com.siriusxm.emma.generated.LiveChannelFilter;
import com.siriusxm.emma.generated.Recommendations;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.SportsEvent;
import com.siriusxm.emma.generated.SportsEventState;
import com.siriusxm.emma.generated.SportsLeague;
import com.siriusxm.emma.generated.SportsTeam;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StatusCode;
import com.siriusxm.emma.generated.SuperCategory;
import com.siriusxm.emma.generated.UInt;
import com.siriusxm.emma.generated.UserData;
import com.siriusxm.emma.generated.VectorArtist;
import com.siriusxm.emma.generated.VectorCategory;
import com.siriusxm.emma.generated.VectorLiveChannel;
import com.siriusxm.emma.generated.VectorLiveChannelAttribute;
import com.siriusxm.emma.generated.VectorSportsEvent;
import com.siriusxm.emma.generated.VectorSuperCategory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/**
 * @brief his class is used to categorize the apis used for browse feature.
 */
public class Browse implements ILogBase {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of ServiceManager.
     */
    private ServiceManager mServiceManager;

    /**
     * Member variable for keeping the last async task.
     */
    private AsyncTask<VectorLiveChannel, Void, Void> mAsyncTask;

    /**
     * @brief Parameterized constructor for the class.
     * @param serviceManager : The instance of service manager.
     */
    public Browse(ServiceManager serviceManager) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mServiceManager = serviceManager;
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Browse constructor.");
        mLogUtility.info(SiriusServiceLogIds.BROWSE_CONSTRUCTOR);

    }

    /**
     * @brief This method will get the list of channels.
     * @param calledFromEmma : Logic defines need force fetch channel list.
     */
    public void getChannelList(boolean calledFromEmma) {
        TraceLog.entryLog();
        VectorLiveChannel vectorLiveChannel = new VectorLiveChannel();
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        if (!userDataService.getChannels(vectorLiveChannel).isSuccessful()) {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "getChannels failed");
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "getChannels  - size " + vectorLiveChannel.size());
            if (calledFromEmma && mAsyncTask != null) {
                boolean status = mAsyncTask.cancel(false);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Async task cancel status:" + status);
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "no need to cancel Async task");
            }
            if (calledFromEmma || mAsyncTask == null || mAsyncTask.getStatus() == AsyncTask.Status.FINISHED
                    || mAsyncTask.isCancelled()) {
                mAsyncTask = new ChannelListDownloadTask().execute(vectorLiveChannel);
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "no need to update list");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for getting the super category names.
     */
    public void getSuperCategoryList() {
        TraceLog.entryLog();
        List<CategoryInfo> superCategoryNameList = new ArrayList<>();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getSuperCategoryList entry");
        Thread superCategoryThread = new Thread() {
            @Override
            public void run() {
                IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
                VectorSuperCategory vectorSuperCategory = new VectorSuperCategory();
                if (userDataService.getSuperCategories(vectorSuperCategory).isSuccessful()
                        && !vectorSuperCategory.isNull()) {
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "super category size: " + vectorSuperCategory.size());
                    mLogUtility.info(SiriusServiceLogIds.BROWSE_GET_SUPER_CATEGORY,
                            "size :" + (int) vectorSuperCategory.size());
                    Counter counter = new Counter(vectorSuperCategory.size());
                    AsyncResult<String> asyncResult = new AsyncResult<String>() {
                        @Override
                        public void success(String value, Object data) {
                            int position = (int) data;
                            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "AsyncResult" + position);
                            superCategoryNameList.get(position).setIconUri(value);
                            sendSuperCategoryNotification(superCategoryNameList, counter);
                        }
                    };
                    int modeTheme;
                    int modeValue = SiriusxmCommonInfo.getInstance().getThemeModeValue();
                    if (modeValue == SiriusxmConstants.ONE_VALUE) {
                        modeTheme = SiriusxmConstants.ImageSelector.CATEGORY_ICON_ON_LIGHT_MEDIUM;
                    } else {
                        modeTheme = SiriusxmConstants.ImageSelector.CATEGORY_ICON_ON_DARK_MEDIUM;
                    }
                    mLogUtility.info(SiriusServiceLogIds.SXM_LOGO_THEME_MODE,
                            "getSuperCategoryList theme" + modeTheme);
                    for (int i = 0; i < vectorSuperCategory.size(); i++) {
                        SuperCategory supercategory = vectorSuperCategory.at(i);
                        if (canAddSuperCategory(supercategory)) {
                            CategoryInfo superCategoryNameInfo = SiriusxmObjectConverter.getInstance()
                                    .getSuperCategoryInfo(supercategory);
                            superCategoryNameList.add(superCategoryNameInfo);
                            int position = superCategoryNameList.size() - 1;
                            FwImages.getSuperCategoryImage(supercategory, position, asyncResult, modeTheme);
                        } else {
                            sendSuperCategoryNotification(superCategoryNameList, counter);
                        }
                    }
                } else {
                    String messageFailed = "getSuperCategoryList: getSuperCategories failed";
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, messageFailed);
                }
            }
        };
        superCategoryThread.start();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for getting the category names.
     * @param superCategoryName   : SuperCategory name to be passed to get list of category.
     */
    public void getFilteredCategoryList(String superCategoryName) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "fetching category list for " + superCategoryName);
        List<CategoryInfo> categoryNameList = new ArrayList<>();
        VectorCategory vectorCategory = new VectorCategory();
        SuperCategory supercategory = getSuperCategory(superCategoryName);
        int modeTheme;
        int modeValue = SiriusxmCommonInfo.getInstance().getThemeModeValue();
        if (modeValue == SiriusxmConstants.ONE_VALUE) {
            modeTheme = SiriusxmConstants.ImageSelector.CATEGORY_ICON_ON_LIGHT;
        } else {
            modeTheme = SiriusxmConstants.ImageSelector.CATEGORY_ICON_ON_DARK;
        }
        mLogUtility.info(SiriusServiceLogIds.SXM_LOGO_THEME_MODE,
                "getFilteredCategoryList theme" + modeTheme);
        if (supercategory != null
                && supercategory.getCategories(vectorCategory) == Status.OK
                && !vectorCategory.isNull()) {
            long categorySize = vectorCategory.size();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, " category size: " + categorySize);
            mLogUtility.info(SiriusServiceLogIds.BROWSE_GET_CATEGORY, "getFilteredCategoryList()" + (int) categorySize);
            Counter counter = new Counter(categorySize);
            AsyncResult<String> asyncResult = new AsyncResult<String>() {
                @Override
                public void success(String value, Object data) {
                    int position = (int) data;
                    categoryNameList.get(position).setIconUri(value);
                    sendCategoryNotification(superCategoryName, categoryNameList, counter);
                }
            };
            for (int i = 0; i < categorySize; i++) {
                Category category = vectorCategory.at(i);
                if (canAddCategory(category)) {
                    CategoryInfo categoryInfo = SiriusxmObjectConverter.getInstance()
                            .getCategoryInfo(category);
                    categoryNameList.add(categoryInfo);
                    int position = categoryNameList.size() - 1;
                    FwImages.getCategoryImage(category, position, asyncResult, modeTheme);
                } else {
                    sendCategoryNotification(superCategoryName, categoryNameList, counter);
                }
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "vectorCategory is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "vectorCategory failed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for getting the sports pxp category logos.
     */
    public void getCategoryLogoListForLeague() {
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getCategoryLogoList: called");
        VectorCategory vectorCategory = new VectorCategory();
        SuperCategory supercategory = getSuperCategory(SxmConstants.SPORTS_CATEGORY);
        HashMap<String, String> pxpCategoryLogoList = new HashMap<>();
        if (supercategory != null
                && supercategory.getCategories(vectorCategory) == Status.OK
                && !vectorCategory.isNull()) {
            long categorySize = vectorCategory.size();
            String logData = "getCategoryLogoList superCategory: "
                    + " category size: " + categorySize;
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, logData);
            mLogUtility.info(SiriusServiceLogIds.GET_CATEGORY_PXP_LOGO, logData);
            Counter counter = new Counter(categorySize);
            AsyncResult<String> asyncResult = new AsyncResult<String>() {
                @Override
                public void success(String value, Object data) {
                    pxpCategoryLogoList.put((String) data, value);
                    String logData = "getCategoryLogoList asyncResult: sportsType: "
                            + data + "logo uri: " + value;
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, logData);
                    mLogUtility.info(SiriusServiceLogIds.GET_CATEGORY_PXP_LOGO, logData);
                    counter.incrementCount();
                    if (counter.isLimitReached()) {
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                                "getCategoryLogoList asyncResult isLimitReached");
                        SiriusxmCommonInfo.getInstance().setPxpCategoryLogoList(pxpCategoryLogoList);
                    }
                }
            };
            for (int i = SiriusxmConstants.ZERO_VALUE; i < categorySize; i++) {
                Category category = vectorCategory.at(i);
                if (canAddCategory(category)) {
                    processCategoryForLogo(asyncResult, category, counter);
                } else {
                    counter.incrementCount();
                }
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "getCategoryLogoListForLeague vectorCategory is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "getCategoryLogoListForLeague vectorCategory failed");
        }
    }

    /**
     * @brief This method for find sports category pxp logo from category name.
     * @param asyncResult : Async callback object.
     * @param category    : Emma category object.
     * @param counter     : Counter object.
     */
    private void processCategoryForLogo(AsyncResult<String> asyncResult,
                                        Category category, Counter counter) {
        String sportsType;
        String categoryName = category.name();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "getCategoryLogoList processCategory Category name: "
                        + categoryName);
        if (categoryName.equalsIgnoreCase(SxmConstants.SportsPxpCategoryType.NHL_PXP)) {
            sportsType = SportsLeague.Sport.Hockey.toString();
        } else if (categoryName.equalsIgnoreCase(SxmConstants.SportsPxpCategoryType.NFL_PXP)) {
            sportsType = SportsLeague.Sport.Football.toString();
        } else if (categoryName.equalsIgnoreCase(SxmConstants.SportsPxpCategoryType.NBA_PXP)) {
            sportsType = SportsLeague.Sport.Basketball.toString();
        } else if (categoryName.equalsIgnoreCase(SxmConstants.SportsPxpCategoryType.MLB_PXP)) {
            sportsType = SportsLeague.Sport.Baseball.toString();
        } else if (categoryName.equalsIgnoreCase(SxmConstants.SportsPxpCategoryType.OTHER_PXP)) {
            sportsType = SportsLeague.Sport.InvalidSport.toString();
        } else {
            sportsType = null;
        }
        int modeTheme;
        int modeValue = SiriusxmCommonInfo.getInstance().getThemeModeValue();
        if (modeValue == SiriusxmConstants.ONE_VALUE) {
            modeTheme = SiriusxmConstants.ImageSelector.CATEGORY_ICON_ON_LIGHT;
        } else {
            modeTheme = SiriusxmConstants.ImageSelector.CATEGORY_ICON_ON_DARK;
        }
        mLogUtility.info(SiriusServiceLogIds.SXM_LOGO_THEME_MODE,
                "processCategoryForLogo" + modeTheme);
        if (sportsType != null) {
            String logData = "getCategoryLogoList processCategory sportsType: " + sportsType;
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, logData);
            mLogUtility.info(SiriusServiceLogIds.GET_CATEGORY_PXP_LOGO, logData);
            FwImages.getCategoryImage(category, sportsType, asyncResult, modeTheme);
        } else {
            counter.incrementCount();
        }
    }

    /**
     * @brief  This method is called for getting the filtered channel list.
     * @param  superCategoryName : SuperCategory name to be passed to get list of category.
     * @param  categoryName      : Category name to be passed to get list of channels.
     */
    public void getFilteredChannelList(String superCategoryName, String categoryName) {
        TraceLog.entryLog();
        List<ChannelInfo> channelInfoList = new ArrayList<>();
        BrowseChannelInfo mBrowseChannelInfo = new BrowseChannelInfo();
        mBrowseChannelInfo.setFilteredChannelList(channelInfoList);
        mBrowseChannelInfo.setSuperCategoryName(superCategoryName);
        mBrowseChannelInfo.setCategoryName(categoryName);
        VectorLiveChannel channels = getCategoryChannelList(superCategoryName, categoryName);
        if (channels != null) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "channels size: "
                    + channels.size());
            channelInfoList.clear();
            mBrowseChannelInfo.getFilteredChannelList().clear();
            for (int i = 0; i < channels.size(); i++) {
                LiveChannel channel = channels.at(i);
                ChannelInfo channelInfo = SiriusxmObjectConverter
                        .getInstance().getChannelInfo(channel);
                channelInfoList.add(channelInfo);
                mBrowseChannelInfo.setFilteredChannelList(channelInfoList);
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "channels is null");
        }
        SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                .notifyFilteredChannelList(mBrowseChannelInfo);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Notifying BrowseChannelInfo" + mBrowseChannelInfo);
        mLogUtility.info(SiriusServiceLogIds.SXM_GET_FILTERED_CHANNEL_LIST,
                "Notifying BrowseChannelInfo" + mBrowseChannelInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to check a super category can be added in the list or not.
     * @param superCategory : Emma Super category object.
     * @return Boolean : Can this super category added in the list or not.
     */
    private boolean canAddSuperCategory(SuperCategory superCategory) {
        TraceLog.entryLog();
        boolean superCategoryValid = false;
        VectorCategory vectorCategory = new VectorCategory();
        if (superCategory != null
                && superCategory.getCategories(vectorCategory) == Status.OK
                && !vectorCategory.isNull() && !vectorCategory.empty()) {
            for (int i = 0; i < vectorCategory.size(); i++) {
                Category category = vectorCategory.at(i);
                if (canAddCategory(category)) {
                    superCategoryValid = true;
                    break;
                }
            }
        }
        String superCategoryValidity = (superCategoryValid ? SiriusxmConstants.VALID : SiriusxmConstants.INVALID);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "canAddSuperCategory " + superCategoryValidity);
        mLogUtility.info(SiriusServiceLogIds.SXM_CAN_ADD_SUPER_CATEGORY,
                "canAddSuperCategory() " + superCategoryValidity);
        TraceLog.exitLog();
        return superCategoryValid;
    }

    /**
     * @brief This method is used to check a category can be added in the list or not.
     * @param category : Emma category object.
     * @return Boolean : Can this category added in the list or not.
     */
    private boolean canAddCategory(Category category) {
        TraceLog.entryLog();
        boolean categoryValid = false;
        VectorLiveChannel channels = new VectorLiveChannel();
        if (category != null
                && getChannels(category, channels) == Status.OK
                && !channels.isNull() && !channels.empty()) {
            categoryValid = true;
        }
        String scategoryName = (category != null ? category.name() : "[null obj]");
        String categoryValidity = (categoryValid ? SiriusxmConstants.VALID : SiriusxmConstants.INVALID);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "canAddCategory "
                + scategoryName + " " + categoryValidity);
        mLogUtility.info(SiriusServiceLogIds.SXM_CAN_ADD_CATEGORY,
                "canAddCategory() " + scategoryName + " " + categoryValidity);
        TraceLog.exitLog();
        return categoryValid;
    }

    /**
     * @brief This method is used to get the super category emma object for input.
     * @param superCategoryName : Super category string name.
     * @return SuperCategory : Emma object for Super category. Null if name is invalid.
     */
    private SuperCategory getSuperCategory(String superCategoryName) {
        SuperCategory superCategory = null;
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        VectorSuperCategory vectorSuperCategory = new VectorSuperCategory();
        if (userDataService.getSuperCategories(vectorSuperCategory).isSuccessful()
                && !vectorSuperCategory.isNull()
                && superCategoryName != null) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "super category size: "
                    + vectorSuperCategory.size());
            mLogUtility.info(SiriusServiceLogIds.BROWSE_GET_CATEGORY,
                    "getSuperCategory" + (int) vectorSuperCategory.size());
            for (int i = 0; i < vectorSuperCategory.size(); i++) {
                if (vectorSuperCategory.at(i) != null && superCategoryName
                        .equalsIgnoreCase(vectorSuperCategory.at(i).name())) {
                    superCategory = vectorSuperCategory.at(i);
                    break;
                }
            }
        } else {
            String messageFailed = "getSuperCategory: getSuperCategories failed";
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, messageFailed);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, messageFailed);
        }
        return superCategory;
    }

    /**
     * @brief This method is used to get the category object for input names.
     * @param superCategory : Super category emma object.
     * @param categoryName : String category name.
     * @return Category : Emma object for Super category. Null if name is invalid.
     */
    private Category getCategory(SuperCategory superCategory, String categoryName) {
        Category category = null;
        VectorCategory vectorCategory = new VectorCategory();
        if (superCategory != null
                && superCategory.getCategories(vectorCategory) == Status.OK
                && !vectorCategory.isNull()
                && categoryName != null) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "category size: " + vectorCategory.size());
            mLogUtility.info(SiriusServiceLogIds.BROWSE_GET_CATEGORY, "getCategory()" + (int) vectorCategory.size());
            for (int i = 0; i < vectorCategory.size(); i++) {
                category = vectorCategory.at(i);
                if (!category.isNull() && categoryName.equalsIgnoreCase(category.name())) {
                    break;
                }
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getCategory failed");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "getCategory failed");
        }
        return category;
    }

    /**
     * @brief This method is used to get channel list for given category name.
     * @param superCategoryName : String super category name.
     * @param categoryName : String category name.
     * @return VectorLiveChannel : Emma live channel list object.
     */
    private VectorLiveChannel getCategoryChannelList(String superCategoryName, String categoryName) {
        Category category = getCategory(getSuperCategory(superCategoryName), categoryName);
        VectorLiveChannel vectorLiveChannel = new VectorLiveChannel();
        boolean status = category != null && getChannels(category, vectorLiveChannel) == Status.OK;
        if (!status) {
            vectorLiveChannel = null;
        }
        mLogUtility.info(SiriusServiceLogIds.SXM_GET_CATEGORY_CHANNEL_LIST_STATUS, (status ? "SUCCESS" : "FAILED"));
        return vectorLiveChannel;
    }

    /**
     * @brief  This method is used to get the meta data against channel number.
     * @param  channelNumber   : The channel number.
     * @param  needAsyncUpdate : To be set if client needs async updates.
     * @return MetaData        : Metadata object containing artist and track name.
     */
    public MetaData getMetaDataByChannelNumber(long channelNumber, boolean needAsyncUpdate) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.BROWSE_GET_METADATA_CHANNEL_NUMBER_ENTRY);
        UserData userData = new UserData();
        LiveChannel liveChannel = new LiveChannel();
        String trackName = "";
        String artistName = "";
        UInt uInt = new UInt(channelNumber);
        if (userData.getChannelByChannelNumber(liveChannel, uInt) == Status.OK) {
            if (channelNumber == SiriusxmConstants.ZERO_VALUE || liveChannel.isSubscribed()) {
                if (needAsyncUpdate) {
                    SiriusxmCommonInfo.getInstance().startMetadataUpdate(channelNumber);
                } else {
                    SiriusxmCommonInfo.getInstance().stopMetadataUpdate();
                }
                Cut cut = new Cut();
                Album album = new Album();
                VectorArtist artists = new VectorArtist();
                if (liveChannel.getLiveCut(cut) == Status.OK
                        && !cut.isNull()) {
                    trackName = cut.title();
                    if (cut.getAlbum(album) == Status.OK
                            && cut.getArtists(artists) == Status.OK
                            && !artists.empty()
                            && !artists.front().isNull()) {
                        artistName = artists.front().name();
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Error on getting artist name");
                    }
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Error on getting track name");
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Error getting SiriusXM not subscribed");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "Error getting channel details for channel number");
        }
        // For Channel0, display the Radio ID in PDT 1. So swap artist & track name
        if (channelNumber == SiriusxmConstants.ZERO_VALUE) {
            String tempValue;
            String radioId = new UserData().SAT_getRadioID();
            tempValue = artistName;
            artistName = radioId;
            trackName = tempValue;
        }
        MetaData metaData = new MetaData(channelNumber, trackName, artistName);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, metaData.toString());
        TraceLog.exitLog();
        return metaData;
    }

    /**
     * @brief This method is called for getting the live sports channel list.
     */
    public void getLiveSportsChannelList() {
        TraceLog.entryLog();
        ISportsService sportsService = ServiceUtil.getSportsService(mServiceManager);
        VectorSportsEvent vectorSportsEvents = new VectorSportsEvent();
        StatusCode statusCode = sportsService.getSportsLiveEventListAsync(vectorSportsEvents);
        long status = statusCode.getMStatusCode();
        mLogUtility.info(SiriusServiceLogIds.BROWSE_GET_LIVE_SPORTS_CHANNEL_LIST, "Value of status code:" + status);
        if (statusCode.isSuccessful()) {
            int vectorSportsEventsSize = (int) vectorSportsEvents.size();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "SportsEvent count : "
                    + vectorSportsEventsSize);
            mLogUtility.info(SiriusServiceLogIds.BROWSE_GET_LIVE_SPORTS_CHANNEL,  vectorSportsEventsSize);
            processSportsEvent(vectorSportsEvents);
        } else {
            SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                    .notifyLiveSportsList(Collections.emptyList());
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "getLiveSportsChannelList : getSportsLiveEventListAsync status : failed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to process sports event for browse.
     * @param vectorSportsEvent : Emma sports event list.
     */
    private void processSportsEvent(@NonNull VectorSportsEvent vectorSportsEvent) {
        if (vectorSportsEvent.isNull() || vectorSportsEvent.empty()) {
            SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                    .notifyLiveSportsList(Collections.emptyList());
        } else {
            ArrayList<MetadataInfo> eventInfoList = new ArrayList<>();
            int eventSize = (int) vectorSportsEvent.size();
            AsyncResult<String> callBack = getSportsLiveEventListCallBack(
                    eventSize * SiriusxmConstants.INDEX_TWO, eventInfoList);
            for (int index = 0; index < eventSize; index++) {
                SportsEvent event = vectorSportsEvent.at(index);
                MetadataInfo info = new MetadataInfo();
                String sportsState = getSportsEventState(event.state().get());
                if (sportsState.equalsIgnoreCase(SiriusxmConstants.SiriusxmGameState.FINAL)
                        || sportsState.equalsIgnoreCase(SiriusxmConstants.SiriusxmGameState.IN_PROGRESS)
                        || sportsState.equalsIgnoreCase(SiriusxmConstants.SiriusxmGameState.PREGAME)) {
                    eventInfoList.add(info);
                    info.setSportsEventText(event.title());
                    LiveChannel liveChannel = new LiveChannel();
                    StringBuilder stringBuilder = new StringBuilder();
                    stringBuilder.append(event.title());
                    stringBuilder.append(" Status:");
                    Status status = event.getChannel(liveChannel);
                    stringBuilder.append(status.toString());
                    if (status == Status.OK) {
                        long lng = liveChannel.channelNumber();
                        info.setChannelNumber(lng);
                        stringBuilder.append(" ChNum:").append(lng);
                        boolean subscribed = liveChannel.isSubscribed();
                        info.setIsSubscribed(subscribed);
                        stringBuilder.append(" ChSub:").append(subscribed);
                        boolean freeToAir = liveChannel.isFreeToAir();
                        info.setIsFreeToAir(freeToAir);
                        stringBuilder.append(" ChFTA:").append(freeToAir);
                        boolean upSellStatusForLiveChannel = SiriusxmCommonInfo.getInstance()
                                .getUpsellStatusForLiveChannel(liveChannel);
                        info.setIsUpSell(upSellStatusForLiveChannel);
                        stringBuilder.append(" ChUpSel:").append(upSellStatusForLiveChannel);
                    }
                    log(SiriusxmConstants.TAG, stringBuilder.toString(),
                            SiriusServiceLogIds.BROWSE_GET_SPORTS_LIVE_EVENT_LIST_INFO);
                    info.setGameVisitorScore(String.valueOf(event.awayTeamScore()));
                    info.setGameHomeScore(String.valueOf(event.homeTeamScore()));
                    info.setGameTime(event.getCurrentDivisionDisplayString());
                    info.setGameState(sportsState);
                    getSportTeamInfo(event, eventInfoList, index, SxmConstants.HOME_LOGO, callBack);
                    getSportTeamInfo(event, eventInfoList, index, SxmConstants.VISITOR_LOGO, callBack);
                } else {
                    callBack.success(SxmConstants.NO_LIVE_GAMES);
                }
            }
        }
    }

    /**
     * @brief This method is called to get th sports live event async callback.
     * @param eventSize : Sports event total size.
     * @param eventInfoList : Local list maintained to save all details for sports event.
     * @return AsyncResult : AsyncResult callback object.
     */
    @NonNull
    private AsyncResult<String> getSportsLiveEventListCallBack(int eventSize, ArrayList<MetadataInfo> eventInfoList) {
        Counter counter = new Counter(eventSize);
        return new AsyncResult<String>() {
            @Override
            public void success(String value) {
                counter.incrementCount();
                if (counter.isLimitReached()) {
                    mLogUtility.info(SiriusServiceLogIds.BROWSE_LIVE_SPORTS_NOTIFICATION_ENTRY);
                    SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                            .notifyLiveSportsList(eventInfoList);
                }
            }
        };
    }

    /**
     * @brief This method is called for getting the live sports game State.
     * @param sportsEventState : Object of SportsEventState.
     * @return sportsEvent : Sports event is returned.
     */
    private String getSportsEventState(SportsEventState sportsEventState) {
        String sportsEvent = "";
        if (sportsEventState != null) {
            if (sportsEventState == SportsEventState.InProgress) {
                sportsEvent = SiriusxmConstants.SiriusxmGameState.IN_PROGRESS;
            } else if (sportsEventState == SportsEventState.Final) {
                sportsEvent = SiriusxmConstants.SiriusxmGameState.FINAL;
            } else if (sportsEventState == SportsEventState.Pregame) {
                sportsEvent = SiriusxmConstants.SiriusxmGameState.PREGAME;
            } else if (sportsEventState == SportsEventState.Delayed) {
                sportsEvent = SiriusxmConstants.SiriusxmGameState.DELAYED;
            } else if (sportsEventState == SportsEventState.Scheduled) {
                // CACDF-77623
                sportsEvent = SiriusxmConstants.SiriusxmGameState.UPCOMING;
            } else if (sportsEventState == SportsEventState.Suspended) {
                sportsEvent = SiriusxmConstants.SiriusxmGameState.SUSPENDED;
            } else if (sportsEventState == SportsEventState.Rescheduled) {
                sportsEvent = SiriusxmConstants.SiriusxmGameState.RESCHEDULED;
            } else if (sportsEventState == SportsEventState.Terminated) {
                sportsEvent = SiriusxmConstants.SiriusxmGameState.TERMINATED;
            } else if (sportsEventState == SportsEventState.Abandoned) {
                sportsEvent = SiriusxmConstants.SiriusxmGameState.ABANDONED;
            } else if (sportsEventState == SportsEventState.Unknown) {
                sportsEvent = SiriusxmConstants.SiriusxmGameState.UNKNOWN;
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Unhandled event state");
            }
            mLogUtility.info(SiriusServiceLogIds.SXM_GET_SPORTS_EVENT_STATE,
                     sportsEventState + " sportsEvent : " + sportsEvent);
        }
        return sportsEvent;
    }

    /**
     * @param sportsEvent          : SportsEvent object.
     * @param sportsEventInfoList  : Local list maintained to save all details for sports event.
     * @param index                : Index against each sports event.
     * @param teamType             : Home team type or visitor team type.
     * @param asyncResult          : AsyncResult callback object.
     * @brief This method is used to get the home/away team name against each sports event.
     */
    public void getSportTeamInfo(@NonNull SportsEvent sportsEvent,
                                 @NonNull List<MetadataInfo> sportsEventInfoList,
                                 final int index,
                                 @NonNull final String teamType,
                                 @NonNull AsyncResult<String> asyncResult) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getting async team at[" + index + "] " + teamType);
        mLogUtility.info(SiriusServiceLogIds.BROWSE_GET_LIVE_SPORTS_TEAM_NAME_ENTRY);
        SportsTeam sportsTeam = new SportsTeam() {
            @Override
            public void onResult() {
                super.onResult();
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "at[" + index + "] " + teamType + " : OnResult with status : " + status());
                mLogUtility.info(SiriusServiceLogIds.SXM_GET_SPORTS_TEAM_INFO_API_STATUS,
                        "at[" + index + "] " + teamType + " : OnResult with status : " + status());
                if (!isNull()) {
                    if (status() == AsyncStatus.OK) {
                        String uriString;
                        uriString = SiriusxmObjectConverter.getUriFromFile(
                                getSportsLogoFileName(leagueId(), teamId()),
                                getSportsDirectoryName()).toString();
                        if (teamType.equals(SxmConstants.HOME_LOGO)) {
                            sportsEventInfoList.get(index).setHomeTeamName(name());
                            sportsEventInfoList.get(index).setHomeTeamAbvn(abbreviation());
                            sportsEventInfoList.get(index).setHomeLogo(uriString);
                        } else {
                            sportsEventInfoList.get(index).setAwayTeamName(name());
                            sportsEventInfoList.get(index).setAwayTeamAbvn(abbreviation());
                            sportsEventInfoList.get(index).setVisitorLogo(uriString);
                        }
                        FwImages.getSportsTeamLogo(this, asyncResult, null);
                    } else {
                        asyncResult.success("team fetch failed not expected");
                    }
                }
            }
        };
        if (teamType.equals(SxmConstants.HOME_LOGO)) {
            sportsEvent.getHomeTeamAsync(sportsTeam);
        } else {
            sportsEvent.getAwayTeamAsync(sportsTeam);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to send notification with super category list.
     * @param superCategoryNameList : List of super categories.
     * @param counter : Counter size.
     */
    private void sendSuperCategoryNotification(List<CategoryInfo> superCategoryNameList, Counter counter) {
        TraceLog.entryLog();
        CategoryInfoList categoryInfoList = new CategoryInfoList();
        mLogUtility.info(SiriusServiceLogIds.BROWSE_CATEGORY_NOTIFICATION_ENTRY,
                "sendSuperCategoryNotification()");
        counter.incrementCount();
        if (counter.isLimitReached()) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Notifying super category list"
                    + superCategoryNameList);
            categoryInfoList.setSuperCategoryList(superCategoryNameList);
            SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                    .notifySuperCategoryList(categoryInfoList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to send notification with category list.
     * @param superCategoryName : Super category name.
     * @param categoryList : Category list info.
     * @param counter : Counter size.
     */
    private void sendCategoryNotification(String superCategoryName, List<CategoryInfo> categoryList, Counter counter) {
        TraceLog.entryLog();
        CategoryInfoList categoryInfoList = new CategoryInfoList();
        mLogUtility.info(SiriusServiceLogIds.BROWSE_CATEGORY_NOTIFICATION_ENTRY,
                "sendCategoryNotification()");
        counter.incrementCount();
        if (counter.isLimitReached()) {
            categoryInfoList.setSuperCategoryName(superCategoryName);
            categoryInfoList.setCategoryList(categoryList);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Notifying category list" + categoryInfoList);
            SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                    .notifyCategoryList(categoryInfoList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to get channel list for category.
     * @param  category          : Emma category object to fetch channel list.
     * @param  vectorLiveChannel : Emma object of channel list.
     * @return status            : Status of api call.
     */
    private Status getChannels(Category category, VectorLiveChannel vectorLiveChannel) {
        Status status = null;
        boolean isMature = SiriusxmCommonInfo.getInstance().isBlockExplicit();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "isMature: " + (isMature ? "enabled" : "disabled"));
        mLogUtility.info(SiriusServiceLogIds.BROWSE_GET_CHANNELS, "isMature: " + (isMature ? "enabled" : "disabled"));
        if (vectorLiveChannel != null) {
            if (isMature) {
                status = category.getChannels(vectorLiveChannel, getIsMatureFilter());
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "getChannels(mature filter false) - size " + vectorLiveChannel.size());
            } else {
                status = category.getChannels(vectorLiveChannel);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getChannels - size " + vectorLiveChannel.size());
            }
        }
        return status;
    }

    /**
     * @brief  This method is used to get the block explicit filter object.
     * @return liveChannelFilter : Emma object for filtering channel list api.
     */
    private LiveChannelFilter getIsMatureFilter() {
        mLogUtility.info(SiriusServiceLogIds.BROWSE_GET_ISMATURE_FILTER_ENTRY);
        LiveChannelAttribute liveChannelAttribute = new LiveChannelAttribute();
        liveChannelAttribute.setM_attribute(LiveChannel.FilterAttributes.Mature);
        liveChannelAttribute.setM_value(new Bool(false));
        VectorLiveChannelAttribute vectorLiveChannelAttribute = new VectorLiveChannelAttribute();
        vectorLiveChannelAttribute.push_back(liveChannelAttribute);
        return new LiveChannelFilter(vectorLiveChannelAttribute);
    }

    /**
     * @brief This method is called to cancel async task if running.
     */
    public void onShutdown() {
        TraceLog.entryLog();
        if (mAsyncTask != null) {
            mAsyncTask.cancel(false);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "mAsyncTask.cancel(true)");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for getting the For You list.
     */
    public void getForYouList() {
        TraceLog.entryLog();
        log("getForYouList called", SiriusServiceLogIds.FOR_YOU_RECOMMANDATION_INFO);
        getRecommendations(new AsyncResult<Recommendations>() {
            @Override
            public void success(Recommendations value) {
                log("Recommendations result", SiriusServiceLogIds.FOR_YOU_RECOMMANDATION_INFO);
                if (value != null) {
                    extractRecommendations(value);
                } else {
                    log("getRecommendations returned null", SiriusServiceLogIds.FOR_YOU_RECOMMANDATION_INFO);
                    sendForYouNotification(Collections.emptyList());
                }
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to send notification with for you list.
     * @param forYouInfoList : List containing for you contents.
     */
    private void sendForYouNotification(List<ForYouInfo> forYouInfoList) {
        TraceLog.entryLog();
        int size = forYouInfoList.size();
        log("ForYou notifying list size" + size, SiriusServiceLogIds.FOR_YOU_API_INFO);
        for (int i = 0; i < size; i++) {
            log(forYouInfoList.get(i).toString(), SiriusServiceLogIds.FOR_YOU_API_INFO);
        }
        SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                .notifyForYouList(forYouInfoList);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to get async result object for recommendations.
     * @param recommendationsAsyncResult : Async result object for ForYou list api.
     */
    private void getRecommendations(AsyncResult<Recommendations> recommendationsAsyncResult) {
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        Recommendations recommendations = new Recommendations() {
            @Override
            public void onResult() {
                super.onResult();
                log("getRecommendationsForYouAsync OnResult :" + status().toString(),
                        SiriusServiceLogIds.FOR_YOU_RECOMMANDATION_INFO);
                if (status() == AsyncStatus.OK) {
                    recommendationsAsyncResult.success(this);
                } else {
                    recommendationsAsyncResult.success(null);
                }
            }
        };
        userDataService.getRecommendationsForYouAsync(recommendations);
    }

    /**
     * @brief This method is used to extract recommendations from sports and live channels.
     * @param recommendations : Instance of Recommendations class.
     */
    private void extractRecommendations(Recommendations recommendations) {
        TraceLog.entryLog();
        int liveChannelSize = 0;
        int sportsEventsSize = 0;
        int forYouCount = 0;
        VectorLiveChannel vectorLiveChannel = new VectorLiveChannel();
        VectorSportsEvent vectorSportsEvents = new VectorSportsEvent();
        Status recommendationsChannelStatus = recommendations.getChannels(vectorLiveChannel);
        Status recommendationsSportStatus = recommendations.getSports(vectorSportsEvents);
        if (recommendationsChannelStatus == Status.OK) {
            log("forYou vectorLiveChannel is null " + vectorLiveChannel.isNull(),
                    SiriusServiceLogIds.FOR_YOU_API_INFO);
            liveChannelSize = (int) vectorLiveChannel.size();
            if (liveChannelSize > 0) {
                forYouCount++;
            }
        }
        if (recommendationsSportStatus == Status.OK) {
            log("forYou vectorSportsEvents is null " + vectorSportsEvents.isNull(),
                    SiriusServiceLogIds.FOR_YOU_API_INFO);
            sportsEventsSize = (int) vectorSportsEvents.size();
            if (sportsEventsSize > 0) {
                forYouCount++;
            }
        }
        List<ForYouInfo> forYouList = new ArrayList<>();
        log("forYou async count " + forYouCount, SiriusServiceLogIds.FOR_YOU_API_INFO);
        Counter forYouListCounter = new Counter(forYouCount);
        AsyncResult<String> forYouResult = getForYouListResult(forYouList, forYouListCounter);
        Counter channelCounter = new Counter(liveChannelSize);
        AsyncResult<String> channelResult = getForYouChannelResult(forYouList, forYouResult, channelCounter);
        Counter sportCounter = new Counter(sportsEventsSize * SxmConstants.THREE);
        AsyncResult<String> sportsResult = getForYouSportsLogoResult(forYouList, forYouResult, sportCounter);
        AsyncResult<SportsTeam> teamResult = getForYouSportsTeamResult(forYouList, sportsResult);
        log("ForYou getChannels " + recommendationsChannelStatus.toString()
                + "size: " + liveChannelSize, SiriusServiceLogIds.FOR_YOU_API_INFO);
        log("ForYou getSports " + recommendationsSportStatus.toString()
                + "size: " + sportsEventsSize, SiriusServiceLogIds.FOR_YOU_API_INFO);
        if (recommendationsChannelStatus == Status.OK) {
            getForYouChannelInformation(forYouList, vectorLiveChannel, channelResult);
        }
        if (recommendationsSportStatus == Status.OK) {
            getForYouSportsInformation(forYouList, vectorSportsEvents, liveChannelSize, sportsResult, teamResult);
        }
        if (recommendationsChannelStatus != Status.OK && recommendationsSportStatus != Status.OK) {
            sendForYouNotification(Collections.emptyList());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to get the ForYou channel information.
     * @param forYouInfoList       : Array list of ForYou list.
     * @param vectorLiveChannel    : For you vector channel list from emma.
     * @param forYouChannelResult  : Result object for channel logo uri.
     */
    private void getForYouChannelInformation(List<ForYouInfo> forYouInfoList,
                                             VectorLiveChannel vectorLiveChannel,
                                             AsyncResult<String> forYouChannelResult) {
        TraceLog.entryLog();
        if (!vectorLiveChannel.isNull()) {
            int liveChannelSize = (int) vectorLiveChannel.size();
            for (int i = 0; i < liveChannelSize; i++) {
                LiveChannel liveChannel = vectorLiveChannel.at(i);
                ForYouInfo forYouInfo = SiriusxmObjectConverter.getInstance().getForYouChannelTileInfo(liveChannel);
                forYouInfoList.add(forYouInfo);
                getForYouTileBg(liveChannel, i, forYouChannelResult);
            }
        } else {
            log("vectorLiveChannel is null", SiriusServiceLogIds.FOR_YOU_CHANNEL_INFO);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to get the sports information for ForYou list.
     * @param forYouList         : For you final list object.
     * @param vectorSportsEvents : Sports event emma object.
     * @param liveChannelSize    : Live channel list size.
     * @param sportsResult       : Sports result object.
     * @param teamResult         : Team result object.
     */
    private void getForYouSportsInformation(List<ForYouInfo> forYouList,
                                            VectorSportsEvent vectorSportsEvents,
                                            int liveChannelSize,
                                            AsyncResult<String> sportsResult,
                                            AsyncResult<SportsTeam> teamResult) {
        TraceLog.entryLog();
        if (!vectorSportsEvents.isNull()) {
            int sportsEventsSize = (int) vectorSportsEvents.size();
            for (int i = 0; i < sportsEventsSize; i++) {
                SportsEvent sportsEvent = vectorSportsEvents.at(i);
                LiveChannel liveChannel = new LiveChannel();
                Status status = sportsEvent.getChannel(liveChannel);
                log("sportsEvent.getChannel: " + status.toString(), SiriusServiceLogIds.FOR_YOU_SPORTS_INFO);
                ForYouInfo forYouInfo = SiriusxmObjectConverter.getInstance().getForYouSportsTileInfo(sportsEvent);
                forYouList.add(forYouInfo);
                getForYouTileBg(liveChannel, liveChannelSize + i, sportsResult);
                getForYouSportTeam(sportsEvent, liveChannelSize + i, SxmConstants.FOR_YOU_SPORTS_HOME, teamResult);
                getForYouSportTeam(sportsEvent, liveChannelSize + i, SxmConstants.FOR_YOU_SPORTS_AWAY, teamResult);
            }
        } else {
            log("vectorSportsEvents is null", SiriusServiceLogIds.FOR_YOU_SPORTS_INFO);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief THis method is called to get async object for sports team.
     * @param forYouInfoList       : Array list of ForYou list.
     * @param forYouSportsResult   : Sports team logo async object.
     * @return AsyncResult         : Object method success which invoke for sports team.
     */
    private AsyncResult<SportsTeam> getForYouSportsTeamResult(List<ForYouInfo> forYouInfoList,
                                                              AsyncResult<String> forYouSportsResult) {
        return new AsyncResult<SportsTeam>() {
            @Override
            public void success(SportsTeam value, Object data) {
                setSportsTeamAsyncData(value, (Bundle) data);
            }

            /**
             * @brief This method is called to set sports team data.
             * @param value : Sports team emma object.
             * @param data  : Data sent to be returned.
             */
            private void setSportsTeamAsyncData(SportsTeam value, Bundle data) {
                int index = data.getInt(SxmConstants.LIST_INDEX_KEY);
                short type = data.getShort(SxmConstants.FOR_YOU_TYPE_KEY);
                String message = "forYouSportTeamResult[" + index + "]: " + type + "value: " + value;
                log(message, SiriusServiceLogIds.FOR_YOU_SPORTS_TEAM_ASYNC_RESULT);
                switch (type) {
                    case SxmConstants.FOR_YOU_SPORTS_HOME:
                        data.putInt(SxmConstants.FOR_YOU_TYPE_KEY, SxmConstants.FOR_YOU_SPORTS_HOME_ICON);
                        if (value != null) {
                            forYouInfoList.get(index).setHomeTeamName(value.name());
                            forYouInfoList.get(index).setHomeTeamAbvn(value.abbreviation());
                            log("name: " + value.name() + ",abv: " + value.abbreviation(),
                                    SiriusServiceLogIds.FOR_YOU_SPORTS_TEAM_ASYNC_RESULT);
                            FwImages.getSportsTeamLogo(value, forYouSportsResult, data);
                        } else {
                            forYouSportsResult.notifySuccess(null, data);
                        }
                        break;

                    case SxmConstants.FOR_YOU_SPORTS_AWAY:
                        data.putInt(SxmConstants.FOR_YOU_TYPE_KEY, SxmConstants.FOR_YOU_SPORTS_AWAY_ICON);
                        if (value != null) {
                            forYouInfoList.get(index).setAwayTeamName(value.name());
                            forYouInfoList.get(index).setAwayTeamAbvn(value.abbreviation());
                            FwImages.getSportsTeamLogo(value, forYouSportsResult, data);
                            log("name: " + value.name() + ",abv: " + value.abbreviation(),
                                    SiriusServiceLogIds.FOR_YOU_SPORTS_TEAM_ASYNC_RESULT);
                        } else {
                            forYouSportsResult.notifySuccess(null, data);
                        }
                        break;

                    default:
                        log("Default case never expected",
                                SiriusServiceLogIds.FOR_YOU_SPORTS_TEAM_ASYNC_RESULT);
                        break;
                }
            }
        };
    }

    /**
     * @brief This method is called to get async object for sports logos.
     * @param forYouInfoList       : Array list of ForYou list.
     * @param forYouListResult     : Final result object for final list
     * @param forYouSportCounter   : Sports logo counter with sport list size multiplied
     *                               with 3 async calls.
     * @return AsyncResult         : Object method success which invoke for sports logo.
     */
    private AsyncResult<String> getForYouSportsLogoResult(List<ForYouInfo> forYouInfoList,
                                                          AsyncResult<String> forYouListResult,
                                                          Counter forYouSportCounter) {
        return new AsyncResult<String>() {
            @Override
            public void success(String value, Object data) {
                forYouSportCounter.incrementCount();
                setSportsLogoAsyncData(value, (Bundle) data);
                if (forYouSportCounter.isLimitReached()) {
                    forYouListResult.success("forYouSports");
                }
            }

            /**
             * @param value : Logo uri string.
             * @param data  : Data passed for async calls.
             * @brief This method will parse the return object and update the logo uri in correct field.
             */
            private void setSportsLogoAsyncData(String value, Bundle data) {
                int index = data.getInt(SxmConstants.LIST_INDEX_KEY);
                String message = "forYouSportsResult[" + index + "]: " + value;
                log(message, SiriusServiceLogIds.FOR_YOU_IMAGE_ASYNC_RESULT);
                switch (data.getShort(SxmConstants.FOR_YOU_TYPE_KEY)) {
                    case SxmConstants.FOR_YOU_BG:
                        forYouInfoList.get(index).setTileBackgroundUri(value);
                        break;
                    case SxmConstants.FOR_YOU_SPORTS_HOME_ICON:
                        forYouInfoList.get(index).setHomeTeamLogoUri(value);
                        break;
                    case SxmConstants.FOR_YOU_SPORTS_AWAY_ICON:
                        forYouInfoList.get(index).setAwayTeamLogoUri(value);
                        break;
                    default:
                        break;
                }
            }
        };
    }

    /**
     * #brief This method will return async object for channels in for you list.
     * @param forYouInfoList       : Array list of ForYou list.
     * @param forYouListResult     : Final result object for final list
     * @param forYouChannelCounter : Channel counter with channel list size.
     * @return AsyncResult         : Method success which invoke for channel logo.
     */
    private AsyncResult<String> getForYouChannelResult(List<ForYouInfo> forYouInfoList,
                                                       AsyncResult<String> forYouListResult,
                                                       Counter forYouChannelCounter) {
        return new AsyncResult<String>() {
            @Override
            public void success(String value, Object data) {
                forYouChannelCounter.incrementCount();
                int index = ((Bundle) data).getInt(SxmConstants.LIST_INDEX_KEY);
                String message = "forYouChannelResult[" + index + "]: " + value;
                log(message, SiriusServiceLogIds.FOR_YOU_CHANNEL_INFO);
                forYouInfoList.get(index).setTileBackgroundUri(value);
                if (forYouChannelCounter.isLimitReached()) {
                    forYouListResult.success("forYouChannel");
                }
            }
        };
    }

    /**
     * #brief This method will return async object for final for you list.
     * @param forYouInfoList    : Array list of ForYou list.
     * @param forYouListCounter : Counter object for getting final list.
     * @return AsyncResult      : Method success which invoke for final list.
     */
    private AsyncResult<String> getForYouListResult(List<ForYouInfo> forYouInfoList,
                                                    Counter forYouListCounter) {
        return new AsyncResult<String>() {
            @Override
            public void success(String value) {
                forYouListCounter.incrementCount();
                log("final ForYou result " + value, SiriusServiceLogIds.FOR_YOU_FINAL_RESULT_ASYNC);
                if (forYouListCounter.isLimitReached()) {
                    sendForYouNotification(forYouInfoList);
                }
            }
        };
    }

    /**
     * @brief This method is called to get the sports team for ForYou list.
     * @param sportsEvent     : Sports event to get the sports team.
     * @param index           : Index against each sports event.
     * @param teamType        : Team type home or away.
     * @param sportTeamResult : Async result for sports team.
     */
    private void getForYouSportTeam(SportsEvent sportsEvent, int index,
                                    short teamType, AsyncResult<SportsTeam> sportTeamResult) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(SxmConstants.LIST_INDEX_KEY, index);
        SportsTeam sportsTeam = new SportsTeam() {
            @Override
            public void onResult() {
                super.onResult();
                if (!isNull()) {
                    log("sportsTeam onResult[" + index + "," + teamType + "] "
                            + status().toString(), SiriusServiceLogIds.FOR_YOU_SPORTS_TEAM_ASYNC_RESULT);
                    if (status() == AsyncStatus.OK) {
                        sportTeamResult.notifySuccess(this, bundle);
                    } else {
                        sportTeamResult.notifySuccess(null, bundle);
                    }
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "getForYouSportTeam : Sports Team is null");
                }
            }
        };
        if (teamType == SxmConstants.FOR_YOU_SPORTS_HOME) {
            sportsEvent.getHomeTeamAsync(sportsTeam);
            bundle.putShort(SxmConstants.FOR_YOU_TYPE_KEY, SxmConstants.FOR_YOU_SPORTS_HOME);
        } else {
            sportsEvent.getAwayTeamAsync(sportsTeam);
            bundle.putShort(SxmConstants.FOR_YOU_TYPE_KEY, SxmConstants.FOR_YOU_SPORTS_AWAY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get the tile background against each channel.
     * @param channel     : Live Channel object.
     * @param index       : Index against each sports event.
     * @param asyncResult : Async result object to get logo uri.
     */
    private void getForYouTileBg(final LiveChannel channel, final int index,
                                 AsyncResult<String> asyncResult) {
        TraceLog.entryLog();
        String message = "getForYouTileBg ch_no: " + channel.channelNumber() + ",index: " + index;
        log(message, SiriusServiceLogIds.FOR_YOU_TILE_BG);
        Category category = new Category();
        Status status = channel.getPrimaryCategory(category);
        log("getPrimaryCategory" + status.toString() + ",isnull: " + category.isNull(),
                SiriusServiceLogIds.FOR_YOU_TILE_BG);
        Bundle bundle = new Bundle();
        bundle.putShort(SxmConstants.FOR_YOU_TYPE_KEY, SxmConstants.FOR_YOU_BG);
        bundle.putInt(SxmConstants.LIST_INDEX_KEY, index);
        FwImages.getCategoryBackground(category, bundle, asyncResult);
        TraceLog.exitLog();
    }
}
