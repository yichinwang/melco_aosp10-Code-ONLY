/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog;

import android.annotation.IntDef;

/**
 * LogConstIdクラス
 * <p>
 * 自動生成コードのため直接ソースコードを改変禁止<BR>
 * Do not alter source code directly because it is automatically generated code<BR>
 * Logにかかわる定数はこのファイルに定義する
 * <p>
 * for framework use only
 * <p>
 * Ver.00.00.01 : 2018.11.27 M技5 間壁          : 新規作成<BR>
 * Ver.00.00.02 : 2018.11.29 M技5 間壁          : Javaのソースコードを自動生成するように修正<BR>
 * Ver.00.00.03 : 2018.12.20 M技5 間壁          : LogoDogのManagerを追加、その他間違っていた定義を修正<BR>
 * Ver.00.00.04 : 2019.01.10 M技5 間壁          : HALのAPIの戻り値をサイクリックログに出力するように修正<BR>
 * Ver.00.00.05 : 2019.01.17 M技5 秋田          : onTunerStateChangedForDiag、setPhaseDiversity定義を追加<BR>
 * Ver.00.00.06 : 2019.01.31 M技5 間壁          : R10向けの定義追加<BR>
 * Ver.00.00.06 : 2019.02.27 M技5 間壁          : RadioManagerの取得APIの定義を追加<BR>
 * Ver.00.00.07 : 2019.04.04 M技5 秋田          : VPS対応の定義を追加<BR>
 * Ver.00.00.08 : 2019.04.23 M技5 間壁          : R12向けのDiag用ログIdの追加<BR>
 * Ver.00.00.09 : 2019.05.15 M技5 間壁          : R12向けのDiag用ログIdの追加<BR>
 * Ver.00.00.10 : 2019.07.22 M技5 仲与志        : R14向けに定義更新<BR>
 * Ver.00.00.11 : 2019.09.02 M技5 間壁          : 設定用のLogIdを追加<BR>
 * Ver.01.00.00 : 2020.05.12 M技5 間壁          : 派生機種用にバージョン変更<BR>
 * Ver.01.00.01 : 2020.05.28 M技5 間壁          : コピーライセンスの年度を変更<BR>
 * Ver.02.00.00 : 2021.02.18 M技5 間壁          : 派生機種用にバージョン変更<BR>
 */
public final class LogConstId {

    // TODO LogIdは現状ハードコーディングされているため注意が必要
    /**
     * Radio Framework Service Trace Log
     */
    public static final int RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO = 1005;
    /**
     * Radio Framework Manager Trace Log
     */
    public static final int RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO = 1006;
    /**
     * Radio Framework Service Receive Log
     */
    public static final int RADIO_CYCLIC_ID_TUNER_FW_RCV_INFO = 1007;
    /**
     * Radio Framework Service Error Log
     */
    public static final int RADIO_CYCLIC_ID_TUNER_FW_SRV_ERR = 1008;
    /**
     * Radio Framework Manager Error Log
     */
    public static final int RADIO_CYCLIC_ID_TUNER_FW_MGR_ERR = 1009;
    /**
     * Radio Framework Service Config Log
     */
    public static final int RADIO_CYCLIC_ID_TUNER_FW_SRV_CONFIG = RADIO_CYCLIC_ID_TUNER_FW_SRV_ERR;
    /**
     * Radio Framework Manager Config Log
     */
    public static final int RADIO_CYCLIC_ID_TUNER_FW_MGR_CONFIG = RADIO_CYCLIC_ID_TUNER_FW_MGR_ERR;
    @IntDef(prefix = { "RADIO_CYCLIC_ID_" }, value = {
        RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO,
        RADIO_CYCLIC_ID_TUNER_FW_MGR_INFO,
        RADIO_CYCLIC_ID_TUNER_FW_RCV_INFO,
        RADIO_CYCLIC_ID_TUNER_FW_SRV_ERR,
        RADIO_CYCLIC_ID_TUNER_FW_MGR_ERR,
    })
    public @interface RadioCyclicId {}

    /* Common */
    public static final int LOGID_COMMON_INITIALIZE                                                     = 0x0001; // CyclicLog Initialize
    public static final int LOGID_COMMON_TERMINATE                                                      = 0x0002; // CyclicLog Terminate
    public static final int LOGID_COMMON_EXCEPTIONROUTE                                                 = 0x0010; // Exception Route Log
    public static final int LOGID_COMMON_ERRORROUTE                                                     = 0x0011; // Error Route Log
    public static final int LOGID_COMMON_ERRORROUTEP1                                                   = 0x0012; // Error Route (if the number of parameters is 1)
    public static final int LOGID_COMMON_ERRORROUTEP2                                                   = 0x0013; // Error Route (if the number of parameters is 2)
    public static final int LOGID_COMMON_ERRORROUTEP3                                                   = 0x0014; // Error Route (if the number of parameters is 3)
    public static final int LOGID_COMMON_ERRORROUTEP4                                                   = 0x0015; // Error Route (if the number of parameters is 4)
    public static final int LOGID_COMMON_BADVALUE                                                       = 0x0016; // API argument is wrong
    public static final int LOGID_COMMON_WARNINGROUTE                                                   = 0x0017; // Warning Route
    public static final int LOGID_COMMON_APIROUTE                                                       = 0x0018; // API Route
    public static final int LOGID_COMMON_APIROUTEPINT                                                   = 0x0019; // API Route (Argument is int type)
    public static final int LOGID_COMMON_APIROUTEPBYTE                                                  = 0x001A; // API Route (Parameter is byte type)
    public static final int LOGID_COMMON_ENDCOMMUNICATION                                               = 0x001B; // End interprocess communication
    public static final int LOGID_COMMON_ENDCOMMUNICATIONWITHRESULT                                     = 0x001C; // End interprocess communication with result
    public static final int LOGID_COMMON_METHODROUTE                                                    = 0x001D; // Confirm route in method of API
    public static final int LOGID_COMMON_METHODERRORROUTE                                               = 0x001E; // Confirm error route in method of API
    public static final int LOGID_COMMON_ENDCOMMUNICATIONWITHHALRESULT                                  = 0x001F; // End interprocess communication with hal result

