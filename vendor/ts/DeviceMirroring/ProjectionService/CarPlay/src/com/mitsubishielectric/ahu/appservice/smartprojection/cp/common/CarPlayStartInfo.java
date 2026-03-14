/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayStartInfo.java
/// @brief    CarPlayStartInfo.
/// @details  CarPlayStartInfo.
/// @version 1.0
/// @author  chaoyankai
/// @date    2018-06-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-13               chaoyankai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.common;

/**
 * StartInfo module of CarPlay.
 */

public class CarPlayStartInfo {

    public CarPlayStartInfo() {

        mainAudioTransferInfo = new CarPlayResourceStateChange();
        screenTransferInfo = new CarPlayResourceStateChange();
    }

    public CpConst.CarPlayTriState nightMode;
    public CpConst.CarPlayTriState limitedUi;
    public CpConst.CarPlayTriState phoneActive;
    public CpConst.CarPlayTriState turnByturnActive;
    public CpConst.CarPlaySpeechMode speechMode;
    public CpConst.CarPlayAppearanceMode uiAppearanceMode;
    public CpConst.CarPlayAppearanceMode mapAppearanceMode;
    public CpConst.CarPlayAppearanceSetting uiAppearanceSetting;
    public CpConst.CarPlayAppearanceSetting mapAppearanceSetting;

    public int mainAudioTransfer;
    public CarPlayResourceStateChange   mainAudioTransferInfo;

    public int screenTransfer;
    public CarPlayResourceStateChange   screenTransferInfo;
}