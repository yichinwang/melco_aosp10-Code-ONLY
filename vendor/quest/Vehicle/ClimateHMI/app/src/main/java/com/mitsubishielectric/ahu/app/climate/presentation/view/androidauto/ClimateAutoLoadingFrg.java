/**
 * @file       ClimateAutoLoadingFrg.java
 * @brief      ClimateAutoLoadingFrg class provide HVAC android auto page.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.androidauto;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.app.climate.R;

import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;

/**
 * @brief Class provide the HVAC android auto class.
 */
public class ClimateAutoLoadingFrg extends MeaaFragment {

    /**
     * @breif Default constructor.
     */
    public ClimateAutoLoadingFrg() {
        //Default constructor
    }

    /**
     * @brief Method gets called on Fragment on create.
     * @param savedInstanceState Bundle data instance.
     */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    /**
     * @brief Method invokes when view is created.
     * @param inflater : LayoutInflater object that can be used to inflate any views fragment
     * @param container : Contains the view to be attached
     * @return View : View of TripAWidgetFragment.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        return inflater.inflate(R.layout.fragment_climate_loading_view, container, false);
    }
}