    /* Common Programinfo */
    public static final int LOGID_COMMON_PROGRAMINFO_AM                                                 = 0x0030; // ProgramInfo for AM
    public static final int LOGID_COMMON_PROGRAMINFO_FM                                                 = 0x0031; // ProgramInfo for FM
    public static final int LOGID_COMMON_PROGRAMINFO_FM_NORDS                                           = 0x0032; // ProgramInfo for FM(No RDS)
    public static final int LOGID_COMMON_PROGRAMINFO_AM_HD                                              = 0x0033; // ProgramInfo for AM_HD
    public static final int LOGID_COMMON_PROGRAMINFO_FM_HD                                              = 0x0034; // ProgramInfo for FM_HD
    public static final int LOGID_COMMON_PROGRAMINFO_TI                                                 = 0x0035; // ProgramInfo for TI
    public static final int LOGID_COMMON_PROGRAMINFO_DAB                                                = 0x0036; // ProgramInfo for DAB

    /* Common StationList */
    public static final int LOGID_COMMON_STATIONLIST_ADDED                                              = 0x0050; // Add Station
    public static final int LOGID_COMMON_STATIONLIST_UPDATED                                            = 0x0051; // Update Station
    public static final int LOGID_COMMON_STATIONLIST_DELETED                                            = 0x0052; // Deleted Station Id
    public static final int LOGID_COMMON_ENSEMBLELIST                                                   = 0x0053; // Ensemble List

    /* Common Array */
    public static final int LOGID_COMMON_START_ARRAYDATA                                                = 0x0100; // Start outputting array Log
    public static final int LOGID_COMMON_END_ARRAYDATA                                                  = 0x0101; // End outputting array Log
    public static final int LOGID_COMMON_ARRAY_STATIONLISTFILTER                                        = 0x0103; // StationListFilter
    public static final int LOGID_COMMON_ARRAY_TUNERPROPERTIES                                          = 0x0104; // TunerProperties
    public static final int LOGID_COMMON_ARRAY_BROADCASTPROPERTIES                                      = 0x0105; // BroadcastProperties
    public static final int LOGID_COMMON_ARRAY_HW_BROADCASTPROPERTIES                                   = 0x0106; // BroadcastProperties For HAL
    public static final int LOGID_COMMON_ARRAY_HW_TUNERPROPERTIES                                       = 0x0107; // TunerProperties For HAL

    /* RadioManager */
    public static final int LOGID_FUNC_RADIOMANAGER_GETPROPERTIES                                       = 0x0200; // getProperties
    public static final int LOGID_FUNC_RADIOMANAGER_OPENSESSION                                         = 0x0201; // openSession
    public static final int LOGID_FUNC_RADIOMANAGER_OPENDIAGSESSION                                     = 0x0202; // openDiagSession
    public static final int LOGID_FUNC_RADIOMANAGER_FACTORYRESET                                        = 0x0203; // factoryReset
    public static final int LOGID_FUNC_RADIOMANAGER_USERDATARESET                                       = 0x0204; // userDataReset
    public static final int LOGID_FUNC_RADIOMANAGER_SETANNOUNCEMENTLISTENER                             = 0x0205; // setAnnouncementListener
    public static final int LOGID_FUNC_RADIOMANAGER_GETANNOUNCEMENTTYPE                                 = 0x0206; // getAnnouncementType
    public static final int LOGID_FUNC_RADIOMANAGER_SETBROADCASTPROPERTIES                              = 0x0207; // setBroadcastProperties
    public static final int LOGID_FUNC_RADIOMANAGER_SETTUNERPROPERTIES                                  = 0x0208; // setTunerProperties
    public static final int LOGID_FUNC_RADIOMANAGER_BINDSERVICE                                         = 0x0209; // bindService
    public static final int LOGID_FUNC_RADIOMANAGER_SETBINDER                                           = 0x020A; // setBinder
    public static final int LOGID_FUNC_RADIOMANAGER_GETINSTANCE                                         = 0x020B; // getInstance

