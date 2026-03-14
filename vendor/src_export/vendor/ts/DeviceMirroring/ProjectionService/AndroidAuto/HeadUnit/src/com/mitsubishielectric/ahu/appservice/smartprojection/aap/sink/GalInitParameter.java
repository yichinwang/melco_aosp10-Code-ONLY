/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    GalInitParameter.java
/// @brief   GalInitParameter.
/// @details  Parameter of Gal  init.
/// @version 1.0
/// @author  zhangshuo
/// @date    2018-06-09
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-09               zhangshuo         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.aap.sink;

import com.mitsubishielectric.ahu.appservice.smartprojection.aap.audiofocus.AapAudioFocusManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst.VehicleFuelType;

import com.google.android.projection.proto.Protos.FuelType;
import com.google.android.projection.proto.Protos.EvConnectorType;
import com.google.android.projection.protocol.AudioSink;
import com.google.android.projection.protocol.AudioSource;
import com.google.android.projection.protocol.BluetoothEndpoint;
import com.google.android.projection.protocol.CarWifi;
import com.google.android.projection.protocol.GalReceiver;
import com.google.android.projection.protocol.InputSource;
import com.google.android.projection.protocol.Radio;
import com.google.android.projection.protocol.VideoSink;

import android.os.Handler;

public class GalInitParameter {

    private String carBluetoothAddress;
    private int[] supportedBluetoothPairingMethods;
    private int[] supportedSensors;
    private VideoSink.ProjectionListener projectionListener;
    private boolean autoStartProjection;
    private AudioSink.AudioListener[] audioListeners;
    private AudioSource.AudioSourceListener audioSourceListener;
    private GalReceiver.AppMessageListener appMessageListener;
    private GalReceiver.AudioFocusListener audioFocusListener;
    private GalReceiver.ProjectedModeIconReceiver projectedModeIconReceiver;
    private GalReceiver.ByeByeHandler byeByeHandler;
    private GalReceiver.UserSwitchListener userSwitchListener;
    private BluetoothEndpoint.BluetoothEventListener bluetoothEventListener;
    private InstrumentClusterListener instrumentClusterListener;
    private AapAudioFocusManager audioFocusManager;
    private GalReceiver.CarInfo carInfo;
    private Radio radio;
    private CarWifi carWifi;
    private Handler handler;
    private String rootCert;
    private String clientCert;
    private String privateKey;
    private String carWifiBssid;
    private boolean enablePingTimeouts;
    private FuelType[] fuelTypes = new FuelType[] {FuelType.FUEL_TYPE_OTHER};
    private EvConnectorType[] connectorTypes = new EvConnectorType[0];

    /**
     * Get Car Bluetooth Address.
     * @return String carBluetoothAddress.
     */
    public String getCarBluetoothAddress() {
        return carBluetoothAddress;
    }

    /**
     * Set car Bluetooth Address.
     * @param carBluetoothAddress String.
     */
    public void setCarBluetoothAddress(String carBluetoothAddress) {
        this.carBluetoothAddress = carBluetoothAddress;
    }

    /**
     * Get Supported Bluetooth Pairing Methods.
     * @return int[] supportedBluetoothPairingMethods.
     */
    public int[] getSupportedBluetoothPairingMethods() {
        return supportedBluetoothPairingMethods;
    }

    /**
     * Set Supported Bluetooth Pairing Methods.
     * @param  supportedBluetoothPairingMethods.
     */
    public void setSupportedBluetoothPairingMethods(int[] supportedBluetoothPairingMethods) {
        this.supportedBluetoothPairingMethods = supportedBluetoothPairingMethods;
    }

    /**
     * Get Supported Sensors.
     * @return  int[] supportedSensors.
     */
    public int[] getSupportedSensors() {
        return supportedSensors;
    }

    /**
     * Set Supported Sensors.
     * @param supportedSensors.
     */
    public void setSupportedSensors(int[] supportedSensors) {
        this.supportedSensors = supportedSensors;
    }

