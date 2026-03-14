/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.hmi;

import android.content.Intent;

public interface IHMINotifier {
    void errorMessageToHMI(String message, int code);
    void progressMessageToHMI(int progress, int phase, int attempt);
    void sendEventToHMI(Intent intent);
    void updateCompleteToHMI(String text);
    void updateRebootToHMI();
    void updateRequestToHMI();
    void setInstallationTime(int time);
    void rollBackProgressToHMI(int progress, int code);
}