    /* TunerAdapter */
    public static final int LOGID_FUNC_TUNERADAPTER_CLOSE                                               = 0x0300; // TunerAdapter.close
    public static final int LOGID_FUNC_TUNERADAPTER_SETAMFMREGIONCONFIG                                 = 0x0301; // setAmFmRegionConfig
    public static final int LOGID_FUNC_TUNERADAPTER_SETDABREGIONCONFIG                                  = 0x0302; // setDabRegionConfig
    public static final int LOGID_FUNC_TUNERADAPTER_STEP                                                = 0x0303; // step
    public static final int LOGID_FUNC_TUNERADAPTER_SCAN                                                = 0x0304; // scan
    public static final int LOGID_FUNC_TUNERADAPTER_SEEK                                                = 0x0305; // seek
    public static final int LOGID_FUNC_TUNERADAPTER_TUNE_FREQ                                           = 0x0306; // tune for frequency
    public static final int LOGID_FUNC_TUNERADAPTER_TUNE_FREQ_HDRADIO                                   = 0x0307; // tune for hdradio
    public static final int LOGID_FUNC_TUNERADAPTER_TUNE_SERVICE                                        = 0x0308; // tune for service
    public static final int LOGID_FUNC_TUNERADAPTER_TUNE_SELECTOR                                       = 0x0309; // tune for selector
    public static final int LOGID_FUNC_TUNERADAPTER_TUNEINTERRUPTANNOUNCEMENT                           = 0x030A; // tune for InterruptAnnouncement
    public static final int LOGID_FUNC_TUNERADAPTER_CANCEL                                              = 0x030B; // cancel
    public static final int LOGID_FUNC_TUNERADAPTER_CANCELSTEP                                          = 0x030C; // cancel for step
    public static final int LOGID_FUNC_TUNERADAPTER_CANCELSCAN                                          = 0x030D; // cancel for scan
    public static final int LOGID_FUNC_TUNERADAPTER_CANCELSEEK                                          = 0x030E; // cancel for seek
    public static final int LOGID_FUNC_TUNERADAPTER_CANCELANNOUNCEMENT                                  = 0x030F; // cancel for Announcement
    public static final int LOGID_FUNC_TUNERADAPTER_GETPROGRAMINFORMATION                               = 0x0310; // getProgramInfo
    public static final int LOGID_FUNC_TUNERADAPTER_GETSTATIONLOGOIMAGE                                 = 0x0311; // getStationLogoImage
    public static final int LOGID_FUNC_TUNERADAPTER_GETALBUMARTIMAGE                                    = 0x0312; // getAlbumArtImage
    public static final int LOGID_FUNC_TUNERADAPTER_GETSTATIONLIST_FILTER                               = 0x0313; // getStationListByFilter
    public static final int LOGID_FUNC_TUNERADAPTER_GETSTATIONLIST                                      = 0x0314; // getStationList
    public static final int LOGID_FUNC_TUNERADAPTER_GETSTATIONLISTONFILTERBYPTY                         = 0x0315; // getStationListByPty
    public static final int LOGID_FUNC_TUNERADAPTER_GETSTATIONLISTONFILTERBYENSEMBLE                    = 0x0316; // getStationListByEnsemble
    public static final int LOGID_FUNC_TUNERADAPTER_GETAF                                               = 0x0317; // getAf
    public static final int LOGID_FUNC_TUNERADAPTER_GETHDRADIO                                          = 0x0318; // getHdRadio
    public static final int LOGID_FUNC_TUNERADAPTER_GETSERVICELINK                                      = 0x031A; // getServiceLink
    public static final int LOGID_FUNC_TUNERADAPTER_SETAF                                               = 0x031B; // setAf
    public static final int LOGID_FUNC_TUNERADAPTER_SETHDRADIO                                          = 0x031C; // setHdRadio
    public static final int LOGID_FUNC_TUNERADAPTER_SETSERVICELINK                                      = 0x031E; // setServiceLink
    public static final int LOGID_FUNC_TUNERADAPTER_GETVARIANTCODING                                    = 0x031F; // getVariantCoding
    public static final int LOGID_FUNC_TUNERADAPTER_GETBAND                                             = 0x0320; // getBand
    public static final int LOGID_FUNC_TUNERADAPTER_SETBAND                                             = 0x0321; // setBand
    public static final int LOGID_FUNC_TUNERADAPTER_SETMETADATAFILTER                                   = 0x0322; // setMetaDataFilter
    public static final int LOGID_FUNC_TUNERADAPTER_ISANTENNACONNECTED                                  = 0x0323; // isAntennaConnected
    public static final int LOGID_FUNC_TUNERADAPTER_HASCONTROL                                          = 0x0324; // hasControl
    public static final int LOGID_FUNC_TUNERADAPTER_SETPHASEDIVERSITY                                   = 0x0325; // setPhaseDiversity
    public static final int LOGID_FUNC_TUNERADAPTER_GETLINKPROGRAMINFORMATION                           = 0x0326; // getLinkProgramInformation
    public static final int LOGID_FUNC_TUNERADAPTER_GETLINKPROGRAMLIST                                  = 0x0327; // getLinkProgramList
    public static final int LOGID_FUNC_TUNERADAPTER_GETCURRENTEPGLIST                                   = 0x0328; // getCurrentEpgList

    /* TunerCallbackAdapter */
    public static final int LOGID_FUNC_TUNERCALLBACKADAPTER_CLOSE                                       = 0x0400; // TunerCallbackAdapter.close
    public static final int LOGID_FUNC_TUNERCALLBACKADAPTER_GETCURRENTPROGRAMINFO                       = 0x0401; // getCurrentProgramInfo
    public static final int LOGID_FUNC_TUNERCALLBACKADAPTER_ISANTENNACONNECTED                          = 0x0402; // isAntennaConnected
    public static final int LOGID_FUNC_TUNERCALLBACKADAPTER_ONCURRENTPROGRAMINFOCHANGED                 = 0x0403; // onCurrentProgramInfoChanged
    public static final int LOGID_FUNC_TUNERCALLBACKADAPTER_ONANTENNASTATECHANGE                        = 0x0404; // onAntennaStateChange
    public static final int LOGID_FUNC_TUNERCALLBACKADAPTER_ONSTATIONLISTUPDATED                        = 0x0405; // onStationListUpdated
    public static final int LOGID_FUNC_TUNERCALLBACKADAPTER_ONSTATIONLISTUPDATEDITEM                    = 0x0406; // onStationListUpdatedItem
    public static final int LOGID_FUNC_TUNERCALLBACKADAPTER_ONSERVICECHANGED                            = 0x0407; // onServiceChanged
    public static final int LOGID_FUNC_TUNERCALLBACKADAPTER_ONSCANPROGRESS                              = 0x0408; // onScanProgress
    public static final int LOGID_FUNC_TUNERCALLBACKADAPTER_ONTUNERSTATECHANGED                         = 0x0409; // onTunerStateChanged
    public static final int LOGID_FUNC_TUNERCALLBACKADAPTER_ONFAILEDSERVICECHANGED                      = 0x040A; // onFailedServiceChanged
    public static final int LOGID_FUNC_TUNERCALLBACKADAPTER_ONERROR                                     = 0x040B; // onError
    public static final int LOGID_FUNC_TUNERCALLBACKADAPTER_ONCURRENTEPGCHANGED                         = 0x040C; // onCurrentEpgChanged
    public static final int LOGID_FUNC_TUNERCALLBACKADAPTER_ONSTATIONLISTNORECEIVED                     = 0x040D; // onStationListNoReceived

