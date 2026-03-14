/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.statemachine;

import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_IPOD;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_NULL;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.ConnMode;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorType;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants.Events;
import java.util.Arrays;

/** Events that can be used in state transition table */
public enum TransitionEvent {

    // internal events
    NT_BEGIN_CONNECTED_A2DP_BY_PLAYER,

    // system events
    /** Event <Attached device [Dev:A]> */
    EV_CONNECT_USB,
    /** Event <Dettached device [Dev:A]> */
    EV_DISCONNECT_USB,
    /** Event<Disconnect WiFi Session> */
    EV_DISCONNECT_WIFI_CLIENT,
    EV_CONNECTED_HFP_BY_PHONE,
    EV_DISCONNECTED_HFP_BY_PHONE,
    EV_CONNECTED_A2DP_BY_PLAYER(NT_BEGIN_CONNECTED_A2DP_BY_PLAYER),
    EV_DISCONNECTED_A2DP_BY_PLAYER,
    /** Projection is terminated */
    EV_TERM_CARPLAY,
    EV_TERM_WIFI_CARPLAY,
    EV_TERM_ANDROID_AUTO,
    EV_TERM_WIFI_ANDROID_AUTO,
    EV_TERM_CARLIFE,
    EV_TERM_IPOD,

    EV_START_MTP_FORCE(Events.EV_START_MTP_FORCE, DeviceCapability.CAP_MTP),
    EV_STOP_MTP_FORCE(Events.EV_STOP_MTP_FORCE, DeviceCapability.CAP_MTP),

    EV_LAUNCHED_CARPLAY,
    EV_LAUNCHED_WIFI_CARPLAY,
    EV_LAUNCHED_ANDROID_AUTO,
    EV_LAUNCHED_WIFI_ANDROID_AUTO,
    EV_LAUNCHED_CARLIFE,

    // user events
    /** Request< Connect CP over USB ( Dev:A) > */
    EV_START_CARPLAY_FORCE(
            Events.EV_START_CARPLAY_FORCE,
            DEVICE_MIRROR_MODE_CARPLAY.toNumber(),
            DEVICE_MIRROR_TYPE_WIRE.ordinal(),
            DeviceCapability.CAP_CARPLAY,
            null,
            true,
            ConnMode.MODE_DEFAULT_CONN),
    EV_START_CARPLAY_AUTO(
            Events.EV_START_CARPLAY_AUTO,
            DEVICE_MIRROR_MODE_CARPLAY.toNumber(),
            DEVICE_MIRROR_TYPE_WIRE.ordinal(),
            DeviceCapability.CAP_CARPLAY,
            null,
            true,
            ConnMode.MODE_AUTO_CONN),
    EV_STOP_CARPLAY_FORCE(
            Events.EV_STOP_CARPLAY_FORCE,
            DEVICE_MIRROR_MODE_CARPLAY.toNumber(),
            DEVICE_MIRROR_TYPE_WIRE.ordinal(),
            DeviceCapability.CAP_CARPLAY),
    /** Request < Wireless CarPlay [Dev:B] > */
    EV_START_WIFI_CARPLAY_FORCE(
            Events.EV_START_WIFI_CARPLAY_FORCE,
            DEVICE_MIRROR_MODE_CARPLAY.toNumber(),
            DEVICE_MIRROR_TYPE_WIRELESS.ordinal(),
            DeviceCapability.CAP_WIFI_CARPLAY,
            null,
            true,
            ConnMode.MODE_DEFAULT_CONN),
    EV_START_WIFI_CARPLAY_AUTO(
            Events.EV_START_WIFI_CARPLAY_AUTO,
            DEVICE_MIRROR_MODE_CARPLAY.toNumber(),
            DEVICE_MIRROR_TYPE_WIRELESS.ordinal(),
            DeviceCapability.CAP_WIFI_CARPLAY,
            null,
            true,
            ConnMode.MODE_AUTO_CONN),
    EV_STOP_WIFI_CARPLAY_FORCE(
            Events.EV_STOP_WIFI_CARPLAY_FORCE,
            DEVICE_MIRROR_MODE_CARPLAY.toNumber(),
            DEVICE_MIRROR_TYPE_WIRELESS.ordinal(),
            DeviceCapability.CAP_WIFI_CARPLAY),

    EV_START_CARLIFE_FORCE(
            Events.EV_START_CARLIFE_FORCE,
            DEVICE_MIRROR_MODE_CARLIFE.toNumber(),
            DEVICE_MIRROR_TYPE_WIRE.ordinal(),
            DeviceCapability.CAP_CARLIFE,
            null,
            true,
            ConnMode.MODE_DEFAULT_CONN),
    EV_START_CARLIFE_AUTO(
            Events.EV_START_CARLIFE_AUTO,
            DEVICE_MIRROR_MODE_CARLIFE.toNumber(),
            DEVICE_MIRROR_TYPE_WIRE.ordinal(),
            DeviceCapability.CAP_CARLIFE,
            null,
            true,
            ConnMode.MODE_AUTO_CONN),
    EV_STOP_CARLIFE_FORCE(
            Events.EV_STOP_CARLIFE_FORCE,
            DEVICE_MIRROR_MODE_CARLIFE.toNumber(),
            DEVICE_MIRROR_TYPE_WIRE.ordinal(),
            DeviceCapability.CAP_CARLIFE),

