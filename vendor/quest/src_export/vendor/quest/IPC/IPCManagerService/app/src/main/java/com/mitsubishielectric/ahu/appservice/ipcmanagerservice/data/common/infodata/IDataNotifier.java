package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata;

public interface IDataNotifier {

    /**
     * @breif Method to get the actual direction info code.
     * @param info local info code.
     * @return Actual info code.
     */
    Byte getDirectionInfoCode(String info);

    /**
     * @breif Method to get the actual media info code.
     * @param info local info code.
     * @return Actual info code.
     */
    Byte getMediaInfoCode(Integer info);

    /**
     * @breif Method to get the actual phone info code.
     * @param info local info code.
     * @return Actual info code.
     */
    Byte getPhoneInfoCode(Integer info);

    /**
     * @breif Method to get the actual Phone browsing info code.
     * @param info local info code.
     * @return Actual info code.
     */
    Byte getPhoneBrowsingInfoCode(Integer info);

    /**
     * @breif Method to get the actual center cluster button info code.
     * @param info local info code.
     * @return Actual info code.
     */
    Byte getCenterClusterButtonInfoCode(String info);

    /**
     * @breif Method to get the actual left arrow cluster button info code.
     * @param info local info code.
     * @return Actual info code.
     */
    Byte getLeftArrowClusterButtonInfoCode(String info);

    /**
     * @breif Method to get the actual right arrow cluster button info code.
     * @param info local info code.
     * @return Actual info code.
     */
    Byte getRightArrowClusterButtonInfoCode(String info);

    /**
     * @breif Method to get the actual Turn by Turn info code.
     * @param info local info code.
     * @return Actual info code.
     */
    Byte getTurnByTurnInfoCode(int info);

    /**
     * @breif Method to get the actual Turn by Turn info code.
     * @param info local info code.
     * @return Actual info code.
     */
    String getTurnByTurnPictogramId(int info);

    /**
     * @bried Method to get the model name.
     * @return Name
     */
    String getModelName();

    /**
     * @return unit
     * @brief Method to get Tbt unit
     */
    int getTbtUnit(int unit);

}
