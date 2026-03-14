package com.siriusxm.emmademo;

import android.Manifest;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.preference.PreferenceManager;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.util.Pair;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.siriusxm.emma.EmmaInitialization;
import com.siriusxm.emma.PalInitialization;
import com.siriusxm.emma.generated.AffinityTypeType;
import com.siriusxm.emma.generated.ApiNeriticLink;
import com.siriusxm.emma.generated.AppNeriticLink;
import com.siriusxm.emma.generated.ArtistRadioChannel;
import com.siriusxm.emma.generated.ArtistRadioContent;
import com.siriusxm.emma.generated.ArtistRadioTrack;
import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.Bool;
import com.siriusxm.emma.generated.Category;
import com.siriusxm.emma.generated.DateTime;
import com.siriusxm.emma.generated.Episode;
import com.siriusxm.emma.generated.FaultEventInfo;
import com.siriusxm.emma.generated.FaultEventAPI;
import com.siriusxm.emma.generated.FaultEventBaseline;
import com.siriusxm.emma.generated.FaultEventResumeFailed;
import com.siriusxm.emma.generated.FaultEventTypes;
import com.siriusxm.emma.generated.FavoriteItem;
import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.IClientInformation.SmartFavoritesSource;
import com.siriusxm.emma.generated.ISatSystemService;
import com.siriusxm.emma.generated.IServiceManagerListener;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.IVehicleInfo;
import com.siriusxm.emma.generated.ImageSet;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.Milliseconds;
import com.siriusxm.emma.generated.NeriticLink;
import com.siriusxm.emma.generated.NotificationStateType;
import com.siriusxm.emma.generated.NowPlayingArtistRadioInformation;
import com.siriusxm.emma.generated.Phonetic;
import com.siriusxm.emma.generated.PrivacyMode;
import com.siriusxm.emma.generated.PrivacyModeType;
import com.siriusxm.emma.generated.ProfileAvatar;
import com.siriusxm.emma.generated.Sampa;
import com.siriusxm.emma.generated.ScalarSportsEventPossession;
import com.siriusxm.emma.generated.SearchAsset;
import com.siriusxm.emma.generated.SearchSuggestion;
import com.siriusxm.emma.generated.ServiceId;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceManagerState;
import com.siriusxm.emma.generated.ServiceState;
import com.siriusxm.emma.generated.Show;
import com.siriusxm.emma.generated.SportsEvent;
import com.siriusxm.emma.generated.SportsEventPossession;
import com.siriusxm.emma.generated.SportsEventState;
import com.siriusxm.emma.generated.SportsTeam;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StatusCode;
import com.siriusxm.emma.generated.StringType;
import com.siriusxm.emma.generated.SuperCategory;
import com.siriusxm.emma.generated.UserNotification;
import com.siriusxm.emma.generated.UserNotificationButton;
import com.siriusxm.emma.generated.UserSetting;
import com.siriusxm.emma.generated.UserSettingContinueListeningNotifications;
import com.siriusxm.emma.generated.UserSettingEnableArtistSongNotifications;
import com.siriusxm.emma.generated.UserSettingEnableNotifications;
import com.siriusxm.emma.generated.UserSettingFamilySafe;
import com.siriusxm.emma.generated.UserSettingLocationService;
import com.siriusxm.emma.generated.UserSettingSportsReminders;
import com.siriusxm.emma.generated.UserSettingTuneStart;
import com.siriusxm.emma.generated.UserSettings;
import com.siriusxm.emma.generated.VectorArtistRadioChannel;
import com.siriusxm.emma.generated.VectorCategory;
import com.siriusxm.emma.generated.VectorEpisode;
import com.siriusxm.emma.generated.VectorLiveChannel;
import com.siriusxm.emma.generated.VectorSampa;
import com.siriusxm.emma.generated.VectorSearchResults;
import com.siriusxm.emma.generated.VectorSearchSuggestion;
import com.siriusxm.emma.generated.VectorShow;
import com.siriusxm.emma.generated.VectorSportsEvent;
import com.siriusxm.emma.generated.VectorSuperCategory;
import com.siriusxm.emma.generated.VectorUInt;
import com.siriusxm.emma.platform.clientinfo.ClientInfoImpl;
import com.siriusxm.emma.platform.clientinfo.IClientInfo;
import com.siriusxm.emma.platform.clientstatus.ClientStatus;
import com.siriusxm.emmademo.adapters.AvatarRecyclerViewAdapter;
import com.siriusxm.emmademo.adapters.CategoryAdapter;
import com.siriusxm.emmademo.adapters.ChannelAdapter;
import com.siriusxm.emmademo.notifications.NotificationUtil;
import com.siriusxm.emma.platform.gpbuilder.GPBuilder;
import com.siriusxm.emmademo.channel_list.ChannelListActivity;
import com.siriusxm.emmademo.permissions.PermissionsChecker;
import com.siriusxm.emmademo.permissions.PermissionsCheckerKt;
import com.siriusxm.emmademo.util.EmmaBiConsumer;
import com.siriusxm.emmademo.util.EmmaConsumer;
import com.siriusxm.emmademo.util.EmmaImmutableListAdapter;
import com.siriusxm.emmademo.util.EmmaTriConsumer;
import com.siriusxm.emmapal.BuildConfig;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.Future;

public class MainActivity extends AppCompatActivity implements MainViewCallback {

    public static final String TAG = MainActivity.class.getSimpleName();

    private static final int FAULT_CODE_LOCATION_RESTRICTED = 0;
    private static final int FAULT_CODE_CANT_DETERMINE_LOCATION = 1;

    private static final String MSG_GUID_DELIMITER = "-";

    // These views/fencing tokens are accessed on the UI thread.  (And fencing token values are
    // created by AudioPlayerServiceListener.)  Note that the logic to update these
    // images might not be correct in terms of clearing images immediately when
    // changing the channel or seeing a new song or album, etc.
    private long mChannelLogoFencingToken;
    private ImageView mChannelLogo;
    private long mAlbumArtFencingToken;
    private ImageView mAlbumArt;
    private long mChannelBackgroundFencingToken;
    private ImageView mChannelBackground;
    private long mTuneInfoTextFencingToken;  // Covers both mTuneInfoText and mExtraTuneInfoText.
    private long mTuneRequestFencingToken;  // Used for restart button visibility
    private long mSearchSuggestionsFencingToken;
    private long mSearchSuggestionsSourceFencingToken;
    private TextView mExtraTuneInfoText;
    private TextView mRemainingTimeText;
    private Timer mRemainingTimeUpdateTimer;
    private Button mAlertsBtnSwitchSource;
    private TextView mSignalStatusText;
    private TextView mAudioStatusText;

    private View mLoadingSpinner;
    private TextView mGeneralInfoText;
    private TextView mAlertsText;
    private Button mAlertsBtnListenNow;
    private EditText mTuneEdit;
    private AutoCompleteTextView mSearchEdit;
    private Button mMpfaBtn;
    private Button mToggleDriverBtn;
    private Button mSendUserMetricsBtn;
    private Button mRestartBtn;
    private Button mStartBtn, mHibernateControlBtn;
    private Button mShutdownBtn, mSettingsBtn;
    private Button mTogglesBtn;
    private Button mLiveSportsBtn;
    private Button mTuneToEpisodeBtn;
    private Button mFavoritesBtn;
    private Button mPresetsBtn;
    private Button mProfilesBtn;
    private Button mAlertsBtn;
    private Button mFirmwareUpdateBtn;
    private Button mSportsAlertsBtn;
    private Dialog mSportsAlertsDialog;
    private View.OnClickListener mBtnClickListener;
    private Dialog mAuthDialog;
    private Button mConversionBtn;
    private Button mArtistRadioBtn;

    //group buttons
    private Button mGeneralControlsBtn;
    private Button mGeneralSearchBtn;
    private Button mGeneralInfoBtn;

    private Button generateGoldenPackageBtn;
    private Button mCleanSatCycleFiles;

    private static ServiceManager mServiceManager;
    private IServiceManagerListener mMainListener;
    private UserDataServiceListener mUserDataListener;
    private AudioPlayerServiceListener mAudioPlayerListener;
    private SatSystemListener mSatSystemListener;
    private SMCUListener mSmcuListener;
    private VoiceSearchListener mVoiceSearchListener;
    private SportsServiceListener mSportsServiceListener;

    private ProfilesUtil mProfilesUtil;

    private Timer mTimer = new Timer();
    private String[] mAutocompleteSearchStringList;
    private ArrayAdapter mAutocompleteSearchArrayAdapter;

    // skipLimits
    private boolean mIsBackwardSkipAllowed = false;
    private boolean mIsForwardSkipAllowed = false;
    private int mBackwardSkipLimit = 0;
    private int mForwardSkipLimit = 0;