    /**
     * Get Projection Listener.
     * @return VideoSink.ProjectionListener projectionListener.
     */
    public VideoSink.ProjectionListener getProjectionListener() {
        return projectionListener;
    }

    /**
     * Set Projection Listener.
     * @param projectionListener VideoSink.ProjectionListener.
     */
    public void setProjectionListener(VideoSink.ProjectionListener projectionListener) {
        this.projectionListener = projectionListener;
    }

    /**
     * Is Auto Start Projection.
     * @return boolean autoStartProjection.
     */
    public boolean isAutoStartProjection() {
        return autoStartProjection;
    }

    /**
     *Set Auto Start Projection.
     * @param  autoStartProjection.
     */
    public void setAutoStartProjection(boolean autoStartProjection) {
        this.autoStartProjection = autoStartProjection;
    }

    /**
     * Get Audio Listeners.
     * @return AudioSink.AudioListener[] audioListeners.
     */
    public AudioSink.AudioListener[] getAudioListeners() {
        return audioListeners;
    }

    /**
     * Set Audio Listeners.
     * @param audioListeners AudioSink.AudioListener[].
     */
    public void setAudioListeners(AudioSink.AudioListener[] audioListeners) {
        this.audioListeners = audioListeners;
    }

    /**
     * Get AudioSource Listener.
     * @return  AudioSource.AudioSourceListener audioSourceListener.
     */
    public AudioSource.AudioSourceListener getAudioSourceListener() {
        return audioSourceListener;
    }

    /**
     * Set AudioSource Listener
     * @param audioSourceListener.
     */
    public void setAudioSourceListener(AudioSource.AudioSourceListener audioSourceListener) {
        this.audioSourceListener = audioSourceListener;
    }

    /**
     * Get AppMessage Listener.
     * @return GalReceiver.AppMessageListener appMessageListener.
     */
    public GalReceiver.AppMessageListener getAppMessageListener() {
        return appMessageListener;
    }

    /**
     * Set AppMessage Listener.
     * @param appMessageListener GalReceiver.AppMessageListener.
     */
    public void setAppMessageListener(GalReceiver.AppMessageListener appMessageListener) {
        this.appMessageListener = appMessageListener;
    }

    /**
     * Get AudioFocus Listener.
     * @return GalReceiver.AudioFocusListener  audioFocusListener.
     */
    public GalReceiver.AudioFocusListener getAudioFocusListener() {
        return audioFocusListener;
    }

    /**
     * Set AudioFocus Listener.
     * @param audioFocusListener.
     */
    public void setAudioFocusListener(GalReceiver.AudioFocusListener audioFocusListener) {
        this.audioFocusListener = audioFocusListener;
    }

    /**
     * Get Projected ModeIcon Receiver.
     * @return GalReceiver.ProjectedModeIconReceiver  projectedModeIconReceiver.
     */
    public GalReceiver.ProjectedModeIconReceiver getProjectedModeIconReceiver() {
        return projectedModeIconReceiver;
    }

    /**
     * Set Projected ModeIcon Receiver.
     * @param projectedModeIconReceiver.
     */
    public void setProjectedModeIconReceiver(
            GalReceiver.ProjectedModeIconReceiver projectedModeIconReceiver) {
        this.projectedModeIconReceiver = projectedModeIconReceiver;
    }

    /**
     * Get ByeBye Handler.
     * @return GalReceiver.ByeByeHandler byeByeHandler.
     */
    public GalReceiver.ByeByeHandler getByeByeHandler() {
        return byeByeHandler;
    }

    /**
     * Set ByeBye Handler.
     * @param byeByeHandler GalReceiver.ByeByeHandler.
     */
    public void setByeByeHandler(GalReceiver.ByeByeHandler byeByeHandler) {
        this.byeByeHandler = byeByeHandler;
    }

    /**
     * Get User Switch Listener.
     * @return GalReceiver.UserSwitchListener userSwitchListener.
     */
    public GalReceiver.UserSwitchListener getUserSwitchListener() {
        return userSwitchListener;
    }