    /** Request< Connect AAP over USB ( Dev:A) > */
    EV_START_ANDROID_AUTO_FORCE(
            Events.EV_START_ANDROID_AUTO_FORCE,
            DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber(),
            DEVICE_MIRROR_TYPE_WIRE.ordinal(),
            DeviceCapability.CAP_ANDROIDAUTO,
            null,
            true,
            ConnMode.MODE_DEFAULT_CONN),
    EV_START_ANDROID_AUTO_AUTO(
            Events.EV_START_ANDROID_AUTO_AUTO,
            DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber(),
            DEVICE_MIRROR_TYPE_WIRE.ordinal(),
            DeviceCapability.CAP_ANDROIDAUTO,
            null,
            true,
            ConnMode.MODE_AUTO_CONN),
    EV_STOP_ANDROID_AUTO_FORCE(
            Events.EV_STOP_ANDROID_AUTO_FORCE,
            DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber(),
            DEVICE_MIRROR_TYPE_WIRE.ordinal(),
            DeviceCapability.CAP_ANDROIDAUTO),
    /** Request< Connect AAP over Wi-Fi ( Dev:B) > */
    EV_START_WIFI_ANDROID_AUTO_FORCE(
            Events.EV_START_WIFI_ANDROID_AUTO_FORCE,
            DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber(),
            DEVICE_MIRROR_TYPE_WIRELESS.ordinal(),
            DeviceCapability.CAP_WIFI_ANDROIDAUTO,
            null,
            true,
            ConnMode.MODE_DEFAULT_CONN),
    EV_START_WIFI_ANDROID_AUTO_AUTO(
            Events.EV_START_WIFI_ANDROID_AUTO_AUTO,
            DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber(),
            DEVICE_MIRROR_TYPE_WIRELESS.ordinal(),
            DeviceCapability.CAP_WIFI_ANDROIDAUTO,
            null,
            true,
            ConnMode.MODE_AUTO_CONN),
    EV_STOP_WIFI_ANDROID_AUTO_FORCE(
            Events.EV_STOP_WIFI_ANDROID_AUTO_FORCE,
            DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber(),
            DEVICE_MIRROR_TYPE_WIRELESS.ordinal(),
            DeviceCapability.CAP_WIFI_ANDROIDAUTO),
    /** Request< Connect iPod over USB ( Dev:A) > */
    EV_START_IPOD_FORCE(
            Events.EV_START_IPOD_FORCE,
            DEVICE_MIRROR_MODE_IPOD.toNumber(),
            DEVICE_MIRROR_TYPE_WIRE.ordinal(),
            DeviceCapability.CAP_USB_IPOD,
            null,
            true,
            ConnMode.MODE_DEFAULT_CONN),
    EV_STOP_IPOD_FORCE(
            Events.EV_STOP_IPOD_FORCE,
            DEVICE_MIRROR_MODE_IPOD.toNumber(),
            DEVICE_MIRROR_TYPE_WIRE.ordinal(),
            DeviceCapability.CAP_USB_IPOD),
    EV_START_WIFI_ANDROID_AUTO_MDREQ(
            Events.EV_START_WIFI_ANDROID_AUTO_MD,
            DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber(),
            DEVICE_MIRROR_TYPE_WIRELESS.ordinal(),
            DeviceCapability.CAP_WIFI_ANDROIDAUTO,
            null,
            true,
            ConnMode.MODE_DEFAULT_CONN,
            DeviceMirrorConst.MD_REQUEST_CONNECT_WIRELESSAA);

    /** Integer event description in {@link Constants} API class. */
    private final int mId;
    /** DeviceMirrorMode representation. */
    private final int mDmmMode;
    /** DeviceMirrorType representation. */
    private final int mLinkType;
    /** Supported capability */
    private final String mCapability;
    /** Contains information about start force action. */
    private final boolean mStart;
    /** NT BEGIN event is an internal event which should be done for another devices. */
    private final TransitionEvent mNtBegin;

    /** Contains information about connection mode for device mirror manager; */
    private final ConnMode mConnMode;

    /** Contains information about request type e.g. HU or MD */
    private final int mRequestType;

    private TransitionEvent() {
        this(null);
    }

