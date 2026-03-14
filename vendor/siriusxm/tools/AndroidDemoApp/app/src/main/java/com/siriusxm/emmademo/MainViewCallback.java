package com.siriusxm.emmademo;

import android.graphics.Bitmap;

import com.siriusxm.emma.generated.Category;
import com.siriusxm.emma.generated.SportsEvent;
import com.siriusxm.emma.generated.SuperCategory;
import com.siriusxm.emma.generated.UserNotification;
import com.siriusxm.emma.generated.VectorSearchResults;

interface MainViewCallback extends TaskCallback {
    void updateChannelLogo(long fencingToken, boolean hasImage, Bitmap channelLogo);
    void updateBackgroundImage(long fencingToken, boolean hasImage, Bitmap backgroundImage);
    void updateAlbumArt(long fencingToken, boolean hasImage, Bitmap image);
    void updateTuneInfo(long fencingToken, String text, String extraText, Long endTime);
    void updateChannelNumber(long chNumber);
    void requestProcessSearchResults(boolean status, String searchTerm, VectorSearchResults results);

    void receivedWelcomeMessage();
    void receivedMessage(UserNotification message);

    void requestAuthData();
    void updateFirmwareStatus(String text);

    void displayPresetSportsDialog(SportsEvent sportsEvent);

    void showSpinner();
    void hideSpinner();

    void updateSkipLimits(boolean isBackwardSkipAllowed, int backSkipLimit, boolean isForwardSkipAllowed, int forwardSkipLimit);

    void showSwitchSource(boolean isSwitchToIp);
    void hideSwitchSource();

    void updateSignalStatus(String status);
    void updateAudioStatus(String status);

    void displaySuperCategoryDialog(SuperCategory superCategory);
    void displayCategoryDialog(Category category);
}