    /* TunerDiagAdapter */
    public static final int LOGID_FUNC_TUNERDIAGADAPTER_CLOSE                                           = 0x0700; // TunerDiagAdapter.close
    public static final int LOGID_FUNC_TUNERDIAGADAPTER_ISCLOSED                                        = 0x0701; // isClosed
    public static final int LOGID_FUNC_TUNERDIAGADAPTER_STARTDIAGENGINEERINGMODE                        = 0x0702; // startDiagEngineeringMode
    public static final int LOGID_FUNC_TUNERDIAGADAPTER_ENDDIAGENGINEERINGMODE                          = 0x0703; // endDiagEngineeringMode
    public static final int LOGID_FUNC_TUNERDIAGADAPTER_GETSIGNALQUALITYFM                              = 0x0704; // getSignalQualityFm
    public static final int LOGID_FUNC_TUNERDIAGADAPTER_GETSIGNALQUALITYAM                              = 0x0705; // getSignalQualityAm
    public static final int LOGID_FUNC_TUNERDIAGADAPTER_GETANTENNASTATUS                                = 0x0706; // getAntennaStatus
    public static final int LOGID_FUNC_TUNERDIAGADAPTER_GETRADIOHISTORICALDATA                          = 0x0707; // getRadioHistoricalData
    public static final int LOGID_FUNC_TUNERDIAGADAPTER_TUNE                                            = 0x0708; // diag.tune
    public static final int LOGID_FUNC_TUNERDIAGADAPTER_SEEK                                            = 0x0709; // diag.seek
    public static final int LOGID_FUNC_TUNERDIAGADAPTER_STEP                                            = 0x070A; // diag.step
    public static final int LOGID_FUNC_TUNERDIAGADAPTER_CANCELSEEK                                      = 0x070B; // diag.cancel for seek
    public static final int LOGID_FUNC_TUNERDIAGADAPTER_STOPSEEK                                        = 0x070C; // diag.stop for seek
    public static final int LOGID_FUNC_TUNERDIAGADAPTER_CANCELSTEP                                      = 0x070D; // diag.cancel for step
    public static final int LOGID_FUNC_TUNERDIAGADAPTER_STOPSTEP                                        = 0x070E; // diag.stop for step
    public static final int LOGID_FUNC_TUNERDIAGADAPTER_SETBAND                                         = 0x070F; // diag.setBand
    public static final int LOGID_FUNC_TUNERDIAGADAPTER_GETPROGRAMINFORMATION                           = 0x0710; // getProgramInformation
    public static final int LOGID_FUNC_TUNERDIAGADAPTER_WRITEDEVICE                                     = 0x0711; // writeDevice
    public static final int LOGID_FUNC_TUNERDIAGADAPTER_READDEVICE                                      = 0x0712; // readDevice
    public static final int LOGID_FUNC_TUNERDIAGADAPTER_GETSIGNALQUALITYDAB                             = 0x0713; // getSignalQualityDab
    public static final int LOGID_FUNC_TUNERDIAGADAPTER_GETTUNERUSESTATE                                = 0x0714; // getTunerUseState
    public static final int LOGID_FUNC_TUNERDIAGADAPTER_GETVENDORSTATUS                                 = 0x0715; // getVendorStatus

    /* TunerDiagCallbackAdapter */
    public static final int LOGID_FUNC_TUNERDIAGCALLBACKADAPTER_CLOSE                                   = 0x0800; // TunerDiagCallbackAdapter.close
    public static final int LOGID_FUNC_TUNERDIAGCALLBACKADAPTER_ONCURRENTPROGRAMINFOCHANGED             = 0x0801; // diag.onCurrentProgramInfoChanged
    public static final int LOGID_FUNC_TUNERDIAGCALLBACKADAPTER_ONTUNERSTATECHANGED                     = 0x0802; // diag.onTunerStateChanged
    public static final int LOGID_FUNC_TUNERDIAGCALLBACKADAPTER_ONTUNERUSESTATECHANGED                  = 0x0803; // diag.onTunerUseStateChanged
    public static final int LOGID_FUNC_TUNERDIAGCALLBACKADAPTER_ONVENDORSTATUSCHANGED                   = 0x0804; // diag.onVendorStatusChanged

    // --------------------------------------------------------------------------------
    // 以下BroadcastRadioServiceの定義
    // --------------------------------------------------------------------------------

