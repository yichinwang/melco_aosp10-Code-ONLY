/**
 * @file        PersonalAccountManager.java
 * @brief       This class handle all actions related to personal account management.
 *              This includes account creation , deletion , editing and reordering.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anila.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.ACCOUNT_DATA;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.ACCOUNT_ORDER;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.ACCOUNT_PREFERENCE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.ACCOUNT_TABLE_EMPTY;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.ACCOUNT_TABLE_ONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.ACCOUNT_TABLE_TWO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.ACTIVE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.ACTIVE_ACCOUNT_LAST_INDEX;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.ACTIVE_HISTORY;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.ALL_PROFILE_SCREEN;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.AVATAR_BACKGROUND_COLOR;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.AVATAR_RAW_FILE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.AVATAR_SHAPE_KEY;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.AVATAR_TEXT_COLOR;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CHANGE_ACCOUNT_MEMORY_SEAT;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CLEAR_MAP_FAILURE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CLEAR_MAP_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CLEAR_PERSONAL_DATA_REQ;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CLOSE_SQUARE_BRACKET;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COMMA_WITH_SPACE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CONNECTED_PROFILE_MODULE_SIRIUSXM;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CONNECTED_PROFILE_MODULE_VEHICLE_SERVICE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CloudData.CLOUD_DOWNLOAD_SYNC_TYPE_KEY;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CloudData.CLOUD_UPLOAD_SYNC_TYPE_KEY;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CloudDataErrorTypes.SET_DOWNLOAD_SYNC_ERROR;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CloudDataErrorTypes.SET_PROFILE_LOCKED;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CloudDataErrorTypes.SET_PROFILE_UNLOCKED;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CloudDataErrorTypes.SET_UPLOAD_SYNC_ERROR;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_FIVE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_SEVEN;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_SIX;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_THREE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_TWO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ZERO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DB_FAILURE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_ACCOUNT_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_ACCOUNT_NAME;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_ACTIVE_ACCOUNT;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_ACTIVE_SECOND_ACCOUNT;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_AVATAR;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_AVATAR_TWO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_MEMORY_SEAT;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_POP_UP_SIZE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_PROFILE_COUNT_ONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_PROFILE_COUNT_TWO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_PROFILE_COUNT_ZERO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_SECOND_ACCOUNT_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_SECOND_ACCOUNT_NAME;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DELAY_BEFORE_WELCOME_POPUP;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DRIVER_ONE_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DRIVER_TWO_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.EDIT_PROFILE_SCREEN;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.EMPTY_STRING;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.INVALID_ACCOUNT_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.INVALID_DATA_VALUE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.INVALID_EVENT_STATUS;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.IN_ACTIVE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.KEY_EVENT_NOTIFICATION;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODEL_YEAR_DT25;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_MEDIA;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_RADIO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_SECOND_PARTY_APP;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_VEHICLE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.OPEN_SQUARE_BRACKET;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.OPERATION_FALSE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.OPERATION_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.OPERATION_TRUE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.OTHER_FUNCTION;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.PRIVATE_MODE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.PROFILE_1;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.PROFILE_2;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.PROFILE_3;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.PROFILE_4;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.PROFILE_5;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.PROFILE_6;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.PROFILE_SAVE_RECALL;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.RADIO_DELETE_REQUEST;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.RADIO_PROFILE_REQUEST;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.RESTORE_DEFAULT_SETTING_REQ;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.SELECTED_FALSE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.SELECTED_TRUE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.STARTING_INDEX_ACCOUNT_LIST;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.STARTING_INDEX_ACCOUNT_ORDER;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.STARTING_INDEX_ONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.STARTING_INDEX_ZERO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.SXM_KEY;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TAG;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TAG_BACKGROUND;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TAG_FOREGROUND;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TAG_ICON;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TAG_NAME;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TAG_SMALL;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TAG_TEXT;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TAG_TYPE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TAG_VALET_ICON_TEXT;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TAG_VALUE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TIME_OUT_FOR_CLOUD_DATA;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TIME_REMAINING;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TIME_REMAINING_DEF_VALUE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.VALUE_PROFILE_ID_VALET_MODE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.WL_ACCOUNT_ONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.WL_ACCOUNT_TWO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.WL_ACCOUNT_ZERO;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.CONNECTED_ACCOUNT;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.COUNTRY_CODE_HONG_KONG;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.CUSTOM_ACCOUNT;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.DEFAULT_ACCOUNT;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.DEFAULT_COUNTRY_CODE;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.DEFAULT_DRIVER;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.DEFAULT_MEMORY_SEAT_PROXI_VALUE;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.DEFAULT_NAME;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.DEFAULT_SECOND_DRIVER;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.DEFAULT_SECOND_NAME;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.LOCAL_ACCOUNT;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.SaveModuleValues.FOR_DEALER_MODE;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.SaveModuleValues.FROM_ADD_ACCOUNT;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.SaveModuleValues.FROM_CLOUD;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.SaveModuleValues.MANAGER_CLASS;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.TUTORIAL_COMPLETED;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.TUTORIAL_NOT_COMPLETED;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.VALET_ACCOUNT;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.VALET_MODE_ACTIVE;

import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.ArrayMap;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.R;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountCpuCommands;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm.IPersonalAccountCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm.PersonalAccountCpuCommManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm.PersonalAccountITimer;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm.PersonalAccountTimerHandler;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.database.PersonalAccountDatabase;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.database.PersonalAccountModuleInfo;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.database.PersonalAccountProviderManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.ddcontrols.DriverDistractionManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.ddcontrols.PersonalAccountAudioModeManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.featuresetservice.PersonalAccountFssManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.ipcmanager.PersonalAccountIpcManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.preference.PersonalAccountPreference;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.seondpartyapp.CloudStatusDataClass;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.seondpartyapp.PersonalAccountSecondPartyAppUtility;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub.IPersonalAccountBroadcastInterface;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.settings.protection.SettingsProtector;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountConnectedProfileListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountVehicleListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.FCAProfile;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountCloudListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountDealerModeListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountEnggModeListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.OperationStatus;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ConcurrentHashMap;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;


/**
 * @brief PersonalAccountManager handle all actions related to personal account management.
 *        This includes account creation , deletion , editing and reordering.
 */

public class PersonalAccountManager implements DriverDistractionManager.IDriverDistractionListener,
        IPersonalAccountCpuComServiceListener, StatusBarSupport.OnHMIVisibilityChangedListener, PersonalAccountITimer {

    /**
     * Constant to indicate valet mode resource id
     */
    private static final String VALET_MODE_RESOURCE_ID = "ic_profile_locked_100";
    /**
     * Constant to indicate valet mode resource id
     */
    private static final String PROFILE_SWITCH_STATUS = "profile_switch_status";
    /**
     * Constant to indicate valet mode resource id
     */
    private static final String ACTIVE_PROFILE = "active_profile";

    /**
     * Constant to indicate valet mode resource id
     */
    private static final String CURRENT_ACTIVE_PROFILE = "current_active_profile";

    /**
     * Constant to indicate valet mode account id
     */
    private static final int VALET_MODE_ID = 6;

    /**
     * Constant to indicate max size of personal account database.
     */
    private static final int DB_MAX_SIZE = 5;

    /**
     * Maximum retry count for clear or restore.
     */
    private static final int CLEAR_RESTORE_RETRY_MAX_COUNT = 3;

    /**
     * Constant to indicate user preference to keep current account settings.
     */
    private static final int ACCOUNT_KEEP_CURRENT_PREFERENCE = 1;

    /**
     * Constant to denote account id increment by one
     */
    private static final int INCREMENT_ACCOUNT_ID_BY_ONE = 1;

    /**
     * Constant to indicate zero length
     */
    private static final int ZERO_LENGTH = 0;

    /**
     * Constant to indicate no active account
     */
    private static final int NO_ACTIVE_ACCOUNT = 0;

    /**
     * Constant to indicate first index item
     */
    private static final int FIRST_ITEM_INDEX = 0;

    /**
     * Constant to indicate receiver flag for personal account
     */
    private static final int FLAG_PA = 0;

    /**
     * Variable to store letter size
     */
    private static final int LETTER_SIZE = 100;

    /**
     * Variable to store height of color bitmap
     */
    private static final int COLOR_BITMAP_HEIGHT = 200;

    /**
     * Variable to indicate feature id of TBM_PRESENCE.
     */
    private static final int TBM_PRESENCE_FEATURE_ID = 0x0010014;

    /**
     * Variable to store width of color bitmap
     */
    private static final int COLOR_BITMAP_WIDTH = 200;

    /**
     * Variable to store height of avatar bitmap
     */
    private static final int BITMAP_HEIGHT = 100;

    /**
     * Variable to store width of avatar bitmap
     */
    private static final int BITMAP_WIDTH = 100;

    /**
     * Constant to hold value two
     */
    private static final int CONSTANT_TWO = 2;

    /**
     * Constant to set left bound
     */
    private static final int LEFT_BOUND = 0;

    /**
     * Constant to set right bound
     */
    private static final int RIGHT_BOUND = 100;

    /**
     * Constant to set top bound
     */
    private static final int TOP_BOUND = 0;

    /**
     * Constant to set bottom bound
     */
    private static final int BOTTOM_BOUND = 100;

    /**
     * Constant to notify editor error.
     */
    private static final String EDITOR_IS_NULL = "editor is null.";

    /**
     * Constant to notify the vehicle model.
     */
    private static final String VEHICLE_MODEL = "Vehicle Model : [ %d ]";

    /**
     * Constant to notify account data error.
     */
    private static final String PERSONAL_ACCOUNT_DATA_IS_NULL = "personalAccountData is null";

    /**
     * Constant to denote CAN_NODE_35 Present
     */
    private static final int CAN_NODE_35_PRESENT = 1;

    /**
     * Member variable for keeping the instance of PersonalAccountManager.
     */
    private static PersonalAccountManager sPersonalAccountManager = null;

    /**
     * Instance of LogUtility.
     */
    private static LogUtility sLogUtility = LogUtility
            .getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);

    /**
     * Member variable for keeping the instance of PersonalAccountData.
     */
    private PersonalAccountData mCurrentActiveProfile;

    /**
     * mCallbacks is an instance of RemoteCallbackList.
     */
    private final RemoteCallbackList<IPersonalAccountListener> mCallbacks = new RemoteCallbackList<>();

    /**
     * mEnggCallbacks is an instance of RemoteCallbackList.
     */
    private final RemoteCallbackList<IPersonalAccountEnggModeListener> mEnggCallbacks = new
            RemoteCallbackList<>();

    /**
     * mDealerCallbacks is an instance of RemoteCallbackList.
     */
    private final RemoteCallbackList<IPersonalAccountDealerModeListener> mDealerCallbacks = new
            RemoteCallbackList<>();

    /**
     * mCloudCallbacks is an instance of RemoteCallbackList.
     */
    private final RemoteCallbackList<IPersonalAccountCloudListener> mCloudCallbacks = new
            RemoteCallbackList<>();

    /**
     * mVehicleCallbacks is an instance of RemoteCallbackList.
     */
    private final RemoteCallbackList<IPersonalAccountVehicleListener> mVehicleCallbacks = new
            RemoteCallbackList<>();

    /**
     * mConnectedProfileCallbacks is an instance of RemoteCallbackList.
     */
    private final RemoteCallbackList<IPersonalAccountConnectedProfileListener> mConnectedProfileCallbacks = new
            RemoteCallbackList<>();

    /**
     * Member variable to store instance of PersonalAccountAudioModeManager
     */
    private final PersonalAccountAudioModeManager mPersonalAccountAudioModeManager
            = PersonalAccountAudioModeManager.getInstance();
    /**
     * Member variable to store instance of VehicleConfigManager
     */
    private final PersonalAccountVehicleConfigManager mVehicleConfigManager
            = PersonalAccountVehicleConfigManager.getInstance();

    /**
     * Personal Account preference
     */
    private PersonalAccountPreference mPersonalAccountPreference;

    /**
     * Instance of PersonalAccountSecondPartyAppUtility
     */
    private PersonalAccountSecondPartyAppUtility mPersonalAccountSecondPartyAppUtility;

    /**
     * Application context.
     */
    private Context mContext;

    /**
     * Variable to store timer running status
     */
    private int mTimerRunningStatus = PersonalAccountConstants.TIMER_STOPPED;

    /**
     * Constant to account switch for personal account
     */
    private int mAccountSwitchStatus  = PersonalAccountConstants.ACCOUNT_SWITCH_COMPLETED;

    /**
     * Variable to indicate timer remaining
     */
    private long mTimerRemaining = 1800000;

    /**
     * Variable to indicate timer remaining
     */
    private long mTimerInterval = 1000;

    /**
     * Constant to denote personal account initialisation status.
     */
    private boolean mPersonalAccountInitialised = false;

    /**
     * Constant to denote personal account initialisation status.
     */
    private boolean mIsClearOrRestoreRequest = false;

    /**
     * Variable to store cloud availability status
     */
    private boolean mCloudAvailability = false;

    /**
     * Member variable for keeping the instance of Messenger.
     */
    private final Messenger mAppManagerMessenger = new Messenger(new AppManagerResponseHandler());

    /**
     * Constant to denote profile switch status.
     */
    private boolean mIsProfileSwitched = false;

    /**
     * Constant to denote personal account initialisation status.
     */
    private boolean mHmiShowWelcomePopup = false;

    /**
     * Constant to denote cloud connection status.
     */
    private boolean mCloudConnectionStatus = false;

    /**
     * Variable to store active account history.
     */
    private LinkedList<Integer> mActiveAccountHistory = new LinkedList<>();

    /**
     * Variable to keep account order.
     */
    private List<String> mAccountOrder = new ArrayList<>();

    /**
     * Instance of SQLiteDatabase
     */
    private SQLiteDatabase mSqLiteDatabase;

    /**
     * Variable defines instance of PersonalAccountDatabase Class.
     */
    private PersonalAccountDatabase mPersonalAccountDatabaseInstance = null;

    /**
     * Instance of shared preference.
     */
    private SharedPreferences mSharedPreferences;

    /**
     * Constant to indicate id of last deleted personal account.
     */
    private int mLastDeletedAccountId;

    /**
     * Constant to indicate id of last deleted personal account.
     */
    private int mLastActiveAccountId;

    /**
     * Constant to indicate valet mode is activated or not
     */
    private int mValetModeStatus = PersonalAccountConstants.VALET_MODE_NOT_ACTIVE;

    /**
     * Member variable to store instance of DriverDistractionManager.
     */
    private DriverDistractionManager mDriverDistractionManager;

    /**
     * Instance of IPersonalAccountBroadcastInterface for broadcasting the Personal account changes to other apps
     */
    private IPersonalAccountBroadcastInterface mBroadcastListener;

    /**
     * Instance of PersonalAccountTimerHandler.
     */
    private PersonalAccountTimerHandler mPersonalAccountTimerHandler;

    /**
     * Instance of Integer value for identifying memory recall from which screen.
     */
    private int mInitiatedMemoryRecallingScreen;

    /**
     * Instance of Integer value for initiatedMemoryRecallAccountId.
     */
    private int mInitiatedMemoryRecallAccountId;

    /**
     * Constant to denote profile change from init
     */
    private boolean mProfileChangeFromInit = OPERATION_FALSE;

    /**
     * Constant to denote profile switch
     */
    private boolean mProfileSwitch = OPERATION_FALSE;

    /**
     * Instance of Integer value for initiatedMemoryRecall memory seat number.
     */
    private int mInitiatedMemoryRecallMemorySeatNumber;

    /**
     * String values to denote account active history and order.
     */
    private String mAccountActiveHistory;

    /**
     * String value to denote sorted account order
     */
    private String mSortedAccountOrder;

    /**
     * String value to denote mVehicleConfigManagerInstanceStatus
     */
    private String mVehicleConfigManagerInstanceStatus = "mVehicleConfigManager instance is null";

    /**
     * String value to denote mBroadCastExceptionValue
     */
    private String mBroadCastExceptionValue = "broadcast exception";

    /**
     * String value to denote mAccountStatusValue
     */
    private String mAccountStatusValue = "accountStatus:";

    /**
     * String value to denote sorted account order
     */
    private int mDefaultTextLanguage = PersonalAccountServiceConstants.INVALID_LANG_ID;

    /**
     * String value to denote current text language set
     */
    private int mCurrentTextLanguageSet = PersonalAccountServiceConstants.INVALID_LANG_ID;

    /**
     * String value to denote sorted account order
     */
    private int mDefaultVoiceLanguage = PersonalAccountServiceConstants.INVALID_LANG_ID;

    /**
     * Int value to denote sorted account order
     */
    private int mDefaultClusterLanguage = PersonalAccountServiceConstants.INVALID_LANG_ID;

    /**
     * Int value to denote sorted account order
     */
    private int mAdditionalLangId = PersonalAccountServiceConstants.INVALID_LANG_ID;

    /**
     * List of additional language id
     */
    private List<Integer> mAdditionalLangIdList = new ArrayList<>();

    /**
     * int value to denote Pnet lang id
     */
    private int mDefaultTextLanguagePnet = PersonalAccountServiceConstants.INVALID_LANG_ID;



    /**
     * integer Array value to denote sorted account order
     */
    private int[] mDefaultTextLanguageSet = new int[0];

    /**
     * integer Array value to denote sorted account order
     */
    private int[] mDefaultVoiceLanguageSet = new int[0];

    /**
     * integer Array value to denote sorted account order
     */
    private int[] mDefaultClusterLanguageSet = new int[0];

    /**
     * integer Array value to denote sorted account order
     */
    private int[] mAdditionalLanguageSet = new int[1];

    /**
     * integer Array value to denote Pnet language id
     */
    private int[] mDefaultTextLanguageSetPnet = new int[0];

    /**
     * Variable to store sirius xm profile name
     */
    private String mSiriusXmProfileKey;

    /**
     * Variable to store current Profile Memory Seat Position
     */
    private int mCurrentProfileMemorySeatPosition = 0;

    /**
     * Variable to store ProfileSaveRecallValueFlag
     */
    private int mProfileSaveRecallValue = 0;
    /**
     * Variable to store ClearPersonalDataReqFlag
     */
    private int mClearPersonalDataReqFlag = 0;

    /**
     * 10s timer for Non-reception staus for Clear personal datat and restore settings.
     */
    private int mRetryClearRestoreTimer = 10000;

    /**
     * Variable to check the clear or restore retry count.
     */
    private int mRetryClearRestoreCount = 0;

    /**
     * Variable holds the last requested operation clear or restore.
     */
    private int mClearRestoreLastOperationType = INVALID_DATA_VALUE;

    /**
     * Variable to store RestoreDefaultSettingReq
     */
    private int mRestoreDefaultSettingReq = 0;

    /**
     * Contant for onAppStop status
     */
    private boolean mOnAppStopStatus = false;

    /**
     * Variable to store driver1 selected status
     */
    private int mDriverOneSelectedStatus;
    /**
     * Variable to store driver2 selected status
     */
    private int mDriverTwoSelectedStatus;
    /**
     * Variable to store default active driver after clear personal data in WL
     */
    private int mAccountIdInWlAfterClearPersonalData = DEFAULT_ACCOUNT_ID;

    /**
     * Variable to store default active driver after clear personal data in WL
     */
    private int mProfilePreference = PersonalAccountListenerConstants.ProfileChangePreference
            .ACCOUNT_CHANGED_VIA_OTHER_OPERATION;


    /**
     *  Variable to store Telematic Feature Available
     */
    private boolean mIsTelematicFeatureAvailable = false;

    /**
     *  Variable to hmi connected with service
     */
    private boolean mIsHmiConnected = false;

    /**
     * Variable to store mVehicleModel
     */
    private int mVehicleModel = -1;


    /**
     * Variable to store count of other module for cloud notification
     */
    private int mCloudModuleCount = DATA_VALUE_ZERO;

    /**
     * Variable to store success count of total module
     */
    private int mNotifyCloudCounter = DATA_VALUE_ZERO;

    /**
     * Variable to store notify key value change call occurred
     */
    private boolean mIsNotifyKeyValueCallCompleted = false;

    /**
     * Variable to store cloud timer status
     */
    private int mIsCloudTimerRunning = DATA_VALUE_ZERO;

    /**
     * Variable to store no of notify key value success call occurred
     */
    private int mCloudSuccessCount = DATA_VALUE_ZERO;

    /**
     * @brief Timer for cloud download timeout
     */
    private Timer mCloudDataTimer = null;

    /**
     * @brief Hashmap to store cloud status and module id
     */
    private ConcurrentHashMap<Integer, CloudStatusDataClass> mCloudStatusMap = new ConcurrentHashMap<>();

    /**
     * Handler variable to implement ThemeMode logic during profileSwitch.
     */
    private Handler mThemeModeHandler;

    /**
     * Member to hold runnable reference for ThemeMode Settings.
     */
    private Runnable mThemeModeRunnable;

    /**
     * @brief Method for count down timer for incorrect value
     */
    private CountDownTimer mCountDownTimer = new CountDownTimer(mTimerRemaining, mTimerInterval) {

        /**
         * Callback fired on regular interval.
         * @param millisUntilFinished The amount of time until finished.
         */
        @Override
        public void onTick(long millisUntilFinished) {
            mTimerRemaining = millisUntilFinished;
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_COUNTDOWN_ON_TICK_TIME_REMAINING,
                    ((int) mTimerRemaining));
            mSharedPreferences = mContext.getSharedPreferences(ACCOUNT_PREFERENCE, PRIVATE_MODE);
            if (mSharedPreferences != null) {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_COUNTDOWN_ON_TICK_SHARED_PREF_NOT_NULL);
                SharedPreferences.Editor editor = mSharedPreferences.edit();
                if (editor != null) {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_COUNTDOWN_ON_TICK_SHARED_EDITOR_NOT_NULL);
                    editor.putLong(PersonalAccountServiceConstants.TIME_REMAINING, mTimerRemaining);
                    editor.apply();
                } else {
                    sLogUtility.error(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_COUNTDOWN_ON_TICK_SHARED_EDITOR_NULL);
                }
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_COUNTDOWN_ON_TICK_SHARED_PREF_NULL);
            }
        }

        /**
         * Callback fired when the time is up.
         */
        @Override
        public void onFinish() {
            mTimerRemaining = PersonalAccountConstants.TIMER_STOPPED;
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_COUNTDOWN_ON_FINISH_TIME_REMAINING,
                    ((int) mTimerRemaining));
            mSharedPreferences = mContext.getSharedPreferences(ACCOUNT_PREFERENCE, PRIVATE_MODE);
            if (mSharedPreferences != null) {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_COUNTDOWN_ON_FINISH_SHARED_PREF_NULL);
                SharedPreferences.Editor editor = mSharedPreferences.edit();
                if (editor != null) {
                    mTimerRunningStatus = PersonalAccountConstants.TIMER_STOPPED;
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_COUNTDOWN_ON_FINISH_SHARED_EDITOR_NOT_NULL);
                    editor.putLong(PersonalAccountServiceConstants.TIME_REMAINING, mTimerRemaining);
                    editor.apply();
                } else {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_COUNTDOWN_ON_FINISH_SHARED_EDITOR_NULL);
                }
            } else {
                sLogUtility.error(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_COUNTDOWN_ON_FINISH_SHARED_PREF_NOT_NULL);
            }

        }
    };

    /**
     * @brief Default constructor.
     */
    private PersonalAccountManager() {
        if (mThemeModeHandler == null) {
            mThemeModeHandler = new Handler(Looper.getMainLooper());
        }
        if (mThemeModeRunnable == null) {
            mThemeModeRunnable = () -> {
                PersonalAccountData personalAccountData = getActiveAccount();
                mAccountSwitchStatus = PersonalAccountConstants.ACCOUNT_SWITCH_COMPLETED;
                notifyProfilePropertyChange(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_LOADED,
                        PersonalAccountServiceConstants.INVALID_VALUE,
                        Objects.requireNonNull(personalAccountData).getId());
            };
        }
    }

    /**
     * @brief Method to return object for singleton class.
     * @return PersonalAccountManager : Class object.
     */
    public static PersonalAccountManager getAccountManagerInstance() {
        if (sPersonalAccountManager == null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_ACCOUNT_MANAGER_INSTANCE_NULL);
            sPersonalAccountManager = new PersonalAccountManager();
        }
        return sPersonalAccountManager;
    }

    /**
     * @brief To send broadcast intent to personal account application.
     * @param context : object of Context
     * @param intentObj : object of Intent
     */
    public static void sendBroadcastIntent(Context context, Intent intentObj) {
        PackageManager packageManager = context.getPackageManager();
        if (packageManager != null) {
            List<ResolveInfo> matches = packageManager.queryBroadcastReceivers(intentObj, FLAG_PA);
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SEND_BROADCAST_INTENT,
                    intentObj.getAction());
            for (ResolveInfo resolveInfo : matches) {
                Intent intent = new Intent(intentObj);
                ComponentName componentName = new ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);

                intent.setComponent(componentName);
                context.sendBroadcast(intent, PersonalAccountConstants.PERSONAL_ACCOUNT_PERMISSIONS);
            }
        }
    }

    /**
     * Method to set mOnAppStopStatus value
     * @param onAppStopStatus : set true/false
     */
    public static void setOnAppStopStatus(boolean onAppStopStatus) {
        // Set onAppStop status value
        PersonalAccountManager.getAccountManagerInstance().mOnAppStopStatus = onAppStopStatus;
    }

    /**
     * Method to return onAppStopStatus value
     * @return boolean : mOnAppStopStatus
     */
    public boolean getOnAppStopStatus() {
        return mOnAppStopStatus;
    }

    /**
     * @brief Notify driver distraction restriction state change to clients.
     * @param judgementType : judgement Type of driver distraction.
     * @param restrictionState : State of Driver Distraction restricted/ non restricted.
     */
    @Override
    public void notifyRestrictionStateChanged(int judgementType, int restrictionState) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_NOTIFY_RESTRICTION_STATE_CHANGED_TYPE, judgementType);
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_NOTIFY_RESTRICTION_STATE_CHANGED_STATE, restrictionState);

        if (restrictionState == PersonalAccountConstants.JudgmentState.RESTRICTED
                && (judgementType == PersonalAccountConstants.JudgmentType.TYPE_4
                || judgementType == PersonalAccountConstants.JudgmentType.TYPE_1)) {
            Intent intent = new Intent();
            intent.setAction(PersonalAccountServiceConstants.ACTION_CLEAR_POPUP);
            PersonalAccountManager.getAccountManagerInstance().sendBroadcastIntent(mContext, intent);
        }

        Bundle bundle = new Bundle();
        bundle.putInt(PersonalAccountServiceConstants.KEY_JUDGEMENT_TYPE, judgementType);
        bundle.putInt(PersonalAccountServiceConstants.KEY_RESTRICTION_STATE, restrictionState);
        broadcastCallbacks(PersonalAccountServiceConstants.NOTIFY_RESTRICTION_STATE_CHANGE, bundle);
    }

    /**
     * @brief Method to set the IPersonalAccountBroadcastInterface implemented instance
     * @param listener : instance of IPersonalAccountBroadcastInterface implemented class
     */
    public void setBroadcastListener(IPersonalAccountBroadcastInterface listener) {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SEND_BROADCAST_LISTENER);
        mBroadcastListener = listener;
    }

    /**
     * function to set the context
     * @param context context of the service
     */
    public void setOnCreate(Context context) {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SET_ON_CREATE);
        //Once FBE is enabled shared preference migration has issues so it is ignored.
        mContext = context;
        if (mPersonalAccountDatabaseInstance == null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SET_ON_CREATE_PA_DB_INSTANCE_NULL,
                    "PersonalAccountDatabaseInstance is null so initializing");
            initializeDatabase(context);
        }
        if (mSharedPreferences == null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SET_ON_CREATE_SHARED_PREF_NULL,
                    "SharedPreferences is null so initializing");
            mSharedPreferences = context.getSharedPreferences(ACCOUNT_PREFERENCE, PRIVATE_MODE);
        }
    }

    /**
     * @brief Method for retrieving the singleton instance of PersonalAccountManager class.
     * @param context : The context.
     */
    public void init(Context context) {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_INIT_ENTRY);
        PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_TRUE);
        processNotifyErrorStatusToCloud(SET_PROFILE_LOCKED);
        mContext = context;
        mProfileChangeFromInit = OPERATION_TRUE;
        mProfileSwitch = OPERATION_FALSE;
        PersonalAccountScreenManager.getInstance().init(mContext);
        mPersonalAccountPreference = new PersonalAccountPreference(mContext);
        mPersonalAccountSecondPartyAppUtility = new PersonalAccountSecondPartyAppUtility();
        initializeDatabase(context);

        mSharedPreferences = context.getSharedPreferences(ACCOUNT_PREFERENCE, PRIVATE_MODE);
        mPersonalAccountTimerHandler = new PersonalAccountTimerHandler(this);
        PersonalAccountCpuCommManager.getInstance().clearVehicleCpuComListener();
        PersonalAccountCpuCommManager.getInstance().subscribeVehicleCpuComListener(this);
        if (mSharedPreferences != null) {
            initActiveAccountHistory();
            initAccountOrdering();
            boolean profileSwitch = mSharedPreferences.getBoolean(PROFILE_SWITCH_STATUS, true);
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_INIT_PROFILE_SWITCH, profileSwitch);
            int valetModeStatus = valetModeStatus();
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_INIT_VALET_STATUS, valetModeStatus);
            initAvatars(context);
            int accountId;
            if (!profileSwitch && valetModeStatus == PersonalAccountConstants.VALET_MODE_NOT_ACTIVE) {
                accountId = mSharedPreferences.getInt(CURRENT_ACTIVE_PROFILE, 0);
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_INIT_GET_ACTIVE_ID_FROM_SHARED_PREF,
                        accountId);
                setupInitialActiveAccount(accountId);
            } else if (profileSwitch && valetModeStatus == PersonalAccountConstants.VALET_MODE_NOT_ACTIVE) {
                accountId = mSharedPreferences.getInt(ACTIVE_PROFILE, 0);
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_INIT_GET_ACTIVE_ID_FROM_SHARED_PREF,
                        accountId);
                setupInitialActiveAccount(accountId);
            } else if (valetModeStatus == VALET_MODE_ACTIVE) {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_INIT_VALET_MODE_ACTIVE);
                setupInitialActiveAccount(VALET_MODE_ID);
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_INIT_ENTER_ELSE_PART);
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_INIT_SHARED_PREFERENCE_NULL);
        }
        subscribeHmiVisibilityChanges(mContext);
        getLanguageSet();
        mHmiShowWelcomePopup = true;
    }


    /**
     * @brief Method to setUp active account using account id.
     * @param accountId : id of account.
     * @return int : Status of operation.
     */
    public synchronized int setupInitialActiveAccount(int accountId) {
        mProfileChangeFromInit = OPERATION_TRUE;
        mProfileSwitch = OPERATION_FALSE;
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SETUP_INITIAL_ACTIVE_ACCOUNT_ID, accountId);
        if (mPersonalAccountDatabaseInstance.accountCount() < DEFAULT_PROFILE_COUNT_ONE) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SETUP_INITIAL_ACTIVE_ACC_COUNT_LESSTHAN_ONE);
            mActiveAccountHistory.clear();
            mAccountOrder.clear();
            createDefaultAccount();
            accountId = DEFAULT_ACCOUNT_ID;
        }
        if (accountId < DATA_VALUE_ONE) {
            accountId = loadProfileId();
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_SETUP_INITIAL_ACTIVE_ACCOUNT_ID_SET, accountId);
        }

        int status;
        if (accountId != PersonalAccountServiceConstants.INVALID_ACCOUNT_ID) {
            mLastActiveAccountId = mActiveAccountHistory.peek();
            boolean profileSwitch = mSharedPreferences.getBoolean(PROFILE_SWITCH_STATUS, true);
            if (!profileSwitch) {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANA_SETUP_INITI_ACTI_ACCO_PROFILE_SWITCH_FALSE_ACCOUNT_ID, accountId);
                saveCurrentActiveAccount(accountId);
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_MANA_SETUP_INITI_ACTI_ACCO_PROFILE_SWITCH_TRUE_ACCOUNT_ID,
                        mLastActiveAccountId);
                saveCurrentActiveAccount(mLastActiveAccountId);
            }
            saveActiveAccount(accountId);
            SharedPreferences.Editor editor = mSharedPreferences.edit();
            if (editor != null) {
                editor.putBoolean(PROFILE_SWITCH_STATUS, false);
                editor.apply();
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANA_SETUP_INITI_ACTI_ACC_EDITOR_NULL);
            }
            if (mActiveAccountHistory.contains(accountId)) {
                int indexOfCurrentAccountId = mActiveAccountHistory.indexOf(accountId);
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANA_SETUP_INITI_ACTI_ACC_HISTORY, Arrays.toString(mActiveAccountHistory.toArray()));
                int removedIndex = mActiveAccountHistory.remove(indexOfCurrentAccountId);
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANA_SETUP_INITI_ACTI_ACCO_REMOVED_INDEX, removedIndex);
            }
            //mActiveAccountHistory.push(accountId);
            addAccountHistoryWithoutDuplicate(accountId);
            status = OperationStatus.SUCCESS;


            //accountId stored when power off/Ign_Off happened during preferencePopUp Screen
            int newlyCreatedAccountId = mPersonalAccountPreference.getLastCreatedAccountId();
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_SETUP_INITIAL_ACTIVE_ACCOUNT_NEWLY_ID, newlyCreatedAccountId);

            if (newlyCreatedAccountId > DATA_VALUE_ZERO) {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANA_SETUP_INITI_ACTI_ACCO_NEWLY_ID_GREATER_THAN_ZERO);
                mActiveAccountHistory.addLast(newlyCreatedAccountId);
                //Copy current account data preferences to new account data
                mPersonalAccountDatabaseInstance
                        .copyCurrentAccountDataToNewAccount(accountId, newlyCreatedAccountId);
                mPersonalAccountPreference.saveLastCreatedAccountId(DATA_VALUE_ZERO);
            }
            saveSharedPreference();

            boolean allocationStatus = allocateAccountDataToArrayMap(accountId);
            if (allocationStatus) {
                PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_FALSE);
                processNotifyErrorStatusToCloud(SET_PROFILE_UNLOCKED);
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANA_SETUP_INITI_ACTI_ACCO_ALLOCATION_STATUS_TRUE_ENTRY);
                mPersonalAccountInitialised = true;
                Bundle bundle = new Bundle();
                bundle.putInt(PersonalAccountServiceConstants.KEY_NEW_ACCOUNT_ID,
                        accountId);
                broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_LOADED,
                        bundle);
                if (isValidConnectedProfileModel()) {
                    allocateCloudAccountDataToArrayMap(accountId);
                    PersonalAccountData personalAccountData = getActiveAccount();
                    if (personalAccountData != null) {
                        notifyAllProfileChangeToCloud(personalAccountData, OPERATION_FALSE);
                    } else {
                        sLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_MANA_SETUP_INITI_ACTI_ACC_DATA_NULL);
                    }
                }
            }
            sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANA_SETUP_INITI_ACTI_ACCO_PA_INITIALISED_STATUS,
                    mPersonalAccountInitialised);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_SETUP_INITIAL_ACTIVE_ACCOUNT_INVALID_ACCOUNT_ID);
            status = OperationStatus.FAILURE;
        }
        return status;
    }

    /**
     * @brief fetching the account id
     * @return id return the account id
     */
    private int loadProfileId() {
        int accountId;
        if (mAccountOrder.size() > DATA_VALUE_ZERO) {
            accountId = Integer.parseInt(mAccountOrder.get(0));
        } else {
            List<PersonalAccountData> personalAccountDataList = mPersonalAccountDatabaseInstance.getAllAccounts();
            accountId = personalAccountDataList.get(0).getId();
        }
        return accountId;
    }

    /**
     * @brief Method to get default account name.
     * @param accountName Current account name
     * @return display name.
     */
    public String getDefaultAccountName(String accountName) {
        if (accountName != null) {
            if (accountName.equalsIgnoreCase(DEFAULT_NAME)) {
                accountName = mContext.getString(hmi.common.resources.R.string.pa_default_account_name);
            } else if (accountName.equalsIgnoreCase(PersonalAccountConstants.DEFAULT_SECOND_NAME)) {
                accountName = mContext.getString(hmi.common.resources.R.string.pa_default_second_account_name);
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANA_GET_DEFAULT_ACC_NME_NOT_A_DEFAULT_PROFILE);
            }
        }
        return accountName;
    }

    /**
     * @brief method to convert account name
     * @param accountName name of an account
     * @return
     */
    public String getConvertedDefaultAccountName(String accountName) {
        if (accountName != null) {
            if (accountName.equalsIgnoreCase(DEFAULT_DRIVER)) {
                accountName = DEFAULT_NAME;
            } else if (accountName.equalsIgnoreCase(DEFAULT_SECOND_DRIVER)) {
                accountName = DEFAULT_SECOND_NAME;
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANA_GET_CNVRTD_DEFAULT_ACC_NME_NOT_A_DEFAULT_PROFILE);
            }
        }
        return accountName;
    }

    /**
     * @brief convert String to Uri
     * @param uri avatar uri
     * @return Uri
     */
    private Uri getUriDetails(String uri) {
        Uri uriDetails = null;
        if (uri != null) {
            uriDetails = Uri.parse(uri);
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_URI_DETAILS,
                    uriDetails.toString());
        }
        return uriDetails;
    }

    /**
     * @brief Method to get the profile number for given id
     * @param id instance of id
     * @return id of profile
     */
    private int getProfileNumberData(int id) {
        int profileData = 0;

        if (mAccountOrder.contains(String.valueOf(id))) {
            profileData = mAccountOrder.indexOf(String.valueOf(id)) + 1;
        } else if (id == VALET_MODE_ID) {
            profileData = PROFILE_6;
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANA_GET_PROFILE_NMBR_DATA_ZERO);
        }
        int profileNumberData = 0;
        switch (profileData) {
            case 1:
                profileNumberData = PROFILE_1;
                break;

            case 2:
                profileNumberData = PROFILE_2;
                break;

            case 3:
                profileNumberData = PROFILE_3;
                break;

            case 4:
                profileNumberData = PROFILE_4;
                break;

            case 5:
                profileNumberData = PROFILE_5;
                break;

            case 6:
                profileNumberData = PROFILE_6;
                break;
            default:
                break;
        }
        return profileNumberData;
    }

    /**
     * @brief method to read country code and related language sets
     */
    private void getLanguageSet() {
        int countryCode = PersonalAccountConstants.INVALID_VEHICLE_CONFIGURATION;
        int vehicleModel = PersonalAccountConstants.INVALID_VEHICLE_CONFIGURATION;
        checkForProxiChange();
        if (mVehicleConfigManager != null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_LANGUAGE_SET_VEHICLE_CONFIG_NOT_NULL);
            countryCode = mVehicleConfigManager.getCountryCode();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_LANGUAGE_SET_VEHICLE_CONFIG_NULL);
        }
        if (mVehicleConfigManager != null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_LANGUAGE_SET_VEHICLE_CONFIG_NOT_NULL);
            vehicleModel = mVehicleConfigManager.getVehicleModelString();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_LANGUAGE_SET_VEHICLE_CONFIG_NULL);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_LANGUAGE_COUNTRY_CODE, countryCode);
        final int code = countryCode;
        final int finalVehicleModel = vehicleModel;
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                //Do something after 10000ms
                readLanguageSetFromXml(code, finalVehicleModel);

            }
        });
    }

    /**
     * Method to check country code proxi change happened or not.
     */
    private void checkForProxiChange() {
        if (mPersonalAccountPreference != null) {
            int prevCountryConfig = mPersonalAccountPreference.getPrevCountryConfig();
            int countryCodeVehicleConfig = mVehicleConfigManager.getCountryCode();
            String vehicleConfig = "PrevCountryConfig" + prevCountryConfig
                    + " CurrentCountryConfig" + countryCodeVehicleConfig;
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_CURR_COUNTRY_CONFIG,
                    vehicleConfig);
            if (prevCountryConfig == countryCodeVehicleConfig) {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_NO_PROXI_CHANGE_DETECTED);
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_PROXI_CHANGE_DETECTED);
                if (prevCountryConfig != INVALID_DATA_VALUE) {
                    clearLanguageSetting();
                }
                mPersonalAccountPreference.updateCountryCode(countryCodeVehicleConfig);
            }
        }
    }

    /**
     * @brief Method to delete language settings
     */
    private void clearLanguageSetting() {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_CLEAR_LANGUAGE_SETTINGS);
        PersonalAccountProviderManager.getInstance().clearLanguageSettings();
        if (mPersonalAccountDatabaseInstance != null) {
            mPersonalAccountDatabaseInstance.deleteLangSettings();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_CLEAR_LANGUAGE_SETTINGS_DBINSTANCE_NULL);
        }
    }

    /**
     * @brief Method to delete language settings
     */
    private void clearSettings(String settingsKey) {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_CLEAR_SETTINGS, settingsKey);
        PersonalAccountProviderManager.getInstance().clearSettingsForAllProfiles(settingsKey);
        if (mPersonalAccountDatabaseInstance != null) {
            mPersonalAccountDatabaseInstance.deleteSettingsForAllProfiles(settingsKey);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_CLEAR_SETTINGS_DBINSTANCE_NULL);
        }
    }

    /**
     * @brief Method for returning CountryCode
     * @return CountryCode
     */
    public int getCountryCode() {
        int countryCode = DEFAULT_COUNTRY_CODE;
        if (mVehicleConfigManager != null) {
            countryCode = mVehicleConfigManager.getCountryCode();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_COUNTRY_CODE_INSTANCE_STATUS);
        }
        return countryCode;
    }

    /**
     * @brief Method to read default language according to country code
     * @param countryCode : country code
     * @param vehicleModel : vehicle model
     */
    private void readLanguageSetFromXml(int countryCode, int vehicleModel) {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_READ_LANGUAGE_FROM_XML_COUNTRY_CODE,
                countryCode);
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            try {
                factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
                factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            } catch (ParserConfigurationException e) {
                //Always gets here
                sLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_READ_LANG_SET_FROM_XML_PARSER_CONFIG_EXCEPTION);
            }
            DocumentBuilder builder = factory.newDocumentBuilder();
            int rawResourceId = R.raw.country_set_gen3_base;
            if (vehicleModel == PersonalAccountConstants.VehicleModel.DS
                    || vehicleModel == PersonalAccountConstants.VehicleModel.DT
                    || vehicleModel == PersonalAccountConstants.VehicleModel.DJ_D2
                    || vehicleModel == PersonalAccountConstants.VehicleModel.RU
                    || vehicleModel == PersonalAccountConstants.VehicleModel.PRO_MASTER
                    || vehicleModel == PersonalAccountConstants.VehicleModel.G_CHEROKEE) {
                rawResourceId = R.raw.country_set_gen3_base;
            } else {
                //for upcoming vehicle models
                sLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_READ_LANG_FROM_XML_INVALID_VEHICLE_MODEL);
            }
            if (rawResourceId != INVALID_DATA_VALUE) {
                InputSource inputSource = new InputSource(mContext.getResources().openRawResource(rawResourceId));
                Document doc = builder.parse(inputSource);
                doc.getDocumentElement().normalize();
                NodeList nList = doc.getElementsByTagName(PersonalAccountServiceConstants.TAG_COUNTRY_SET);
                for (int i = PersonalAccountServiceConstants.STARTING_INDEX_ZERO; i < nList.getLength(); i++) {
                    Node node = nList.item(i);
                    Element setElement = (Element) node;
                    String countryCodeValue = setElement.getElementsByTagName(PersonalAccountServiceConstants
                            .TAG_COUNTRY_CODE).item(FIRST_ITEM_INDEX).getTextContent();
                    if (countryCodeValue.equals(String.valueOf(countryCode))) {
                        String languageSetValue = setElement.getElementsByTagName(PersonalAccountServiceConstants
                                .TAG_LANGUAGE_SET).item(FIRST_ITEM_INDEX).getTextContent();
                        String vpTextLangId = setElement.getElementsByTagName(PersonalAccountServiceConstants
                                .TAG_VP_TEXT_LANG_ID).item(FIRST_ITEM_INDEX).getTextContent();
                        String vpVoiceLangId = setElement.getElementsByTagName(PersonalAccountServiceConstants
                                .TAG_VP_VOICE_LANG_ID).item(FIRST_ITEM_INDEX).getTextContent();
                        String clusterLangId = setElement.getElementsByTagName(PersonalAccountServiceConstants
                                .TAG_CLUSTER_LANG_ID).item(FIRST_ITEM_INDEX).getTextContent();
                        String vpTextLangPNetId = setElement.getElementsByTagName(PersonalAccountServiceConstants
                                .TAG_VP_TEXT_LANG_ID_PNET).item(FIRST_ITEM_INDEX).getTextContent();
                        sendDefaultLanguages(vpTextLangId, vpVoiceLangId, clusterLangId,
                                 vpTextLangPNetId, languageSetValue);
                        setInitialLanguageSetting();
                        getDefaultLanguages(languageSetValue);
                        break;
                    }
                }
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANA_READ_LANG_FROM_XML_DEFAULT_TXT_LANG_SET, Arrays.toString(mDefaultTextLanguageSet));
                Bundle bundle = new Bundle();
                broadcastCallback(PersonalAccountListenerConstants.OperationStatus.LANGUAGE_SET_READY,
                        bundle);
            } else {
                sLogUtility.warn(PersonalAccountLogUtilityConstants.PA_MANAGER_READ_LANG_SET_FROM_XML_WRONG_RESOURCEID);
            }
        } catch (ParserConfigurationException parserConfigurationException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_READ_LANGUAGE_FROM_XML_PARSER_CONFIG_EXCEPTION,
                    parserConfigurationException.getMessage());
        } catch (SAXException saxException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants.PA_MANAGER_READ_LANGUAGE_FROM_XML_SAXEXCEPTION,
                    saxException.getMessage());
        } catch (IOException ioeException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants.PA_MANAGER_READ_LANGUAGE_FROM_XML_IOEXCEPTION,
                    ioeException.getMessage());
        }
    }

    /**
     * @brief Method to send arrays of language set to vehicle service via call backs
     * @param vpTextLangIdValue : value of text language id
     * @param vpVoiceLangIdValue : value of voice language id
     * @param clusterLangIdValue : value of cluster language id
     * @param vpTextLangPNetIdValue : value of text language PNet id
     * @param languageSetValue : value of language set
     */
    private synchronized void sendDefaultLanguages(String vpTextLangIdValue,
                                                   String vpVoiceLangIdValue,
                                                   String clusterLangIdValue,
                                                   String vpTextLangPNetIdValue,
                                                   String languageSetValue) {
        if (vpTextLangIdValue != null && vpTextLangIdValue.length() > ZERO_LENGTH) {
            mDefaultTextLanguage = Integer.parseInt(vpTextLangIdValue);
            PersonalAccountServiceConstants.setDefaultLanguageId(mDefaultTextLanguage);
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_READ_TEXT_DEFAULT_LANGUAGE,
                    mDefaultTextLanguage);
        }
        if (vpVoiceLangIdValue != null && vpVoiceLangIdValue.length() > ZERO_LENGTH) {
            mDefaultVoiceLanguage = Integer.parseInt(vpVoiceLangIdValue);
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_READ_VOICE_DEFAULT_LANGUAGE,
                    mDefaultVoiceLanguage);
        }
        if (clusterLangIdValue != null && clusterLangIdValue.length() > ZERO_LENGTH) {
            mDefaultClusterLanguage = Integer.parseInt(clusterLangIdValue);
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_READ_CLUSTER_DEFAULT_LANGUAGE,
                    mDefaultClusterLanguage);
        }
        if (vpTextLangPNetIdValue != null && vpTextLangPNetIdValue.length() > ZERO_LENGTH) {
            mDefaultTextLanguagePnet = Integer.parseInt(vpTextLangPNetIdValue);
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_READ_TEXT_DEFAULT_LANGUAGE_PNET,
                    mDefaultTextLanguagePnet);
        }
        if (languageSetValue != null) {
            mCurrentTextLanguageSet = Integer.parseInt(languageSetValue);
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_READ_CURRENT_TEXT_LANGUAGE_SET,
                    mCurrentTextLanguageSet);
        }
        if (!PersonalAccountVehicleConfigManager.getInstance().isPNetArchitecture()) {
            if (mCurrentTextLanguageSet == PersonalAccountServiceConstants.LANGUAGE_SET_TWO) {
                mAdditionalLangIdList = getAdditionalLanguageIdAtlantis();
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_READ_ADDITIONAL_LANGUAGE,
                        Arrays.toString(mAdditionalLangIdList.toArray()));
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MNGR_READ_ADDITIONAL_LANG_ALT_CURNT_TXT_LNG_SET, mCurrentTextLanguageSet);
            }
        } else {
            mAdditionalLangIdList.add(getAdditionalLanguageIdPnet());
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_READ_ADDITIONAL_LANGUAGE,
                    Arrays.toString(mAdditionalLangIdList.toArray()));
        }
    }

    /**
     * @brief Method to get additional language Id for PNet.
     * @return additionalLanguageId
     */
    public int getAdditionalLanguageIdPnet() {
        int additionalLanguagePnetId = PersonalAccountServiceConstants.INVALID_LANG_ID;
        if (mDefaultTextLanguage == PersonalAccountServiceConstants.Language.ARABIC) {
            additionalLanguagePnetId = PersonalAccountServiceConstants.Language.ARABIC;
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MNGR_GET_ADDITIONAL_LANG_IDPNET_DEFAULT, mDefaultTextLanguage);
        }
        return additionalLanguagePnetId;
    }

    /**
     * @brief Method to get additional language Id for AtlLo/AtlMi/AtlHi.
     * @return additionalLanguageId
     */
    public List<Integer> getAdditionalLanguageIdAtlantis() {
        List<Integer> additionalLanguageIdAtlList = new ArrayList<>();
        VCByte vcByte = new VCByte();
        VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
        if (vehicleConfigManager != null) {
            VehicleConfigManager.getInstance().getByte(PersonalAccountServiceConstants
                    .PROXI_ADDITIONAL_LANGUAGES, vcByte);
            int decimalValue = vcByte.value & 0xFF;
            String binaryValue = Integer.toBinaryString(decimalValue);
            binaryValue = new StringBuilder(binaryValue).reverse().toString();
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_GET_ADDITIONAL_LANGUAGE_BINARY_REVERSE, binaryValue);
            char[] binaryValueArray = binaryValue.toCharArray();

            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_GET_ADDITIONAL_LANGUAGE_BINARY_VALUE, Arrays.toString(binaryValueArray));
            int binaryArrayLength = binaryValueArray.length;
            int arabicId;
            int czechId;
            int slovakId;
            int hungarianId;
            if (binaryArrayLength > DATA_VALUE_SEVEN) {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MNGR_GET_ADDITIONL_LANG_IN, DATA_VALUE_SEVEN);
                arabicId = getIntegerValue(binaryValueArray, DATA_VALUE_TWO);
                czechId = getIntegerValue(binaryValueArray, DATA_VALUE_FIVE);
                slovakId = getIntegerValue(binaryValueArray, DATA_VALUE_SIX);
                hungarianId = getIntegerValue(binaryValueArray, DATA_VALUE_SEVEN);

                if (arabicId == DATA_VALUE_ONE) {
                    additionalLanguageIdAtlList.add((int) PersonalAccountServiceConstants.Language.ARABIC);
                }
                if (czechId == DATA_VALUE_ONE) {
                    additionalLanguageIdAtlList.add((int) PersonalAccountServiceConstants.Language.CZECH);
                }
                if (slovakId == DATA_VALUE_ONE) {
                    additionalLanguageIdAtlList.add((int) PersonalAccountServiceConstants.Language.SLOVAK);
                }
                if (hungarianId == DATA_VALUE_ONE) {
                    additionalLanguageIdAtlList.add((int) PersonalAccountServiceConstants.Language.HUNGARIAN);
                }

            } else if (binaryArrayLength > DATA_VALUE_SIX) {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MNGR_GET_ADDITIONL_LANG_IN, DATA_VALUE_SIX);
                arabicId = getIntegerValue(binaryValueArray, DATA_VALUE_TWO);
                czechId = getIntegerValue(binaryValueArray, DATA_VALUE_FIVE);
                slovakId = getIntegerValue(binaryValueArray, DATA_VALUE_SIX);
                if (arabicId == DATA_VALUE_ONE) {
                    additionalLanguageIdAtlList.add((int) PersonalAccountServiceConstants.Language.ARABIC);
                }
                if (czechId == DATA_VALUE_ONE) {
                    additionalLanguageIdAtlList.add((int) PersonalAccountServiceConstants.Language.CZECH);
                }
                if (slovakId == DATA_VALUE_ONE) {
                    additionalLanguageIdAtlList.add((int) PersonalAccountServiceConstants.Language.SLOVAK);
                }

            } else if (binaryArrayLength > DATA_VALUE_FIVE) {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MNGR_GET_ADDITIONL_LANG_IN, DATA_VALUE_FIVE);
                arabicId = getIntegerValue(binaryValueArray, DATA_VALUE_TWO);
                czechId = getIntegerValue(binaryValueArray, DATA_VALUE_FIVE);
                if (arabicId == DATA_VALUE_ONE) {
                    additionalLanguageIdAtlList.add((int) PersonalAccountServiceConstants.Language.ARABIC);
                }
                if (czechId == DATA_VALUE_ONE) {
                    additionalLanguageIdAtlList.add((int) PersonalAccountServiceConstants.Language.CZECH);
                }

            } else if (binaryArrayLength > DATA_VALUE_TWO) {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MNGR_GET_ADDITIONL_LANG_IN, DATA_VALUE_TWO);
                arabicId = getIntegerValue(binaryValueArray, DATA_VALUE_TWO);
                if (arabicId == DATA_VALUE_ONE) {
                    additionalLanguageIdAtlList.add((int) PersonalAccountServiceConstants.Language.ARABIC);
                }
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MNGR_GET_ADITNL_LANG_IDATLANTIS_INVALID_BINARY_ARRAY_LNGTH, binaryArrayLength);

            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_GET_ADDITIONAL_LANGUAGE_ID_VEHICLE_CONFIG_MANAGER_NULL);
        }

        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_GET_ADDITIONAL_LANGUAGE_TWO_ARABIC_DATA_SIZE, additionalLanguageIdAtlList.size());
        if (additionalLanguageIdAtlList.size() == DATA_VALUE_ZERO) {
            additionalLanguageIdAtlList.add(PersonalAccountServiceConstants.INVALID_LANG_ID);
        }
        return additionalLanguageIdAtlList;
    }

    /**
     * @brief method to get integer values from char array
     * @param binaryValueArray array of char
     * @param position value position
     * @return integer value after conversion
     */
    private int getIntegerValue(char[] binaryValueArray, int position) {
        return Integer.parseInt(String.valueOf(binaryValueArray[position]));
    }

    /**
     * @brief Method to set initial language settings
     */
    public void setInitialLanguageSetting() {
        boolean isPNetArchitecture = PersonalAccountVehicleConfigManager.getInstance().isPNetArchitecture();
        if (mDefaultTextLanguage == PersonalAccountServiceConstants.Language.ARABIC
                || mDefaultTextLanguage == PersonalAccountServiceConstants.Language.CZECH
                || mDefaultTextLanguage == PersonalAccountServiceConstants.Language.SLOVAK
                || mDefaultTextLanguage == PersonalAccountServiceConstants.Language.HUNGARIAN) {
            if (!isPNetArchitecture) {
                if (mCurrentTextLanguageSet == PersonalAccountServiceConstants.LANGUAGE_SET_TWO) {
                    switch (mDefaultTextLanguage) {
                        case PersonalAccountServiceConstants.Language.ARABIC:
                        case PersonalAccountServiceConstants.Language.CZECH:
                        case PersonalAccountServiceConstants.Language.SLOVAK:
                        case PersonalAccountServiceConstants.Language.HUNGARIAN:
                            setDefaultTextLanguageAtl();
                            break;

                        default:
                            mDefaultTextLanguage = PersonalAccountServiceConstants.Language.ENGLISH;
                            break;

                    }
                } else {
                    mDefaultTextLanguage = PersonalAccountServiceConstants.Language.ENGLISH;
                }
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_SET_INITIAL_LANGUAGE_SETTINGS_DEFAULT_TEXT_LANG_ATL, mDefaultTextLanguage);
            } else {
                if (mCurrentTextLanguageSet == PersonalAccountServiceConstants.LANGUAGE_SET_TWO) {
                    setDefaultTextLanguagePnet();
                } else {
                    mDefaultTextLanguage = PersonalAccountServiceConstants.Language.ENGLISH_US;
                }
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_SET_INITIAL_LANGUAGE_SETTINGS_DEFAULT_TEXT_LANG_PNET, mDefaultTextLanguage);
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_SET_INITIAL_LANGUAGE_SETTINGS_DEFAULT_TEXT_LANG_ELSE_ENTRY, mDefaultTextLanguage);
        }
    }

    /**
     * @brief Method to set default text language for AtlLo/AtlMi/AtlHi.
     */
    public void setDefaultTextLanguageAtl() {
        boolean status = false;
        for (int languageId : mAdditionalLangIdList) {
            if (languageId == mDefaultTextLanguage) {
                status = true;
                break;
            }
        }
        if (!status) {
            mDefaultTextLanguage = PersonalAccountServiceConstants.Language.ENGLISH;
        }
    }

    /**
     * @brief Method to set default text language for PNet.
     */
    public void setDefaultTextLanguagePnet() {
        if (mDefaultTextLanguage != PersonalAccountServiceConstants.Language.ARABIC) {
            mDefaultTextLanguage = PersonalAccountServiceConstants.Language.ENGLISH_US;
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MNGR_SET_DEFAULT_TXT_LANG_PNET, mDefaultTextLanguage);
        }
    }

    /**
     * @brief Method to read language set from xml
     * @param languageSet : set of language
     */
    private synchronized void getDefaultLanguages(String languageSet) {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_LANGUAGES_BY_SET, languageSet);
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            try {
                factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
                factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            } catch (ParserConfigurationException e) {
                //Always gets here
                sLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_MNGR_GET_DEFAULT_LANG_PARSER_CONFIGURATION_EXCEPTION);
            }
            DocumentBuilder builder = factory.newDocumentBuilder();
            int rawResourceId = R.raw.language_set_base;
            InputSource inputSource = new InputSource(mContext.getResources().openRawResource(rawResourceId));
            Document doc = builder.parse(inputSource);
            doc.getDocumentElement().normalize();
            NodeList nList = doc.getElementsByTagName(PersonalAccountServiceConstants.TAG_SET);
            for (int i = PersonalAccountServiceConstants.STARTING_INDEX_ZERO; i < nList.getLength(); i++) {
                Node node = nList.item(i);
                Element setElement = (Element) node;
                NodeList nodeList = setElement.getElementsByTagName(PersonalAccountServiceConstants.TAG_LANG);
                String lanSet = setElement.getElementsByTagName(PersonalAccountServiceConstants.TAG_SET_ID)
                        .item(FIRST_ITEM_INDEX).getTextContent();
                if (languageSet.equals(lanSet)) {
                    int[] vpTextIdArray = new int[nodeList.getLength()];
                    int[] vpVoiceIdArray = new int[nodeList.getLength()];
                    int[] clusterLangArray = new int[nodeList.getLength()];
                    int[] vpTextIdPnetArray = new int[nodeList.getLength()];
                    for (int k = PersonalAccountServiceConstants.STARTING_INDEX_ZERO; k < nodeList.getLength(); k++) {
                        Node nodeListItem = nodeList.item(k);
                        Element element = (Element) nodeListItem;
                        vpTextIdArray[k] = getLanguageId(element,
                                PersonalAccountServiceConstants.TAG_VP_TEXT_LANG_ID);
                        vpVoiceIdArray[k] = getLanguageId(element,
                                PersonalAccountServiceConstants.TAG_VP_VOICE_LANG_ID);
                        clusterLangArray[k] = getLanguageId(element,
                                PersonalAccountServiceConstants.TAG_CLUSTER_LANG_ID);
                        vpTextIdPnetArray[k] = getLanguageId(element,
                                PersonalAccountServiceConstants.TAG_VP_TEXT_LANG_ID_PNET);
                    }
                    sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_LANGUAGES_SET_ARRAY_LENGTH,
                            vpTextIdArray.length);
                    mDefaultTextLanguageSet = removeDuplicateElements(vpTextIdArray);
                    mDefaultClusterLanguageSet = removeDuplicateElements(clusterLangArray);
                    mDefaultVoiceLanguageSet = removeDuplicateElements(vpVoiceIdArray);
                    mDefaultTextLanguageSetPnet = removeDuplicateElements(vpTextIdPnetArray);
                    break;
                }
            }
        } catch (ParserConfigurationException parserConfigurationException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_LANGUAGES_SET_EXCEPTION,
                    parserConfigurationException.getMessage());
        } catch (SAXException saxException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_LANGUAGES_SET_EXCEPTION,
                    saxException.getMessage());
        } catch (IOException ioeException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_LANGUAGES_SET_EXCEPTION,
                    ioeException.getMessage());
        }
    }


    /**
     * @brief Method to get language id
     * @param element : Instance of element
     * @param languageIdConstant : language id constant
     * @return int : language id
     */
    private int getLanguageId(Element element, String languageIdConstant) {
        Integer languageId = PersonalAccountServiceConstants.INVALID_LANG_ID;
        String valueId = element.getElementsByTagName(languageIdConstant).item(FIRST_ITEM_INDEX).getTextContent();
        if (valueId != null && valueId.length() > ZERO_LENGTH) {
            languageId = Integer.parseInt(valueId);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_LANGUAGES_ID, languageId);
        return languageId;
    }

    /**
     * @brief Method used to send database value to engineering mode.
     * @return String : export status
     */
    private synchronized String sendDataToEngineeringMode() {
        PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_TRUE);
        processNotifyErrorStatusToCloud(SET_PROFILE_LOCKED);
        String exportStatus = PersonalAccountServiceConstants.EMPTY_STRING;
        try {
            //eMMC writing
            PersonalAccountProviderManager.getInstance().setCanUpdate(true);
            PersonalAccountProviderManager.getInstance()
                    .updateAllModuleSettings(mContext.getContentResolver(), CLEAR_MAP_FAILURE);
            if (isValidConnectedProfileModel()) {
                PersonalAccountProviderManager.getInstance()
                        .updateAllSecondPartyAppModuleSettingsUsingTransactions(CLEAR_MAP_FAILURE, mContext);
            }
            String otherModuleValue = mPersonalAccountDatabaseInstance
                    .getSettingsDataValuesForEngineeringMode();
            String personalAccountValue = mPersonalAccountDatabaseInstance
                    .getAccountDataValueForEngineeringMode(mSortedAccountOrder, mAccountActiveHistory);
            int broadcastCount = mEnggCallbacks.beginBroadcast();
            String dataToEng = "Sort Order:" + mSortedAccountOrder + " Other module value:" + otherModuleValue
                    + " PAvalue:" + personalAccountValue + " Count:" + broadcastCount;
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SEND_DATA_TO_ENGG_MODE_CALLBACLS_COUNT,
                    dataToEng);
            for (int index = PersonalAccountServiceConstants.STARTING_INDEX_ZERO; index < broadcastCount; index++) {
                exportStatus = broadCastDataToEngMode(index, otherModuleValue, personalAccountValue);
            }
        } catch (IllegalStateException illegalStateException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants.PA_MANAGER_SEND_DATA_TO_ENGG_MODE_EXCEPTION,
                    illegalStateException.getMessage());
        } finally {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SEND_DATA_TO_ENGG_MODE_FINISH_CALLBACKS);
            mEnggCallbacks.finishBroadcast();
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SEND_DATA_TO_ENGG_MODE_STATUS, exportStatus);
        return exportStatus;
    }

    /**
     * @brief Method used to send database value to dealer mode.
     * @return String : export status
     */
    public synchronized String exportDataToDealerMode() {
        PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_TRUE);
        processNotifyErrorStatusToCloud(SET_PROFILE_LOCKED);
        String exportStatus = PersonalAccountServiceConstants.EMPTY_STRING;
        try {
            //eMMC writing
            PersonalAccountProviderManager.getInstance().setCanUpdate(true);
            PersonalAccountProviderManager.getInstance()
                    .updateAllModuleSettingsUsingTransactions(CLEAR_MAP_FAILURE,
                            mContext);
            if (isValidConnectedProfileModel()) {
                PersonalAccountProviderManager.getInstance()
                        .updateAllSecondPartyAppModuleSettingsUsingTransactions(CLEAR_MAP_FAILURE,
                                mContext);
            }
            String otherModuleValue = mPersonalAccountDatabaseInstance
                    .getOtherModulesSettingsDataValuesForDealerMode(getActiveAccountId());
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_EXPORT_TO_DEALER_MODE,
                    otherModuleValue);
            String encryptedData = getEncryptedData(otherModuleValue);
            int broadcastCount = mDealerCallbacks.beginBroadcast();
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_EXPORT_TO_DEALER_MODE_BROADCAST_COUNT,
                    broadcastCount);
            for (int index = PersonalAccountServiceConstants.STARTING_INDEX_ZERO; index < broadcastCount; index++) {
                exportStatus = broadCastDataToDealerMode(index, encryptedData);
            }
        } catch (IllegalStateException illegalStateException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants.PA_MANAGER_EXPORT_TO_DEALER_MODE_EXCEPTION,
                    illegalStateException.getMessage());
        } finally {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_EXPORT_TO_DEALER_MODE_FINISH_CALLBACKS);
            mDealerCallbacks.finishBroadcast();
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_EXPORT_TO_DEALER_MODE_STATUS, exportStatus);
        return exportStatus;
    }

    /**
     * @brief Method to broadcast data to engineering mode
     * @param index : Index of broad cast
     * @param otherModuleValue :Value of personal account settings
     * @param personalAccountValue : Value of personal account data
     * @return String : status of export operation
     */
    private String broadCastDataToEngMode(int index, String otherModuleValue, String personalAccountValue) {
        String exportStatus = PersonalAccountServiceConstants.EMPTY_STRING;
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_BROADCAST_TO_ENGGMODE_ENTRY);
        try {
            exportStatus = mEnggCallbacks.getBroadcastItem(index)
                    .exportSettingsDataToEngineeringMode(otherModuleValue);
            exportStatus = exportStatus.concat(mEnggCallbacks.getBroadcastItem(index)
                    .exportAccountDataToEngineeringMode(personalAccountValue));
        } catch (RemoteException exception) {
            exportStatus = exportStatus.concat(exception.getMessage());
            sLogUtility.warn(PersonalAccountLogUtilityConstants.PA_MANAGER_BROADCAST_TO_ENGGMODE_STATUS_EXCEPTION,
                    exception.getMessage());
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_BROADCAST_TO_ENGG_MODE_STATUS,
                exportStatus);
        PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_FALSE);
        processNotifyErrorStatusToCloud(SET_PROFILE_UNLOCKED);
        return exportStatus;
    }

    /**
     * @brief Method to broadcast data to dealer mode
     * @param index : Index of broad cast
     * @param otherModuleValue :Value of personal account settings
     * @return String : status of export operation
     */
    private String broadCastDataToDealerMode(int index, String otherModuleValue) {
        String info = "Index:" + index + ";Module: " + otherModuleValue;
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_BROADCAST_DATA_TO_DEALER_MODE,
                info);
        String exportStatus = PersonalAccountServiceConstants.EMPTY_STRING;
        try {
            exportStatus = mDealerCallbacks.getBroadcastItem(index)
                    .exportSettingsDataToDealerMode(otherModuleValue);
        } catch (RemoteException exception) {
            exportStatus = exportStatus.concat(exception.getMessage());
            sLogUtility.warn(PersonalAccountLogUtilityConstants.PA_MANAGER_BROADCAST_DATA_TO_DEALER_MODE_EXCEPTION,
                    exception.getMessage());
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_BROADCAST_DATA_TO_DEALER_MODE_EXPORT_STATUS,
                exportStatus);
        PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_FALSE);
        processNotifyErrorStatusToCloud(SET_PROFILE_UNLOCKED);
        return exportStatus;
    }

    /**
     * @brief Method to broadcast data to cloud
     * @param index : Index of broad cast
     * @param fcaProfileList :profile details
     */
    private void broadCastProfileListToCloud(int index, List<FCAProfile> fcaProfileList) {
        try {
            mCloudCallbacks.getBroadcastItem(index)
                    .notifyProfileList(fcaProfileList);
        } catch (RemoteException exception) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants.PA_MANAGER_BROADCAST_PROFILES_TO_CLOUD,
                    exception.getMessage());
        }
    }

    /**
     * @brief Method to notifySettingsChange to cloud
     * @param index : Index of broad cast
     */
    private void broadCastSettingsChangeToCloud(int index) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_BROADCAST_SETTINGS_CHANGE_TO_CLOUD);
        try {
            mCloudCallbacks.getBroadcastItem(index)
                    .notifySettingsChange();
        } catch (RemoteException exception) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_BROADCAST_SETTINGS_CHANGE_TO_CLOUD_EXCEPTION,
                    exception.getMessage());
        }
    }

    /**
     * @brief Method to broadcast data to cloud
     * @param index : Index of broad cast
     * @param accountId :profile id
     * @param name name of profile
     * @param avatarUri avatar uri
     */
    private void broadCastProfileChangeToCloud(int index,
                                               String accountId,
                                               String name,
                                               Uri avatarUri) {
        try {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_BROADCAST_PROFILE_CHANGE_TO_CLOUD_ENTRY);
            mCloudCallbacks.getBroadcastItem(index)
                    .notifyProfileChange(accountId, name, avatarUri);
        } catch (RemoteException exception) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_BROADCAST_PROFILE_CHANGE_TO_CLOUD, exception.getMessage());
        }
    }


    /**
     * @brief notify profile list to cloud
     */
    private void processNotifyProfileListToCloud() {
        List<FCAProfile> fcaProfilesList = new ArrayList<>();
        List<PersonalAccountData> personalAccountDataList = mPersonalAccountDatabaseInstance
                .getAllAccounts();
        for (PersonalAccountData personalAccountData : personalAccountDataList) {
            FCAProfile fcaProfile = new FCAProfile();
            fcaProfile.setProfileId(String.valueOf(personalAccountData.getId()));
            fcaProfile.setUserName(getDefaultAccountName(personalAccountData.getName()));
            if (personalAccountData.getAvatarData() != null
                    && personalAccountData.getAvatarData().getFirstResourceId() != null) {
                fcaProfile.setAvatarUri(getUriDetails(personalAccountData
                        .getAvatarData().getFirstResourceId()));
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MNGR_PROCESS_NOTIFY_PROFILR_LIST_TO_CLOUD_GET_AVATAR_DATA_AND_RESOURCEID_NULL);
            }
            fcaProfilesList.add(fcaProfile);
        }
        int size = fcaProfilesList.size();
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_NOTIFY_PROFILES_TO_CLOUD_PROFILE_SIZE, size);

        int broadcastCount = DATA_VALUE_ZERO;
        try {
            broadcastCount = mCloudCallbacks.beginBroadcast();
            for (int index = PersonalAccountServiceConstants.STARTING_INDEX_ZERO;
                 index < broadcastCount; index++) {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_NOTIFY_PROFILES_TO_CLOUD_START_BROADCAST_PROFILE_TO_CLOUD);
                broadCastProfileListToCloud(index, fcaProfilesList);
            }
        } catch (IllegalStateException illegalStateException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_NOTIFY_PROFILES_TO_CLOUD, illegalStateException.getMessage());
        } finally {
            if (broadcastCount > ZERO_LENGTH) {
                mCloudCallbacks.finishBroadcast();
            } else {
                sLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_NOTIFY_PROFILES_TO_CLOUD_NO_BROADCAST);
            }
        }
    }

    /**
     * @brief Method to notify error status to cloud
     * @param index : Index of broad cast
     * @param errorType error type to cloud
     */
    private void broadCastErrorStatusToCloud(int index, int errorType) {
        String logInfo = "broadCastErrorStatusToCloud index:" + index
                + ";errorType:" + errorType;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_BROADCAST_ERROR_STATUS_TO_CLOUD, logInfo);
        try {
            mCloudCallbacks.getBroadcastItem(index)
                    .notifyErrorStatus(errorType);
        } catch (RemoteException exception) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_BROADCAST_ERROR_STATUS_TO_CLOUD_EXCEPTION,
                    exception.getMessage());
        }
    }

    /**
     * @brief notify profile change to cloud
     * @param accountId id of an account
     * @param name profile name
     * @param avatarUri uri of avatar
     */
    private void processNotifyProfileChangeToCloud(String accountId,
                                                   String name,
                                                   Uri avatarUri) {
        int broadcastCount = DATA_VALUE_ZERO;
        try {
            broadcastCount = mCloudCallbacks.beginBroadcast();
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_NOTIFY_PROFILES_CHANGE_TO_CLOUD_BT_COUNT, broadcastCount);
            for (int index = PersonalAccountServiceConstants.STARTING_INDEX_ZERO;
                 index < broadcastCount; index++) {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_PROCESS_NOTIFY_PROFILE_CHANGE_TO_CLOUD);
                broadCastProfileChangeToCloud(index, accountId, name, avatarUri);
            }
        } catch (IllegalStateException illegalStateException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_NOTIFY_PROFILE_CHANGE_TO_CLOUD, illegalStateException.getMessage());
        } finally {
            if (broadcastCount > ZERO_LENGTH) {
                mCloudCallbacks.finishBroadcast();
            } else {
                sLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_NOTIFY_PROFILE_CHANGE_TO_CLOUD_NO_BROADCAST);
            }
        }
    }

    /**
     * @brief notify the data change to cloud
     */
    public void processNotifySettingsChangeToCloud() {
        int broadcastCount = DATA_VALUE_ZERO;
        try {
            broadcastCount = mCloudCallbacks.beginBroadcast();
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_PROCESS_NOTIFY_SETTINGS_CHANGE_TO_CLOUD_BROAD_COUNT, broadcastCount);
            for (int index = PersonalAccountServiceConstants.STARTING_INDEX_ZERO;
                 index < broadcastCount; index++) {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MA_PRO_NOTIFY_SETTINGS_CHANGE_TO_CLOUD_BROADCAST_SETTINGS_CHANGE);
                broadCastSettingsChangeToCloud(index);
            }
        } catch (IllegalStateException illegalStateException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_PROCESS_NOTIFY_SETTINGS_CHANGE_TO_CLOUD_EXCEPTION,
                    illegalStateException.getMessage());
        } finally {
            if (broadcastCount > ZERO_LENGTH) {
                mCloudCallbacks.finishBroadcast();
            } else {
                sLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_PROCESS_NOTIFY_SETTINGS_CHANGE_TO_CLOUD_NO_BROADCAST);
            }
        }
    }

    /**
     * @brief notify the error status to cloud
     * @param errorType type of the error
     */
    public void processNotifyErrorStatusToCloud(int errorType) {
        int broadcastCount = DATA_VALUE_ZERO;
        try {
            broadcastCount = mCloudCallbacks.beginBroadcast();
            String logInfo = "processNotifyErrorStatusToCloud broadcastCount:" + broadcastCount
                    + ";errorType:" + errorType;
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_PROCESS_NOTIFY_ERROR_STATUS_TO_CLOUD_INFO, logInfo);
            for (int index = PersonalAccountServiceConstants.STARTING_INDEX_ZERO;
                 index < broadcastCount; index++) {
                logInfo = "Index:" + index + ";errorType:" + errorType;
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_PROCESS_NOTIFY_ERROR_STATUS_TO_CLOUD_ERROR_TYPE, logInfo);
                broadCastErrorStatusToCloud(index, errorType);
            }
        } catch (IllegalStateException illegalStateException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_PROCESS_NOTIFY_ERROR_STATUS_TO_CLOUD_EXCEPTION,
                    illegalStateException.getMessage());
        } finally {
            if (broadcastCount > ZERO_LENGTH) {
                mCloudCallbacks.finishBroadcast();
            } else {
                sLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_PROCESS_NOTIFY_ERROR_STATUS_TO_CLOUD_NO_BROADCAST);
            }
        }
    }

    /**
     * @brief Notify the sync type change
     * @param key key
     */
    public void processNotifySyncTypeChange(String key) {
        try {
            if (key.equalsIgnoreCase(CLOUD_DOWNLOAD_SYNC_TYPE_KEY)) {
                int downloadSyncType = getDownloadSyncType();
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_NOTIFY_DOWNLOAD_SYNC_TYPE_CHANGE, downloadSyncType);
                int broadcastCount = DATA_VALUE_ZERO;
                try {
                    broadcastCount = mCloudCallbacks.beginBroadcast();
                    for (int index = PersonalAccountServiceConstants.STARTING_INDEX_ZERO;
                         index < broadcastCount; index++) {
                        sLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_MANAGER_NOTIFY_DOWNLOAD_SYNC_TYPE_CHANGE, downloadSyncType);
                        mCloudCallbacks.getBroadcastItem(index)
                                .onDownloadSyncTypeChange(downloadSyncType);
                    }
                } catch (IllegalStateException illegalStateException) {
                    processSyncTypeErrorStatus(key);
                    sLogUtility.warn(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_NOTIFY_DOW_SYNC_TYPE_CHANGE_EXCE, illegalStateException.getMessage());
                } finally {
                    if (broadcastCount > ZERO_LENGTH) {
                        mCloudCallbacks.finishBroadcast();
                    } else {
                        sLogUtility.warn(PersonalAccountLogUtilityConstants
                                .PA_MANAGER_NOTIFY_SYNC_TYPE_CHANGE_BROADCAST_COUNT_ZERO);
                    }
                }

            } else if (key.equalsIgnoreCase(CLOUD_UPLOAD_SYNC_TYPE_KEY)) {
                int uploadSyncType = getUploadSyncType();
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_NOTIFY_UPLOAD_SYNC_TYPE_CHANGE, uploadSyncType);
                int broadcastCount = DATA_VALUE_ZERO;
                try {
                    broadcastCount = mCloudCallbacks.beginBroadcast();
                    for (int index = PersonalAccountServiceConstants.STARTING_INDEX_ZERO;
                         index < broadcastCount; index++) {
                        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_NOTIFY_UPLOAD_SYNC_TYPE_CHANGE,
                                uploadSyncType);
                        mCloudCallbacks.getBroadcastItem(index)
                                .onUploadSyncTypeChange(uploadSyncType);
                    }
                } catch (IllegalStateException illegalStateException) {
                    processSyncTypeErrorStatus(key);
                    sLogUtility.warn(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_NOTIFY_UP_SYNC_TYPE_CHANGE_EXCE, illegalStateException.getMessage());
                } finally {
                    if (broadcastCount > ZERO_LENGTH) {
                        mCloudCallbacks.finishBroadcast();
                    } else {
                        sLogUtility.warn(PersonalAccountLogUtilityConstants
                                .PA_MANAGER_NOTIFY_SYNC_TYPE_CHANGE_BROADCAST_COUNT_ZERO);
                    }
                }
            } else {
                sLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_NOTIFY_SYNC_TYPE_CHANGE_INVALID_KEY);
            }
        } catch (RemoteException exception) {
            processSyncTypeErrorStatus(key);
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_NOTIFY_SYNC_TYPE_CHANGE_EXCEPTION, exception.getMessage());
        }
    }

    /**
     * @brief process error status to secondPartyApp
     * @param key key type
     */
    private void processSyncTypeErrorStatus(String key) {
        if (key.equalsIgnoreCase(CLOUD_DOWNLOAD_SYNC_TYPE_KEY)) {
            processNotifyErrorStatusToCloud(SET_DOWNLOAD_SYNC_ERROR);
        } else if (key.equalsIgnoreCase(CLOUD_UPLOAD_SYNC_TYPE_KEY)) {
            processNotifyErrorStatusToCloud(SET_UPLOAD_SYNC_ERROR);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_PROCESS_SYNC_TYPE_ERROR_STATUS_NOT_VALID_ERROR_TYPE);
        }
    }


    /**
     * @brief Method for register call back.
     * @param personalAccountHmiCallback : IPersonalAccountListener implemented class instance.
     */
    public synchronized void registerCallback(IPersonalAccountListener personalAccountHmiCallback) {
        if (personalAccountHmiCallback != null) {
            mCallbacks.register(personalAccountHmiCallback);
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_REGISTER_CALLBACKS_SUCCESS);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_REGISTER_CALLBACKS_FAILED);
        }
    }

    /**
     * @brief Method for unRegisterCallback.
     * @param personalAccountHmiCallback : IPersonalAccountListener implemented class instance.
     */
    public void unRegisterCallback(IPersonalAccountListener personalAccountHmiCallback) {
        if (personalAccountHmiCallback != null) {
            mCallbacks.unregister(personalAccountHmiCallback);
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_UNREGISTER_CALLBACKS_SUCCESS);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_UNREGISTER_CALLBACKS_FAILED);
        }
    }

    /**
     * @brief Method to get all information about available accounts.
     * @return List&lt;PersonalAccountData&gt; : List of all account data.
     */
    public List<PersonalAccountData> getAllAccounts() {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_ALL_ACCOUNTS_ENTRY);
        List<PersonalAccountData> personalAccountDataList = mPersonalAccountDatabaseInstance
                .getAllAccounts();
        mSharedPreferences = mContext.getSharedPreferences(ACCOUNT_PREFERENCE, PRIVATE_MODE);
        for (int index = STARTING_INDEX_ACCOUNT_LIST; index < personalAccountDataList.size(); index++) {
            // Set active account status to account data list.
            PersonalAccountData personalAccountData = personalAccountDataList.get(index);
            int activeProfileId = mSharedPreferences.getInt(ACTIVE_PROFILE, 0);
            int accountId = personalAccountData.getId();
            String id = "ActiveProfId:" + activeProfileId + " AccountId" + accountId;
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_GET_ALL_ACCOUNTS_ID, id);

            if (accountId == activeProfileId) {
                personalAccountDataList.get(index).setSelected(SELECTED_TRUE);
            } else {
                personalAccountDataList.get(index).setSelected(SELECTED_FALSE);
            }
        }

        // Sort personal account data list by list order
        personalAccountDataList = sortAccountListOrder(personalAccountDataList);
        return personalAccountDataList;
    }

    /**
     * @brief Method to add new accounts.
     * @param accountName : account name.
     * @param avatarId : Avatar id.
     * @param preference : To decide whether to keep settings of current account or default account.
     * @return int : Status of operation; 1 for failure, 0 for success.
     */
    public int addAccount(String accountName, int avatarId, int preference) {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNT_ENTRY);
        mProfileChangeFromInit = OPERATION_FALSE;
        mAccountSwitchStatus = PersonalAccountConstants.ACCOUNT_SWITCH_NOT_COMPLETED;
        // eMMC writing
        PersonalAccountProviderManager.getInstance().setCanUpdate(true);
        if (preference == ACCOUNT_KEEP_CURRENT_PREFERENCE) {
            PersonalAccountProviderManager.getInstance()
                    .updateAllModuleSettingsUsingTransactions(CLEAR_MAP_FAILURE, mContext);
        } else {
            PersonalAccountProviderManager.getInstance()
                    .updateAllModuleSettingsUsingTransactions(CLEAR_MAP_SUCCESS, mContext);
        }

        Bundle bundle = new Bundle();
        int status;
        int currentActiveAccountId = mActiveAccountHistory.peek();
        saveCurrentActiveAccount(currentActiveAccountId);
        bundle.putInt(PersonalAccountServiceConstants.KEY_NEW_ACCOUNT_ID, currentActiveAccountId);
        broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGING, bundle);
        SharedPreferences.Editor editor = mSharedPreferences.edit();
        if (editor != null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNT_SHARED_PREF_EDITOR_NOT_NULL);
            editor.putBoolean(PROFILE_SWITCH_STATUS, false);
            editor.apply();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNT_SHARED_PREF_EDITOR_NULL);
        }
        int currentMaxAccountId = mPersonalAccountDatabaseInstance.getCurrentMaxAccountId();
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNT_MAX_ACCOUNT_ID,
                currentMaxAccountId);
        int newAccountId = currentMaxAccountId + INCREMENT_ACCOUNT_ID_BY_ONE;
        if (newAccountId == VALET_MODE_ID) {
            newAccountId = newAccountId + INCREMENT_ACCOUNT_ID_BY_ONE;
        }

        notifyProfilePropertyChange(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGING,
                PersonalAccountServiceConstants.INVALID_VALUE, newAccountId);
        String allIds = "currMaxAccId:" + currentActiveAccountId + " newAccId:" + newAccountId
                + " AvatarId:" + avatarId + " Preference:" + preference;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_ADD_ACCOUNT_PREFERENCE, allIds);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(newAccountId);
        personalAccountData.setName(accountName);
        PersonalAvatarData personalAvatarData = mPersonalAccountDatabaseInstance
                .getAccountAvatarData(avatarId);
        if (personalAvatarData != null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNT_AVATAR_DATA_NOT_NULL);
            personalAccountData.setAvatarData(personalAvatarData);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNT_AVATAR_DATA_NULL);
        }
        personalAccountData.setMemorySeat(DEFAULT_MEMORY_SEAT);
        personalAccountData.setSelected(SELECTED_TRUE);
        personalAccountData.setAccountStatus(CUSTOM_ACCOUNT);
        // get current active account id.
        if (preference == ACCOUNT_KEEP_CURRENT_PREFERENCE) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNT_ACCOUNT_KEEP_CURRENT);
            //get current active account details.
            PersonalAccountData currentActiveAccountData = mPersonalAccountDatabaseInstance
                    .getAccountData(currentActiveAccountId);
            personalAccountData.setPopUpSize(currentActiveAccountData.getPopUpSize());
            //Copy current account data preferences to new account data
            mPersonalAccountDatabaseInstance
                    .copyCurrentAccountDataToNewAccount(currentActiveAccountId, newAccountId);
            mProfilePreference = PersonalAccountListenerConstants.ProfileChangePreference
                    .ACCOUNT_KEEP_CURRENT;
        } else {
            personalAccountData.setPopUpSize(DEFAULT_POP_UP_SIZE);
            mProfilePreference = PersonalAccountListenerConstants.ProfileChangePreference
                    .ACCOUNT_DEFAULT;
        }
        saveActiveAccount(newAccountId);
        // Set account as active account.
        //mActiveAccountHistory.push(newAccountId);
        addAccountHistoryWithoutDuplicate(newAccountId);
        // Set account order.
        mAccountOrder.add(String.valueOf(newAccountId));

        //eMMC
        if (preference == ACCOUNT_KEEP_CURRENT_PREFERENCE) {
            PersonalAccountProviderManager.getInstance()
                    .updateModuleInfoMap(newAccountId);

            // for sxm
            PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
            personalAccountModuleInfo.setAccountId(newAccountId);
            personalAccountModuleInfo.setModuleId(MODULE_RADIO);
            personalAccountModuleInfo.setSettingKey(SXM_KEY);
            personalAccountModuleInfo.setSettingValue("");
            PersonalAccountProviderManager.getInstance()
                    .setModuleInfo(personalAccountModuleInfo, FROM_ADD_ACCOUNT, OPERATION_TRUE);

        } else {
            PersonalAccountProviderManager.getInstance().clearData();
        }
        PersonalAccountCpuCommManager.getInstance()
                .sendPersonalAccountProfileManagementReq(RADIO_PROFILE_REQUEST, getProfileNumberData(newAccountId));

        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_ADD_ACCOUNT_CURRENT_ACTIVE_ACCOUNT_ID, mActiveAccountHistory.peek());
        int accountCount = mPersonalAccountDatabaseInstance.accountCount();
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNT_ACCOUNT_COUNT,
                accountCount);
        if (accountCount <= DB_MAX_SIZE) {
            if (mPersonalAccountDatabaseInstance.addAccount(personalAccountData) == DB_FAILURE) {
                status = OperationStatus.FAILURE;
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNT_STATUS_FAILURE);
            } else {
                status = OperationStatus.SUCCESS;
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNT_STATUS_SUCCESS);
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNT_ACCOUNT_COUNT_MAX_REACHED);
            status = OperationStatus.FAILURE_MAX_REACHED;
        }
        if (status == 0) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_ADD_ACCOUNT_SEND_MEMSEAT_ACTIVATON_ACCOUND_ID,
                    newAccountId);
            sendMemorySeatActivationRequestToVcpu(newAccountId, DATA_VALUE_ZERO, OTHER_FUNCTION);
        }
        saveSharedPreference();
        broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_ACCOUNT_HMI, bundle);
        broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED, bundle);
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNT_STATUS, status);
        setStatusBarIcon(newAccountId);
        return status;
    }

    /**
     * @brief Method to add new accounts.
     * @param accountName : account name.
     * @param avatarId : Avatar id.
     * @return int : Account creation status -1 for ADD_PROFILE_FAILED,
     *               greater than zero for success, -2 for ADD_PROFILE_FAILURE_MAX_REACHED.
     */
    public int addAccounts(String accountName, int avatarId, int cloudAccountStatus) {
        int status = OperationStatus.FAILURE;
        if (!getOnAppStopStatus()) {
            PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_TRUE);
            processNotifyErrorStatusToCloud(SET_PROFILE_LOCKED);
            int currentActiveAccountId = mActiveAccountHistory.peek();
            saveCurrentActiveAccount(currentActiveAccountId);
            String accountDetails = "ActiveAccId:" + currentActiveAccountId + "CloudAccSts:" + cloudAccountStatus;
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNTS_CURRENT_ACTIVE_ACCOUNT_ID,
                    accountDetails);
            SharedPreferences.Editor editor = mSharedPreferences.edit();
            if (editor != null) {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNTS_SHARED_PREF_EDITOR_NOT_NULL);
                editor.putBoolean(PROFILE_SWITCH_STATUS, false);
                editor.apply();
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNTS_SHARED_PREF_EDITOR_NULL);
            }
            int currentMaxAccountId = mPersonalAccountDatabaseInstance.getCurrentMaxAccountId();
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNTS_MAX_ACCOUNT_ID,
                    currentMaxAccountId);
            int newAccountId = currentMaxAccountId + INCREMENT_ACCOUNT_ID_BY_ONE;
            if (newAccountId == VALET_MODE_ID) {
                newAccountId = newAccountId + INCREMENT_ACCOUNT_ID_BY_ONE;
            }

            notifyProfilePropertyChange(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGING,
                    PersonalAccountServiceConstants.INVALID_VALUE, newAccountId);

            String addAccountsDetails = "addAccounts currentAccountId " + currentMaxAccountId + "newAccountId"
                    + newAccountId;
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_ADD_ACCOUNTS_DETAILS, addAccountsDetails);

            PersonalAccountData personalAccountData = new PersonalAccountData();
            personalAccountData.setId(newAccountId);
            personalAccountData.setName(accountName);
            PersonalAvatarData personalAvatarData = mPersonalAccountDatabaseInstance
                    .getAccountAvatarData(avatarId);
            if (personalAvatarData != null) {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNT_AVATAR_DATA_NOT_NULL);
                personalAccountData.setAvatarData(personalAvatarData);
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNT_AVATAR_DATA_NULL);
            }
            personalAccountData.setPopUpSize(DEFAULT_POP_UP_SIZE);
            personalAccountData.setMemorySeat(DEFAULT_MEMORY_SEAT);
            personalAccountData.setSelected(SELECTED_TRUE);
            personalAccountData.setAccountStatus(CUSTOM_ACCOUNT);
            personalAccountData.setTutorialStatus(TUTORIAL_NOT_COMPLETED);
            personalAccountData.setCpaConnect(cloudAccountStatus);

            //add new account id to last
            mActiveAccountHistory.add(newAccountId);
            // Set account order.
            mAccountOrder.add(String.valueOf(newAccountId));
            PersonalAccountCpuCommManager.getInstance()
                    .sendPersonalAccountProfileManagementReq(RADIO_PROFILE_REQUEST, getProfileNumberData(newAccountId));
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNT_ACCOUNT_COUNT,
                    mPersonalAccountDatabaseInstance.accountCount());
            if (mPersonalAccountDatabaseInstance.accountCount() <= DB_MAX_SIZE) {
                if (mPersonalAccountDatabaseInstance.addAccount(personalAccountData) == DB_FAILURE) {
                    status = OperationStatus.ADD_PROFILE_FAILED;
                    sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNT_STATUS_FAILURE);
                } else {
                    status = newAccountId;
                    mPersonalAccountPreference.saveLastCreatedAccountId(newAccountId);
                    sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNT_STATUS_SUCCESS);
                }
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNT_ACCOUNT_COUNT_MAX_REACHED);
                status = OperationStatus.ADD_PROFILE_FAILURE_MAX_REACHED;
            }

            saveSharedPreference();

            if (status > DATA_VALUE_ZERO) {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_MANAGER_ADD_ACCOUNT_SEND_MEMSEAT_ACTIVATON_ACCOUND_ID,
                        newAccountId);
                sendMemorySeatActivationRequestToVcpu(newAccountId, DATA_VALUE_ZERO, OTHER_FUNCTION);
            }

            if (isValidConnectedProfileModel()) {
                processNotifyProfileListToCloud();
            }
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNT_STATUS, status);
            PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_FALSE);
            processNotifyErrorStatusToCloud(SET_PROFILE_UNLOCKED);
        }
        return status;
    }

    /**
     * @brief Method to add new accounts.
     * @param accountId : account id.
     * @param preference : To decide whether to keep settings of current account or default account.
     * @return int : Status of operation; 1 for failure, 0 for success.
     */
    public int addKeepCurrentRestoreDefaultDetails(int accountId, int preference) {
        int status = OperationStatus.FAILURE;
        if (!getOnAppStopStatus()) {
            mProfileChangeFromInit = OPERATION_FALSE;
            mProfileSwitch = OPERATION_FALSE;
            String data = "AccId:" + accountId + " Prefernece" + preference;
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_ADD_KEEP_CURRENT_RESTORE_DEFAULT_ACC_ID, data);
            PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_TRUE);
            processNotifyErrorStatusToCloud(SET_PROFILE_LOCKED);
            mAccountSwitchStatus = PersonalAccountConstants.ACCOUNT_SWITCH_NOT_COMPLETED;
            // eMMC writing
            PersonalAccountProviderManager.getInstance().setCanUpdate(true);
            if (preference == ACCOUNT_KEEP_CURRENT_PREFERENCE) {
                PersonalAccountProviderManager.getInstance()
                        .updateAllModuleSettingsUsingTransactions(CLEAR_MAP_FAILURE, mContext);
                if (isValidConnectedProfileModel()) {
                    PersonalAccountProviderManager.getInstance()
                            .updateAllSecondPartyAppModuleSettingsUsingTransactions(CLEAR_MAP_FAILURE,
                                    mContext);
                }
            } else {
                PersonalAccountProviderManager.getInstance()
                        .updateAllModuleSettingsUsingTransactions(CLEAR_MAP_SUCCESS, mContext);
                if (isValidConnectedProfileModel()) {
                    PersonalAccountProviderManager.getInstance()
                            .updateAllSecondPartyAppModuleSettingsUsingTransactions(CLEAR_MAP_SUCCESS, mContext);
                }
            }

            Bundle bundle = new Bundle();
            int currentActiveAccountId = mActiveAccountHistory.peek();
            saveCurrentActiveAccount(currentActiveAccountId);
            bundle.putInt(PersonalAccountServiceConstants.KEY_NEW_ACCOUNT_ID, currentActiveAccountId);
            broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGING, bundle);
            SharedPreferences.Editor editor = mSharedPreferences.edit();
            if (editor != null) {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_ADD_KEEP_CURRENT_RESTORE_DEFAULT_SHARED_PREF_EDITOR_NOT_NULL);
                editor.putBoolean(PROFILE_SWITCH_STATUS, false);
                editor.apply();
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_ADD_KEEP_CURRENT_RESTORE_DEFAULT_SHARED_PREF_EDITOR_NULL);
            }

            int newAccountId = accountId;

            String details = "addKeepCurrentRestoreDefaultDetails newAccountId"
                    + accountId + " preference = " + preference;
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_ADD_KEEP_CURRENT_RESTORE_DEFAULT_DETAILS, details);
            PersonalAccountData personalAccountData = mPersonalAccountDatabaseInstance
                    .getAccountData(newAccountId);
            // get current active account id.
            if (preference == ACCOUNT_KEEP_CURRENT_PREFERENCE) {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNT_ACCOUNT_KEEP_CURRENT);
                //get current active account details.
                PersonalAccountData currentActiveAccountData = mPersonalAccountDatabaseInstance
                        .getAccountData(currentActiveAccountId);
                personalAccountData.setPopUpSize(currentActiveAccountData.getPopUpSize());
                mPersonalAccountDatabaseInstance
                        .setPopupSize(personalAccountData.getPopUpSize(), personalAccountData.getId());
                //Copy current account data preferences to new account data
                mPersonalAccountDatabaseInstance
                        .copyCurrentAccountDataToNewAccount(currentActiveAccountId, newAccountId);
                //Copy current cloud data preferences to new account data
                mPersonalAccountDatabaseInstance
                        .copyCurrentCloudDataToNewAccount(currentActiveAccountId, newAccountId);
                PersonalAccountProviderManager.getInstance().clearEventKey();
                mProfilePreference = PersonalAccountListenerConstants.ProfileChangePreference
                        .ACCOUNT_KEEP_CURRENT;
                status = OperationStatus.SUCCESS;
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_RESTORE_DEFAULT);
                personalAccountData.setPopUpSize(DEFAULT_POP_UP_SIZE);
                mProfilePreference = PersonalAccountListenerConstants.ProfileChangePreference
                        .ACCOUNT_DEFAULT;
                status = OperationStatus.SUCCESS;
            }
            mPersonalAccountPreference.saveLastCreatedAccountId(DATA_VALUE_ZERO);
            saveActiveAccount(newAccountId);
            // Set account as active account.
            //mActiveAccountHistory.push(newAccountId);
            addAccountHistoryWithoutDuplicate(newAccountId);

            //eMMC
            if (preference == ACCOUNT_KEEP_CURRENT_PREFERENCE) {
                PersonalAccountProviderManager.getInstance()
                        .updateModuleInfoMap(newAccountId);
                PersonalAccountProviderManager.getInstance()
                        .updateCloudInfoMap(newAccountId);

                // for sxm
                PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
                personalAccountModuleInfo.setAccountId(newAccountId);
                personalAccountModuleInfo.setModuleId(MODULE_RADIO);
                personalAccountModuleInfo.setSettingKey(SXM_KEY);
                personalAccountModuleInfo.setSettingValue("");
                PersonalAccountProviderManager.getInstance()
                        .setModuleInfo(personalAccountModuleInfo, FROM_ADD_ACCOUNT, OPERATION_TRUE);

            } else {
                PersonalAccountProviderManager.getInstance().clearData();
                PersonalAccountProviderManager.getInstance().clearCloudAccountData();
            }
            PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_FALSE);
            processNotifyErrorStatusToCloud(SET_PROFILE_UNLOCKED);
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_ADD_ACCOUNT_CURRENT_ACTIVE_ACCOUNT_ID, mActiveAccountHistory.peek());
            saveSharedPreference();
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_ADD_KEEP_CURRENT_RESTORE_DEFAULT_ACC_ORDER, Arrays.toString(mAccountOrder.toArray()));
            broadcastCallback(PersonalAccountListenerConstants
                    .OperationStatus.ACCOUNT_CHANGED_VIA_ACCOUNT_HMI, bundle);
            broadcastCallback(PersonalAccountListenerConstants
                    .OperationStatus.ACCOUNT_DATA_LOADED, bundle);
            broadcastEventNotificationCallback(PersonalAccountListenerConstants
                    .OperationStatus.PROFILE_CREATION_COMPLETE);
            if (isValidConnectedProfileModel()) {
                notifyAllProfileChangeToCloud(personalAccountData, OPERATION_FALSE);
            }
            if (getCloudConnectionStatus()) {
                notifyAppEvent(PersonalAccountConstants.AppEventType.LOCAL_PROFILE_CREATION_COMPLETE);
            } else {
                notifyAppEvent(PersonalAccountConstants.AppEventType.TUTORIAL_REQUEST);
            }
            setStatusBarIcon(newAccountId);
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ACCOUNT_STATUS, status);
        }
        return status;
    }

    /**
     * @brief Method to delete an existing account.
     * @param accountId : id of account.
     * @return int : Status of operation.
     */
    public int deleteAccount(int accountId) {
        int status = OperationStatus.FAILURE;
        if (!getOnAppStopStatus()) {
            //ProfileManagementRequest
            PersonalAccountCpuCommManager.getInstance()
                    .sendPersonalAccountProfileManagementReq(RADIO_DELETE_REQUEST, getProfileNumberData(accountId));

            mAccountSwitchStatus = PersonalAccountConstants.ACCOUNT_SWITCH_NOT_COMPLETED;
            mProfileChangeFromInit = OPERATION_FALSE;
            mProfileSwitch = OPERATION_FALSE;
            PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_TRUE);
            processNotifyErrorStatusToCloud(SET_PROFILE_LOCKED);
            SharedPreferences.Editor editor = mSharedPreferences.edit();
            if (editor != null) {
                editor.putBoolean(PROFILE_SWITCH_STATUS, false);
                editor.apply();
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_DELETE_ACCOUNT_EDITOR_NULL);
            }
            Bundle params = new Bundle();
            params.putInt(PersonalAccountServiceConstants.KEY_DELETED_ACCOUNT_ID, accountId);
            broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGING, params);
            notifyProfilePropertyChange(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DELETING,
                    PersonalAccountServiceConstants.INVALID_VALUE, accountId);
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_DELETE_ACCOUNT_ID, accountId);
            mSiriusXmProfileKey = PersonalAccountProviderManager.getInstance().getSxmKey();
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_DELETE_ACCOUNT_SXM_PROFILE_KEY,
                    mSiriusXmProfileKey);
            if (accountId != INVALID_ACCOUNT_ID && mVehicleConfigManager != null) {
                int vehicleModel = mVehicleConfigManager.getVehicleModel();
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_DELETE_ACCOUNT_VEHICLE_MODEL, vehicleModel);
                if (vehicleModel == PersonalAccountConstants.VehicleLineConfiguration.TORO
                        || vehicleModel == PersonalAccountConstants.VehicleLineConfiguration.STRADA) {
                    status = deleteWhenMemorySeatIsNotPresent(accountId);
                } else {
                    // Implementation for memory seat cases
                    status = deleteWhenMemorySeatIsNotPresent(accountId);
                }
                if (status == OperationStatus.SUCCESS) {
                    mLastDeletedAccountId = accountId;
                    //eMMC
                    PersonalAccountProviderManager.getInstance().clearData();
                    PersonalAccountProviderManager.getInstance().clearCloudAccountData();
                    setProfileSaveRecall(PersonalAccountServiceConstants.DELETE_PROFILE);
                    saveActiveAccount(mActiveAccountHistory.peek());
                    saveCurrentActiveAccount(mActiveAccountHistory.peek());
                    setRestoreDefaultSettingReqValues(IN_ACTIVE);
                    if (isValidConnectedProfileModel()) {
                        processNotifyProfileListToCloud();
                    }
                }
            } else {
                sLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_DELETE_ACCOUNT_ID_NULL);
            }
            saveSharedPreference();
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_DELETE_ACCOUNT_STATUS, status);
            PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_FALSE);
            processNotifyErrorStatusToCloud(SET_PROFILE_UNLOCKED);
        }
        return status;
    }

    /**
     * @brief Method to get number of memory seat available in vehicle.
     * @return int : Number of memory seats.
     */
    public int getAvailableMemorySeatCount() {
        int memorySeatCount = mPersonalAccountDatabaseInstance.getAvailableMemorySeatCount();
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_AVAILABLE_MEMORY_SEAT_COUNT,
                memorySeatCount);
        return memorySeatCount;
    }

    /**
     * @brief Method to set active account using account id.
     * @param accountId : id of account.
     * @param  fromPersonalAccount : status for checking topActivity is PA or not
     * @param  fromClearPersonalDataInWl : status for checking cPersonalData in WL
     * @return int : Status of operation.
     */
    public synchronized int setActiveAccount(int accountId,
                                             boolean fromPersonalAccount,
                                             boolean fromClearPersonalDataInWl) {
        int status = OperationStatus.SUCCESS;
        if (!getOnAppStopStatus()) {
            mProfileChangeFromInit = OPERATION_FALSE;
            mProfileSwitch = OPERATION_TRUE;
            PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_TRUE);
            processNotifyErrorStatusToCloud(SET_PROFILE_LOCKED);
            mAccountSwitchStatus = PersonalAccountConstants.ACCOUNT_SWITCH_NOT_COMPLETED;
            if (fromPersonalAccount) {
                notifyProfilePropertyChange(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_SWITCHING,
                        PersonalAccountServiceConstants.INVALID_VALUE, accountId);
            }
            if (accountId != PersonalAccountServiceConstants.INVALID_ACCOUNT_ID) {

                setProfileSaveRecall(PersonalAccountServiceConstants.SAVE_PROFILE);
                setClearPersonalDataReqValues(IN_ACTIVE);
                setRestoreDefaultSettingReqValues(IN_ACTIVE);
                mIsProfileSwitched = true;
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SET_ACTIVE_ACCOUNT_ENTRY);
                //eMMC
                PersonalAccountProviderManager.getInstance().setCanUpdate(true);
                PersonalAccountProviderManager.getInstance()
                        .updateAllModuleSettingsUsingTransactions(CLEAR_MAP_SUCCESS, mContext);
                final Bundle params = new Bundle();
                params.putInt(PersonalAccountServiceConstants.KEY_NEW_ACCOUNT_ID, accountId);
                broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_SWITCHING, params);
                if (isValidConnectedProfileModel()) {
                    PersonalAccountProviderManager.getInstance()
                            .updateAllSecondPartyAppModuleSettingsUsingTransactions(CLEAR_MAP_SUCCESS, mContext);
                }
                if (fromClearPersonalDataInWl) {
                    mLastActiveAccountId = accountId;
                    mAccountSwitchStatus = PersonalAccountConstants.ACCOUNT_SWITCH_COMPLETED;
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MAN_INIT_LAST_ACTI_ACCOUNT_ID_FROM_CPD_IN_WL_TRU, mLastActiveAccountId);
                } else {

                    mLastActiveAccountId = mActiveAccountHistory.peek();
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MAN_INIT_LAST_ACTI_ACCOUNT_ID_FROM_CPD_IN_WL_FAL, mLastActiveAccountId);
                }

                boolean profileSwitch = mSharedPreferences.getBoolean(PROFILE_SWITCH_STATUS, true);
                if (!profileSwitch) {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MAN_INIT_SET_ACTIVE_ACCOUNT_TRUE_ID, accountId);
                    saveCurrentActiveAccount(accountId);
                } else {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MAN_INIT_SET_ACTIVE_ACCOUNT_FALSE_ID, mLastActiveAccountId);
                    saveCurrentActiveAccount(mLastActiveAccountId);
                }
                saveActiveAccount(accountId);
                SharedPreferences.Editor editor = mSharedPreferences.edit();
                if (editor != null) {
                    editor.putBoolean(PROFILE_SWITCH_STATUS, false);
                    editor.apply();
                } else {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_SET_ACTIVE_ACCOUNT_EDITOR_NULL);
                }
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_SET_ACTIVE_ACCOUNT_ID, accountId);
                if (mActiveAccountHistory.contains(accountId)) {
                    int indexOfCurrentAccountId = mActiveAccountHistory.indexOf(accountId);
                    int removedIndex = mActiveAccountHistory.remove(indexOfCurrentAccountId);
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_SET_ACTIVE_ACCOUNT_REMOVED_INDEX, removedIndex);
                }
                //mActiveAccountHistory.push(accountId);
                addAccountHistoryWithoutDuplicate(accountId);
                int driverDistractionStateStatus = getDriverDistractionState();
                if (driverDistractionStateStatus == PersonalAccountConstants.JudgmentState.NOT_RESTRICTED) {
                    sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SET_ACTIVE_ACCOUNT_NOT_RESTRICTED);
                    sendMemorySeatActivationRequestToVcpu(accountId, DATA_VALUE_ZERO, OTHER_FUNCTION);
                } else {
                    status = OperationStatus.SUCCESS_DRIVER_DISTRACTION_RESTRICTED;
                    sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SET_ACTIVE_ACCOUNT_RESTRICTED);
                }

                saveSharedPreference();
                boolean allocationStatus = allocateAccountDataToArrayMap(accountId);
                PersonalAccountCpuCommManager.getInstance()
                        .sendPersonalAccountProfileManagementReq(RADIO_PROFILE_REQUEST,
                                getProfileNumberData(accountId));
                if (allocationStatus) {
                    PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_FALSE);
                    processNotifyErrorStatusToCloud(SET_PROFILE_UNLOCKED);
                    mProfilePreference = PersonalAccountListenerConstants.ProfileChangePreference
                            .ACCOUNT_CHANGED_VIA_OTHER_OPERATION;
                    broadcastCallback(PersonalAccountListenerConstants
                            .OperationStatus.ACCOUNT_CHANGED_VIA_ACCOUNT_HMI, params);
                    broadcastCallback(PersonalAccountListenerConstants
                            .OperationStatus.ACCOUNT_DATA_LOADED, params);
                    if (isValidConnectedProfileModel()) {
                        allocateCloudAccountDataToArrayMap(accountId);
                        PersonalAccountData personalAccountData = getActiveAccount();
                        if (personalAccountData != null) {
                            notifyAllProfileChangeToCloud(personalAccountData, OPERATION_FALSE);
                        } else {
                            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SET_ACTIVE_ACCOUNT_DATA_NULL);
                        }
                    }
                }
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SET_ACTIVE_ACCOUNT_PA_INITIALISED_STATUS,
                        mPersonalAccountInitialised);
                setProfileSaveRecall(PersonalAccountServiceConstants.SAVE_PROFILE);
                setStatusBarIcon(accountId);
            } else {
                status = OperationStatus.FAILURE;
            }
        }
        return status;
    }

    /**
     * @brief notify ProfileChange to cloud
     * @param personalAccountData instance of PersonalAccountData
     */
    public void notifyAllProfileChangeToCloud(PersonalAccountData personalAccountData,
                                              boolean fromValetMode) {
        if (isValidConnectedProfileModel()) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_NOTIFY_ALL_PROFILE_CHANGE_TO_CLOUD_VALID_MODEL);
            try {
                if (personalAccountData.getAvatarData() != null) {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_NOTIFY_ALL_PROFILE_CHANGE_TO_CLOUD_VALID_MODEL_AVATAR_NOT_NULL);
                    String accountId = String.valueOf(personalAccountData.getId());
                    if (fromValetMode) {
                        accountId = VALUE_PROFILE_ID_VALET_MODE;
                    }
                    processNotifyProfileChangeToCloud(accountId,
                            getDefaultAccountName(personalAccountData.getName()),
                            getUriDetails(personalAccountData.getAvatarData().getFirstResourceId()));
                }
            } catch (NullPointerException e) {
                sLogUtility.warn(PersonalAccountLogUtilityConstants
                                .PA_MANAGER_NOTIFY_ALL_PROFILE_CHANGE_TO_CLOUD_VALID_MODEL_EXCEPTION,
                        e.getMessage());
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_NOTIFY_ALL_PROFILE_CHANGE_TO_CLOUD_NOT_VALID_MODEL);
        }
    }

    /**
     * @brief Method to send cpu signal to Vcpu for first time memory seat activation for
     *        WL vehicles only
     * @param accountId : integer value for accountId
     * @param memorySeatNumber : memory seat number used when
     *                          seat activation through edit profile screen
     * @param fromWhichFn : fromWhichFn denoted for seat activation through edit profile screen
     *                      or other screen
     */
    private void sendMemorySeatActivationRequestToVcpu(int accountId,
                                                       int memorySeatNumber,
                                                       int fromWhichFn) {
        String info = "REQUEST_TO_VCPU_ACCOUNT_ID:" + accountId + ";memorySeatNumber:" + memorySeatNumber
                + ";fromWhichFn:" + fromWhichFn;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_SEND_MEMORY_SEAT_ACTIVATION_REQUEST_TO_VCPU_FROM_WHICH_FN, info);
        int vehicleModel = PersonalAccountVehicleConfigManager.getInstance()
                .getVehicleModelString();
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_SEND_MEM_SEAT_ACTIVTN_REQ_TO_VCPU_VEHICLE_MODEL, vehicleModel);
        if (PersonalAccountManager.getAccountManagerInstance()
                .isValidInitiatedMemorySeatModel(vehicleModel)
                && mVehicleConfigManager.getMemorySetRecallProxi()
                != PersonalAccountConstants.DEFAULT_MEMORY_SEAT_PROXI_VALUE) {
            if (fromWhichFn == OTHER_FUNCTION) {
                int mCurrentAccountMemorySeatPosition = mPersonalAccountDatabaseInstance.getMemorySeat(accountId);
                mCurrentProfileMemorySeatPosition = mCurrentAccountMemorySeatPosition;
            } else {
                mCurrentProfileMemorySeatPosition = memorySeatNumber;
            }
            sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_SEND_MEMORY_SEAT_ACTIVATION_REQUEST_TO_VCPU_MEMORY_SEAT_POSITION,
                    mCurrentProfileMemorySeatPosition);
            processTimeHandler(mCurrentProfileMemorySeatPosition);
        }
    }

    /**
     * @brief Method to process timers
     *
     */
    private void processTimeHandler(int currentAccountMemorySeatPosition) {
        mPersonalAccountTimerHandler.beginTimer(currentAccountMemorySeatPosition);
    }

    /**
     * Method to create account for WL vehicles
     *
     */
    public void createAccountForWlVehicles() {
        int vehicleModel = PersonalAccountVehicleConfigManager.getInstance()
                .getVehicleModelString();
        int accountId = mSharedPreferences.getInt(ACTIVE_PROFILE, 0);
        int status = mPersonalAccountDatabaseInstance.createAccountForVehicleModel(vehicleModel, mAccountOrder);
        if (status == OPERATION_SUCCESS) {
            addDefaultDriverProfileIdToPreference(DRIVER_ONE_ID, DEFAULT_ACCOUNT_ID);
            addDefaultDriverProfileIdToPreference(DRIVER_TWO_ID, DEFAULT_SECOND_ACCOUNT_ID);
            //add WL account id to mAccountOrder
            mAccountOrder.add(String.valueOf(DEFAULT_SECOND_ACCOUNT_ID));
            saveSharedPreference();

            mSharedPreferences = mContext.getSharedPreferences(ACCOUNT_PREFERENCE, PRIVATE_MODE);
            if (mSharedPreferences != null) {
                int valetModeStatus = valetModeStatus();
                if (valetModeStatus == PersonalAccountConstants.VALET_MODE_NOT_ACTIVE) {

                    sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_INIT_GET_ACTIVE_ID_FROM_SHARED_PREF,
                            accountId);
                    sendMemorySeatActivationRequestToVcpu(accountId, DATA_VALUE_ZERO, OTHER_FUNCTION);
                }
            }
        } else {
            if (PersonalAccountManager.getAccountManagerInstance()
                    .isValidInitiatedMemorySeatModel(vehicleModel)
                    && mVehicleConfigManager.getMemorySetRecallProxi()
                    != PersonalAccountConstants.DEFAULT_MEMORY_SEAT_PROXI_VALUE) {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ACCNT_FOR_WL_MEMSEAT_ACTIVATION_REQ,
                        accountId);
                sendMemorySeatActivationRequestToVcpu(accountId, DATA_VALUE_ZERO, OTHER_FUNCTION);
            }
        }
    }


    /**
     * Method to save current active account id to preference
     * @param lastActiveAccountId instance of account id
     */
    private void saveCurrentActiveAccount(int lastActiveAccountId) {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SAVE_CURRENT_ACTIVE_ACCOUNT_LAST_DELETED_ID,
                lastActiveAccountId);
        if (mSharedPreferences != null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_SAVE_CURRENT_ACTIVE_ACCOUNT_SHARED_PREF_NOT_NULL);
            SharedPreferences.Editor editor = mSharedPreferences.edit();
            if (editor != null) {
                editor.putInt(CURRENT_ACTIVE_PROFILE, lastActiveAccountId);
                editor.apply();
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_SAVE_CURRENT_ACTIVE_ACCOUNT_EDITOR_NULL);
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_SAVE_CURRENT_ACTIVE_ACCOUNT_SHARED_PREF_NULL);
        }
    }

    /**
     * Method to save active account id to preference
     * @param activeAccountId instance of account id
     */
    private void saveActiveAccount(int activeAccountId) {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SAVE_CURRENT_ACTIVE_ACCOUNT_LAST_DELETED_ID,
                activeAccountId);
        if (mSharedPreferences != null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_SAVE_CURRENT_ACTIVE_ACCOUNT_SHARED_PREF_NOT_NULL);
            SharedPreferences.Editor editor = mSharedPreferences.edit();
            if (editor != null) {
                editor.putInt(ACTIVE_PROFILE, activeAccountId);
                editor.apply();
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_SAVE_ACTIVE_ACCOUNT_EDITOR_NULL);
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_SAVE_CURRENT_ACTIVE_ACCOUNT_SHARED_PREF_NULL);
        }
    }

    /**
     * @brief Method to get active account data.
     * @return PersonalAccountData: Account data of active account.
     */
    @Nullable
    public PersonalAccountData getActiveAccount() {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_ACTIVE_ACCOUNT_ENTRY);
        PersonalAccountData personalAccountData = null;
        if (mActiveAccountHistory != null && !mActiveAccountHistory.isEmpty()) {
            personalAccountData = getPersonalAccountActiveData();
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_ACTIVE_ACCOUNT_HISTORY_NOT_NULL);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_ACTIVE_ACCOUNT_HISTORY_NULL);
        }
        // Valet mode resource id
        if (valetModeStatus() == VALET_MODE_ACTIVE && personalAccountData != null) {
            PersonalAvatarData avatarData = personalAccountData.getAvatarData();
            if (avatarData != null) {
                avatarData.setFirstResourceId(VALET_MODE_RESOURCE_ID);
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_ACTIVE_ACCOUNT_AVATAR_DATA_NULL);
            }
        }
        if (personalAccountData != null) {
            mCurrentActiveProfile = personalAccountData;
        }
        return personalAccountData;
    }

    /**
     * @brief Method to get current active account.
     * @return mCurrentActiveProfile
     */
    public PersonalAccountData getCurrentActiveProfile() {
        if (mCurrentActiveProfile == null) {
            getActiveAccount();
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_GET_CURRENT_ACTIVE_PROFILE_ID, mCurrentActiveProfile.getId());
        return mCurrentActiveProfile;
    }

    /**
     * Function to get the active accounts personal data
     * @return PersonalAccountData: Account data of active account.
     */
    private PersonalAccountData getPersonalAccountActiveData() {
        PersonalAccountData personalAccountData;
        int activeAccount = mActiveAccountHistory.peek();
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_GET_ACTIVE_ACCOUNT_ID, activeAccount);
        personalAccountData = mPersonalAccountDatabaseInstance
                .getAccountData(activeAccount);
        if (personalAccountData != null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_GET_ACTIVE_ACCOUNT_STATUS, personalAccountData.getAccountStatus());
        }
        return personalAccountData;
    }

    /**
     * @brief Method to get account details of account id.
     * @param accountId : id of account
     * @return PersonalAccountData : Account data of given account.
     */
    @Nullable
    public PersonalAccountData getAccountData(int accountId) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_GET_ACCOUNT_DATA_ID, accountId);
        PersonalAccountData personalAccountData = mPersonalAccountDatabaseInstance
                .getAccountData(accountId);
        if (personalAccountData != null) {
            if (mActiveAccountHistory != null) {
                if (mActiveAccountHistory.peek() == accountId) {
                    personalAccountData.setSelected(SELECTED_TRUE);
                    sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_ACCOUNT_DATA_SELECTED_TRUE);
                } else {
                    personalAccountData.setSelected(SELECTED_FALSE);
                    sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_ACCOUNT_DATA_SELECTED_FALSE);
                }
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_GET_ACCOUNT_DATA_HISTORY_NULL);
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_GET_ACCOUNT_DATA_NULL);
        }
        return personalAccountData;
    }

    /**
     * @brief Method to get available avatars.
     * @return List&lt;PersonalAvatarData&gt; : List of available avatar data instance.
     */
    public List<PersonalAvatarData> getAvailableAvatars() {
        return mPersonalAccountDatabaseInstance.getAvailableAvatar();
    }

    /**
     * @brief Method to get available avatar category.
     * @return List&lt;PersonalAvatarData&gt; : List of available avatar category data instance.
     */
    public List<PersonalAvatarData> getAvatarCategories(boolean editAvatarFlag, int selectedAvatarId) {
        return mPersonalAccountDatabaseInstance.getAllAvatarCategory(editAvatarFlag, selectedAvatarId);
    }

    /**
     * @brief Method to get available avatar category.
     * @return List&lt;PersonalAvatarData&gt; : List of available avatar category data instance.
     */
    public List<PersonalAvatarData> getAvatarByCategory(String category) {
        return mPersonalAccountDatabaseInstance.getAllAvatarsByCategory(category);
    }

    /**
     * @brief Method to change account avatar.
     * @param accountId : id of account.
     * @param avatarId : Avatar id.
     * @return int : Status of operation.
     */
    public int setAccountAvatar(int accountId, int avatarId) {
        int status;
        PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_TRUE);
        processNotifyErrorStatusToCloud(SET_PROFILE_LOCKED);
        String id = "AvatarId:" + avatarId + " AccountId:" + accountId;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_SET_ACCOUNT_AVATAR_ID, id);
        int setAccountAvatarStatus = mPersonalAccountDatabaseInstance.setAccountAvatar(avatarId, accountId);
        if (setAccountAvatarStatus == DB_FAILURE) {
            status = OperationStatus.FAILURE;
        } else {
            status = OperationStatus.SUCCESS;
            setStatusBarIcon(accountId);
            PersonalAccountData personalAccountData = getActiveAccount();
            if (personalAccountData != null) {
                notifyAllProfileChangeToCloud(personalAccountData, OPERATION_FALSE);
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_SET_ACCOUNT_AVATAR_DATA_NULL);
            }
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_SET_ACCOUNT_AVATAR_STATUS, status);
        PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_FALSE);
        processNotifyErrorStatusToCloud(SET_PROFILE_UNLOCKED);
        return status;
    }

    /**
     * @brief Method to change memory seat assigned to a account.
     * @param accountId : id of account.
     * @param memorySeatNumber : Memory seat number.
     * @return int : Status of operation.
     */
    public int setAccountMemorySeat(int accountId, int memorySeatNumber) {
        return memorySeatUpdateProcess(accountId, memorySeatNumber);
    }


    /**
     * @brief Method to change memory seat assigned to a account.
     * @param accountId : id of account.
     * @param memorySeatNumber : Memory seat number.
     * @return int : Status of operation.
     */
    public int setHardKeyMemorySeatToAccount(int accountId, int memorySeatNumber) {
        return memorySeatUpdateProcess(accountId, memorySeatNumber);
    }

    /**
     * @brief Method to prepare memory seat update process .
     * @param accountId : id of account.
     * @param memorySeatNumber : Memory seat number.
     * @return int : Status of operation.
     * */
    private int memorySeatUpdateProcess(int accountId, int memorySeatNumber) {
        int status;
        String memorySeatDetails = "AccountId:" + accountId + " MemoryNum:" + memorySeatNumber;
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SET_MEMORY_SEAT_UPDATE_PROCESS_ACCOUNT_ID,
                memorySeatDetails);
        if (memorySeatNumber > 0) {
            status = memorySeatUpdateProcessForMemorySeatNumberNotZero(accountId, memorySeatNumber);
        } else {
            if (mPersonalAccountDatabaseInstance.accountCount() > ACCOUNT_TABLE_TWO) {
                PersonalAccountData currentPersonalAccountData = getAccountData(accountId);
                status = processMemorySeatAllocation(currentPersonalAccountData, accountId, memorySeatNumber);
            } else {
                status = OperationStatus.FAILURE;
            }
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SET_MEMORY_SEAT_UPDATE_PROCESS_STATUS,
                status);
        return status;
    }

    /**
     * @brief Method to update memory seat numbers .
     * @param accountId : id of account.
     * @param memorySeatNumber : Memory seat number.
     * @return int : Status of operation.
     * */
    private int memorySeatUpdateProcessForMemorySeatNumbers(int accountId, int memorySeatNumber) {
        int status;
        String memorySeatDetails = "AccountId:" + accountId + " MemoryNum:" + memorySeatNumber;
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SET_MEMORY_SEAT_UPDATE_PROCESS_ACCOUNT_ID,
                memorySeatDetails);
        if (mPersonalAccountDatabaseInstance.setAccountMemorySeat(memorySeatNumber,
                accountId) == DB_FAILURE) {
            status = OperationStatus.FAILURE;
        } else {
            status = OperationStatus.SUCCESS;
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SET_MEMORY_SEAT_UPDATE_PROCESS_STATUS,
                status);
        return status;
    }


    /**
     * @brief Method to update non zero memory seat .
     * @param accountId : id of account.
     * @param memorySeatNumber : Memory seat number.
     * @return int : Status of operation.
     * */
    private int memorySeatUpdateProcessForMemorySeatNumberNotZero(int accountId, int memorySeatNumber) {
        String memorySeatDetails = "AccountId:" + accountId + " MemoryNum:" + memorySeatNumber;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_SET_MEMORY_SEAT_UPDATE_PROCESS_NOT_ZERO_ACCOUNT_ID, memorySeatDetails);
        PersonalAccountData selectedMemorySeatPreviousAccountData = mPersonalAccountDatabaseInstance
                .getAccountDataByMemorySeat(memorySeatNumber);
        int status;
        if (mPersonalAccountDatabaseInstance.setAccountMemorySeat(DATA_VALUE_ZERO,
                selectedMemorySeatPreviousAccountData.getId()) == DB_FAILURE) {
            status = OperationStatus.FAILURE;
        } else {
            status = allocateMemorySeatToOtherProfile(accountId, memorySeatNumber);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_SET_MEMORY_SEAT_UPDATE_PROCESS_NOT_ZEOR_STATUS, status);
        return status;
    }

    /**
     * @brief Method to allocate memory seat remaining profiles .
     * @param accountId : id of account.
     * @param memorySeatNumber : Memory seat number.
     * @return int : Status of operation.
     * */
    private int allocateMemorySeatToOtherProfile(int accountId, int memorySeatNumber) {
        int status;
        String memorySeatDetails = "AccountId:" + accountId + " MemoryNum:" + memorySeatNumber;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_ALLOCATE_MEM_SEAT_TO_OTHER_ACC_ID, memorySeatDetails);
        PersonalAccountData currentPersonalAccountData = getAccountData(accountId);
        if (currentPersonalAccountData.getMemorySeat() > DATA_VALUE_ZERO) {
            status = processMemorySeatAllocation(currentPersonalAccountData, accountId, memorySeatNumber);
        } else {
            status = memorySeatUpdateProcessForMemorySeatNumbers(accountId, memorySeatNumber);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_ALLOCATE_MEM_SEAT_TO_OTHER_STATUS, status);
        return status;
    }

    /**
     * @brief Method to process the memory seat allocation.
     * @param currentPersonalAccountData : instance of PersonalAccountData
     * @param accountId : id of account.
     * @param memorySeatNumber : Memory seat number.
     * @return int : Status of operation.
     * */
    private int processMemorySeatAllocation(PersonalAccountData currentPersonalAccountData,
                                            int accountId,
                                            int memorySeatNumber) {
        int status = OperationStatus.FAILURE;
        int currentAccountExistingMemorySeat = currentPersonalAccountData.getMemorySeat();
        String memorySeatDetails = "CurrentAccExisMemorySeat:" + currentAccountExistingMemorySeat
                + " AccountId:" + accountId + " MemoryNum:" + memorySeatNumber;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_PROCESS_MEM_SEAT_ALLOCATE_CURR_SEAT, memorySeatDetails);
        for (int i = 0; i < mAccountOrder.size(); i++) {
            PersonalAccountData personalAccountData = mPersonalAccountDatabaseInstance
                    .getAccountData(Integer
                            .parseInt(mAccountOrder.get(i)));
            if (personalAccountData.getMemorySeat() == 0) {
                if (mPersonalAccountDatabaseInstance.setAccountMemorySeat(currentAccountExistingMemorySeat,
                        personalAccountData.getId()) == DB_FAILURE) {
                    status = OperationStatus.FAILURE;
                } else {
                    status = memorySeatUpdateProcessForMemorySeatNumbers(accountId, memorySeatNumber);
                }
                break;
            }
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_PROCESS_MEM_SEAT_ALLOCATE_STATUS, status);
        return status;
    }

    /**
     * @brief allocate accountData to arrayMap
     * @param accountId : id account profile
     * @return status
     */
    private synchronized boolean allocateAccountDataToArrayMap(int accountId) {
        boolean status = OPERATION_FALSE;
        if (accountId != PersonalAccountServiceConstants.INVALID_ACCOUNT_ID) {
            List<PersonalAccountModuleInfo> personalAccountModuleInfoList = mPersonalAccountDatabaseInstance
                    .getAllAccountDataListByAccountId(accountId);
            String data = "Size:" + personalAccountModuleInfoList.size() + " Accid:" + accountId;
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_INFOLIST_SIZE, data);
            for (PersonalAccountModuleInfo personalAccountModuleInfo : personalAccountModuleInfoList) {
                PersonalAccountProviderManager.getInstance()
                        .setModuleInfo(personalAccountModuleInfo, MANAGER_CLASS, OPERATION_FALSE);
            }
            status = OPERATION_TRUE;
        }
        return status;
    }

    /**
     * @brief allocate cloudAccountData to arrayMap
     * @param accountId : id account profile
     * @return status of allocation process
     */
    private synchronized boolean allocateCloudAccountDataToArrayMap(int accountId) {
        boolean status = OPERATION_FALSE;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_ALLOCATE_CLOUD_ACCOUNT_DATA_TO_ARRAY_MAP_ENTRY);
        if (accountId != PersonalAccountServiceConstants.INVALID_ACCOUNT_ID) {
            status = OPERATION_TRUE;
            List<PersonalAccountModuleInfo> personalAccountModuleInfoList = mPersonalAccountDatabaseInstance
                    .getAllSecondPartyAppDataListByAccountId(accountId);
            for (PersonalAccountModuleInfo personalAccountModuleInfo : personalAccountModuleInfoList) {
                PersonalAccountProviderManager.getInstance()
                        .setCloudAccountDataInfo(personalAccountModuleInfo, MANAGER_CLASS);
            }
        }
        return status;
    }


    /**
     * @brief allocate accountData to arrayMap
     * @param accountId : id account profile
     * @return status
     */
    private synchronized boolean allocateModuleDataToArrayMap(int accountId) {
        boolean status = OPERATION_FALSE;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_ALLOCATE_MODULE_DATA_TO_ARRAY_MAP_ID, accountId);
        if (accountId != PersonalAccountServiceConstants.INVALID_ACCOUNT_ID) {
            status = OPERATION_TRUE;
            List<PersonalAccountModuleInfo> personalAccountModuleInfoList = mPersonalAccountDatabaseInstance
                    .getModuleDataListByAccountId(accountId);
            for (PersonalAccountModuleInfo personalAccountModuleInfo : personalAccountModuleInfoList) {
                PersonalAccountProviderManager.getInstance()
                        .setModuleInfo(personalAccountModuleInfo, FOR_DEALER_MODE, OPERATION_TRUE);
            }
        }
        return status;
    }


    /**
     * @brief Method to change account name assigned to an account.
     * @param accountId : id of account.
     * @param newAccountName : Name of new account.
     * @return int : Status of operation.
     */
    public int setAccountName(int accountId, String newAccountName) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_SET_ACCOUNT_NAME_ID, accountId);
        PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_TRUE);
        processNotifyErrorStatusToCloud(SET_PROFILE_LOCKED);
        int status;
        int setAccountNameStatus = mPersonalAccountDatabaseInstance.setAccountName(accountId, newAccountName);
        if (setAccountNameStatus == DB_FAILURE) {
            status = OperationStatus.FAILURE;
        } else {
            status = OperationStatus.SUCCESS;
            int broadcastCount = mVehicleCallbacks.beginBroadcast();
            try {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_SET_ACCOUNT_NAME_VEHICLE_CALLBACK_COUNT, broadcastCount);
                for (int index = PersonalAccountServiceConstants.STARTING_INDEX_ZERO;
                     index < broadcastCount; index++) {
                    broadCastSetAccountName(index, newAccountName);
                }
            } catch (IllegalStateException illegalStateException) {
                sLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_SET_ACCOUNT_NAME_ILLEGAL_STATE_EXCEPTION);
            } finally {
                if (broadcastCount > ZERO_LENGTH) {
                    mVehicleCallbacks.finishBroadcast();
                } else {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_SET_ACCOUNT_NAME_BROADCAST_COUNT_ZERO);
                }
            }
        }
        setStatusBarIcon(accountId);
        saveSharedPreference();
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_SET_ACCOUNT_NAME_STATUS, status);
        PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_FALSE);
        processNotifyErrorStatusToCloud(SET_PROFILE_UNLOCKED);
        return status;
    }

    /**
     * @brief update account name to database
     * @param accountId id of an account
     * @param accountName new name of an account
     * @return status of account name updation
     */
    public int updateAccountName(int accountId, String accountName) {
        return mPersonalAccountDatabaseInstance.setAccountName(accountId, accountName);
    }

    /**
     * @brief Method to broad cast set account name
     * @param index : Index of broad cast
     * @param newAccountName : Name of new account
     */
    private void broadCastSetAccountName(int index, String newAccountName) {
        try {
            mVehicleCallbacks.getBroadcastItem(index)
                    .onAccountNameChanged(newAccountName);
        } catch (RemoteException exception) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_VEHICLE_CALLBACK_EXCEPTION, exception.getMessage());
        }
    }

    /**
     * @brief Method to change popup size assigned to a account.
     * @param accountId : id of account.
     * @param size : Size of welcome pop up size.
     * @param lockStatus : profile lock status
     * @return int : Status of operation.
     */
    public int setAccountPopupSize(int accountId, int size, boolean lockStatus) {
        if (lockStatus) {
            PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_TRUE);
            processNotifyErrorStatusToCloud(SET_PROFILE_LOCKED);
        }
        int status;
        String data = "AccountId:" + accountId + " PopupSize:" + size;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_SET_ACCOUNT_POPUP_SIZE_ID, data);
        int setAccountPopupSizeStatus = mPersonalAccountDatabaseInstance
                .setPopupSize(size, accountId);
        if (setAccountPopupSizeStatus == DB_FAILURE) {
            status = OperationStatus.FAILURE;
        } else {
            status = OperationStatus.SUCCESS;
            if (isValidConnectedProfileModel()) {
                if (mCurrentActiveProfile.getCpaConnect() == CONNECTED_ACCOUNT) {
                    processNotifySettingsChangeToCloud();
                }
            }
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_SET_ACCOUNT_POPUP_SIZE_STATUS, status);
        if (lockStatus) {
            PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_FALSE);
            processNotifyErrorStatusToCloud(SET_PROFILE_UNLOCKED);
        }
        return status;
    }

    /**
     * @brief Method to set account order.
     * @param accountOrderList : list of account order.
     * @return int : Status of operation.
     */
    public int setAccountOrder(List<String> accountOrderList) {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SET_ACCOUNT_ORDER_ENTRY);
        List<String> orderList = new ArrayList<>(accountOrderList);
        mAccountOrder = orderList;
        saveSharedPreference();
        return OperationStatus.SUCCESS;
    }

    /**
     * @brief Method to switch to last active account.
     * @return int : Status of operation.
     */
    public int switchToLastActiveAccount() {
        mInitiatedMemoryRecallingScreen = ALL_PROFILE_SCREEN;
        mProfileChangeFromInit = OPERATION_FALSE;
        mProfileSwitch = OPERATION_FALSE;
        PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_TRUE);
        processNotifyErrorStatusToCloud(SET_PROFILE_LOCKED);
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_SWITCH_TO_LAST_ACTIVE_ACCOUNT_ENTRY);
        int lastActiveAccount = mActiveAccountHistory.peek();
        PersonalAccountData personalAccountData = null;
        if (lastActiveAccount != NO_ACTIVE_ACCOUNT) {
            personalAccountData = mPersonalAccountDatabaseInstance
                    .getAccountData(lastActiveAccount);
            if (personalAccountData != null) {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_SWITCH_TO_LAST_ACTIVE_ACCOUNT_MEM_REQ_TOVCPU, personalAccountData.getId());
                personalAccountData.setSelected(SELECTED_TRUE);
                sendMemorySeatActivationRequestToVcpu(personalAccountData.getId(), DATA_VALUE_ZERO, OTHER_FUNCTION);
                //ProfileManagementRequest
                PersonalAccountCpuCommManager.getInstance()
                        .sendPersonalAccountProfileManagementReq(RADIO_PROFILE_REQUEST,
                                getProfileNumberData(lastActiveAccount));
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_SWITCH_TO_LAST_ACTIVE_ACCOUNT_DATA_NULL);
            }
            setStatusBarIcon(lastActiveAccount);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_SWITCH_TO_LAST_ACTIVE_ACCOUNT_NAME_NULL);
        }
        Bundle bundleArguments = new Bundle();
        bundleArguments.putInt(PersonalAccountServiceConstants.KEY_DELETED_ACCOUNT_ID,
                mLastDeletedAccountId);
        //eMMC
        PersonalAccountProviderManager.getInstance().clearData();
        PersonalAccountProviderManager.getInstance().clearCloudAccountData();

        boolean allocationStatus = allocateAccountDataToArrayMap(lastActiveAccount);
        if (allocationStatus) {
            mProfilePreference = PersonalAccountListenerConstants.ProfileChangePreference
                    .ACCOUNT_CHANGED_VIA_OTHER_OPERATION;
            broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_DELETION,
                    bundleArguments);
            broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED,
                    bundleArguments);
            if (isValidConnectedProfileModel()) {
                allocateCloudAccountDataToArrayMap(lastActiveAccount);
                if (personalAccountData != null) {
                    notifyAllProfileChangeToCloud(personalAccountData, OPERATION_FALSE);
                } else {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_SWITCH_TO_LAST_ACTIVE_ACCOUNT_DATA_NULL);
                }
            }
        }
        notifyProfilePropertyChange(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DELETING,
                PersonalAccountServiceConstants.INVALID_VALUE, mLastDeletedAccountId);
        PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_FALSE);
        processNotifyErrorStatusToCloud(SET_PROFILE_UNLOCKED);
        return OperationStatus.SUCCESS;
    }

    /**
     * @brief Method to get judgement state of driver distraction.
     * @return int : Judgement state of driver distraction.
     */
    public int getDriverDistractionState() {
        int judgementState = PersonalAccountConstants.JudgmentState.NOT_RESTRICTED;
        if (mDriverDistractionManager != null) {
            ERestrictionState eRestrictionState = null;
            int countryCode = PersonalAccountManager.getAccountManagerInstance().getCountryCode();
            if (countryCode == COUNTRY_CODE_HONG_KONG) {
                eRestrictionState
                        = mDriverDistractionManager.getJudgementState(EJudgmentType.Type1);
            } else {
                eRestrictionState
                        = mDriverDistractionManager.getJudgementState(EJudgmentType.Type4);
            }
            if (eRestrictionState != null && eRestrictionState.equals(ERestrictionState.RESTRICTED)) {
                judgementState = PersonalAccountConstants.JudgmentState.RESTRICTED;
            } else {
                judgementState = PersonalAccountConstants.JudgmentState.NOT_RESTRICTED;
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_GET_DRIVER_DISTRACTION_STATE_MANAGR_NULL);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_GET_DRIVER_DISTRACTION_STATE, judgementState);
        return judgementState;
    }

    /**
     * @brief Notify Account Property to Clients.
     * @param accountPropertyName : Property type.
     * @param value : int type.
     * @param accountId : id of account.
     */
    public void notifyProfilePropertyChange(int accountPropertyName, int value,
                                            int accountId) {
        String accountDetails = "AccountId:" + accountId + " Value" + value
                + " AccPropName:" + accountPropertyName;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_NOTIFY_PROFILE_PROPERTY_CHANGE_ID, accountDetails);
        Bundle bundle = new Bundle();
        bundle.putInt(PersonalAccountServiceConstants.KEY_ACCOUNT_PROPERTY_NAME, accountPropertyName);
        bundle.putInt(PersonalAccountServiceConstants.KEY_PROPERTY_VALUE, value);
        bundle.putInt(PersonalAccountServiceConstants.KEY_ACCOUNT_ID, accountId);
        broadcastCallbacks(PersonalAccountServiceConstants.NOTIFY_ACCOUNT_PROPERTY_CHANGE, bundle);
    }

    /**
     * @brief Method to play bonk sound for driver distraction
     */
    public void playBonkTone() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_PLAY_BONK_TONE);
        mPersonalAccountAudioModeManager.playBonkTone();
    }

    /**
     * @brief Method to play confirm sound for key press events.
     */
    public void playKeyPressTone() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_PLAY_KEYPRESS_TONE);
        mPersonalAccountAudioModeManager.playKeyPressTone();
    }

    /**
     * @breif Method to get vehicle model
     * @return int : vehicle model
     */
    public int getVehicleModel() {
        int vehicleModel = PersonalAccountConstants.INVALID_VEHICLE_CONFIGURATION;
        if (mVehicleConfigManager != null) {
            vehicleModel = mVehicleConfigManager.getVehicleModelString();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_GET_VEHICLE_MODEL_INSTANCE_NULL);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_GET_VEHICLE_MODEL, vehicleModel);
        return vehicleModel;
    }

    /**
     * @brief Method to set valet mode pin number
     * @param valetModePinNumber : valet mode pin number
     */
    public void setValetModePinNumber(String valetModePinNumber) {
        mSharedPreferences = mContext.getSharedPreferences(ACCOUNT_PREFERENCE, PRIVATE_MODE);
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_SET_VALET_MODE_PIN_NUMBER, valetModePinNumber);
        if (mSharedPreferences != null && valetModePinNumber != null) {
            SharedPreferences.Editor editor = mSharedPreferences.edit();
            if (editor != null) {
                editor.putString(PersonalAccountServiceConstants.VALET_PIN_NUMBER,
                        valetModePinNumber);
                editor.apply();
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_SET_VALET_MODE_PIN_ERROR_EDITOR_NULL);
            }
        }
    }

    /**
     * @brief Method to get valet mode pin number
     * @return String : valet mode pin number
     */
    public String getValetModePinNumber() {
        String valetModePinNumber = mSharedPreferences.getString(PersonalAccountServiceConstants
                .VALET_PIN_NUMBER, null);
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_GET_VALET_MODE_PIN_NUMBER, valetModePinNumber);
        return valetModePinNumber;
    }

    /**
     * @brief Method to get last active profile screen
     * @return int : lastActiveProfileScreen
     */
    public int getLastActiveProfileScreen() {
        int lastActiveProfileScreen;
        if (mPersonalAccountPreference != null) {
            lastActiveProfileScreen = mPersonalAccountPreference.getLastActiveProfileScreen();
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_GET_LAST_ACTIVE_PROFILE_SCREEN_ID, lastActiveProfileScreen);
        } else {
            lastActiveProfileScreen = DATA_VALUE_ZERO;
        }
        return lastActiveProfileScreen;
    }

    /**
     * @brief Method to set lastActiveProfileScreen
     * @param lastActiveProfileScreen : lastActiveProfileScreen
     */
    public void setLastActiveProfileScreen(int lastActiveProfileScreen) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_SET_LAST_ACTIVE_PROFILE_SCREEN_ID, lastActiveProfileScreen);
        mPersonalAccountPreference.saveLastActiveProfileScreen(lastActiveProfileScreen);
    }

    /**
     * @brief Method to notify an event top service
     * @param eventType : Event type
     */
    public void notifyAppEvent(int eventType) {
        switch (eventType) {
            case PersonalAccountConstants.AppEventType.GET_STARTED_COMPLETE:
                processNotifyGetStarted();
                break;

            case PersonalAccountConstants.AppEventType.FCA_BUTTON_PRESS:
                broadcastEventNotificationCallback(PersonalAccountListenerConstants
                        .OperationStatus.FCA_ACCOUNT_EDIT_PROFILE);
                break;

            case PersonalAccountConstants.AppEventType.LOCAL_PROFILE_CREATION_COMPLETE:
                broadcastEventNotificationCallback(PersonalAccountListenerConstants
                        .OperationStatus.FCA_ACCOUNT_LOCAL_PROFILE_COMPLETE);
                break;

            case PersonalAccountConstants.AppEventType.TUTORIAL_REQUEST:
                broadcastEventNotificationCallback(PersonalAccountListenerConstants
                        .OperationStatus.TUTORIAL_REQUEST);
                break;

            default:
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_NOTIFY_APP_EVENT_TYPE, eventType);

                break;

        }
    }

    /**
     * @brief Method for notify FCA account get started complete
     */
    public void processNotifyGetStarted() {
        if (getCloudConnectionStatus()) {
            broadcastEventNotificationCallback(PersonalAccountListenerConstants
                    .OperationStatus.FCA_ACCOUNT_GET_STARTED_COMPLETE);
        } else {
            notifyAppEvent(PersonalAccountConstants.AppEventType.TUTORIAL_REQUEST);
        }
    }

    /**
     * @brief Method for get current cloud account name
     */
    public String getCurrentCpaAccountName() {
        String dummyName = "Cloud";
        return dummyName;
    }

    /**
     * @brief Method for get cloud Feature/connectivity status
     */
    public synchronized boolean getCloudConnectionStatus() {
        return getCloudFeatureAvailability();
    }

    /**
     * @brief Method for update PA hmi
     */
    public void updateHmi() {
        notifyProfilePropertyChange(
                PersonalAccountConstants.Property.UPDATE_HMI,
                PersonalAccountConstants.Property.UPDATE_HMI,
                PersonalAccountServiceConstants.INVALID_VALUE);
    }

    /**
     * @brief Method to set event for event notification manager
     * @param event parameter for events
     */
    public int setEvent(int event) {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_EVENT_NOTIFICATION, event);
        int status = OperationStatus.FAILURE;
        String eventData = String.valueOf(event);

        String eventDataValue = String.valueOf(event);
        PersonalAccountData personalAccountData = getActiveAccount();
        PersonalAccountProviderManager personalAccountProviderManager = PersonalAccountProviderManager.getInstance();

        initiateEvent(event, personalAccountData);
        String existingEventDataValuesInJsonString = personalAccountProviderManager
                .getModuleInfoEventListSettings(KEY_EVENT_NOTIFICATION, personalAccountData.getId(),
                        PersonalAccountServiceConstants.MODULE_EVENT_NOTIFICATION_MANAGER);
        //log added for feasibility check
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_SET_EVENT_EXISTING_VALUE,
                existingEventDataValuesInJsonString);

        JSONObject eventJsonObject;
        if (!TextUtils.isEmpty(existingEventDataValuesInJsonString)) {
            try {
                eventJsonObject = new JSONObject(existingEventDataValuesInJsonString);
                String existingJsonValue = mPersonalAccountSecondPartyAppUtility
                        .getValueFromJsonObject(eventJsonObject, eventData);
                if (existingJsonValue == null) {
                    eventJsonObject.put(eventData, eventDataValue);
                    existingEventDataValuesInJsonString = eventJsonObject.toString();
                    status = OperationStatus.SUCCESS;
                }
            } catch (JSONException exception) {
                sLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_SET_EVENT_JSON_EXCEPTION, exception.getMessage());
            }
        } else {
            eventJsonObject = mPersonalAccountSecondPartyAppUtility
                    .createEventDataJsonObject(eventData, eventDataValue);
            existingEventDataValuesInJsonString = eventJsonObject.toString();
            status = OperationStatus.SUCCESS;
        }
        //log added for feasibility check
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_EVENT_NOTIFICATION_LIST,
                existingEventDataValuesInJsonString);

        personalAccountProviderManager
                .saveEventSettingsModuleInfoLocally(PersonalAccountServiceConstants
                                .MODULE_EVENT_NOTIFICATION_MANAGER, KEY_EVENT_NOTIFICATION,
                        existingEventDataValuesInJsonString,
                        personalAccountData.getId(), "from_provider");

        return status;
    }

    /**
     * @brief Method to remove event for event notification manager
     * @param event parameter for events
     */
    public int removeEvent(int event) {
        PersonalAccountData personalAccountData = getActiveAccount();
        int accountId = personalAccountData.getId();
        PersonalAccountProviderManager personalAccountProviderManager = PersonalAccountProviderManager.getInstance();
        removeEventFromDb(event, personalAccountData);
        String eventDataList = personalAccountProviderManager
                .getModuleInfoEventListSettings(KEY_EVENT_NOTIFICATION, accountId,
                        PersonalAccountServiceConstants.MODULE_EVENT_NOTIFICATION_MANAGER);

        //log added for feasibility check
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_REMOVE_EVENT_EXISTING_LIST, eventDataList);

        int status;
        if (mPersonalAccountSecondPartyAppUtility.checkEventValueExistingOrNot(event,
                eventDataList, personalAccountProviderManager, accountId)) {
            status = OperationStatus.SUCCESS;
        } else {
            status = OperationStatus.FAILURE;
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_REMOVE_EVENT_STATUS, status);
        return status;
    }

    /**
     * @brief Method to initiate Event from event manager
     */
    private void initiateEvent(int event, PersonalAccountData personalAccountData) {
        switch (event) {
            case PersonalAccountConstants.EVENT_TUTORIALS_COMPLETE:
                mPersonalAccountDatabaseInstance.setTutorialStatus(event, personalAccountData.getId());
                break;
            case PersonalAccountServiceConstants.EVENT_CPA_CONNECTED:
                mPersonalAccountDatabaseInstance.setCpaStatus(CONNECTED_ACCOUNT,
                        personalAccountData.getId());
                updateHmi();
                break;

            default:
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MNGR_INITIATIVE_EVENT_LIST_SETTINGS_DEFAULT, event);
        }
    }

    /**
     * @brief Method to remove Event from database
     */
    private void removeEventFromDb(int event, PersonalAccountData personalAccountData) {
        switch (event) {
            case PersonalAccountConstants.EVENT_TUTORIALS_COMPLETE:
                mPersonalAccountDatabaseInstance.setTutorialRemoveStatus(TUTORIAL_NOT_COMPLETED,
                        personalAccountData.getId());
                break;

            case PersonalAccountServiceConstants.EVENT_CPA_CONNECTED:
                mPersonalAccountDatabaseInstance.setCpaRemoveStatus(LOCAL_ACCOUNT,
                        personalAccountData.getId());
                updateHmi();
                break;
            default:
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MNGR_REMOVE_EVENT_LIST_SETTINGS_DEFAULT,
                        event);
        }
    }

    /**
     * @param event parameter for events
     * @brief Method is used get notification from App Event Manager.
     */
    public void notifyAppEventManager(String event) {

        switch (event) {
            case PersonalAccountConstants.CPA_MAYBE_LATER:
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MNGR_NOTIFY_APP_EVENT_MANAGER, event);
                break;

            case PersonalAccountConstants.CPA_CANCEL_REQUEST:
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MNGR_NOTIFY_APP_EVENT_MANAGER, event);
                break;

            default:
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MNGR_NOTIFY_APP_EVENT_MANAGER_DEFAULT, event);
        }
    }

    /**
     * @brief Method to get even list for event notification manager
     */
    public int[] getEvent() {
        PersonalAccountData personalAccountData = getActiveAccount();
        PersonalAccountProviderManager personalAccountProviderManager = PersonalAccountProviderManager.getInstance();

        String existingEventValues = personalAccountProviderManager
                .getModuleInfoEventListSettings(KEY_EVENT_NOTIFICATION,
                        personalAccountData.getId(),
                        PersonalAccountServiceConstants.MODULE_EVENT_NOTIFICATION_MANAGER);

        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_GET_EVENT_EXISTING_LIST, existingEventValues);

        int[] allEventsArray = null;
        List<Integer> allEventsList;
        if (!TextUtils.isEmpty(existingEventValues)) {
            try {
                JSONObject jsonObject = new JSONObject(existingEventValues);
                allEventsList = new ArrayList<>();
                Iterator<String> iter = jsonObject.keys();
                while (iter.hasNext()) {
                    String key = iter.next();
                    try {
                        Object value = jsonObject.get(key);
                        allEventsList.add(Integer.parseInt((String) value));
                    } catch (JSONException e) {
                        sLogUtility.warn(PersonalAccountLogUtilityConstants.PA_MNGR_GET_EVENT_JSON_EXCEPTION,
                                e.getMessage());
                    }
                }
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                    Integer[] allEvents = allEventsList.stream().toArray(n -> new Integer[n]);
                    allEventsArray = Arrays.stream(allEvents).mapToInt(Integer::intValue).toArray();

                    String allEventsInString = Arrays.toString(allEventsArray);
                    sLogUtility.info(PersonalAccountLogUtilityConstants.PA_GET_EVENT_LIST, allEventsInString);
                }
            } catch (JSONException exception) {
                sLogUtility.warn(PersonalAccountLogUtilityConstants.PA_MNGR_GET_EVENT_JSON_EXCEPTION,
                        exception.getMessage());
            }
        } else {
            allEventsArray = null;
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_GET_EVENT_LIST_NULL);
        }
        return allEventsArray;
    }

    /**
     * @return int : status of operation
     * @brief Method to activate valet mode
     */
    public int activateValetMode() {
        int status = OperationStatus.FAILURE;
        PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_TRUE);
        processNotifyErrorStatusToCloud(SET_PROFILE_LOCKED);
        if (valetModeStatus() == PersonalAccountConstants.VALET_MODE_NOT_ACTIVE) {
            //eMMC writing
            PersonalAccountProviderManager.getInstance().setCanUpdate(true);
            PersonalAccountProviderManager.getInstance()
                    .updateAllModuleSettingsUsingTransactions(CLEAR_MAP_SUCCESS, mContext);
            if (isValidConnectedProfileModel()) {
                PersonalAccountProviderManager.getInstance()
                        .updateAllSecondPartyAppModuleSettingsUsingTransactions(CLEAR_MAP_SUCCESS, mContext);
            }
            //ProfileManagementRequest
            PersonalAccountCpuCommManager.getInstance()
                    .sendPersonalAccountProfileManagementReq(RADIO_PROFILE_REQUEST, PROFILE_6);
            PersonalAccountData personalAccountData = new PersonalAccountData();
            personalAccountData.setId(VALET_MODE_ID);
            PersonalAvatarData personalAvatarData = mPersonalAccountDatabaseInstance
                    .getAccountAvatarData(DEFAULT_AVATAR);
            if (personalAvatarData != null) {
                personalAccountData.setAvatarData(personalAvatarData);
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MNGR_ACTIVATE_VALET_MODE_NULL_INSTANCE);
            }
            personalAccountData.setAvatarData(personalAvatarData);
            personalAccountData.setName(DEFAULT_ACCOUNT_NAME);
            personalAccountData.setPopUpSize(DEFAULT_POP_UP_SIZE);
            personalAccountData.setMemorySeat(DEFAULT_MEMORY_SEAT);
            personalAccountData.setSelected(SELECTED_TRUE);
            personalAccountData.setAccountStatus(PersonalAccountConstants.VALET_ACCOUNT);
            personalAccountData.setCpaConnect(INVALID_EVENT_STATUS);
            if (mPersonalAccountDatabaseInstance.addAccount(personalAccountData) == DB_FAILURE) {
                status = OperationStatus.FAILURE;
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_ACTIVATE_VALETMODE_DB_FAILURE);
                mValetModeStatus = PersonalAccountConstants.VALET_MODE_NOT_ACTIVE;
            } else {
                //mActiveAccountHistory.push(VALET_MODE_ID);
                addAccountHistoryWithoutDuplicate(VALET_MODE_ID);
                status = OperationStatus.SUCCESS;
                saveSharedPreference();
                setStatusBarAvatar(PersonalAccountServiceConstants.IC_VALET_MODE);
                mValetModeStatus = PersonalAccountConstants.VALET_MODE_ACTIVE;
                mProfilePreference = PersonalAccountListenerConstants.ProfileChangePreference
                        .ACCOUNT_CHANGED_VIA_OTHER_OPERATION;
                notifyProfilePropertyChange(PersonalAccountConstants.Property.VALET_MODE_STATUS_CHANGES,
                        PersonalAccountConstants.VALET_MODE_ACTIVE, PersonalAccountServiceConstants.INVALID_VALUE);
                Bundle bundleArguments = new Bundle();
                bundleArguments.putInt(PersonalAccountServiceConstants.KEY_NEW_ACCOUNT_ID, VALET_MODE_ID);
                broadcastCallback(PersonalAccountListenerConstants.OperationStatus.VALET_MODE_ACTIVATED,
                        bundleArguments);
                broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_ACCOUNT_HMI,
                        bundleArguments);

                broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED,
                        bundleArguments);
                if (isValidConnectedProfileModel()) {
                    processNotifyProfileListToCloud();
                    notifyAllProfileChangeToCloud(personalAccountData, OPERATION_TRUE);
                }
                SharedPreferences.Editor editor = mSharedPreferences.edit();
                if (editor != null) {
                    editor.putInt(PersonalAccountServiceConstants.VALET_MODE_STATUS,
                            PersonalAccountConstants.VALET_MODE_ACTIVE);
                    editor.apply();
                } else {
                    sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MNGR_ACTIVATE_VALET_MODE_EDITOR_NULL);
                }
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_ACTIVATE_VALETMODE_ALREADY_ACTIVATED);
        }
        if (status == OperationStatus.SUCCESS) {
            setProfileSaveRecall(PersonalAccountServiceConstants.RECALL_PROFILE);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_ACTIVATE_VALETMODE_STATUS, status);
        PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_FALSE);
        processNotifyErrorStatusToCloud(SET_PROFILE_UNLOCKED);
        return status;
    }

    /**
     * @brief Method to deactivate valet mode
     * @return int : status of operation
     */
    public int deactivateValetMode() {
        //ProfileManagementRequest
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_DEACTIVATE_VALETMODE_ENTRY);
        PersonalAccountCpuCommManager.getInstance()
                .sendPersonalAccountProfileManagementReq(RADIO_DELETE_REQUEST, PROFILE_6);
        int status = mPersonalAccountDatabaseInstance.deleteAccount(VALET_MODE_ID);
        if (status != DB_FAILURE) {
            mValetModeStatus = PersonalAccountConstants.VALET_MODE_NOT_ACTIVE;
            mCountDownTimer.onFinish();
            notifyProfilePropertyChange(PersonalAccountConstants.Property.VALET_MODE_STATUS_CHANGES,
                    PersonalAccountConstants.VALET_MODE_NOT_ACTIVE, PersonalAccountServiceConstants.INVALID_VALUE);
            status = OperationStatus.SUCCESS;
            mActiveAccountHistory.pop();
            int accountId = mActiveAccountHistory.peek();
            //eMMC
            PersonalAccountProviderManager.getInstance().clearData();
            PersonalAccountProviderManager.getInstance().clearCloudAccountData();

            boolean allocationStatus = allocateAccountDataToArrayMap(accountId);
            if (allocationStatus) {
                setPersonalAccountInitialised(true);
                mProfilePreference = PersonalAccountListenerConstants.ProfileChangePreference
                        .ACCOUNT_CHANGED_VIA_OTHER_OPERATION;
                Bundle bundleArguments = new Bundle();
                bundleArguments.putInt(PersonalAccountServiceConstants.KEY_NEW_ACCOUNT_ID, accountId);
                broadcastCallback(PersonalAccountListenerConstants.OperationStatus.VALET_MODE_DEACTIVATED,
                        bundleArguments);
                broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_ACCOUNT_HMI,
                        bundleArguments);
                PersonalAccountCpuCommManager.getInstance()
                        .sendPersonalAccountProfileManagementReq(RADIO_PROFILE_REQUEST,
                                getProfileNumberData(accountId));
                broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED,
                        bundleArguments);

                mIsProfileSwitched = true;
                if (isValidConnectedProfileModel()) {
                    allocateCloudAccountDataToArrayMap(accountId);
                    processNotifyProfileListToCloud();
                    PersonalAccountData personalAccountData = getActiveAccount();
                    if (personalAccountData != null) {
                        notifyAllProfileChangeToCloud(personalAccountData, OPERATION_FALSE);
                    } else {
                        sLogUtility.info(
                                PersonalAccountLogUtilityConstants.PA_MNGR_DEACTIVATE_VALET_MODE_ACC_DATA_NULL);
                    }

                }
            }
            SharedPreferences.Editor editor = mSharedPreferences.edit();
            if (editor != null) {
                editor.putInt(PersonalAccountServiceConstants.VALET_MODE_STATUS,
                        PersonalAccountConstants.VALET_MODE_NOT_ACTIVE);
                editor.apply();
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MNGR_DEACTIVATE_VALET_MODE_EDITOR_NULL);
            }
            saveSharedPreference();
            saveActiveAccount(accountId);
            setStatusBarIcon(accountId);
        } else {
            status = OperationStatus.FAILURE;
            mValetModeStatus = PersonalAccountConstants.VALET_MODE_ACTIVE;
        }
        if (mValetModeStatus == PersonalAccountConstants.VALET_MODE_NOT_ACTIVE) {
            setProfileSaveRecall(PersonalAccountServiceConstants.NO_ACTION);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_DEACTIVATE_VALETMODE_STATUS, status);
        return status;
    }

    /**
     * @brief Method to check valet mode is activated or not
     * @return int : status of valet mode state
     */
    public int valetModeStatus() {
        int valetModeStatus = PersonalAccountServiceConstants.VALET_MODE_STATUS_DEF_VALUE;
        if (mSharedPreferences != null) {
            valetModeStatus = mSharedPreferences
                    .getInt(PersonalAccountServiceConstants.VALET_MODE_STATUS,
                            PersonalAccountServiceConstants.VALET_MODE_STATUS_DEF_VALUE);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_VALETMODE_STATUS, valetModeStatus);
        return valetModeStatus;
    }

    /**
     * @brief Method to check account switch completed or not
     * @return int : status of account switch
     */
    public int accountSwitchStatus() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_ACCOUNT_SWITCH_STATUS, mAccountSwitchStatus);
        return mAccountSwitchStatus;
    }


    /**
     * @breif Method to broadcast call backs
     * @param notificationType : Type of notification.
     * @param bundle : Instance of bundle.
     */
    private synchronized void broadcastCallbacks(int notificationType, Bundle bundle) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_BROADCAST_CALLBACKS_ENTRY);
        try {
            int broadcastCount = mCallbacks.beginBroadcast();
            String infoLog = "broadcastCount:" + broadcastCount + ";notificationType:"
                    + notificationType;
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_BROADCAST_CALLBACKS_NOTIFICATION_TYPE, infoLog);
            for (int index = STARTING_INDEX_ZERO; index < broadcastCount; index++) {
                broadCastNotifications(notificationType, index, bundle);
            }
        } catch (IllegalStateException illegalStateException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants.PA_MNGR_BROADCAST_CALL_BACK_ILLEGAL_STATE_EXCEPTION,
                    illegalStateException.getMessage());
        } finally {
            mCallbacks.finishBroadcast();
        }
    }

    /**
     * @brief Method to broad cast notification
     * @param notificationType : Type of notification
     * @param index : Count of index
     * @param bundle : Instance of bundle
     */
    private void broadCastNotifications(int notificationType, int index, Bundle bundle) {
        try {
            switch (notificationType) {
                case PersonalAccountServiceConstants.NOTIFY_RESTRICTION_STATE_CHANGE:
                    caseNotifyRestrictionStateChange(bundle, index);
                    break;
                case PersonalAccountServiceConstants.NOTIFY_ACCOUNT_PROPERTY_CHANGE:
                    caseNotifyAccountPropertyChange(bundle, index);
                    break;
                default:
                    sLogUtility.warn(PersonalAccountLogUtilityConstants.PA_MNGR_BROADCAST_NOTIFICATION_UNKNOWN_TYPE);
                    break;
            }
        } catch (RemoteException remoteException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants.PA_MNGR_BROADCAST_NOTIFICATION_REMOTE_EXCEPTION,
                    remoteException.getMessage());
        }
    }

    /**
     * @brief Method to handle Notify Account property Changes.
     * @param bundle : Instance of Bundle.
     * @param index : Index value.
     * @throws RemoteException : RemoteException.
     */
    private synchronized void caseNotifyAccountPropertyChange(Bundle bundle, int index) throws RemoteException {

        int accountPropertyName = bundle.getInt(PersonalAccountServiceConstants
                .KEY_ACCOUNT_PROPERTY_NAME);
        int propertyValue = bundle.getInt(PersonalAccountServiceConstants
                .KEY_PROPERTY_VALUE);
        int accountId = bundle.getInt(PersonalAccountServiceConstants
                .KEY_ACCOUNT_ID);
        String infoLog = "PROPERTY_NAME:" + accountPropertyName + ";propertyValue:"
                + propertyValue + ";accountId:" + accountId;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CASE_NOTIFY_ACCOUNT_PROPERTY_CHANGE_NAME, infoLog);
        mCallbacks.getBroadcastItem(index)
                .notifyProfilePropertyChange(accountPropertyName,
                        propertyValue, accountId);
    }

    /**
     * @brief Method to handle Notify RestrictionState Changes.
     * @param bundle : Instance of Bundle.
     * @param index : Index value.
     * @throws RemoteException : RemoteException.
     */
    private synchronized void caseNotifyRestrictionStateChange(Bundle bundle, int index) throws RemoteException {

        int judgementType = bundle.getInt(PersonalAccountServiceConstants
                .KEY_JUDGEMENT_TYPE);
        int restrictionState = bundle.getInt(PersonalAccountServiceConstants
                .KEY_RESTRICTION_STATE);
        String infoLog = "judgementType:" + judgementType
                + ";restrictionState:" + restrictionState;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CASE_NOTIFY_RESTRICTION_STATE_CHANGED_STATE, infoLog);
        mCallbacks.getBroadcastItem(index)
                .notifyRestrictionStateChange(judgementType, restrictionState);
    }

    /**
     * @brief Method to save active account history and account order into shared preferences.
     */
    private void saveSharedPreference() {
        mSharedPreferences = mContext.getSharedPreferences(ACCOUNT_PREFERENCE, PRIVATE_MODE);
        if (mSharedPreferences != null) {
            SharedPreferences.Editor editor = mSharedPreferences.edit();
            if (editor != null) {
                if (mActiveAccountHistory != null && mAccountOrder != null) {
                    editor.putString(ACTIVE_HISTORY, mActiveAccountHistory.toString());
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_SAVE_SHARED_PREF_ACCOUNT_ORDER_NOT_NULL);
                    editor.putString(ACCOUNT_ORDER, mAccountOrder.toString());
                    exportAccountSharedPreferenceValue(mActiveAccountHistory.toString(),
                            mAccountOrder.toString());
                } else {
                    sLogUtility.info(
                            PersonalAccountLogUtilityConstants.PA_MANAGER_SAVE_SHARED_PREF_ACCOUNT_ORDER_NULL);
                }
                editor.apply();
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_SAVE_SHARED_PREFERENCE_EDITOR_NULL);
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_SAVE_SHARED_PREFERENCE_NULL);
        }
    }

    /**
     * @brief Method to initialise and retain active account history.
     */
    private void initActiveAccountHistory() {
        // If there is no active account history.
        if (mActiveAccountHistory.isEmpty()) {
            // Get values of active history from shared preference.
            String activeName = mSharedPreferences.getString(ACTIVE_HISTORY, null);
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_INIT_ACTIVE_ACCOUNT_HISTORY_ACTIVE_NAME, activeName);
            // If no active account history then set default account as active.
            if (activeName == null) {
                int vehicleModel = PersonalAccountVehicleConfigManager
                        .getInstance().getVehicleModelString();
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_INIT_ACTIVE_ACCOUNT_HISTORY_VEHICLE_MODEL, vehicleModel);
                if (PersonalAccountManager.getAccountManagerInstance()
                        .getMemorySeatAvailability(vehicleModel)) {
                    //mActiveAccountHistory.push(DEFAULT_ACTIVE_SECOND_ACCOUNT);
                    addAccountHistoryWithoutDuplicate(DEFAULT_ACTIVE_SECOND_ACCOUNT);
                }
                //mActiveAccountHistory.push(DEFAULT_ACTIVE_ACCOUNT);
                addAccountHistoryWithoutDuplicate(DEFAULT_ACTIVE_ACCOUNT);
                SharedPreferences.Editor editor = mSharedPreferences.edit();
                if (editor != null) {
                    editor.putString(ACTIVE_HISTORY, mActiveAccountHistory.toString());
                    editor.apply();
                } else {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_INIT_ACTIVE_ACCOUNT_HISTORY_EDITOR_NULL);
                }
                saveActiveAccount(DEFAULT_ACTIVE_ACCOUNT);
            } else {
                // Get each active account name from string value.
                activeName = activeName
                        .replaceAll(OPEN_SQUARE_BRACKET, EMPTY_STRING)
                        .replaceAll(CLOSE_SQUARE_BRACKET, EMPTY_STRING);
                String[] activeArray = activeName.split(COMMA_WITH_SPACE);
                // Reverse the order and add the active account name into linked list.
                for (int index = activeArray.length; index > ACTIVE_ACCOUNT_LAST_INDEX; index--) {
                    //mActiveAccountHistory.push(Integer.valueOf(activeArray[index - STARTING_INDEX_ONE]));
                    addAccountHistoryWithoutDuplicate(Integer.valueOf(activeArray[index - STARTING_INDEX_ONE]));
                }
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_INIT_ACTIVE_ACCOUNT_NO_HISTORY);
        }
    }

    /**
     * @brief Method to initialise account order.
     */
    private void initAccountOrdering() {

        // Get account order from shared preferences.
        String accountOrder = mSharedPreferences.getString(ACCOUNT_ORDER, null);
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_INIT_ACCOUNTING_ORDERING_ACC_ORDER, accountOrder);
        mAccountOrder.clear();
        // If there is no specific order.
        if (accountOrder == null) {
            mAccountOrder.add(String.valueOf(DEFAULT_ACTIVE_ACCOUNT));
        } else {
            // Get each account order from string value.
            accountOrder = accountOrder
                    .replaceAll(OPEN_SQUARE_BRACKET, EMPTY_STRING)
                    .replaceAll(CLOSE_SQUARE_BRACKET, EMPTY_STRING);
            String[] order = accountOrder.split(COMMA_WITH_SPACE);
            // Add account order into list.
            for (String reverseOrder : order) {
                mAccountOrder.add(String.valueOf(reverseOrder));
            }
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_INIT_ACCOUNTING_ORDERING_ACCOUNT_ORDER, mAccountOrder.toString());
    }

    /**
     * @brief Method to init timer with time remaining
     */
    private void initTimerTimeRemaining() {
        mTimerRemaining = mSharedPreferences.getLong(TIME_REMAINING, TIME_REMAINING_DEF_VALUE);
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_INIT_TIMER_REMAINING, (int) mTimerRemaining);
        if (mTimerRemaining > PersonalAccountConstants.TIMER_STOPPED) {
            mTimerRunningStatus = PersonalAccountConstants.TIMER_RUNNNING;
            mCountDownTimer.start();
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_INIT_TIMER_RUNNING);
        } else {
            mTimerRunningStatus = PersonalAccountConstants.TIMER_STOPPED;
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_INIT_TIMER_STOPPED);
        }
    }

    /**
     * @brief Method to sort account data by order.
     * @param personalAccountDataList : List of account data to sort.
     * @return List&lt;PersonalAccountData&gt; : Sorted list of account data.
     */
    private List<PersonalAccountData> sortAccountListOrder(List<PersonalAccountData> personalAccountDataList) {
        List<PersonalAccountData> personalAccountData = new ArrayList<>();
        //Removes the duplicate elements from Account order.
        LinkedHashSet<String> accountOrderWithoutDuplicates = new LinkedHashSet<String>(mAccountOrder);
        mAccountOrder = new ArrayList<String>(accountOrderWithoutDuplicates);
        for (int orderIndex = STARTING_INDEX_ACCOUNT_ORDER; orderIndex < mAccountOrder.size();
             orderIndex++) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_SORT_ACCOUNT_LIST_ORDER, mAccountOrder.get(orderIndex));
            for (int accountIndex = PersonalAccountServiceConstants.STARTING_INDEX_ZERO;
                 accountIndex < personalAccountDataList.size(); accountIndex++) {
                int value = Integer.parseInt(mAccountOrder.get(orderIndex));

                if (personalAccountDataList.get(accountIndex).getId() == value) {
                    personalAccountData.add(personalAccountDataList.get(accountIndex));
                    sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SORT_LIST_ORDER_FOUND);
                } else {
                    sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SORT_LIST_ORDER_NOT_FOUND);
                }
            }
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_SORT_ACCOUNT_LIST_ACCOUNT_SIZE, personalAccountData.size());
        return personalAccountData;
    }

    /**
     * @brief Method for remove duplicate and push account id to account history
     * @param accountId : account id
     */
    private void addAccountHistoryWithoutDuplicate(int accountId) {
        for (int orderIndex = STARTING_INDEX_ZERO; orderIndex < mActiveAccountHistory.size();
             orderIndex++) {
            if (mActiveAccountHistory.get(orderIndex) == accountId) {
                mActiveAccountHistory.remove(orderIndex);
            }
        }
        mActiveAccountHistory.push(accountId);
    }

    /**
     * @brief Method to create default account.
     */
    private void createDefaultAccount() {
        PersonalAccountData defaultAccount = new PersonalAccountData();
        defaultAccount.setId(DEFAULT_ACCOUNT_ID);
        defaultAccount.setName(DEFAULT_ACCOUNT_NAME);
        PersonalAvatarData personalAvatarData = mPersonalAccountDatabaseInstance
                .getAccountAvatarData(DEFAULT_AVATAR);
        defaultAccount.setAvatarData(personalAvatarData);
        defaultAccount.setPopUpSize(DEFAULT_POP_UP_SIZE);
        defaultAccount.setMemorySeat(DEFAULT_MEMORY_SEAT);
        defaultAccount.setSelected(SELECTED_TRUE);
        defaultAccount.setAccountStatus(DEFAULT_ACCOUNT);
        defaultAccount.setCpaConnect(INVALID_EVENT_STATUS);
        defaultAccount.setTutorialStatus(TUTORIAL_COMPLETED);

        int status = mPersonalAccountDatabaseInstance.addAccount(defaultAccount);
        if (status != DB_FAILURE) {
            //mActiveAccountHistory.push(DEFAULT_ACCOUNT_ID);
            addAccountHistoryWithoutDuplicate(DEFAULT_ACCOUNT_ID);
            mAccountOrder.add(String.valueOf(DEFAULT_ACCOUNT_ID));
            saveSharedPreference();
            status = OperationStatus.SUCCESS;
            setStatusBarIcon(DEFAULT_ACCOUNT_ID);
            PersonalAccountCpuCommManager.getInstance().sendPersonalAccountProfileManagementReq(
                    RADIO_PROFILE_REQUEST, getProfileNumberData(DEFAULT_ACCOUNT_ID));
        } else {
            status = OperationStatus.FAILURE;
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CREATE_DEFAULT_ACCOUNT_STATUS, status);
    }

    /**
     * @brief Method to create default accounts.
     * @param defaultProfileCounts : profileCount.
     * @param mCurrentAccountMemorySeatPosition : memory seat position.
     */
    private void createWlVehicleDefaultAccountsToDb(int defaultProfileCounts,
                                                    int mCurrentAccountMemorySeatPosition) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CREATE_DEFAULT_ACCOUNT_ENTRY);
        int mDefaultAccountId;
        int mMemorySeat = DATA_VALUE_ZERO;
        if (defaultProfileCounts == WL_ACCOUNT_TWO) {
            for (int i = 1; i <= defaultProfileCounts; i++) {
                mDefaultAccountId = i;
                mMemorySeat = i;
                String mAccountName;
                if (i == DATA_VALUE_ONE) {
                    mAccountName = DEFAULT_ACCOUNT_NAME;
                    addDefaultDriverProfileIdToPreference(DRIVER_ONE_ID, mDefaultAccountId);
                } else {
                    mAccountName = DEFAULT_SECOND_ACCOUNT_NAME;
                    addDefaultDriverProfileIdToPreference(DRIVER_TWO_ID, mDefaultAccountId);
                }
                if (mCurrentAccountMemorySeatPosition != DATA_VALUE_ZERO) {
                    mMemorySeat = mCurrentAccountMemorySeatPosition;
                }
                createDefaultAccountForAllVehicles(mDefaultAccountId, mAccountName, mMemorySeat, SELECTED_TRUE);
            }
        } else if (defaultProfileCounts == WL_ACCOUNT_ONE) {
            List<PersonalAccountData> mPersonalAccountDataList = mPersonalAccountDatabaseInstance.getAllAccounts();
            PersonalAccountData personalAccountData = mPersonalAccountDataList.get(0);
            String mAccountName;
            mMemorySeat = personalAccountData.getMemorySeat();

            int driverOneId;
            if (personalAccountData.getId() == DATA_VALUE_ONE
                    && personalAccountData.getAccountStatus() == DEFAULT_ACCOUNT) {
                driverOneId = personalAccountData.getId();
            } else {
                driverOneId = getDefaultDriverProfileIdFromPreference(DRIVER_ONE_ID);
            }
            if (driverOneId == personalAccountData.getId()) {
                mAccountName = DEFAULT_SECOND_ACCOUNT_NAME;
                mDefaultAccountId = getNewId();
                addDefaultDriverProfileIdToPreference(DRIVER_TWO_ID, mDefaultAccountId);
            } else {
                mAccountName = DEFAULT_ACCOUNT_NAME;
                mDefaultAccountId = getNewId();
                addDefaultDriverProfileIdToPreference(DRIVER_ONE_ID, mDefaultAccountId);
            }
            if (mMemorySeat == DATA_VALUE_ONE) {
                mMemorySeat = DATA_VALUE_TWO;
            } else {
                mMemorySeat = DATA_VALUE_ONE;
            }


            createDefaultAccountForAllVehicles(mDefaultAccountId, mAccountName, mMemorySeat, SELECTED_TRUE);

        } else if (defaultProfileCounts == WL_ACCOUNT_ZERO) {
            if (mCurrentAccountMemorySeatPosition > DATA_VALUE_ZERO) {
                for (int i = 0; i < mAccountOrder.size(); i++) {
                    PersonalAccountData personalAccountData = mPersonalAccountDatabaseInstance
                            .getAccountData(Integer
                                    .parseInt(mAccountOrder.get(i)));
                    if (personalAccountData.getMemorySeat() == DATA_VALUE_ZERO) {

                        int status = mPersonalAccountDatabaseInstance
                                .setAccountMemorySeat(mCurrentAccountMemorySeatPosition,
                                        personalAccountData.getId());
                        if (status != DB_FAILURE) {
                            addMemorySeatIdToPreference(mMemorySeat, personalAccountData.getId());
                        }
                        break;
                    }
                }
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MNGR_CREATE_WLVEHICLE_DEFLT_ACC_TO_DB_OTHER);
        }
    }

    /**
     * @brief method to generate new account id
     * @return newAccountId
     */
    private int getNewId() {
        int currentMaxAccountId = mPersonalAccountDatabaseInstance.getCurrentMaxAccountId();
        int newAccountId = currentMaxAccountId + INCREMENT_ACCOUNT_ID_BY_ONE;
        if (newAccountId == VALET_MODE_ID) {
            newAccountId = newAccountId + INCREMENT_ACCOUNT_ID_BY_ONE;
        }
        return newAccountId;
    }

    /**
     * @brief this method used to add memory seat and id to preference
     * @param memorySeat  memory seat value
     * @param accountId id of an account
     */
    public void addMemorySeatIdToPreference(int memorySeat, int accountId) {
        if (memorySeat == DATA_VALUE_ONE) {
            addDefaultDriverProfileIdToPreference(DRIVER_ONE_ID, accountId);
        } else if (memorySeat == DATA_VALUE_TWO) {
            addDefaultDriverProfileIdToPreference(DRIVER_TWO_ID, accountId);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MNGR_ADD_MEMORY_SEAT_ID_TO_PREFRNS_INVALID_MEM_SEAT);
        }
    }

    /**
     * @brief Method to createDefaultAccountForAllVehicles.
     * @param mDefaultAccountId : id of account
     * @param accountName : name of account
     * @param mMemorySeat : memory seat number
     */
    private void createDefaultAccountForAllVehicles(int mDefaultAccountId, String accountName,
                                                    int mMemorySeat, int selectedStatus) {
        PersonalAccountData defaultAccount = new PersonalAccountData();
        PersonalAvatarData personalAvatarData;

        if (mDefaultAccountId == DATA_VALUE_ONE) {
            personalAvatarData = mPersonalAccountDatabaseInstance
                    .getAccountAvatarData(DEFAULT_AVATAR);
        } else if (mDefaultAccountId == DATA_VALUE_TWO) {
            personalAvatarData = mPersonalAccountDatabaseInstance
                    .getAccountAvatarData(DEFAULT_AVATAR_TWO);
        } else {
            personalAvatarData = getAvailableAvatarData();
        }

        defaultAccount.setId(mDefaultAccountId);
        defaultAccount.setName(accountName);
        defaultAccount.setPopUpSize(DEFAULT_POP_UP_SIZE);
        defaultAccount.setAvatarData(personalAvatarData);
        defaultAccount.setMemorySeat(mMemorySeat);
        defaultAccount.setSelected(selectedStatus);
        defaultAccount.setAccountStatus(DATA_VALUE_ONE);
        defaultAccount.setCpaConnect(INVALID_EVENT_STATUS);
        defaultAccount.setTutorialStatus(TUTORIAL_COMPLETED);

        addMemorySeatIdToPreference(mMemorySeat, mDefaultAccountId);

        int status = mPersonalAccountDatabaseInstance.addAccount(defaultAccount);
        if (status != DB_FAILURE) {
            //mActiveAccountHistory.push(mDefaultAccountId);
            addAccountHistoryWithoutDuplicate(mDefaultAccountId);
            mAccountOrder.add(String.valueOf(mDefaultAccountId));
            saveSharedPreference();
            status = OperationStatus.SUCCESS;
            PersonalAccountCpuCommManager.getInstance().sendPersonalAccountProfileManagementReq(
                    RADIO_PROFILE_REQUEST, getProfileNumberData(mDefaultAccountId));
        } else {
            status = OperationStatus.FAILURE;
        }
        String data = "Status:" + status + " SelectedStatus" + selectedStatus;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CREATE_DEFAULT_ACCOUNT_STATUS, data);
    }

    /**
     * @brief method to check avatar id is available or not
     * @return isAvailable accountId available status will return
     */
    private boolean isAvatarIdAvailable(int avatarId) {
        boolean isAvailable = false;
        List<PersonalAvatarData> personalAvatarDataList  = getAvailableAvatars();
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            Optional<PersonalAvatarData> personalAvatarData = personalAvatarDataList.stream()
                    .filter(x -> x.getAvatarId() == avatarId)
                    .findFirst();
            if (personalAvatarData.isPresent()) {
                isAvailable = true;
            }
        }
        return isAvailable;
    }

    /**
     * @brief method to get available default avatar data
     * @return personalAvatarData
     */
    private PersonalAvatarData getAvailableAvatarData() {
        PersonalAvatarData personalAvatarData;
        if (isAvatarIdAvailable(DATA_VALUE_ONE)) {
            personalAvatarData = mPersonalAccountDatabaseInstance
                    .getAccountAvatarData(DEFAULT_AVATAR);
        } else {
            personalAvatarData = mPersonalAccountDatabaseInstance
                    .getAccountAvatarData(DEFAULT_AVATAR_TWO);
        }
        return personalAvatarData;
    }

    /**
     * @brief : Method to add account id to preference
     * @param mDefaultDriverId : key of id
     * @param mId : value of id
     */
    private void addDefaultDriverProfileIdToPreference(String mDefaultDriverId, int mId) {
        mSharedPreferences = mContext.getSharedPreferences(ACCOUNT_PREFERENCE, PRIVATE_MODE);
        String keyAndId = "DriverId:" + mDefaultDriverId + " MId:" + mId;
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ADD_ID_TO_PREFERENCE_KEY, keyAndId);
        if (mSharedPreferences != null) {
            SharedPreferences.Editor editor = mSharedPreferences.edit();
            if (editor != null) {
                editor.putInt(mDefaultDriverId, mId);
                editor.apply();
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_SAVE_SHARED_PREFERENCE_EDITOR_NULL);
            }
        }
    }

    /**
     * @brief: Method to get default profile
     * @param mDefaultDriverId : value of account id
     * @return : return the value of id
     */
    private int getDefaultDriverProfileIdFromPreference(String mDefaultDriverId) {
        int mId = DATA_VALUE_ONE;
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_ID_FROM_PROFILE_USING_KEY, mDefaultDriverId);
        mSharedPreferences = mContext.getSharedPreferences(ACCOUNT_PREFERENCE, PRIVATE_MODE);
        if (mSharedPreferences != null) {
            mId = mSharedPreferences.getInt(mDefaultDriverId, DATA_VALUE_ONE);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_ID_FROM_PREFERNCE, mId);
        return mId;
    }


    /**
     * @brief Method to delete account who does not have memory seat.
     * @param accountId : id of account.
     * @return int : Status of operation.
     */
    private int deleteWhenMemorySeatIsNotPresent(int accountId) {
        int mCurrentAccountMemorySeatPosition = mPersonalAccountDatabaseInstance.getMemorySeat(accountId);
        int status;
        // If no memory seat is available.
        if (mPersonalAccountDatabaseInstance.deleteAccount(accountId) == DB_FAILURE) {
            status = OperationStatus.FAILURE;
        } else {
            // remove current active account status
            removeAccountHistory(accountId);
            // checking vehicle model status in this fn.
            // if WL model need two default profile. Other model only need one profile.
            status = preExecuteCreateDefaultAccount(mCurrentAccountMemorySeatPosition);

        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_DELETE_NO_MEMORY_SEAT_STATUS, status);
        return status;
    }

    /**
     * @brief Method for processing Account Creation also check and set memory seat position
     * @param mCurrentAccountMemorySeatPosition : currentAccount memory seat position
     * @return int : Status of operation.
     */
    private int preExecuteCreateDefaultAccount(int mCurrentAccountMemorySeatPosition) {
        int status;
        // checking vehicle model status. if WL model need two default profile. Other model only need one profile.
        int vehicleModel = PersonalAccountVehicleConfigManager.getInstance().getVehicleModelString();
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MNGR_PRE_EXEC_CREATE_DEFAULT_ACC_VEHICLE_MODEL,
                vehicleModel);
        int defaultProfileCount;
        if (PersonalAccountManager.getAccountManagerInstance()
                .getMemorySeatAvailability(vehicleModel)) {
            //MemorySeat is only available for WL model or Grand Cherokee model
            int accountCount = mPersonalAccountDatabaseInstance.accountCount();
            if (accountCount == ACCOUNT_TABLE_EMPTY) {
                sLogUtility.info(
                        PersonalAccountLogUtilityConstants.PA_MNGR_PRE_EXEC_CREATE_DEFAULT_ACC_TABLE_EMPTY);
                defaultProfileCount = DEFAULT_PROFILE_COUNT_TWO;
                createWlVehicleDefaultAccountsToDb(defaultProfileCount, mCurrentAccountMemorySeatPosition);
            } else if (accountCount == ACCOUNT_TABLE_ONE) {

                defaultProfileCount = DEFAULT_PROFILE_COUNT_ONE;
                createWlVehicleDefaultAccountsToDb(defaultProfileCount, mCurrentAccountMemorySeatPosition);
            } else if (accountCount >= ACCOUNT_TABLE_TWO) {

                defaultProfileCount = DEFAULT_PROFILE_COUNT_ZERO;
                createWlVehicleDefaultAccountsToDb(defaultProfileCount, mCurrentAccountMemorySeatPosition);
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MNGR_PRE_EXEC_NO_NEED_TO_CREATE_DEFAULT_ACC);
            }
            status = OperationStatus.SUCCESS;
        } else {
            if (mPersonalAccountDatabaseInstance.accountCount() == ACCOUNT_TABLE_EMPTY) {
                createDefaultAccount();
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MNGR_PRE_EXEC_NO_NEED_TO_CREATE_DEFAULT_ACC);
            }
            status = OperationStatus.SUCCESS;
        }
        return status;
    }


    /**
     * @brief Method to remove active account history and account order.
     * @param accountId : id of account.
     */
    private void removeAccountHistory(int accountId) {
        if (!mActiveAccountHistory.isEmpty()) {
            mActiveAccountHistory.pop();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_REMOVE_ACCOUNT_HISTORY_NULL);
        }
        if (!mAccountOrder.isEmpty()) {
            int index = mAccountOrder.indexOf(String.valueOf(accountId));
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_REMOVE_ACCOUNT_HISTORY_INDEX, index);
            mAccountOrder.remove(index);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_REMOVE_ACCOUNT_HISTORY_ORDER_NULL);
        }
    }

    /**
     * @brief Function is called to notify the account change to other apps
     * @param callbackReason : Callback reason.
     * @param extraArguments : Bundle contains extra information to callback
     */
    private synchronized void broadcastCallback(int callbackReason, Bundle extraArguments) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_BROADCAST_CALLBACKS_CALL_REASONS, callbackReason);
        if (mBroadcastListener != null) {
            mBroadcastListener.broadcastCallbacks(callbackReason, extraArguments);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_BROADCAST_CALLBACK_LISTENER_NULL);
        }
    }

    /**
     * @brief Function is called to notify the account change to Event Notification
     * @param callbackReason : Callback reason.
     */
    private synchronized void broadcastEventNotificationCallback(int callbackReason) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MNGR_BROADCAST_EVENT_NOTIFI_CALL_BACK_REASON, callbackReason);
        if (mBroadcastListener != null) {
            mBroadcastListener.broadcastEventNotificationCallbacks(callbackReason);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MNGR_BROADCAST_EVENT_NOTIFICATN_CALL_BACK_NULL);
        }
    }

    /**
     * @brief To initialise ExternalInputKeyManager.
     */
    public synchronized void initialiseExternalInputKeyManager() {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_INIT_EXT_INPUT_KEY_ENTRY);
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager
                        .getInstance();
                if (externalInputKeyServiceManager != null) {
                    sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_INITIALISE_EXTERNAL_INPUT_NOT_NULL);
                    externalInputKeyServiceManager.setContext(mContext);
                    externalInputKeyServiceManager.setExternalInputKeyListener();
                } else {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_INITIALISE_EXTERNAL_INPUT_NULL);
                }
            }
        });
    }

    /**
     * @brief To initialise DriverDistractionManager.
     */
    public void initialiseDriverDistractionManager() {
        mDriverDistractionManager = DriverDistractionManager.getInstance();
        if (mDriverDistractionManager != null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_INITIALISE_DRIVER_DISTRACTION_NOT_NULL);
            mDriverDistractionManager.setDriverDistractionListener(this);
            mDriverDistractionManager.subscribe();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_INITIALISE_DRIVER_DISTRACTION_NULL);
        }
    }

    /**
     * @brief Method used to register engineering mode callback.
     * @param callback : Instance of IPersonalAccountEnggModeListener.
     */
    public void registerEnggModeCallback(IPersonalAccountEnggModeListener callback) {
        if (callback != null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_REGISTER_ENGG_MODE_CALLBACK_NOT_NULL);
            mEnggCallbacks.register(callback);
            String status = sendDataToEngineeringMode();
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_REGISTER_ENGG_MODE_STATUS, status);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_REGISTER_ENGG_MODE_CALLBACK_NULL);
        }
    }

    /**
     * @brief Method used to unregister engineering mode callback.
     * @param callback : Instance of IPersonalAccountEnggModeListener.
     */
    public void unRegisterEnggModeCallback(IPersonalAccountEnggModeListener callback) {
        if (callback != null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_UNREGISTER_ENGG_MODE_CALLBACK_NOT_NULL);
            mEnggCallbacks.unregister(callback);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_UNREGISTER_ENGG_MODE_CALLBACK_NULL);
        }
    }

    /**
     * @brief Method used to register dealer mode callback.
     * @param callback : Instance of IPersonalAccountDealerModeListener.
     */
    public void registerDealerModeCallback(IPersonalAccountDealerModeListener callback) {
        if (callback != null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_REGISTER_DEALER_MODE_CALLBACK_NOT_NULL);
            mDealerCallbacks.register(callback);
            String status = exportDataToDealerMode();
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_REGISTER_ENGG_MODE_STATUS, status);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_REGISTER_DEALER_MODE_CALLBACK_NULL);
        }
    }


    /**
     * @brief Method used to unregister dealer mode callback.
     * @param callback : Instance of IPersonalAccountDealerModeListener.
     */
    public void unRegisterDealerModeCallback(IPersonalAccountDealerModeListener callback) {
        if (callback != null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_UNREGISTER_DEALER_MODE_CALLBACK_NOT_NULL);
            mDealerCallbacks.unregister(callback);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_UNREGISTER_DEALER_MODE_CALLBACK_NULL);
        }
    }

    /**
     * @brief Method used to register cloud mode callback.
     * @param callback : Instance of IPersonalAccountCloudListener.
     */
    public void registerProfileManagerCallBack(IPersonalAccountCloudListener callback) {
        if (callback != null) {
            mCloudCallbacks.register(callback);
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_REGISTER_PROFILE_MANAGER_CALLBACK);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_REGISTER_PROFILE_MANAGER_CALLBACK_NULL);
        }
    }

    /**
     * @brief Method used to unregister cloud callback.
     * @param callback : Instance of IPersonalAccountCloudListener.
     */
    public void unregisterProfileManagerCallBack(IPersonalAccountCloudListener callback) {
        if (callback != null) {
            mCloudCallbacks.unregister(callback);
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_UNREGISTER_PROFILE_MANAGER_CALLBACK);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_UNREGISTER_PROFILE_MANAGER_CALLBACK_NULL);
        }
    }


    /**
     * @brief Method used to restore account data values.
     * @param value : String value which needs to restore.
     */
    public String restoreAccountDataValues(String value) {
        PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_TRUE);
        processNotifyErrorStatusToCloud(SET_PROFILE_LOCKED);
        String restoreStatus = PersonalAccountServiceConstants.EMPTY_STRING;
        mAccountSwitchStatus = PersonalAccountConstants.ACCOUNT_SWITCH_NOT_COMPLETED;
        long status = PersonalAccountServiceConstants.INVALID_VALUE;
        ContentValues contentValues;
        try {
            JSONArray jsonArray = new JSONArray(value);
            int clearStatus = mPersonalAccountDatabaseInstance.clearAccountDataFromDb();
            if (clearStatus > PersonalAccountServiceConstants.INVALID_VALUE) {
                restoreStatus = PersonalAccountServiceConstants.RESTORE_ACCOUNT_DATA_SUCCESS;
            } else {
                restoreStatus = PersonalAccountServiceConstants.CLEAR_ACCOUNT_DATA_FAILURE;
            }
            JSONArray valueArray = jsonArray.getJSONArray(PersonalAccountServiceConstants
                    .STARTING_INDEX_ZERO);
            if (valueArray != null && valueArray.length() > STARTING_INDEX_ZERO) {
                for (int i = PersonalAccountServiceConstants.STARTING_INDEX_ZERO;
                     i < valueArray.length(); i++) {
                    JSONObject object = valueArray.getJSONObject(i);
                    contentValues = new ContentValues();
                    String accountName = object.getString(PersonalAccountServiceConstants
                            .TAG_ACCOUNT_NAME);
                    contentValues.put(PersonalAccountServiceConstants
                            .TAG_ACCOUNT_NAME, accountName);
                    String accountId = object.getString(PersonalAccountServiceConstants
                            .TAG_ACCOUNT_ID);
                    contentValues.put(PersonalAccountServiceConstants
                            .TAG_ACCOUNT_ID, accountId);
                    String avatarId = object.getString(PersonalAccountServiceConstants
                            .TAG_AVATAR_ID);
                    contentValues.put(PersonalAccountServiceConstants
                            .TAG_AVATAR_ID, avatarId);
                    String popupSize = object.getString(PersonalAccountServiceConstants
                            .TAG_POPUP_SIZE);
                    contentValues.put(PersonalAccountServiceConstants
                            .TAG_POPUP_SIZE, popupSize);
                    String memorySeatPosition = object.getString(PersonalAccountServiceConstants
                            .TAG_MEMORY_SEAT_POSITION);
                    contentValues.put(PersonalAccountServiceConstants
                            .TAG_MEMORY_SEAT_POSITION, memorySeatPosition);
                    String accountStatus = object.getString(PersonalAccountServiceConstants
                            .TAG_ACCOUNT_STATUS);
                    contentValues.put(PersonalAccountServiceConstants
                            .TAG_ACCOUNT_STATUS, accountStatus);
                    status = mPersonalAccountDatabaseInstance
                            .insertAccountDataValueToDb(contentValues);
                }
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MNGR_RESTORE_ACC_DATA_VALUE_ARRAY_NULL);
            }
            if (status != PersonalAccountServiceConstants.INVALID_INSERTION_VALUE) {
                restoreStatus = PersonalAccountServiceConstants.RESTORE_ACCOUNT_DATA_SUCCESS;
            } else {
                restoreStatus = restoreStatus.concat(PersonalAccountServiceConstants
                        .INSERTION_ACCOUNT_DATA_FAILURE);
            }
            JSONArray valueOrderArray = jsonArray.getJSONArray(PersonalAccountServiceConstants
                    .STARTING_INDEX_ONE);
            if (valueOrderArray != null && valueOrderArray.length() > STARTING_INDEX_ZERO) {
                for (int j = PersonalAccountServiceConstants.STARTING_INDEX_ZERO;
                     j < valueOrderArray.length(); j++) {
                    JSONObject orderObject = valueOrderArray.getJSONObject(j);
                    String accountOrder = orderObject.getString(PersonalAccountServiceConstants
                            .TAG_ACCOUNT_ORDER);
                    String accountHistory = orderObject.getString(PersonalAccountServiceConstants
                            .TAG_ACCOUNT_HISTORY);
                    if (saveToSharedPreference(accountOrder, accountHistory)
                            .equalsIgnoreCase(PersonalAccountServiceConstants
                                    .SAVE_SHARED_PREF_SUCCESS)) {
                        restoreStatus = PersonalAccountServiceConstants.RESTORE_ACCOUNT_DATA_SUCCESS;
                    } else {
                        restoreStatus = restoreStatus.concat(PersonalAccountServiceConstants
                                .SAVE_SHARED_PREF_FAILURE);
                    }
                }
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MNGR_RESTORE_ACC_DATA_VALUE_ARRAY_NULL);
            }
        } catch (JSONException jsonException) {
            restoreStatus = restoreStatus.concat(jsonException.getMessage());
        }
        PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_FALSE);
        processNotifyErrorStatusToCloud(SET_PROFILE_UNLOCKED);
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_RESTORE_ACCOUNT_DATA_STATUS, restoreStatus);
        return restoreStatus;
    }

    /**
     * @brief Method used to save account order and active history after restoring data.
     * @param accountOrder : account order.
     * @param accountHistory : account history.
     */
    private String saveToSharedPreference(String accountOrder, String accountHistory) {
        String status = PersonalAccountServiceConstants.EMPTY_STRING;
        String accDetails = "Order:" + accountOrder + " History:" + accountHistory;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_SAVE_TO_SHARED_PREF_ACCOUNT_ORDER, accDetails);
        mSharedPreferences = mContext.getSharedPreferences(ACCOUNT_PREFERENCE, PRIVATE_MODE);
        if (mSharedPreferences != null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SAVE_TO_SHARED_PREF_NOT_NULL);
            SharedPreferences.Editor editor = mSharedPreferences.edit();
            if (editor != null) {
                editor.putString(ACTIVE_HISTORY, accountHistory);
                mAccountActiveHistory = accountHistory;
                if (accountOrder != null) {
                    editor.putString(ACCOUNT_ORDER, accountOrder);
                    status = PersonalAccountServiceConstants.SAVE_SHARED_PREF_SUCCESS;
                } else {
                    sLogUtility.info(
                            PersonalAccountLogUtilityConstants.PA_MANAGER_SAVE_TO_SHARED_PREF_NO_ACC_ORDER_TO_STORE);
                }
                editor.apply();
            } else {
                status = PersonalAccountServiceConstants.SAVE_SHARED_PREF_FAILURE;
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_SAVE_SHARED_PREFERENCE_EDITOR_NULL);
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SAVE_TO_SHARED_PREF_NULL);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_SAVE_TO_SHARED_PREF_STATUS, status);
        return status;
    }

    /**
     * @brief Method used to restore other modules data.
     * @param value : String value used to denote other modules data.
     */
    public String restoreSettingsDataValues(String value) {
        PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_TRUE);
        processNotifyErrorStatusToCloud(SET_PROFILE_LOCKED);
        String restoreStatus = PersonalAccountServiceConstants.EMPTY_STRING;
        ContentValues contentValues;
        long status = PersonalAccountServiceConstants.INVALID_VALUE;
        try {
            JSONArray jsonArray = new JSONArray(value);
            int clearStatus = mPersonalAccountDatabaseInstance.clearSettingsDataFromDb();
            if (clearStatus > PersonalAccountServiceConstants.INVALID_VALUE) {
                restoreStatus = PersonalAccountServiceConstants.RESTORING_SETTINGS_DATA_SUCCESS;
            } else {
                restoreStatus = PersonalAccountServiceConstants.CLEAR_SETTINGS_DATA_FAILURE;
            }
            for (int i = PersonalAccountServiceConstants.STARTING_INDEX_ZERO;
                 i < jsonArray.length(); i++) {
                contentValues = new ContentValues();
                JSONObject object = jsonArray.getJSONObject(i);
                String accountId = object.getString(PersonalAccountServiceConstants
                        .TAG_ACCOUNT_ID);
                contentValues.put(PersonalAccountServiceConstants
                        .TAG_ACCOUNT_ID, accountId);
                String dataKey = object.getString(PersonalAccountServiceConstants
                        .TAG_DATA_KEY);
                contentValues.put(PersonalAccountServiceConstants
                        .TAG_DATA_KEY, dataKey);
                String moduleId = object.getString(PersonalAccountServiceConstants
                        .TAG_MODULE_ID);
                contentValues.put(PersonalAccountServiceConstants
                        .TAG_MODULE_ID, moduleId);
                String dataValue = object.getString(PersonalAccountServiceConstants
                        .TAG_DATA_VALUE);
                contentValues.put(PersonalAccountServiceConstants
                        .TAG_DATA_VALUE, dataValue);
                status = mPersonalAccountDatabaseInstance
                        .insertSettingsDataValueToDb(contentValues);
            }
            if (status != PersonalAccountServiceConstants.INVALID_INSERTION_VALUE) {
                Bundle bundleArguments = new Bundle();
                broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGING, bundleArguments);
                restoreStatus = PersonalAccountServiceConstants.RESTORING_SETTINGS_DATA_SUCCESS;
                if (mSharedPreferences != null) {
                    mActiveAccountHistory.clear();
                    initActiveAccountHistory();
                    initAccountOrdering();
                    //eMMC
                    PersonalAccountProviderManager.getInstance().clearData();
                    PersonalAccountProviderManager.getInstance().clearCloudAccountData();
                    int accountId = getActiveAccount().getId();
                    boolean allocationStatus = allocateAccountDataToArrayMap(accountId);
                    if (allocationStatus) {
                        broadcastCallback(PersonalAccountListenerConstants
                                        .OperationStatus.ACCOUNT_CHANGED_VIA_DELETE_ALL,
                                bundleArguments);
                        broadcastCallback(PersonalAccountListenerConstants
                                .OperationStatus.ACCOUNT_DATA_LOADED, bundleArguments);
                        if (isValidConnectedProfileModel()) {
                            allocateCloudAccountDataToArrayMap(accountId);
                        }
                    }
                    saveActiveAccount(accountId);
                }

            } else {
                restoreStatus = restoreStatus.concat(PersonalAccountServiceConstants
                        .INSERTION_SETTINGS_DATA_FAILURE);
            }
        } catch (JSONException jsonException) {
            restoreStatus = restoreStatus.concat(jsonException.getMessage());
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_RESTORE_SETTINGS_DATA_STATUS, restoreStatus);
        PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_FALSE);
        processNotifyErrorStatusToCloud(SET_PROFILE_UNLOCKED);
        return restoreStatus;
    }

    /**
     * @brief Method used to process imported data from DealerMode.
     * @param value : String value used to denote encrypted data from DealerMode.
     */
    public String processImportedDataFromDealerMode(String value) {
        String decryptedInfo = getDecryptedData(value);
        return importSettingsDataValuesFromDealerMode(decryptedInfo);
    }

    /**
     * @brief Method used to restore other modules data.
     * @param value : String value used to denote other modules data.
     */
    public String importSettingsDataValuesFromDealerMode(String value) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_IMPORT_SETTINGS_DATA_FROM_DEALER_MODE_VALUE, value);
        PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_TRUE);
        processNotifyErrorStatusToCloud(SET_PROFILE_LOCKED);
        String restoreStatus = PersonalAccountServiceConstants.EMPTY_STRING;
        //eMMC writing
        PersonalAccountProviderManager.getInstance().setCanUpdate(true);
        PersonalAccountProviderManager.getInstance()
                .updateAllModuleSettingsUsingTransactions(CLEAR_MAP_FAILURE,
                        mContext);
        if (isValidConnectedProfileModel()) {
            PersonalAccountProviderManager.getInstance()
                    .updateAllSecondPartyAppModuleSettingsUsingTransactions(CLEAR_MAP_FAILURE,
                            mContext);
        }
        try {
            JSONArray jsonArray = new JSONArray(value);
            for (int i = PersonalAccountServiceConstants.STARTING_INDEX_ZERO;
                 i < jsonArray.length(); i++) {
                JSONObject object = jsonArray.getJSONObject(i);
                String dataKey = object.getString(PersonalAccountServiceConstants
                        .TAG_DATA_KEY);
                String moduleId = object.getString(PersonalAccountServiceConstants
                        .TAG_MODULE_ID);
                String dataValue = object.getString(PersonalAccountServiceConstants
                        .TAG_DATA_VALUE);
                String infoKeyValue = "impDeaModekey:" + dataKey + ";value:" + value;
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_IMPORT_FROM_DEALER_MODE_KEY_VALUE, infoKeyValue);
                int accountId = getActiveAccountId();
                String info = "key:" + dataKey + ";id:" + accountId + ";mId:" + moduleId + ";value:" + value;
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_IMPORT_FROM_DEALER_MODE_ACCOUNT_INFO, info);
                boolean numeric = isNumeric(moduleId);
                if (numeric) {
                    int module = Integer.parseInt(moduleId);
                    if (module == MODULE_RADIO || module == MODULE_MEDIA) {
                        if (!PersonalAccountServiceConstants
                                .NAVIGATION_BAR_APPLICATIONS_SETTING_KEY.equalsIgnoreCase(dataKey)) {
                            sLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_MANAGER_IMPORT_FROM_DEALER_MODE_MODULE_ID, moduleId);
                            mPersonalAccountDatabaseInstance.insertUpdateSettingsDataValueToDb(module,
                                    accountId, dataKey, dataValue);
                        }
                    }
                } else {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_IMPORT_FROM_DEALER_MODE_ID_IS_NOT_NUMERIC);
                }
            }
            Bundle bundleArguments = new Bundle();
            broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGING, bundleArguments);
            restoreStatus = PersonalAccountServiceConstants.RESTORING_SETTINGS_DATA_SUCCESS;
            //eMMC
            //PersonalAccountProviderManager.getInstance().clearData();
            int accountId = getActiveAccount().getId();
            boolean allocationStatus = allocateModuleDataToArrayMap(accountId);
            if (allocationStatus) {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_IMPORT_FROM_DEALER_MODE_ALLOCATION_STATUS);
                broadcastCallback(PersonalAccountListenerConstants.OperationStatus
                        .ACCOUNT_CHANGED_VIA_ACCOUNT_HMI, bundleArguments);
                broadcastCallback(PersonalAccountListenerConstants
                        .OperationStatus.ACCOUNT_DATA_LOADED, bundleArguments);
            }
        } catch (JSONException jsonException) {
            restoreStatus = restoreStatus.concat(jsonException.getMessage());
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_IMPORT_FROM_DEALER_MODE_RESTORE_STATUS, restoreStatus);
        PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_FALSE);
        processNotifyErrorStatusToCloud(SET_PROFILE_UNLOCKED);
        return restoreStatus;
    }

    /**
     * @brief Method used to check if string is numeric or not.
     * @param value : String value used for checking numeric.
     * @return status : true if value is numeric and false otherwise.
     */
    private boolean isNumeric(String value) {
        boolean status;
        if (value == null || value.length() == PersonalAccountServiceConstants.DATA_VALUE_ZERO) {
            status = false;
        } else {
            status = value.chars().allMatch(Character::isDigit);
        }
        return status;
    }

    /**
     * @brief Method used to encrypting the modules data.
     * @param otherModuleValue : String value used to denote other modules data.
     */
    private String getEncryptedData(String otherModuleValue) {
        String encodedOtherModuleData = "";
        try {
            IBinder keyMasterBinder = ExtSrvManager.getInstance().getService(Const.KEYMASTERWRAPPER_SERVICE);
            if (keyMasterBinder != null) {
                SettingsProtector mProtector = new SettingsProtector(keyMasterBinder);
                byte[] encryptedOtherModuleValue = mProtector.wrap(otherModuleValue.getBytes());
                encodedOtherModuleData = Base64.getEncoder().encodeToString(encryptedOtherModuleValue);
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_WRAP_DATA_COMPLETED);
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_GET_ENCRYPTED_DATA_NULL_KEY_MASTER_BINDER);
            }
        } catch (RemoteException remoteException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_ENCRYPTED_DATA_REMOTE_EXCEPTION);
        } catch (SettingsProtector.UserSettingsProtectorException settingsProtectionException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_GET_ENCRYPTED_DATA_SETTINGS_PROTECTION_EXCEPTION);
        } catch (IllegalArgumentException illegalArgumentException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_GET_ENCRYPTED_DATA_ILLEGAL_ARGUMENT_EXCEPTION);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_SEND_DATA_TO_ENGG_MODE_SETTINGS_DATA, encodedOtherModuleData);
        return encodedOtherModuleData;
    }

    /**
     * @brief Method used to decrypting the modules data.
     * @param value : String value used to denote other modules data in encrypted form.
     */
    private String getDecryptedData(String value) {
        String settingsUnWrappedData = "";
        String restoreStatus = PersonalAccountServiceConstants.EMPTY_STRING;
        try {
            IBinder keyMasterBinder = ExtSrvManager.getInstance().getService(Const.KEYMASTERWRAPPER_SERVICE);
            if (keyMasterBinder != null) {
                SettingsProtector mProtector = new SettingsProtector(keyMasterBinder);
                byte[] settingsDecryptedValues = mProtector.unwrap(Base64.getMimeDecoder().decode(value));
                settingsUnWrappedData = new String(settingsDecryptedValues);
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SETTINGS_UNWRAP_DATA,
                        settingsUnWrappedData);
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_GET_DECRYPTED_DATA_KEYMASTER_BINDER_NULL);
            }
        } catch (RemoteException remoteException) {
            restoreStatus.concat(remoteException.getMessage());
        } catch (SettingsProtector.UserSettingsProtectorException settingsProtectionException) {
            restoreStatus.concat(settingsProtectionException.getMessage());
        } catch (IllegalArgumentException illegalArgumentException) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_GET_DECRYPTED_DATA_ILLEGAL_ARGUMENT_EXCEPTION);
        }
        return settingsUnWrappedData;
    }

    /**
     * @brief Method used to export shared preference values to engineering mode.
     * @param accountActiveHistory : Active account history.
     * @param accountOrder : Account order.
     */
    private void exportAccountSharedPreferenceValue(String accountActiveHistory, String
            accountOrder) {
        String accDetails = "History:" + accountActiveHistory + " Order:" + accountOrder;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_EXPORT_SHARED_PREF_ACTIVE_ACCOUNT_HISTORY, accDetails);
        mAccountActiveHistory = accountActiveHistory;
        mSortedAccountOrder = accountOrder;
    }

    /**
     * @brief Method used to register vehicle  module callback.
     * @param callback : Instance of IPersonalAccountVehicleListener.
     */
    public synchronized void registerVehicleModuleCallback(IPersonalAccountVehicleListener callback) {
        if (callback != null) {
            mVehicleCallbacks.register(callback);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_VEHICLE_CALLBACK_NULL);
        }
    }

    /**
     * @brief Method used to unregister vehicle  module callback.
     * @param callback : Instance of IPersonalAccountVehicleListener.
     */
    public void unregisterVehicleModuleCallback(IPersonalAccountVehicleListener callback) {
        if (callback != null) {
            mVehicleCallbacks.unregister(callback);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_VEHICLE_CALLBACK_NULL);
        }
    }

    /**
     * @brief This method is used to restore all settings to default profile.
     */
    public synchronized void restoreVehicleModuleSettingsToDefault() {
        mIsClearOrRestoreRequest = false;
        int vehicleModel = PersonalAccountVehicleConfigManager.getInstance().getVehicleModelString();
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_RESTORE_DEFAULT_SETTINGS_VEHICLE_MODEL,  + vehicleModel);

        mClearRestoreLastOperationType = PersonalAccountServiceConstants.RESTORE_DEFAULT_SETTING;
        if (isValidVehicleModel(vehicleModel)) {
            //For D2_DJ/DT/RU/DS can35 is not available and but telematic signals must be sent.
            if (PersonalAccountVehicleConfigManager.getInstance().isPNetArchitecture()) {
                if (isTelematicSignalSupported()) {
                    PersonalAccountCpuCommManager.getInstance()
                            .sendRestoreSettingstoDefaultReq();
                } else {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_SHOULD_CHECK_TELEMATIC_FALSE);
                }
            } else {
                if (isCanNode35Present()) {
                    PersonalAccountIpcManager.getInstance().setStatus(IpcManagerConstants
                            .Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT, ACTIVE);
                } else {
                    sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_CAN_NODE_35_ABSENT);
                }
            }
        }
        notifyRestoreDefaultSettingResponse(vehicleModel);
    }

    /**
     * @brief Checks whether the vehicle model is a valid one.
     * @param vehicleModel : Vehicle Model
     * @return boolean: Valid or not.
     */
    public boolean isValidVehicleModel(int vehicleModel) {
        boolean isValidModel = false;
        if (vehicleModel == PersonalAccountConstants.VehicleModel.BEV
                || vehicleModel == PersonalAccountConstants.VehicleModel.COMPASS
                || vehicleModel == PersonalAccountConstants.VehicleModel.RENEGADE
                || vehicleModel == PersonalAccountConstants.VehicleModel.TORO_MCA
                /*|| vehicleModel == PersonalAccountConstants.VehicleModel.DUV*/
                || vehicleModel == PersonalAccountConstants.VehicleModel.ARGOX
                || vehicleModel == PersonalAccountConstants.VehicleModel.DUCATO_MCA
                || vehicleModel == PersonalAccountConstants.VehicleModel.FASTBACK
                || vehicleModel == PersonalAccountConstants.VehicleModel.DT
                || vehicleModel == PersonalAccountConstants.VehicleModel.DJ_D2
                || vehicleModel == PersonalAccountConstants.VehicleModel.DS
                || vehicleModel == PersonalAccountConstants.VehicleModel.RU
                || vehicleModel == PersonalAccountConstants.VehicleModel.PRO_MASTER
                || vehicleModel == PersonalAccountConstants.VehicleModel.G_CHEROKEE
                || vehicleModel == PersonalAccountConstants.VehicleModel.DT25) {
            isValidModel = true;
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ISVALID_VEHICLE_MODEL_VALID, vehicleModel);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ISVALID_VEHICLE_MODEL_INVALID, vehicleModel);
        }
        return isValidModel;
    }

    /**
     * @brief Method to reset the timer for clear data or restore settings.
     * @param carModel : Car model WL/ Other models
     */
    @Override
    public void notifyClearRestoreNonReceptionStatus(int carModel) {
        int requestType = mClearRestoreLastOperationType;
        String data = "CarModel:" + carModel + " RequestType:" + requestType;
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_NON_RECEPTION_STATUS_MODEL,
                data);
        if (requestType != INVALID_DATA_VALUE) {
            //Retry count is 3.
            if (mRetryClearRestoreCount < CLEAR_RESTORE_RETRY_MAX_COUNT) {
                mRetryClearRestoreCount++;
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_NON_RECEPTION_STATUS_RETRY_COUNT,
                        mRetryClearRestoreCount);
                if (requestType == PersonalAccountServiceConstants.RESTORE_DEFAULT_SETTING) {
                    restoreVehicleModuleSettingsToDefault();
                } else if (requestType == PersonalAccountServiceConstants.CLEAR_PERSONAL_DATA) {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_NOTIFY_CLEAR_RESTORE_NON_RECPTN_STATUS_CAN35_CLR_PERSONAL_DATA_RETRY);
                    //Clear personal account data not applicable at this point.
                    //clearPersonalAccountDataForVehicleModule();
                } else {
                    //No operation.
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_MANAGER_NOTIFY_CLEAR_RESTORE_NON_RECPTN_STATUS_CAN35_CLR_INVALID_REQ_TYPE,
                            requestType);
                }
            } else {
                //Notify Error to SystemSettings to show popup.
                if (requestType == PersonalAccountServiceConstants.RESTORE_DEFAULT_SETTING) {
                    notifyTelematicErrorStatus(PersonalAccountServiceConstants.RESTORE_DEFAULT_SETTING,
                            carModel);
                } else if (requestType == PersonalAccountServiceConstants.CLEAR_PERSONAL_DATA) {
                    notifyTelematicErrorStatus(PersonalAccountServiceConstants.CLEAR_PERSONAL_DATA,
                            carModel);
                } else {
                    //No operation.
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_MANAGER_NOTIFY_CLEAR_RESTORE_NON_RECPTN_STATUS_CAN35_CLR_INVALID_REQ_TYPE,
                            requestType);
                }
            }
        }
    }

    /**
     * @brief Method to restore settings to default
     * @param status : status of restoring data from database
     * @param index : count of broadcast
     */
    private void broadCastRestoreSettingsToDefault(int status, int index) {
        try {
            switch (status) {
                case PersonalAccountListenerConstants
                        .RESTORE_ACCOUNT_TO_DEFAULT_STATUS_SUCCESS:
                    mVehicleCallbacks.getBroadcastItem(index)
                            .notifyRestoreSettingsToDefaultStatus(status);
                    break;
                case PersonalAccountListenerConstants
                        .RESTORE_ACCOUNT_TO_DEFAULT_STATUS_FAILURE:
                    mVehicleCallbacks.getBroadcastItem(index)
                            .notifyRestoreSettingsToDefaultStatus(status);
                    break;
                default:
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_BROADCAST_RESTORE_SETTNGS_DEFAULT_INVALID_STATUS);
                    break;
            }
        } catch (RemoteException exception) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_VEHICLE_CALLBACK_EXCEPTION, exception.getMessage());
        } catch (NullPointerException e) {
            //This exception needs to be handled in SSM module. It can be seen exception happens when
            //AudioService.playSoundEffect(int) is invoked by SSM.
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_BROADCAST_RESTORE_SETTNGS_DEFAULT_NULLPOINTER_EXCEPTION);
        }
    }

    /**
     * @brief This method is used to clear all personal account data.
     * @param requestType : request type.
     */
    public synchronized void clearPersonalAccountDataForVehicleModule(int requestType) {
        mIsClearOrRestoreRequest = false;
        PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_TRUE);
        processNotifyErrorStatusToCloud(SET_PROFILE_LOCKED);
        mAccountSwitchStatus = PersonalAccountConstants.ACCOUNT_SWITCH_NOT_COMPLETED;
        int vehicleModel = PersonalAccountVehicleConfigManager.getInstance().getVehicleModelString();
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CLEAR_PERSONAL_DATA_VEHICLE_MODEL, +vehicleModel);

        mClearRestoreLastOperationType = PersonalAccountServiceConstants.CLEAR_PERSONAL_DATA;
        if (isValidVehicleModel(vehicleModel)) {
            //For D2_DJ/DT/RU/DS can35 is not available and telematic signals must be sent.
            if (PersonalAccountVehicleConfigManager.getInstance().isPNetArchitecture()) {
                if (isTelematicSignalSupported()) {
                    PersonalAccountCpuCommManager.getInstance()
                            .sendClearPersonalDataReq();
                } else {
                    sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SHOULD_CHECK_TELEMATIC_FALSE);
                }
            } else {
                if (isCanNode35Present()) {
                    PersonalAccountIpcManager.getInstance().setStatus(IpcManagerConstants
                            .Kind.CLEAR_PERSONAL_DATA, ACTIVE);
                } else {
                    sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_CAN_NODE_35_ABSENT);
                }
            }
            //Start Clear personal data without waiting for telematic response.
            processTimeHandlerForClearPersonalData(vehicleModel, requestType);
        } else {
            notifyClearPersonalData(PersonalAccountConstants.NON_WL_DEVICES_FOR_TELEMATICS, requestType);
        }
    }

    /**
     * @brief Method to clear data from vehicle module
     * @param status : status of clearing data from database
     * @param index : count of broadcast
     */
    private void broadCastClearDataFromVehicle(int status, int index) {
        try {
            if (status != PersonalAccountServiceConstants.INVALID_VALUE) {
                if (index == 0) {
                    clearAllAccountHistory();
                    //checking vehicle model status. if WL model need two default profile.
                    // Other model only need one profile.
                    int vehicleModel = PersonalAccountVehicleConfigManager.getInstance().getVehicleModelString();
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_MAN_BROAD_CLEAR_DATA_FROM_VEHI_ENTRY);
                    if (PersonalAccountManager.getAccountManagerInstance()
                            .getMemorySeatAvailability(vehicleModel)) {
                        createDefaultAccountForAllVehicles(DEFAULT_ACCOUNT_ID, DEFAULT_ACCOUNT_NAME,
                                DATA_VALUE_ONE, mDriverOneSelectedStatus);
                        createDefaultAccountForAllVehicles(DEFAULT_SECOND_ACCOUNT_ID,
                                DEFAULT_SECOND_ACCOUNT_NAME, DATA_VALUE_TWO, mDriverTwoSelectedStatus);

                        if (mDriverTwoSelectedStatus == SELECTED_TRUE) {
                            sLogUtility.info(PersonalAccountLogUtilityConstants
                                            .PA_MAN_BROAD_CLEAR_DATA_FROM_VEHI_DRI_TWO_SELECTED_STATUS,
                                    mDriverTwoSelectedStatus);
                            saveActiveAccount(DEFAULT_SECOND_ACCOUNT_ID);
                            mAccountIdInWlAfterClearPersonalData = DEFAULT_SECOND_ACCOUNT_ID;
                        } else {
                            sLogUtility.info(PersonalAccountLogUtilityConstants
                                            .PA_MAN_BROAD_CLEAR_DATA_FROM_VEHI_DRI_ONE_SELECTED_STATUS,
                                    mDriverOneSelectedStatus);
                            saveActiveAccount(DEFAULT_ACCOUNT_ID);
                            mAccountIdInWlAfterClearPersonalData = DEFAULT_ACCOUNT_ID;
                        }

                    } else {
                        sLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_MAN_BROAD_CLEAR_DATA_FROM_VEHI_CREATE_DEFAULT);
                        createDefaultAccount();
                        int defaultAccountId = mActiveAccountHistory.peek();
                        saveActiveAccount(defaultAccountId);
                        mAccountIdInWlAfterClearPersonalData = defaultAccountId;
                        sLogUtility.info(PersonalAccountLogUtilityConstants
                                        .PA_MAN_BROAD_CLR_DATA_FRM_VEHI_WLAFTR_CLR_PRSNL_DATA,
                                mAccountIdInWlAfterClearPersonalData);
                    }
                } else {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MAN_BROAD_CLEAR_DATA_FROM_VEHI_INDEX, index);
                }


                mVehicleCallbacks.getBroadcastItem(index)
                        .notifyClearPersonalAccountDataStatus(PersonalAccountListenerConstants
                                .CLEAR_PERSONAL_ACCOUNT_DATA_SUCCESS);
            } else {
                mVehicleCallbacks.getBroadcastItem(index)
                        .notifyClearPersonalAccountDataStatus(PersonalAccountListenerConstants
                                .CLEAR_PERSONAL_ACCOUNT_DATA_FAILURE);
            }
        } catch (RemoteException exception) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_VEHICLE_CALLBACK_EXCEPTION, exception.getMessage());
        } catch (NullPointerException e) {
            //This exception needs to be handled in SSM module. It can be seen exception happens when
            //AudioService.playSoundEffect(int) is invoked by SSM.
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_MAN_BROAD_CLEAR_DATA_FROM_VEHI_NULLPOINTER_EXCEPTION);
        }
    }

    /**
     * @brief Method to clear all account history
     */
    private void clearAllAccountHistory() {
        if (mActiveAccountHistory != null && mAccountOrder != null) {
            mActiveAccountHistory.clear();
            mAccountOrder.clear();
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_CLEAR_ALL_ACCOUNT_HISTORY, Arrays
                    .toString(mActiveAccountHistory.toArray()));
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_CLEAR_ALL_ACCOUNT_ORDER, Arrays.toString(mAccountOrder
                    .toArray()));
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_CLR_ALL_ACCOUNT_HISTORY_NULL,
                    "mAccountActiveHistory or mAccountOrder null");
        }
    }

    /**
     * @brief This method is used to notify other modules when personal account is initialised.
     * @return boolean : true if personal account is initialised and false otherwise.
     */
    public boolean isPersonalAccountInitialised() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_IS_PA_INITIALIZED, mPersonalAccountInitialised);
        return mPersonalAccountInitialised;
    }

    /**
     * @brief This method is used to set personal account initialised status.
     * @param status : personal account initialized status
     */
    public void setPersonalAccountInitialised(boolean status) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_SET_PA_INITIALIZED_STATUS, status);
        mPersonalAccountInitialised = status;
    }

    /**
     * @brief Method to get default text language
     */
    public int getTextLanguage() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_GET_TEXT_LANGUAGE_ID, mDefaultTextLanguage);
        return mDefaultTextLanguage;
    }

    /**
     * @brief Method to get current text language set
     */
    public int getCurrentLanguageSet() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_GET_CURRENT_LANGUAGE_SET, mCurrentTextLanguageSet);
        return mCurrentTextLanguageSet;
    }

    /**
     * @brief Method to get default text language
     */
    public int getPnetTextLanguage() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_GET_TEXT_PNET_LANGUAGE_ID, mDefaultTextLanguagePnet);
        return mDefaultTextLanguagePnet;
    }

    /**
     * @brief Method to get default voice language
     */
    public int getVoiceLanguage() {
        return mDefaultVoiceLanguage;
    }

    /**
     * @brief Method to get default cluster language
     */
    public int getClusterLanguage() {
        return mDefaultClusterLanguage;
    }

    /**
     * @brief Method to get  text language set
     */
    public int[] getTextLanguageSet() {
        int[] textLanArray = Arrays.copyOf(mDefaultTextLanguageSet, mDefaultTextLanguageSet.length);
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_GET_TEXT_LANGUAGE_ARRAY, Arrays.toString(textLanArray));
        return textLanArray;
    }

    /**
     * @brief Method to get voice language set
     */
    public int[] getVoiceLanguageSet() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_GET_VOICE_LANGUAGE, Arrays.toString(mDefaultVoiceLanguageSet));
        return Arrays.copyOf(mDefaultVoiceLanguageSet, mDefaultVoiceLanguageSet.length);
    }

    /**
     * @brief Method to get cluster language set
     */
    public int[] getClusterLanguageSet() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_GET_CLUSTER_LANGUAGE, Arrays.toString(mDefaultClusterLanguageSet));
        return Arrays.copyOf(mDefaultClusterLanguageSet, mDefaultClusterLanguageSet.length);
    }

    /**
     * @brief Method to get additional language set
     */
    public int[] getAdditionalLanguageSet() {
        int[] additionalLanguageSet = mAdditionalLangIdList.stream().mapToInt(Integer::valueOf).toArray();
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_GET_ADDITIONAL_LANGUAGE, Arrays.toString(additionalLanguageSet));
        return additionalLanguageSet;
    }

    /**
     * @brief Method to get default language set for Pnet
     */
    public int[] getTextLanguageSetForPnet() {
        int[] textLanPnetArray = Arrays.copyOf(mDefaultTextLanguageSet, mDefaultTextLanguageSet.length);
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_GET_PNET_TEXT_LANGUAGE_ARRAY, Arrays.toString(textLanPnetArray));
        return textLanPnetArray;
    }

    /**
     * Method to get active account name
     * @return will return the name os String
     */
    public String getAccountName() {
        String accountName = EMPTY_STRING;
        try {
            if (mPersonalAccountInitialised) {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_GET_ACCOUNT_NAME_PA_INITIALIZED);
                PersonalAccountData currentActiveAccount = getActiveAccount();
                if (currentActiveAccount != null) {
                    accountName = getAccountNameFromResource(currentActiveAccount.getName());
                } else {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_GET_CURRENT_ACTIVE_ACCOUNT_NULL);
                }
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_GET_ACCOUNT_NAME_PA_NOT_INITIALIZED);
            }
        } catch (IllegalStateException ex) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_GET_CURRENT_ACTIVE_ACCOUNT_NAME_EXCEPTION, ex.getMessage());
        }
        return accountName;
    }

    /**
     *@brief Method to get account name
     */
    private String getAccountNameFromResource(String name) {
        String accountName = EMPTY_STRING;
        if (name != null) {
            if (name.equalsIgnoreCase(DEFAULT_NAME)) {
                accountName = mContext.getString(hmi.common.resources.R.string.pa_default_account_name);
            } else if (name.equalsIgnoreCase(DEFAULT_SECOND_NAME)) {
                accountName = mContext.getString(hmi.common.resources.R.string.pa_default_second_account_name);
            } else {
                accountName = name;
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MAN_GET_ACC_NME_NULL);
        }
        return accountName;
    }

    /**
     * @brief Method to start timer
     */
    public void startTimer() {
        mTimerRunningStatus = PersonalAccountConstants.TIMER_RUNNNING;
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_START_TIMER_TIME_REMAINING,
                (int) mTimerRemaining);
        mCountDownTimer.start();
    }

    /**
     * @brief Method to get timer running status
     * @return mTimerRunningStatus : Status of timer
     */
    public int getTimerRunningStatus() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_GET_TIMER_RUNNING_STATUS, mTimerRunningStatus);
        return mTimerRunningStatus;
    }

    /**
     * @brief Method to get last known sxm key
     * @return String : Sirius xm profile key
     */
    public String getLastKnownSxmKey() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_GET_LAST_SXM_KEY, "-" + mSiriusXmProfileKey);
        return mSiriusXmProfileKey;
    }

    /**
     * @brief method to get the settings loaded status
     * @param status instance of settings loaded status
     */
    public void onSettingsLoaded(boolean status) {
        mSharedPreferences = mContext.getSharedPreferences(ACCOUNT_PREFERENCE, PRIVATE_MODE);
        String info = "Status:" + status + " ClearOrRestore:" + mIsClearOrRestoreRequest
                + " HmiShowWelcomePopup:" + mHmiShowWelcomePopup;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_ON_SETTINGS_LOADED_IS_CLEAR_OR_RESTORE_REQUEST,
                info);
        // Below checking is mainly for showing welcomePopup on below scenario's:
        // 1.Some time StatusBar module onChanged() event will not invoke, in that case welcome popup
        // will not show.So for resolving that issue we are using a flag checking in onSettingsLoaded() function
        // Two flags are used for checking:
        // i.mHmiShowWelcomePopup : this flag for WelcomePopup status
        // ii.mProfileSwitch : This flag only true in profile switching scenario, all other cases it will be false.
        // So in below condition it will exclude profile switching case because in profile switching
        // welcome popup already showing. No need need to conflict with profile switch case.
        if (mHmiShowWelcomePopup && (!mProfileSwitch)) {
            showWelcomePopup();
        }
        PersonalAccountData personalAccountData = getActiveAccount();

        if (!mIsClearOrRestoreRequest) {
            String topActivity = PersonalAccountScreenManager.getInstance().getTopActivity();
            String logActivityInfo = "topActivity:" + topActivity
                    + " mProfileChangeFromInit:" + mProfileChangeFromInit
                    + " mIsHmiConnected:" + mIsHmiConnected;
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_ON_SETTINGS_LOADED_TOP_ACTIVITY, logActivityInfo);
            if (Objects.equals(topActivity, PersonalAccountServiceConstants.PA_ACTIVITY_NAME)
                    || (mProfileChangeFromInit) || mIsHmiConnected) {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_ON_SETTINGS_LOADED_PA_HMI_IN_TOP);
                mThemeModeHandler.removeCallbacks(mThemeModeRunnable);
                mThemeModeHandler.postDelayed(mThemeModeRunnable, DELAY_BEFORE_WELCOME_POPUP);
            } else {
                if (valetModeStatus() == PersonalAccountConstants.VALET_MODE_NOT_ACTIVE) {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_ON_SETTINGS_LOADED_VALET_MODE_NOT_ACTIVE);
                    processSendBroadCastForMemorySetRecall(getActiveAccount(), INVALID_DATA_VALUE,
                            PersonalAccountServiceConstants
                                    .ACTION_HARD_KEY_MEMORY_SEAT_RECALL_POPUP);
                } else {
                    sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MAN_ONSETTINGS_LOADED_VALET_MODE_ACTIVE);
                }
            }
        }
        if (personalAccountData != null) {
            setStatusBarIcon(personalAccountData.getId());
        }
        mIsClearOrRestoreRequest = false;
        if (mSharedPreferences != null) {
            boolean profileSwitch = mSharedPreferences.getBoolean(PROFILE_SWITCH_STATUS, true);
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ON_SETTINGS_LOADED_PROFILE_SWITCH_STATUS,
                    profileSwitch);
            SharedPreferences.Editor editor = mSharedPreferences.edit();
            if (editor != null) {
                editor.putBoolean(PROFILE_SWITCH_STATUS, status);
                editor.apply();
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MAN_ONSETTINGS_LOADED_EDITOR_NULL);
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ON_SETTINGS_LOADED_SHARED_PREF_NULL);
        }
    }


    /**
     * @brief method to show the welcome popup
     */
    public void processAccountLoadingOnAppResume() {
        mHmiShowWelcomePopup = true;
        PersonalAccountManager.getAccountManagerInstance().setPersonalAccountInitialised(true);
        PersonalAccountCpuCommManager.getInstance().subscribeVehicleCpuComListener(this);
        //showWelcomePopup();
    }

    /**
     * Method to set status bar icon
     * @param accountId : Id of account
     */
    private void setStatusBarIcon(int accountId) {
        if (mContext != null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SET_STATUS_BAR_ACCOUNT_ID, accountId);
            PersonalAccountData personalAccountData = getAccountData(accountId);
            if (personalAccountData != null) {
                int accountStatus = personalAccountData.getAccountStatus();
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_SET_STATUS_BAR_ACCOUNT_STATUS, accountStatus);
                if (accountStatus == VALET_ACCOUNT) {
                    setStatusBarAvatar(PersonalAccountServiceConstants.IC_VALET_MODE);
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_SET_STATUS_BAR_AVATAR_DATA_VALET_ACC, mAccountStatusValue);
                } else if (accountStatus == CUSTOM_ACCOUNT || accountStatus == DEFAULT_ACCOUNT) {
                    PersonalAvatarData personalAvatarData = personalAccountData.getAvatarData();
                    if (personalAvatarData != null) {
                        int avatarType = personalAvatarData.getAvatarType();
                        sLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_MANAGER_SET_STATUS_BAR_AVATAR_TYPE, avatarType);
                        if (avatarType == PersonalAccountServiceConstants.AVATAR_TYPE_IMAGE) {
                            String resourceId = personalAvatarData.getFirstResourceId();
                            String statusBarResourceId = resourceId + TAG_SMALL;
                            setStatusBarAvatar(statusBarResourceId);
                        } else {
                            setTextAsStatusBarAvatar(personalAccountData);
                        }
                    } else {
                        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SET_STATUS_BAR_AVATAR_DATA_NULL);
                    }
                } else {
                    sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SET_STATUS_BAR_ICON_OTHER_ACC);
                }
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SET_STATUS_BAR_ACCOUNT_DATA_NULL);
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SET_STATUS_BAR_ICON_NULL_CONTEX);
        }
    }

    /**
     * Method to set the first char of profile name as avatar
     *
     * @param personalAccountData Current profile data
     */
    private void setTextAsStatusBarAvatar(PersonalAccountData personalAccountData) {
        String text = "";
        PersonalAvatarData personalAvatarData = personalAccountData.getAvatarData();
        String accountName = personalAccountData.getName();
        if (accountName != null) {
            accountName = getDefaultAccountName(accountName);
            text = accountName.substring(PersonalAccountServiceConstants
                    .ACCOUNT_NAME_BEGIN_INDEX, PersonalAccountServiceConstants
                    .ACCOUNT_NAME_FIRST_INDEX);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SET_TEXT_AS_STATUS_BAR_AVATAR_ACC_NME_NULL);
        }
        String textColor = personalAvatarData.getFirstResourceId();
        if (TextUtils.isEmpty(textColor)) {
            textColor = AVATAR_TEXT_COLOR;
        }
        String textBackgroundColor = personalAvatarData.getSecondResourceId();
        if (TextUtils.isEmpty(textBackgroundColor)) {
            textBackgroundColor = AVATAR_BACKGROUND_COLOR;
        }
        String colors = "TextColor:" + textColor + " BackgroundColor:" + textBackgroundColor;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_SET_TXT_AS_STAT_BAR_AVAT_TXT_COLOR, colors);
        Bitmap avatarBitmap = getColorBasedBitmap(text, textColor, textBackgroundColor);
        boolean isAvatarShapeSquare = getAvatarShapeFromXMl();
        if (!isAvatarShapeSquare) {
            Drawable roundedImageDrawable = createRoundedBitmapDrawable(mContext.getResources(), avatarBitmap);
            avatarBitmap.recycle();
            avatarBitmap = getAvatarBitmap(roundedImageDrawable);
        }
        StatusBarSupport.init(mContext);
        Bitmap finalAvatarBitmap = avatarBitmap;
        StatusBarSupport.getInstance(statusBarSupport -> {
            if (statusBarSupport != null) {
                statusBarSupport.setShortcutIcon(StatusBarSupport
                        .STATUS_BAR_SHORTCUT_PROFILE, finalAvatarBitmap, finalAvatarBitmap, true);
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_STATUS_BAR_SUPPORT_NULL);
            }
        });
    }

    /**
     * @brief Method to get avatar bitmap
     * @param drawable : Instance of drawable
     * @return Bitmap : bitmap of color based avatar
     */
    private Bitmap getAvatarBitmap(Drawable drawable) {
        Bitmap avatarBitmap = null;
        if (drawable != null) {
            avatarBitmap = Bitmap.createBitmap(BITMAP_WIDTH, BITMAP_HEIGHT, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(avatarBitmap);
            drawable.setBounds(LEFT_BOUND, TOP_BOUND, RIGHT_BOUND, BOTTOM_BOUND);
            drawable.draw(canvas);
        }
        return avatarBitmap;
    }

    /**
     * @brief Method to get color bitmap
     * @param text : First letter of account name
     * @param colorText : color of text
     * @param background : background color of text
     * @return Bitmap : bitmap of color based avatar
     */
    private Bitmap getColorBasedBitmap(String text, String colorText, String background) {
        Bitmap colorBitmap = Bitmap.createBitmap(COLOR_BITMAP_WIDTH, COLOR_BITMAP_HEIGHT, Bitmap.Config.ARGB_8888);
        Paint textPaint = new Paint();
        textPaint.setAntiAlias(true);
        textPaint.setTextSize(LETTER_SIZE);
        textPaint.setTypeface(Typeface.defaultFromStyle(Typeface.NORMAL));
        textPaint.setColor(Color.parseColor(colorText));
        Canvas canvas = new Canvas(colorBitmap);
        Paint backgroundPaint = new Paint();
        backgroundPaint.setColor(Color.parseColor(background));
        Rect rect = new Rect();
        rect.inset(canvas.getWidth(), canvas.getHeight());
        canvas.drawRect(rect, backgroundPaint);
        float measuredTextWidth = textPaint.measureText(text);
        double xOffset = (((double) canvas.getWidth() - measuredTextWidth) / CONSTANT_TWO);
        double yOffset = (((double) canvas.getHeight() / CONSTANT_TWO) - (((double) textPaint.descent()
                + (double) textPaint.ascent()) / CONSTANT_TWO));
        canvas.drawText(text, (float) xOffset, (float) yOffset, textPaint);
        return colorBitmap;
    }

    /**
     * Function to create rounded bitmap
     * @param resources resource
     * @param bitmap bitmap to be processed
     * @return rounded bitmap
     */
    public static RoundedBitmapDrawable createRoundedBitmapDrawable(Resources resources,
                                                                    Bitmap bitmap) {
        final double bitmapWidth = bitmap.getWidth();
        final double bitmapHeight = bitmap.getHeight();

        // Calculate the bitmap radius
        final double bitmapRadius = Math.min(bitmapWidth, bitmapHeight) / 2F;
        final double bitmapSquareWidth = Math.min(bitmapWidth, bitmapHeight);

        /*
            Initializing a new empty bitmap.
            Set the bitmap size from source bitmap
        */
        final Bitmap roundedBitmap = Bitmap.createBitmap((int) bitmapSquareWidth,
                (int) bitmapSquareWidth, Bitmap.Config.ARGB_8888);

        // Initialize a new Canvas to draw empty bitmap
        final Canvas canvas = new Canvas(roundedBitmap);

        // Calculation to draw bitmap at the circular bitmap center position
        double x = (bitmapSquareWidth - (int) bitmapWidth) / 2F;
        double y = (bitmapSquareWidth - (int) bitmapHeight) / 2F;

        canvas.drawBitmap(bitmap, (int) x, (int) y, null);

        final RoundedBitmapDrawable roundedBitmapDrawable =
                RoundedBitmapDrawableFactory.create(resources, roundedBitmap);
        roundedBitmapDrawable.setCornerRadius((int) bitmapRadius);
        roundedBitmapDrawable.setAntiAlias(true);

        return roundedBitmapDrawable;
    }

    /**
     * @brief Notify driver recall response.
     * @param pos : position from vcpu.
     */
    @Override
    public void notifyDriverRecallResponse(int pos) {
        if (mCurrentProfileMemorySeatPosition == pos) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_NOTIFY_DRIVER_RECALL_RESPONSE_MEMORY_SEAT_POSITION_EQUALS_POS);
            resetMemorySeatValue();
            cancelAccountTimerHandler();
            checkInitiatedMemoryRecallScreen();

        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_NOTIFY_DRIVER_RECALL_RESPONSE_MEMORY_SEAT_POSITION_NOT_EQUALS_POS);
        }
    }

    /**
     * @brief notifyBatteryRemovalStatus.
     * @param batteryStatus : battery removal status .
     */
    @Override
    public void notifyBatteryRemovalStatus(byte batteryStatus) {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_NOTIFY_BATTERY_REMOVAL_STATUS,
                batteryStatus);
        if (batteryStatus == PersonalAccountCpuCommands.BATTERY_RESET) {
            mCountDownTimer.onFinish();
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_NOTIFY_BATTERY_RESET_RECEIVED);
            clearLanguageSetting(); // To reset language settings when battery reset occurs.
            clearSettings(PersonalAccountServiceConstants.HOUR_FORMAT_KEY);
            int valetModeStatus = valetModeStatus();
            if (valetModeStatus == PersonalAccountConstants.VALET_MODE_ACTIVE) {
                int status = deactivateValetMode();
                if (status == OperationStatus.SUCCESS) {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_NOTIFY_BATTERY_REMOVAL_VALET_MODE_DEACTIVATED);
                }
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_NOTIFY_BATTERY_REMOVAL_VALETMODE_NOT_ACTIVE);
            }
        } else {
            initTimerTimeRemaining();
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_NOTIFY_BATTERY_NOT_RESET);
        }
    }

    @Override
    public void clearRestoreClearPersonalDataFlag() {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANA_CLEAR_RESTO_CLEAR_PERS_DATA_FLAG_ENTRY);
        mIsClearOrRestoreRequest = false;
    }

    /**
     * @brief method to show welcome popup after reboot.
     */
    private void showWelcomePopup() {
        PersonalAccountData personalAccountData = getActiveAccount();
        if (personalAccountData != null) {
            PersonalAccountCpuCommManager.getInstance()
                    .sendPersonalAccountProfileManagementReq(RADIO_PROFILE_REQUEST,
                            getProfileNumberData(personalAccountData.getId()));
            saveActiveAccount(personalAccountData.getId());
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_WELCOMEPOPUP_ACTIVE_ACCOUNT_NOT_NULL);
            boolean isSquare = getAvatarShapeFromXMl();
            if (getDriverDistractionState() == PersonalAccountConstants
                    .JudgmentState.NOT_RESTRICTED) {
                Intent intent = new Intent();
                intent.setAction(PersonalAccountServiceConstants.ACTION_WELCOME_POPUP);
                intent.putExtra(PersonalAccountServiceConstants.PERSONAL_ACCOUNT_DATA_KEY, personalAccountData);
                intent.putExtra(AVATAR_SHAPE_KEY, isSquare);
                intent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
                sendBroadcastIntent(mContext, intent);
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_WELCOMEPOPUP_DD_RESTRICTION);
            }
            setStatusBarIcon(personalAccountData.getId());
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_INIT_ACTIVE_ACCOUNT_NULL);
        }
    }

    /**
     * @brief notifyDriverActionResponse.
     * @param data : notifyDriverActionResponse data .
     */
    @Override
    public void notifyDriverActionResponse(byte[] data) {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_NOTIFY_DRIVER_ACTION_RESPONSE_ENTRY);
        if (PersonalAccountVehicleConfigManager.getInstance()
                .getMemorySetRecallProxi() != DEFAULT_MEMORY_SEAT_PROXI_VALUE
                && isValidHardKeyMemorySeatModel(getVehicleModel())) {
            int status = getDriverDistractionState();
            if (status == PersonalAccountConstants.JudgmentState.NOT_RESTRICTED) {
                int valetModeStatus = valetModeStatus();
                if (valetModeStatus == PersonalAccountConstants.VALET_MODE_NOT_ACTIVE) {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_NOTIFY_DRIVER_ACTION_RESPONSE_NOT_RESTRICTED);
                    int[] hardKeyDriverResponseArray = convertToIntArray(data);
                    int mSaveReq = hardKeyDriverResponseArray[DATA_VALUE_ZERO];
                    int mRecallReq = hardKeyDriverResponseArray[DATA_VALUE_ONE];
                    int mPositionReq = hardKeyDriverResponseArray[DATA_VALUE_TWO];
                    String reqInfo = "SaveReq:" + mSaveReq + " RecallReq:" + mRecallReq
                            + " PositionReq:" + mPositionReq;
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_NOTIFY_DRIVER_ACTION_RESPONSE_SAVE_REQ, reqInfo);

                    int activeAccountId = getActiveAccountId();
                    PersonalAccountData personalAccountData = getAccountData(activeAccountId);
                    if (personalAccountData != null) {
                        sLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_MANAGER_NOTIFY_DRIVER_ACTION_RESPONSE_ACCOUNT_ID, activeAccountId);


                        if ((mSaveReq == DATA_VALUE_ONE) && (mRecallReq == DATA_VALUE_ZERO)
                                && (mPositionReq > DATA_VALUE_ZERO) && (mPositionReq < DATA_VALUE_THREE)) {

                            if (personalAccountData.getMemorySeat() != mPositionReq) {
                                sLogUtility.info(PersonalAccountLogUtilityConstants
                                        .PA_MANA_NOTI_DRI_ACT_RES_STAR_TO_CALL_PROC_SEND_BROAD_FN);
                                processSendBroadCastForMemorySetRecall(personalAccountData,
                                        mPositionReq,
                                        PersonalAccountServiceConstants.ACTION_HARD_KEY_MEMORY_SEAT_CHANGE_POPUP);
                            }
                        } else if ((mRecallReq == DATA_VALUE_ONE) && (mSaveReq == DATA_VALUE_ZERO)
                                && (mPositionReq > DATA_VALUE_ZERO) && (mPositionReq < DATA_VALUE_THREE)) {

                            PersonalAccountData recalledPersonalAccountData = mPersonalAccountDatabaseInstance
                                    .getAccountDataByMemorySeat(mPositionReq);
                            if (personalAccountData.getId() != recalledPersonalAccountData.getId()) {
                                int accountId = recalledPersonalAccountData.getId();
                                sLogUtility.info(PersonalAccountLogUtilityConstants
                                                .PA_MANA_NOTI_DRI_ACT_RES_RECALLED_PERSONAL_ACCO_DATA_ID, accountId);
                                String topActivity = PersonalAccountScreenManager.getInstance().getTopActivity();
                                sLogUtility.info(PersonalAccountLogUtilityConstants
                                                .PA_MANAGER_NOTIFY_DRIVER_ACTION_RESPONSE_TOP_ACTIVITY,
                                        topActivity);
                                if (Objects.equals(topActivity, PersonalAccountServiceConstants.PA_ACTIVITY_NAME)) {
                                    sLogUtility.info(PersonalAccountLogUtilityConstants
                                                    .PA_MNGR_NOTI_DRIVR_ACTN_RESPONSE_TOPACTIVITY_IS_PA_ACTVTY_NME);
                                    notifyProfilePropertyChange(PersonalAccountConstants.Property
                                                    .TAB_RESTRICTION_STATE_CHANGE,
                                            PersonalAccountServiceConstants.INVALID_VALUE,
                                            recalledPersonalAccountData.getId());
                                    setActiveAccount(accountId, OPERATION_TRUE, OPERATION_FALSE);
                                } else {
                                    setActiveAccount(accountId, OPERATION_FALSE, OPERATION_FALSE);
                                }

                                if ((!Objects.equals(topActivity, PersonalAccountServiceConstants.PA_ACTIVITY_NAME))
                                        && (!topActivity.equalsIgnoreCase(PersonalAccountServiceConstants
                                        .PROJECTION_ACTIVITY_NAME))) {
                                    sLogUtility.info(PersonalAccountLogUtilityConstants
                                            .PA_MNGR_NOTI_DRIVR_ACTN_RESPONSE_TOPACTIVITY_IS_NOT_PA_ACTVTY_NME);
                                    memorySeatRecallResponseProcess(mPositionReq,
                                            PersonalAccountServiceConstants.ACTION_HARD_KEY_MEMORY_SEAT_RECALL_POPUP);
                                }
                                setStatusBarIcon(accountId);
                            }
                        } else {
                            sLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_MANAGER_NOTIFY_DRIVER_ACTION_RESPONSE_OTHERS);
                        }
                    }
                }
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_NOTIFY_DRIVER_ACTION_RESPONSE_MEM_SEAT_RECALL_PROXY_NOT_SET);
        }
    }

    /**
     * @brief notifyPassengerActionResponse.
     * @param data : notifyPassengerActionResponse data .
     */
    @Override
    public void notifyPassengerActionResponse(byte[] data) {
        int driverDistractionStatus = getDriverDistractionState();
        if (driverDistractionStatus == PersonalAccountConstants.JudgmentState.NOT_RESTRICTED) {
            int valetModeStatus = valetModeStatus();
            if (valetModeStatus == PersonalAccountConstants.VALET_MODE_NOT_ACTIVE) {
                int[] passengerActionResponseArray = convertToIntArray(data);
                int passengerSeatSet = passengerActionResponseArray[DATA_VALUE_ZERO];
                int passengerSeatRecall = passengerActionResponseArray[DATA_VALUE_ONE];
                int passengerSeatPosition = passengerActionResponseArray[DATA_VALUE_TWO];
                String passengerInfo = "Seatset:" + passengerSeatSet + " SeatRecall:"
                        + passengerSeatRecall + " SeatPosition:" + passengerSeatPosition;
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_NOTIFY_PASSENGER_ACTION_RESPONSE_PASSENGER_SEAT_SET,
                        passengerInfo);
                String passengerMemorySeatPopupText =
                        getPassengerMemorySeatPopupText(passengerSeatSet, passengerSeatRecall,
                                passengerSeatPosition);
                Intent intent = new Intent();
                intent.setAction(PersonalAccountServiceConstants
                        .ACTION_PASSENGER_MEMORY_SEAT_POPUP);
                intent.putExtra(PersonalAccountServiceConstants.PERSONAL_ACCOUNT_DATA_KEY,
                        passengerMemorySeatPopupText);
                intent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
                sendBroadcastIntent(mContext, intent);
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_NOTIFY_PASSENGER_ACTION_RESPONSE_VALET_MODE_STATUS, valetModeStatus);
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_NOTIFY_PASSENGER_ACTION_RESPONSE_DRIVER_DISTRACTION_STATUS, driverDistractionStatus);
        }
    }

    /**
     * @brief Method for get passenger memory seat popup text.
     * @param passengerSeatSet : passenger memory seat set value.
     * @param passengerSeatRecall : passenger memory seat recall value.
     * @param passengerSeatPosition : passenger memory seat position value.
     * @return String : passenger seat popup text will be returned.
     */
    private String getPassengerMemorySeatPopupText(int passengerSeatSet, int passengerSeatRecall,
                                                   int passengerSeatPosition) {
        String passengerMemorySeatPopupText  = null;
        if ((passengerSeatSet == DATA_VALUE_ONE) && (passengerSeatRecall == DATA_VALUE_ZERO)
                && (passengerSeatPosition > DATA_VALUE_ZERO)
                && (passengerSeatPosition < DATA_VALUE_THREE)) {
            String content = mContext.getString(hmi.common.resources
                    .R.string.pa_title_passenger_seat_new_position);
            passengerMemorySeatPopupText = String.format(content, passengerSeatPosition);
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_GET_PASSENGER_MEM_SEAT_POPUP_TXT, passengerMemorySeatPopupText);
        } else if ((passengerSeatRecall == DATA_VALUE_ONE) && (passengerSeatSet == DATA_VALUE_ZERO)
                && (passengerSeatPosition > DATA_VALUE_ZERO)
                && (passengerSeatPosition < DATA_VALUE_THREE)) {
            String content = mContext.getString(hmi.common.resources
                    .R.string.pa_title_recalling_passenger_seat_position);
            passengerMemorySeatPopupText = String.format(content, passengerSeatPosition);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_GET_PASSENGER_MEM_SEAT_POS, passengerSeatPosition);
        }
        return passengerMemorySeatPopupText;
    }

    @Override
    public void processTimeHandlerForClearPersonalData(int carModel, int requestType) {
        if (PersonalAccountManager.getAccountManagerInstance()
                .getMemorySeatAvailability(carModel)) {
            //defaultProfileAndMemorySeatArrangementsInWl();
            defaultMemorySeatArrangementsForClearPersonalData();
        }
        if (carModel != PersonalAccountConstants.VehicleModel.G_CHEROKEE) {
            carModel = PersonalAccountConstants.NON_WL_DEVICES_FOR_TELEMATICS;
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_BEGIN_TIMER_FOR_CLR_PERSONAL_DATA_CAR_MODEL, carModel);
        mPersonalAccountTimerHandler.beginTimerForClearPersonalData(getAllAccounts().size(), carModel, requestType);
    }

    /**
     * Method to clear personal data
     */
    public void notifyClearPersonalDataResponse() {
        if (!mIsClearOrRestoreRequest) {
            int status = mPersonalAccountDatabaseInstance.clearAccountDataFromDbForVehicleModule();
            mProfileChangeFromInit = OPERATION_FALSE;
            mProfileSwitch = OPERATION_FALSE;
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_NOTIFY_CLEAR_PERSONAL_DATA_STATUS, status);
            setClearPersonalDataReqValues(status);
            PersonalAccountProviderManager.getInstance().clearData();
            PersonalAccountProviderManager.getInstance().clearCloudAccountData();
            int broadcastCount = mVehicleCallbacks.beginBroadcast();
            try {
                mIsClearOrRestoreRequest = true;
                for (int index = PersonalAccountServiceConstants.STARTING_INDEX_ZERO;
                     index < broadcastCount; index++) {
                    broadCastClearDataFromVehicle(status, index);
                }
                PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_FALSE);
                processNotifyErrorStatusToCloud(SET_PROFILE_UNLOCKED);
                int vehicleModel = PersonalAccountVehicleConfigManager.getInstance().getVehicleModelString();
                if (PersonalAccountManager.getAccountManagerInstance()
                        .isValidHardKeyMemorySeatModel(vehicleModel)) {
                    Bundle bundleArguments = new Bundle();
                    broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_DELETE_ALL,
                            bundleArguments);
                    //setActiveAccount(mActiveAccountHistory.peek(), OPERATION_FALSE, OPERATION_TRUE);
                    setActiveAccount(mAccountIdInWlAfterClearPersonalData, OPERATION_FALSE, OPERATION_TRUE);

                } else {
                    mAccountSwitchStatus = PersonalAccountConstants.ACCOUNT_SWITCH_COMPLETED;
                    notifyProfilePropertyChange(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGING,
                            PersonalAccountServiceConstants.INVALID_VALUE,
                            Objects.requireNonNull(getActiveAccount()).getId());
                    notifyProfilePropertyChange(PersonalAccountConstants.Property.CLEAR_PERSONAL_DATA,
                            PersonalAccountConstants.DEFAULT_ACCOUNT, PersonalAccountServiceConstants.INVALID_VALUE);
                    Bundle bundleArguments = new Bundle();
                    broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_DELETE_ALL,
                            bundleArguments);
                    broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED,
                            bundleArguments);
                }
                if (isValidConnectedProfileModel()) {
                    processNotifyProfileListToCloud();
                    PersonalAccountData personalAccountData = getActiveAccount();
                    if (personalAccountData != null) {
                        notifyAllProfileChangeToCloud(personalAccountData, OPERATION_FALSE);
                    } else {
                        sLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_MNGR_NOTIFY_CLR_PERSONAL_DATA_RESP_SETUP_INITIAL_ACTV_ACC_DATA_NULL);
                    }
                }

            } catch (IllegalStateException illegalStateException) {
                sLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_MNGR_NOTIFY_CLR_PERSONAL_DATA_RESP_ILLEGAL_STATE_EXCEPTION);
            } finally {
                if (broadcastCount > ZERO_LENGTH) {
                    mVehicleCallbacks.finishBroadcast();
                } else {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MNGR_NOTIFY_CLR_PERSONAL_DATA_RESP_BROADCAST_COUNT_ZERO);
                }
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MNGR_NOTIFY_CLR_PERSONAL_DATA_RESP_CLR_PERSONL_DATA_NONWL_IS_PROGRESS);
        }
    }

    /**
     * Method to clear personaldata for WL devices
     */
    public void notifyClearPersonalDataResponseWl() {
        if (!mIsClearOrRestoreRequest) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_NOTIFY_CLEAR_PERSONAL_DATA_WL_ENTRY);
            mSiriusXmProfileKey = PersonalAccountProviderManager.getInstance().getSxmKey();
            int status = mPersonalAccountDatabaseInstance.clearAccountDataFromDbForVehicleModule();
            mProfileChangeFromInit = OPERATION_FALSE;
            mProfileSwitch = OPERATION_FALSE;
            PersonalAccountProviderManager.getInstance().clearData();
            PersonalAccountProviderManager.getInstance().clearCloudAccountData();
            int broadcastCount = mVehicleCallbacks.beginBroadcast();
            try {
                mIsClearOrRestoreRequest = true;
                for (int index = PersonalAccountServiceConstants.STARTING_INDEX_ZERO;
                     index < broadcastCount; index++) {
                    broadCastClearDataFromVehicle(ACTIVE, index);
                }
                PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_FALSE);
                processNotifyErrorStatusToCloud(SET_PROFILE_UNLOCKED);
                setClearPersonalDataReqValues(IN_ACTIVE);
                Bundle bundleArguments = new Bundle();
                broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_DELETE_ALL,
                        bundleArguments);
                if (isValidConnectedProfileModel()) {
                    processNotifyProfileListToCloud();
                    PersonalAccountData personalAccountData = getActiveAccount();
                    if (personalAccountData != null) {
                        notifyAllProfileChangeToCloud(personalAccountData, OPERATION_FALSE);
                    } else {
                        sLogUtility.warn(PersonalAccountLogUtilityConstants
                                .PA_MANAGER_NOTIFY_CLEAR_PERSONAL_DATA_WL_SETUP_INITIAL_ACTV_ACC_DATA_NULL);
                    }
                }
                //setActiveAccount(mActiveAccountHistory.peek(), OPERATION_FALSE, OPERATION_TRUE);
                setActiveAccount(mAccountIdInWlAfterClearPersonalData, OPERATION_FALSE, OPERATION_TRUE);
            } catch (IllegalStateException illegalStateException) {
                sLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_NOTIFY_CLEAR_PERSONAL_DATA_WL_SETUP_INITIAL_ACTV_ACC_DATA_ILLEGAL_STATE_EXCEPTION);
            } finally {
                if (broadcastCount > ZERO_LENGTH) {
                    mVehicleCallbacks.finishBroadcast();
                } else {
                    sLogUtility.warn(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_NOTIFY_CLEAR_PERSONAL_DATA_WL_SETUP_INITIAL_ACTV_ACC_DATA_BROADCAST_COUNT_ZERO);
                }
            }
        } else {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_NOTIFY_CLEAR_PERSONAL_DATA_WL_SETUP_IN_PROGRESS);
        }
    }

    /**
     * @brief clearPersonalDataResponse for Wl devices.
     */
    public void clearPersonalDataResponseWl() {
        mSiriusXmProfileKey = PersonalAccountProviderManager.getInstance().getSxmKey();
        setClearPersonalDataReqValues(ACTIVE);
        if (mPersonalAccountDatabaseInstance != null) {
            mPersonalAccountDatabaseInstance.clearAccountVehicleDataFromDb();
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CLEAR_PERSONAL_DATA_WL_BROADCAST_TO_VEHICLE_ENTRY);

        Bundle bundleArguments = new Bundle();
        broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_DELETE_ALL,
                bundleArguments);
        broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED,
                bundleArguments);
    }

    @Override
    public void notifyRestoreDefaultSettingResponse(int carModel) {
        if (!mIsClearOrRestoreRequest) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_NOTIFY_RESTORE_DEFAULT_SETTINGS_NON_WL_ENTRY);
            PersonalAccountData currentActiveData = getActiveAccount();
            if (currentActiveData != null) {
                mIsClearOrRestoreRequest = true;
                int accountId = currentActiveData.getId();
                mSiriusXmProfileKey = mPersonalAccountDatabaseInstance.getSiriusXmProfile(accountId);
                if (TextUtils.isEmpty(mSiriusXmProfileKey)) {
                    mSiriusXmProfileKey = PersonalAccountProviderManager.getInstance().getSxmKey();
                }
                //No need to clear local or DB values.
                //Each modules will reset its corresponding settings individually.
                int status = PersonalAccountListenerConstants.RESTORE_ACCOUNT_TO_DEFAULT_STATUS_SUCCESS;
                mProfileChangeFromInit = OPERATION_FALSE;
                mProfileSwitch = OPERATION_FALSE;
                setRestoreDefaultSettingReqValues(ACTIVE);
                int broadcastCount = mVehicleCallbacks.beginBroadcast();
                try {
                    for (int index = PersonalAccountServiceConstants.STARTING_INDEX_ZERO;
                         index < broadcastCount; index++) {
                        broadCastRestoreSettingsToDefault(status, index);
                    }
                    mProfilePreference = PersonalAccountListenerConstants.ProfileChangePreference
                            .ACCOUNT_CHANGED_VIA_OTHER_OPERATION;
                    Bundle bundleArguments = new Bundle();
                    broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_RESET,
                            bundleArguments);
                    broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED,
                            bundleArguments);
                    //Reset the CAN signal after Restore processing.
                    if (PersonalAccountVehicleConfigManager.getInstance().isPNetArchitecture()) {
                        if (isTelematicSignalSupported()) {
                            sLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_MANAGER_NOTIFY_RESTORE_DEFAULT_SETTINGS_TELE_SUPPORT_TRUE);
                            PersonalAccountCpuCommManager.getInstance().sendResetForClearRestore();
                        } else {
                            TraceLog.log(Log.INFO, TAG, "TELEMATIC_SIGNAL_FALSE");
                        }
                    } else {
                        if (isCanNode35Present()) {
                            PersonalAccountIpcManager.getInstance().setStatus(IpcManagerConstants
                                    .Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT, IN_ACTIVE);
                        } else {
                            TraceLog.log(Log.INFO, TAG, "CAN_NODE_35_FALSE");
                        }
                    }
                } catch (IllegalStateException illegalStateException) {
                    sLogUtility.warn(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_VEHICLE_CALLBACK_EXCEPTION, illegalStateException.getMessage());
                } finally {
                    if (broadcastCount > ZERO_LENGTH) {
                        mVehicleCallbacks.finishBroadcast();
                    } else {
                        sLogUtility.warn(PersonalAccountLogUtilityConstants
                                .PA_MANAGER_NOTIFY_RESTORE_DEFAULT_SETTINGS_RESPONSE_BROADCAST_COUNT_ZERO);
                    }
                    setStatusBarIcon(accountId);
                }

            } else {
                sLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_NOTIFY_RESTORE_DEFAULT_SETTINGS_RESPONSE_CURRENT_ACTV_DATA_NULL);
            }
        } else {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_NOTIFY_RESTORE_DEFAULT_SETTINGS_RESPONSE_RESTORE_TO_DEFAULT_PROGRESS);
        }
    }

    @Override
    public void notifyRestoreDefaultSettingResponseWl() {
        if (!mIsClearOrRestoreRequest) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_NOTIFY_RESTORE_DEFAULT_SETTINGS_WL_ENTRY);

            PersonalAccountData currentActiveData = getActiveAccount();
            if (currentActiveData != null) {
                mIsClearOrRestoreRequest = true;
                int accountId = currentActiveData.getId();
                mSiriusXmProfileKey = mPersonalAccountDatabaseInstance.getSiriusXmProfile(accountId);
                if (TextUtils.isEmpty(mSiriusXmProfileKey)) {
                    mSiriusXmProfileKey = PersonalAccountProviderManager.getInstance().getSxmKey();
                }
                int status = mPersonalAccountDatabaseInstance
                        .restoreVehicleModuleSettingsToDefault(accountId);
                if (status == PersonalAccountListenerConstants.RESTORE_ACCOUNT_TO_DEFAULT_STATUS_SUCCESS) {

                    PersonalAccountProviderManager.getInstance().clearData();
                    PersonalAccountProviderManager.getInstance().clearCloudAccountData();
                }

                mProfileChangeFromInit = OPERATION_FALSE;
                mProfileSwitch = OPERATION_FALSE;
                int broadcastCount = mVehicleCallbacks.beginBroadcast();
                try {
                    for (int index = PersonalAccountServiceConstants.STARTING_INDEX_ZERO;
                         index < broadcastCount; index++) {
                        broadCastRestoreSettingsToDefault(status, index);
                    }

                    PersonalAccountIpcManager.getInstance().setStatus(IpcManagerConstants
                            .Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT, IN_ACTIVE);
                    mProfilePreference = PersonalAccountListenerConstants.ProfileChangePreference
                            .ACCOUNT_CHANGED_VIA_OTHER_OPERATION;
                    Bundle bundleArguments = new Bundle();
                    broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_RESET,
                            bundleArguments);
                    broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED,
                            bundleArguments);
                } catch (IllegalStateException illegalStateException) {
                    sLogUtility.warn(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_VEHICLE_CALLBACK_EXCEPTION, illegalStateException.getMessage());
                } finally {
                    if (broadcastCount > ZERO_LENGTH) {
                        mVehicleCallbacks.finishBroadcast();
                    } else {
                        sLogUtility.warn(PersonalAccountLogUtilityConstants
                                .PA_MANAGER_NOTIFY_RESTORE_DEFAULT_SETTINGS_RESPONSE_WL_BROADCAST_COUNT_ZERO);
                    }
                    setStatusBarIcon(accountId);
                }

            } else {
                sLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_NOTIFY_RESTORE_DEFAULT_SETTINGS_RESPONSE_WL_RESTORE_DEFAULT_ACTV_ACC_NULL);
            }
        } else {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_NOTIFY_RESTORE_DEFAULT_SETTINGS_RESPONSE_WL_RESTORE_TO_DEFAULT_PROGRESS);
        }
    }

    /**
     * @brief restoreDefaultSettingResponse for Wl devices.
     */
    public void restoreDefaultSettingResponseWl() {
        PersonalAccountData currentActiveData = getActiveAccount();
        if (currentActiveData != null) {
            setRestoreDefaultSettingReqValues(ACTIVE);
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_RESTORE_DEFAULT_SETTINGS_WL_BROADCAST_TO_VEHICLE_ENTRY);
            int restoreDefaultSettingReqValue = getRestoreDefaultSettingReqValues();
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_RESTORE_DEFAULT_SETTINGS_REQ_VALUE, restoreDefaultSettingReqValue);
            PersonalAccountIpcManager.getInstance().setStatus(IpcManagerConstants
                    .Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT, restoreDefaultSettingReqValue);
        } else {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_RESTORE_DEFAULT_SETTINGS_RESPONSE_WL_ACTV_ACC_NULL);
        }
    }

    /**
     * @brief Notifies the TBM error status.
     * @param requestType : Type of request clear personal data /restore default
     * @param carModel : Car model
     */
    @Override
    public void notifyTelematicErrorStatus(int requestType, int carModel) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_NOTIFY_TELEMATIC_ERROR, requestType);
        try {
            mAccountSwitchStatus = PersonalAccountConstants.ACCOUNT_SWITCH_COMPLETED;
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MNGR_NOTIFY_TELEMATIC_ERR_STATUS_CAR_MODEL, carModel);
            setRestoreDefaultSettingReqValues(IN_ACTIVE);
            setClearPersonalDataReqValues(IN_ACTIVE);
            if (carModel == PersonalAccountConstants.NON_WL_DEVICES_FOR_TELEMATICS) {
                if (isTelematicSignalSupported()) {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_NOTIFY_TELEMATIC_ERROR_TELE_SUPPORT_TRUE);
                    PersonalAccountCpuCommManager.getInstance().sendResetForClearRestore();
                } else {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_NOTIFY_TELEMATIC_ERROR_TELE_SUPPORT_FALSE);
                }
            } else if (carModel == PersonalAccountConstants.VehicleModel.G_CHEROKEE
                    && !mIsClearOrRestoreRequest) {
                mIsClearOrRestoreRequest = true;
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_CLEAR_PERSONAL_DATA_RESTORE_WL_BROADCAST_TO_VEHICLE_ENTRY);

                PersonalAccountIpcManager.getInstance().setStatus(IpcManagerConstants
                        .Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT, IN_ACTIVE);

                PersonalAccountIpcManager.getInstance().setStatus(IpcManagerConstants
                        .Kind.CLEAR_PERSONAL_DATA, IN_ACTIVE);

                Bundle bundleArguments = new Bundle();
                broadcastCallback(PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED,
                        bundleArguments);
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_CLEAR_PERSONAL_DATA_RESTORE_WL_BROADCAST_TO_VEHICLE_EXIT);
            } else {
                sLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_NOTIFY_TELEMATIC_ERROR_INVALID_CAR_MODEL);
            }
            int broadcastCount = mVehicleCallbacks.beginBroadcast();
            for (int index = PersonalAccountServiceConstants.STARTING_INDEX_ZERO;
                 index < broadcastCount; index++) {
                switch (requestType) {
                    case PersonalAccountServiceConstants.RESTORE_DEFAULT_SETTING:
                        sLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_MANAGER_NOTIFY_TELEMATIC_ERROR_RESTORE_ACCOUNT);
                        broadCastRestoreSettingsToDefault(PersonalAccountListenerConstants
                                .RESTORE_ACCOUNT_TO_DEFAULT_STATUS_FAILURE, index);
                        break;
                    case PersonalAccountServiceConstants.CLEAR_PERSONAL_DATA:
                        sLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_MANAGER_NOTIFY_TELEMATIC_ERROR_CLEAR_PERSONAL_DATA);
                        broadCastClearDataFromVehicle(PersonalAccountServiceConstants
                                .INVALID_VALUE, index);
                        break;
                    default: //No action
                }
            }
        } catch (IllegalStateException illegalStateException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_NOTIFY_TELEMATIC_ERROR_ILLEGAL_EXCEPTION);
        } finally {
            mVehicleCallbacks.finishBroadcast();
        }
    }

    /**
     * @brief processing memory seat recall response.
     * @param recalledMemorySeat : memory seat number of recalled profile
     */
    private void memorySeatRecallResponseProcess(int recalledMemorySeat, String action) {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_MEMORY_SEAT_RECALL_RESPONSE_PROCESS_ENTRY);
        PersonalAccountData recalledPersonalAccountData = mPersonalAccountDatabaseInstance
                .getAccountDataByMemorySeat(recalledMemorySeat);
        processSendBroadCastForMemorySetRecall(recalledPersonalAccountData, recalledMemorySeat,
                action);

    }

    /**
     * @brief processing memory seat recall send broadcast.
     * @param personalAccountData : personalAccountData
     * @param memorySeatNumber : memorySeatNumber to hmi
     * @param action :intent action
     */
    private void processSendBroadCastForMemorySetRecall(PersonalAccountData personalAccountData,
                                                        int memorySeatNumber,
                                                        String action) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_PROCESS_SEND_BROAD_CAST_FOR_MEMORY_SET_RECALL_ENTRY);
        Intent intent = new Intent();
        intent.setAction(action);
        intent.putExtra(PersonalAccountServiceConstants.PERSONAL_ACCOUNT_DATA_KEY,
                personalAccountData);
        intent.putExtra(PersonalAccountServiceConstants.KEY_SELECTED_MEMORY_SEAT,
                memorySeatNumber);
        intent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
        sendBroadcastIntent(mContext, intent);
    }

    /**
     * @brief Method to change memory seat assigned to a account.
     * @param accountId : id of account.
     * @param memorySeatNumber : Memory seat number from edit screen.
     */
    public void changeAccountMemorySeat(int accountId, int memorySeatNumber) {
        mInitiatedMemoryRecallingScreen = EDIT_PROFILE_SCREEN;
        mInitiatedMemoryRecallAccountId = accountId;
        mInitiatedMemoryRecallMemorySeatNumber = memorySeatNumber;
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_CHANGE_ACCONT_MEMSEAT_ACTIVATION_REQ_TOVCPU,
                accountId);
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MNGR_CHNG_ACC_INITIATD_MEM_RECLL_MEM_SEAT_NMBR, mInitiatedMemoryRecallMemorySeatNumber);
        sendMemorySeatActivationRequestToVcpu(accountId, memorySeatNumber, CHANGE_ACCOUNT_MEMORY_SEAT);
    }

    /**
     * @brief Method to check from which screen Initiated memory recall fired.
     */
    private void checkInitiatedMemoryRecallScreen() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MNGR_CHEK_INITED_MEM_RECALL_SCREEN, mInitiatedMemoryRecallingScreen);
        if (mInitiatedMemoryRecallingScreen == EDIT_PROFILE_SCREEN) {
            int status = memorySeatUpdateProcess(mInitiatedMemoryRecallAccountId,
                    mInitiatedMemoryRecallMemorySeatNumber);
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_CHECK_INITIATED_MEMORY_RECALL_SCREEN_STATUS, status);
            if (status == OperationStatus.SUCCESS) {
                notifyProfilePropertyChange(PersonalAccountConstants.Property.INITIATED_MEMORY_RECALL_UI_CHANGE,
                        PersonalAccountServiceConstants.INVALID_VALUE, mInitiatedMemoryRecallAccountId);
            }
        }
    }




    /**
     * @brief Method to convert to intArray
     * @param input : converting
     * @return int[] : intArray
     */
    public static int[] convertToIntArray(byte[] input) {
        int[] ret = new int[input.length];
        for (int i = 0; i < input.length; i++) {
            ret[i] = input[i] & 0xff; // Range 0 to 255, not -128 to 127
        }
        return ret;
    }

    /**
     * @brief Method to get PersonalAccountDataValues
     * @return int : Array of PersonalAccountDataValues
     */
    public int[] getPersonalAccountDataValues() {
        int[] getPersonalAccountDataValues = new int[]{
                getProfileNumberValues(getActiveAccount()),
                getProfileSaveRecall(),
                getClearPersonalDataReqValues(),
                getRestoreDefaultSettingReqValues()};
        return getPersonalAccountDataValues;
    }

    /**
     * @brief Method to get active profile number
     * @return int : id of current active profile number
     */
    public int getProfileNumberValues(PersonalAccountData personalAccountData) {
        int profileNum = 0;
        if (personalAccountData != null) {
            switch (personalAccountData.getId()) {
                case 1:
                    if (personalAccountData.getAccountStatus() == DEFAULT_ACCOUNT) {
                        profileNum = 6;
                    } else {
                        profileNum = 1;
                    }
                    break;
                case 2:
                case 3:
                case 4:
                case 5:
                    profileNum = personalAccountData.getId();
                    break;
                default:
                    profileNum = VALET_MODE_ID;
                    break;
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_GET_PROFILE_NMBR_VALUES_ACC_DATA_NULL);
        }
        return profileNum;
    }

    /**
     * @brief Method to get ProfileSaveRecall
     * @return int : flag of ProfileSaveRecall
     */
    public int getProfileSaveRecall() {
        mProfileSaveRecallValue = mSharedPreferences.getInt(PROFILE_SAVE_RECALL, 0);
        return mProfileSaveRecallValue;
    }

    /**
     * @brief Method to get ClearPersonalDataReqValues
     * @return int : flag of ClearPersonalDataReq 1(active) / 0(inactive)
     */
    public int getClearPersonalDataReqValues() {
        mClearPersonalDataReqFlag = mSharedPreferences.getInt(CLEAR_PERSONAL_DATA_REQ, 0);
        return mClearPersonalDataReqFlag;
    }

    /**
     * @brief Method to get RestoreDefaultSettingReqValues
     * @return int : flag of RestoreDefaultSettingReq 1(active) / 0(inactive)
     */
    public int getRestoreDefaultSettingReqValues() {
        mRestoreDefaultSettingReq = mSharedPreferences.getInt(RESTORE_DEFAULT_SETTING_REQ, 0);
        return mRestoreDefaultSettingReq;
    }

    /**
     * @brief Method to set flag to ClearPersonalDataReqValues
     */
    public void setClearPersonalDataReqValues(int flag) {
        mClearPersonalDataReqFlag = flag;
        mSharedPreferences = mContext.getSharedPreferences(ACCOUNT_PREFERENCE, PRIVATE_MODE);
        if (mSharedPreferences != null) {
            SharedPreferences.Editor editor = mSharedPreferences.edit();
            if (editor != null) {
                editor.putInt(CLEAR_PERSONAL_DATA_REQ, mClearPersonalDataReqFlag);
                editor.apply();
            }
        }
    }

    /**
     * @brief Method to set flag to RestoreDefaultSettingReqValues
     */
    public void setRestoreDefaultSettingReqValues(int flag) {
        mRestoreDefaultSettingReq = flag;
        mSharedPreferences = mContext.getSharedPreferences(ACCOUNT_PREFERENCE, PRIVATE_MODE);
        if (mSharedPreferences != null) {
            SharedPreferences.Editor editor = mSharedPreferences.edit();
            if (editor != null) {
                editor.putInt(RESTORE_DEFAULT_SETTING_REQ, mRestoreDefaultSettingReq);
                editor.apply();
            }
        }
    }

    /**
     * @brief Method to set flag to ProfileSaveRecall
     */
    public void setProfileSaveRecall(int flag) {
        mProfileSaveRecallValue = flag;
        mSharedPreferences = mContext.getSharedPreferences(ACCOUNT_PREFERENCE, PRIVATE_MODE);
        if (mSharedPreferences != null) {
            SharedPreferences.Editor editor = mSharedPreferences.edit();
            if (editor != null) {
                editor.putInt(PROFILE_SAVE_RECALL, mProfileSaveRecallValue);
                editor.apply();
            }
        }
    }

    /**
     * @brief Method to get active account id
     * @return int : id of current active account id
     */
    public int getActiveAccountId() {
        int accountId = PersonalAccountServiceConstants.INVALID_ACCOUNT_ID;
        if (mActiveAccountHistory != null && !mActiveAccountHistory.isEmpty()) {
            accountId = mActiveAccountHistory.peek();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ACTIVE_ACCOUNT_HISTORY_NULL);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ACTIVE_ACCOUNT_ID, accountId);
        return accountId;
    }

    /**
     * Method to set status bar avatar icon
     *
     * @param resId Avatar resource id
     */
    private void setStatusBarAvatar(String resId) {
        if (mContext != null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_SET_STATUS_BAR_AVATAR, resId);
            Drawable drawable = PersonalAccountServiceConstants.getDrawableResource(mContext, resId);
            Bitmap avatarBitmap = getAvatarBitmap(drawable);
            StatusBarSupport.init(mContext);
            StatusBarSupport.getInstance(statusBarSupport -> {
                if (statusBarSupport != null) {
                    statusBarSupport.setShortcutIcon(StatusBarSupport
                            .STATUS_BAR_SHORTCUT_PROFILE, avatarBitmap, avatarBitmap, true);
                } else {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_STATUS_BAR_SUPPORT_NULL);
                }
            });
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_SET_STATUSBAR_AVATAR_CONTEXT_NULL);
        }
    }

    @Override
    public void onChanged(boolean b) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_STATUS_BAR_ONCHANGED, b);
        if (mHmiShowWelcomePopup && b) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_STATUS_BAR_ONCHANGED_SHOWPOPUP, mHmiShowWelcomePopup);
            mHmiShowWelcomePopup = false;
            showWelcomePopup();
        }
    }

    /**
     * Callback fired when the timer started it's execution to send command.
     */
    @Override
    public void startTimers(int currentAccountMemorySeatPosition) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_START_TIMERS_CURR_MEM_SEAT);
        PersonalAccountCpuCommManager.getInstance()
                .sendMemorySeatActivationRequest(currentAccountMemorySeatPosition);
    }


    @Override
    public void startTimersForClearPersonalData(int profileNumber) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_TIMER_HANDLER_CLEAR_PROFILE_NUMBER, profileNumber);
        PersonalAccountCpuCommManager.getInstance()
                .sendPersonalAccountProfileManagementReq(RADIO_DELETE_REQUEST, profileNumber);
    }

    @Override
    public void notifyClearPersonalData(int carModel, int requestType) {
        if (requestType == PersonalAccountListenerConstants.RequestType.REQUEST_TYPE_HMI) {
            final Messenger hmiRtnCallBack = new Messenger(new Handler(Looper.getMainLooper()) {
                @Override
                public void handleMessage(Message message) {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_RESTORE_RTN_RESPONSE, message.what + ":" + message.arg1);
                }
            });
            Intent intent = new Intent();
            intent.setAction(PersonalAccountServiceConstants.HMI_RTN_ACTION);
            Bundle extras = new Bundle();
            extras.putInt(PersonalAccountServiceConstants.HMI_RTN_REQUEST_CODE_KEY, carModel);
            extras.putParcelable(PersonalAccountServiceConstants.HMI_RTN_CALLBACK_CODE_KEY, hmiRtnCallBack);
            intent.putExtras(extras);
            mContext.sendBroadcast(intent);
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_RESTORE_APP_RTN_SEND);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_NOTIFY_CLEAR_PERSONAL_DATA_REQ_TYPE_NOT_FRM_HMI);
        }
        clearPersonalDataFromVehicle(carModel);
    }

    /**
     * @brief Perform the clear personal data operation, after RTN callback.
     * @param carModel : car model
     */
    private void clearPersonalDataFromVehicle(int carModel) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CLR_PERSONAL_DATA_FRM_VEHICLE_CARMODEL, carModel);
        notifyClearPersonalDataResponse();
        if (PersonalAccountVehicleConfigManager.getInstance().isPNetArchitecture()) {
            if (isTelematicSignalSupported()) {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_NOTIFY_CLR_DATA_NON_WL_TELE_SUPPORT_TRUE);
                PersonalAccountCpuCommManager.getInstance().sendResetForClearRestore();
            }
        } else {
            if (isCanNode35Present()) {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_NOTIFY_CLR_DATA_WL);
                PersonalAccountIpcManager.getInstance().setStatus(IpcManagerConstants
                        .Kind.CLEAR_PERSONAL_DATA, IN_ACTIVE);
            }
        }
    }

    /**
     * Callback fired when the notifyDriverRecallResponse is succeed.
     * Reset the value of mCurrentProfileMemorySeatPosition.
     */
    @Override
    public void resetMemorySeatValue() {
        mCurrentProfileMemorySeatPosition = DATA_VALUE_ZERO;
    }

    /**
     * Method to sendBroadcast to finish HMI
     */
    public void sendBroadcastFinishHmi() {
        Intent intent = new Intent();
        intent.setAction(PersonalAccountServiceConstants.ACTION_FINISH_HMI);
        intent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
        sendBroadcastIntent(mContext, intent);
    }

    /**
     * Method to remove duplicate elements
     *
     * @param originalArray instance of original array
     * @return instance of filtered array
     */
    private int[] removeDuplicateElements(int[] originalArray) {
        final Set<Integer> set = new HashSet<>();
        final int[] tmp = new int[originalArray.length];
        int index = STARTING_INDEX_ZERO;
        for (final int i : originalArray) {
            if (set.add(i)) {
                tmp[index++] = i;
            }
        }
        int[] filteredArray = Arrays.copyOfRange(tmp, STARTING_INDEX_ZERO, index);
        for (int j = STARTING_INDEX_ZERO; j < filteredArray.length; j++) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MAN_REMOVE_DUPLICATE_ELEMENTS_FILTERED_ARRAY, filteredArray[j]);
        }
        return filteredArray;
    }

    /**
     * @brief this function used to handle memory seat default profile
     *        arrangement in wl device after clear personal data.
     */
    private void defaultMemorySeatArrangementsForClearPersonalData() {
        mDriverOneSelectedStatus = SELECTED_FALSE;
        mDriverTwoSelectedStatus = SELECTED_FALSE;
        PersonalAccountData currentActiveAccount = getActiveAccount();
        if (currentActiveAccount.getMemorySeat() == 2) {
            mDriverTwoSelectedStatus = SELECTED_TRUE;
            mDriverOneSelectedStatus = SELECTED_FALSE;
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MAN_SEAT_ARRANGEMENTS_IN_WL_CURRENT_SEAT, DATA_VALUE_TWO);
        } else {
            mDriverOneSelectedStatus = SELECTED_TRUE;
            mDriverTwoSelectedStatus = SELECTED_FALSE;
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MAN_SEAT_ARRANGEMENTS_IN_WL_CURRENT_SEAT, DATA_VALUE_ONE);
        }
        String selectedStatus = "Driver1:" + mDriverOneSelectedStatus + " Driver2:"
                + mDriverTwoSelectedStatus;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MAN_SEAT_ARRANGEMENTS_IN_WL_ONE_STATUS, selectedStatus);
    }

    /**
     * @brief this function used to handle memory seat default profile
     *        arrangement in wl device after clear personal data.
     */
    private void defaultProfileAndMemorySeatArrangementsInWl() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MAN_SEAT_ARRANGEMENTS_IN_WL_ENTRY);
        mDriverOneSelectedStatus = SELECTED_FALSE;
        mDriverTwoSelectedStatus = SELECTED_FALSE;
        PersonalAccountData currentActiveAccount = getActiveAccount();

        List<PersonalAccountData> personalAccountDataList = mPersonalAccountDatabaseInstance
                .getAllAccountsByAccountStatus(DEFAULT_ACCOUNT);
        for (PersonalAccountData personalAccountData : personalAccountDataList) {
            if (personalAccountData.getName().equalsIgnoreCase(DEFAULT_SECOND_ACCOUNT_NAME)) {
                if (personalAccountData.getId() == currentActiveAccount.getId()) {
                    mDriverTwoSelectedStatus = SELECTED_TRUE;
                    mDriverOneSelectedStatus = SELECTED_FALSE;
                    String selectedStatus = "Driver1:" + mDriverOneSelectedStatus + " Driver2:"
                            + mDriverTwoSelectedStatus;
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MAN_SEAT_ARRANGEMENTS_IN_WL_INSIDE_TWO_ONE_STATUS, selectedStatus);
                }
            } else {
                if (personalAccountData.getId() == currentActiveAccount.getId()) {
                    mDriverOneSelectedStatus = SELECTED_TRUE;
                    mDriverTwoSelectedStatus = SELECTED_FALSE;
                    String selectedStatus = "Driver1:" + mDriverOneSelectedStatus + " Driver2:"
                            + mDriverTwoSelectedStatus;
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MAN_SEAT_ARRANGEMENTS_IN_WL_INSIDE_ONE_ONE_STATUS, selectedStatus);
                }

            }
        }

        if (currentActiveAccount.getMemorySeat() == 2) {
            mDriverTwoSelectedStatus = SELECTED_TRUE;
            mDriverOneSelectedStatus = SELECTED_FALSE;
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MAN_SEAT_ARRANGEMENTS_IN_WL_CURRENT_SEAT, DATA_VALUE_TWO);
        } else if (currentActiveAccount.getMemorySeat() == 1) {
            mDriverOneSelectedStatus = SELECTED_TRUE;
            mDriverTwoSelectedStatus = SELECTED_FALSE;
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MAN_SEAT_ARRANGEMENTS_IN_WL_CURRENT_SEAT, DATA_VALUE_ONE);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MAN_DEFAULT_PROFILE_AND_MEM_SEAT_ARRANGMNT_WL_NOT_AVAILABLE);
        }


        if (mDriverOneSelectedStatus == 0 && mDriverTwoSelectedStatus == 0) {
            mDriverOneSelectedStatus = SELECTED_TRUE;
            mDriverTwoSelectedStatus = SELECTED_FALSE;
        }
        String status = "Driver1:" + mDriverOneSelectedStatus + " Driver2:"
                + mDriverTwoSelectedStatus;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MAN_SEAT_ARRANGEMENTS_IN_WL_ONE_STATUS, status);
    }

    /**
     * @brief : Method to get the profile create preference status
     * @return : value of profile create preference status
     */
    public int getProfilePreferenceStatus() {
        return mProfilePreference;
    }

    /**
     * @brief Method to init avatar table
     */
    public void initAvatarTable() {
        List<PersonalAvatarData> avatarDataList = readAvatarDataFromxml();
        if ((avatarDataList != null) && !avatarDataList.isEmpty()) {
            mPersonalAccountDatabaseInstance.writeAvatarDataToTable(avatarDataList, mContext);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_INIT_AVATAR_TABLE_AVATAR_DATA_EMPTY);
        }
    }

    /**
     * @brief Method to read avatar datas from xml
     */
    private List<PersonalAvatarData> readAvatarDataFromxml() {
        List<PersonalAvatarData> avatarDataList = null;
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            try {
                factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
                factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            } catch (ParserConfigurationException e) {
                //Always gets here
                sLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_READ_AVATAR_FROM_XML_PARSER_CONFIGURATION_EXCEPTION);
            }
            DocumentBuilder builder = factory.newDocumentBuilder();
            InputStream rawFileStream = PersonalAccountServiceConstants.getRawResource(mContext, AVATAR_RAW_FILE);
            InputSource inputSource = new InputSource(rawFileStream);
            Document doc = builder.parse(inputSource);
            doc.getDocumentElement().normalize();
            NodeList nList = doc.getElementsByTagName(PersonalAccountServiceConstants.TAG_CATEGORIES);
            int size = nList.getLength();
            avatarDataList = new ArrayList<>();
            for (int index = PersonalAccountServiceConstants.STARTING_INDEX_ZERO; index < size; index++) {
                Element categoryNode = (Element) nList.item(index);
                NodeList categoryList = categoryNode.getElementsByTagName(PersonalAccountServiceConstants.TAG_CATEGORY);
                int catListsize = categoryList.getLength();
                avatarDataList.addAll(getDataFromCategoryNode(categoryList, catListsize));
            }
        } catch (ParserConfigurationException parserConfigurationException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_READ_AVATAR_FROM_XML_PARSER_CONFIGURATION_EXCEPTION);
        } catch (SAXException saxException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_READ_AVATAR_FROM_XML_SAX_EXCEPTION);
        } catch (IOException ioeException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_READ_AVATAR_FROM_XML_IO_EXCEPTION);
        }
        return avatarDataList;
    }


    /**
     * @brief Method to get shape of avatar from xml
     */
    public boolean getAvatarShapeFromXMl() {
        String propertyValue = "";
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            try {
                factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
                factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            } catch (ParserConfigurationException e) {
                //Always gets here
                sLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_GET_AVATAR_SHAPE_FROM_XML_SET_FEATURE_ERROR);
            }
            DocumentBuilder builder = factory.newDocumentBuilder();
            InputStream rawFileStream = PersonalAccountServiceConstants.getRawResource(mContext, AVATAR_RAW_FILE);
            InputSource inputSource = new InputSource(rawFileStream);
            Document doc = builder.parse(inputSource);
            doc.getDocumentElement().normalize();
            NodeList propertyList = doc.getElementsByTagName(PersonalAccountServiceConstants.TAG_PROPERTIES);
            if (propertyList.getLength() > PersonalAccountServiceConstants.STARTING_INDEX_ZERO) {
                Element propertiesNode = (Element) propertyList
                        .item(PersonalAccountServiceConstants.STARTING_INDEX_ZERO);
                NodeList property = propertiesNode.getElementsByTagName(PersonalAccountServiceConstants.TAG_PROPERTY);
                Element propertyNode = (Element) property.item(PersonalAccountServiceConstants.STARTING_INDEX_ZERO);
                propertyValue = propertyNode.getAttribute(TAG_VALUE);
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_GET_AVATAR_SHAPE_FROM_XML_SET_EMPTY_CHILD_NODES);
            }
        } catch (ParserConfigurationException parserConfigurationException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_GET_AVATAR_SHAPE_FROM_XML_PARSER_CONFIGURATION_EXCEPTION);
        } catch (SAXException saxException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_GET_AVATAR_SHAPE_FROM_XML_SAX_EXCEPTION);
        } catch (IOException ioeException) {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_GET_AVATAR_SHAPE_FROM_XML_IO_EXCEPTION);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_GET_AVATAR_SHAPE, propertyValue);
        return propertyValue.equals(PersonalAccountServiceConstants.TAG_SQUARE);
    }


    /**
     * @brief Method to get data from category nodes
     */
    public List<PersonalAvatarData> getDataFromCategoryNode(NodeList categoryList, int catListsize) {
        String categoryNodeType;
        String categoryNodeName;
        List<PersonalAvatarData> mAvatarDataList = new ArrayList<>();
        for (int catIndex = PersonalAccountServiceConstants.STARTING_INDEX_ZERO;
             catIndex < catListsize; catIndex++) {
            Element resourceNameNode = (Element) categoryList.item(catIndex);
            NodeList resourcenameList = resourceNameNode
                    .getElementsByTagName(PersonalAccountServiceConstants.TAG_RESOURCE);
            int msize = resourcenameList.getLength();
            categoryNodeType = resourceNameNode.getAttribute(TAG_TYPE);
            categoryNodeName = resourceNameNode.getAttribute(TAG_NAME);
            if (categoryNodeType.equals(TAG_ICON)) {
                if (!categoryNodeName.equals(TAG_VALET_ICON_TEXT)) {
                    for (int resourceIndex = PersonalAccountServiceConstants.STARTING_INDEX_ZERO;
                         resourceIndex < msize; resourceIndex++) {
                        Element resElememnt = (Element) resourcenameList.item(resourceIndex);
                        PersonalAvatarData personalAvatarData = new PersonalAvatarData();
                        String resourceName = resElememnt.getAttribute(TAG_NAME);
                        personalAvatarData.setAvatarId(DATA_VALUE_ONE);
                        personalAvatarData.setAvatarType(DATA_VALUE_ONE);
                        personalAvatarData.setFirstResourceId(resourceName);
                        personalAvatarData.setSecondResourceId(EMPTY_STRING);
                        personalAvatarData.setCategoryName(categoryNodeName);
                        personalAvatarData.setCategoryType(categoryNodeType);
                        mAvatarDataList.add(personalAvatarData);
                        sLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_MANAGER_GET_DATA_FROM_CATEGORY_NODE_RESOURCE_NAME, resourceName);
                    }
                }
            } else if (categoryNodeType.equals(TAG_TEXT)) {
                for (int resourceIndex = PersonalAccountServiceConstants.STARTING_INDEX_ZERO;
                     resourceIndex < msize; resourceIndex++) {
                    Element resElememnt = (Element) resourcenameList.item(resourceIndex);
                    PersonalAvatarData personalAvatarData = new PersonalAvatarData();
                    String resourcBackground = resElememnt.getAttribute(TAG_BACKGROUND);
                    String resourceForeground = resElememnt.getAttribute(TAG_FOREGROUND);
                    personalAvatarData.setAvatarId(DATA_VALUE_ONE);
                    personalAvatarData.setAvatarType(DATA_VALUE_TWO);
                    personalAvatarData.setFirstResourceId(resourceForeground);
                    personalAvatarData.setSecondResourceId(resourcBackground);
                    personalAvatarData.setCategoryName(categoryNodeName);
                    personalAvatarData.setCategoryType(categoryNodeType);
                    mAvatarDataList.add(personalAvatarData);
                    String info = " avatar resourceBackground:" + resourcBackground
                            + ";resourceForeground:" + resourceForeground;
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_GET_DATA_FROM_CATEGORY_NODE_RESOURCE_FOREGROUND, info);
                }
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_GET_DATA_FROM_CATEGORY_NODE_AVATAR_WRONG_CATEGORY_TYPE, categoryNodeType);
            }
        }
        return mAvatarDataList;
    }

    /**
     * @brief initializing the db
     * @param context instance of context
     */
    private void initializeDatabase(Context context) {
        mPersonalAccountDatabaseInstance = PersonalAccountDatabase.getDatabaseInstance(context);
        mSqLiteDatabase = mPersonalAccountDatabaseInstance.getSqLiteDatabase();
    }

    /**
     * @brief Method init avatar data to table
     * @param context : instance of Context
     */
    private void initAvatars(Context context) {
        if (!mSqLiteDatabase.isOpen()) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_INITAVATARS_DATABASE_NOT_OPENED);
            initializeDatabase(context);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_INITAVATARS_DATABASE_OPENED);
        }
        try {

            if (mPersonalAccountDatabaseInstance.deleteAvatarTable()) {
                initAvatarTable();
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_DELETE_AVATAR_TABLE_FAILED);
            }

        } catch (IllegalStateException exception) {
            sLogUtility.error(PersonalAccountLogUtilityConstants.PA_MANAGER_INITAVATARS_EXCEPTION,
                    exception.getMessage());
        }
    }

    /**
     * @brief Method to check whether to send Telematic signal or not when can35 is absent.
     * @return boolean : whether to check telematic signal.
     */
    private boolean isTelematicSignalSupported() {
        //Gets the feature presence TBM_PRESENCE from FSS.
        if (!mIsTelematicFeatureAvailable) {
            //Gets the feature presence TBM_PRESENCE from FSS.
            mIsTelematicFeatureAvailable = PersonalAccountFssManager
                    .getInstance().isFeatureAvailable(TBM_PRESENCE_FEATURE_ID);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_SHOULD_CHECK_TELEMATIC, mIsTelematicFeatureAvailable);
        return mIsTelematicFeatureAvailable;
    }

    /**
     * @brief Method to set download sync type to module info map
     * @param type type
     * @return boolean status
     */
    public boolean setDownloadSyncType(int type) {
        return setValueToModuleInfo(MODULE_SECOND_PARTY_APP, CLOUD_DOWNLOAD_SYNC_TYPE_KEY,
                String.valueOf(type), FROM_CLOUD);
    }

    /**
     * @brief Method to set value to module info map
     * @param moduleId module id
     * @param key key
     * @param value value to store
     * @return boolean status
     */
    private boolean setValueToModuleInfo(int moduleId, String key, String value, String fromWhich) {
        boolean status = false;
        try {
            PersonalAccountModuleInfo personalAccountModuleInfo =
                    generatePersonalAccountModuleInfo(moduleId, key,
                            value);
            PersonalAccountProviderManager.getInstance()
                    .setModuleInfo(personalAccountModuleInfo, fromWhich, OPERATION_FALSE);
            processNotifySyncTypeChange(key);
            status = true;
        } catch (NullPointerException e) {
            sLogUtility.error(PersonalAccountLogUtilityConstants.PA_MANAGER_SET_VALUE_TO_MODULE_INFO,
                    e.getMessage());
            processSyncTypeErrorStatus(key);
        }
        return status;
    }

    /**
     * @brief generate PersonalAccountModuleInfo
     * @param moduleId id of a module
     * @param key module key
     * @param value module value
     * @return PersonalAccountModuleInfo object of PersonalAccountModuleInfo
     */
    private PersonalAccountModuleInfo generatePersonalAccountModuleInfo(int moduleId,
                                                                        String key, String value) {
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setAccountId(getActiveAccountId());
        personalAccountModuleInfo.setModuleId(moduleId);
        personalAccountModuleInfo.setSettingKey(key);
        personalAccountModuleInfo.setSettingValue(value);
        return personalAccountModuleInfo;
    }

    /**
     * @brief Method set upload sync to module info map
     * @param type type
     * @return boolean status
     */
    public boolean setUploadSyncType(int type) {
        return setValueToModuleInfo(MODULE_SECOND_PARTY_APP, CLOUD_UPLOAD_SYNC_TYPE_KEY,
                String.valueOf(type), FROM_CLOUD);
    }

    /**
     * @brief Method get active accound FCA profile
     * @return Fcaprofile
     */
    public FCAProfile getCurrentFcaProfile() {
        return getAccountFcaProfiles(getActiveAccountId());
    }

    /**
     * @brief Method to get Fca profile of an accound
     * @param accountId accound id
     * @return fca profile
     */
    public FCAProfile getAccountFcaProfiles(int accountId) {
        FCAProfile fcaProfiles = new FCAProfile();
        PersonalAccountData accountData = getAccountData(accountId);
        if (accountData != null) {
            if (!PersonalAccountServiceConstants.getProfileLockedStatus()) {
                fcaProfiles.setProfileId(String.valueOf(accountData.getId()));
                fcaProfiles.setUserName(getDefaultAccountName(accountData.getName()));
                if (accountData.getAvatarData() != null
                        && accountData.getAvatarData().getFirstResourceId() != null) {
                    fcaProfiles.setAvatarUri(getUriDetails(accountData.getAvatarData().getFirstResourceId()));
                } else {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_GET_ACCOUNT_FCA_PROFILE_AVATAR_DATA_OR_RESOURCEID_NULL);
                }
            } else {
                fcaProfiles = null;
                processNotifyErrorStatusToCloud(SET_PROFILE_LOCKED);
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_GET_ACCOUNT_FCA_PROFILE);
        }
        return fcaProfiles;
    }

    /**
     * @brief Method to get all accoounts Fca profile
     * @return fca profile
     */
    public List<FCAProfile> getFcaProfileList() {
        List<FCAProfile> fcaProfilesList = new ArrayList<>();
        if (!PersonalAccountServiceConstants.getProfileLockedStatus()) {

            List<Integer> accountIdList = getAllAccountIdsFromDb();
            for (Integer accountId : accountIdList) {
                fcaProfilesList.add(getAccountFcaProfiles(accountId));
            }
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_GET_FCA_PROFILE_LIST, fcaProfilesList.size());
        } else {
            fcaProfilesList = null;
            processNotifyErrorStatusToCloud(SET_PROFILE_LOCKED);
        }
        return fcaProfilesList;
    }

    /**
     * @breif Method to get all acoount id from db
     * @return
     */
    private List<Integer> getAllAccountIdsFromDb() {
        return mPersonalAccountDatabaseInstance.getAllAccountsId();
    }

    /**
     * @brief converting Second party app data to json string
     * @return cloudData in json string
     */
    private String convertSecondPartyAppDataToJsonString() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CONVERT_SECOND_PARTY_APP_TO_JSON_STRING_ENTRY);
        JSONObject jsonObject;
        String jsonVal;
        if (!PersonalAccountServiceConstants.getProfileLockedStatus()) {
            ArrayMap<String, PersonalAccountModuleInfo> cloudMap = PersonalAccountProviderManager
                    .getInstance().getCloudAccountDataInfoMap();
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_CONVERT_SECOND_PARTY_APP_TO_JSON_STRING, "cloudmap size: " + cloudMap.size());
            jsonObject = addProfileDataToSecondPartyApp();
            for (Map.Entry<String, PersonalAccountModuleInfo> entry : cloudMap.entrySet()) {
                PersonalAccountModuleInfo moduleInfo = entry.getValue();
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_CONVERT_SECOND_PARTY_APP_TO_JSON_STRING, "moduleInfo: " + moduleInfo);
                if (moduleInfo != null) {
                    try {
                        try {
                            if (moduleInfo.getModuleId() == MODULE_VEHICLE) {
                                jsonObject.put(moduleInfo.getSettingKey(),
                                        moduleInfo.getSettingValue());
                            } else {
                                jsonObject.put(moduleInfo.getSettingKey(),
                                        new JSONObject(moduleInfo.getSettingValue()));
                            }
                        } catch (JSONException e) {
                            jsonObject.put(moduleInfo.getSettingKey(),
                                    moduleInfo.getSettingValue());
                            sLogUtility.warn(PersonalAccountLogUtilityConstants
                                    .PA_MANAGER_CONVERT_SECOND_PARTY_APP_TO_JSON);
                        }
                        sLogUtility.info(PersonalAccountLogUtilityConstants
                                        .PA_MANAGER_CONVERT_SECOND_PARTY_APP_TO_JSON_STRING,
                                "key: " + moduleInfo.getSettingKey() + " value : " + moduleInfo.getSettingValue());
                    } catch (JSONException e) {
                        sLogUtility.warn(PersonalAccountLogUtilityConstants
                                .PA_MANAGER_CONVERT_SECOND_PARTY_APP_TO_JSON_EXCEPTION);
                    }
                }
            }
            jsonVal = jsonObject.toString();
        } else {
            jsonVal = null;
            processNotifyErrorStatusToCloud(SET_PROFILE_LOCKED);
        }
        String removedData = removeProfileNameFromLogging(jsonVal);
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CONVERT_SECOND_PARTY_APP_TO_JSON_STRING, removedData);
        return jsonVal;
    }

    /**
     * @brief add profile cloud related data to json
     * @return jsonObject
     */
    private JSONObject addProfileDataToSecondPartyApp() {

        JSONObject jsonObject = new JSONObject();
        PersonalAccountData currentProfile = getActiveAccount();
        if (currentProfile != null) {
            String profileName = getDefaultAccountName(currentProfile.getName());
            String popUpSize = String.valueOf(currentProfile.getPopUpSize());
            try {
                jsonObject.put(PersonalAccountSecondPartyAppUtility
                        .SecondPartyAppPersonalAccountCloudKeys.PROFILE_USERNAME, profileName);
                jsonObject.put(PersonalAccountSecondPartyAppUtility
                        .SecondPartyAppPersonalAccountCloudKeys.WELCOME_POPUP_SIZE, popUpSize);
            } catch (JSONException e) {
                sLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_ADD_PROFILE_DATA_TO_SECOND_PARTY_APP_JSON_EXCEPTION);
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_ADD_PROFILE_DATA_TO_SECOND_PARTY_APP_PROFILE_NULL);
        }
        String nameRemovedData = removeProfileNameFromLogging(jsonObject.toString());
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_ADD_PROFILE_DATA_TO_SECOND_PARTY_APP, nameRemovedData);
        return jsonObject;
    }


    /**
     * @brief Method to get DownloadSyncType
     * @return int sync type value
     */
    public int getDownloadSyncType() {
        return PersonalAccountProviderManager.getInstance().getModulesSettingsValue(getActiveAccountId(),
                CLOUD_DOWNLOAD_SYNC_TYPE_KEY);
    }

    /**
     * @brief Method to get UploadSyncType
     * @return int sync type value
     */
    public int getUploadSyncType() {
        return PersonalAccountProviderManager.getInstance().getModulesSettingsValue(getActiveAccountId(),
                CLOUD_UPLOAD_SYNC_TYPE_KEY);
    }

    /**
     * @brief Checks whether the vehicle model is a valid one for Initiated Memory seat.
     * @param vehicleModel : Vehicle Model
     * @return boolean: Valid or not.
     */
    public boolean isValidInitiatedMemorySeatModel(int vehicleModel) {
        boolean isValidMemorySeatModel = false;
        if (vehicleModel == PersonalAccountConstants.VehicleModel.RU
                || vehicleModel == PersonalAccountConstants.VehicleModel.DJ_D2
                || vehicleModel == PersonalAccountConstants.VehicleModel.DT
                || vehicleModel == PersonalAccountConstants.VehicleModel.G_CHEROKEE
                || vehicleModel == PersonalAccountConstants.VehicleModel.DT25) {
            isValidMemorySeatModel = true;
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_MEMORY_SEAT_VALID_INITIATED_MEMORY_SEAT_INVALID_VEHICLE_MODEL, vehicleModel);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_MEMORY_SEAT_VALID_INITIATED_MEMORY_RECALL, isValidMemorySeatModel);
        return isValidMemorySeatModel;
    }

    /**
     * @brief Checks whether the vehicle model is a valid one for Hard key memory seat set/Recall.
     * @param vehicleModel : Vehicle Model
     * @return boolean: Valid or not.
     */
    public boolean isValidHardKeyMemorySeatModel(int vehicleModel) {
        boolean isValidMemorySeatModel = false;
        if (vehicleModel == PersonalAccountConstants.VehicleModel.DT
                || vehicleModel == PersonalAccountConstants.VehicleModel.DJ_D2
                || vehicleModel == PersonalAccountConstants.VehicleModel.DS
                || vehicleModel == PersonalAccountConstants.VehicleModel.RU
                || vehicleModel == PersonalAccountConstants.VehicleModel.G_CHEROKEE
                || vehicleModel == PersonalAccountConstants.VehicleModel.DT25) {
            isValidMemorySeatModel = true;
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_MEMORY_SEAT_VALID_HARD_KEY_MEMORY_SEAT_INVALID_VEHICLE_MODEL, vehicleModel);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_MEMORY_SEAT_VALID_HARD_KEY_MODEL, isValidMemorySeatModel);
        return isValidMemorySeatModel;
    }

    /**
     * @brief Method is called to get memory seat feature availability
     * @param vehicleModel : vehicle model
     * @return boolean : Returns memory seat availability
     */
    public boolean getMemorySeatAvailability(int vehicleModel) {
        boolean isMemorySeatFeatureAvailable = false;
        if (mVehicleConfigManager != null) {
            if ((mVehicleConfigManager.getMemorySetRecallProxi()
                    != PersonalAccountConstants.DEFAULT_MEMORY_SEAT_PROXI_VALUE)
                    && isValidHardKeyMemorySeatModel(vehicleModel)) {
                isMemorySeatFeatureAvailable = true;
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_GET_MEMORY_SET_RECALL_PROXI, isMemorySeatFeatureAvailable);
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_GET_MEMORY_SEAT_AVAILABILITY, isMemorySeatFeatureAvailable);
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_GET_MEMORY_SEAT_AVAILABILITY_NULL, isMemorySeatFeatureAvailable);
        }
        return isMemorySeatFeatureAvailable;
    }

    /**
     * @brief Method to send broadcast for check package availability.
     */
    public void checkPackageAvailability() {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_CHECK_PACKAGE);
        Intent sendIntent = new Intent();
        sendIntent.setAction(PersonalAccountServiceConstants.CHECK_AVAILABILITY_ACTION);
        sendIntent.putExtra(PersonalAccountServiceConstants.EXTRA_CALLBACK, mAppManagerMessenger);
        sendIntent.putExtra(PersonalAccountServiceConstants
                .EXTRA_PACKAGE_NAME, PersonalAccountServiceConstants.CONNECTED_PROFILE_PACKAGE_NAME);
        mContext.sendBroadcast(sendIntent);
    }

    /**
     * @brief Method to update cloud availability status.
     * @param status : whether to check cloud availability.
     */
    public void updateCloudAvailability(boolean status) {
        if (mCloudAvailability != status) {
            mCloudAvailability = status;
            updateHmi();
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_UPDATE_CLOUD_AVAILABLE_STATUS, status);
    }

    /**
     * @brief method to get the cloud feature availability status
     * @return boolean : whether to check cloud feature availability status.
     */
    private synchronized boolean getCloudFeatureAvailability() {
        boolean isCloudFeatureAvailable = false;
        boolean isValidCloudModel = isValidConnectedProfileModel();
        boolean isTelematicSupported = isTelematicSignalSupported();

        if (mCloudAvailability && isTelematicSupported
                && isValidCloudModel) {
            isCloudFeatureAvailable = true;
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_CHECK_CLOUD_FEATURE_AVAILABILITY_NULL, mCloudAvailability);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_CHECK_CLOUD_FEATURE, isCloudFeatureAvailable);
        return isCloudFeatureAvailable;
    }

    /**
     * @brief Method to check hmi is connected to service
     * @param connection : connection status
     */
    public void setHmiIsConnected(boolean connection) {
        mIsHmiConnected = connection;
    }

    /**
     * @brief Method used to register connected data callback.
     * @param callback : Instance of IPersonalAccountConnectedProfileListener.
     */
    public void registerCallBackForCloudData(IPersonalAccountConnectedProfileListener callback) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CONNECTED_PROFILE_CALLBACK_REGISTER, "entry");
        if (callback != null) {
            mConnectedProfileCallbacks.register(callback);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_CONNECTED_PROFILE_CALLBACK_REGISTER, "callback null");
        }
    }

    /**
     * @brief Method used to unregister connected profile  callback.
     * @param callback : Instance of IPersonalAccountConnectedProfileListener.
     */
    public void unregisterCallbackForCloudData(IPersonalAccountConnectedProfileListener callback) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CONNECTED_PROFILE_CALLBACK_UNREGISTER, "entry");
        if (callback != null) {
            mConnectedProfileCallbacks.unregister(callback);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_CONNECTED_PROFILE_CALLBACK_UNREGISTER, "callback null");
        }
    }

    /**
     * @brief Method used to notify pa status of set all profile data.
     * @param moduleId : module id
     * @param status : status of operation
     */
    public synchronized void notifyProfilePropertyChangeStatus(int moduleId, int status) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CP_NOTIFY_PROF_PROP_CHANGE_STATUS_UTIL,
                "MID : " + moduleId + " STATUS : " + status);
        if (mIsCloudTimerRunning != DATA_VALUE_TWO) {
            if (moduleId == MODULE_VEHICLE || moduleId == CONNECTED_PROFILE_MODULE_VEHICLE_SERVICE) {
                if (updateCloudStatusInMap(MODULE_VEHICLE, status)) {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_MANAGER_CP_NOTIFY_PROF_PROP_CHANGE_STATUS_UTIL, "KEY IN MAP");
                    mNotifyCloudCounter++;
                }
            } else if (moduleId == MODULE_RADIO || moduleId == CONNECTED_PROFILE_MODULE_SIRIUSXM) {
                if (updateCloudStatusInMap(MODULE_RADIO, status)) {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_CP_NOTIFY_PROF_PROP_CHANGE_STATUS_UTIL, "KEY IN MAP");
                    mNotifyCloudCounter++;
                }
            } else {
                if (updateCloudStatusInMap(moduleId, status)) {
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_CP_NOTIFY_PROF_PROP_CHANGE_STATUS_UTIL, "KEY IN MAP");
                    mNotifyCloudCounter++;
                }
            }
            String info = "COUNTER: " + mNotifyCloudCounter + " K-V CALL_COMPLETED "
                    + mIsNotifyKeyValueCallCompleted + " TOT_SUCS_COUNT: " + mCloudSuccessCount;
            sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_CP_NOTIFY_PROF_PROP_CHANGE_STATUS_UTIL, info);
            if (mIsNotifyKeyValueCallCompleted && mNotifyCloudCounter == mCloudSuccessCount) {
                processProfilePropertyChanges();
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_CP_NOTIFY_PROF_PROP_CHANGE_STATUS_UTIL,
                    "CALL BLOCKED after timeout" + mIsCloudTimerRunning);
        }
    }

    /**
    * @brief Method to trigger profile property change notification and resseting timer
    */
    private void processProfilePropertyChanges() {
        stopCloudDataTimer();
        sendChangeStatusToCloud();
        unlockProfileLockStatus();
        processNotifyProfilePropertyChanges();
        resetCountersOfChangeStatus();
        mIsCloudTimerRunning = DATA_VALUE_ZERO;
        mCloudSuccessCount = DATA_VALUE_ZERO;
        mCloudStatusMap.clear();
    }

    /**
     * @brief Method used to send status to cloud
     */
    private void sendChangeStatusToCloud() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CP_SEND_CHANGE_STS_TO_CLOUD, "ENTRY");
        for (Map.Entry<Integer, CloudStatusDataClass> entry : mCloudStatusMap.entrySet()) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_CP_SEND_CHANGE_STS_TO_CLOUD,
                    "mid" + entry.getKey() + " stat : " + entry.getValue().getChangeStatus());
            if (entry.getValue().getChangeStatus() > DATA_VALUE_ZERO) {
                processNotifyProfilePropertyChangeToCloud(entry.getKey(),
                        entry.getValue().getChangeStatus());
            }
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CP_SEND_CHANGE_STS_TO_CLOUD, "EXIT");
    }

    /**
     * @brief Method used to update the change status of modules
     * @param key module id used as key to add in map
     * @param status change status to be updated in the map
     * @return whether the key is present in the map or not
     */
    private boolean updateCloudStatusInMap(int key, int status) {
        mCloudStatusMap.computeIfPresent(key, (k, v) -> {
            if (v.getChangeStatus() < status) {
                v.setChangeStatus(status);
            }
            return v;
        });
        return mCloudStatusMap.containsKey(key);
    }

    /**
     * @brief Method to notify other modules cloud account data loaded
     */
    private void processNotifyProfilePropertyChanges() {
        checkProfileCloudDataChanged();
        int broadcastCount = mConnectedProfileCallbacks.beginBroadcast();
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CP_NOTIFY_PROF_PROP_CHANGE_CALLBACK, "BROADCAST_COUNT: " + broadcastCount);
        try {
            for (int count = DATA_VALUE_ZERO; count < broadcastCount; count++) {
                broadcastNotifyProfilePropertyChangesToOtherModule(count);
            }
        } catch (IllegalStateException illegalStateException) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_CP_NOTIFY_PROF_PROP_CHANGE_CALLBACK, illegalStateException.getMessage());
        } finally {
            if (broadcastCount > DATA_VALUE_ZERO) {
                mConnectedProfileCallbacks.finishBroadcast();
            }
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CP_NOTIFY_PROF_PROP_CHANGE_CALLBACK, "EXIT");
    }

    /**
     * @brief Method to check whether PA relate cloud data is available in map
     *        if then call updateHmi
     */
    private void checkProfileCloudDataChanged() {
        if (mCloudStatusMap.containsKey(ACCOUNT_DATA)) {
            //1 stands for no change, 2 stands for update
            if (Objects.requireNonNull(mCloudStatusMap.get(ACCOUNT_DATA)).getChangeStatus() == DATA_VALUE_TWO) {
                updateHmi();
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_CP_CONTAIN_PA_KEY, "PA_KEY");
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_CP_CONTAIN_PA_KEY, "NO_PA_KEY");
        }
    }

    /**
     * @brief Method to notify other modules cloud account data loaded
     * @param count index of callback list
     */
    private void broadcastNotifyProfilePropertyChangesToOtherModule(int count) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CP_NOTIFY_PROF_PROP_CHANGE_CALLBACK, "CLOUD_ACCOUNT_DATA_LOADED");
        try {
            mConnectedProfileCallbacks.getBroadcastItem(count)
                    .notifyProfilePropertyChanges(PersonalAccountListenerConstants
                            .OperationStatus.CLOUD_ACCOUNT_DATA_LOADED);
        } catch (RemoteException remoteException) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_CP_NOTIFY_PROF_PROP_CHANGE_CALLBACK, remoteException.getMessage());
        }
    }

    /**
     * @brief Method to notify the cloud module the status of operation and module id
     * @param moduleId module id
     * @param status status of operation 1 no change, 2 change
     */
    private void processNotifyProfilePropertyChangeToCloud(int moduleId, int status) {
        int broadcastCount = mCloudCallbacks.beginBroadcast();
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CP_NOTIFY_PROF_PROP_CHANGE_TO_CLOUD, "COUNT : " + broadcastCount);
        try {
            for (int count = DATA_VALUE_ZERO; count < broadcastCount; count++) {
                broadcastProfilePropertyChangeToCloud(count, moduleId, status);
            }
        } catch (IllegalStateException illegalStateException) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_CP_NOTIFY_PROF_PROP_CHANGE_TO_CLOUD, illegalStateException.getMessage());
        } finally {
            if (broadcastCount > ZERO_LENGTH) {
                mCloudCallbacks.finishBroadcast();
            }
        }
    }

    /**
     * @brief Method to notify the cloud module the status of operation and module id
     * @param index index of callback list
     * @param moduleId module id
     * @param status status of operation 1 no change, 2 change
     */
    private void broadcastProfilePropertyChangeToCloud(int index, int moduleId, int status) {
        try {
            mCloudCallbacks.getBroadcastItem(index)
                    .notifyProfilePropertyChangeToCloud(moduleId, status);
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_CP_NOTIFY_PROF_PROP_CHANGE_TO_CLOUD,
                    "mid: " + moduleId + " status: " + status);
        } catch (RemoteException remoteException) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_CP_NOTIFY_PROF_PROP_CHANGE_TO_CLOUD, remoteException.getMessage());
        }
    }

    /**
     * @brief Method used to notify the cloud module the success count
     * @param count total number of success count
     */
    private void processNotifyProfilePropertyChangeNotificationCount(int count) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CP_NOTIFY_STATUS_COUNT_TO_CLOUD, "SUCCESS COUNT: " + count);
        int broadcastCount = mCloudCallbacks.beginBroadcast();
        try {
            for (int index = DATA_VALUE_ZERO; index < broadcastCount; index++) {
                broadcastNotifyProfilePropertyChangeNotificationCount(index, count);
            }
        } catch (IllegalStateException illegalStateException) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_CP_NOTIFY_STATUS_COUNT_TO_CLOUD, illegalStateException.getMessage());
        } finally {
            if (broadcastCount > ZERO_LENGTH) {
                mCloudCallbacks.finishBroadcast();
            }
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CP_NOTIFY_STATUS_COUNT_TO_CLOUD, "EXIT");
    }

    /**
     * @brief Method to notify cloud module the total count
     *         of notification received
     * @param index index of callback list
     * @param count total count of success notification
     */
    private void broadcastNotifyProfilePropertyChangeNotificationCount(int index, int count) {
        try {
            mCloudCallbacks.getBroadcastItem(index)
                    .notifyProfilePropertyChangeNotificationCount(count);
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_CP_NOTIFY_STATUS_COUNT_TO_CLOUD, "TO_CLOUD " + count);
        } catch (RemoteException remoteException) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_CP_NOTIFY_STATUS_COUNT_TO_CLOUD, remoteException.getMessage());
        }
    }

    /**
     * @brief Method set new cloud data from cloud module.
     * @param profileData new cloud data
     */
    public void setAllProfileData(String profileData) {
        String data = removeProfileNameFromLogging(profileData);
        if (!TextUtils.isEmpty(data)) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_SET_ALL_PROFILE_DATA, data);
        }
        PersonalAccountData personalAccountData = getActiveAccount();
        if (personalAccountData != null) {
            if (!PersonalAccountServiceConstants.getProfileLockedStatus()) {
                if (personalAccountData.getCpaConnect() == CONNECTED_ACCOUNT) {
                    if (isValidConnectedProfileModel()) {
                        sLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_MANAGER_SET_ALL_PROFILE_DATA, "VALID CP MODEL");
                        PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_TRUE);
                        processNotifyErrorStatusToCloud(SET_PROFILE_LOCKED);
                        resetCountsUsedForCloud();
                        resetCountersOfChangeStatus();
                        mCloudStatusMap.clear();
                        mIsNotifyKeyValueCallCompleted = false;
                        mIsCloudTimerRunning = DATA_VALUE_ZERO;
                        mCloudSuccessCount = DATA_VALUE_ZERO;
                        int changeStatus = mPersonalAccountSecondPartyAppUtility
                                .processSetAllProfileDataFromCloud(profileData);
                        sLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_MANAGER_SET_ALL_PROFILE_DATA, "changeStatus : " + changeStatus);
                        boolean status = changeStatus > 0;
                        notifyKeyValueChange(ACCOUNT_DATA, status);
                        if (status) {
                            notifyProfilePropertyChangeStatus(ACCOUNT_DATA, changeStatus);
                        }
                        startCloudDataTimer();
                        notifyProfilePropertyChangeFromCloudToOtherModule(profileData);
                    }
                }
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_SET_ALL_PROFILE_DATA, "LOCK_STATUS_TRUE");
                processNotifyErrorStatusToCloud(SET_PROFILE_LOCKED);
            }
        }
    }

    /**
     * @breief Method to remove profile name from json string
     * @param profileData data from cae team
     * @return profile name removed string
     */
    private String removeProfileNameFromLogging(String profileData) {
        String data = profileData;
        if (profileData != null && !profileData.isEmpty()) {
            try {
                JSONObject jsonObject = new JSONObject(profileData);
                jsonObject.remove(PersonalAccountSecondPartyAppUtility
                        .SecondPartyAppPersonalAccountCloudKeys.PROFILE_USERNAME);
                data = jsonObject.toString();
            } catch (JSONException jsonException) {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_MANAGER_CP_REMOVE_PF_NAME, "JSON EXCEPTION : " + jsonException.getMessage());
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_CP_REMOVE_PF_NAME, "NULL/EMPTY DATA");
        }
        return data;
    }

    /**
     * @brief Method used to notify setallprofile data to other moule
     * @param profileData : data from cloud
     */
    private void notifyProfilePropertyChangeFromCloudToOtherModule(String profileData) {
        int broadcastCount = mConnectedProfileCallbacks.beginBroadcast();
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CP_NOTIFY_ALL_DATA_TO_OTHER_MODULE, "broadcast count= " + broadcastCount);
        try {
            for (int count = ZERO_LENGTH; count < broadcastCount; count++) {
                broadcastNotifyProfilePropertyChangeFromCloudToOtherModule(count, profileData);
            }
        } catch (IllegalStateException illegalStateException) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_CP_NOTIFY_ALL_DATA_TO_OTHER_MODULE, illegalStateException.getMessage());
        } finally {
            if (broadcastCount > 0) {
                mConnectedProfileCallbacks.finishBroadcast();
            }
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CP_NOTIFY_ALL_DATA_TO_OTHER_MODULE, "EXIT");
    }

    /**
     * @brief Method notify other module
     * @param index : count
     * @param cloudData : data
     */
    private void broadcastNotifyProfilePropertyChangeFromCloudToOtherModule(int index, String cloudData) {
        try {
            mConnectedProfileCallbacks.getBroadcastItem(index)
                    .notifyProfilePropertyChangeFromCloud(cloudData);
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_CP_NOTIFY_ALL_DATA_TO_OTHER_MODULE, "broadcast " + index + " send");
        } catch (RemoteException remoteException) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_CP_NOTIFY_ALL_DATA_TO_OTHER_MODULE, remoteException.getMessage());
        }
    }

    /**
     * after processing data other module notify status to PA.
     * @param moduleId : Module id of
     * @param status  : status of operation
     */
    public synchronized void notifyKeyValueChange(int moduleId, boolean status) {
        String info = "MID : " + moduleId + " STATUS : " + status
                + " misTimer " + mIsCloudTimerRunning;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CP_NOTIFY_KEY_VALUE_CHANGE_STATUS, info);
        if (mIsCloudTimerRunning != DATA_VALUE_TWO) {
            // currently vehicle and sss consider as one and radio and siriusxm
            if (moduleId == MODULE_VEHICLE || moduleId == CONNECTED_PROFILE_MODULE_VEHICLE_SERVICE) {
                addKeyValueTrueStatusToMap(MODULE_VEHICLE, status);
                mCloudModuleCount++;
            } else if (moduleId == MODULE_RADIO || moduleId == CONNECTED_PROFILE_MODULE_SIRIUSXM) {
                addKeyValueTrueStatusToMap(MODULE_RADIO, status);
                mCloudModuleCount++;
            } else {
                addKeyValueTrueStatusToMap(moduleId, status);
                mCloudModuleCount++;
            }
            sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_CP_NOTIFY_KEY_VALUE_CHANGE_STATUS,
                    "CALLBACK_COUNT : " + mCloudModuleCount);
            checkCallbackLimitReached(mCloudModuleCount);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_MANAGER_CP_NOTIFY_KEY_VALUE_CHANGE_STATUS,
                    "CALL BLOCKED " + mIsCloudTimerRunning);
        }
    }

    /**
     * @brief Method to add true status module to the map. Map will contain only
     *      true status module id from method notifyKeyValueChange
     * @param moduleId module id
     * @param status status of cloud key present in data
     */
    private void addKeyValueTrueStatusToMap(int moduleId, boolean status) {
        if (status) {
            CloudStatusDataClass dataClass = new CloudStatusDataClass(true);
            mCloudStatusMap.put(moduleId, dataClass);
            mCloudSuccessCount++;
        }
    }

    /**
     * @brief Method used to check the count of notification received.
     * @param count of total notification
     */
    private void checkCallbackLimitReached(int count) {
        if (count < DATA_VALUE_SEVEN) {
            return;
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_CP_NOTIFY_KEY_VALUE_CHANGE_STATUS,
                "CALLBACK_SUCCESS_COUNT : " + mCloudStatusMap.size()
                        + " KEY-VALUE COMPLETE status: " + mIsNotifyKeyValueCallCompleted);
        processNotifyProfilePropertyChangeNotificationCount(mCloudStatusMap.size());
        mIsNotifyKeyValueCallCompleted = true;
        if (mCloudSuccessCount != DATA_VALUE_ZERO && mNotifyCloudCounter == mCloudSuccessCount) {
            processProfilePropertyChanges();
        }
        resetCountsUsedForCloud();
        checkIfAllKeyValueStatusFalse();
    }

    /**
     * @brief Method to run when all status are false
     */
    private void checkIfAllKeyValueStatusFalse() {
        // if all modules returns false then stop timer and send
        if (mCloudStatusMap.size() == DATA_VALUE_ZERO) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_CP_CHECK_IF_ALL_KEY_FALSE);
            stopCloudDataTimer();
            unlockProfileLockStatus();
            resetCountersOfChangeStatus();
            mIsCloudTimerRunning = DATA_VALUE_ZERO;
            mCloudSuccessCount = DATA_VALUE_ZERO;
        }
    }

    /**
     * @brief Method used to reset the counters and variables used
     *      for setallprofiledata function
     */
    private void resetCountsUsedForCloud() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CONNECTED_PROFILE_RESET_COUNTERS);
        mCloudModuleCount = DATA_VALUE_ZERO;
    }

    /**
     * @brief Method used to reset the counters and variables used
     *      for notifyProfilePropertyChangeStatus from other module
     */
    private void resetCountersOfChangeStatus() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CP_RESET_CHANGE_STATUS_COUNTERS);
        mNotifyCloudCounter = DATA_VALUE_ZERO;
    }

    /**
     * @brief Method to notify Language change from vehicle.
     */
    public void onLanguageChangedFromVehicle(int value) {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_ON_LANGUAGE_CHANGED_FROM_VEHICLE);
        setStatusBarIcon(getActiveAccountId());
    }

    /**
     * @brief Handler class for notifying AppManager service response.
     */
    class AppManagerResponseHandler extends Handler {

        public AppManagerResponseHandler() {
            super(Looper.getMainLooper());
        }
        /**
         * @brief Implement this to receive messages from app manager.
         * @param msg : instance of Message
         */

        @Override
        public void handleMessage(Message msg) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_APP_MANAGER_HANDLER_HANDLE_ENTRY, msg.arg1);
            switch (msg.arg1) {
                case PersonalAccountServiceConstants.RESULT_OK:
                    sPersonalAccountManager.updateCloudAvailability(true);
                    break;
                default:
                    sPersonalAccountManager.updateCloudAvailability(false);
                    break;
            }
        }
    }

    /**
     * @brief fetching all cloud related data from PA
     * @return all cloud related data in jsonString
     */
    public String getAllSecondPartyAppProfileData() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_SCND_PARTY_APP_PROFILE_DATA, "entry");
        String data = "";
        if (isPersonalAccountInitialised()) {
            data = convertSecondPartyAppDataToJsonString();
        }
        String removedData = removeProfileNameFromLogging(data);
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_SCND_PARTY_APP_PROFILE_DATA, "data" + removedData);
        return data;
    }

    /**
     * @brief checking it is valid connected profile or not
     * @return isValidModel
     */
    public synchronized boolean isValidConnectedProfileModel() {
        boolean isValidModel = false;
        if (mVehicleModel == -1) {
            mVehicleModel = PersonalAccountVehicleConfigManager
                    .getInstance().getVehicleModelString();
        }
        if (mVehicleModel == PersonalAccountConstants.VehicleModel.PRO_MASTER
                || mVehicleModel == PersonalAccountConstants.VehicleModel.DS
                || mVehicleModel == PersonalAccountConstants.VehicleModel.DT
                || mVehicleModel == PersonalAccountConstants.VehicleModel.DJ_D2
                || mVehicleModel == PersonalAccountConstants.VehicleModel.RU
                || mVehicleModel == PersonalAccountConstants.VehicleModel.DT25) {
            isValidModel = true;
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_ISVALID_CNCTD_PROFILE_MODEL_INVALID, mVehicleModel);
        }
        return isValidModel;
    }

    /**
     * @brief Method to call cancel the timer related to initiated memory recall.
     */
    public void cancelAccountTimerHandler() {
        if (mPersonalAccountTimerHandler != null) {
            mPersonalAccountTimerHandler.cancelTimer();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_CANCEL_ACC_TIMER_HNDLR_NULL);
        }
    }

    /**
     * @brief Method to subscribe hmi visibility changes.
     */
    private void subscribeHmiVisibilityChanges(Context context) {
        StatusBarSupport.init(context);
        StatusBarSupport statusBarSupport = StatusBarSupport.getInstance(context);
        if (statusBarSupport != null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_STATUS_BAR_SUPPORT_NOT_NULL);
            statusBarSupport
                    .subscribeHMIVisibilityChanges(PersonalAccountManager.this);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_STATUS_BAR_SUPPORT_NULL);
        }
    }

    /**
     * @brief Method check time out for cloud data process
     */
    private void setCloudDataTimeOut() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CP_TIME_OUT);
        stopCloudDataTimer();
        // 2 is for timeout
        mIsCloudTimerRunning = DATA_VALUE_TWO;
        if (!mIsNotifyKeyValueCallCompleted) {
            processNotifyProfilePropertyChangeNotificationCount(mCloudStatusMap.size());
            mIsNotifyKeyValueCallCompleted = true;
        }
        sendChangeStatusToCloud();
        resetCountsUsedForCloud();
        unlockProfileLockStatus();
        processNotifyProfilePropertyChanges();
        resetCountersOfChangeStatus();
        mCloudStatusMap.clear();
    }

    /**
     * @brief Method to start cloud data timer with delay
     */
    private void startCloudDataTimer() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CP_TIME_OUT_START);
        mCloudDataTimer = new Timer();
        mCloudDataTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                setCloudDataTimeOut();
            }
        }, TIME_OUT_FOR_CLOUD_DATA);
        //1 mean timer is in running
        mIsCloudTimerRunning = DATA_VALUE_ONE;
    }

    /**
     * @brief Method use to stop the timer used for cloud data operation
     */
    private void stopCloudDataTimer() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CP_TIME_OUT_STOP);
        if (mCloudDataTimer != null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_CP_TIME_OUT_STOP);
            mCloudDataTimer.cancel();
            mCloudDataTimer.purge();
            mCloudDataTimer = null;
        }
    }

    /**
     * @brief Method used to unlock the cloud profile status
     *      if it is already locked
     */
    private void unlockProfileLockStatus() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_MANAGER_CP_UNLOCK_PROFILE_STATUS, "ENTRY");
        if (PersonalAccountServiceConstants.getProfileLockedStatus()) {
            PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_FALSE);
            processNotifyErrorStatusToCloud(SET_PROFILE_UNLOCKED);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_CP_UNLOCK_PROFILE_STATUS, "ALRDY UNLOCKED");
        }
    }

    /**
     * @brief Method to yearModel is DT25
     * @return boolean true or false
     */
    public boolean checkDT25yearModel() {
        int modelYear = PersonalAccountVehicleConfigManager.getInstance().getModelYearProxy();
        return modelYear >= MODEL_YEAR_DT25;
    }

    /**
     * @brief Method to check CAN Node 35 Signal
     *
     * @return proxiValue : integer value
     */
    public boolean isCanNode35Present() {
        int proxiValue = PersonalAccountVehicleConfigManager.getInstance().getCanNode35();
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_MANAGER_SHOULD_CHECK_TELEMATIC, proxiValue);
        return proxiValue == CAN_NODE_35_PRESENT;
    }

}