    private DemoVehicleInfoImpl mVehicleInfoImpl = new DemoVehicleInfoImpl();
    private int antennaState = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        this.requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(savedInstanceState);
        // Set default values of Preferences the first time the app runs.
        PreferenceManager.setDefaultValues(this, R.xml.fragment_preferences, false);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_main);

        initSubviewVars();
        grayMostButtons();
        // We set up listening to the start and settings buttons right
        // away, so that we can change startup settings without
        // requiring startup to finish (or launch) first.
        listenToPreStartButtons();
        // Don't show the spinner (until Start has been pressed).
        hideSpinner();
    }

    @Override
    protected void onResume() {
        Log.v(TAG, "MainActivity::onResume called");
        super.onResume();
        SharedPreferences sharedPref = PreferenceManager.getDefaultSharedPreferences(this);
        boolean isAccountButtonClicked = sharedPref.getBoolean("account_button", false);
        Log.d(TAG,"IsAccountButtonClicked: " + isAccountButtonClicked);
        if (isAccountButtonClicked) {
            SharedPreferences.Editor editor = sharedPref.edit();
            editor.putBoolean("account_button", false);
            editor.commit();
            ConversionUtil conversionUtil = ConversionUtil.getInstance(mServiceManager, MainActivity.this, MainActivity.this);
            conversionUtil.getFirstPage();
        }
        ClientStatus.INSTANCE.setIsBackground(false); // Tell the ClientStatus PAL that the app has returned to the foreground.
    }

    @Override
    public void onPause() {
        Log.v(TAG, "MainActivity::onPause called");
        super.onPause();
        ClientStatus.INSTANCE.setIsBackground(true); // Tell the ClientStatus PAL that the app has moved to the background.
        AlertsUtil.deInitialize();
        FavoritesUtil.deInitialize();
        ListeningHistoryUtil.deInitialize();
    }

    @Override
    protected void onStart() {
        super.onStart();

        checkAndRequestPermissions();
    }

    @Override
    protected void onStop() {
        if(permissionsFuture != null) {
            permissionsFuture.cancel(true);
            permissionsFuture = null;
        }
        super.onStop();
    }

    private void createExternalMemoryLog() {
        if (isExternalStorageWritable()) {
            File logDirectory = getExternalFilesDir(null);
            File logFile = new File(logDirectory, "logcat" + (new SimpleDateFormat("yyyy-MM-dd_HH_MM_SS.S").format(Calendar.getInstance().getTime())) + ".txt" );

            if (logDirectory.exists() || logDirectory.mkdir()) {
                try {
                    Process process = Runtime.getRuntime().exec("logcat -c");
                    process = Runtime.getRuntime().exec("logcat -f " + logFile);
                } catch (IOException e) {
                    e.printStackTrace();
                }

            } else {
                displayError(TAG, "Directory " + logDirectory.getPath() + " does not exist and could not be created!");
            }
        } else if (isExternalStorageReadonly()) {
            displayError(TAG, "External storage read only!");
        } else {
            displayError(TAG, "External storage not accessible!");
        }
    }

    // Checks if external storage is available with read/write access
    private boolean isExternalStorageWritable() {
        String state = Environment.getExternalStorageState();
        return (Environment.MEDIA_MOUNTED.equals(state));
    }

    // Checks if external storage is available with read only access
    private boolean isExternalStorageReadonly() {
        String state = Environment.getExternalStorageState();
        return Environment.MEDIA_MOUNTED_READ_ONLY.equals(state);
    }

    void checkAndRequestPermissions() {
        if(permissionsFuture == null) {
            String[] permissions = new String[] {
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.CALL_PHONE,
                    Manifest.permission.RECORD_AUDIO,
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
            };
            permissionsFuture = PermissionsCheckerKt.checkAndRequestPermissions(this, permissions);
            new Thread() {
                @Override
                public void run() {
                    PermissionsChecker.PermissionsResult result = permissionsFuture.get();
                    if(result != PermissionsChecker.PermissionsResult.GRANTED) {
                        runOnUiThread(() -> Toast.makeText(MainActivity.this, "Permissions not granted!", Toast.LENGTH_LONG).show());
                    }
                }
            }.start();
        }
    }

    boolean checkPermissions() {
        String[] permissions = new String[] {
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.CALL_PHONE,
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
        };
        return PermissionsCheckerKt.checkPermissions(this, permissions);
    }

    @Override
    public void onNewIntent(Intent intent) {
        Log.v(TAG, "MainActivity::onNewIntent called");

        String apiLink = intent.getStringExtra(NotificationUtil.EXTRA_API_LINK);
        String appLink = intent.getStringExtra(NotificationUtil.EXTRA_APP_LINK);
        String guid = intent.getStringExtra(NotificationUtil.CHANNEL_SID);

        if (guid != null && !guid.isEmpty()) {
            String[] splits = guid.split(MSG_GUID_DELIMITER);
            if (splits.length == 2) {
                String sid = splits[1];
                Log.d(TAG,"Channel Sid: " + sid);
                ControlsUtil.tuneToChannelBySid(mServiceManager, sid);
            }
            UserMessageUtil.setUserMessageDismiss(this, guid);
            return;
        }
        if(apiLink != null && !apiLink.isEmpty()) {
            Log.d(TAG, "apiLink passed: " + apiLink + ", tuning...");
            NeriticLink neriticLink = new NeriticLink(new StringType(apiLink));
            NeriticUtil.handleNeriticLink(neriticLink, getServiceManager(), this);
        }

        if(appLink != null && !appLink.isEmpty()) {
            Log.d(TAG, "appLink passed: " + appLink);
            NeriticLink neriticLink = new NeriticLink(new StringType(appLink));
            NeriticUtil.handleNeriticLink(neriticLink, getServiceManager(), this);
        }
    }

    public static String getSxeDlServerUrlSetting(SharedPreferences sharedPref) {
        String ret = sharedPref.getString("gSxeDlServerUrlSetting", "");
        Log.d(TAG, "Settings.gSxeDlServerUrlSetting: " + ret);
        return ret;
    }

    private static boolean getExternalMemoryLogSetting(SharedPreferences sharedPref) {
        boolean ret = sharedPref.getBoolean("gExternalMemoryLogcat", true);
        Log.d(TAG, "Settings.gExternalMemoryLogcat: " + ret);
        return ret;
    }

    @Override
    public final void displayError(String tag, String text) {
        final String concatted = "Error: " + text;
        Log.e(tag, concatted);
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mGeneralInfoText.setText(concatted);
            }
        });
    }

    @Override
    public final void appendError(String tag, final String text) {
        final String concatted = "Error: " + text;
        Log.e(tag, concatted);
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mGeneralInfoText.append("\n" + concatted);
            }
        });
    }

    // The difference between displaySuccess and displayGeneralInfo is that
    // displaySuccess is called at the completion of a user action, while
    // displayGeneralInfo is... everything else?
    // Either these will converge to the same method or they'll diverge with different
    // behavior.
    @Override
    public final void displaySuccess(final String text) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mGeneralInfoText.setText(text);
            }
        });
    }

    @Override
    public final void displayGeneralInfo(final String text) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mGeneralInfoText.setText(text);
            }
        });
    }

    @Override
    public final void appendInfo(final String text) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mGeneralInfoText.append("\n" + text);
            }
        });
    }

    private final void factoryActivationPackageDialog(final int packageIndex) {
        if (!FactoryActivationUtil.packageIndexInRange(packageIndex)) {
            displayError(TAG, "factoryActivation package index out of range: " + packageIndex);
            return;
        }

        final CharSequence[] optionList = {"Query", "Select", "Validate"};
        final int[] mCheckedItem = {-1};
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Select factory activation (index = " + packageIndex + ")")
                .setSingleChoiceItems(optionList, mCheckedItem[0], new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        // i is 0, 1, or 2.
                        Log.d(TAG, "factoryActivation selected I: " + i);
                        mCheckedItem[0] = i;
                    }
                }).setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {
                        // id is -1, it means POSITIVE
                        Log.d(TAG, "Selected factoryActivation");
                        final int choice = mCheckedItem[0];
                        StatusCode result;
                        if (choice == 0) {
                            FactoryActivationUtil.queryPackage(mServiceManager, MainActivity.this, packageIndex);
                        } else if (choice == 1) {
                            FactoryActivationUtil.selectPackage(mServiceManager, MainActivity.this, packageIndex);
                        } else if (choice == 2) {
                            FactoryActivationUtil.validatePackage(mServiceManager, MainActivity.this);
                        } else {
                            displayError(TAG, "factoryActivation: nothing selected");
                            return;
                        }
                    }
                }).setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {
                        // Do nothing
                    }
                }).create();
        dialog.show();
    }

    private void updateAutoPlay() {
        SharedPreferences sharedPref = PreferenceManager.getDefaultSharedPreferences(MainActivity.this);
        boolean isAutoPlayEnabled = sharedPref.getBoolean("gAutoPlaySetting", true);
        ControlsUtil.setAutoPlay(mServiceManager, isAutoPlayEnabled);
    }

    private void updateAutoPlay(boolean autoPlay) {
        ControlsUtil.setAutoPlay(mServiceManager, autoPlay);
    }

    public void onReadyAudio() {
        updateAutoPlay();
        if (ControlsUtil.getAutoPlay(mServiceManager)) {
            ControlsUtil.play(mServiceManager);
        }
    }

    @Override
    public final void showSpinner() {
        mLoadingSpinner.setVisibility(View.VISIBLE);
    }

    @Override
    public final void hideSpinner() {
        mLoadingSpinner.setVisibility(View.GONE);
    }

    private void hideChannelLogo() {
        mChannelLogo.setVisibility(View.GONE);
    }

    private void initSubviewVars() {
        //group buttons
        mGeneralControlsBtn = findViewById(R.id.btn_general_controls);
        mGeneralSearchBtn = findViewById(R.id.btn_general_search);
        mGeneralInfoBtn = findViewById(R.id.btn_general_info);

        mConversionBtn = findViewById(R.id.btn_conversion);

        mLoadingSpinner = findViewById(R.id.loading_spinner);

        mGeneralInfoText = findViewById(R.id.text_general_output);
        mAlertsText = findViewById(R.id.alert_display_layout);
        mAlertsBtnListenNow = findViewById(R.id.alert_btn_listen_now);

        mExtraTuneInfoText = findViewById(R.id.text_extra_tuneinfo);
        mRemainingTimeText = findViewById(R.id.remaining_time_textview);
        mAlertsBtnSwitchSource = findViewById(R.id.alert_btn_switch_source);
        mSignalStatusText = findViewById(R.id.text_signal_status);
        mAudioStatusText = findViewById(R.id.text_audio_status);
        mChannelLogo = findViewById(R.id.ch_logo);
        mAlbumArt = findViewById(R.id.album_art);
        mChannelBackground = findViewById(R.id.ch_background);

        mTuneEdit = findViewById(R.id.edit_channel_tune);
        mTuneEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                Log.i(TAG,"onTextChanged");
                //here is your code
                String num = mTuneEdit.getText().toString();
                if (num.isEmpty()) {
                    num = "0";
                }
                // getChannelByChannelNumber
                ControlsUtil.getChannelByChannelNumber(mServiceManager, Integer.parseInt(num));
                // getChannelBySid
                ControlsUtil.getChannelByChannelSid(mServiceManager, num);
                // getKeypadValidKeys
                ControlsUtil.getKeypadValidKeys(mServiceManager, num);
            }
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // TODO Auto-generated method stub
               Log.i(TAG, " beforeTextChanged");
            }
            @Override
            public void afterTextChanged(Editable s) {
                // TODO Auto-generated method stub
                Log.i(TAG, "afterTextChanged");
            }
        });
        mSearchEdit = findViewById(R.id.search_edit_text);

        mSportsAlertsBtn = findViewById(R.id.btn_sports_alerts);
        mMpfaBtn = findViewById(R.id.btn_mpfa);
        mToggleDriverBtn = findViewById(R.id.btn_toggledriver);
        mSendUserMetricsBtn = findViewById(R.id.btn_usermetrics);
        mRestartBtn = findViewById(R.id.btn_restart);
        mTogglesBtn = findViewById(R.id.btn_toggles);
        mLiveSportsBtn = findViewById(R.id.btn_liveSports);
        mTuneToEpisodeBtn = findViewById(R.id.btn_TuneToEpisode);
        mFavoritesBtn = findViewById(R.id.btn_Favorites);
        mPresetsBtn = findViewById(R.id.btn_presets);
        mProfilesBtn = findViewById(R.id.btn_profiles);
        mFirmwareUpdateBtn = findViewById(R.id.btn_Update);
        mAlertsBtn = findViewById(R.id.btn_Alerts);
        mArtistRadioBtn = findViewById(R.id.btn_artistradio);
        mStartBtn = findViewById(R.id.btn_start);
        mShutdownBtn = findViewById(R.id.btn_shutdown);
        mSettingsBtn = findViewById(R.id.btn_settings);
        mHibernateControlBtn = findViewById(R.id.btn_hibernate_control);
        generateGoldenPackageBtn = findViewById(R.id.btn_golden_package);
        mCleanSatCycleFiles = findViewById(R.id.btn_cleanSatCycleFiles);

        generateGoldenPackageBtn.setVisibility(View.GONE);
        generateGoldenPackageBtn.setEnabled(false);
        if(BuildConfig.GP_BUILDER_ENABLED) {
            generateGoldenPackageBtn.setVisibility(View.VISIBLE);
            generateGoldenPackageBtn.setEnabled(true);
        }

        mBtnClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (view.getId() == mMpfaBtn.getId()) {
                    String packageIndexStr = mTuneEdit.getText().toString();
                    int packageIndex;
                    try {
                        packageIndex = Integer.parseInt(packageIndexStr);
                    } catch (NumberFormatException exc) {
                        displayError(TAG, "factoryActivation package index not a number: " + packageIndexStr);
                        return;
                    }
                    factoryActivationPackageDialog(packageIndex);
                } else if (view.getId() == mGeneralControlsBtn.getId()) {
                    showTuningDialog();
                } else if (view.getId() == mGeneralSearchBtn.getId()) {
                    showSearchControlsDialog();
                } else if (view.getId() == mGeneralInfoBtn.getId()) {
                    showGeneralInfoOptionsDialog();
                } else if (view.getId() == mToggleDriverBtn.getId()) {
                    toggleDriver();
                } else if (view.getId() == mSendUserMetricsBtn.getId()) {
                    AnalyticsUtil.sendAllTags(MainActivity.this, mServiceManager);
                } else if(view.getId() == mAlertsBtnSwitchSource.getId()){
                    boolean isTuneToIp = (Boolean) mAlertsBtnSwitchSource.getTag();
                    if(!ControlsUtil.switchSource(mServiceManager, isTuneToIp).isSuccessful()) {
                        String source = isTuneToIp? "IP" : "SAT";
                        displayError(TAG, "Could not switch to " + source + ".");
                    }
                } else if (view.getId() == mAlertsBtnListenNow.getId()) {
                    welcomeMessageListenNowBtnClicked();
                } else if (view.getId() == mRestartBtn.getId()) {
                    ControlsUtil.restart(mServiceManager);
                } else if(view.getId() == mTogglesBtn.getId()) {
                    buildTogglesDialog();
                } else if(view.getId() == mLiveSportsBtn.getId()) {
                    displayGeneralInfo("Loading the LiveSportsEvent");
                    showSpinner();
                    SportsUtil.getLiveSportsEvent(mServiceManager, new EmmaBiConsumer<Boolean, VectorSportsEvent>() {
                        @Override
                        public void accept(Boolean success, VectorSportsEvent sportsEvents) {
                            MainActivity.this.onLiveSportEventListFinished(success.booleanValue(), sportsEvents);
                        }
                    });
                } else if (view.getId() == mTuneToEpisodeBtn.getId()) {
                    requestSuperCategories();
                } else if(view.getId() == mFavoritesBtn.getId()) {
                    buildFavoritesAlertDialog();
                } else if(view.getId() == mPresetsBtn.getId()) {
                    displayPresetBankDialog();
                } else if(view.getId() == mProfilesBtn.getId()) {
                    buildProfilesDialog();
                } else if (view.getId() == mFirmwareUpdateBtn.getId()) {
                    try {
                        showSpinner();
                        displayGeneralInfo("Updating Firmware");
                        ControlsUtil.updateFirmware(MainActivity.this, mServiceManager, MainActivity.this);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                } else if (view.getId() == mAlertsBtn.getId()) {
                    buildArtistAndSongAlertsDialog();
                } else if (view.getId() == mArtistRadioBtn.getId()) {
                    //artist radio dialog
                    showArtistRadioMenu();
                } else if(view.getId() == mStartBtn.getId()) {
                    start();
                } else if(view.getId() == mShutdownBtn.getId()) {
                    shutdown();
                } else if(view.getId() == mSettingsBtn.getId()) {
                    Intent intent = new Intent();
                    intent.setClassName(MainActivity.this, "com.siriusxm.emmademo.PreferencesActivity");
                    startActivity(intent);
                } else if (view.getId() == mSportsAlertsBtn.getId()) {
                    buildSportsTeamAlertsDialog();
                } else if (view.getId() == mConversionBtn.getId()) {
                    ConversionUtil conversionUtil = ConversionUtil.getInstance(mServiceManager, MainActivity.this, MainActivity.this);
                    conversionUtil.getFirstPage();
                }
                else if(view.getId() == generateGoldenPackageBtn.getId()) {
                    if(!BuildConfig.GP_BUILDER_ENABLED) {
                        return;
                    }

                    showSpinner();
                    displayGeneralInfo("Generating golden package");

                    new Thread() {
                        @Override
                        public void run() {
                            try {
                                if(GPBuilder.INSTANCE.generateGP(MainActivity.this).get()) {
                                    runOnUiThread(() -> displayGeneralInfo("Golden Package generation successful!"));
                                }
                                else {
                                    runOnUiThread(() -> displayError("GoldenPackage", "Golden Package generation failed!"));
                                }
                            } catch (Exception e) {
                                runOnUiThread(() -> displayError("GoldenPackage", "Golden Package generation failed!"));
                            }
                        }
                    }.start();
                    hideSpinner();
                }
                else if(view.getId() == mHibernateControlBtn.getId()) {
                    if(mServiceManager != null) {

                        mHibernateControlBtn.setActivated(!mHibernateControlBtn.isActivated());

                        if(mHibernateControlBtn.isActivated()) {
                            mServiceManager.sleep();
                            mHibernateControlBtn.setText("Wakeup");
                        }
                        else {
                            mServiceManager.wakeup();
                            mHibernateControlBtn.setText("Hibernate");
                        }
                    }
                }
                else if (view.getId() == mCleanSatCycleFiles.getId()){
                    cleanSatCycleFiles();
                }
            }
        };

        mSearchEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String sString = s.toString();
                Log.d(TAG, "Search text changed to '" + sString + "', length=" + sString.length());

                // Don't attempt search suggestions with fewer than 3 characters.
                if (sString.length() < 3) {
                    return;
                }

                // (We access mSearchSuggestionsSourceFencingToken while on the UI thread.)
                final long fencingToken = ++mSearchSuggestionsSourceFencingToken;
                displayGeneralInfo("Pending suggestion query for text '" + sString + "'");
                SearchUtil.getSearchSuggestions(mServiceManager, sString, new EmmaBiConsumer<Boolean, VectorSearchSuggestion>() {
                    @Override
                    public void accept(Boolean success, VectorSearchSuggestion searchSuggestions) {
                        MainActivity.this.onSearchSuggestionsFinished(success.booleanValue(), fencingToken, searchSuggestions);
                    }
                });
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        mAutocompleteSearchStringList = new String[]{"No suggestions"};
        mAutocompleteSearchArrayAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, mAutocompleteSearchStringList);
        mSearchEdit.setAdapter(mAutocompleteSearchArrayAdapter);
    }

    private void displayNextSmartTuneInputs() {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        String currentTuneEntry = mTuneEdit.getText().toString();
        StringType channel = new StringType(currentTuneEntry);
        VectorUInt validSmartTuneInputs = new VectorUInt();
        if (userDataService != null && userDataService.getKeypadValidKeys(channel, validSmartTuneInputs).isSuccessful()) {
            //print the channels
            StringBuilder msg = new StringBuilder();
            msg.append("Direct Tuner valid keys able to be pressed for: ");
            msg.append(currentTuneEntry);
            msg.append("\n");
            for (int i = 0; i < validSmartTuneInputs.size(); i++) {
                msg.append(validSmartTuneInputs.at(i).get());
                msg.append("\n");
            }
            displaySuccess(msg.toString());
        } else {
            displayError(TAG, "Failed to get keypad valid keys");
        }
    }

    private void listenToPreStartButtons() {
        mSettingsBtn.setOnClickListener(mBtnClickListener);
        mStartBtn.setOnClickListener(mBtnClickListener);
    }

    // Applies the function to "most" of the buttons.  Every button except for
    // mSettingsBtn and mStartBtn.
    private void applyToMostButtons(EmmaConsumer<Button> fn) {
        fn.accept(mGeneralControlsBtn);
        fn.accept(mGeneralSearchBtn);
        fn.accept(mGeneralInfoBtn);

        fn.accept(mConversionBtn);

        fn.accept(mMpfaBtn);
        fn.accept(mAlertsBtnListenNow);
        fn.accept(mAlertsBtnSwitchSource);
        fn.accept(mMpfaBtn);
        fn.accept(mToggleDriverBtn);
        fn.accept(mSendUserMetricsBtn);
        fn.accept(mRestartBtn);
        fn.accept(mTogglesBtn);
        fn.accept(mLiveSportsBtn);
        fn.accept(mTuneToEpisodeBtn);
        fn.accept(mFavoritesBtn);
        fn.accept(mPresetsBtn);
        fn.accept(mProfilesBtn);
        fn.accept(mFirmwareUpdateBtn);
        fn.accept(mAlertsBtn);
        fn.accept(mShutdownBtn);
        fn.accept(mSportsAlertsBtn);
        fn.accept(mGeneralControlsBtn);
        fn.accept(mGeneralSearchBtn);
        fn.accept(mArtistRadioBtn);
        fn.accept(mHibernateControlBtn);
        fn.accept(mCleanSatCycleFiles);

        if(BuildConfig.GP_BUILDER_ENABLED) {
            fn.accept(generateGoldenPackageBtn);
        }
    }

    private void grayMostButtons() {
        applyToMostButtons(new EmmaConsumer<Button>() {
            @Override
            public void accept(Button button) {
                button.setTextColor(Color.GRAY);
            }
        });
    }

    private void listenToButtons() {
        applyToMostButtons(new EmmaConsumer<Button>() {
            @Override
            public void accept(Button button) {
                button.setOnClickListener(mBtnClickListener);
                button.setTextColor(Color.BLACK);
            }
        });
    }

    private void showTuningDialog() {
        final String[] items = new String[] {
                "Tune",
                "Previous Channel",
                "Next Channel",
                "Play",
                "Pause",
                "Playhead Prev",
                "Playhead Next",
                "Go Live",
                "Valid Tunes"};
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setTitle("Tuning Options")
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int item) {
                        if (item == 0) {
                            updateAutoPlay();
                            String chanNum = mTuneEdit.getText().toString();
                            int num = 2;
                            try {
                                num = Integer.parseInt(chanNum);
                            }
                            catch (NumberFormatException ignore) {}
                            ControlsUtil.tuneToChannel(mServiceManager, num);
                        } else if (item == 1) {
                            updateAutoPlay();
                            ControlsUtil.tuneToPreviousChannel(mServiceManager);
                        } else if (item == 2) {
                            updateAutoPlay();
                            ControlsUtil.tuneToNextChannel(mServiceManager);
                        } else if (item == 3) {
                            updateAutoPlay();
                            ControlsUtil.play(mServiceManager);
                        } else if (item == 4) {
                            updateAutoPlay(false);
                            ControlsUtil.pause(mServiceManager);
                        } else if (item == 5) {
                            //Checking number of skips is not valid for SAT channels
                            if (mIsBackwardSkipAllowed) {
                                ControlsUtil.previous(mServiceManager);
                            } else {
                                Toast.makeText(getApplicationContext(), "BackwardSkip not allowed/not available", Toast.LENGTH_SHORT).show();
                            }
                        } else if (item == 6) {
                            //Checking number of skips is not valid for SAT channels
                            if (mIsForwardSkipAllowed) {
                                ControlsUtil.next(mServiceManager);
                            } else {
                                Toast.makeText(getApplicationContext(), "ForwardSkip not allowed/not available", Toast.LENGTH_SHORT).show();
                            }
                        } else if (item == 7) {
                            ControlsUtil.goLive(mServiceManager);
                        } else if (item == 8) {
                            displayNextSmartTuneInputs();
                        } else {
                            displayError(TAG, "Clicked unrecognized item!?");
                        }
                    }
                });

        builder.show();
    }

    private void showSearchControlsDialog() {
        final String[] items = new String[] {
                "Search",
                "Voice Search",
                "Transcripted Search"};
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setTitle("Search Options")
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int item) {
                        if (item == 0) {
                            String searchParam = mSearchEdit.getText().toString();
                            requestSearch(searchParam);
                        } else if (item == 1) {
                            // If we don't have all permissions, prevent this from doing anything (one of the permissions is mic)
                            if(checkPermissions()) {
                                SearchUtil.attemptVoiceSearch(mServiceManager, MainActivity.this);
                            }
                            else {
                                Toast.makeText(MainActivity.this, "Permissions not approved, requesting again", Toast.LENGTH_SHORT).show();
                                checkAndRequestPermissions();
                            }

                        }  else if (item == 2) {
                            transcriptedSearch();
                        } else {
                            displayError(TAG, "Clicked unrecognized item!?");
                        }
                    }
                });

        builder.show();
    }

    private void showGeneralInfoOptionsDialog() {
        final String[] items = new String[] {
                "Channel List",
                "... by Categories",
                "Channel List by Mature Filter",
                "Phonetics",
                "Listen History",
                "Sat-Subscription Status",
                "Recommendations",
                "Related",
                "Print Inbox Messages",
                "Visual Channel List"};
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setTitle("Print General Info")
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int item) {
                        if (item == 0) {
                            ControlsUtil.channelList(mServiceManager,  MainActivity.this);
                        } else if (item == 1) {
                            ControlsUtil.channelListByCategories(mServiceManager, MainActivity.this);
                        } else if (item == 2) {
                            ControlsUtil.channelListByMatureFilter(mServiceManager, MainActivity.this);
                        } else if (item == 3) {
                            getPhonetics();
                        } else if (item == 4) {
                            showListeningHistoryMenu();
                        }  else if (item == 5) {
                            String status = ControlsUtil.getSatSubscriptionStatus(mServiceManager);
                            hideSpinner();
                            hideChannelLogo();
                            displayGeneralInfo(status);
                        } else if (item == 6) {
                            RecommendationsUtil.getInstance(mServiceManager, MainActivity.this, MainActivity.this).getRecommendationsForYou();
                        }  else if (item == 7) {
                            RelatedUtil.getInstance(mServiceManager, MainActivity.this, MainActivity.this).getRelatedContents();
                        }
                        else if(item == 8) {
                            displayGeneralInfo("Inbox messages: {\n" + ControlsUtil.inboxMessgesToPrint() + "}\n");
                        }
                        else if(item == 9) {
                            Intent intent = new Intent(MainActivity.this, ChannelListActivity.class);
                            startActivity(intent);
                        }
                        else {
                            displayError(TAG, "Clicked unrecognized item!?");
                        }
                    }
                });

        builder.show();
    }

    private void loadEmma() {
        PalInitialization.AppSettings appSettings = new PalInitialization.AppSettings();

        SharedPreferences sharedPref = PreferenceManager.getDefaultSharedPreferences(this);
        boolean shouldLoginUsingDeviceId = sharedPref.getBoolean("gUseDeviceIdSetting", false);
        String deviceId = sharedPref.getString("gDeviceIdSetting", "");
        String clientDeviceId = sharedPref.getString("gClientDeviceIdSetting", "");
        String effectiveClientDeviceId = clientDeviceId.isEmpty() ? deviceId : clientDeviceId;
        String apiServer = sharedPref.getString("gApiServerSetting", "");

        boolean boolAppRegion = sharedPref.getBoolean("gAppRegion", true);
        String appRegion;
        if (boolAppRegion) {
            appRegion = "US";
        } else {
            appRegion = "CA";
        }
        boolean disableIpTuningWhenSatUnavailable = sharedPref.getBoolean("gDisableIPTuning", true);
        boolean onDemandContinuousPlay = sharedPref.getBoolean("gOnDemandContinuousPlaySetting", appSettings.onDemandContinuousPlay);
        int transmissionMode = Integer.parseInt(sharedPref.getString("gTransmissionModeSetting", "2"));
        String enabledDataServices = sharedPref.getString("gSxeDlEnabledDataServices", "");
        String satServiceLogConfigString = sharedPref.getString("gSxeDlLogConfig", "");
        String sxeDlServer = getSxeDlServerUrlSetting(sharedPref);
        final boolean useAntennaStatusPAL = sharedPref.getBoolean("gAntennaStatusPal", false);

        int uartBaudrate = Integer.parseInt(sharedPref.getString("gUartBaudrate", "2"));

        String sSmartFavoritesSource = sharedPref.getString("gSmartFavoritesSource", "0");
        SmartFavoritesSource smartFavoritesSource = SmartFavoritesSource.swigToEnum(Integer.parseInt(sSmartFavoritesSource));

        Log.d(TAG, "Settings.gUseDeviceIdSetting: " + shouldLoginUsingDeviceId);
        Log.d(TAG, "Settings.gDeviceIdSetting: " + deviceId);
        Log.d(TAG, "Settings.gClientDeviceIdSetting: " + clientDeviceId + " (effectively): " + effectiveClientDeviceId);
        Log.d(TAG, "Settings.gApiServerSetting: " + apiServer);
        Log.d(TAG, "Settings.gOnDemandContinuousPlaySetting: " + onDemandContinuousPlay);
        Log.d(TAG, "Settings.gTransmissionModeSetting: " + transmissionMode);
        Log.d(TAG, "Settings.gSxeDlEnabledDataServices: " + enabledDataServices);
        Log.d(TAG, "Settings.gUseAntennaStatusPal: " + useAntennaStatusPAL);
        Log.d(TAG, "Settings.gSxeDlLogConfig: " + satServiceLogConfigString);
        Log.d(TAG, "Settings.gDisableIpTuning: " + disableIpTuningWhenSatUnavailable);
        Log.d(TAG, "Settings.gUartBaudrate: " + uartBaudrate);
        Log.d(TAG, "Settings.gSmartFavoritesSource: " + smartFavoritesSource.toString());

        appSettings.shouldLoginUsingDeviceId = shouldLoginUsingDeviceId;
        appSettings.deviceId = deviceId;
        appSettings.clientDeviceId = effectiveClientDeviceId;
        appSettings.apiServer = apiServer;
        appSettings.onDemandContinuousPlay = onDemandContinuousPlay;
        appSettings.transmissionMode = transmissionMode;
        appSettings.sxeDlServer = sxeDlServer;
        appSettings.appRegion = appRegion;
        appSettings.satServiceLogConfigs = DataServicesLoggingPreference.valueToConfigs(satServiceLogConfigString);
        appSettings.antennaState = 0;
        appSettings.useAntennaStatusPal = useAntennaStatusPAL;
        appSettings.disableIpTuningWhenSatUnavailable = disableIpTuningWhenSatUnavailable;
        appSettings.uartBaudrate = uartBaudrate;
        appSettings.smartFavoritesSource = smartFavoritesSource;

        String[] splitServices = TextUtils.split(enabledDataServices, ",");
        List<IClientInfo.DataService> dataServices = new ArrayList<>();
        for(String service : splitServices) {
            dataServices.add(IClientInfo.DataService.valueOf(service.toUpperCase()));
        }

        for(IClientInfo.DataService dataService : IClientInfo.DEFAULT_DATA_SERVICES) {
            if(!dataServices.contains(dataService)) {
                dataServices.add(dataService);
            }
        }

        appSettings.enabledDataServices = dataServices.toArray(new IClientInfo.DataService[dataServices.size()]);

        // Initialize EMMA
        showSpinner();
        PalInitialization.INSTANCE.initialize(appSettings, MainActivity.this, mVehicleInfoImpl, new PalInitialization.PalInitializationCallback() {
            @Override
            public void loadSuccessful() {
                EmmaInitialization.INSTANCE.initialize(
                        serviceManager -> {
                            // Build our controllers (manager)
                            Log.d(TAG, "initEmma: Initializing serviceManager");
                            mServiceManager = serviceManager;

                            ServiceUtil.listServices(mServiceManager);

                            // Add our listeners
                            mMainListener = new IServiceManagerListener() {

                                private final String TAG = "MainListener";

                                @Override
                                public void onServiceManagerStateUpdate(ServiceManagerState svcMgrState) {
                                    Log.d(TAG, "onServiceManagerStateUpdate: " + svcMgrState.toString());
                                    appendInfo("MainListener onServiceStateUpdate: " + svcMgrState.toString());
                                }

                                @Override
                                public void onServiceStateUpdate(ServiceId serviceId, ServiceState state) {
                                    Log.d(TAG, "onServiceStateUpdate: serviceId: " + serviceId + "serviceState:" + state.toString());
                                }

                                @Override
                                public void onFaultEvent(ServiceId serviceId, FaultEventInfo faultEvent) {
                                    Log.d(TAG, "onFaultEventType: " + faultEvent.type().get());
                                    if (faultEvent.type().get() == FaultEventInfo.EventInfo.UserCredentialsRequired) {
                                        requestAuthData();
                                    }
                                    else if (faultEvent.type().get() == FaultEventInfo.EventInfo.API) {
                                        FaultEventAPI faultEventAPI = new FaultEventAPI();
                                        if (faultEvent.getFaultEventAPI(faultEventAPI) == Status.OK) {
                                            FaultEventTypes.API.Failure fcode = faultEventAPI.failure().get();
                                            Log.d(TAG, "onFaultEventAPI: " + fcode.toString());
                                            if(fcode == FaultEventTypes.API.Failure.LocationRestrictedContent) {
                                                NeriticLink neriticLink = faultEventAPI.neriticLink();
                                                showGeoFaultModal(FAULT_CODE_LOCATION_RESTRICTED, neriticLink);
                                            } else if (fcode == FaultEventTypes.API.Failure.CantDetermineLocation) {
                                                NeriticLink neriticLink = faultEventAPI.neriticLink();
                                                showGeoFaultModal(FAULT_CODE_CANT_DETERMINE_LOCATION, neriticLink);
                                            }
                                        }
                                    }
                                    else if (faultEvent.type().get() == FaultEventInfo.EventInfo.ResumeFailed) {
                                        FaultEventResumeFailed faultEventResumeFailed = new FaultEventResumeFailed();
                                        if (faultEvent.getFaultEventResumeFailed(faultEventResumeFailed) == Status.OK) {
                                            FaultEventTypes.Resume.Failure fcode = faultEventResumeFailed.code().get();
                                            Log.d(TAG, "onFaultResumeFailedAPI: " + fcode.toString());
                                            if(fcode == FaultEventTypes.Resume.Failure.LocationRestrictedContent) {
                                                NeriticLink neriticLink = faultEventResumeFailed.neriticLink();
                                                showGeoFaultModal(FAULT_CODE_LOCATION_RESTRICTED, neriticLink);
                                            } else if (fcode == FaultEventTypes.Resume.Failure.CantDetermineLocation) {
                                                NeriticLink neriticLink = faultEventResumeFailed.neriticLink();
                                                showGeoFaultModal(FAULT_CODE_CANT_DETERMINE_LOCATION, neriticLink);
                                            }
                                        }
                                    } else if (faultEvent.type().get() == FaultEventInfo.EventInfo.Baseline) {
                                        Log.d(TAG,"FaultEventBaseline fault received");
                                        FaultEventBaseline faultEventBaseline = new FaultEventBaseline();
                                        if (faultEvent.getFaultEventBaseline(faultEventBaseline) == Status.OK) {
                                            FaultEventTypes.Baseline.Failure fcode = faultEventBaseline.failure().get();
                                            Log.d(TAG, "onFaultEventBaseline failureCode: " + fcode.toString());
                                            if (fcode == FaultEventTypes.Baseline.Failure.Start) {
                                                Log.d(TAG, "BaselineRestoreStart");
                                            } else if (fcode == FaultEventTypes.Baseline.Failure.Complete) {
                                                Log.d(TAG, "BaselineRestoreComplete");
                                            } else if (fcode == FaultEventTypes.Baseline.Failure.Error) {
                                                Log.d(TAG, "BaselineRestoreError");
                                            } else {
                                                Log.d(TAG, "BaselineRestoreUnknow");
                                            }
                                        }
                                    }
                                }
                            };

                            mServiceManager.addServiceManagerListener(mMainListener);
                            ServiceUtil.setupServices(mServiceManager);
                            addUserDataServiceListener();
                            addAudioPlayerServiceListener();
                            addSatSystemServiceListener();
                            addSmcuListener();
                            addVoiceSearchServiceListener();
                            addSportsServiceListener();

                            ServiceUtil.listActiveServices();
                        }, new EmmaInitialization.EmmaInitializationCallback() {

                            @Override
                            public void loadSuccessful(ServiceManager serviceManager) {
                                new Thread() {
                                    @Override
                                    public void run() {
                                        mProfilesUtil = new ProfilesUtil(mServiceManager, MainActivity.this);
                                        MainActivity.this.runOnUiThread(() -> {
                                            hideSpinner();
                                            listenToButtons();
                                            mStartBtn.setTextColor(Color.GRAY);
                                        });
                                    }
                                }.start();
                            }

                            @Override
                            public void loadFailed() {
                                MainActivity.this.runOnUiThread(() -> {
                                    hideSpinner();
                                    displayError("EMMA Initialization", "Failed to initialize EMMA");
                                    grayMostButtons();
                                });
                            }
                        }
                );
            }

            @Override
            public void loadFailed() {
                MainActivity.this.runOnUiThread(() -> {
                    hideSpinner();
                    displayError("PAL Initialization", "Failed to initialize PAL");
                    grayMostButtons();
                });
            }
        });
    }

    private void showGeoFaultModal(int faultCode, NeriticLink neriticLink) {
        ApiNeriticLink apiNeriticLink = new ApiNeriticLink();
        if ((neriticLink != null) && (!neriticLink.isNull())) {
            // get the apiNeriticLink
            neriticLink.getApiNeriticLink(apiNeriticLink);
        }

        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                String title = new String();
                String message = new String();
                if (faultCode ==  FAULT_CODE_LOCATION_RESTRICTED) {
                    title = getString(R.string.geo_location_restricted_title);
                    message = getString(R.string.geo_location_restricted_message);
                } else if (faultCode == FAULT_CODE_CANT_DETERMINE_LOCATION) {
                    title = getString(R.string.cant_determine_location_title);
                    message = getString(R.string.cant_determine_location_message);
                }
                AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                builder.setCancelable(false);
                builder.setTitle(title)
                        .setMessage(message)
                        .setPositiveButton(getString(R.string.ok_btn), new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                Log.d(TAG,"Tuning to the playabaleItem available in neriticLink");
                                if ((apiNeriticLink != null) && (!apiNeriticLink.isNull())) {
                                    Log.d(TAG,"Type: " + apiNeriticLink.getItemType().get() +
                                              ",ChannelId: " + apiNeriticLink.getChannelId() +
                                              ",LiveEventGuid: " + apiNeriticLink.getLiveEventGuid());
                                    ControlsUtil.tune(mServiceManager, apiNeriticLink);
                                } else {
                                    Log.e(TAG,"ApiNeriticLink is null/invalid, so it should tune to previewChannel");
                                }
                                dialog.dismiss();
                            }
                        });
                builder.show();
            }
        });
    }

    private void start() {
        Log.i(TAG, "Start button pressed.");

        SharedPreferences sharedPref = PreferenceManager.getDefaultSharedPreferences(this);

        // create log in external memory
        if(getExternalMemoryLogSetting(sharedPref)) {
            createExternalMemoryLog();
        }

        String devicePath = sharedPref.getString("gSxeDlDevicePathSetting", "");
        boolean isTuneStartEnabled = sharedPref.getBoolean("gTuneStartSetting", false);
        String sxeDlServer = getSxeDlServerUrlSetting(sharedPref);
        Log.d(TAG, "Settings.gSxeDlDevicePathSetting: " + devicePath);
        Log.d(TAG, "Settings.gTuneStartSetting: " + isTuneStartEnabled);
        Log.d(TAG, "Settings.gSxeDlServerUrlSetting: " + sxeDlServer);

        {
            SatelliteServicesUtil.Settings sxedlSettings = new SatelliteServicesUtil.Settings();
            if (!devicePath.isEmpty()) {
                sxedlSettings.dlDevPath = devicePath;
            }

            sxedlSettings.dlServer = sxeDlServer.isEmpty() ? ClientInfoImpl.DEFAULT_SXE_DL_SERVER : sxeDlServer;

            //start SXeDL service before starting EMMA
            SatelliteServicesUtil.startSxeDl(this, sxedlSettings);
        }

        loadEmma();
    }

    private void shutdown() {
        //close the keyboard if open
        View view = this.getCurrentFocus();
        if (view != null) {
            InputMethodManager inputManager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            inputManager.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }

        //gray out buttons
        grayMostButtons();
        mSettingsBtn.setTextColor(Color.GRAY);

        //disable user interaction
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        showSpinner();

        // Emma shutdown
        final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService != null) {
            audioPlayerService.stopPlay();
        }

        mUserDataListener.unregisterListener();
        mAudioPlayerListener.unregisterListener();
        mSatSystemListener.unregisterListener();
        mSmcuListener.unregisterListener();
        mVoiceSearchListener.unregisterListener();
        mSportsServiceListener.unregisterListener();
        ServiceUtil.teardownServices();

        final Future<Boolean> future = EmmaInitialization.INSTANCE.uninitialize();

        // Simple way to synchronize the app shutting when our shutdown finishes
        Thread shutdownWaitThread = new Thread() {
            @Override
            public void run() {
                try {
                    while(!future.get()) {}
                } catch (Exception e) {
                    e.printStackTrace();
                }

                // Uninitialize PAL after emma shutdown
                PalInitialization.INSTANCE.uninitialize(MainActivity.this);

                runOnUiThread(() -> {
                    Log.d(TAG, "All Services are Stopped going to stopSXeDL");
                    boolean sxedlStopped = SatelliteServicesUtil.stopSxeDl(MainActivity.this);
                    Log.d(TAG, "SXeDL Stopped" + sxedlStopped);
                    finish();
                });
            }
        };

        shutdownWaitThread.start();
    }

    boolean useChallengeValidation() {
        SharedPreferences sharedPref = PreferenceManager.getDefaultSharedPreferences(this);
        boolean shouldLoginUsingDeviceId = sharedPref.getBoolean("gUseDeviceIdSetting", false);
        String deviceId = sharedPref.getString("gDeviceIdSetting", "");
        if (shouldLoginUsingDeviceId && !deviceId.isEmpty()) {
            // a DeviceId string has been configured, indicating simulated device id auth mode (challenge validation not required).
            return false;
        } else {
            // a DeviceId string has Not been configured, indicating real device id auth mode (challenge validation is required).
            return true;
        }
    }

    void addUserDataServiceListener() {
        boolean isChallengeValidationRequired = useChallengeValidation();
        mUserDataListener = new UserDataServiceListener(mServiceManager, isChallengeValidationRequired, this, this);
        mUserDataListener.registerListener();
    }

    void addAudioPlayerServiceListener() {
        mAudioPlayerListener = new AudioPlayerServiceListener(mServiceManager, this);
        mAudioPlayerListener.registerListener();
    }

    void addSatSystemServiceListener() {
        mSatSystemListener = new SatSystemListener(mServiceManager, this);
        mSatSystemListener.registerListener();
    }

    void addSmcuListener() {
        mSmcuListener = new SMCUListener(mServiceManager, this);
        mSmcuListener.registerListener();
    }

    void addVoiceSearchServiceListener() {
        mVoiceSearchListener = new VoiceSearchListener(mServiceManager, this);
        mVoiceSearchListener.registerListener();
    }

    void addSportsServiceListener() {
        mSportsServiceListener = new SportsServiceListener(mServiceManager, this);
        mSportsServiceListener.registerListener();
    }

    @Override
    public void updateChannelLogo(final long fencingToken, final boolean hasImage, final Bitmap channelLogo) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                hideSpinner();
                if (fencingToken <= mChannelLogoFencingToken) {
                    return;
                }
                mChannelLogoFencingToken = fencingToken;
                mChannelLogo.setVisibility(View.VISIBLE);
                if (hasImage) {
                    mChannelLogo.setImageBitmap(channelLogo);
                } else {
                    mChannelLogo.setImageDrawable(null);
                }
            }
        });
    }

    @Override
    public void updateBackgroundImage(final long fencingToken, final boolean hasImage, final Bitmap backgroundImage) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (fencingToken <= mChannelBackgroundFencingToken) {
                    return;
                }
                mChannelBackgroundFencingToken = fencingToken;
                mChannelBackground.setVisibility(View.VISIBLE);
                if (hasImage) {
                    mChannelBackground.setImageBitmap(backgroundImage);
                } else {
                    mChannelBackground.setImageDrawable(null);
                }
            }
        });
    }

    @Override
    public void updateAlbumArt(final long fencingToken, final boolean hasImage, final Bitmap image) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (fencingToken <= mAlbumArtFencingToken) {
                    return;
                }
                mAlbumArtFencingToken = fencingToken;
                mAlbumArt.setVisibility(View.VISIBLE);
                if (hasImage) {
                    mAlbumArt.setImageBitmap(image);
                } else {
                    mAlbumArt.setImageResource(R.drawable.default_album_art);
                }
            }
        });
    }

    @Override
    public void updateTuneInfo(final long fencingToken, final String text, final String extraText, Long endTime) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (fencingToken <= mTuneInfoTextFencingToken) {
                    return;
                }
                mTuneInfoTextFencingToken = fencingToken;
                mExtraTuneInfoText.setText(text.trim());
                mExtraTuneInfoText.append("\n");
                mExtraTuneInfoText.append(extraText.trim());
                toggleRemainingTimeInfo(endTime);
            }
        });
    }
    void toggleRemainingTimeInfo(Long endTime){
        if (endTime == null){
            mRemainingTimeText.setText("");
            mRemainingTimeText.setVisibility(View.GONE);

            if (mRemainingTimeUpdateTimer != null) {
                mRemainingTimeUpdateTimer.cancel();
                mRemainingTimeUpdateTimer = null;
            }
        } else {
            if (mRemainingTimeUpdateTimer != null) {
                mRemainingTimeUpdateTimer.cancel();
                mRemainingTimeUpdateTimer = null;
            }

            mRemainingTimeText.setVisibility(View.VISIBLE);
            mRemainingTimeUpdateTimer = new Timer();
            mRemainingTimeUpdateTimer.schedule(new TimerTask() {
                @Override
                public void run() {
                    updateRemaingTime(endTime);
                }
            }, 0, 500);
        }
    }

    void updateRemaingTime(Long endTime){
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Milliseconds currentPos = ControlsUtil.getAudioTime();

                if (currentPos != null) {
                    long remainingTime = endTime - currentPos.get();
                    mRemainingTimeText.setText("Remaining Time: " + remainingTime + " msecs");
                } else {
                    mRemainingTimeText.setText("Remaining Time:");
                }
            }
        });
    }

    @Override
    public void updateChannelNumber(final long chNumber) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                ControlsUtil.setChannelNumber(chNumber);
            }
        });
    }

	@Override
    public void updateSkipLimits(boolean isBackwardSkipAllowed, int backSkipLimit, boolean isForwardSkipAllowed, int forwardSkipLimit) {
         runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mIsBackwardSkipAllowed = isBackwardSkipAllowed;
                mIsForwardSkipAllowed = isForwardSkipAllowed;
                mBackwardSkipLimit = backSkipLimit;
                mForwardSkipLimit = forwardSkipLimit;
            }
        });
    }

    @Override
    public void showSwitchSource(boolean isSwitchToIp) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                String switchTarget = isSwitchToIp ? "Internet" : "Satellite";
                String label = String.format("Switch to %1$s", switchTarget);
                mAlertsBtnSwitchSource.setText(label);
                mAlertsBtnSwitchSource.setTag(isSwitchToIp);
                mAlertsBtnSwitchSource.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public void hideSwitchSource() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mAlertsBtnSwitchSource.setVisibility(View.GONE);
            }
        });

    }

    @Override
    public void updateSignalStatus(String status) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mSignalStatusText.setText(status);
            }
        });
    }

    @Override
    public void updateAudioStatus(String status) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mAudioStatusText.setText(status);
            }
        });
    }

    @Override
    public void requestProcessSearchResults(boolean status, String searchTerm, VectorSearchResults results) {
        onSearchFinished(status, searchTerm, results);
    }

    public void toggleRestartButton(final boolean enabled) {
        Log.d(TAG, "toggleRestartButton, visible = " + enabled);
        runOnUiThread(new Runnable() {
            @Override
            public void run() {

                if (enabled) {
                    mRestartBtn.setEnabled(true);
                    mRestartBtn.setTextColor(Color.BLACK);
                } else {
                    mRestartBtn.setEnabled(false);
                    mRestartBtn.setTextColor(Color.GRAY);
                }
            }
        });
    }

    @Override
    public void requestAuthData() {
        SharedPreferences sharedPref = PreferenceManager.getDefaultSharedPreferences(this);
        boolean shouldLoginUsingDeviceId = sharedPref.getBoolean("gUseDeviceIdSetting", false);
        if(shouldLoginUsingDeviceId) {
            Log.d(TAG, "Skipping requestAuthData() - a request for Username/password authentication, but configuration is for DeviceId based auth");
            return;
        }
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if(mAuthDialog != null) {
                    mAuthDialog.cancel();
                    mAuthDialog = null;
                }

                AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                LayoutInflater inflater = getLayoutInflater();
                builder
                        .setView(inflater.inflate(R.layout.dialog_auth, null))
                        .setPositiveButton("Sign In", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                if(mAuthDialog != null) {
                                    EditText usernameEdit = mAuthDialog.findViewById(R.id.username_edit);
                                    EditText passEdit = mAuthDialog.findViewById(R.id.pass_edit);
                                    AuthUtil.authenticate(mServiceManager, new AuthData(usernameEdit.getText().toString(), passEdit.getText().toString()));
                                    mAuthDialog.dismiss();
                                    mAuthDialog = null;
                                }
                            }
                        })
                        .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                if(mAuthDialog != null) {
                                    mAuthDialog.cancel();
                                    mAuthDialog = null;
                                }
                            }
                        });
                mAuthDialog = builder.create();
                mAuthDialog.show();
            }
        });
    }

    void updateShowsData(final VectorShow shows) {
        Log.d(TAG, "updateShowsdata gets called");
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (!shows.empty()) {
                    final StringBuilder showsStr = new StringBuilder();
                    String[] showsList = new String[(int) shows.size()];
                    Category category = new Category();
                    shows.at(0).getCategory(category);
                    showsStr.append("Shows under the SubCategory ").append(category.name()).append(" are as Follows ").append("\n");
                    for (int i = 0; i < shows.size(); i++) {
                        Show show = shows.at(i);
                        String mediumTitle = show.mediumTitle();
                        showsStr.append(mediumTitle).append("\n");
                        showsList[i] = mediumTitle;
                    }
                    displayGeneralInfo(showsStr.toString());
                    buildShowsAlertDialog(shows, showsList);
                } else {
                    displayGeneralInfo("Empty Shows List");
                }
            }
        });
    }

    public void updateEpisodesData(final VectorEpisode episodes) {
        Log.d(TAG, "updateEpisodesData gets called");

        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (!episodes.empty()) {
                    final StringBuilder episodeStr = new StringBuilder();
                    String[] episodesList = new String[(int) episodes.size()];
                    Show show = new Show();
                    episodes.at(0).getShow(show);
                    episodeStr.append("Episodes under the shows ").append(show.mediumTitle()).append(" are as Follows ").append("\n");

                    for (int i = 0; i < episodes.size(); i++) {
                        Episode episode = episodes.at(i);
                        episodeStr.append(episode.mediumTitle()).append("\n");
                        episodesList[i] = new StringBuilder()
                            .append(episode.mediumTitle()).append("  (").append(episode.duration().get()).append(" secs)")
                            .toString() ;
                    }

                    displayGeneralInfo(episodeStr.toString());
                    tuneToEpisode(episodes, episodesList);
                } else {
                    Toast.makeText(getApplicationContext(), "Empty Episodes List", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    public void onLiveSportEventListFinished(final boolean status,
                                             final VectorSportsEvent sportsEventList) {
        Log.d(TAG, "onLiveSportEventFinished with status: " + status);

        if (!status) {
            displayError(TAG, "Failed to retrieve the live sports event list");
            return;
        }

        if (sportsEventList.isNull()) {
            displayGeneralInfo("Empty Live Sports Event List");
            return;
        }

        final StringBuilder msg = new StringBuilder();

        final String[] titles = new String[(int) sportsEventList.size()];
        msg.append("Live Sports Event Names are as Follows ").append("\n");
        for (int i = 0; i < sportsEventList.size(); i++) {
            SportsEvent event = sportsEventList.at(i);
            msg.append(event.title()).append("\n");
            titles[i] = event.title();
        }

        Log.d(TAG, msg.toString());

        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                hideSpinner();
                displayGeneralInfo(msg.toString());
                buildLiveSportsEventAlertDialog(sportsEventList, titles);
            }
        });
    }

    public void onSearchFinished(final boolean status, final String searchTerm, final VectorSearchResults searchResults) {
        Log.d(TAG, "onSearchFinished with status: " + status);

        if (!status) {
            displayError(TAG, "Failed to search for " + searchTerm);
            return;
        }

        if (searchResults.size() == 0) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    hideSpinner();
                    displaySuccess("No results found " + searchTerm);
                }
            });
            return;
        }

        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            displayError(TAG, "UserDataService is null when onSearchFinished was called");
            return;
        }

        final StringBuilder msg = new StringBuilder();
        final SearchUtil.Results results = SearchUtil.processSearchResults(searchResults, userDataService);
        msg.append("Search Results are as Follows for \'").append(searchTerm).append("\'\n");
        for (String msgItem : results.msgs) {
            msg.append(msgItem);
        }

        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                hideSpinner();
                displayGeneralInfo(results.msgs.length + " results found\n" + msg.toString());
                showSearchResultMenu(results);
            }
        });
    }

    public void showSearchResultMenu(final SearchUtil.Results results) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Search Results");
        builder.setItems(results.msgs, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                SearchAsset asset = results.assetOrNulls[i];
                if (asset == null) {
                    displayGeneralInfo("Invalid selection.");
                    return;
                }
                SearchUtil.tuneTo(mServiceManager, asset, results.types[i], MainActivity.this, MainActivity.this);
            }
        });
        builder.show();
    }

    public void onSearchSuggestionsFinished(final boolean status, final long fencingToken,
                                 final VectorSearchSuggestion searchSuggestion) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (fencingToken <= mSearchSuggestionsFencingToken) {
                    return;
                } else {
                    mSearchSuggestionsFencingToken = fencingToken;
                }

                Log.d(TAG, "onSearchSuggestionsFinished with status: " + status);
                displayGeneralInfo("");

                if (!status) {
                    displayError(TAG, "Failed to find suggestions");
                    mAutocompleteSearchArrayAdapter.notifyDataSetInvalidated();
                    return;
                }

                if (searchSuggestion.size() == 0) {
                    displayGeneralInfo("No suggestions found");
                    Log.d(TAG, "No suggestions found");
                    mAutocompleteSearchArrayAdapter.notifyDataSetInvalidated();
                    return;
                }

                final String[] newSuggestions = new String[(int)searchSuggestion.size()];
                for(int i = 0; i < searchSuggestion.size(); i++) {
                    SearchSuggestion result = searchSuggestion.at(i);
                    newSuggestions[i] = result.suggestion();
                    Log.d(TAG, "suggestions " + newSuggestions[i]);
                }

                mAutocompleteSearchStringList = newSuggestions;
                //update the autocompletetextview adapter
                mAutocompleteSearchArrayAdapter.notifyDataSetChanged();
                mAutocompleteSearchArrayAdapter = new ArrayAdapter<String>(MainActivity.this, android.R.layout.simple_dropdown_item_1line, mAutocompleteSearchStringList);
                mSearchEdit.setAdapter(mAutocompleteSearchArrayAdapter);
            }
        });
    }

    public void updateFirmwareStatus(final String text) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                hideSpinner();
                hideChannelLogo();
                //appendInfo(text);
                displaySuccess(text);
            }
        });
    }

    @Override
    public void displayPresetSportsDialog(final SportsEvent sportsEvent) {
        final String[] items = new String[] {
                "Home Team",
                "Away Team"};
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setTitle("Preset")
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int item) {
                        if (item == 0) {
                            favoriteOrPresetSportsTeam(true, sportsEvent, true);
                        } else if (item == 1) {
                            favoriteOrPresetSportsTeam(false, sportsEvent, true);
                        } else {
                            displayError(TAG, "Clicked unrecognized item!?");
                        }
                    }
                });

        builder.show();
    }

    public static ServiceManager getServiceManager() {
        return mServiceManager;
    }

    private void requestSuperCategories() {
        try {
            VectorSuperCategory topCategories = BrowseUtil.getSuperCategories(mServiceManager);

            if (!topCategories.empty()) {
                final StringBuilder categories = new StringBuilder();
                String[] topCategoryList = new String[(int) topCategories.size()];
                categories.append("Super Category Names are as Follows ").append("\n");
                for (int i = 0; i < topCategories.size(); i++) {
                    SuperCategory category = topCategories.at(i);
                    categories.append(category.name()).append("(shortName ").append(category.shortName()).append(")\n");
                    topCategoryList[i] = category.name();
                }
                displayGeneralInfo(categories.toString());
                buildSuperCategoriesAlertDialog(topCategories, topCategoryList);

            } else {
                Toast.makeText(getApplicationContext(), "Empty Super Category List", Toast.LENGTH_SHORT).show();
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private void buildSuperCategoriesAlertDialog(final VectorSuperCategory topCategories, final String[] topCategoryList) {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setTitle("Pick a Category to request the SubCategories");
        builder.setItems(topCategoryList, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int item) {
                Toast.makeText(getApplicationContext(), topCategoryList[item], Toast.LENGTH_SHORT).show();
                String topCategoryName = topCategories.at(item).name();
                VectorCategory subCategories = BrowseUtil.getSubCategories(topCategories.at(item));
                if ((subCategories != null) && (!subCategories.empty())) {
                    final StringBuilder subCategoriesText = new StringBuilder();
                    String[] subCategoryList = new String[(int) subCategories.size()];
                    subCategoriesText.append("SubCategories for the Supercategories ").append(topCategoryName).append(" are as Follows ").append("\n");
                    for (int i = 0; i < subCategories.size(); i++) {
                        Category category = subCategories.at(i);
                        subCategoriesText.append(category.name()).append("(shortName ").append(category.shortName()).append(")\n");
                        subCategoryList[i] = category.name();
                    }
                    displayGeneralInfo(subCategoriesText.toString());
                    buildSubCategoriesAlertDialog(subCategories, subCategoryList);
                } else {
                    Toast.makeText(getApplicationContext(), "Empty Sub Category List", Toast.LENGTH_SHORT).show();
                }
            }
        }).show();
    }

    private void buildSubCategoriesAlertDialog(final VectorCategory subCategories, final String[] subCategoryList) {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setTitle("Pick a Subcategory to request the shows");
        builder.setItems(subCategoryList, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int item) {
                Toast.makeText(getApplicationContext(), subCategoryList[item], Toast.LENGTH_SHORT).show();
                final String subCategoryName = subCategories.at(item).name();
                displayGeneralInfo("Retrieving shows for subCategory " + subCategoryName + "...");
                BrowseUtil.getShows(subCategories.at(item), new EmmaBiConsumer<Boolean, VectorShow>() {
                    @Override
                    public void accept(Boolean success, VectorShow shows) {
                        if (!success) {
                            displayError(TAG, "Error retrieving shows for category " + subCategoryName);
                            return;
                        }
                        updateShowsData(shows);
                    }
                });
            }
        }).show();
    }

    private void buildShowsAlertDialog(final VectorShow shows, final String[] showsList) {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setTitle("Pick a Show to request the episodes");
        builder.setItems(showsList, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int item) {
                final String showName = showsList[item];

                String logText = "Getting episodes for show " + showName + "...";
                Log.d(TAG, logText);
                displayGeneralInfo(logText);

                Show show = new Show(shows.at(item));  // Copy-constructs out of the vector entry.
                shows.status();  // Prevents the VectorShow from being GC'd before we copy show out of it.
                BrowseUtil.getEpisodes(show, new EmmaBiConsumer<Boolean, VectorEpisode>() {
                    @Override
                    public void accept(Boolean success, VectorEpisode episodes) {
                        if (!success) {
                            displayError(TAG, "Failed to getEpisodes for show " + showName);
                            return;
                        }
                        updateEpisodesData(episodes);
                    }
                });
            }
        }).show();
    }

    private void tuneToEpisode(final VectorEpisode episodes, final String[] episodesList) {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setTitle("Pick a Episode to tune");
        builder.setItems(episodesList, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int item) {
                Toast.makeText(getApplicationContext(), episodesList[item], Toast.LENGTH_SHORT).show();
                String episodeName = episodes.at(item).mediumTitle();
                ControlsUtil.tuneToEpisode(mServiceManager, episodes.at(item));
            }
        }).show();
    }

    private void fillLogoAsync(final boolean homeTeam, SportsEvent event, final ImageView logoView) {
        SportsUtil.getSportsTeam(homeTeam, event, new EmmaBiConsumer<Boolean, SportsTeam>() {
            @Override
            public void accept(Boolean success, SportsTeam team) {
                if (!success.booleanValue()) {
                    Log.e(TAG, "Could not retrieve " + (homeTeam ? "home" : "away") + " team");
                    return;
                }

                // TODO: Pass up cancellation, etc.
                SportsUtil.getSportsTeamLogo(team, new EmmaBiConsumer<Boolean, Bitmap>() {
                    @Override
                    public void accept(Boolean success, final Bitmap bm) {
                        if (!success.booleanValue()) {
                            Log.e(TAG, "Could not get sports team logo");
                            return;
                        }
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                logoView.setVisibility(View.VISIBLE);
                                logoView.setImageBitmap(bm);
                            }
                        });
                    }
                });
            }
        });
    }

    private void fillLogosAsync(SportsEvent event, final ImageView homeTeamLogo,
                                final ImageView awayTeamLogo) {
        fillLogoAsync(true, event, homeTeamLogo);
        fillLogoAsync(false, event, awayTeamLogo);
    }

    private void buildLiveSportsEventAlertDialog(final VectorSportsEvent liveSportsEvent,
                                                 final String[] liveSportsEventList) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Pick a LiveSportsEvent to see the details and tune to it");

        displayGeneralInfo("Building the sports alert dialog");
        View selectorLayout = getLayoutInflater().inflate(R.layout.live_sports_selector, null);

        ListView view = selectorLayout.findViewById(R.id.sports_selector_list);

        view.setAdapter(new EmmaImmutableListAdapter() {
            @Override
            public int getCount() { return liveSportsEventList.length; }
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View item = getLayoutInflater().inflate(R.layout.sports_selector_item, null);

                // We create a deep copy of the SportsEvent here, using "new SportsEvent(...)", because
                // liveSportsEvent returns a proxy to a native object whose lifetime is bound by
                // that of VectorSportsEvent's native object.  This happens (by the way) because the native
                // type Vector<SportsEvent>::at returns a SportsEvent& reference, instead of a
                // copy of the value.
                //
                // We _must_ do this here, specifically, because fillLogosAsync can use 'event' after
                // liveSportsEvent becomes unreachable (and gets GC'd and finalized).
                SportsEvent event = new SportsEvent(liveSportsEvent.at(position));
                ImageView image1 = item.findViewById(R.id.team_logo_1);
                ImageView image2 = item.findViewById(R.id.team_logo_2);

                // TODO: Make this cancelable, etc.
                // fillLogosAsync accepts ImageViews for home and away (order is matter)
                // this is a reason of passing team_logo_2 first
                fillLogosAsync(event, image2, image1);

                TextView text = item.findViewById(R.id.team_text);
                text.setText(liveSportsEventList[position]);
                return item;
            }
        });

        builder.setView(selectorLayout);
        final AlertDialog dialog = builder.create();

        view.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> listView, View itemView, int position, long rowId) {
                dialog.cancel();
                Toast.makeText(getApplicationContext(), liveSportsEventList[position], Toast.LENGTH_SHORT).show();
                // Copy construct (i.e. deep copy) the SportsEvent -- see above comment about native
                // object lifetimes.
                SportsEvent currSportsEvent = new SportsEvent(liveSportsEvent.at(position));
                liveSportsEventSelected(currSportsEvent);
            }
        });

        dialog.show();
    }

    private void liveSportsEventSelected(SportsEvent currSportsEvent) {
        String SportsEventTitle = currSportsEvent.title();
        final StringBuilder sportsEvent = new StringBuilder();
        sportsEvent.append("Selected Sports Event Details( ").append(SportsEventTitle).append(" ) are as Follows ").append("\n");
        sportsEvent.append("Title: ").append(currSportsEvent.title()).append("\n");
        sportsEvent.append("DivisionDuration: ").append(currSportsEvent.divisionDuration().get()).append("\n");
        sportsEvent.append("State: ").append(currSportsEvent.state().get()).append("\n");
        DateTime time = new DateTime();
        currSportsEvent.getStartTime(time);
        sportsEvent.append("Time: ").append(time.iso8601StringWithMilliseconds()).append("\n");
        // ToDo: Add Sports Airings
        sportsEvent.append("homeTeamScore: ").append(currSportsEvent.homeTeamScore()).append("\n");
        sportsEvent.append("AwayTeamScore: ").append(currSportsEvent.awayTeamScore()).append("\n");
        sportsEvent.append("CurrentDivision: ").append(currSportsEvent.currentDivision()).append("\n");
        sportsEvent.append("CurrentDivisionProgress: ").append(currSportsEvent.currentDivisionProgress().get()).append("\n");

        // Possession
        String str = "Unknown";
        ScalarSportsEventPossession scalarSportsEventPossession = currSportsEvent.possesion();
        if ((!scalarSportsEventPossession.isNull())) {
            SportsEventPossession possession = scalarSportsEventPossession.get();
            if (possession == SportsEventPossession.AwayTeam) {
                str = "AwayTeam";
            } else if (possession == SportsEventPossession.HomeTeam) {
                str = "HomeTeam";
            }
            sportsEvent.append("Possession: ").append(str).append("\n");
        }

        // SportsEvent State
        str = "Unknown";
        SportsEventState state = currSportsEvent.state().get();
        if (state == SportsEventState.Pregame) str = "Pregame";
        else if(state == SportsEventState.Delayed) str = "Delayed";
        else if(state == SportsEventState.Scheduled) str = "Scheduled";
        else if(state == SportsEventState.InProgress) str = "InProgress";
        else if(state == SportsEventState.Rescheduled) str = "Rescheduled";
        else if(state == SportsEventState.Suspended) str = "Suspended";
        else if(state == SportsEventState.Terminated) str = "Terminated";
        else if(state == SportsEventState.Abandoned) str = "Abandoned";
        else if(state == SportsEventState.Final) str = "Final";
        sportsEvent.append("Current State: ").append(str).append("\n");
        hideSpinner();
        displayGeneralInfo(sportsEvent.toString());
        buildSportsTeamDialog(currSportsEvent);
    }

    private void buildSportsTeamDialog(final SportsEvent sportsEvent) {
        final CharSequence[] teamList;
        if(ControlsUtil.isTunedToLiveEvent(mServiceManager ,sportsEvent)) {
            teamList = new String[]{"Switch to Home Team", "Switch to Away Team", "Favorite Home Team", "Favorite Away Team", "Preset Home Team", "Preset Away Team"}; // length 6
        } else {
            teamList = new String[]{"Tune To Sports Event", "Favorite Home Team", "Favorite Away Team", "Preset Home Team", "Preset Away Team"}; // length 5
        }
        final int[] mCheckedItem =  {-1};
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Select HomeTeam or AwayTeam as Favorites")
                .setSingleChoiceItems(teamList, mCheckedItem[0], new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        Log.d(TAG, "Selected I: " + i);
                        mCheckedItem[0] = i;
                    }
                }).setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {
                        //  Your code when user clicked on OK
                        Log.d(TAG, "Selected Id: " + id);
                        CharSequence cs = teamList[mCheckedItem[0]];
                        if (cs.equals("Tune To Sports Event")) {
                            // tune to sportsEvent
                            SharedPreferences sharedPref = PreferenceManager.getDefaultSharedPreferences(MainActivity.this);
                            boolean disableIpTuningWhenSatUnavailable = sharedPref.getBoolean("gDisableIPTuning", true);
                            ControlsUtil.tuneToSportsEvent(mServiceManager, sportsEvent, disableIpTuningWhenSatUnavailable);
                        } else if (cs.equals("Switch to Home Team")) {
                            // Switch to Home Team
                            ControlsUtil.tuneToSportsTeam(mServiceManager, sportsEvent, true);
                        } else if (cs.equals("Switch to Away Team")) {
                            // Switch to Away team
                            ControlsUtil.tuneToSportsTeam(mServiceManager, sportsEvent, false);
                        } else if (cs.equals("Favorite Home Team")) {
                            // Favorite Home Team
                            favoriteOrPresetSportsTeam(true, sportsEvent, false);
                        } else if (cs.equals("Favorite Away Team")) {
                            // Favorite Away Team
                            favoriteOrPresetSportsTeam(false, sportsEvent, false);
                        } else if (cs.equals("Preset Home Team")) {
                            // Preset Home Team
                            favoriteOrPresetSportsTeam(true, sportsEvent, true);
                        } else if (cs.equals("Preset Away Team")) {
                            // Preset Away Team
                            favoriteOrPresetSportsTeam(false, sportsEvent, true);
                        }
                    }
                }).setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {
                        //  Your code when user clicked on Cancel
                    }
                }).create();
        dialog.show();
    }

    public void displaySportPresetBankDialog(SportsTeam team) {
        PresetsUtil.printPresets(mServiceManager, MainActivity.this);

        final String[] items = new String[] {
                "1", "2", "3"};
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setTitle("Choose Preset Bank")
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int item) {
                        displaySportPresetIndexDialog(team, item);
                    }
                });

        builder.show();
    }

    public void displaySportPresetIndexDialog(SportsTeam team, int bank) {
        final String[] items = new String[] {
                "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15"};
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setTitle("Choose Preset Position")
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int index) {
                        final String strId = Integer.toString(bank) + "-" + Integer.toString(index);
                        IVehicleInfo.PresetInfo pi = new IVehicleInfo.PresetInfo();

                        pi.setContentId(strId);
                        pi.setOrigin(IVehicleInfo.PresetOrigin.User);
                        pi.setBankNumber(bank);
                        pi.setIndex(index);

                        PresetsUtil.presetSportsTeam(mServiceManager, team, MainActivity.this, strId);
                        mVehicleInfoImpl.setPreset(pi);
                    }
                });

        builder.show();
    }

    void favoriteOrPresetSportsTeam(final boolean homeTeam, SportsEvent event, final boolean setPreset) {
        SportsUtil.getSportsTeam(homeTeam, event, new EmmaBiConsumer<Boolean, SportsTeam>() {
            @Override
            public void accept(Boolean success, SportsTeam team) {
                if (!success.booleanValue()) {
                    Log.e(TAG, "Could not get " + (homeTeam ? "home" : "away") + " team");
                    return;
                }

                if (setPreset) {
                    displaySportPresetBankDialog(team);
                } else {
                    FavoritesUtil.getInstance(mServiceManager, MainActivity.this).favoriteSportsTeam(team);
                }
            }
        });
    }

    private void buildTogglesDialog() {
        displayGeneralInfo("Toggles selected.  Getting current UserSettings...");
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }

        UserSettings settings = userDataService.userSettings();
        if(settings.isNull()) {
            displayError(TAG, "Current UserSettings is null!");
            return;
        }

        ArrayList<Pair<UserSetting, String>> userSettingList = new ArrayList<>();

        UserSetting userSettingEnableNotifications = new UserSettingEnableNotifications();
        UserSetting userSettingEnableArtistSongNotifications = new UserSettingEnableArtistSongNotifications();
        UserSetting userSettingSportsReminders = new UserSettingSportsReminders();
        UserSetting userSettingContinueListeningNotifications = new UserSettingContinueListeningNotifications();
        UserSetting userSettingFamilySafe = new UserSettingFamilySafe();
        UserSetting userSettingTuneStart = new UserSettingTuneStart();
        UserSetting userSettingLocationService = new UserSettingLocationService();

        settings.getSetting(userSettingEnableNotifications);
        settings.getSetting(userSettingEnableArtistSongNotifications);
        settings.getSetting(userSettingSportsReminders);
        settings.getSetting(userSettingContinueListeningNotifications);
        settings.getSetting(userSettingFamilySafe);
        settings.getSetting(userSettingTuneStart);
        settings.getSetting(userSettingLocationService);

        // invert values to toggle
        userSettingList.add(new Pair<>(new UserSettingEnableNotifications(new Bool(!userSettingEnableNotifications.boolValue())),
                "Notifications " + enabledDisabledSelectString(userSettingEnableNotifications.boolValue())));
        userSettingList.add(new Pair<>(new UserSettingEnableArtistSongNotifications(new Bool(!userSettingEnableArtistSongNotifications.boolValue())),
                "Artist Song Notifications " + enabledDisabledSelectString(userSettingEnableArtistSongNotifications.boolValue())));
        userSettingList.add(new Pair<>(new UserSettingSportsReminders(new Bool(!userSettingSportsReminders.boolValue())),
                "Sports Reminders " + enabledDisabledSelectString(userSettingSportsReminders.boolValue())));
        userSettingList.add(new Pair<>(new UserSettingContinueListeningNotifications(new Bool(!userSettingContinueListeningNotifications.boolValue())),
                "Continue Listening Notifications " + enabledDisabledSelectString(userSettingContinueListeningNotifications.boolValue())));
        userSettingList.add(new Pair<>(new UserSettingFamilySafe(new Bool(!userSettingFamilySafe.boolValue())),
                "Parental Controls " + enabledDisabledSelectString(userSettingFamilySafe.boolValue())));
        userSettingList.add(new Pair<>(new UserSettingTuneStart(new Bool(!userSettingTuneStart.boolValue())),
                "Tune Start " + enabledDisabledSelectString(userSettingTuneStart.boolValue())));
        userSettingList.add(new Pair<>(new UserSettingLocationService(new Bool(!userSettingLocationService.boolValue())),
                "Location Sharing " + enabledDisabledSelectString(userSettingLocationService.boolValue())));

        displayGeneralInfo("Retrieved user settings.  Building dialog.");
        reallyBuildTogglesDialog(userSettingList);
    }

    private static String enabledDisabledString(boolean enabled) {
        return enabled ? "enabled" : "disabled";
    }

    private static String enabledDisabledAntennaString(int antennaState) {
        if (antennaState == 0) return "(AntennaConnected. Select to Disconnect Antenna.)" ;
        else return "(AntennaDiscConnected. Select to Connect Antenna.)" ;
    }

    private static String enabledDisabledSelectString(boolean enabled) {
        return enabled ? "(Enabled.  Select to disable.)" : "(Disabled.  Select to turn on.)";
    }

    private void reallyBuildTogglesDialog(ArrayList<Pair<UserSetting, String>> userSettingsList) {
        String currentLockoutState = renderLockoutState(mVehicleInfoImpl.vehicleLockoutState());
        String currentPrivacyModeState = "";
        PrivacyModeType privacyMode = new PrivacyModeType();
        ArrayList<String> items = new ArrayList<>();
        
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }

        if(userDataService.getPrivacyMode(privacyMode).isSuccessful()) {
            currentPrivacyModeState = privacyMode.get().toString();
        }

        for (Pair<UserSetting, String> userSetting : userSettingsList) {
            items.add(userSetting.second);
        }

        items.add("Toggle Lockout State (current: " + currentLockoutState + ")");
        items.add("Toggle Privacy Mode State (current: " + currentPrivacyModeState + ")");

        SharedPreferences sharedPref = PreferenceManager.getDefaultSharedPreferences(MainActivity.this);
        boolean useAntennaStatusPAL = sharedPref.getBoolean("gAntennaStatusPal", false);

        if (useAntennaStatusPAL) {
            items.add("Set AntennaState to: " + enabledDisabledAntennaString(antennaState));
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle("Toggles")
                .setItems(items.toArray(new CharSequence[0]), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int item) {
                        if (item >= 0 && item < userSettingsList.size()) {
                            toggleSetting(userSettingsList.get(item).first);
                        } else if (item == userSettingsList.size()) {
                            toggleVehicleLockoutState();
                        } else if (item == userSettingsList.size() + 1) {
                            togglePrivacyModeState();
                        } else if (item == userSettingsList.size() + 2) {
                            toggleAntennaStatus();
                        } else {
                            displayError(TAG, "Clicked unrecognized item!?");
                        }
                    }
                });

        builder.show();
    }

    private void toggleAntennaStatus() {
        if (antennaState == 0) antennaState = 1;
        else antennaState = 0;
        PalInitialization.INSTANCE.updateAntennaSettings(MainActivity.this.getApplicationContext(), antennaState);
    }

    private <T extends UserSetting> void toggleSetting(final T userSetting) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }

        UserSettings settings = userDataService.userSettings();
        if(settings.isNull()) {
            displayError(TAG, "Current UserSettings is null!");
            return;
        }

        if(settings.setSetting(userSetting) == Status.OK) {
            displaySuccess("Successfully toggled " + userSetting.name() + " to '" + enabledDisabledString(userSetting.boolValue()) + "'");
        }
        else {
            displayError(TAG, "Toggle " + userSetting.name() + " failed");
        }
    }

    private void buildFavoritesAlertDialog() {
        final String[] favoriteItems = {"Print Favorites", "Add to Favorites", "Select Favorite from List to Remove", "Clear Favorites", "Tune to Favorites"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select One choice");
        builder.setItems(favoriteItems, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int item) {
                Toast.makeText(getApplicationContext(), favoriteItems[item], Toast.LENGTH_SHORT).show();
                final String selectedItem = favoriteItems[item];

                hideSpinner();
                FavoritesUtil favUtil = FavoritesUtil.getInstance(mServiceManager, MainActivity.this);
                if (selectedItem.equalsIgnoreCase("Print Favorites")) {
                    favUtil.printFavorites();
                } else if (selectedItem.equalsIgnoreCase("Add to Favorites")) {
                    favUtil.addToFavorites();
                } else if (selectedItem.equalsIgnoreCase("Select Favorite from List to Remove")) {
                    favUtil.getFavorites(new EmmaBiConsumer<Boolean, FavoritesUtil.Results>() {

                        @Override
                        public void accept(Boolean success, FavoritesUtil.Results favorites) {
                            if (!success) {
                                return;
                            }
                            showFavoritesMenu(favorites, FavoritesUtil.FavoriteAction.REMOVE_FAVORITES);
                        }
                    });
                } else if (selectedItem.equalsIgnoreCase("Clear Favorites")) {
                    favUtil.clearFavorites();
                } else if (selectedItem.equalsIgnoreCase("Tune to Favorites")) {
                    favUtil.getFavorites(new EmmaBiConsumer<Boolean, FavoritesUtil.Results>() {

                        @Override
                        public void accept(Boolean success, FavoritesUtil.Results favorites) {
                            if (!success) {
                                return;
                            }
                            showFavoritesMenu(favorites, FavoritesUtil.FavoriteAction.TUNE_FAVORITES);
                        }
                    });
                }
            }
        }).show();
    }

    public void showFavoritesMenu(final FavoritesUtil.Results favorites, final FavoritesUtil.FavoriteAction action) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Favorite to " + action.getAction());
        builder.setItems(favorites.msgs, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                FavoritesUtil favUtil = FavoritesUtil.getInstance(mServiceManager, MainActivity.this);
                FavoriteItem asset = favorites.assetOrNulls[i];
                if (asset == null) {
                    displayGeneralInfo("Invalid selection.");
                    return;
                }
                if (action == FavoritesUtil.FavoriteAction.TUNE_FAVORITES) {
                    favUtil.tuneToFavorites(mServiceManager, asset, favorites.types[i]);
                }
                else if(action == FavoritesUtil.FavoriteAction.REMOVE_FAVORITES) {
                    favUtil.removeFromFavorites(asset);
                }
            }
        });
        builder.show();
    }

    public void displayPresetBankDialog() {
        PresetsUtil.printPresets(mServiceManager, MainActivity.this);

        final String[] items = new String[] {
                "0", "1", "2"};
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setTitle("Choose Preset Bank")
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int item) {
                        displayPresetIndexDialog(item);
                    }
                });

        builder.show();
    }

    public void displayPresetIndexDialog(int bank) {
        final String[] items = new String[] {
                "0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14"};

        for (int i = 0; i < items.length; i++) {
            IVehicleInfo.PresetInfo pi = new IVehicleInfo.PresetInfo();
            pi.setContentId("");
            pi.setBankNumber(bank);
            pi.setIndex(i);
            pi = mVehicleInfoImpl.getPreset(pi);
            String strId = pi.getContentId();
            if (!strId.isEmpty()) {
                items[i]+= " " + PresetsUtil.getPresetData(mServiceManager, MainActivity.this, strId);
            }
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setTitle("Choose Preset Position")
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int item) {
                        displayClickPresetsDialog(bank, item);
                    }
                });

        builder.show();
    }

    private void displayClickPresetsDialog(int bank, int index) {
        final String strId = Integer.toString(bank) + "-" + Integer.toString(index);
        IVehicleInfo.PresetInfo pi = new IVehicleInfo.PresetInfo();

        pi.setContentId(strId);
        pi.setOrigin(IVehicleInfo.PresetOrigin.User);
        pi.setBankNumber(bank);
        pi.setIndex(index);

        final CharSequence[] presetList = {"Set Preset", "Remove Preset", "Tune Preset"};
        final int[] mCheckedItem = {-1};
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Select Preset set/remove/tune")
                .setSingleChoiceItems(presetList, mCheckedItem[0], new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        Log.d(TAG, "Selected I: " + i);
                        mCheckedItem[0] = i;
                    }
                }).setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {
                        Log.d(TAG, "Selected Id: " + id);
                        if (mCheckedItem[0] == 0) {
                            // Add preset to preset list
                            PresetsUtil.setPreset(mServiceManager, MainActivity.this, strId);
                            // Set preset position on the preset board
                            mVehicleInfoImpl.setPreset(pi);
                        } else if (mCheckedItem[0] == 1) {
                            // Remove Preset
                            PresetsUtil.removePreset(mServiceManager, MainActivity.this, strId);
                            // Set preset from the preset board
                            mVehicleInfoImpl.removePreset(pi);
                        } else if (mCheckedItem[0] == 2) {
                            IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
                            if(audioPlayerService != null) {
                                Log.d(TAG,"PresetKey to tune: " + strId);
                                if(audioPlayerService.tunePreset(new StringType(strId)).isSuccessful()) {
                                    displaySuccess("Tuned to preset: " + strId);
                                }
                                else {
                                    displayError(TAG, "Failed to tune to preset: " + strId);
                                }
                            }
                        }
                    }
                }).setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {
                        //  Your code when user clicked on Cancel
                    }
                }).create();
        dialog.show();
    }

    private void buildProfilesDialog() {
        final CharSequence[] profileList = {"Print Profiles", "Print Active Profile",
                "Create Profile", "Modify Profile", "Switch Profile", "Delete Profile",
                "Print Driver Profiles", "Remove All Driver Profiles", "Request Account Consolidation"};
        final int[] mCheckedItem =  {-1};
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Select Profile print/create/modify/switch/remove")
                .setSingleChoiceItems(profileList, mCheckedItem[0], new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        Log.d(TAG, "Selected I: " + i);
                        mCheckedItem[0] = i;
                    }
                }).setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {
                        //  Your code when user clicked on OK
//                        Log.d(TAG, "Selected Id: " + id);
                        ProfilesUtil profilesUtil = mProfilesUtil;
                        if (mCheckedItem[0] == 0) {
                            // print profile
                            profilesUtil.printProfilesList();
                        } else if(mCheckedItem[0] == 1) {
                            // Print Active Profile
                            profilesUtil.printActiveProfile();
                        } else if (mCheckedItem[0] == 2) {
                            // Create Profile
                            createProfileDialog(profileList[2].toString());
                        } else if (mCheckedItem[0] == 3) {
                            // Modify Profile
                            createProfileDialog(profileList[3].toString());
                        } else if (mCheckedItem[0] == 4) {
                            // Switch Profile
                            profilesUtil.switchNextProfile();
                        } else if (mCheckedItem[0] == 5) {
                            // Delete Profile
                            profilesUtil.deleteProfile();
                        } else if (mCheckedItem[0] == 6) {
                            // print driver Profile
                            mProfilesUtil.displayVehicleProfiles();
                        } else if (mCheckedItem[0] == 7) {
                            // Modify Driver Profile
                            mProfilesUtil.removeAllVehicleProfiles();
                        } else if (mCheckedItem[0] == 8) {
                            // Request account consolidation
                            mProfilesUtil.requestAccountConsolidation();
                        }
                    }
                }).setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {
                        //  Your code when user clicked on Cancel
                    }
                }).create();
        dialog.show();
    }

    static String renderLockoutState(long lockoutState) {
        return IVehicleInfo.VehicleLockoutState.swigToEnum((int) lockoutState).toString();
    }

    private void toggleVehicleLockoutState(){
        Log.d("MainActivity", "toggleVehicleLockoutState");
        long lockoutState = mVehicleInfoImpl.vehicleLockoutState();
        mVehicleInfoImpl.toggleVehicleLockoutState();
        long newLockoutState = mVehicleInfoImpl.vehicleLockoutState();

        if (lockoutState != newLockoutState) {
            displaySuccess("Successfully toggled \"Vehicle Lockout State\" to '" + renderLockoutState(newLockoutState) + "'");
        } else{
            displayError(TAG, "Toggled \"Vehicle Lockout State\" but it is still '" + renderLockoutState(newLockoutState) + "'");
        }
    }

    private void togglePrivacyModeState(){
        Log.d("MainActivity", "togglePrivacyModeState");

        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }

        PrivacyModeType currentPrivacyMode = new PrivacyModeType();

        if(userDataService.getPrivacyMode(currentPrivacyMode).isSuccessful()) {
            StatusCode result;
            PrivacyModeType newPrivacyMode = new PrivacyModeType();

            if(currentPrivacyMode.get() == PrivacyMode.PrivacyMode_Level2) {
                newPrivacyMode.set(PrivacyMode.PrivacyMode_Off);
                result = userDataService.setPrivacyMode(newPrivacyMode);
            } else {
                newPrivacyMode.set(PrivacyMode.PrivacyMode_Level2);
                result = userDataService.setPrivacyMode(newPrivacyMode);
            }

            if(result.isSuccessful()) {
                displaySuccess("Successful toggle Privacy Mode to state: " + newPrivacyMode.get().toString());
            } else {
                displayError(TAG, "Failed toggle Privacy Mode to state: " + newPrivacyMode.get().toString());
            }
        }
    }

    private void createProfileDialog(final String profileItem) {
        // Show dialog to get profile name and avatar name from user.

        // Set up dialog view.
        View createProfileView = getLayoutInflater().inflate(R.layout.profile_dialog, null);
        final EditText profileName = createProfileView.findViewById(R.id.profile_name);
        final EditText avatarName = createProfileView.findViewById(R.id.avatar_name);
        final View loadingView = createProfileView.findViewById(R.id.loading_text);
        final RecyclerView avatarRecyclerView = createProfileView.findViewById(R.id.rv_avatars);
        final AvatarRecyclerViewAdapter.AvatarRvListener avatarRvListener = new AvatarRecyclerViewAdapter.AvatarRvListener() {
            @Override
            public void onAvatarSelected(String itemId) {
                avatarName.setText(itemId);
            }

            @Override
            public void onImageUriRequested(ProfileAvatar avatar, EmmaConsumer<String> uriConsumer) {
                // Request the image URI for an avatar.
                mProfilesUtil.getProfileAvatarUri(avatar, uriConsumer);
            }
        };
        final AvatarRecyclerViewAdapter mAvatarAdapter = new AvatarRecyclerViewAdapter(avatarRvListener);
        avatarRecyclerView.setAdapter(mAvatarAdapter);

        // Request a list of available profile avatars.
        mProfilesUtil.getProfileAvatars(new EmmaConsumer<List<ProfileAvatar>>() {
            @Override
            public void accept(List<ProfileAvatar> avatars) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        loadingView.setVisibility(View.GONE);

                        // Populate dialog RecyclerView with avatars once they are available.
                        mAvatarAdapter.setData(avatars);
                    }
                });
            }
        });

        new AlertDialog.Builder(MainActivity.this).setView(createProfileView)
                .setPositiveButton(profileItem, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        String profileNameText = profileName.getText().toString().trim();
                        String avatarNameText = avatarName.getText().toString().trim();
                        Log.d(TAG, "ProfileName: " + profileNameText + "Avatar: " + avatarNameText);
                        if(profileNameText.length() == 0) {
                            Log.d(TAG, "No profile name provided - aborting");
                            android.widget.Toast.makeText(MainActivity.this, "Please provide profile name!", Toast.LENGTH_LONG).show();
                            return;
                        }
                        if(avatarNameText.length() == 0) {
                            Log.d(TAG, "No avatar name provided - aborting");
                            android.widget.Toast.makeText(MainActivity.this, "Please provide avatar name!", Toast.LENGTH_LONG).show();
                            return;
                        }
                        if (profileItem.contains("Create")) {
                            mProfilesUtil.createProfile(profileNameText, avatarNameText);
                        } else {
                            mProfilesUtil.modifyActiveProfile(profileNameText, avatarNameText);
                        }

                        dialogInterface.dismiss();
                    }
                })
                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        dialogInterface.cancel();
                    }
                })
                .show();
    }

    private void buildArtistAndSongAlertsDialog() {
        final CharSequence[] presetList = {
                "Print Alerts", "Add Artist Alert", "Add Song Alert",
                "Remove 1st Artist And Song Alert",
                "Enable Artist And Song Alerts", "Disable Artist And Song Alerts"
        };
        final int[] mCheckedItem = {-1};
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Select Alert Print/Add/Remove Options")
                .setSingleChoiceItems(presetList, mCheckedItem[0], new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        mCheckedItem[0] = i;
                    }
                }).setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {
                        //  Your code when user clicked on OK
                        Log.d(TAG, "Selected Id: " + id);
                        AlertsUtil alertsUtil = AlertsUtil.getInstance(mServiceManager, MainActivity.this);
                        if (mCheckedItem[0] == 0) {
                            // print Alerts
                            alertsUtil.printArtistAndSongAlerts();
                        } else if(mCheckedItem[0] == 1) {
                            // Set Artist Alert
                            alertsUtil.addArtistAlert();
                        } else if (mCheckedItem[0] == 2) {
                            // Set Song Alert
                            alertsUtil.addSongAlert();
                        } else if (mCheckedItem[0] == 3) {
                            // Remove 1st Artist Alert
                            alertsUtil.removeFirstAlert();
                        } else if (mCheckedItem[0] == 4) {
                            AlertsUtil.enableArtistAndSongAlerts(mServiceManager, MainActivity.this);
                        } else if (mCheckedItem[0] == 5) {
                            AlertsUtil.disableArtistAndSongAlerts(mServiceManager, MainActivity.this);
                        }
                    }
                }).setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {
                    }
                }).create();
        dialog.show();
    }

    private void buildSportsTeamAlertsDialog() {
        final CharSequence[] presetList = {
                "Print Sports Teams", "Add Sports Alert", "Remove Sports Alert", "Toggle Sports Alert",
                "Enable Sports Notifications", "Disable Sports Notifications", "Add mimosa teams"
        };
        final int[] mCheckedItem = {-1};

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Select Sports Print/Add/Remove Options")
                .setSingleChoiceItems(presetList, mCheckedItem[0], new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        mCheckedItem[0] = i;
                    }
                }).setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {
                        AlertsUtil alertsUtil = AlertsUtil.getInstance(mServiceManager, MainActivity.this);
                        if (mCheckedItem[0] == 0) {
                            // print Sports Alerts
                            alertsUtil.printSportsAlerts(mServiceManager, MainActivity.this);
                        } else if(mCheckedItem[0] == 1) {
                            // Add Sports Alert
                            buildAddSportsAlertDialog();
                        } else if (mCheckedItem[0] == 2) {
                            // Remove Sports Alert
                            buildSportsAlertDialog();
                        } else if (mCheckedItem[0] == 3) {
                            // Toggle Sports Alert
                            alertsUtil.toggleSportsAlert(mServiceManager, MainActivity.this, MainActivity.this);
                        } else if (mCheckedItem[0] == 4) {
                            toggleSetting(new UserSettingSportsReminders(new Bool(true)));
                        } else if (mCheckedItem[0] == 5) {
                            toggleSetting(new UserSettingSportsReminders(new Bool(false)));
                        } else if (mCheckedItem[0] == 6) {
                            alertsUtil.addMimosaSportsAlerts(mServiceManager, MainActivity.this);
                        }
                    }
                }).setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {
                    }
                }).create();
        dialog.show();
    }

    private void buildAddSportsAlertDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        LayoutInflater inflater = getLayoutInflater();
        builder
                .setView(inflater.inflate(R.layout.sports_alert_dialog, null))
                .setPositiveButton("Add alert", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        if(mSportsAlertsDialog != null) {
                            EditText leagueIdEdit = mSportsAlertsDialog.findViewById(R.id.league_id_edit);
                            EditText teamIdEdit = mSportsAlertsDialog.findViewById(R.id.team_id_edit);
                            int leagueId = 0;
                            int teamId = 0;
                            try {
                                leagueId = Integer.parseInt(leagueIdEdit.getText().toString());
                                teamId = Integer.parseInt(teamIdEdit.getText().toString());
                            } catch (NumberFormatException ignore) {
                                displayError(TAG, "leagueId or teamId not a number, leagueId: " + leagueId + ", teamId: " + teamId);
                                return;
                            }
			    AlertsUtil alertsUtil = AlertsUtil.getInstance(mServiceManager, MainActivity.this);
                            alertsUtil.addSportsAlert(mServiceManager, MainActivity.this, leagueId, teamId);
                            mSportsAlertsDialog.dismiss();
                            mSportsAlertsDialog = null;
                        }
                    }
                })
                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        if(mSportsAlertsDialog != null) {
                            mSportsAlertsDialog.cancel();
                            mSportsAlertsDialog = null;
                        }
                    }
                });
        mSportsAlertsDialog = builder.create();
        mSportsAlertsDialog.show();
    }

    private void buildSportsAlertDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        LayoutInflater inflater = getLayoutInflater();
        builder
                .setView(inflater.inflate(R.layout.sports_alert_dialog, null))
                .setPositiveButton("Remove alert", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        if(mSportsAlertsDialog != null) {
                            EditText leagueIdEdit = mSportsAlertsDialog.findViewById(R.id.league_id_edit);
                            EditText teamIdEdit = mSportsAlertsDialog.findViewById(R.id.team_id_edit);
                            int leagueId = 0;
                            int teamId = 0;
                            try {
                                leagueId = Integer.parseInt(leagueIdEdit.getText().toString());
                                teamId = Integer.parseInt(teamIdEdit.getText().toString());
                            } catch (NumberFormatException ignore) {
                            }

                            AlertsUtil alertsUtil = AlertsUtil.getInstance(mServiceManager, MainActivity.this);
                            alertsUtil.removeSportsAlert(mServiceManager, MainActivity.this, leagueId, teamId);
                            mSportsAlertsDialog.dismiss();
                            mSportsAlertsDialog = null;
                        }
                    }
                })
                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        if(mSportsAlertsDialog != null) {
                            mSportsAlertsDialog.cancel();
                            mSportsAlertsDialog = null;
                        }
                    }
                });
        mSportsAlertsDialog = builder.create();
        mSportsAlertsDialog.show();
    }

    private void toggleSportsNotifications(final boolean isEnabled) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }

        UserSettings settings = userDataService.userSettings();
        if(settings.isNull()) {
            displayError(TAG, "Current UserSettings is null!");
            return;
        }

        if(settings.setSetting(new UserSettingSportsReminders(new Bool(isEnabled))) == Status.OK) {
            displaySuccess("Successfully toggled \"Sports Notification\" to '" + enabledDisabledString(isEnabled) + "'");
        }
        else {
            displayError(TAG, "Toggled \"Sports Notification\" but then " + "getSportsReminders failed");
        }
    }

    @Override
    public void receivedWelcomeMessage() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mAlertsBtnListenNow.setVisibility(View.VISIBLE);
                mAlertsText.setText("Received Welcome Message");
                mAlertsText.setVisibility(View.VISIBLE);
            }
        });
    }

    private void welcomeMessageListenNowBtnClicked() {
        mAlertsBtnListenNow.setVisibility(View.GONE);
        mAlertsText.setVisibility(View.GONE);
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }

        if (!userDataService.welcomeSetListenNowButtonPressed().isSuccessful()) {
            displayError(TAG, "Listen Now: We didn't get a valid bypass");
            // fall through and make buttons invisible
        } else {
            displaySuccess("Listen now: Success: We have a valid bypass.");
        }
    }

    private void toggleDriver() {
        final int numDrivers = mProfilesUtil.numDrivers();
        final CharSequence[] drivers = new CharSequence[numDrivers];
        for (int i = 0; i < numDrivers; i++) {
            drivers[i] = "Driver " + i;
        }
        Integer currentDriver = mProfilesUtil.currentDriverOrNull();
        if (currentDriver == null) {
            // Couldn't acquire mutex, error already got displayed.
            return;
        }

        final int[] mCheckedItem = {currentDriver.intValue()};
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Toggle Driver")
                .setSingleChoiceItems(drivers, mCheckedItem[0], new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        mCheckedItem[0] = i;
                    }
                }).setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {
                        Log.d(TAG, "Selected driver: " + mCheckedItem[0]);
                        int driverIndex = mCheckedItem[0];
                        if (driverIndex < 0 || driverIndex >= numDrivers) {
                            displayError(TAG, "Can toggle driver " + driverIndex);
                            return;
                        }
                        mProfilesUtil.toggleDrivers(driverIndex);
                    }
                }).setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int id) {}
                }).create();
        dialog.show();
    }

    @Override
    public void receivedMessage(UserNotification message) {
        displayMessageDialogWithTimeout(message);
    }

    private void fillIconAsync(ImageSet imageSet, final ImageView iconView) {
        SportsUtil.getSportsTeamLogoFromImageSet(imageSet, new EmmaBiConsumer<Boolean, Bitmap>() {
            @Override
            public void accept(Boolean success, final Bitmap image) {
                if (!success) {
                    Log.e(TAG, "Could not get icon for sports team in message");
                    return;
                }
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        iconView.setVisibility(View.VISIBLE);
                        iconView.setImageBitmap(image);
                    }
                });
            }
        });
    }

    private void displayMessageDialogWithTimeout(final UserNotification message) {
        runOnUiThread(new Runnable() {

            @Override
            public void run() {
                final StringBuilder msg = new StringBuilder();

                if (message.isNull()) {
                    displayError("UserMessage", "invalid UserNotification");
                    return;
                }
                final AlertDialog.Builder dialog = new AlertDialog.Builder(MainActivity.this);

                //create custom dialog with 4 buttons
                LayoutInflater inflater = getLayoutInflater();
                View dialogView = inflater.inflate(R.layout.message_dialog, null);
                dialog.setView(dialogView);

                TextView title = dialogView.findViewById(R.id.title);
                title.setText(message.getTitleText());

                TextView body = dialogView.findViewById(R.id.body);
                body.setText(message.getBodyText() + " Days Remaining: "
                                + message.daysRemaining() + " Hours Remaining: "
                                + message.hoursRemaining());

                TextView subtext = dialogView.findViewById(R.id.subtext);
                subtext.setText(message.getSubText());

                TextView leftIconFallback = dialogView.findViewById(R.id.leftFallback);
                leftIconFallback.setText(message.getLeftImageFallbackText());

                TextView rightIconFallback = dialogView.findViewById(R.id.rightFallback);
                rightIconFallback.setText(message.getRightImageFallbackText());

                ImageView leftIcon = dialogView.findViewById(R.id.leftIcon);
                ImageSet leftImageSet = new ImageSet();
                if (message.getLeftImageSet(leftImageSet) == Status.OK) {
                    // TODO: Pass up cancellation, etc.
                    fillIconAsync(leftImageSet, leftIcon);
                } else {
                    leftIcon.setImageDrawable(null);
                }

                ImageView rightIcon = dialogView.findViewById(R.id.rightIcon);
                ImageSet rightImageSet = new ImageSet();
                if (message.getRightImageSet(rightImageSet) == Status.OK) {
                    // TODO: Pass up cancellation, etc.
                    fillIconAsync(rightImageSet, rightIcon);
                } else {
                    rightIcon.setImageDrawable(null);
                }

                StringType iconString = new StringType();
                ImageSet imageSet = new ImageSet();

                msg.append("\nimageSet isNull = ");
                if (message.getIcon(imageSet) == Status.OK && !imageSet.isNull()) {
                    Log.d(TAG, "imageSet isNull = " + imageSet.isNull());
                } else {
                    msg.append("<null>");
                }

                final AlertDialog alert = dialog.create();

                //populate buttons and set click listeners
                UserNotificationButton positiveButton = new UserNotificationButton();
                msg.append("\nPrimaryButton = ");
                if (message.getPrimaryButton(positiveButton) == Status.OK && !positiveButton.isNull()) {
                    Log.d(TAG,"PrimaryButton ActionType: " + positiveButton.getActionType());
                    msg.append(positiveButton.getLabel());
                    Button primaryButton = dialogView.findViewById(R.id.primary_button);
                    primaryButton.setText("1: " + positiveButton.getLabel());
                    primaryButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Log.d("UserMessage", "primary button clicked");
                            NotificationStateType state = new NotificationStateType();
                            state.set(UserNotification.NotificationState.PrimaryButton);
                            handleCloseDialog(state, message, msg);
                            alert.dismiss();
                        }
                    });
                } else {
                    msg.append("<null>").append("\nPrimary button should not be null!");
                    displayError(TAG, msg.toString());
                    return;
                }

                UserNotificationButton negativeButton = new UserNotificationButton();
                msg.append("\nSecondaryButton = ");
                if (message.getSecondaryButton(negativeButton) == Status.OK && !negativeButton.isNull()) {
                    msg.append(negativeButton.getLabel());
                    Button secondaryButton = dialogView.findViewById(R.id.secondary_button);
                    secondaryButton.setText("2: " + negativeButton.getLabel());
                    secondaryButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Log.d("UserMessage", "secondary button clicked");
                            NotificationStateType state = new NotificationStateType();
                            state.set(UserNotification.NotificationState.SecondaryButton);
                            handleCloseDialog(state, message, msg);
                            alert.dismiss();
                        }
                    });
                } else {
                    msg.append("<null>");
                }

                UserNotificationButton tertiary = new UserNotificationButton();
                msg.append("\nTertiaryButton = ");
                if (message.getTertiaryButton(tertiary) == Status.OK && !tertiary.isNull()) {
                    msg.append(tertiary.getLabel());
                    Button tertiaryButton = dialogView.findViewById(R.id.tertiary_button);
                    tertiaryButton.setText("3: " + tertiary.getLabel());
                    tertiaryButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Log.d("UserMessage", "tertiary button clicked");
                            NotificationStateType state = new NotificationStateType();
                            state.set(UserNotification.NotificationState.TertiaryButton);
                            handleCloseDialog(state, message, msg);
                            alert.dismiss();
                        }
                    });
                } else {
                    msg.append("<null>");
                }

                UserNotificationButton dismiss = new UserNotificationButton();
                msg.append("\nDismissButton = ");
                if (message.getDismissButton(dismiss) == Status.OK && !dismiss.isNull()) {
                    msg.append(dismiss.getLabel());
                    Button dismissButton = dialogView.findViewById(R.id.dismiss_button);
                    dismissButton.setText("4: " + dismiss.getLabel());
                    dismissButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Log.d("UserMessage", "dismiss button clicked");
                            NotificationStateType state = new NotificationStateType();
                            state.set(UserNotification.NotificationState.DismissButton);
                            handleCloseDialog(state, message, msg);
                            alert.dismiss();
                        }
                    });
                } else {
                    msg.append("<null>");
                }

                //check for cancel instead of click
                alert.setOnCancelListener(new DialogInterface.OnCancelListener() {
                    @Override
                    public void onCancel(DialogInterface dialog) {
                        NotificationStateType state = new NotificationStateType();
                        state.set(UserNotification.NotificationState.Dismissed);
                        handleCloseDialog(state, message, msg);
                        //don't need dismiss, system calls onDismiss when onCancel when this happens
                    }
                });

                alert.show();

                //add timeout
                final Handler handler  = new Handler();
                final Runnable runnable = new Runnable() {
                    @Override
                    public void run() {
                        if (alert.isShowing()) {
                            Log.d("UserMessage", "dialog timed out");
                            NotificationStateType state = new NotificationStateType();
                            state.set(UserNotification.NotificationState.Dismissed);
                            handleCloseDialog(state, message, msg);
                            alert.dismiss();
                        }
                    }
                };

                alert.setOnDismissListener(new DialogInterface.OnDismissListener() {
                    @Override
                    public void onDismiss(DialogInterface dialog) {
                        handler.removeCallbacks(runnable);
                    }
                });

                handler.postDelayed(runnable, 60000);
            }
        });
    }

    private void handleCloseDialog(NotificationStateType state, UserNotification message, StringBuilder msg) {
        Log.d(TAG, "handleCloseDialog  state=" + state.get().toString());
        NeriticLink link = new NeriticLink();
        msg.append("\nClicked State = ").append(state.get().toString());
        Status status = message.updateNotificationState(state, link);

        Log.d(TAG, "handleCloseDialog checking status");
        if (status == Status.OK) {
            msg.append("\nUpdateNotificationState was successful");
            msg.append("\nNeritic Link = ").append(link.getType().get().toString());

            AppNeriticLink appLink = new AppNeriticLink();
            ApiNeriticLink apiLink = new ApiNeriticLink();
            if (link.getAppNeriticLink(appLink) == Status.OK) {
                String screenName = appLink.getScreen();
                msg.append("\nAppNeriticLink = ").append(screenName);
            } else if (link.getApiNeriticLink(apiLink) == Status.OK) {
                Log.d(TAG, "handleCloseDialog neriticlink Api about to tune");
                NotificationUtil.INSTANCE.sendNotification(this, message, link.rawLink());
            } else {
                Log.d(TAG, "handleCloseDialog neriticlink unknown");
                msg.append("\nUnknown NeriticLink Error!");
                displayError(TAG, msg.toString());
                return;
            }
        } else {
            displayError(TAG, "updateNotificationState returned with an error");
            return;
        }
        displayGeneralInfo(msg.toString());
    }

    private void requestSearch(final String searchTerm) {
        Log.d(TAG, "requestSearch for " + searchTerm);
        showSpinner();
        SearchUtil.getSearchResults(mServiceManager, searchTerm, new EmmaTriConsumer<Boolean, String, VectorSearchResults>() {
            @Override
            public void accept(Boolean success, String searchTerm, VectorSearchResults results) {
                requestProcessSearchResults(success.booleanValue(), searchTerm, results);
            }
        });
    }

    private void transcriptedSearch() {
        //assumed 'searchterm.txt' file with string search stored in downloads folder
        String filePath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath() + "/searchterm.txt";
        FileInputStream inputStream = null;
        StringBuffer fileContent = new StringBuffer("");

        boolean successfulRead = false;
        try {
            inputStream = new FileInputStream(new File(filePath));
            byte[] buffer = new byte[1024];
            int read;
            while ((read = inputStream.read(buffer)) != -1) {
                fileContent.append(new String(buffer, 0, read));
            }
            successfulRead = true;
        } catch (FileNotFoundException e) {
            displayError(TAG, "transcriptedSearch file = " + filePath + " not found\n" + e.getMessage());
        } catch (IOException e) {
            displayError(TAG, "transcriptedSearch IOException\n" + e.getMessage());
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    Log.e(TAG, "transcriptedSearch IOException while closing : " + e.getMessage());
                }
            }
        }

        if (successfulRead) {
            requestSearch(fileContent.toString());
        }
    }

    private void getPhonetics() {
        IUserDataService userDataService = new IUserDataService();
        if (!mServiceManager.getUserDataService(userDataService).isSuccessful()) {
            displayError(TAG, "getPhonetics failed because getUserDataService was not successful");
            return;
        }

        VectorSuperCategory superCategories = new VectorSuperCategory();
        userDataService.getSuperCategories(superCategories);

        StringBuilder msg = new StringBuilder("getPhonetics called: \n");
        msg.append("\nPrinting SuperCategory phonetics\n");
        for (int i = 0; i < superCategories.size(); i++) {
            SuperCategory superCategory = superCategories.at(i);
            Phonetic phonetic = new Phonetic();
            superCategory.getPhonetics(phonetic);
            if (!phonetic.isNull()) {
                VectorSampa sampaList = new VectorSampa();
                phonetic.getAllSampas(sampaList);

                if (sampaList.size() == 0) {
                    msg.append("SuperCategory ID = ")
                            .append(superCategory.guid())
                            .append(", SuperCategory Name = ")
                            .append(superCategory.name())
                            .append(", SuperCategory Short Name = ")
                            .append(superCategory.shortName())
                            .append(" does not have phonetics\n");
                }
                for (int j = 0; j < sampaList.size(); j++) {
                    Sampa sampa = sampaList.at(j);
                    msg.append("SuperCategory ID = ")
                            .append(superCategory.guid())
                            .append(", SuperCategory Name = ")
                            .append(superCategory.name())
                            .append(", SuperCategory Short Name = ")
                            .append(superCategory.shortName())
                            .append(", Phonetics language = ")
                            .append(sampa.languageStr())
                            .append(", Phonetics sampa = ")
                            .append(sampa.pronunciation())
                            .append("\n");
                }
            } else {
                msg.append("SuperCategory ID = ")
                        .append(superCategory.guid())
                        .append(", SuperCategory Name = ")
                        .append(superCategory.name())
                        .append(", SuperCategory Short Name = ")
                        .append(superCategory.shortName())
                        .append(", cannot retrieve phonetics\n");
            }
        }

        msg.append("\nPrinting Category phonetics\n");
        for (int i = 0; i < superCategories.size(); i++) {
            SuperCategory superCategory = superCategories.at(i);
            VectorCategory vectorCategory = new VectorCategory();
            superCategory.getCategories(vectorCategory);

            for (int j = 0; j < vectorCategory.size(); j++) {
                Category category = vectorCategory.at(j);
                Phonetic phonetic = new Phonetic();
                category.getPhonetics(phonetic);
                if (!phonetic.isNull()) {
                    VectorSampa sampaList = new VectorSampa();
                    phonetic.getAllSampas(sampaList);

                    if (sampaList.size() == 0) {
                        msg.append("Category ID = ")
                                .append(category.guid())
                                .append(", Category Name = ")
                                .append(category.name())
                                .append(", SuperCategory Short Name = ")
                                .append(superCategory.shortName())
                                .append(" does not have phonetics\n");
                    }
                    for (int k = 0; k < sampaList.size(); k++) {
                        Sampa sampa = sampaList.at(k);
                        msg.append("Category ID = ")
                                .append(category.guid())
                                .append(", Category Name = ")
                                .append(category.name())
                                .append(", SuperCategory Short Name = ")
                                .append(superCategory.shortName())
                                .append(", Phonetics language = ")
                                .append(sampa.languageStr())
                                .append(", Phonetics sampa = ")
                                .append(sampa.pronunciation())
                                .append("\n");
                    }
                } else {
                    msg.append("Category ID = ")
                            .append(category.guid())
                            .append(", Category Name = ")
                            .append(category.name())
                            .append(", SuperCategory Short Name = ")
                            .append(superCategory.shortName())
                            .append(", cannot retrieve phonetics\n");
                }
            }
        }

        msg.append("\nPrinting Channel phonetics\n");
        VectorLiveChannel vectorLiveChannel = new VectorLiveChannel();
        userDataService.getChannels(vectorLiveChannel);
        for(int i = 0; i < vectorLiveChannel.size(); i++) {
            LiveChannel channel = vectorLiveChannel.at(i);
            Phonetic phonetic = new Phonetic();
            Status phoneticChannelStatus = channel.getPhonetics(phonetic);
            if (!phonetic.isNull()) {
                VectorSampa sampaList = new VectorSampa();
                phonetic.getAllSampas(sampaList);

                if (sampaList.size() == 0) {
                    msg.append("Channel number = ")
                            .append(channel.channelNumber())
                            .append(" does not have phonetics\n");
                }
                for (int j = 0; j < sampaList.size(); j++) {
                    Sampa sampa = sampaList.at(j);
                    msg.append("Channel number = ")
                            .append(channel.channelNumber())
                            .append(", Phonetics language = ")
                            .append(sampa.languageStr())
                            .append(", Phonetics sampa = ")
                            .append(sampa.pronunciation())
                            .append("\n");
                }
            } else {
                msg.append("Channel number = ")
                        .append(channel.channelNumber())
                        .append(", cannot retrieve phonetics\n");
            }
        }
        displaySuccess(msg.toString());
    }

    public void showListeningHistoryMenu() {
        final String[] items = new String[] {
                "Print Listening History",
                "Clear Listening History"};
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setTitle("Listening History")
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int item) {
                        if (item == 0) {
                            ListeningHistoryUtil.getInstance(mServiceManager, MainActivity.this).printListeningHistory();
                        } else if (item == 1) {
                            ListeningHistoryUtil.getInstance(mServiceManager, MainActivity.this).clearListeningHistory();
                        }
                    }
                });

        builder.show();
    }

    public void showArtistRadioMenu() {
        final String[] items = new String[] {
                "Tune to Artist Radio Channel",
                "Check if Artist Radio is favorite",
                "Remove Artist Radio",
                "Toggle Thumbs Up",
                "Toggle Thumbs Down"};
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setTitle("Artist Radio Menu")
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int item) {
                        if (item == 0) {
                            ArtistRadioUtil.getInstance(mServiceManager, MainActivity.this)
                                    .createArtistRadioStationsDialog(MainActivity.this, (item12, vectorArtistRadioChannel) -> {
                                        updateAutoPlay();
                                        ControlsUtil.tune(mServiceManager, vectorArtistRadioChannel.at(item12));
                                        appendInfo("Successfully tuned to " + vectorArtistRadioChannel.at(item12).getName());
                                        vectorArtistRadioChannel.status();
                                    });
                        } else if(item == 1){
                            ArtistRadioUtil.getInstance(mServiceManager, MainActivity.this)
                                    .createArtistRadioStationsDialog(MainActivity.this,
                                            (item1, vectorArtistRadioChannel) -> {
                                        ArtistRadioUtil.isFavorite(vectorArtistRadioChannel.at(item1), MainActivity.this);
                                    });
                        }
                        else if (item == 2) {
                            ArtistRadioUtil.getInstance(mServiceManager, MainActivity.this)
                                    .createArtistRadioStationsDialog(MainActivity.this, new EmmaBiConsumer<Integer, VectorArtistRadioChannel>() {
                                @Override
                                public void accept(Integer item, VectorArtistRadioChannel vectorArtistRadioChannel) {
                                    IUserDataService userDataService = ServiceUtil.getUserDataService();
                                    if(userDataService == null) {
                                        displayError(TAG, "Failed to remove Artist Radio Channel");
                                        return;
                                    }
                                    ArtistRadioChannel artistRadioChannel = new ArtistRadioChannel(vectorArtistRadioChannel.at(item));
                                    vectorArtistRadioChannel.status();
                                    ArtistRadioContent artistRadioContent = new ArtistRadioContent() {
                                        @Override
                                        public void onResult() {
                                            this.swigTakeOwnership();
                                            super.onResult();

                                            boolean status = (this.status() == AsyncStatus.OK) ? true : false;
                                            if (!status) {
                                                displayError(TAG, "Failed to remove Artist Radio Channel");
                                                //update dialog and dismiss, or just update text
                                                return;
                                            }
                                            ArtistRadioUtil.getInstance(mServiceManager, MainActivity.this).printArtistRadioChannels(this);
                                        }
                                    };
                                    artistRadioContent.swigReleaseOwnership();
                                    userDataService.removeArtistRadioChannelAsync(artistRadioChannel, artistRadioContent);
                                }
                            });
                        } else if (item == 3) {
                            //get current playing item and if artist radio, thumbs up
                            toggleArtistRadioThumbs(true);
                        } else if (item == 4) {
                            //get current playing item and if artist radio, thumbs down
                            toggleArtistRadioThumbs(false);
                        }
                    }
                });

        builder.show();
    }

    public void toggleArtistRadioThumbs(boolean thumbsUp) {
        final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return;
        }
        NowPlayingArtistRadioInformation nowPlayingArtistRadioInformation = new NowPlayingArtistRadioInformation();
        if (!audioPlayerService.getNowPlayingArtistRadioInformation(nowPlayingArtistRadioInformation).isSuccessful()) {
            //display error
            displayError(TAG, "Failed to get nowPlayingArtistRadioInformation");
        }

        ArtistRadioTrack artistRadioTrack = new ArtistRadioTrack();
        if (nowPlayingArtistRadioInformation.getArtistRadioTrack(artistRadioTrack) != Status.OK) {
            //display error
            displayError(TAG, "Failed to get artistRadioTrack");
        }

        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }

        ArtistRadioTrack.AffinityType thumbStatus;
        ArtistRadioTrack.AffinityType currentThumbStatus;
        if (thumbsUp) {
            currentThumbStatus = ArtistRadioTrack.AffinityType.LIKE;
        } else {
            currentThumbStatus = ArtistRadioTrack.AffinityType.DISLIKE;
        }

        if (artistRadioTrack.getAffinity().get() != currentThumbStatus) {
            thumbStatus = currentThumbStatus;
        } else {
            thumbStatus = ArtistRadioTrack.AffinityType.NEUTRAL;
        }

        if (userDataService.setTrackAffinity(artistRadioTrack, new AffinityTypeType(thumbStatus)).isSuccessful()){
            displaySuccess("Toggled affinity to " + ArtistRadioUtil.getAffinityAsString(thumbStatus));
        } else {
            displayError(TAG, "Failed to toggle artistRadioTrack affinity");
        }
    }

    // Man this class is gigantic and needs some love
    // I second this notion.
    private PermissionsChecker.PermissionsFuture permissionsFuture = null;
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        switch (requestCode) {
            case PermissionsChecker.PERMISSIONS_ALL: {
                if(grantResults.length <= 0) {
                    // If request is cancelled, the result arrays are empty.
                    if(permissionsFuture != null) {
                        for(int i = 0; i < permissions.length; i++) {
                            permissionsFuture.resultUpdated(permissions[i], PermissionsChecker.PermissionsResult.CANCELLED);
                        }
                    }
                }
                else {
                    if(permissionsFuture != null) {
                        for(int i = 0; i < permissions.length; i++) {
                            permissionsFuture.resultUpdated(permissions[i], grantResults[i] == PackageManager.PERMISSION_GRANTED ? PermissionsChecker.PermissionsResult.GRANTED : PermissionsChecker.PermissionsResult.DENIED);
                        }
                    }
                }
            }
        }

        permissionsFuture = null;
    }

    void cleanSatCycleFiles() {
        String msg = "Cleaning Sat Cycle files...";
        appendInfo(msg);
        Log.d(TAG, msg);

        ISatSystemService satSystemService = ServiceUtil.getSatSystemService();
        if (satSystemService == null) {
            msg = "satSystemService is null";
            appendInfo(msg);
            Log.d(TAG, msg);
            return;
        }

        new Thread() {
            @Override
            public void run() {
                StatusCode result = satSystemService.cleanCycleFiles();
                String resultMsg = result.isSuccessful()
                        ? "Cycle files have been cleaned successfully"
                        : "Error during Cleaning Cycle Files" + ", status code = " + result.getMStatusCode();
                Log.d(TAG, resultMsg);
                runOnUiThread(() -> appendInfo(resultMsg));
            }
        }.start();
    }

    @Override
    public void displaySuperCategoryDialog(SuperCategory superCategory) {
        VectorCategory categories = new VectorCategory();
        if (superCategory.getCategories(categories) != Status.OK) {
            appendError(TAG, "Could not get categories from SuperCategory");
            return;
        }

        // Set up dialog view on the UI thread.
        runOnUiThread(() -> {
            View categoryView = getLayoutInflater().inflate(R.layout.supercategory_dialog, null);

            final RecyclerView categoryRecyclerView = categoryView.findViewById(R.id.supercategory_dialog_rv);

            // We create here and show later. We want to have a reference to the alert dialog for our click listener
            AlertDialog alertDialog = new AlertDialog.Builder(MainActivity.this)
                    .setView(categoryView)
                    .create();

            CategoryAdapter categoryAdapter = new CategoryAdapter(categories, (Category category) -> {
                // We want to close our category view and open up the channel view
                alertDialog.dismiss();
                displayCategoryDialog(category);
            });
            categoryRecyclerView.setAdapter(categoryAdapter);

            alertDialog.show();
            // If we don't invalidate the view, then the elements get loaded in a funny state
            categoryRecyclerView.invalidate();
        });
    }

    @Override
    public void displayCategoryDialog(Category category) {
        VectorLiveChannel channels = new VectorLiveChannel();
        if (category.getChannels(channels) != Status.OK) {
            appendError(TAG, "Could not get channels from Category");
            return;
        }

        runOnUiThread(() -> {
            // Set up dialog view on the UI thread.
            runOnUiThread(() -> {
                View channelView = getLayoutInflater().inflate(R.layout.category_dialog, null);

                final RecyclerView channelRecyclerView = channelView.findViewById(R.id.category_dialog_rv);

                // We create here and show later. We want to have a reference to the alert dialog for our click listener
                AlertDialog alertDialog = new AlertDialog.Builder(MainActivity.this)
                        .setView(channelView)
                        .create();

                ChannelAdapter channelAdapter = new ChannelAdapter(channels, (LiveChannel channel) -> {
                    // We want to close our channel view and tune to the channel
                    alertDialog.dismiss();
                    ControlsUtil.tuneToChannel(getServiceManager (), (int) channel.channelNumber());
                });
                channelRecyclerView.setAdapter(channelAdapter);

                alertDialog.show();
                // If we don't invalidate the view, then the elements get loaded in a funny state
                channelRecyclerView.invalidate();
            });
        });
    }
}
