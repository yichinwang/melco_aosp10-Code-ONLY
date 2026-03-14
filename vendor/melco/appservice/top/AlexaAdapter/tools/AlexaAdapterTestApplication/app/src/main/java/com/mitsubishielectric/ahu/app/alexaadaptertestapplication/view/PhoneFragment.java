/**
 * @file       PhoneFragment.java
 * @brief      Fragment showing possible Phone API operations.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Vivek Mampilly.
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.view;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.R;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.common.AlexaAppInterfaceManager;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.common.TestData;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.logviewer.LogViewerManager;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.Constants;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.IOnClickListener;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.TestDataParser;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.view.adapter.CommonListAdapter;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager;

import java.util.List;
import java.util.stream.Collectors;

public class PhoneFragment extends Fragment implements IOnClickListener {

    private static final String TAG = AlexaTestAppMainActivity.class.getSimpleName();
    private RecyclerView mListView1;
    private RecyclerView mListView2;
    private Context mContext;
    private List<TestData> mTestApiDataFullList;
    private List<TestData> mTestApiDataApiList;

    public PhoneFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_media, container, false);
        mContext = view.getContext();
        mListView1 = view.findViewById(R.id.api_list);
        mListView2 = view.findViewById(R.id.operation_list);

        mTestApiDataFullList = TestDataParser.parsePhoneItems(mContext);

        mTestApiDataApiList = mTestApiDataFullList.stream()
                .filter(l -> l.getParentItemId() == -1).collect(Collectors.toList());

        mListView1.setLayoutManager(new LinearLayoutManager(mContext));
        mListView1.setHasFixedSize(true);
        mListView1.setAdapter(new CommonListAdapter(mContext, mTestApiDataApiList, this, 0));

        mListView2.setLayoutManager(new LinearLayoutManager(mContext));
        mListView2.setHasFixedSize(true);
        onItemClick(mTestApiDataApiList.get(0));
        return view;
    }

    /**
     * @brief Method to notify item click.
     * @param testData : object of clicked data.
     */
    @Override
    public void onItemClick(TestData testData) {
        //AlexaAdapterLog.log(TAG, "#onItemClick :" + testData.toString());
        if (testData.getParentItemId() == -1) {
            List<TestData> listOpItems = mTestApiDataFullList.stream()
                    .filter(l -> l.getParentItemId() == testData.getItemId())
                    .collect(Collectors.toList());
            CommonListAdapter commonListAdapter = new CommonListAdapter(mContext, listOpItems, this, -1);
            mListView2.post(() -> mListView2.setAdapter(commonListAdapter));
        } else {
            onPerformAction(testData);
        }
    }

    /**
     * @brief Method select action on test data.
     * @param testData : object of clicked data.
     */
    public void onPerformAction(TestData testData) {
        if (testData != null) {
            LogViewerManager.getInstance().autoClearLogs();
            switch (testData.getItemId()) {
                case Constants.ItemId.ITEM_TD_2001:
                    AlexaAppInterfaceManager.getsInstance().requestAudioSource(AlexaAdapterManager.CALL_INCOMING);
                    break;
                case Constants.ItemId.ITEM_TD_2002:
                    AlexaAppInterfaceManager.getsInstance().abandonAudioSource(AlexaAdapterManager.CALL_INCOMING);
                    break;
                case Constants.ItemId.ITEM_TD_2003:
                    AlexaAppInterfaceManager.getsInstance().requestAudioSource(AlexaAdapterManager.CALL_OUTGOING);
                    break;
                case Constants.ItemId.ITEM_TD_2004:
                    AlexaAppInterfaceManager.getsInstance().abandonAudioSource(AlexaAdapterManager.CALL_OUTGOING);
                    break;
                case Constants.ItemId.ITEM_TD_2005:
                    AlexaAppInterfaceManager.getsInstance().requestAudioSource(AlexaAdapterManager.CALL);
                    break;
                case Constants.ItemId.ITEM_TD_2006:
                    AlexaAppInterfaceManager.getsInstance().abandonAudioSource(AlexaAdapterManager.CALL);
                    break;
                default:
                    break;
            }
        }
    }
}