    /* BroadcastRadioService */
    public static final int LOGID_FUNC_BROADCASTRADIOSERVICE_ONCREATE                                   = 0x1000; // onCreate
    public static final int LOGID_FUNC_BROADCASTRADIOSERVICE_ONBIND                                     = 0x1001; // onBind
    public static final int LOGID_FUNC_BROADCASTRADIOSERVICE_ONSTARTCOMMAND                             = 0x1002; // onStartCommand
    public static final int LOGID_FUNC_BROADCASTRADIOSERVICE_ENFORCEPOLICYACCESS                        = 0x1003; // enforcePolicyAccess
    public static final int LOGID_FUNC_BROADCASTRADIOSERVICE_GETPROPERTIES                              = 0x1004; // getProperties
    public static final int LOGID_FUNC_BROADCASTRADIOSERVICE_OPENSESSION                                = 0x1005; // openSession
    public static final int LOGID_FUNC_BROADCASTRADIOSERVICE_OPENDIAGSESSION                            = 0x1006; // openDiagSession
    public static final int LOGID_FUNC_BROADCASTRADIOSERVICE_FACTORYRESET                               = 0x1007; // factoryReset
    public static final int LOGID_FUNC_BROADCASTRADIOSERVICE_SETANNOUNCEMENTLISTENER                    = 0x1008; // setAnnouncementListener
    public static final int LOGID_FUNC_BROADCASTRADIOSERVICE_GETANNOUNCEMENTTYPE                        = 0x1009; // getAnnouncementType
    public static final int LOGID_FUNC_BROADCASTRADIOSERVICE_ONDESTROY                                  = 0x100A; // onDestroy
    public static final int LOGID_FUNC_BROADCASTRADIOSERVICE_ONSERVICECONNECTED                         = 0x100B; // onServiceConnected
    public static final int LOGID_FUNC_BROADCASTRADIOSERVICE_ONSERVICEDISCONNECTED                      = 0x100C; // onServiceDisconnected
    public static final int LOGID_FUNC_BROADCASTRADIOSERVICE_SERVICEBIND                                = 0x100D; // service bind for ExtendedServiceManager
    public static final int LOGID_FUNC_BROADCASTRADIOSERVICE_NOTIFYSTARTCOMPLETE                        = 0x100E; // nortify start Complete
    public static final int LOGID_FUNC_BROADCASTRADIOSERVICE_SETBROADCASTPROPERTIES                     = 0x100F; // setBroadcastProperties
    public static final int LOGID_FUNC_BROADCASTRADIOSERVICE_SETTUNERPROPERTIES                         = 0x1010; // setTunerProperties
    public static final int LOGID_FUNC_BROADCASTRADIOSERVICE_ONAPPSTART                                 = 0x1011; // onAppStart
    public static final int LOGID_FUNC_BROADCASTRADIOSERVICE_ONAPPSTOP                                  = 0x1012; // onAppStop
    public static final int LOGID_FUNC_BROADCASTRADIOSERVICE_ONAPPRESTART                               = 0x1013; // onAppRestart
    public static final int LOGID_FUNC_BROADCASTRADIOSERVICE_ONAPPRESUME                                = 0x1014; // onAppResume
    public static final int LOGID_FUNC_BROADCASTRADIOSERVICE_RESTART                                    = 0x1015; // restart

    // --------------------------------------------------------------------------------
    // 以下MelcoHal Portingの定義
    // --------------------------------------------------------------------------------

    /* BroadcastRadioService(HAL) */
    public static final int LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_LOADRADIOTUNERMODULES                  = 0x2000; // loadRadioTunerModules
    public static final int LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_HASRADIOTUNERMODULE                    = 0x2001; // hasRadioTunerModule
    public static final int LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_OPENSESSION                            = 0x2002; // openSession
    public static final int LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_OPENDIAGSESSION                        = 0x2003; // openDiagSession
    public static final int LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_FACTORYRESET                           = 0x2004; // factoryReset
    public static final int LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_SETANNOUNCEMENTLISTENER                = 0x2005; // setAnnouncementListener
    public static final int LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_GETANNOUNCEMENTTYPE                    = 0x2006; // getAnnouncementType
    public static final int LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_SETBROADCASTPROPERTIES                 = 0x2007; // setBroadcastProperties
    public static final int LOGID_FUNC_HAL_BROADCASTRADIOSERVICE_SETTUNERPROPERTIES                     = 0x2008; // setTunerProperties

    /* RadioAnnouncementTranspor */
    public static final int LOGID_FUNC_HAL_RADIOANNOUNCEMENTTRANSPORTER_ONANNOUNCEMENTUPDATED           = 0x2100; // onAnnouncementUpdated
    public static final int LOGID_FUNC_HAL_RADIOANNOUNCEMENTTRANSPORTER_WATCHRADIOTUNERMODULE           = 0x2101; // watchRadioTunerModule
    public static final int LOGID_FUNC_HAL_RADIOANNOUNCEMENTTRANSPORTER_CLOSE                           = 0x2102; // close
    public static final int LOGID_FUNC_HAL_RADIOANNOUNCEMENTTRANSPORTER_BINDERDIED                      = 0x2103; // binderDied
    public static final int LOGID_FUNC_HAL_RADIOANNOUNCEMENTTRANSPORTER_CONSTRUCTOR                     = 0x2104; // Constructor
    public static final int LOGID_FUNC_HAL_RADIOANNOUNCEMENTTRANSPORTER_WATCHER_ONANNOUNCEMENTUPDATED   = 0x2110; // onAnnouncementUpdatedForWatcher
    public static final int LOGID_FUNC_HAL_RADIOANNOUNCEMENTTRANSPORTER_WATCHER_SETCLOSEHANDLE          = 0x2111; // setCloseHandleForWatcher
    public static final int LOGID_FUNC_HAL_RADIOANNOUNCEMENTTRANSPORTER_WATCHER_CLOSE                   = 0x2112; // closeForWatcher

