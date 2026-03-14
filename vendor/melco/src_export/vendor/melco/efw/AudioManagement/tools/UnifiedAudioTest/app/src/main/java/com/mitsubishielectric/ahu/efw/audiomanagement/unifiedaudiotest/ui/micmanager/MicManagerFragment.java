package com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.ui.micmanager;

import android.os.Bundle;
import android.support.annotation.NonNull;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.IMicTestService;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.R;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.service.MicTestService;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.ui.main.PageFragment;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.actions.AudioMicActions;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.R;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.ui.main.PageFragment;

public class MicManagerFragment extends PageFragment {
    private static final String LOG_TAG = MicManagerFragment.class.getSimpleName();

    private AudioMicActions mActions;

    public MicManagerFragment withActions(AudioMicActions actions) {
        mActions = actions;
        setServiceConnector(mActions.getServiceConnector());
        setTitleResource(R.string.title_micmanager);
        return this;
    }

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        Log.d(LOG_TAG, "onCreateView T=" + Thread.currentThread().getId());

        View root = inflater.inflate(R.layout.fragment_micmanager, container, false);

        assignListener(root, R.id.btnMicReqAAMicro, mActions::requestAAMicro);
        assignListener(root, R.id.btnMicReqCPTeleph, mActions::requestCPTeleph);
        assignListener(root, R.id.btnMicReleaseAAMicro, mActions::releaseAAMicro);
        assignListener(root, R.id.btnMicReleaseCPTeleph, mActions::releaseCPTeleph);
        assignListener(root, R.id.btnMicStressStart, mActions::startTest);
        assignListener(root, R.id.btnMicStressStop, mActions::stopTest);
        assignListener(root, R.id.btnMicReqAAMicroServ, mActions::requestAAMicroServ);
        assignListener(root, R.id.btnMicReqCPTelephServ, mActions::requestCPTelephServ);
        assignListener(root, R.id.btnMicReleaseAAMicroServ, mActions::releaseAAMicroServ);
        assignListener(root, R.id.btnMicReleaseCPTelephServ, mActions::releaseCPTelephServ);
        assignListener(root, R.id.btnMicReqECALL, mActions::requestECall);
        assignListener(root, R.id.btnMicReleaseECALL, mActions::releaseECall);
        assignListener(root, R.id.btnMicRequestAlexaWakeupWord, mActions::requestAlexaWakeupWord);
        assignListener(root, R.id.btnMicReleaseAlexaWakeupWord, mActions::releaseAlexaWakeupWord);
        assignListener(root, R.id.btnMicRequestAlexaVR, mActions::requestAlexaVR);
        assignListener(root, R.id.btnMicReleaseAlexaVR, mActions::releaseAlexaVR);

        return root;
    }
}