    /**
     * Set User Switch Listener.
     * @param userSwitchListener GalReceiver.UserSwitchListener.
     */
    public void setUserSwitchListener(GalReceiver.UserSwitchListener userSwitchListener) {
        this.userSwitchListener = userSwitchListener;
    }

    /**
     * Get Bluetooth Event Listener.
     * @return BluetoothEndpoint.BluetoothEventListener.
     */
    public BluetoothEndpoint.BluetoothEventListener getBluetoothEventListener() {
        return bluetoothEventListener;
    }

    /**
     * Set Bluetooth Event Listener.
     * @param bluetoothEventListener BluetoothEndpoint.BluetoothEventListener .
     */
    public void setBluetoothEventListener(
            BluetoothEndpoint.BluetoothEventListener bluetoothEventListener) {
        this.bluetoothEventListener = bluetoothEventListener;
    }

    /**
     * Get Instrument Cluster Listener.
     * @return InstrumentClusterListener.
     */
    public InstrumentClusterListener getInstrumentClusterListener() {
        return instrumentClusterListener;
    }

    /**
     * Set Instrument Cluster Listener.
     * @param instrumentClusterListener InstrumentClusterListener.
     */
    public void setInstrumentClusterListener(InstrumentClusterListener instrumentClusterListener) {
        this.instrumentClusterListener = instrumentClusterListener;
    }

    /**
     * Get AudioFocus Manager.
     * @return AapAudioFocusManager.
     */
    public AapAudioFocusManager getAudioFocusManager() {
        return audioFocusManager;
    }

    /**
     * Set AudioFocus Manager.
     * @param audioFocusManager setAudioFocusManager.
     */
    public void setAudioFocusManager(AapAudioFocusManager audioFocusManager) {
        this.audioFocusManager = audioFocusManager;
    }

    /**
     * Get CarInfo.
     * @return GalReceiver.CarInfo.
     */
    public GalReceiver.CarInfo getCarInfo() {
        return carInfo;
    }

    /**
     * Set CarInfo.
     * @param carInfo GalReceiver.CarInfo.
     */
    public void setCarInfo(GalReceiver.CarInfo carInfo) {
        this.carInfo = carInfo;
    }

    /**
     * Get Radio.
     * @return Radio.
     */
    public Radio getRadio() {
        return radio;
    }

    /**
     * Set Radio.
     * @param radio Radio.
     */
    public void setRadio(Radio radio) {
        this.radio = radio;
    }

    /**
     * Get Car Wifi.
     * @return CarWifi。
     */
    public CarWifi getCarWifi() {
        return carWifi;
    }

    /**
     * Set Car Wifi.
     * @param carWifi CarWifi.
     */
    public void setCarWifi(CarWifi carWifi) {
        this.carWifi = carWifi;
    }

    /**
     * Get Handler.
     * @return Handler.
     */
    public Handler getHandler() {
        return handler;
    }

    /**
     * Set Handler.
     * @param handler Handler.
     */
    public void setHandler(Handler handler) {
        this.handler = handler;
    }

    /**
     * Get Root Cert.
     * @return rootCert String.
     */
    public String getRootCert() {
        return rootCert;
    }

    /**
     * Set Root Cert.
     * @param rootCert String.
     */
    public void setRootCert(String rootCert) {
        this.rootCert = rootCert;
    }

    /**
     * Get Client Cert.
     * @return clientCert.
     */
    public String getClientCert() {
        return clientCert;
    }

    /**
     * Set Client Cert.
     * @param clientCert String.
     */
    public void setClientCert(String clientCert) {
        this.clientCert = clientCert;
    }

    /**
     * Get Private Key.
     * @return privateKey.
     */
    public String getPrivateKey() {
        return privateKey;
    }

    /**
     * Set Private Key.
     * @param privateKey String.
     */
    public void setPrivateKey(String privateKey) {
        this.privateKey = privateKey;
    }

