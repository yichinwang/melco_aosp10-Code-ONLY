package com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.ui.main;


import android.support.v4.app.Fragment;
import android.view.View;

import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.utils.ServiceConnector;

public class PageFragment extends Fragment {

    private String mTitle;
    protected ServiceConnector mServiceConnector;

    public String getTitle() {
        return mTitle;
    }

    protected void assignListener(View root, int id, View.OnClickListener listener) {
        root.findViewById(id).setOnClickListener(listener);
    }

    protected void assignListener(View root, int id, Runnable listener) {
        assignListener(root, id, (v) -> listener.run());
    }

    protected void setServiceConnector(ServiceConnector serviceConnector) {
        mServiceConnector = serviceConnector;
    }

    protected void setTitleResource(int titleResource) {
        if (mServiceConnector != null) {
            mTitle = mServiceConnector.getContext().getString(titleResource);
        }
    }
}
