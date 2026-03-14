/**
 * @file LoadingViewFragment.java
 * @brief LoadingViewFragment class manage to show the loading progress view while loading the
 *        details of climate widget details page.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.widget;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.presentation.view.IRootUpdater;

import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;

/**
 * @brief Class to load the loading progress fragment view while loading the details of the widget
 *        details.
 */
public class LoadingViewFragment extends MeaaFragment implements IRootUpdater {

    /**
     * Instance for the root view.
     */
    View mRootView;

    /**
     * @brief Default constructor.
     */
    public LoadingViewFragment() {
        /*
         * Required empty public constructor*/
    }

    /**
     * @brief Use this factory method to create a new instance of
     *        this fragment using the provided parameters.
     * @return A new instance of fragment LoadingViewFragment.
     */
    public static LoadingViewFragment newInstance() {
        return new LoadingViewFragment();
    }

    /**
     * @brief Method invokes when view is created.
     * @param inflater : LayoutInflater object that can be used to inflate any views fragment
     * @param container : Contains the view to be attached
     * @return View : View of TripAWidgetFragment.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        return inflater.inflate(R.layout.fragment_loading_view, container, false);
    }

    /**
     * @brief Method invokes when view is created.
     * @param view : Current view instance of the Fragment.
     * @param savedInstanceState : Current activity bundle instance.
     */
    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mRootView = view.findViewById(R.id.root_view);
    }

    /**
     * @brief Method gets called on theme change.
     */
    @Override
    public void onRootViewUpdate() {
        if (mRootView != null) {
            //mRootView.updateResources();
        }
    }
}
