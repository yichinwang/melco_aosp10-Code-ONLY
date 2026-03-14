/**
 * @file        MtpBrowse.java
 * @brief       This class is responsible for Mtp browse related tasks.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen P G
 */

package com.mitsubishielectric.ahu.appservice.mtpservice;

import com.mitsubishielectric.ahu.appservice.mtpservice.mtpbrowserclient.MtpServiceClient;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;


/**
 * @brief This class is responsible for Mtp browse related tasks.
 */
public class MtpBrowse {

    /**
     * Member variable for keeping the instance of MtpServiceNotification.
     */
    IMtpServiceNotification mMtpServiceNotification;

    /**
     * Member variable for keeping the instance of MtpServiceNotification.
     */
    MtpServiceClient mMtpServiceClient = MtpServiceClient.getInstance();

    /**
     * @brief Constructor for initialization.
     */
    public MtpBrowse(IMtpServiceNotification mtpServiceNotification) {
        TraceLog.entryLog();
        mMtpServiceNotification = mtpServiceNotification;
        TraceLog.exitLog();
    }

    /**
     * @brief Method for initialization.
     * @return : boolean to check whether browse is initialized
     */
    public boolean initBrowse() {
        TraceLog.entryLog();
        //initBrowse API is not implemented for MTP.
        TraceLog.exitLog();
        return false;
    }

    /**
     * @brief Method for deinitialize browser service.
     */
    public void deInitBrowserService() {
        TraceLog.entryLog();
        //deInitBrowserService API is not implemented for MTP.
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get size of search list.
     * @param keyword : Search keyword
     * @return int : Size of search list
     */
    public int searchMedia(String keyword) {
        TraceLog.entryLog();
        //searchMedia API is not implemented for MTP.
        TraceLog.exitLog();
        return 0;
    }

    /**
     * @brief Function to get category list size.
     * @param browseContext : Browse context
     * @returns int : Number of songs.
     */
    public int getCategoryListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpServiceClient.getCategoryListSize(browseContext);
    }

    /**
     * @brief Function to get category list item
     * @param browseFilter : Browse filter
     */
    public void getCategoryListItems(BrowseFilter browseFilter)  {
        TraceLog.entryLog();
        mMtpServiceClient.getCategoryListItems(browseFilter);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get folder list size.
     * @param browseContext : Browse context
     * @returns int : Number of songs.
     */
    public int getFolderListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpServiceClient.getFolderListSize(browseContext);
    }

    /**
     * @brief Function to get folder list item
     * @param browseFilter : Browse filter
     */
    public void getFolderItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        mMtpServiceClient.getFolderItems(browseFilter);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get search list items size
     * @param searchString : keyword for search
     * @param categoryType : category type value
     * @return int : search list size
     */
    public int getSearchItemSize(String searchString, int categoryType)  {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpServiceClient.getSearchItemSize(searchString, categoryType);
    }

    /**
     * @brief Function to get AbcSectionIndex table.
     * @return AbcSectionIndex : AbcSectionIndex table
     */
    public List<AbcSectionIndex> getAbcIndexTable() {
        return mMtpServiceClient.getAbcIndexTable();
    }

    /**
     * @brief Function to get current track list size
     * @return int : current track list size
     */
    public int getCurrentTrackListSize() {
        return mMtpServiceClient.getCurrentTrackListSize();
    }

    /**
     * @brief Function to get current track list item
     * @param startIndex : start index of  current track list
     * @param count : count of current track list
     */
    public void getCurrentTrackListItems(int startIndex, int count) {
        mMtpServiceClient.getCurrentTrackListItems(startIndex, count);
    }

    /**
     * @brief This function is to get search character candidates
     * @return String : search character candidates
     */
    public String getSearchCharacterCandidates() {
        return mMtpServiceClient.getSearchCharacterCandidates();
    }

    /**
     * @brief Method to get the status of current playing list
     * @param browseContext : browse context
     * @return boolean : current playing list status
     */
    public boolean isCurrentPlayingList(BrowseContext browseContext) {
        return mMtpServiceClient.isCurrentPlayingList(browseContext);
    }
}