    /**
     * Get Car Wifi Bssid.
     * @return carWifiBssid.
     */
    public String getCarWifiBssid() {
        return carWifiBssid;
    }

    /**
     * Set Car Wifi Bssid.
     * @param carWifiBssid.
     */
    public void setCarWifiBssid(String carWifiBssid) {
        this.carWifiBssid = carWifiBssid;
    }

    /**
     * Is Enable Ping Timeouts.
     * @return enablePingTimeouts.
     */
    public boolean isEnablePingTimeouts() {
        return enablePingTimeouts;
    }

    /**
     * Set Enable Ping Timeouts.
     * @param enablePingTimeouts boolean.
     */
    public void setEnablePingTimeouts(boolean enablePingTimeouts) {
        this.enablePingTimeouts = enablePingTimeouts;
    }

    /**
     * Set current fuel type of the car.
     * @param fuelType VehicleFuelType.
     */
    public void setCurrentFuelType(VehicleFuelType fuelType, boolean is500BevCar, String mode) {
        if (is500BevCar) {
            fuelTypes = new FuelType[] {FuelType.FUEL_TYPE_ELECTRIC};
        } else if (mode.equals("637")
            || mode.equals("DS")
            || mode.equals("D2")
            || mode.equals("DD")
            || mode.equals("DP")
            || mode.equals("DF")
            || mode.equals("DJ")
            || mode.equals("RU")
            || mode.equals("DT")) {
            //These models do not support FuelType.
            fuelTypes = new FuelType[0];
        } else {
            switch (fuelType) {
                case FUEL_TYPE_GASOLINE:
                    if (!mode.equals("226")
                        && !mode.equals("521")
                        && !mode.equals("598")
                        && !mode.equals("363")
                        && !mode.equals("376")) {
                        fuelTypes = new FuelType[] {FuelType.FUEL_TYPE_UNLEADED};
                    } else {
                        fuelTypes = new FuelType[] {FuelType.FUEL_TYPE_OTHER};
                    }
                    break;
                case FUEL_TYPE_DIESEL:
                    fuelTypes = new FuelType[] {FuelType.FUEL_TYPE_BIODIESEL};
                    break;
                case FUEL_TYPE_HYBRID:
                    fuelTypes = new FuelType[] {FuelType.FUEL_TYPE_UNLEADED};
                    break;
                case FUEL_TYPE_CNG:
                    fuelTypes = new FuelType[] {FuelType.FUEL_TYPE_CNG};
                    break;
                case FUEL_TYPE_GPL:
                    fuelTypes = new FuelType[] {FuelType.FUEL_TYPE_LPG};
                    break;
                case FUEL_TYPE_ELECTRIC:
                    fuelTypes = new FuelType[] {FuelType.FUEL_TYPE_ELECTRIC};
                    break;
                case FUEL_TYPE_FLEX:
                    fuelTypes = new FuelType[] {FuelType.FUEL_TYPE_E85};
                    break;
                case FUEL_TYPE_OTHER:
                    fuelTypes = new FuelType[] {FuelType.FUEL_TYPE_OTHER};
                    break;
                default:
                    break;
            }
        }
    }

    /**
     * Get get supported fuel types of the HU.
     * @return carWifiBssid.
     */
    public FuelType[] getSupportedFuelTypes() {
        return fuelTypes;
    }

    /**
     * Set valid connector types.
     */
    public void setValidConnectorTypes(boolean is500BevCar) {
        if (is500BevCar) {
            connectorTypes = new EvConnectorType[] {
                EvConnectorType.EV_CONNECTOR_TYPE_COMBO_2,
                EvConnectorType.EV_CONNECTOR_TYPE_MENNEKES };
        } else {
            connectorTypes = new EvConnectorType[0];
        }
    }

    /**
     * Get supported connector types.
     */
    public EvConnectorType[] getSupporteConnectorTypes() {
        return connectorTypes;
    }

}