    /* RadioTunerModule */
    public static final int LOGID_FUNC_HAL_RADIOTUNERMODULE_TRYLOADINGRADIOTUNERMODULE                  = 0x2200; // tryLoadingRadioTunerModule
    public static final int LOGID_FUNC_HAL_RADIOTUNERMODULE_OPENSESSION                                 = 0x2201; // RadioTunerModule.openSession
    public static final int LOGID_FUNC_HAL_RADIOTUNERMODULE_OPENDIAGSESSION                             = 0x2202; // RadioTunerModule.openDiagSession
    public static final int LOGID_FUNC_HAL_RADIOTUNERMODULE_FACTORYRESET                                = 0x2203; // RadioTunerModule.factoryReset
    public static final int LOGID_FUNC_HAL_RADIOTUNERMODULE_REGISTERANNOUNCEMENTLISTENER                = 0x2204; // RadioTunerModule.registerAnnouncementListener
    public static final int LOGID_FUNC_HAL_RADIOTUNERMODULE_ONLISTUPDATED                               = 0x2205; // RadioTunerModule.onListUpdated
    public static final int LOGID_FUNC_HAL_RADIOTUNERMODULE_CLOSE                                       = 0x2206; // RadioTunerModule.close
    public static final int LOGID_FUNC_HAL_RADIOTUNERMODULE_GETANNOUNCEMENTTYPE                         = 0x2207; // RadioTunerModule.getAnnouncementType
    public static final int LOGID_FUNC_HAL_RADIOTUNERMODULE_GETIMAGE                                    = 0x2208; // RadioTunerModule.getImage
    public static final int LOGID_FUNC_HAL_RADIOTUNERMODULE_RESULT_GETANNOUNCEMENTTYPE                  = 0x2209; // Result for RadioTunerModule.getAnnouncementType
    public static final int LOGID_FUNC_HAL_RADIOTUNERMODULE_RESULT_GETIMAGE                             = 0x220A; // Result for RadioTunerModule.getImage
    public static final int LOGID_FUNC_HAL_RADIOTUNERMODULE_SETBROADCASTPROPERTIES                      = 0x220B; // RadioTunerModule.setBroadcastProperties
    public static final int LOGID_FUNC_HAL_RADIOTUNERMODULE_SETTUNERPROPERTIES                          = 0x220C; // RadioTunerModule.setTunerProperties

    /* Tuner */
    public static final int LOGID_FUNC_HAL_TUNER_CLOSE                                                  = 0x2300; // close
    public static final int LOGID_FUNC_HAL_TUNER_SETAMFMREGIONCONFIG                                    = 0x2301; // setAmFmRegionConfig
    public static final int LOGID_FUNC_HAL_TUNER_SETDABREGIONCONFIG                                     = 0x2302; // setDabRegionConfig
    public static final int LOGID_FUNC_HAL_TUNER_ISCLOSED                                               = 0x2303; // isClosed
    public static final int LOGID_FUNC_HAL_TUNER_STEP                                                   = 0x2304; // step
    public static final int LOGID_FUNC_HAL_TUNER_SCAN                                                   = 0x2305; // scan
    public static final int LOGID_FUNC_HAL_TUNER_SEEK                                                   = 0x2306; // seek
    public static final int LOGID_FUNC_HAL_TUNER_TUNE                                                   = 0x2307; // tune for frequency
    public static final int LOGID_FUNC_HAL_TUNER_TUNEINTERRUPTANNOUNCEMENT                              = 0x2308; // tune for InterruptAnnouncement
    public static final int LOGID_FUNC_HAL_TUNER_CANCEL                                                 = 0x2309; // cancel
    public static final int LOGID_FUNC_HAL_TUNER_CANCELANNOUNCEMENT                                     = 0x230A; // cancel for Announcement
    public static final int LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION                                  = 0x230B; // getProgramInformation
    public static final int LOGID_FUNC_HAL_TUNER_GETSTATIONLOGOIMAGE                                    = 0x230C; // getStationLogoImage
    public static final int LOGID_FUNC_HAL_TUNER_GETALBUMARTIMAGE                                       = 0x230D; // getAlbumArtImage
    public static final int LOGID_FUNC_HAL_TUNER_GETSTATIONLIST                                         = 0x230E; // getStationList
    public static final int LOGID_FUNC_HAL_TUNER_GETCONFIGFLG                                           = 0x230F; // getConfig
    public static final int LOGID_FUNC_HAL_TUNER_SETCONFIGFLG                                           = 0x2310; // setConfig
    public static final int LOGID_FUNC_HAL_TUNER_SETBAND                                                = 0x2311; // setBand
    public static final int LOGID_FUNC_HAL_TUNER_SETMETADATAFILTER                                      = 0x2312; // setMetaDataFilter
    public static final int LOGID_FUNC_HAL_TUNER_CHECKCLOSED                                            = 0x2313; // checkClosed
    public static final int LOGID_FUNC_HAL_TUNER_SETAF                                                  = 0x2314; // setAf
    public static final int LOGID_FUNC_HAL_TUNER_SETSERVICELINK                                         = 0x2315; // setServiceLink
    public static final int LOGID_FUNC_HAL_TUNER_RESULT_GETSTATIONLIST                                  = 0x2316; // Result for getStationList
    public static final int LOGID_FUNC_HAL_TUNER_RESULT_GETCONFIGFLG                                    = 0x2317; // Result for getConfig
    public static final int LOGID_FUNC_HAL_TUNER_RESULT_SETCONFIGFLG                                    = 0x2318; // Result for setConfig
    public static final int LOGID_FUNC_HAL_TUNER_SETPHASEDIVERSITY                                      = 0x2319; // setPhaseDiversity
    public static final int LOGID_FUNC_HAL_TUNER_GETLINKPROGRAMINFORMATION                              = 0x231A; // getLinkProgramInformation
    public static final int LOGID_FUNC_HAL_TUNER_GETLINKPROGRAMLIST                                     = 0x231B; // getLinkProgramList
    public static final int LOGID_FUNC_HAL_TUNER_RESULT_GETLINKPROGRAMINFORMATION                       = 0x231C; // Result for getLinkProgramInformation
    public static final int LOGID_FUNC_HAL_TUNER_RESULT_GETLINKPROGRAMLIST                              = 0x231D; // Result for getLinkProgramList
    public static final int LOGID_FUNC_HAL_TUNER_SENDERRORSTATUS                                        = 0x231E; // sendErrorStatus
    public static final int LOGID_FUNC_HAL_TUNER_INITIALIZE                                             = 0x231F; // initialize
    public static final int LOGID_FUNC_HAL_TUNER_SERVICEDIED                                            = 0x2320; // serviceDied
    public static final int LOGID_FUNC_HAL_TUNER_GETCURRENTEPGLIST                                      = 0x2321; // getCurrentEpgList
    public static final int LOGID_FUNC_HAL_TUNER_RESULT_GETCURRENTEPGLIST                               = 0x2322; // Result for getCurrentEpgList

