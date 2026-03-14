/**
 * @file       IEngModeDetailPresenter.java
 * @brief      IEngModeDetailPresenter class contains the interface from
 *             EngModeDetailPresenter to EngModeDetailPresenter.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author    Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.presentation.presenter;

import android.widget.RadioButton;
import androidx.fragment.app.FragmentActivity;

import java.util.ArrayList;

/**
 * @brief IEngModeDetailPresenter class contains the interface from
 *        EngModeDetailPresenter to EngModeDetailModel.
 */

public interface IEngModeDetailPresenter {

    /**
     * @brief Interface to load EngMode details list item.
     *        Interface provided by EngModeDetailPresenter Class to load the Settings
     *        Details list item.
     * @param activity : activity of FragmentActivity
     */
    void loadEngModeDetailList(FragmentActivity activity);

    /**
     * @brief Interface to call when view is changed.
     * @param viewChange : view Id changed or not.
     */
    void loadEngModeListView(int viewChange);

    /**
     * @brief Interface to register observers.
     */
    void startObserver();

    /**
     * @brief Interface to unregister observers.
     */
    void stopObserver();

    /**
     * @brief Interface for Toggle Button value.
     * @param position : int index of the List item.
     * @param ischecked : boolean new value for the number picker value.
     */
    void onToggleButtonClicked(int position, boolean ischecked);


    /**
     * @brief Interface for Radio button Checked value.
     * @param position : index of the List item.
     * @param radioButtonArrayList : list of radio Buttons.
     */
    void onRadioButtonChanged(int position, ArrayList<RadioButton> radioButtonArrayList);

    /**
     * @brief Method to load the Sub detail list of Setting Items
     * @param position : position of the list item
     */
    void loadEngModeDetailSubList(int position);

    /**
     * @brief Method to perform download function.
     * @param position : position of the list item
     */
    void downloadOrRestoreData(int position);

    /**
     * @brief Interface for Radio list select value.
     * @param position : int index of the List item.
     */
    void onEngModeViewChangedForSubListSelection(int position);

    void showDialogAlert(int propertyId, String message);
}
