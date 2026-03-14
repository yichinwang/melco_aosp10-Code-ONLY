/**
 * @file        PhonebookStatusData.java
 * @brief       This class is used get information on phonebook download/data statuses
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Nikhil Raj
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

public class PhonebookStatusData {

    /**
     * Variable used to store download state
     */
    private int mDownloadState;

    /**
     * Variable used to store pbapstatuschanged status
     */
    private boolean mNotifiedPbapStatusChanged;

    /**
     * @brief Getter method to return download state
     * @return int : download status
     */
    public int getDownloadState() {
        return mDownloadState;
    }

    /**
     * @brief Method to set download state
     * @param downloadState : download state
     */
    public void setDownloadState(int downloadState) {
        this.mDownloadState = downloadState;
    }

    /**
     * @brief method to get pbapstatuschanged status
     * @return boolean : returns whether pbapstatuschanged is invoked or not
     */
    public boolean isNotifiedPbapStatusChanged() {
        return mNotifiedPbapStatusChanged;
    }

    /**
     * @brief Method to set pbapstatuschanged status
     * @param notifiedPbapStatusChanged : pbapstatuschanged status
     */
    public void setNotifiedPbapStatusChanged(boolean notifiedPbapStatusChanged) {
        this.mNotifiedPbapStatusChanged = notifiedPbapStatusChanged;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("PhonebookStatusData");
        sb.append("{mDownloadState:").append(mDownloadState);
        sb.append(",mNotifiedPbapStatusChanged:").append(mNotifiedPbapStatusChanged);
        sb.append("}");
        return sb.toString();
    }
}