    /* TunerCallback */
    public static final int LOGID_FUNC_HAL_TUNERCALLBACK_ONTUNEFAILED                                   = 0x2400; // onTuneFailed
    public static final int LOGID_FUNC_HAL_TUNERCALLBACK_ONCURRENTPROGRAMINFOCHANGED                    = 0x2401; // onCurrentProgramInfoChanged
    public static final int LOGID_FUNC_HAL_TUNERCALLBACK_ONPROGRAMLISTUPDATED                           = 0x2402; // onProgramListUpdated
    public static final int LOGID_FUNC_HAL_TUNERCALLBACK_ONANTENNASTATECHANGE                           = 0x2403; // onAntennaStateChange
    public static final int LOGID_FUNC_HAL_TUNERCALLBACK_ONSCANPROGRESS                                 = 0x2404; // onScanProgress
    public static final int LOGID_FUNC_HAL_TUNERCALLBACK_ONTUNERSTATECHANGED                            = 0x2405; // onTunerStateChanged
    public static final int LOGID_FUNC_HAL_TUNERCALLBACK_ONAFSWITCH                                     = 0x2406; // onAfSwitch
    public static final int LOGID_FUNC_HAL_TUNERCALLBACK_DISPATCH                                       = 0x2407; // dispatch
    public static final int LOGID_FUNC_HAL_TUNERCALLBACK_ONERROR                                        = 0x2408; // onError
    public static final int LOGID_FUNC_HAL_TUNERCALLBACK_ONCURRETEPGCHANGED                             = 0x2409; // onCurrentEpgChanged

    /* TunerDiag */
    public static final int LOGID_FUNC_HAL_TUNERDIAG_CLOSE                                              = 0x2500; // close
    public static final int LOGID_FUNC_HAL_TUNERDIAG_ISCLOSED                                           = 0x2501; // isClosed
    public static final int LOGID_FUNC_HAL_TUNERDIAG_STARTDIAGENGINEERINGMODE                           = 0x2502; // startDiagEngineeringMode
    public static final int LOGID_FUNC_HAL_TUNERDIAG_ENDDIAGENGINEERINGMODE                             = 0x2503; // endDiagEngineeringMode
    public static final int LOGID_FUNC_HAL_TUNERDIAG_GETSIGNALQUALITYFM                                 = 0x2504; // getSignalQualityFm
    public static final int LOGID_FUNC_HAL_TUNERDIAG_GETSIGNALQUALITYAM                                 = 0x2505; // getSignalQualityAm
    public static final int LOGID_FUNC_HAL_TUNERDIAG_GETANTENNASTATUS                                   = 0x2506; // getAntennaStatus
    public static final int LOGID_FUNC_HAL_TUNERDIAG_GETRADIOHISTORICALDATA                             = 0x2507; // getRadioHistoricalData
    public static final int LOGID_FUNC_HAL_TUNERDIAG_TUNE                                               = 0x2508; // diag.tune
    public static final int LOGID_FUNC_HAL_TUNERDIAG_SEEK                                               = 0x2509; // diag.seek
    public static final int LOGID_FUNC_HAL_TUNERDIAG_STEP                                               = 0x250A; // diag.step
    public static final int LOGID_FUNC_HAL_TUNERDIAG_CANCEL                                             = 0x250B; // diag.cancel
    public static final int LOGID_FUNC_HAL_TUNERDIAG_SETBAND                                            = 0x250C; // diag.setBand
    public static final int LOGID_FUNC_HAL_TUNERDIAG_GETPROGRAMINFORMATION                              = 0x250D; // diag.getProgramInformation
    public static final int LOGID_FUNC_HAL_TUNERDIAG_WRITEDEVICE                                        = 0x250E; // writeDevice
    public static final int LOGID_FUNC_HAL_TUNERDIAG_READDEVICE                                         = 0x250F; // readDevice
    public static final int LOGID_FUNC_HAL_TUNERDIAG_CHECKNOTUSEDDIAGMODE                               = 0x2510; // checkNotUsedDiagMode
    public static final int LOGID_FUNC_HAL_TUNERDIAG_CHECKUSEDDIAGMODE                                  = 0x2511; // checkUsedDiagMode
    public static final int LOGID_FUNC_HAL_TUNERDIAG_CHECKCLOSED                                        = 0x2512; // checkClosed
    public static final int LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETSIGNALQUALITYFM                          = 0x2513; // Result for getSignalQualityFm
    public static final int LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETSIGNALQUALITYAM                          = 0x2514; // Result for getSignalQualityAm
    public static final int LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETANTENNASTATUS                            = 0x2515; // Result for getAntennaStatus
    public static final int LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETRADIOHISTORICALDATA                      = 0x2516; // Result for getRadioHistoricalData
    public static final int LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETPROGRAMINFORMATION                       = 0x2517; // Result for getProgramInformation
    public static final int LOGID_FUNC_HAL_TUNERDIAG_RESULT_READDEVICE                                  = 0x2518; // Result for readDevice
    public static final int LOGID_FUNC_HAL_TUNERDIAG_GETSIGNALQUALITYDAB                                = 0x2519; // getSignalQualityDab
    public static final int LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETSIGNALQUALITYDAB                         = 0x251A; // Result for getSignalQualityDab
    public static final int LOGID_FUNC_HAL_TUNERDIAG_GETTUNERUSESTATE                                   = 0x251B; // getTunerUseState
    public static final int LOGID_FUNC_HAL_TUNERDIAG_RESULT_GETTUNERUSESTATE                            = 0x251C; // Result for getTunerUseState
    public static final int LOGID_FUNC_HAL_TUNERDIAG_GETVENDORSTATUS                                    = 0x251D; // getVendorStatus

