/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AudioModeManagerControlResponse;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.CanMuteChangeNotification;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public final class AudioStateMachine {

    private DLog mDLog;

    /**
     * Status Audio Mode
     */

    /**
     * Audio mode off
     */
    /* package */ static final int AUDIO_MODE_OFF = AudioModeManagerControlResponse.AUDIO_MODE_OFF;

    /**
     * Audio mode on
     */
    /* package */ static final int AUDIO_MODE_ON = AudioModeManagerControlResponse.AUDIO_MODE_ON;

    /**
     * Audio mode on not start entertainment
     */
    /* package */ static final int AUDIO_MODE_ON_NSE =
            AudioModeManagerControlResponse.AUDIO_MODE_ON_WITHOUT_ENTERTAINMENT;

    /**
     * This lock is used to access AudioStateMachine
     */
    private final ReentrantLock mAudioStateMachineLock = new ReentrantLock(true);

    /**
     * Audio Action Type
     */
    // Grant/Cancel
    private static final int AUDIO_C = AudioModeManager.ARBITRATION_CONDITION_GRANT_CANCEL;

    // Grant/Suspend
    private static final int AUDIO_S = AudioModeManager.ARBITRATION_CONDITION_GRANT_SUSPEND;

    // Wait
    private static final int AUDIO_W = AudioModeManager.ARBITRATION_CONDITION_WAIT;

    // Deny
    private static final int AUDIO_D = AudioModeManager.ARBITRATION_CONDITION_DENY;

    // Grant/Mix
    private static final int AUDIO_M = AudioModeManager.ARBITRATION_CONDITION_GRANT_MIX;

    /* Audio Source Initial Value */
    public static final int AUDIO_SOURCE_ERROR = -1;

    /* Audio Action Intial Value */
    public static final int AUDIO_ACTION_NONE = 255;

    /* Audio Status Initial Value */
    public static final int AUDIO_STATUS_ERROR = -1;

    /**
     * Current state of AudioStateMachine: list of all active audio sources
     */
    private final LinkedList<RequestObject> mResultList = new LinkedList<>();

    private static AudioStateMachine sAudioMachine;
    private boolean isFirstSourceChange = true;

    private int mCurrentAudioModeStatus = AUDIO_MODE_ON;
    private int mReverseMuteStatus = CanMuteChangeNotification.MUTE_STATE_OFF;

    /**
     * Arbitration table
     *
     * Refers to current version of
     * CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioManagement).xlsx
     */
    private static final int[][] sStateMachineMatrix = {
            /*
            *  1 Signal Source
            *  2 Ecall
            *  3 VR(CarPlay)
            *  4 VR(AndroidAuto)
            *  5 VR(CarLife)
            *  6 VR(TomTom)
            *  7 BT VR
            *  8 Siri EFM
            *  9 Alexa(VR)
            *  10 HFP
            *  11 HFP(Multiple incoming)
            *  12 HFP(Rcall)
            *  13 HFP(CarPlay)
            *  14 HFP(AndroidAuto)
            *  15 HFP(CarLife)
            *  16 HFP(Alexa)
            *  17 NAV(CarPlay)
            *  18 NAV(AndroidAuto)
            *  19 NAV(CarLife)
            *  20 NAV(TomTom)
            *  21 App TTS
            *  22 App TTS(CarPlay)
            *  23 Confirmation Tones
            *  24 Ent and Info Alert
            *  25 Entertainment(TA)
            *  26 Entertainment
            *  27 Entrtainment (Startup Sound)
            *  28 3rdPartyApp Tel Route (MEYDUCK )
            *  29 3rdPartyApp  Tel Route (TRANSIENT)
            *  30 3rdPartyApp  Tel Route (GAIN)
            *  31 3rdPartyApp  Navi Route (MEYDUCK )
            *  32 3rdPartyApp  Navi Route (TRANSIENT)
            *  33 3rdPartyApp  Navi Route (GAIN)
            *  34 3rdPartyApp  ENT Route (MEYDUCK)
            *  35 3rdPartyApp  ENT Route (TRANSIENT)
            *  36 3rdPartyApp  ENT Route (GAIN)
            *
            * AUDIO_C:Grant the new request to activate. And the current is canceled.
            * AUDIO_S:Grant the new request to activate. And the current suspend until the source
            * of the high priority does deactivate.
            * AUDIO_M:Grant the new request to activate. And the new request is mixed with the
            * current.
            * AUDIO_W:The new request is delayed until the source of the high priority does
            * deactivate.
            * AUDIO_D:Deny the request.
            *
            *             1,       2,       3,       4,       5,     6,         7,      8,        9,
            *            10,      11,      12,      13,      14,     15,       16,     17,       18,
            *            19,      20,      21,      22,      23,     24,       24,     26,       27,
            *            28,      29,      30,      31,      32,     33,       34,     35,       36
            */
            // Signal source
            {
                    AUDIO_C, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_D, AUDIO_W, AUDIO_M, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M
            },
            // Ecall
            {
                    AUDIO_M, AUDIO_C, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_D,
                    AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W,
                    AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_D, AUDIO_D, AUDIO_W, AUDIO_D, AUDIO_W,
                    AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D
            },
            // VR(CarPlay)
            {
                    AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_D,
                    AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_D, AUDIO_M, AUDIO_W, AUDIO_W, AUDIO_W,
                    AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D
            },
            // VR(AndroidAuto)
            {
                    AUDIO_C, AUDIO_C, AUDIO_W, AUDIO_C, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_D,
                    AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_D, AUDIO_M, AUDIO_W, AUDIO_W, AUDIO_W,
                    AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D
            },
            // VR(CarLife)
            {
                    AUDIO_C, AUDIO_C, AUDIO_W, AUDIO_W, AUDIO_C, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_D,
                    AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_D, AUDIO_M, AUDIO_W, AUDIO_W, AUDIO_W,
                    AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D
            },
            // VR(TomTom)
            {
                    AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_W, AUDIO_W, AUDIO_D,
                    AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_D, AUDIO_M, AUDIO_W, AUDIO_W, AUDIO_W,
                    AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D
            },
            // BT VR
            {
                    AUDIO_C, AUDIO_C, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_C, AUDIO_W, AUDIO_D,
                    AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_D, AUDIO_M, AUDIO_W, AUDIO_W, AUDIO_W,
                    AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D
            },
            // Siri EFM
            {
                    AUDIO_C, AUDIO_C, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_C, AUDIO_D,
                    AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_W, AUDIO_W,
                    AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_D, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M,
                    AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D
            },
            // VR(Alexa)
            {
                    AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_W, AUDIO_W, AUDIO_C, AUDIO_W, AUDIO_C,
                    AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_D, AUDIO_M, AUDIO_W, AUDIO_W, AUDIO_W,
                    AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D
            },
            // HFP
            {
                    AUDIO_M, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_S, AUDIO_C, AUDIO_C, AUDIO_D,
                    AUDIO_C, AUDIO_M, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_W, AUDIO_W, AUDIO_D, AUDIO_D, AUDIO_W, AUDIO_D, AUDIO_W,
                    AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_M, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D
            },
            // HFP(Multiple incoming)
            {
                    AUDIO_M, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_S, AUDIO_C, AUDIO_C, AUDIO_D,
                    AUDIO_C, AUDIO_C, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W,
                    AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_D, AUDIO_D, AUDIO_W, AUDIO_D, AUDIO_W,
                    AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D
            },
            // HFP(Rcall)
            {
                    AUDIO_M, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_D,
                    AUDIO_W, AUDIO_W, AUDIO_C, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_W, AUDIO_W, AUDIO_D, AUDIO_D, AUDIO_W, AUDIO_D, AUDIO_W,
                    AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_M, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D
            },
            // HFP(CarPlay)
            {
                    AUDIO_M, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_D, AUDIO_C, AUDIO_C, AUDIO_D,
                    AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_C, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_W, AUDIO_W, AUDIO_D, AUDIO_D, AUDIO_W, AUDIO_D, AUDIO_W,
                    AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_M, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D
            },
            // HFP(AndroidAuto)
            {
                    AUDIO_M, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C,
                    AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_C, AUDIO_W, AUDIO_W, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_W, AUDIO_W, AUDIO_D, AUDIO_D, AUDIO_W, AUDIO_D, AUDIO_W,
                    AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_M, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D
            },
            // HFP(CarLife)
            {
                    AUDIO_M, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C,
                    AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_C, AUDIO_W, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_W, AUDIO_W, AUDIO_D, AUDIO_D, AUDIO_W, AUDIO_D, AUDIO_W,
                    AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_M, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D
            },
            // HFP(Alexa)
            {
                    AUDIO_M, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C,
                    AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_C, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_W, AUDIO_W, AUDIO_D, AUDIO_D, AUDIO_W, AUDIO_D, AUDIO_W,
                    AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_M, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D
            },
            // NAV(CarPlay)
            {
                    AUDIO_M, AUDIO_C, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_C, AUDIO_M,
                    AUDIO_M, AUDIO_S, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_C, AUDIO_W,
                    AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D
            },
            // NAV(AndroidAuto)
            {
                    AUDIO_M, AUDIO_C, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_C, AUDIO_M,
                    AUDIO_M, AUDIO_S, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_W, AUDIO_C,
                    AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D
            },
            // NAV(CarLife)
            {
                    AUDIO_M, AUDIO_C, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_C, AUDIO_M,
                    AUDIO_M, AUDIO_S, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_W, AUDIO_W,
                    AUDIO_C, AUDIO_W, AUDIO_W, AUDIO_W, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D
            },
            // NAV(TomTom)
            {
                    AUDIO_M, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C,
                    AUDIO_M, AUDIO_C, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_W, AUDIO_W,
                    AUDIO_W, AUDIO_C, AUDIO_W, AUDIO_W, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D
            },
            // App TTS
            {
                    AUDIO_M, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C,
                    AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C,
                    AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_W, AUDIO_D, AUDIO_D, AUDIO_W, AUDIO_W, AUDIO_W,
                    AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D
            },
            // App TTS(CarPlay)
            {
                    AUDIO_M, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C,
                    AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C,
                    AUDIO_C, AUDIO_C, AUDIO_W, AUDIO_C, AUDIO_D, AUDIO_D, AUDIO_W, AUDIO_W, AUDIO_W,
                    AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D
            },
            // Confirmation Tones
            {
                    AUDIO_C, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_D, AUDIO_W, AUDIO_M, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M
            },
            // Entertainment and Information Alerts
            {
                    AUDIO_C, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_C, AUDIO_W, AUDIO_M, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M
            },
            // Entertainment(TA)
            {
                    AUDIO_M, AUDIO_S, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_M, AUDIO_C,
                    AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_M, AUDIO_C, AUDIO_C, AUDIO_C,
                    AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D
            },
            // Entertainment
            {
                    AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_S,
                    AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_M, AUDIO_S, AUDIO_C, AUDIO_S,
                    AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_D, AUDIO_S, AUDIO_C
            },
            // Entertainment(StartupSound)
            {
                    AUDIO_M, AUDIO_S, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_M, AUDIO_C,
                    AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_C, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_M, AUDIO_W, AUDIO_W, AUDIO_W,
                    AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D, AUDIO_D
            },
            // 3rdPartyApp Tel Route (MAYDUCK )
            {
                    AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S,
                    AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_M, AUDIO_S, AUDIO_C, AUDIO_S,
                    AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_S, AUDIO_S
            },
            // 3rdPartyApp  Tel Route (TRANSIENT)
            {
                    AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S,
                    AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_M, AUDIO_S, AUDIO_C, AUDIO_S,
                    AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_S, AUDIO_S
            },
            // 3rdPartyApp  Tel Route (GAIN)
            {
                    AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S,
                    AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_M, AUDIO_S, AUDIO_C, AUDIO_S,
                    AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_S, AUDIO_S
            },
            // 3rdPartyApp  Navi Route (MAYDUCK )
            {
                    AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S,
                    AUDIO_M, AUDIO_S, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_M, AUDIO_S, AUDIO_S,
                    AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_M, AUDIO_S, AUDIO_C, AUDIO_S,
                    AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_S, AUDIO_S
            },
            // 3rdPartyApp  Navi Route (TRANSIENT)
            {
                    AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S,
                    AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S,
                    AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_M, AUDIO_S, AUDIO_C, AUDIO_S,
                    AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_S, AUDIO_S
            },
            // 3rdPartyApp  Navi Route (GAIN)
            {
                    AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S,
                    AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S,
                    AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_M, AUDIO_S, AUDIO_C, AUDIO_S,
                    AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S
            },
            // 3rdPartyApp  ENT Route (MAYDUCK)
            {
                    AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S,
                    AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_M, AUDIO_S, AUDIO_C, AUDIO_S,
                    AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_S, AUDIO_S
            },
            // 3rdPartyApp  ENT Route (TRANSIENT)
            {
                    AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S,
                    AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_M, AUDIO_S, AUDIO_C, AUDIO_S,
                    AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_S, AUDIO_S
            },
            // 3rdPartyApp  ENT Route (GAIN)
            {
                    AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S,
                    AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_M,
                    AUDIO_M, AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_M, AUDIO_S, AUDIO_C, AUDIO_S,
                    AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_S, AUDIO_S, AUDIO_M, AUDIO_S, AUDIO_S
            },
};


    private AudioStateMachine() {
        mDLog = DLog.getInstanceForAudModeSrv();
    }

    /**
     * Is used to get instance of AudioStateMachine.
     *
     * @return singleton instance of AudioStateMachine
     */
    public static AudioStateMachine getInstance() {
        if (sAudioMachine == null) {
            sAudioMachine = new AudioStateMachine();
        }
        return sAudioMachine;
    }

    public void setReverseMuteState(int reverseMuteState) {
        mAudioStateMachineLock.lock();
        try {
            mDLog.d(DLog.LOG_ID_AUDIOSTATEMACHINE_4039, reverseMuteState);
            mReverseMuteStatus = reverseMuteState;
        } finally {
            mAudioStateMachineLock.unlock();
        }
    }

    public boolean isReverseMuteOn() {
        return mReverseMuteStatus == CanMuteChangeNotification.MUTE_STATE_ON;
    }

    /**
     * Adds a new request to the list
     * and updates the statuses of the objects
     *
     * @param reqObj - RequestObject
     * @return LinkedList - list with objects
     */
    @NonNull
    public LinkedList<RequestObject> requestAudioOutput(RequestObject reqObj) {
        mAudioStateMachineLock.lock();
        try {
            // Sometimes eCall is started before first Ent source change which comes during
            // lastAudioProcessing on the App side. During active eCall AMM responds Deny
            // for Ent Source change. In order for the lastAudioProcessing sequence to be properly
            // processed on the application side, the AMM responds "Wait" during an active eCall
            // for the first Ent source change.
            if (isFirstSourceChange && AudioSourceIdUtil.getTypeById(reqObj.getAudioSourceId())
                    == AudioSourceIdUtil.AUDIO_REQ_ENTERTAINMENT) {
                isFirstSourceChange = false;
                int initialStatus = getArbitrationTableCondition(
                        AudioModeManager.ARBITRATION_TYPE_ECALL,
                        AudioModeManager.ARBITRATION_TYPE_ENTERTAINMENT);

                setArbitrationTableCondition(AudioModeManager.ARBITRATION_TYPE_ECALL,
                        AudioModeManager.ARBITRATION_TYPE_ENTERTAINMENT, AUDIO_W);

                LinkedList<RequestObject> retList = requestAudioOutput(reqObj, false, true);

                setArbitrationTableCondition(AudioModeManager.ARBITRATION_TYPE_ECALL,
                        AudioModeManager.ARBITRATION_TYPE_ENTERTAINMENT, initialStatus);
                return retList;
            }
            LinkedList<RequestObject> returnedList = requestAudioOutput(reqObj, false, true);
            if (reqObj.getAudioSourceId() == AudioSourceIdConstants.AUDIO_SOURCE_CONFIRMATION
                    || reqObj.getAudioSourceId() == AudioSourceIdConstants.AUDIO_SOURCE_ALERT) {
                return returnedList;
            }
            return reArbitrateSuspendedSources(returnedList);
        } finally {
            mAudioStateMachineLock.unlock();
        }
    }

    private class ObjectStatus {
        private final int mActionStatus;
        private final boolean mIsChanged;

        ObjectStatus(int actionStatus, boolean isChanged) {
            mActionStatus = actionStatus;
            mIsChanged = isChanged;
        }

        public boolean isChanged(int currentStatus) {
            return (mActionStatus != currentStatus) || mIsChanged;
        }

        public int getActionStatus() {
            return mActionStatus;
        }
    }

    private LinkedList<RequestObject> reArbitrateSuspendedSources(
            LinkedList<RequestObject> finalList) {
        boolean isSuspendedPresent = false;
        boolean isStoppedPresent = false;
        Map<Integer, ObjectStatus> oldStatus = new HashMap<>();
        // Use finalList because it contains the all sources
        for (RequestObject requestObject : finalList) {
            // During requestAudioOutput the changed status may be reset, or rewrote
            // to avoid this store the status and changed state.
            oldStatus.put(requestObject.getAudioSourceId(),
                    new ObjectStatus(requestObject.getCurrentStatus(),
                            requestObject.getChangeSource()));
            switch (requestObject.getCurrentStatus()) {
                case AudioModeManager.ACTION_STOP:
                    isStoppedPresent = true;
                    break;
                case AudioModeManager.ACTION_PAUSE:
                case AudioModeManager.ACTION_WAIT:
                    isSuspendedPresent = true;
                default:
                    // Do nothing here
                    break;
            }
        }

        if (isStoppedPresent && isSuspendedPresent) {
            // mResultList doesn't contain stopped sources.
            // And the objects are ordered in order of request.
            // To avoid the change of the requests order use mResultList
            LinkedList<RequestObject> tempReqObjList =
                    (LinkedList<RequestObject>) mResultList.clone();
            mResultList.clear();

            for (RequestObject requestObject : tempReqObjList) {
                requestAudioOutput(requestObject, true, false);
            }

            // The same requestObjects is used for all lists and when requestObjects state has been
            // changed during requestAudioOutput, then the state of this requestObjects
            // has been changed in finalList. finalList is ordered and this order should be saved
            // but if some sources has started then the order should be updated.
            // So use finalList to provide returned list with correct order.
            updateFinalListForReArbitration(oldStatus, finalList);
            clearList();
        }
        return finalList;
    }

    private LinkedList<RequestObject> getFinalList(RequestObject reqObj,
            boolean shouldClearList) {
        mResultList.addLast(reqObj);
        LinkedList<RequestObject> listObjects = new LinkedList<>();
        getFinalList(listObjects);
        //Generally clearList() don't need only when invoking requestAudioOutput()
        //from cancelAudioOutput()
        if (shouldClearList) {
            clearList();
        }
        return listObjects;
    }

    private void keepOnlyOneSuspendedEntertainment(RequestObject suspendedObject){
        for (RequestObject currentObject : mResultList) {
            int currentObjectAudioSourceId = currentObject.getAudioSourceId();
            int sourceTypeCurrent = AudioSourceIdUtil.audioSourceTypeById(
                    currentObjectAudioSourceId);
            int requestTypeRequested = AudioSourceIdUtil.getTypeById(
                    suspendedObject.getAudioSourceId());
            int requestTypeCurrent = AudioSourceIdUtil.getTypeById(currentObjectAudioSourceId);
            // source should get STOP if both are true:
            // 1. source is Entertainment in WAIT or PAUSE state
            // 2. source has the same request type with requested source
            if (((currentObject.getCurrentStatus() == AudioModeManager.ACTION_WAIT)
                    || (currentObject.getCurrentStatus() == AudioModeManager.ACTION_PAUSE))
                    && (sourceTypeCurrent == AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT)
                    && (requestTypeRequested == requestTypeCurrent)) {
                currentObject.setSourceChanged(true);
                currentObject.setCurrentStatus(AudioModeManager.ACTION_STOP);
            }
        }
    }

    /**
     * Adds a new request to the list
     * and updates the statuses of the objects
     *
     * @param reqObj          - RequestObject
     * @param mShouldSkip     - Flag for skip object
     * @param shouldClearList - Flag for invoking of clearList()
     * @return LinkedList - list with objects
     */
    private LinkedList<RequestObject> requestAudioOutput(RequestObject reqObj,
            boolean mShouldSkip, boolean shouldClearList) {
        mDLog.d(DLog.LOG_ID_AUDIOSTATEMACHINE_4001,
                reqObj.getAudioSourceId(), mShouldSkip, reqObj.getSessionId());

        RequestObject doubleObjectInStateMachine = refreshResultListAndFindDoubleObject(reqObj);

        // When reqObj is already present in the state machine:
        // if this source is Ent and suspended(Wait/Pause),
        // then remove this object and arbitrate again.
        // For other: ignore requestAudioOutput.
        if (doubleObjectInStateMachine != null) {
            reqObj.setCurrentStatus(doubleObjectInStateMachine.getCurrentStatus());
            reqObj.setSourceChanged(doubleObjectInStateMachine.getChangeSource());
            if ((AudioSourceIdUtil.audioSourceTypeById(reqObj.getAudioSourceId()) ==
                    AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT) &&
                    (!doubleObjectInStateMachine.isStartOrResume())) {
                removeDoubleObjects(reqObj);
            } else {
                LinkedList<RequestObject> listObjects = new LinkedList<>();
                getFinalList(listObjects);
                return listObjects;
            }
        }

        int audioSourceId = reqObj.getAudioSourceId();
        int audioStreamType =
                AudioSourceIdUtil.audioSourceTypeById(audioSourceId);
        reqObj.setAudioSourceType(AudioSourceIdUtil.getTypeById(audioSourceId));
        reqObj.setSourceChanged(true);

        // If Reverse Mute On and source is VR (excluding Siri VR) then deny request
        // If source is Ent change status to Wait
        if (mReverseMuteStatus == CanMuteChangeNotification.MUTE_STATE_ON) {
            if (AudioSourceIdUtil.getVrSourceType(audioSourceId) == AudioSourceIdUtil.OTHER_VR) {
                mDLog.d(DLog.LOG_ID_AUDIOSTATEMACHINE_4037);
                reqObj.setCurrentStatus(AudioModeManager.ACTION_DENY);
                return getFinalList(reqObj, shouldClearList);
            }
            if (audioStreamType == AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT) {
                if (AudioSourceIdUtil.is3rdPartySourceId(audioSourceId)) {
                    reqObj.setCurrentStatus(AudioModeManager.ACTION_DENY);
                } else {
                    reqObj.setCurrentStatus(AudioModeManager.ACTION_WAIT);
                    keepOnlyOneSuspendedEntertainment(reqObj);
                }
                mDLog.d(DLog.LOG_ID_AUDIOSTATEMACHINE_4038, reqObj.getCurrentStatus());
                return getFinalList(reqObj, shouldClearList);
            }
        }

        if (mCurrentAudioModeStatus == AUDIO_MODE_ON ||
                (mCurrentAudioModeStatus == AUDIO_MODE_ON_NSE &&
                        audioStreamType != AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT)) {
            if (mResultList.isEmpty()) {
                setStartOrResume(reqObj);
            } else {
                changeStatusAdd(reqObj);
            }
        } else if (mShouldSkip && mCurrentAudioModeStatus == AUDIO_MODE_ON_NSE) {
            // audioStreamType is always equal to AUDIO_SOURCE_TYPE_ENTERTAINMENT
            // (check was omitted)
            //
            // Skip object
        } else if ((mCurrentAudioModeStatus == AUDIO_MODE_ON_NSE &&
                !AudioSourceIdUtil.is3rdPartySourceId(audioSourceId)) ||
                (mCurrentAudioModeStatus == AUDIO_MODE_OFF &&
                        audioStreamType == AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT)) {
            //AudioMode in mode On Not Start Entertainment or AudioMode in mode Off and
            // entertainment source
            reqObj.setCurrentStatus(AudioModeManager.ACTION_WAIT);
        } else if (mCurrentAudioModeStatus == AUDIO_MODE_ON_NSE ||
                mCurrentAudioModeStatus == AUDIO_MODE_OFF) {
            //AudioMode is off or ON_NSE + 3rdPartySource (always true, check omitted)
            reqObj.setCurrentStatus(AudioModeManager.ACTION_DENY);
        } else {
            // nothing to do here
        }

        // Keep only one Entertainment and Entertainment(TA) source which is in PAUSE or WAIT state,
        // when requested source gets WAIT state, check if there're sources in WAIT or PAUSE
        // state those should get STOP state
        // PAUSE case included to avoid presence of two Entertainment sources at the same time
        // (on PAUSE and WAIT state) on audio mode change
        if ((reqObj.getCurrentStatus() == AudioModeManager.ACTION_WAIT)
                && (audioStreamType == AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT)) {
            keepOnlyOneSuspendedEntertainment(reqObj);
        }

        return getFinalList(reqObj, shouldClearList);
    }

    /**
     * Method update List of sources in StateMachine:
     * Set changed status to false before new requestAudioOutput.
     * And return doubledObject from state machine if requested
     * object is duplicate (has the same audioSourceId and SessionId)
     *
     * @return RequestObject
     * null - object is unique
     * objectFromStateMachine - doubled object from state machine
     */
    private RequestObject refreshResultListAndFindDoubleObject(RequestObject reqObj) {
        RequestObject objectFromStateMachine = null;
        for (RequestObject requestObject : mResultList) {
            requestObject.setSourceChanged(false);
            String sid1 = requestObject.getSessionId();
            String sid2 = reqObj.getSessionId();
            if (sid1.contentEquals(sid2) &&
                    requestObject.getAudioSourceId() == reqObj.getAudioSourceId()) {
                objectFromStateMachine = requestObject;
            }
        }
        return objectFromStateMachine;
    }

    /**
     * Method removes all objects with same
     * sourceId and sessionId as given object from state machine.
     * In case when object exist - remove all objects, except given, from state machine,
     * to prevent collecting and processing double object.
     * In case when given object is unique - nothing to do.
     */
    private void removeDoubleObjects(RequestObject reqObj) {
        int sourceIdGivenObject = reqObj.getAudioSourceId();
        int sourceIdStateMachineObject;
        for (Iterator<RequestObject> iterator = mResultList.iterator(); iterator.hasNext(); ) {
            RequestObject requestObject = iterator.next();
            requestObject.setSourceChanged(false);
            sourceIdStateMachineObject = requestObject.getAudioSourceId();
            if (sourceIdStateMachineObject == sourceIdGivenObject) {
                iterator.remove();
            }
        }
    }

    /**
     * Finds an object  with corresponding parameters
     *
     * @param audioSourceId - sourceId to compare
     * @param clientId      - clientId to compare
     * @return An object or null if not found
     */
    public RequestObject findBySourceId(int audioSourceId, String clientId) {
        mAudioStateMachineLock.lock();
        try {
            RequestObject retRequest = null;
            for (RequestObject requestObject : mResultList) {
                if (requestObject.getAudioSourceId() == audioSourceId &&
                        clientId.contentEquals(requestObject.getSessionId())) {
                    retRequest = requestObject;
                    break;
                }
            }
            mDLog.d(DLog.LOG_ID_AUDIOSTATEMACHINE_4030, "" + retRequest);
            return retRequest;
        } finally {
            mAudioStateMachineLock.unlock();
        }
    }

    /**
     * Finds an object with corresponding parameters
     *
     * @param clientId - clientId to compare
     * @return An object or null if not found
     */
    public RequestObject findByClientId(@NonNull String clientId) {
        mAudioStateMachineLock.lock();
        try {
            mDLog.d(DLog.LOG_ID_AUDIOSTATEMACHINE_4006, clientId);
            RequestObject retRequest = null;
            for (RequestObject requestObject : mResultList) {
                if (clientId.contentEquals(requestObject.getSessionId())) {
                    retRequest = requestObject;
                    break;
                }
            }
            return retRequest;
        } finally {
            mAudioStateMachineLock.unlock();
        }
    }

    /**
     * method clears LinkList from objects
     * which have statuses: stop or deny
     */
    private void clearList() {
        for (Iterator<RequestObject> iterator = mResultList.iterator(); iterator.hasNext(); ) {
            RequestObject requestObject = iterator.next();

            if (requestObject.getCurrentStatus() == AudioModeManager.ACTION_STOP ||
                    requestObject.getCurrentStatus() == AudioModeManager.ACTION_DENY) {
                iterator.remove();
            }
        }
    }

    /**
     * Changes statuses of all objects according to the matrix
     */
    private void changeStatusAdd(RequestObject lastRequest) {
        // check last added object on according to status deny or wait
        if (!checkDenyOrWait(lastRequest)) {
            return;
        }
        int audioStreamRequested = lastRequest.getAudioSourceType();
        // check last added object on according to status deny or wait
        for (RequestObject requestObject : mResultList) {
            requestObject.setSourceChanged(false);
            if (!requestObject.isStartOrResume()) {
                boolean isLastRequestTypeEntertainment =
                        AudioSourceIdUtil.getPriorityTypeForId(lastRequest.getAudioSourceId())
                                == AudioModeManager.PRIORITY_TYPE_ENTERTAINMENT;
                boolean isRequestObjectTypeEntertainment =
                        AudioSourceIdUtil.getPriorityTypeForId(requestObject.getAudioSourceId())
                                == AudioModeManager.PRIORITY_TYPE_ENTERTAINMENT;
                if (isLastRequestTypeEntertainment && isRequestObjectTypeEntertainment
                        && requestObject.getCurrentStatus() == AudioModeManager.ACTION_PAUSE) {
                    // In StateMachine there should be only one active (or paused)
                    // ENT source. Therefore, when
                    // lastRequest.PriorityType = requestObject.PriorityType
                    // = PRIORITY_TYPE_ENTERTAINMENT and requestObject is paused,
                    // arbitration is necessary.
                } else {
                    continue;
                }
            }

            int audioStreamActive = requestObject.getAudioSourceType();
            int resultStatus = audioOutputAction(audioStreamActive, audioStreamRequested);
            int finalStatus = audioStatusForVCPU(resultStatus);

            if (finalStatus != requestObject.getCurrentStatus()) {
                // We don't need to change object status if current and new status have the same
                // action type(example, START and RESUME both enable source)
                if (finalStatus == AudioModeManager.ACTION_START) {
                    continue;
                }
                requestObject.setSourceChanged(true);
                requestObject.setCurrentStatus(finalStatus);
            }
        }
    }

    /**
     * Checks if the last object should have wait or deny status
     * according to the matrix and changes it if needed
     *
     * @return false - has status wait or deny
     * true - does not have
     */
    private boolean checkDenyOrWait(RequestObject lastRequest) {
        int audioStreamRequested = lastRequest.getAudioSourceType();
        // check new object with all objects into LinkList
        // if we get status deny or wait then will return false
        for (RequestObject requestObject : mResultList) {
            if (requestObject.isStartOrResume()) {
                int audioStreamActive = requestObject.getAudioSourceType();
                int resultStatus = audioOutputAction(audioStreamActive, audioStreamRequested);
                if (resultStatus == AUDIO_D) {
                    lastRequest.setCurrentStatus(AudioModeManager.ACTION_DENY);
                    mDLog.d(DLog.LOG_ID_AUDIOSTATEMACHINE_4010);
                    return false;
                } else if (resultStatus == AUDIO_W) {
                    lastRequest.setCurrentStatus(AudioModeManager.ACTION_WAIT);
                    mDLog.d(DLog.LOG_ID_AUDIOSTATEMACHINE_4011);
                    return false;
                } else {
                    //Do nothing
                }
            }
        }
        setStartOrResume(lastRequest);
        return true;
    }

    /**
     * Transforms matrix status to the Action type
     *
     * @param tableStatus Arbitration Table type
     * @return Action(Start, Stop, Pause)
     */
    private int audioStatusForVCPU(int tableStatus) {
        switch (tableStatus) {
            case AUDIO_C:
                return AudioModeManager.ACTION_STOP;
            case AUDIO_S:
                return AudioModeManager.ACTION_PAUSE;
            default:
                return AudioModeManager.ACTION_START;
        }
    }

    /**
     * method for getting status from matrix
     *
     * @param active    - object which is active now
     * @param requested - request object
     * @return status from matrix
     */
    private int audioOutputAction(int active, int requested) {
        int action = AUDIO_STATUS_ERROR;
        // Paramter Check
        if (((sStateMachineMatrix.length <= active) || (0 > active)) ||
                ((sStateMachineMatrix.length <= requested) || (0 > requested))) {
            // Error Log
            mDLog.d(DLog.LOG_ID_AUDIOSTATEMACHINE_4015);
            return action;
        }
        // getting status from matrix
        action = sStateMachineMatrix[active][requested];
        return action;
    }

    /**
     * method for deleting objects by priority
     *
     * @param delPriority - get number of priority for remove all object with objects
     * @return LinkedList all objects
     */
    @NonNull
    public LinkedList<RequestObject> cancelInterruptPriority(@AudioModeManager.PriorityType
            int delPriority) {
        mAudioStateMachineLock.lock();
        try {
            mDLog.d(DLog.LOG_ID_AUDIOSTATEMACHINE_4017, delPriority);
            LinkedList<RequestObject> tempIsListObjects =
                    (LinkedList<RequestObject>) (mResultList.clone());
            LinkedList<RequestObject> deleteListObjects = new LinkedList<>();
            for (RequestObject tempRequest : tempIsListObjects) {
                int audioSourceId = tempRequest.getAudioSourceId();
                if (delPriority == AudioSourceIdUtil.getPriorityTypeForId(audioSourceId)) {
                    deleteListObjects.addLast(tempRequest);
                    tempIsListObjects = cancelAudioOutput(tempRequest);
                    tempIsListObjects.remove(tempRequest);
                }
            }
            LinkedList<RequestObject> listObjects =
                    (LinkedList<RequestObject>) (deleteListObjects.clone());
            getFinalList(listObjects);
            clearList();
            return listObjects;
        } finally {
            mAudioStateMachineLock.unlock();
        }
    }

    /**
     * Returns list with current objects
     *
     * @return LinkedList
     */
    public LinkedList<RequestObject> gettingRequest() {
        mAudioStateMachineLock.lock();
        try {
            LinkedList<RequestObject> listObjects = new LinkedList<>();
            getFinalList(listObjects);
            return listObjects;
        } finally {
            mAudioStateMachineLock.unlock();
        }
    }

    /**
     * method for cancel statuses of object
     * will be returned Linked List with all objects and object which was removed.
     * Object which was removed will be status - cansel and will have flag changeSource - true
     * also object will first to return LinkedList
     *
     * @param reqObj - object RequestObject
     * @return LinkedList all objects
     */
    @NonNull
    public LinkedList<RequestObject> cancelAudioOutput(RequestObject reqObj) {
        mAudioStateMachineLock.lock();
        try {
            mDLog.d(DLog.LOG_ID_AUDIOSTATEMACHINE_4019, reqObj.getSessionId());
            LinkedList<RequestObject> listObjects = new LinkedList<>();
            if (findBySourceId(reqObj.getAudioSourceId(), reqObj.getSessionId()) != null) {
                LinkedList<RequestObject> tempListObjects =
                        (LinkedList<RequestObject>) (mResultList.clone());
                // map for save current of objects status
                Map<Integer, Integer> oldStatus = new HashMap<>();
                mResultList.clear();
                for (RequestObject requestObject : tempListObjects) {
                    oldStatus.put(requestObject.getAudioSourceId(),
                            requestObject.getCurrentStatus());
                    if (reqObj.getSessionId().contentEquals(
                            requestObject.getSessionId())) {
                        reqObj.setCurrentStatus(AudioModeManager.ACTION_STOP);
                        reqObj.setSourceChanged(true);
                    } else {
                        requestAudioOutput(requestObject, true, false);
                    }
                }

                mResultList.addLast(reqObj);
                getFinalListForReArbitration(oldStatus, listObjects);
                mResultList.removeLast();
                clearList();
            } else {
                listObjects = (LinkedList<RequestObject>) (mResultList.clone());
            }
            return listObjects;
        } finally {
            mAudioStateMachineLock.unlock();
        }
    }

    /**
     * Input list will be completed with objects from mResultList
     *
     * @param finalListObjects - list of all objects
     */
    private void getFinalList(LinkedList<RequestObject> finalListObjects) {

        LinkedList<RequestObject> tempListObjects = new LinkedList<>();
        LinkedList<RequestObject> startedObjects = new LinkedList<>();

        for (RequestObject requestObject : mResultList) {
            switch (requestObject.getCurrentStatus()) {
                case AudioModeManager.ACTION_DENY:
                case AudioModeManager.ACTION_PAUSE:
                case AudioModeManager.ACTION_STOP:
                case AudioModeManager.ACTION_WAIT:
                    // Stopped TA sources should be notified before Entertainment sources
                    if (AudioSourceIdUtil.getTypeById(requestObject.getAudioSourceId())
                            == AudioSourceIdUtil.AUDIO_REQ_ENTERTAINMENT_TA) {
                        finalListObjects.add(requestObject);
                    } else {
                        tempListObjects.add(requestObject);
                    }
                    break;
                default:
                    startedObjects.add(requestObject);
            }
        }

        finalListObjects.addAll(tempListObjects);
        finalListObjects.addAll(startedObjects);
    }

    /**
     * Input list will be completed with objects from mResultList
     * for requestAudioModeOn and cancelAudioOutput, to processed
     * exceptional cases when a several sources into state machine:
     *  - Correctly set SourceChanged
     *  - Don't change WAIT to PAUSE during AudioModeOn
     *  - Don't change WAIT to RESUME during cancelAudioOutput
     *
     * @param statusBeforeChangeModeMap - map with audioSource ids and statuses before request
     * @param finalListObjects - list of all objects
     */
    private void getFinalListForReArbitration(Map<Integer, Integer> statusBeforeChangeModeMap,
            LinkedList<RequestObject> finalListObjects) {

        LinkedList<RequestObject> tempListObjects = new LinkedList<>();
        LinkedList<RequestObject> startedObjects = new LinkedList<>();

        for (RequestObject requestObject : mResultList) {
            // restore sourceChanged flag in case it was cleared by other request after audioModeOn
            // request has been started
            boolean sourceChanged =
                    requestObject.getCurrentStatus() != statusBeforeChangeModeMap.get(
                            requestObject.getAudioSourceId());
            requestObject.setSourceChanged(sourceChanged);

            switch (requestObject.getCurrentStatus()) {
                // During AudioModeOn or cancelAudioOutput the source with the WAIT status
                // will be started, but if there is another source that will suspend the first
                // source, then final status of the first source will be change to PAUSE,
                // but WAIT is expected. Keep the WAIT status for the suspended source.
                case AudioModeManager.ACTION_PAUSE:
                    if (statusBeforeChangeModeMap.get(requestObject.getAudioSourceId())
                            == AudioModeManager.ACTION_WAIT) {
                        requestObject.setCurrentStatus(AudioModeManager.ACTION_WAIT);
                        requestObject.setSourceChanged(false);
                    }
                    break;
                case AudioModeManager.ACTION_WAIT:
                    if (statusBeforeChangeModeMap.get(requestObject.getAudioSourceId())
                            == AudioModeManager.ACTION_PAUSE) {
                        requestObject.setCurrentStatus(AudioModeManager.ACTION_PAUSE);
                        requestObject.setSourceChanged(false);
                    }
                    break;
                case AudioModeManager.ACTION_DENY:
                case AudioModeManager.ACTION_STOP:
                    break;
                default:
                    startedObjects.add(requestObject);
                    continue;
            }
            // Stopped TA sources should be notified before Entertainment sources
            if (AudioSourceIdUtil.getTypeById(requestObject.getAudioSourceId())
                    == AudioSourceIdUtil.AUDIO_REQ_ENTERTAINMENT_TA) {
                finalListObjects.add(requestObject);
            } else {
                tempListObjects.add(requestObject);
            }
        }

        finalListObjects.addAll(tempListObjects);
        finalListObjects.addAll(startedObjects);
    }

    private void updateFinalListForReArbitration(
            Map<Integer, ObjectStatus> statusBeforeChangeModeMap,
            LinkedList<RequestObject> finalListObjects) {

        LinkedList<RequestObject> tempListObjects = new LinkedList<>();
        LinkedList<RequestObject> startedObjects = new LinkedList<>();
        LinkedList<RequestObject> TAListObjects = new LinkedList<>();

        for (RequestObject requestObject : finalListObjects) {
            requestObject.setSourceChanged(statusBeforeChangeModeMap.get(
                    requestObject.getAudioSourceId()).isChanged(requestObject.getCurrentStatus()));

            switch (requestObject.getCurrentStatus()) {
                case AudioModeManager.ACTION_PAUSE:
                    if (statusBeforeChangeModeMap.get(
                            requestObject.getAudioSourceId()).getActionStatus()
                            == AudioModeManager.ACTION_WAIT) {
                        requestObject.setCurrentStatus(AudioModeManager.ACTION_WAIT);
                        requestObject.setSourceChanged(false);
                    }
                    break;
                case AudioModeManager.ACTION_WAIT:
                    if (statusBeforeChangeModeMap.get(
                            requestObject.getAudioSourceId()).getActionStatus()
                            == AudioModeManager.ACTION_PAUSE) {
                        requestObject.setCurrentStatus(AudioModeManager.ACTION_PAUSE);
                        requestObject.setSourceChanged(false);
                    }
                    break;
                case AudioModeManager.ACTION_DENY:
                case AudioModeManager.ACTION_STOP:
                    break;
                default:
                    startedObjects.add(requestObject);
                    continue;
            }
            // Stopped TA sources should be notified before Entertainment sources
            if (AudioSourceIdUtil.getTypeById(requestObject.getAudioSourceId())
                    == AudioSourceIdUtil.AUDIO_REQ_ENTERTAINMENT_TA) {
                TAListObjects.add(requestObject);
            } else {
                tempListObjects.add(requestObject);
            }
        }

        finalListObjects.clear();
        finalListObjects.addAll(TAListObjects);
        finalListObjects.addAll(tempListObjects);
        finalListObjects.addAll(startedObjects);
    }

    /**
     * Sets all statuses to stop and clears mResultList
     *
     * @return LinkedList all objects
     */
    @NonNull
    public LinkedList<RequestObject> requestStopAll() {
        mAudioStateMachineLock.lock();
        try {
            mDLog.d(DLog.LOG_ID_AUDIOSTATEMACHINE_4021);
            for (RequestObject bufReqObject : mResultList) {
                bufReqObject.setCurrentStatus(AudioModeManager.ACTION_STOP);
                bufReqObject.setSourceChanged(true);
            }
            LinkedList<RequestObject> listObjects = new LinkedList<>();
            getFinalList(listObjects);
            // remove objects which have statuses: deny or stop
            clearList();
            return listObjects;
        } finally {
            mAudioStateMachineLock.unlock();
        }
    }

    public int getCurrentAudioModeStatus() {
        return mCurrentAudioModeStatus;
    }

    /**
     * request for stop all objects of information and set pause all objects of entertainment
     *
     * @return LinkedList all objects
     */
    @NonNull
    public LinkedList<RequestObject> requestAudioModeOff() {
        mAudioStateMachineLock.lock();
        try {
            mDLog.d(DLog.LOG_ID_AUDIOSTATEMACHINE_4022);
            mCurrentAudioModeStatus = AUDIO_MODE_OFF;
            for (RequestObject bufReqObject : mResultList) {
                bufReqObject.setSourceChanged(true);
                switch (AudioSourceIdUtil.getTypeById(bufReqObject.getAudioSourceId())) {
                    case AudioSourceIdUtil.AUDIO_REQ_ENTERTAINMENT:
                    case AudioSourceIdUtil.AUDIO_REQ_3RDPARTYAPP_ENT_ROUTE_GAIN:
                    case AudioSourceIdUtil.AUDIO_REQ_3RDPARTYAPP_ENT_ROUTE_MEYDUCK:
                        if (bufReqObject.isStartOrResume()) {
                            bufReqObject.setCurrentStatus(AudioModeManager.ACTION_PAUSE);
                        } else {
                            bufReqObject.setSourceChanged(false);
                        }
                        break;
                    default:
                        bufReqObject.setCurrentStatus(AudioModeManager.ACTION_STOP);
                }
            }
            LinkedList<RequestObject> listObjects = new LinkedList<>();
            getFinalList(listObjects);
            // remove objects which have statuses: deny or stop
            clearList();
            return listObjects;
        } finally {
            mAudioStateMachineLock.unlock();
        }
    }

    /**
     * request for set on resume all objects of entertainment
     *
     * @return LinkedList all objects
     */
    @NonNull
    public LinkedList<RequestObject> requestAudioModeOn() {
        mAudioStateMachineLock.lock();
        try {
            mDLog.d(DLog.LOG_ID_AUDIOSTATEMACHINE_4023);
            mCurrentAudioModeStatus = AUDIO_MODE_ON;
            LinkedList<RequestObject> tempIsListObjects =
                    (LinkedList<RequestObject>) (mResultList.clone());
            mResultList.clear();
            HashMap<Integer, Integer> statusBeforeChangeModeMap = new HashMap<>();
            for (RequestObject tempReqObject : tempIsListObjects) {
                statusBeforeChangeModeMap.put(tempReqObject.getAudioSourceId(),
                        tempReqObject.getCurrentStatus());
                requestAudioOutput(tempReqObject);
            }

            LinkedList<RequestObject> listObjects = new LinkedList<>();
            getFinalListForReArbitration(statusBeforeChangeModeMap, listObjects);
            // remove objects which have statuses: deny or stop
            clearList();

            return listObjects;
        } finally {
            mAudioStateMachineLock.unlock();
        }
    }

    /**
     * Sets the statuses of all entertainment-type objects to pause
     *
     * @return LinkedList all objects
     */
    @NonNull
    public LinkedList<RequestObject> requestAudioModeOnNotStartEntertainment() {
        mAudioStateMachineLock.lock();
        try {
            mDLog.d(DLog.LOG_ID_AUDIOSTATEMACHINE_4024);
            mCurrentAudioModeStatus = AUDIO_MODE_ON_NSE;
            for (RequestObject requestObject : mResultList) {
                requestObject.setSourceChanged(false);
                switch (AudioSourceIdUtil.getTypeById(requestObject.getAudioSourceId())) {
                    case AudioSourceIdUtil.AUDIO_REQ_ENTERTAINMENT:
                    case AudioSourceIdUtil.AUDIO_REQ_3RDPARTYAPP_ENT_ROUTE_GAIN:
                    case AudioSourceIdUtil.AUDIO_REQ_3RDPARTYAPP_ENT_ROUTE_MEYDUCK:
                        if (requestObject.isStartOrResume()) {
                            requestObject.setCurrentStatus(AudioModeManager.ACTION_PAUSE);
                            requestObject.setSourceChanged(true);
                        }
                        break;
                    case AudioSourceIdUtil.AUDIO_REQ_ENTERTAINMENT_TA:
                        requestObject.setCurrentStatus(AudioModeManager.ACTION_STOP);
                        requestObject.setSourceChanged(true);
                        break;
                    default:
                        /* Information source, do nothing */
                }
            }
            LinkedList<RequestObject> listObjects = new LinkedList<>();
            getFinalList(listObjects);
            // remove objects which have statuses: deny or stop
            clearList();
            return listObjects;
        } finally {
            mAudioStateMachineLock.unlock();
        }
    }

    /**
     * Change arbitration table condition for the given current and new type.
     *
     * @param currentType          current audio source type in Arbitration table
     * @param newType              new audio source type in Arbitration table
     * @param arbitrationCondition new condition for the given current and new type
     */
    public void setArbitrationTableCondition(@AudioModeManager.ArbitrationType int currentType,
            @AudioModeManager.ArbitrationType int newType,
            @AudioModeManager.ArbitrationCondition int arbitrationCondition) {
        mAudioStateMachineLock.lock();
        try {
            mDLog.d(DLog.LOG_ID_AUDIOSTATEMACHINE_4025,
                    currentType, newType, arbitrationCondition);
            sStateMachineMatrix[currentType][newType] = arbitrationCondition;
        } finally {
            mAudioStateMachineLock.unlock();
        }
    }

    /**
     * Get current ArbitrationCondition for the given current and new type.
     *
     * @param currentType current audio source type in Arbitration table
     * @param newType     new audio source type in Arbitration table
     * @return ArbitrationCondition for the given current and new type
     */
    @AudioModeManager.ArbitrationCondition
    public int getArbitrationTableCondition(int currentType, int newType) {
        mAudioStateMachineLock.lock();
        try {
            mDLog.d(DLog.LOG_ID_AUDIOSTATEMACHINE_4026, currentType, newType);
            return sStateMachineMatrix[currentType][newType];
        } finally {
            mAudioStateMachineLock.unlock();
        }
    }

    /**
     * Sets the status of an object to Resume or Start
     *
     * @param currentObj object to be changed
     */
    private void setStartOrResume(RequestObject currentObj) {
        switch (currentObj.getCurrentStatus()) {
            case AudioModeManager.ACTION_PAUSE:
                currentObj.setCurrentStatus(AudioModeManager.ACTION_RESUME);
                break;
            case AudioModeManager.ACTION_RESUME:
            case AudioModeManager.ACTION_START:
                // leave current status of object unchanged
                break;
            default:
                currentObj.setCurrentStatus(AudioModeManager.ACTION_START);
                break;
        }
    }

    /**
     * Find playing TA source
     *
     * @return object with current playing TA source (if TA source playing) or null (if TA source
     * not playing)
     */
    public RequestObject findActiveTASource() {
        mAudioStateMachineLock.lock();
        try {
            mDLog.d(DLog.LOG_ID_AUDIOSTATEMACHINE_4033);
            RequestObject retRequest = null;
            int currentStatus = 0;
            int sourceType = 0;
            for (RequestObject requestObject : mResultList) {
                currentStatus = requestObject.getCurrentStatus();
                sourceType = AudioSourceIdUtil.getTypeById(requestObject.getAudioSourceId());
                if ((currentStatus == AudioModeManager.ACTION_START)
                        && sourceType == AudioSourceIdUtil.AUDIO_REQ_ENTERTAINMENT_TA) {
                    retRequest = requestObject;
                    break;
                }
            }
            mDLog.d(DLog.LOG_ID_AUDIOSTATEMACHINE_4034, "" + retRequest);
            return retRequest;
        } finally {
            mAudioStateMachineLock.unlock();
        }
    }

    /**
     * Find active 3rdParty source
     */
    public RequestObject findActive3rdPartySource() {
        mAudioStateMachineLock.lock();
        try {
            mDLog.d(DLog.LOG_ID_AUDIOSTATEMACHINE_4033);
            RequestObject active3rdPartySource = null;
            for (RequestObject requestObject : mResultList) {
                if (requestObject.isStartOrResume()
                        && AudioSourceIdUtil.is3rdPartySourceId(requestObject.getAudioSourceId())) {
                    active3rdPartySource = requestObject;
                }
            }
            return active3rdPartySource;
        } finally {
            mAudioStateMachineLock.unlock();
        }
    }

    /**
     * Rollback started audio source if the source change failed
     *
     * @param audioSourceId - destination sourceId of a failed source change
     * @param newAction     - new action for the source (WAIT or DENY)
     * @return updated request objects
     */
    public LinkedList<RequestObject> rollbackStartedAudioSource(int audioSourceId, int newAction) {
        mDLog.d(DLog.LOG_ID_AUDIOSTATEMACHINE_4035, audioSourceId, newAction);
        LinkedList<RequestObject> resultList = new LinkedList<>();
        mAudioStateMachineLock.lock();

        try {
            for (RequestObject requestObject : mResultList) {
                if (requestObject.getAudioSourceId() == audioSourceId) {
                    requestObject.setCurrentStatus(newAction);
                    requestObject.setSourceChanged(true);
                    resultList.add(requestObject);
                }
            }
            clearList();
        } finally {
            mAudioStateMachineLock.unlock();
        }
        return resultList;
    }

    /**
     * Force start of Entertainment
     * 1. Stop active entertainment forcibly
     * 2. Request audio output for Entertainment source (treat DENY as WAIT)
     * <p>
     * 6.3.1.3.10 Entertainment source change at Profile Change
     *
     * @return list with updated objects after requesting audio output and objects stopped forcibly
     */
    public LinkedList<RequestObject> requestForceAudioOutput(RequestObject requestObject) {
        mDLog.d(DLog.LOG_ID_AUDIOSTATEMACHINE_4036, requestObject.getAudioSourceId());
        LinkedList<RequestObject> resultList;
        LinkedList<RequestObject> stoppedObjects = new LinkedList<>();
        mAudioStateMachineLock.lock();
        try {
            /* Force stop current entertainment source */
            for (RequestObject object : mResultList) {
                int audioSourceId = object.getAudioSourceId();
                if (AudioSourceIdUtil.audioSourceTypeById(audioSourceId)
                        == AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT
                        // do not STOP if requesting the same source as current
                        && audioSourceId != requestObject.getAudioSourceId()) {
                    object.setSourceChanged(true);
                    object.setCurrentStatus(AudioModeManager.ACTION_STOP);
                    stoppedObjects.add(object);
                }
            }
            /* remove force stopped entertainment source from state machine */
            clearList();
            /* Request audio output */
            resultList = requestAudioOutput(requestObject, false, false);
            /* treat DENY as WAIT for Entertainment source */
            for (RequestObject object : resultList) {
                if ((AudioSourceIdUtil.audioSourceTypeById(object.getAudioSourceId())
                        == AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT)
                        && (object.getCurrentStatus() == AudioModeManager.ACTION_DENY)) {
                    object.setCurrentStatus(AudioModeManager.ACTION_WAIT);
                }
            }
            clearList();
            /* add stopped object first to result list */
            for (RequestObject object : stoppedObjects) {
                resultList.addFirst(object);
            }
        } finally {
            mAudioStateMachineLock.unlock();
        }
        return resultList;
    }

    /**
     * Check if audioSourceId is present into StateMachine in the status Start or Resume
     *
     * @param audioSourceId needed audioSourceId
     * @return true is audioSourceId is present and is active(Start or Resume) false otherwise or if
     * ResultList is empty.
     */
    boolean isAudioSourceIdActive(@AudioSourceIdConstants.AudioSourceId int audioSourceId) {
        mAudioStateMachineLock.lock();
        try {
            return mResultList.stream().anyMatch(
                    c -> (c.getAudioSourceId() == audioSourceId && c.isStartOrResume()));
        } finally {
            mAudioStateMachineLock.unlock();
        }
    }
}
