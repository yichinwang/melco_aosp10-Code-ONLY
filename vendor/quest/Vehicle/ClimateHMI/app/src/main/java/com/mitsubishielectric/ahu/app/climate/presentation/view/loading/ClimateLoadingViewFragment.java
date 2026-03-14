/**
 * @file ClimateLoadingViewFragment.java
 * @brief ClimateLoadingViewFragment class manage to show the loading progress view while loading the
 *        details of climate widget details page.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.loading;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.presentation.view.IRootUpdater;


/**
 * @brief Class to load the loading progress fragment view while loading the details of the widget
 *        details.
 */
public class ClimateLoadingViewFragment extends Fragment implements IRootUpdater {

    /**
     * Instance for the root view.
     */
    View mRootView;

    /**
     * @brief Default constructor.
     */
    public ClimateLoadingViewFragment() {
        /*
         * Required empty public constructor*/
    }

    /**
     * @brief Use this factory method to create a new instance of
     *        this fragment using the provided parameters.
     * @return A new instance of fragment LoadingViewFragment.
     */
    public static ClimateLoadingViewFragment newInstance() {
        return new ClimateLoadingViewFragment();
    }

    /**
     * @brief Method invokes when view is created
     * @param inflater : LayoutInflater object that can be used to inflate any views
     *                           in the fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return mFrontOffFragmentView : view.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_climate_loading_view, container, false);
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
