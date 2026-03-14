/**
 * @file       MediaFragment.java
 * @brief      Fragment showing possible Media API operations.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Vivek Mampilly.
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.view;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.SharedMemory;
import android.system.ErrnoException;
import android.text.TextUtils;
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
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.media.AlexaMediaBrowserService;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.media.AlexaTestAppMediaManager;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.AudioBufferManager;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.Constants;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.IAlexaAppCallback;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.IAlexaMediaCallback;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.IAlexaMediaSessionCallback;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.IAlexaScreenCallback;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.IOnClickListener;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.ShareMemUtils;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.TestDataParser;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.view.adapter.CommonListAdapter;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.CarPlayConnectionState;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.ControlType;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.Controller;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.ImageType;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.MediaMetadata;

import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class MediaFragment extends Fragment implements IOnClickListener, ShareMemUtils.ISharedMemoryUpdateCallback {

    private static final String TAG = AlexaTestAppMainActivity.class.getSimpleName();
    private static final long LONG_ZERO = 0L;
    public static String sTitle = "";
    public static String sArtist = "";
    public static String sAlbum = "";
    public static long sDuration = 0L;
    public static int sLastAlbumArt = 0;
    public static int sLastMspLogo = 0;
    public static int sLogoAction = 0;
    public static int sAlbumArtAction = 0;
    private RecyclerView mListView1;
    private RecyclerView mListView2;
    private Context mContext;
    private List<TestData> mTestApiDataFullList;
    private List<TestData> mTestApiDataApiList;
    private boolean mIsCoverArtSaved = true;
    private boolean mIsMspLogoSaved = true;
    private boolean mDisplayStatus = false;
    private Controller mPlayPauseController;
    private Controller mNextController;
    private Controller mPreviousController;
    private Controller mShuffleController;
    private Controller mLoopController;
    private Controller mThumbsUpController;
    private Controller mThumbsDownController;
    private Controller mProgressBarController;

    public MediaFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_media, container, false);
        initAlexa();
        mContext = view.getContext();
        mListView1 = view.findViewById(R.id.api_list);
        mListView2 = view.findViewById(R.id.operation_list);

        mTestApiDataFullList = TestDataParser.parseItems(mContext);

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
     * @brief Method to initialise operations with Alexa Adapter.
     */
    private void initAlexa() {
        AlexaAppInterfaceManager.getsInstance().init(getContext());
        getContext().startService(new Intent(getContext(), AlexaMediaBrowserService.class));

        AlexaAppInterfaceManager.getsInstance().registerMediaSessionCallbacks(new IAlexaMediaSessionCallback() {
            @Override
            public void onPlay() {
                LogViewerManager.getInstance()
                        .showLog(Constants.ALEXA_ADAPTER_ALEXA_APP, "Received onPlay", "");
                AlexaAppInterfaceManager.getsInstance().requestAudioSource(AlexaAdapterManager.MEDIA);
            }

            @Override
            public void onPause() {
                LogViewerManager.getInstance()
                        .showLog(Constants.ALEXA_ADAPTER_ALEXA_APP, "Received onPause", "");
            }

            @Override
            public void onStop() {
                LogViewerManager.getInstance()
                        .showLog(Constants.ALEXA_ADAPTER_ALEXA_APP, "Received onStop", "");
            }

            @Override
            public void onSkipToNext() {
                LogViewerManager.getInstance()
                        .showLog(Constants.ALEXA_ADAPTER_ALEXA_APP, "Received onSkipToNext", "");
            }

            @Override
            public void onSkipToPrevious() {
                LogViewerManager.getInstance()
                        .showLog(Constants.ALEXA_ADAPTER_ALEXA_APP, "Received onSkipToPrevious", "");
            }

            @Override
            public void onCustomAction(String action, Bundle extras) {
                LogViewerManager.getInstance()
                        .showLog(Constants.ALEXA_ADAPTER_ALEXA_APP, "Received onCustomAction", action,
                                extras.toString());
            }
        });

        AlexaAppInterfaceManager.getsInstance().registerMediaCallbacks(new IAlexaMediaCallback() {
            @Override
            public void onThumbDownChanged(boolean state) {
                LogViewerManager.getInstance()
                        .showLog(Constants.ALEXA_ADAPTER_MEDIA_APP,
                                "Received onThumbDownChanged ", "State: " + state);
            }

            @Override
            public void onThumbUpChanged(boolean state) {
                LogViewerManager.getInstance()
                        .showLog(Constants.ALEXA_ADAPTER_MEDIA_APP,
                                "Received onThumbUpChanged", "State: " + state);
            }

            @Override
            public void onShuffleModeChanged(boolean shuffleMode) {
                LogViewerManager.getInstance()
                        .showLog(Constants.ALEXA_ADAPTER_MEDIA_APP,
                                "Received onShuffleModeChanged", "ShuffleMode: " + shuffleMode);
            }

            @Override
            public void onLoopModeChanged(boolean loopMode) {
                LogViewerManager.getInstance()
                        .showLog(Constants.ALEXA_ADAPTER_MEDIA_APP,
                                "Received onLoopModeChanged", "LoopMode: " + loopMode);
            }

            @Override
            public void onPlayStateChanged(int playState) {
                LogViewerManager.getInstance()
                        .showLog(Constants.ALEXA_ADAPTER_MEDIA_APP,
                                "Received onPlayStateChanged", "PlayState: " + playState);
            }

            @Override
            public void onAuthStateChanged(boolean authState) {
                LogViewerManager.getInstance()
                        .showLog(Constants.ALEXA_ADAPTER_MEDIA_APP,
                                "Received onAuthStateChanged", "AuthState: " + authState);
                android.util.Log.e(TAG, "onAuthStateChanged: ");
            }

            @Override
            public void onControllerChanged(List<Controller> controllers) {
                LogViewerManager.getInstance()
                        .showControllerListLog(Constants.ALEXA_ADAPTER_MEDIA_APP,
                                "Received onControllerChanged",
                                controllers);
            }

            @Override
            public void onPlaybackTimeChanged(long time) {
                LogViewerManager.getInstance()
                        .showLog(Constants.ALEXA_ADAPTER_MEDIA_APP,
                                "Received onPlaybackTimeChanged",  "time :" + time);
            }

            @Override
            public void onAlbumCoverArtChanged(SharedMemory coverArt) {
                LogViewerManager.getInstance()
                        .showLog(Constants.ALEXA_ADAPTER_MEDIA_APP,
                                "Received onAlbumCoverArtChanged",  "");
                try {
                    LogViewerManager.getInstance().showCoverArt(ShareMemUtils.getInstance().getCoverArt(coverArt));
                } catch (ErrnoException e) {
                    //AlexaAdapterLog.log(TAG, e.getMessage());
                }
            }

            @Override
            public void onMspLogoChanged(SharedMemory sharedMemoryDay, SharedMemory sharedMemoryNight) {
                LogViewerManager.getInstance()
                        .showLog(Constants.ALEXA_ADAPTER_MEDIA_APP,
                                "Received onMspLogoChanged", "");
                try {
                    LogViewerManager.getInstance().showMspLogo(ShareMemUtils.getInstance().getMspLogo(sharedMemoryDay),
                            ShareMemUtils.getInstance().getMspLogo(sharedMemoryNight));
                } catch (ErrnoException e) {
                    //AlexaAdapterLog.log(TAG, e.getMessage());
                }
            }

            @Override
            public void onMetadataChanged(MediaMetadata mediaMetadata) {
                LogViewerManager.getInstance()
                        .showLog(Constants.ALEXA_ADAPTER_MEDIA_APP,
                                "Received onMetadataChanged", mediaMetadata.toString());
            }
        });

        AlexaAppInterfaceManager.getsInstance().registerAlexaAppCallback(new IAlexaAppCallback() {

            @Override
            public void onSharedMemory(ImageType imageType, SharedMemory sharedMemory) {
                if (imageType != null && sharedMemory != null) {
                    LogViewerManager.getInstance()
                            .showLog(Constants.ALEXA_ADAPTER_ALEXA_APP,
                                    "Received onSharedMemory",
                                    "ImageType :" + imageType.name());
                    ShareMemUtils.getInstance().setSharedMemory(imageType, sharedMemory);
                } else {
                    LogViewerManager.getInstance()
                            .showLog(Constants.ALEXA_ADAPTER_ALEXA_APP,
                                    "Received onSharedMemory", "null", "null");
                }
            }

            @Override
            public void onOpenAlexaSession() {
                LogViewerManager.getInstance().showLog(Constants.ALEXA_ADAPTER_ALEXA_APP,
                        "Received onOpenAlexaSession()", "");
                mListView1.post(() -> AlexaAppInterfaceManager.getsInstance()
                    .requestAudioSource(AlexaAdapterManager.VOICE));
            }

            @Override
            public void onCloseAlexaSession() {
                LogViewerManager.getInstance().showLog(Constants.ALEXA_ADAPTER_ALEXA_APP,
                        "Received onCloseAlexaSession()", "");
                mListView1.post(() -> AlexaAppInterfaceManager.getsInstance()
                    .abandonAudioSource(AlexaAdapterManager.VOICE));
            }

            @Override
            public void onInterruptAlexaSession() {
                LogViewerManager.getInstance().showLog(Constants.ALEXA_ADAPTER_ALEXA_APP,
                        "Received onInterruptAlexaSession()", "");
                mListView1.post(() -> AlexaAppInterfaceManager.getsInstance()
                    .abandonAudioSource(AlexaAdapterManager.VOICE));
            }

            @Override
            public void onAudioSourceActionChange(int audioSourceId, int action) {
                LogViewerManager.getInstance().showLog(Constants.ALEXA_ADAPTER_ALEXA_APP,
                        "Received onAudioSourceActionChange(audioSourceId, action)",
                        "audioSourceId: " + audioSourceId + " action: " + action);
                if (audioSourceId == AlexaAdapterManager.MEDIA) {
                    if (action == AlexaAdapterManager.ACTION_START) {
                        mListView1.post(() -> {
                            ShareMemUtils.getInstance().writeCoverArt(mContext,
                                    sAlbumArtAction, MediaFragment.this);
                            ShareMemUtils.getInstance().writeMspLogo(mContext,
                                    sLogoAction, MediaFragment.this);
                            boolean mAlbumArtChanged = sLastAlbumArt != sAlbumArtAction
                                    || sLastMspLogo != sLogoAction;
                            AlexaTestAppMediaManager.getsInstance()
                                    .setMetadata(sArtist, sAlbum, sTitle, sDuration,
                                            mAlbumArtChanged);
                            sLastAlbumArt = sAlbumArtAction;
                            sLastMspLogo = sLogoAction;
                        });
                        mListView1.post(() -> {
                            List<Controller> controllers = new ArrayList<>();
                            controllers.add(getController(ControlType.PLAY_PAUSE));
                            controllers.add(getController(ControlType.NEXT));
                            controllers.add(getController(ControlType.PREVIOUS));
                            controllers.add(getController(ControlType.SHUFFLE));
                            controllers.add(getController(ControlType.LOOP));
                            controllers.add(getController(ControlType.THUMBS_UP));
                            controllers.add(getController(ControlType.THUMBS_DOWN));
                            controllers.add(getController(ControlType.PROGRESS_BAR));
                            AlexaAppInterfaceManager.getsInstance()
                                    .updatePlaybackController(controllers);
                            AlexaTestAppMediaManager.getsInstance()
                                    .play();
                        });
                    } else if (action == AlexaAdapterManager.ACTION_STOP) {
                        AlexaTestAppMediaManager.getsInstance()
                                .changePlayBackState(AlexaAdapterManager.STATE_STOPPED);
                    } else if (action == AlexaAdapterManager.ACTION_PAUSE) {
                        AlexaTestAppMediaManager.getsInstance()
                                .changePlayBackState(AlexaAdapterManager.STATE_PAUSED);
                    } else if (action == AlexaAdapterManager.ACTION_RESUME) {
                        AlexaTestAppMediaManager.getsInstance()
                                .changePlayBackState(AlexaAdapterManager.ACTION_RESUME);
                    }
                }
            }

            @Override
            public void onCarPlayConnectionStateChanged(String deviceId, CarPlayConnectionState connectionState) {
                LogViewerManager.getInstance().showLog(Constants.ALEXA_ADAPTER_ALEXA_APP,
                        "Received onCarPlayConnectionStateChanged",
                        "DeviceId: " + deviceId + ", CarPlayConnectionState: " + connectionState);
            }

            @Override
            public void onPrimaryPhoneChanged(String deviceId) {
                LogViewerManager.getInstance().showLog(Constants.ALEXA_ADAPTER_ALEXA_APP,
                        "Received onPrimaryPhoneChanged",
                        "DeviceId: " + deviceId);
            }

            @Override
            public void onAudioBufferReady(SharedMemory audioBuffer) {
                LogViewerManager.getInstance().showLog(Constants.ALEXA_ADAPTER_ALEXA_APP,
                        "Received onAudioBufferReady", "");
                mListView1.post(() -> AudioBufferManager.getInstance().init(mContext, audioBuffer));
            }

            @Override
            public void requestAuthState() {
                LogViewerManager.getInstance().showLog(Constants.ALEXA_ADAPTER_ALEXA_APP,
                        "Received requestAuthState", "");
            }

            /**
             * Method to get the controller type.
             * @param type : type of the controller.
             * @return controller list.
             */
            public Controller getController(ControlType type) {
                Controller controller = null;
                if (type == ControlType.PLAY_PAUSE && mPlayPauseController != null) {
                    controller = mPlayPauseController;
                } else if (type == ControlType.NEXT && mNextController != null) {
                    controller = mNextController;
                } else if (type == ControlType.PREVIOUS && mPreviousController != null) {
                    controller = mPreviousController;
                } else if (type == ControlType.SHUFFLE && mShuffleController != null) {
                    controller = mShuffleController;
                } else if (type == ControlType.LOOP && mLoopController != null) {
                    controller = mLoopController;
                } else if (type == ControlType.THUMBS_DOWN && mThumbsDownController != null) {
                    controller = mThumbsDownController;
                } else if (type == ControlType.THUMBS_UP && mThumbsUpController != null) {
                    controller = mThumbsUpController;
                } else if (type == ControlType.PROGRESS_BAR && mProgressBarController != null) {
                    controller = mProgressBarController;
                } else {
                    controller = new Controller(type, true, true);
                }
                return controller;
            }
        });

        AlexaAppInterfaceManager.getsInstance().registerAlexaScreenCallback(new IAlexaScreenCallback() {
            @Override
            public void onDisplayCardStatusChanged(boolean status) {
                LogViewerManager.getInstance().showLog(Constants.ALEXA_ADAPTER_DVM,
                        "Received onDisplayCardStatusChanged()", " status  :" + status);
            }
        });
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
            mListView2.post(() -> {
                mListView2.setAdapter(new CommonListAdapter(mContext, listOpItems, this, -1));
            });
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
                    AlexaTestAppMediaManager.getsInstance().setAccountLinkStatus(Constants.VALUE_TRUE);
                    break;
                case Constants.ItemId.ITEM_TD_2002:
                    AlexaTestAppMediaManager.getsInstance().setAccountLinkStatus(Constants.VALUE_FALSE);
                    break;
                case Constants.ItemId.ITEM_TD_2003:
                    AlexaAppInterfaceManager.getsInstance().changeAudioSource();
                    break;
                case Constants.ItemId.ITEM_TD_2061:
                    AlexaAppInterfaceManager.getsInstance().forceChangeAudioSource();
                    break;
                case Constants.ItemId.ITEM_TD_2006:
                    sTitle = testData.getSetValue();
                    break;
                case Constants.ItemId.ITEM_TD_2007:
                    sArtist = testData.getSetValue();
                    break;
                case Constants.ItemId.ITEM_TD_2008:
                    sAlbum = testData.getSetValue();
                    break;
                case Constants.ItemId.ITEM_TD_2009:
                    if (mIsMspLogoSaved && mIsCoverArtSaved) {
                        boolean mAlbumArtChanged = sLastAlbumArt != sAlbumArtAction
                                || sLastMspLogo != sLogoAction;
                        AlexaTestAppMediaManager.getsInstance().setMetadata(sArtist, sAlbum,
                                sTitle, sDuration, mAlbumArtChanged);
                        sLastAlbumArt = sAlbumArtAction;
                        sLastMspLogo = sLogoAction;
                    } else {
                        Snackbar.make(mListView1,
                                "We are updating the image please wait...",
                                Snackbar.LENGTH_LONG).show();
                    }
                    break;
                case Constants.ItemId.ITEM_TD_2010:
                    if (!testData.getSetValue().isEmpty()) {
                        if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_1_MINUS)) {
                            mPlayPauseController = null;
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_0)) {
                            mPlayPauseController = new Controller(ControlType.PLAY_PAUSE,
                                    Constants.VALUE_FALSE, Constants.VALUE_FALSE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_1)) {
                            mPlayPauseController = new Controller(ControlType.PLAY_PAUSE,
                                    Constants.VALUE_FALSE, Constants.VALUE_TRUE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_2)) {
                            mPlayPauseController = new Controller(ControlType.PLAY_PAUSE,
                                    Constants.VALUE_TRUE, Constants.VALUE_FALSE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_3)) {
                            mPlayPauseController = new Controller(ControlType.PLAY_PAUSE,
                                    Constants.VALUE_TRUE, Constants.VALUE_TRUE);
                        } else {
                            //AlexaAdapterLog.log(TAG, "Set correct value");
                        }
                    } else {
                        mPlayPauseController = null;
                    }
                    break;
                case Constants.ItemId.ITEM_TD_2011:
                    if (!testData.getSetValue().isEmpty()) {
                        if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_1_MINUS)) {
                            mNextController = null;
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_0)) {
                            mNextController = new Controller(ControlType.NEXT,
                                    Constants.VALUE_FALSE, Constants.VALUE_FALSE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_1)) {
                            mNextController = new Controller(ControlType.NEXT,
                                    Constants.VALUE_FALSE, Constants.VALUE_TRUE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_2)) {
                            mNextController = new Controller(ControlType.NEXT,
                                    Constants.VALUE_TRUE, Constants.VALUE_FALSE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_3)) {
                            mNextController = new Controller(ControlType.NEXT,
                                    Constants.VALUE_TRUE, Constants.VALUE_TRUE);
                        } else {
                            //AlexaAdapterLog.log(TAG, "Set correct value");
                        }
                    } else {
                        mNextController = null;
                    }
                    break;
                case Constants.ItemId.ITEM_TD_2012:
                    if (!testData.getSetValue().isEmpty()) {
                        if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_1_MINUS)) {
                            mPreviousController = null;
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_0)) {
                            mPreviousController = new Controller(ControlType.PREVIOUS,
                                    Constants.VALUE_FALSE, Constants.VALUE_FALSE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_1)) {
                            mPreviousController = new Controller(ControlType.PREVIOUS,
                                    Constants.VALUE_FALSE, Constants.VALUE_TRUE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_2)) {
                            mPreviousController = new Controller(ControlType.PREVIOUS,
                                    Constants.VALUE_TRUE, Constants.VALUE_FALSE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_3)) {
                            mPreviousController = new Controller(ControlType.PREVIOUS,
                                    Constants.VALUE_TRUE, Constants.VALUE_TRUE);
                        } else {
                            //AlexaAdapterLog.log(TAG, "Set correct value");
                        }
                    } else {
                        mPreviousController = null;
                    }
                    break;
                case Constants.ItemId.ITEM_TD_2013:
                    if (!testData.getSetValue().isEmpty()) {
                        if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_1_MINUS)) {
                            mShuffleController = null;
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_0)) {
                            mShuffleController = new Controller(ControlType.SHUFFLE,
                                    Constants.VALUE_FALSE, Constants.VALUE_FALSE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_1)) {
                            mShuffleController = new Controller(ControlType.SHUFFLE,
                                    Constants.VALUE_FALSE, Constants.VALUE_TRUE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_2)) {
                            mShuffleController = new Controller(ControlType.SHUFFLE,
                                    Constants.VALUE_TRUE, Constants.VALUE_FALSE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_3)) {
                            mShuffleController = new Controller(ControlType.SHUFFLE,
                                    Constants.VALUE_TRUE, Constants.VALUE_TRUE);
                        } else {
                            //AlexaAdapterLog.log(TAG, "Set correct value");
                        }
                    } else {
                        mShuffleController = null;
                    }
                    break;
                case Constants.ItemId.ITEM_TD_2014:
                    if (!testData.getSetValue().isEmpty()) {
                        if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_1_MINUS)) {
                            mLoopController = null;
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_0)) {
                            mLoopController = new Controller(ControlType.LOOP,
                                    Constants.VALUE_FALSE, Constants.VALUE_FALSE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_1)) {
                            mLoopController = new Controller(ControlType.LOOP,
                                    Constants.VALUE_FALSE, Constants.VALUE_TRUE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_2)) {
                            mLoopController = new Controller(ControlType.LOOP,
                                    Constants.VALUE_TRUE, Constants.VALUE_FALSE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_3)) {
                            mLoopController = new Controller(ControlType.LOOP,
                                    Constants.VALUE_TRUE, Constants.VALUE_TRUE);
                        } else {
                            //AlexaAdapterLog.log(TAG, "Set correct value");
                        }
                    } else {
                        mLoopController = null;
                    }
                    break;
                case Constants.ItemId.ITEM_TD_2015:
                    if (!testData.getSetValue().isEmpty()) {
                        if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_1_MINUS)) {
                            mThumbsUpController = null;
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_0)) {
                            mThumbsUpController = new Controller(ControlType.THUMBS_UP,
                                    Constants.VALUE_FALSE, Constants.VALUE_FALSE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_1)) {
                            mThumbsUpController = new Controller(ControlType.THUMBS_UP,
                                    Constants.VALUE_FALSE, Constants.VALUE_TRUE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_2)) {
                            mThumbsUpController = new Controller(ControlType.THUMBS_UP,
                                    Constants.VALUE_TRUE, Constants.VALUE_FALSE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_3)) {
                            mThumbsUpController = new Controller(ControlType.THUMBS_UP,
                                    Constants.VALUE_TRUE, Constants.VALUE_TRUE);
                        } else {
                            //AlexaAdapterLog.log(TAG, "Set correct value");
                        }
                    } else {
                        mThumbsUpController = null;
                    }
                    break;
                case Constants.ItemId.ITEM_TD_2016:
                    if (!testData.getSetValue().isEmpty()) {
                        if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_1_MINUS)) {
                            mThumbsDownController = null;
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_0)) {
                            mThumbsDownController = new Controller(ControlType.THUMBS_DOWN,
                                    Constants.VALUE_FALSE, Constants.VALUE_FALSE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_1)) {
                            mThumbsDownController = new Controller(ControlType.THUMBS_DOWN,
                                    Constants.VALUE_FALSE, Constants.VALUE_TRUE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_2)) {
                            mThumbsDownController = new Controller(ControlType.THUMBS_DOWN,
                                    Constants.VALUE_TRUE, Constants.VALUE_FALSE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_3)) {
                            mThumbsDownController = new Controller(ControlType.THUMBS_DOWN,
                                    Constants.VALUE_TRUE, Constants.VALUE_TRUE);
                        } else {
                            //AlexaAdapterLog.log(TAG, "Set correct value");
                        }
                    } else {
                        mThumbsDownController = null;
                    }
                    break;
                case Constants.ItemId.ITEM_TD_2017:
                    setPlayControlState();
                    break;
                case Constants.ItemId.ITEM_TD_2018:
                    AlexaAppInterfaceManager.getsInstance().play();
                    break;
                case Constants.ItemId.ITEM_TD_2019:
                    AlexaAppInterfaceManager.getsInstance().pause();
                    break;
                case Constants.ItemId.ITEM_TD_2020:
                    AlexaAppInterfaceManager.getsInstance().playNext();
                    break;
                case Constants.ItemId.ITEM_TD_2021:
                    AlexaAppInterfaceManager.getsInstance().playPrevious();
                    break;
                case Constants.ItemId.ITEM_TD_2022:
                    AlexaAppInterfaceManager.getsInstance().changeShuffleMode(Constants.VALUE_TRUE);
                    break;
                case Constants.ItemId.ITEM_TD_2023:
                    AlexaAppInterfaceManager.getsInstance().changeShuffleMode(Constants.VALUE_FALSE);
                    break;
                case Constants.ItemId.ITEM_TD_2024:
                    AlexaAppInterfaceManager.getsInstance().changeLoopMode(Constants.VALUE_TRUE);
                    break;
                case Constants.ItemId.ITEM_TD_2025:
                    AlexaAppInterfaceManager.getsInstance().changeLoopMode(Constants.VALUE_FALSE);
                    break;
                case Constants.ItemId.ITEM_TD_2026:
                    AlexaAppInterfaceManager.getsInstance().changeThumbUpState(Constants.VALUE_TRUE);
                    break;
                case Constants.ItemId.ITEM_TD_2027:
                    AlexaAppInterfaceManager.getsInstance().changeThumbUpState(Constants.VALUE_FALSE);
                    break;
                case Constants.ItemId.ITEM_TD_2028:
                    AlexaAppInterfaceManager.getsInstance().changeThumbDownState(Constants.VALUE_TRUE);
                    break;
                case Constants.ItemId.ITEM_TD_2029:
                    AlexaAppInterfaceManager.getsInstance().changeThumbDownState(Constants.VALUE_FALSE);
                    break;
                case Constants.ItemId.ITEM_TD_2031:
                    AlexaTestAppMediaManager.getsInstance().play();
                    break;
                case Constants.ItemId.ITEM_TD_2032:
                    AlexaTestAppMediaManager.getsInstance().pause();
                    break;
                case Constants.ItemId.ITEM_TD_2035:
                    AlexaTestAppMediaManager.getsInstance().changeShuffleMode(Constants.VALUE_TRUE);
                    break;
                case Constants.ItemId.ITEM_TD_2036:
                    AlexaTestAppMediaManager.getsInstance().changeShuffleMode(Constants.VALUE_FALSE);
                    break;
                case Constants.ItemId.ITEM_TD_2037:
                    AlexaTestAppMediaManager.getsInstance().changeLoopMode(Constants.VALUE_TRUE);
                    break;
                case Constants.ItemId.ITEM_TD_2038:
                    AlexaTestAppMediaManager.getsInstance().changeLoopMode(Constants.VALUE_FALSE);
                    break;
                case Constants.ItemId.ITEM_TD_2039:
                    AlexaTestAppMediaManager.getsInstance().changeThumbsUpMode(Constants.VALUE_TRUE);
                    break;
                case Constants.ItemId.ITEM_TD_2040:
                    AlexaTestAppMediaManager.getsInstance().changeThumbsUpMode(Constants.VALUE_FALSE);
                    break;
                case Constants.ItemId.ITEM_TD_2041:
                    AlexaTestAppMediaManager.getsInstance().changeThumbsDownMode(Constants.VALUE_TRUE);
                    break;
                case Constants.ItemId.ITEM_TD_2042:
                    AlexaTestAppMediaManager.getsInstance().changeThumbsDownMode(Constants.VALUE_FALSE);
                    break;
                case Constants.ItemId.ITEM_TD_2043:
                    if (!testData.getSetValue().isEmpty() && TextUtils.isDigitsOnly(testData.getSetValue())) {
                        long playTime = Long.parseLong(testData.getSetValue());
                        AlexaTestAppMediaManager.getsInstance().changePlayBackTime(playTime);
                    } else {
                        //AlexaAdapterLog.log(TAG, "Set correct value");
                    }
                    break;
                case Constants.ItemId.ITEM_TD_2044:
                    if (!testData.getSetValue().isEmpty() && TextUtils.isDigitsOnly(testData.getSetValue())) {
                        sDuration = Long.parseLong(testData.getSetValue());
                    } else {
                        sDuration = LONG_ZERO;
                    }
                    break;
                case Constants.ItemId.ITEM_TD_2050:
                    if (!testData.getSetValue().isEmpty() && TextUtils.isDigitsOnly(testData.getSetValue())) {
                        int action = Integer.parseInt(testData.getSetValue());
                        sAlbumArtAction = action;
                        ShareMemUtils.getInstance()
                                .writeCoverArt(getContext(), action, this);
                    }
                    break;
                case Constants.ItemId.ITEM_TD_2051:
                    if (!testData.getSetValue().isEmpty() && TextUtils.isDigitsOnly(testData.getSetValue())) {
                        int action = Integer.parseInt(testData.getSetValue());
                        sLogoAction = action;
                        ShareMemUtils.getInstance()
                                .writeMspLogo(getContext(), action, this);
                    }
                    break;
                case Constants.ItemId.ITEM_TD_2052:
                    AlexaAppInterfaceManager.getsInstance().getStartedButtonActivated();
                    break;

                case Constants.ItemId.ITEM_TD_2053:
                    if (!testData.getSetValue().isEmpty() && TextUtils.isDigitsOnly(testData.getSetValue())) {
                        int playState = Integer.parseInt(testData.getSetValue());
                        AlexaTestAppMediaManager.getsInstance().changePlayBackState(playState);
                    } else {
                        //AlexaAdapterLog.log(TAG, "Set correct value");
                    }
                    break;
                case Constants.ItemId.ITEM_TD_2054:
                    AlexaAppInterfaceManager.getsInstance()
                            .requestAudioSource(AlexaAdapterManager.VOICE);
                    break;
                case Constants.ItemId.ITEM_TD_2055:
                    AlexaAppInterfaceManager.getsInstance()
                            .alexaButtonActivated();
                    break;
                case Constants.ItemId.ITEM_TD_2056:
                    //sendBroadcast(mContext);
                    break;
                case Constants.ItemId.ITEM_TD_2057:
                    AlexaAppInterfaceManager.getsInstance()
                            .closeAlexaSession();
                    break;
                case Constants.ItemId.ITEM_TD_2058:
                    if (!testData.getSetValue().isEmpty()) {
                        if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_1_MINUS)) {
                            mProgressBarController = null;
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_0)) {
                            mProgressBarController = new Controller(ControlType.PROGRESS_BAR,
                                    Constants.VALUE_FALSE, Constants.VALUE_FALSE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_1)) {
                            mProgressBarController = new Controller(ControlType.PROGRESS_BAR,
                                    Constants.VALUE_FALSE, Constants.VALUE_TRUE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_2)) {
                            mProgressBarController = new Controller(ControlType.PROGRESS_BAR,
                                    Constants.VALUE_TRUE, Constants.VALUE_FALSE);
                        } else if (testData.getSetValue().equalsIgnoreCase(Constants.InputValue.INPUT_3)) {
                            mProgressBarController = new Controller(ControlType.PROGRESS_BAR,
                                    Constants.VALUE_TRUE, Constants.VALUE_TRUE);
                        } else {
                            //AlexaAdapterLog.log(TAG, "Set correct value");
                        }
                    } else {
                        mProgressBarController = null;
                    }
                    break;
                case Constants.ItemId.ITEM_TD_2059:
                    AlexaAppInterfaceManager.getsInstance()
                            .requestAudioSource(AlexaAdapterManager.WUW);
                    break;
                case Constants.ItemId.ITEM_TD_2060:
                    AlexaAppInterfaceManager.getsInstance()
                            .abandonAudioSource(AlexaAdapterManager.WUW);
                    break;
                case Constants.ItemId.ITEM_TD_2062:
                    AlexaAppInterfaceManager.getsInstance()
                            .setDisplayCardStatus(true);
                    mDisplayStatus = true;
                    break;
                case Constants.ItemId.ITEM_TD_2063:
                    AlexaAppInterfaceManager.getsInstance()
                            .setDisplayCardStatus(false);
                    mDisplayStatus = false;
                    break;

                default:
                    //AlexaAdapterLog.log(TAG, "#onPerformAction : Not valid item id");
                    break;
            }
        }
    }

    /**
     * Method to send broadcast to alexa adapter.
     * @param context : context.
     */
    private void sendBroadcast(Context context) {
        Intent intent = new Intent();
        intent.setAction(Constants.ACTION_CLOSE_BROADCAST);
        PackageManager pm = mContext.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(intent,
                0);
        if (resolveInfoList == null || resolveInfoList.size() != 1) {
            //AlexaAdapterLog.log(TAG, "issue");
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                intent = new Intent();
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                intent.setComponent(componentName);
                intent.setAction(Constants.ACTION_CLOSE_BROADCAST);
                intent.setPackage(Constants.ALEXA_ADAPTER_PACKAGE);
                mContext.sendBroadcast(intent, Constants.DEVICE_MANAGET_PERMISSION);
            }
        }
    }

    /**
     * @brief Method to set and send play control state.
     */
    private void setPlayControlState() {
        List<Controller> controllerList = new ArrayList<>();
        if (mPlayPauseController != null) {
            controllerList.add(mPlayPauseController);
        }
        if (mNextController != null) {
            controllerList.add(mNextController);
        }
        if (mPreviousController != null) {
            controllerList.add(mPreviousController);
        }
        if (mShuffleController != null) {
            controllerList.add(mShuffleController);
        }
        if (mLoopController != null) {
            controllerList.add(mLoopController);
        }
        if (mThumbsUpController != null) {
            controllerList.add(mThumbsUpController);
        }
        if (mThumbsDownController != null) {
            controllerList.add(mThumbsDownController);
        }
        if (mProgressBarController != null) {
            controllerList.add(mProgressBarController);
        }
        //AlexaAdapterLog.log(TAG, "setPlayControlState Size: " + controllerList.size());
        AlexaAppInterfaceManager.getsInstance().updatePlaybackController(controllerList);
    }

    /**
     * Method to notify cover-art.
     * @param status status.
     */
    @Override
    public void onCoverArtUpdated(boolean status) {
        mIsCoverArtSaved = status;
    }

    /**
     * Method to notify mspLogo update.
     * @param status : status.
     */
    @Override
    public void onMspLogoUpdated(boolean status) {
        mIsMspLogoSaved = status;
    }
}
