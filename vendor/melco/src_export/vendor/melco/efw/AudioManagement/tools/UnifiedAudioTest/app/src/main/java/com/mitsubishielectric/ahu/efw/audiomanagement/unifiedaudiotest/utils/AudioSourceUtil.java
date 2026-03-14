package com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.utils;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;

public final class AudioSourceUtil {
    /**
     * type - Priority(CFTS019)
     * Refer CFTS019_SoftwareSystem-Architecure_Specification_AndroidPF_Appendix(AudioManagement)
     * .xlsx  v1.2  "AudioSourceID" Sheet Column-J (type)
     *
     * @param audioSourceId audio source ID
     * @return priority type(PRIORITY_TYPE_ECALL...PRIORITY_TYPE_ENTERTAINMENT)
     */
    @AudioModeManager.PriorityType
    public static int getPriorityTypeForId(int audioSourceId) {
        int priorityType;
        switch (audioSourceId) {
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL:
                priorityType = AudioModeManager.PRIORITY_TYPE_ECALL;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_TRANSIENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_NODUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_DUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_LEGACYINCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU_MULTI:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_TEL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_INCALL:
                priorityType = AudioModeManager.PRIORITY_TYPE_HFP;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_DEFAULT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_NODUCK:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_APP_TTS:
                priorityType = AudioModeManager.PRIORITY_TYPE_APP_TTS;
                break;
            default:
                priorityType = AudioModeManager.PRIORITY_TYPE_ENTERTAINMENT;
                break;
        }
        return priorityType;
    }
}
