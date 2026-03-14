
/**
 * @file        DabBrowseGenreListPresenterImp.java
 * @brief       This file contains the Genre List presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan k
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.DabGenrePtyData;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.dab.DabBrowseGenreListModelImpl;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.dab.IDabBrowseGenreListModel;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaBasePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.IDabBrowseGenreListView;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PtyInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @brief Implementation of DabBrowseGenreListPresenterImp class.
 *        This class contain implementation for Genre List.
 */
public class DabBrowseGenreListPresenterImp extends MediaBasePresenterImpl
        implements IDabBrowseGenreListPresenter {


    /**
     * Variable to store object of IDabBrowseGenreListModel.
     */
    private IDabBrowseGenreListModel mDabBrowseGenreListModel;


    /**
     * Variable to store object of IDabBrowseEnsembleListView.
     */
    private IDabBrowseGenreListView mDabBrowseGenreListView;

    /**
     * @brief DabBrowseGenreListPresenterImp constructor.
     */
    public DabBrowseGenreListPresenterImp(IDabBrowseGenreListView iDabBrowseGenreListView) {
        mDabBrowseGenreListView = iDabBrowseGenreListView;
        mDabBrowseGenreListModel = new DabBrowseGenreListModelImpl();
        initBasePresenter(mDabBrowseGenreListView, mDabBrowseGenreListModel);

    }

    /**
     * @brief  Mapping and get required genre List.
     * @param  ptyList     : Pty List.
     * @param genreList    : Genre Array list
     * @return List        : Display Genre List.
     */
    private List<DabGenrePtyData> mapPtyList(List<PtyInfo> ptyList, String[] genreList) {
        TraceLog.entryLog();
        List<DabGenrePtyData> displayGenreList = new ArrayList<>();
        for (PtyInfo ptyInfo : ptyList) {
            if (ptyInfo.getCode() < genreList.length) {
                TraceLog.log(Log.INFO, TAG, "PtyGenreCode : " + ptyInfo.getGenre() + "PtyCode : " + ptyInfo.getCode());
                DabGenrePtyData dabGenrePtyData = new DabGenrePtyData(
                        ptyInfo.getCode(),
                        genreList[ptyInfo.getCode()],
                        ptyInfo.getGenre());
                displayGenreList.add(dabGenrePtyData);
            }
        }
        Collections.sort(displayGenreList, (displayGenreList1, displayNextGenreList) -> {
            int mSortResult = RadioConstants.INVALID_VALUE;
            if (displayGenreList1 != null && displayGenreList1.getmGenreName() != null
                    && displayNextGenreList != null && displayNextGenreList.getmGenreName() != null) {
                mSortResult = displayGenreList1.getmGenreName().compareTo(displayNextGenreList.getmGenreName());
            }
            return mSortResult;
        });
        TraceLog.exitLog();
        return displayGenreList;
    }

    /**
     * @brief  Method to get Genre List.
     * @param  band     : Dab Band Id.
     * @param genreList : Genre Array list.
     * @return List     : Genre List.
     */
    @Override
    public List<DabGenrePtyData> getGenreList(int band, String[] genreList) {
        return mapPtyList(mDabBrowseGenreListModel.getGenreList(band), genreList);
    }

    /**
     * @brief  Getting Genre of genre.
     * @param  band        : Band Id.
     * @param  ptyList     : Genre List.
     * @return Int         : Response value.
     */
    @Override
    public int setFilteredStationListByPty(int band, List<PtyInfo> ptyList) {
        return mDabBrowseGenreListModel.setFilteredStationListByPty(band, ptyList);
    }


}