    private TransitionEvent(@Nullable TransitionEvent ntBegin) {
        this(
                Events.EV_INVALID_FORCE,
                -1,
                -1,
                DeviceCapability.CAP_INVALID,
                ntBegin,
                false,
                ConnMode.MODE_DEFAULT_CONN,
                DeviceMirrorConst.HU_REQUEST_CONNECT_WIRELESSAA);
    }

    private TransitionEvent(int id, int mode, int linkType, @NonNull String capability) {
        this(
                id,
                mode,
                linkType,
                capability,
                null,
                false,
                ConnMode.MODE_DEFAULT_CONN,
                DeviceMirrorConst.HU_REQUEST_CONNECT_WIRELESSAA);
    }

    private TransitionEvent(int id, @NonNull String capability) {
        this(
                id,
                -1,
                -1,
                capability,
                null,
                true,
                ConnMode.MODE_DEFAULT_CONN,
                DeviceMirrorConst.HU_REQUEST_CONNECT_WIRELESSAA);
    }

    private TransitionEvent(
            int id,
            int mode,
            int linkType,
            @NonNull String capability,
            @Nullable TransitionEvent ntBegin,
            boolean start,
            @NonNull ConnMode connMode) {
        this(
                id,
                mode,
                linkType,
                capability,
                ntBegin,
                start,
                connMode,
                DeviceMirrorConst.HU_REQUEST_CONNECT_WIRELESSAA);
    }

    private TransitionEvent(
            int id,
            int mode,
            int linkType,
            @NonNull String capability,
            TransitionEvent ntBegin,
            boolean start,
            @NonNull ConnMode connMode,
            int requestType) {
        mId = id;
        mDmmMode = mode;
        mLinkType = linkType;
        mCapability = capability;
        mNtBegin = ntBegin;
        mStart = start;
        mConnMode = connMode;
        mRequestType = requestType;
    }

    /** Get connection mode for device mirror manager */
    @NonNull
    public ConnMode getConnectionMode() {
        return mConnMode;
    }

    /** Get appropriate device mirror mode. */
    public int getDeviceMirrorMode() {
        return mDmmMode;
    }

    /** Get appropriate device mirror type */
    @NonNull
    public DeviceMirrorType getLinkType() {
        DeviceMirrorType[] values = DeviceMirrorType.values();
        if (mLinkType < 0 || mLinkType > DeviceMirrorType.values().length - 1) {
            return DEVICE_MIRROR_TYPE_NULL;
        }
        return values[mLinkType];
    }

    /** Return <code>true</code> if it's force action start */
    public boolean isStart() {
        return mStart;
    }

    /** Get appropriate capability representation. */
    @NonNull
    public String getCapability() {
        return mCapability;
    }

    /**
     * Get appropriate {@link Events} representation.
     *
     * @return
     */
    public int getEvent() {
        return mId;
    }

    /**
     * Get internal event which should be rise for other devices then current event is coming.
     *
     * @return NT_BEGIN_XXX event or <code>null</code> if there are no pre-events.
     */
    @Nullable
    public TransitionEvent getNtBegin() {
        return mNtBegin;
    }

    public int getRequestType() {
        return mRequestType;
    }

    /**
     * Find TransitionEvent value by id in public API.
     *
     * @param id
     * @return found value or <code>null</code> if id is invalid or unknown.
     */
    @Nullable
    public static TransitionEvent findEventById(int id) {
        return id == Events.EV_INVALID_FORCE
                ? null
                : Arrays.stream(TransitionEvent.values())
                        .filter(event -> event.mId == id)
                        .findAny()
                        .orElse(null);
    }

    /**
     * Find TransitionEvent by name.
     *
     * @param event is string representation of TransitionEvent enum value.
     * @return found value or <code>null</code> if there is not value for passed string.
     */
    @Nullable
    public static TransitionEvent findEventByName(@Nullable String event) {
        TransitionEvent result = null;
        if (event != null) {
            try {
                result = valueOf(event);
            } catch (IllegalArgumentException e) {
                // result is already null
            }
        }
        return result;
    }

    /**
     * Find TransitionEvent by ordinal.
     *
     * @param ordinal
     * @return found value or <code>null</code> if passed ordinal out of bounds.
     */
    @Nullable
    public static TransitionEvent findEventByOrdinal(int ordinal) {
        TransitionEvent result = null;
        TransitionEvent[] events = TransitionEvent.values();
        if (ordinal > -1 && ordinal < events.length) {
            result = events[ordinal];
        }
        return result;
    }

    /**
     * Find TransitionEvents by device mirror mode
     *
     * @param dmmMode will be checked with mask conjunction so here can passed multi-mode
     * @return found values
     */
    @NonNull
    public static TransitionEvent[] findEventsByDmmMode(int dmmMode) {
        return Arrays.stream(TransitionEvent.values())
                .filter(e -> e.mDmmMode == (e.mDmmMode & dmmMode))
                .toArray(TransitionEvent[]::new);
    }
}