    /* TunerDiagCallback */
    public static final int LOGID_FUNC_HAL_TUNERDIAGCALLBACK_CURRENTPROGRAMINFOCHANGEDFORDIAG           = 0x2600; // onCurrentProgramInfoChangedForDiag
    public static final int LOGID_FUNC_HAL_TUNERDIAGCALLBACK_DISPATCH                                   = 0x2601; // dispatchForDiag
    public static final int LOGID_FUNC_HAL_TUNERDIAGCALLBACK_ONTUNERSTATECHANGEDFORDIAG                 = 0x2602; // onTunerStateChangedForDiag
    public static final int LOGID_FUNC_HAL_TUNERDIAGCALLBACK_ONTUNERUSESTATECHANGEDFORDIAG              = 0x2603; // onTunerUseStateChangedForDiag
    public static final int LOGID_FUNC_HAL_TUNERDIAGCALLBACK_ONVENDORSTATUSCHANGEDFORDIAG               = 0x2604; // onVendorStatusChangedForDiag

    // --------------------------------------------------------------------------------
    // 以下Extended Frameworkの定義
    // --------------------------------------------------------------------------------

    /* Extended Framework */
    public static final int LOGID_FUNC_EXTENDEDSERVICEMANAGER_GETINSTANCE                               = 0x8000; // ExtendedServiceManager.getInstance
    public static final int LOGID_FUNC_EXTENDEDSERVICEMANAGER_BINDSERVICE                               = 0x8001; // ExtendedServiceManager.bindService
    public static final int LOGID_FUNC_EXTENDEDSERVICEMANAGER_UNBINDSERVICE                             = 0x8002; // ExtendedServiceManager.unbindService
    public static final int LOGID_FUNC_EXTENDEDSERVICEMANAGER_ONSERVICECONNECTED                        = 0x8003; // ExtendedServiceManager.onServiceConnected
    public static final int LOGID_FUNC_EXTENDEDSERVICEMANAGER_ONSERVICEDISCONNECTED                     = 0x8004; // ExtendedServiceManager.onServiceDisconnected
    public static final int LOGID_FUNC_EXTENDEDSERVICEMANAGER_GETSERVICE                                = 0x8005; // ExtendedServiceManager.getService
    public static final int LOGID_FUNC_VEHICLEPOWERMANAGER_SETMANAGER                                   = 0x8006; // VehiclePowerManager.setManager
    public static final int LOGID_FUNC_VEHICLEPOWERMANAGER_STARTCOMPLETE                                = 0x8007; // VehiclePowerManager.startComplete
    public static final int LOGID_FUNC_VEHICLEPOWERMANAGER_STOPCOMPLETE                                 = 0x8008; // VehiclePowerManager.stopComplete
    public static final int LOGID_FUNC_VEHICLEPOWERMANAGER_RESTARTCOMPLETE                              = 0x8009; // VehiclePowerManager.restartComplete
    public static final int LOGID_FUNC_VEHICLEPOWERMANAGER_RESUMECOMPLETE                               = 0x800A; // VehiclePowerManager.resumeComplete
    public static final int LOGID_FUNC_VEHICLEPOWERMANAGER_GETINSTANCE                                  = 0x800B; // VehiclePowerManager.getInstance
    public static final int LOGID_FUNC_VEHICLEPOWERMANAGER_SUBSCRIBE                                    = 0x800C; // VehiclePowerManager.subscribe
    public static final int LOGID_FUNC_VEHICLEPOWERMANAGER_ONAPPSTART                                   = 0x800D; // VehiclePowerManager.onAppStart
    public static final int LOGID_FUNC_VEHICLEPOWERMANAGER_ONAPPRESTART                                 = 0x800E; // VehiclePowerManager.onAppRestart
    public static final int LOGID_FUNC_VEHICLEPOWERMANAGER_ONAPPSTOP                                    = 0x800F; // VehiclePowerManager.onAppStop
    public static final int LOGID_FUNC_VEHICLEPOWERMANAGER_ONAPPRESUME                                  = 0x8010; // VehiclePowerManager.onAppResume
    public static final int LOGID_FUNC_LOGODOGMANAGER_INITIALIZE                                        = 0x8011; // LogDogManager.Initialize
    public static final int LOGID_FUNC_LOGODOGMANAGER_ONCREATE                                          = 0x8012; // LogDogManager.onCreate
    public static final int LOGID_FUNC_LOGODOGMANAGER_ONBIND                                            = 0x8013; // LogDogManager.onBind
    public static final int LOGID_FUNC_LOGODOGMANAGER_ONSTARTCOMMAND                                    = 0x8014; // LogDogManager.onStartCommand
    public static final int LOGID_FUNC_LOGODOGMANAGER_ONDESTROY                                         = 0x8015; // LogDogManager.onDestroy
    public static final int LOGID_FUNC_LOGODOGMANAGER_ONSERVICECONNECTED                                = 0x8016; // LogDogManager.onServiceConnected
    public static final int LOGID_FUNC_LOGODOGMANAGER_ONSERVICEDISCONNECTED                             = 0x8017; // LogDogManager.onServiceDisconnected
    public static final int LOGID_FUNC_HIDLSERVICEMANAGER_GETINSTANCE                                   = 0x8018; // HidlServiceManager.getInstance
    public static final int LOGID_FUNC_HIDLSERVICEMANAGER_SUBSCRIBE                                     = 0x8019; // HidlServiceManager.subscribe
    public static final int LOGID_FUNC_HIDLSERVICEMANAGER_ONREGISTRATION                                = 0x801A; // HidlServiceManager.onRegistration

    /** Constructor */
    private LogConstId() {
    }
}
