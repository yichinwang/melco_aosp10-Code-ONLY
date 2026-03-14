/* COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED */

#include "MelcoBroadcastRadio.h"
#include "hal_oscPub.h"

#include "DABReqGetImage.h"
#include "ReqRegisterAnnouncementListener.h"
#include "ReqFactoryReset.h"
#include "ReqGetProperties.h"
#include "ReqGetAmFmRegionConfig.h"
#include "ReqgetAnnouncementType.h"
#include "TunerReqCpuComInit.h"
#include "RadioHALCyclicLog.h"
#include "RadioHALLog.h"
#include "RadioAreaConfig.h"
#include "VariantInformation.h"
#include "RegisterTunerDiag.h"
#include "RegisterTunerSession.h"
#include "DABReqGetDabRegionConfig.h"
#include "ReqGetBroadcastProperties.h"
#include "ReqGetTunerProperties.h"
#include "SdrCallbackCommon.h"
#include "SdrCoreReqCyclicLog.h"
#ifdef RADIOHAL_DEBUG_FUNC
#include "DebugFunction.h"
#endif

#include <pthread.h>

namespace android {
namespace hardware {
namespace broadcastradio {
namespace melco {
namespace V1_0 {
namespace implementation {

MelcoBroadcastRadio::MelcoBroadcastRadio()
{
	// RadioHAL_OSC init
	hal_oscInit();

	// Log create
	mpRadioLog = new RadioLog();
	mpRadioCyclicLog = new RadioCyclicLog();

	// Register callback function to AreaConfig
	RadioAreaConfig::RegisterCallback();

#ifndef PROXI_DEVICEREP_SUPPORT
	// vehicleConfig create
	bool dABTunerFlag = false;
	bool dualTunerFlag = false;
	bool fm2Presence = false;

	mpRadioVehicleConfig = new RadioVehicleConfig();
	if( mpRadioVehicleConfig != nullptr) {
		// read PROXI
		mpRadioVehicleConfig->readProxi();
		// Get FM2Presence
		uint8_t fm2 = mpRadioVehicleConfig->getFM2Presence();
		if( fm2 == 1U) {
			dualTunerFlag = true;
			fm2Presence = true;
		} else {
			dualTunerFlag = false;
			fm2Presence = false;
		}
		// Get DABPresence
		uint8_t dab = mpRadioVehicleConfig->getDABPresence();
		if( dab == 1U) {
			dABTunerFlag = true;
		} else {
			dABTunerFlag = false;
		}
	} else {
		dualTunerFlag = false;
		dABTunerFlag = false;
		fm2Presence = false;
	}
#ifndef VC_SUPPORT
# if 0 // Vehicle Config非対応かつSPIデバイスファイル有無確認処理無効時に使用
	const T_MARKET_CONF& marketConf = AreaConfig::GetMarketConf();
	// Set FM SubTuner flag		
	dualTunerFlag = marketConf.bFMBackTunerFlag;
	// Set DABTuner flag
	dABTunerFlag  = marketConf.bDABTunerFlag;
# endif

	RadioHALLog::DLOG_RADIO_SERIAL_DEBUG("MelcoBroadcastRadio::%s\n", __func__ );

	dABTunerFlag = VariantInformation::checkDABtuner();
	RadioHALLog::DLOG_RADIO_SERIAL_DEBUG("MelcoBroadcastRadio::%s"
		" DAB tuner exist:%s\n", __func__, dABTunerFlag ? "true" : "false");
	dualTunerFlag = dABTunerFlag;
	fm2Presence = dABTunerFlag;

#endif	// VC_SUPPORT
#endif  //PROXI_DEVICEREP_SUPPORT
	
	// RadioThread create
	mResponse = new Response();
	mForeConrol = new ForeControl();
	mBackConrol = new BackControl();
	mTunerCtrlSend = new TunerCtrlSend();
	mTunerCtrlRcv = new TunerCtrlRcv();

	// RadioThread create for DAB
	mpForeConrolDAB = new ForeControlDAB();
	mpBackControlDAB = new BackControlDAB();
	mpDABTunerCtrlSend = new DABTunerCtrlSend();
	mpDABTunerCtrlRcv = new DABTunerCtrlRcv();
	mpDABTunerTransceiver = new DABTunerTransceiver();
	mpSdrCoreControl = new SdrCoreControl();
	mpDecodeControl = new DecodeControl();
	mFMStreamInput = new FMStreamInput();
	
	if( (mResponse == nullptr) || (mForeConrol == nullptr) || (mBackConrol == nullptr) ||
		(mTunerCtrlSend == nullptr) || (mTunerCtrlRcv == nullptr) || (mpForeConrolDAB == nullptr) ||
		(mpBackControlDAB == nullptr) || (mpDABTunerCtrlSend == nullptr) || (mpDABTunerCtrlRcv == nullptr) ||
		(mpDABTunerTransceiver == nullptr) || (mpSdrCoreControl == nullptr) || (mpDecodeControl == nullptr) ||
		(mFMStreamInput == nullptr)) {
		if( mResponse != nullptr) { delete mResponse; }
		if( mForeConrol != nullptr) { delete mForeConrol; }
		if( mBackConrol != nullptr) { delete mResponse; }
		if( mTunerCtrlSend != nullptr) { delete mTunerCtrlSend; }
		if( mpForeConrolDAB != nullptr) { delete mpForeConrolDAB; }
		if( mpBackControlDAB != nullptr) { delete mpBackControlDAB; }
		if( mpDABTunerCtrlSend != nullptr) { delete mpDABTunerCtrlSend; }
		if( mpDABTunerCtrlRcv != nullptr) { delete mpDABTunerCtrlRcv; }
		if( mpDABTunerTransceiver != nullptr) { delete mpDABTunerTransceiver; }
		if( mpSdrCoreControl != nullptr) { delete mpSdrCoreControl; }
		if( mpDecodeControl != nullptr) { delete mpDecodeControl; }
		if( mFMStreamInput != nullptr) { delete mFMStreamInput; }
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoBroadcastRadio::%s thread create error\n", __func__ );
	} else {

#ifdef UNITTEST_BROADCASTRADIO_MELCO
#else
		// set thread instance
		mForeConrol->setTunSendIns(mTunerCtrlSend);
		mForeConrol->setBackCtrlIns(mBackConrol);
		mForeConrol->setResponseIns(mResponse);
		mForeConrol->setForeControlDABIns(mpForeConrolDAB);
		mBackConrol->setForeCtrlIns(mForeConrol);
		mTunerCtrlRcv->setForeControlIns(mForeConrol);
		mTunerCtrlRcv->setBackControlIns(mBackConrol);
		mTunerCtrlSend->setTunerCtrlRcvIns(mTunerCtrlRcv);
		// set thread instance for DAB
		mpForeConrolDAB->setBackControlDABIns(mpBackControlDAB);
		mpForeConrolDAB->setDABTunerCtrlSendIns(mpDABTunerCtrlSend);
		mpForeConrolDAB->setDABTunerTransceiverIns(mpDABTunerTransceiver);
		mpForeConrolDAB->setSdrCoreControlIns(mpSdrCoreControl);
		mpForeConrolDAB->setDecodeControlIns(mpDecodeControl);
		mpForeConrolDAB->setForeControlIns(mForeConrol);
		mpForeConrolDAB->setFMStreamIns(mFMStreamInput);
		mpBackControlDAB->setDABTunerCtrlSendIns(mpDABTunerCtrlSend);
		mpBackControlDAB->setResponseIns(mResponse);
		mpBackControlDAB->setForeControlDABIns(mpForeConrolDAB);
		mpBackControlDAB->setSdrCoreControlIns(mpSdrCoreControl);
		mpBackControlDAB->setDecodeControlIns(mpDecodeControl);
		mpDABTunerCtrlRcv->setForeControlIns(mpForeConrolDAB);
		mpDABTunerCtrlRcv->setBackControlIns(mpBackControlDAB);
		mpDABTunerCtrlSend->setForeControlIns(mpForeConrolDAB);
		mpDABTunerTransceiver->setDABTunerCtrlRcvIns(mpDABTunerCtrlRcv);
		mpSdrCoreControl->setBackControlDABIns(mpBackControlDAB);
		mpSdrCoreControl->setForeControlDABIns(mpForeConrolDAB);
		mpSdrCoreControl->setDecodeControlIns(mpDecodeControl);
		mpDecodeControl->setForeControlDABIns(mpForeConrolDAB);
		mpDecodeControl->setSdrCoreControlIns(mpSdrCoreControl);
		mFMStreamInput->setForeControlDABIns(mpForeConrolDAB);
		mFMStreamInput->setDecodeControlIns(mpDecodeControl);

		SdrCallbackCommon::setSdrCoreControlIns(mpSdrCoreControl);
#endif // UNITTEST_BROADCASTRADIO_MELCO
		// SDRCore CyclicLog Activation
		SdrCoreReqCyclicLog* sdrReqCyclic = new SdrCoreReqCyclicLog();
		sdrReqCyclic->doAction(mpSdrCoreControl);
		delete sdrReqCyclic;
		sdrReqCyclic = nullptr;


#ifndef PROXI_DEVICEREP_SUPPORT
		// Set FM2Preset,DABPresent
		mForeConrol->setDABTunerFlag(dABTunerFlag);
		mForeConrol->setDualTunerFlag(dualTunerFlag);
		mForeConrol->setFM2PresenceFlag(fm2Presence);
#endif //#ifndef PROXI_DEVICEREP_SUPPORT

#ifdef RADIOHAL_USER_DEBUG
		const bool isUserdebug = true;
#else
		const bool isUserdebug = false;
#endif // RADIOHAL_USER_DEBUG
		mResponse->setUserDebugFlag(isUserdebug);

#ifdef DABEPG_SUPPORT
		const bool isEPGSupport = true;
#else
		const bool isEPGSupport = false;
#endif // DABEPG_SUPPORT
		mpForeConrolDAB->setEPGSupportFlag(isEPGSupport);
		
#ifdef SDR_TUNING_TOOL_SUPPORT
		mpSdrCoreControl->enableSDRTool(true);
#endif // SDR_TUNING_TOOL_SUPPORT


		// Create RadioCpuCommandSender
		mpRadioCpuCommandSender = new RadioCpuCommandSender();
		if( nullptr != mpRadioCpuCommandSender) {
			mpRadioCpuCommandSender->subscribeCallback(mTunerCtrlSend);
		}

		// initialize thread
		mResponse->Initialize();
		mForeConrol->Initialize();
		mBackConrol->Initialize();
		mTunerCtrlSend->Initialize();
		mTunerCtrlRcv->Initialize();

		// initialize thread for DAB
		mpForeConrolDAB->Initialize();
		mpBackControlDAB->Initialize();
		mpDABTunerCtrlSend->Initialize();
		mpDABTunerCtrlRcv->Initialize();
		mpDABTunerTransceiver->Initialize();
		mpSdrCoreControl->Initialize();
		mpDecodeControl->Initialize();
		mFMStreamInput->Initialize();

		// start thread
		mResponse->startThread();
		mForeConrol->startThread();
		mBackConrol->startThread();
		mTunerCtrlSend->startThread();
		mTunerCtrlRcv->startThread();

		// start thread for DAB
		mpDABTunerTransceiver->startThread();
		mpDABTunerCtrlSend->startThread();
		mpDABTunerCtrlRcv->startThread();
		mpForeConrolDAB->startThread();
		mpBackControlDAB->startThread();
		mpSdrCoreControl->startThread();
		mpDecodeControl->startThread();
		mFMStreamInput->startThread();

		// create RadioVpdControl;
		mpRadioVpdControl = new RadioVpdControl();
		if( nullptr != mpRadioVpdControl) {
			mpRadioVpdControl->subscribeCallback(mForeConrol);
		}

#ifdef FIM_ENABLED
		// FIM Initialize
		mpForeConrolDAB->fimInitialize();
		mpForeConrolDAB->setFIMBuildFlg(true);
#endif // FIM_ENABLED

		pthread_t tId = pthread_self();
		int ret = pthread_setname_np(tId, "RadioHAL_main");
		if ( 0 != ret ) {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoBroadcastRadio::%s pthread_setname_np error\n", __func__);
		}

#ifdef RADIOHAL_DEBUG_FUNC
		RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoBroadcastRadio::%s"
			" call startThreadCPUTimeMonitor", __func__ );
		DebugFunction::startThreadCPUTimeMonitor(1, 240);
#endif // RADIOHAL_DEBUG_FUNC
	}

}

MelcoBroadcastRadio::~MelcoBroadcastRadio() {
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoBroadcastRadio::%s\n", __func__ );
}

// Methods from IMelcoBroadcastRadio follow.
Return<void> MelcoBroadcastRadio::getProperties(getProperties_cb _hidl_cb) {
	
	t_MeProperties propertie;
	
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoBroadcastRadio::%s\n", __func__ );
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_GETPROPERTY );

	// ReqGetProperties* class create
	ReqGetProperties reqGetProperties;

	// get Properties Information
	reqGetProperties.getProperties(propertie);

	RadioHALCyclicLog::outputHALRADIOPropertiesReplyParam(RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_GETPROPERTIESREPLY,e_MeResult::E_ME_OK,propertie);

    // TODO implement
	_hidl_cb(e_MeResult::E_ME_OK, propertie);

    return Void();
}

Return<void> MelcoBroadcastRadio::getBroadcastProperties(getBroadcastProperties_cb _hidl_cb) {
    
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoBroadcastRadio::%s \n", __func__);
	RadioHALCyclicLog::outputHALRADIONoParam(RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_GETBROADCASTPROPERTIES );

	std::vector<e_MeBand> supportBandList;

	ReqGetBroadcastProperties getBcProperty;
	getBcProperty.getBroadcastProperties(*mForeConrol, supportBandList);

	size_t bandNum = supportBandList.size();
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoBroadcastRadio::%s supportBandNum[%zu]\n", __func__, bandNum);
	if ( static_cast<size_t>(INT32_MAX) < bandNum ) {
		bandNum = static_cast<size_t>(INT32_MAX);
	}
	RadioHALCyclicLog::outputHALRADIOINT32Param(RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_GETBROADCASTPROPERTIESREPLY, static_cast<int32_t>(bandNum));
	for ( size_t i = 0U; i < bandNum; i++ ) {
		RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoBroadcastRadio::%s supportBandNum[%d]\n", __func__, supportBandList[i]);
		RadioHALCyclicLog::outputHALRADIOINT32Param(RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_GETBROADCASTPROPERTIESREPLYPRM, static_cast<int32_t>(supportBandList[i]) );
	}

	_hidl_cb(e_MeResult::E_ME_OK, supportBandList);

    return Void();
}

Return<e_MeResult> MelcoBroadcastRadio::setBroadcastProperties(const hidl_vec<e_MeBand>& supportBand) {
    
	// This function is not available
	// return ok only.
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoBroadcastRadio::%s supportBand:0x%p\n", __func__, &supportBand);

    return e_MeResult::E_ME_OK;
}

Return<void> MelcoBroadcastRadio::getTunerProperties(getTunerProperties_cb _hidl_cb) {
    
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoBroadcastRadio::%s \n", __func__);
	RadioHALCyclicLog::outputHALRADIONoParam(RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_GETTUNERPROPERTIES );

	std::vector<t_MeTunerProperties> supportTunerList;

	ReqGetTunerProperties getTunerProperty;
	getTunerProperty.getTunerProperties(*mForeConrol, supportTunerList);

	size_t tunerNum = supportTunerList.size();
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoBroadcastRadio::%s supportTunerList[%zu]\n", __func__, tunerNum);
	if ( static_cast<size_t>(INT32_MAX) < tunerNum ) {
		tunerNum = static_cast<size_t>(INT32_MAX);
	}
	RadioHALCyclicLog::outputHALRADIOINT32Param(RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_GETTUNERPROPERTIESREPLY, static_cast<int32_t>(tunerNum));
	for ( size_t i = 0U; i < tunerNum; i++ ) {
		RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoBroadcastRadio::%s supportTunerList band[%d] type[%d]\n", __func__, supportTunerList[i].band, static_cast<int32_t>(supportTunerList[i].type));
		RadioHALCyclicLog::outputHALRADIOUINT8Param2(RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_GETTUNERPROPERTIESREPLYPRM, static_cast<uint8_t>(supportTunerList[i].band), static_cast<uint8_t>(supportTunerList[i].type) );
	}	
	
	_hidl_cb(e_MeResult::E_ME_OK, supportTunerList);
    
	return Void();
}

Return<e_MeResult> MelcoBroadcastRadio::setTunerProperties(const hidl_vec<t_MeTunerProperties>& properties) {

	// This function is not available
	// return ok only.
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoBroadcastRadio::%s properties:0x%p\n", __func__, &properties);

    return e_MeResult::E_ME_OK;
}

Return<void> MelcoBroadcastRadio::getImage(int32_t id, getImage_cb _hidl_cb) {
	
	// CERT INT31-C 2019/3/13 Mgi5 Kamei
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoBroadcastRadio::%s id(0x%x)\n", __func__, id );
	RadioHALCyclicLog::outputHALRADIOINT32Param(RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_GETIMAGE, id );
	
	// DABReqGetImage* class create
	DABReqGetImage reqGetImage(id);
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoBroadcastRadio::%s DABReqGetImage create\n", __func__);

	// get Properties Information
	std::vector<int8_t> vi8ImageData;
	vi8ImageData.clear();
	reqGetImage.getImage(*mpForeConrolDAB,vi8ImageData);

	// TODO implement
	RadioHALCyclicLog::outputHALRADIOINT8Param(RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_GETIMAGEREPLY, id );
	_hidl_cb(vi8ImageData);
	
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoBroadcastRadio::%s callback\n", __func__);

	return Void();
}

Return<void> MelcoBroadcastRadio::openSession(const sp<IMelcoTunerCallback>& callback, openSession_cb _hidl_cb) {
	
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoBroadcastRadio::%s\n", __func__ );
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_OPENSESSION );

	sp<MelcoTunerSession> newSession = new MelcoTunerSession(*this, callback, *mForeConrol, *mpForeConrolDAB);

	auto oldSession = mSession.promote();
	if( oldSession != nullptr)
	{
		RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoBroadcastRadio::%s oldSession close\n", __func__ );
		(void)oldSession->close();
		mSession = nullptr;
	}

	mSession = newSession;

	// register callback
	RegisterTunerSession* regTunerSession = new RegisterTunerSession(callback);
	if( nullptr != regTunerSession) {
		mResponse->addRequest(regTunerSession);
	} else {
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoBroadcastRadio::%s new RegisterTunerSession error\n", __func__);
	}

#ifndef VPD_SUPPORT
	// initailze cpucomlib
	TunerReqCpuComInit *reqCpuComInit = new TunerReqCpuComInit();
	if ( reqCpuComInit == nullptr ){
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoBroadcastRadio::%s new reqCpuComInit error\n", __func__);
	} else {
		// send message to TunerCtrlsend thread
		mTunerCtrlSend->addRequest(reqCpuComInit);
	}
#endif
	
	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_OPENSESSIONREPLY, e_MeResult::E_ME_OK);
	_hidl_cb(e_MeResult::E_ME_OK, newSession);
	
    return Void();
}

Return<void> MelcoBroadcastRadio::openDiagSession(const sp<IMelcoTunerDiagCallback>& callback, openDiagSession_cb _hidl_cb) {

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoBroadcastRadio::%s\n", __func__ );
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_OPENDIAGSESSION );
	
	sp<MelcoTunerDiag> newSession = new MelcoTunerDiag(*this, callback,  *mForeConrol, *mpForeConrolDAB);
	
	mDiagSession = newSession;

	// register callback
	RegisterTunerDiag* reqDiagSession = new RegisterTunerDiag(callback);
	if( nullptr != reqDiagSession) {
		mResponse->addRequest(reqDiagSession);
	} else {
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoBroadcastRadio::%s new RegisterTunerDiag error\n", __func__);
	}
	
	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_OPENDIAGSESSIONREPLY, e_MeResult::E_ME_OK);
	_hidl_cb(e_MeResult::E_ME_OK, newSession);
	
    return Void();
}

Return<void> MelcoBroadcastRadio::getAmFmRegionConfig(bool full, getAmFmRegionConfig_cb _hidl_cb) {

	// CERT INT31-C 2019/3/13 Mgi5 Kamei
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoBroadcastRadio::%s full(%d)\n", __func__, full );
	uint8_t u8full = 0U;
	if(true == full){
		u8full = 1U;
	}
	RadioHALCyclicLog::outputHALRADIOUINT8Param( RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_GETAMFMREGIONCONFIG, u8full );

	t_MeAmFmRegionConfig amfmConfig;

	// ReqGetAmFmRegionConfig* class create
	ReqGetAmFmRegionConfig reqGetAmFmRegionConfig;

#ifdef UNITTEST_BROADCASTRADIO_MELCO
#else
	// get AM/FM Region config Information
	reqGetAmFmRegionConfig.getAmFmRegionConfig(*mForeConrol, amfmConfig);
#endif // UNITTEST_BROADCASTRADIO_MELCO

	RadioHALCyclicLog::outputHALRADIOAmFmRegionConfigParam(RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_GETAMFMREGIONCONFIGREPLY, e_MeResult::E_ME_OK, amfmConfig);
	_hidl_cb(e_MeResult::E_ME_OK, amfmConfig);

    return Void();
}

Return<void> MelcoBroadcastRadio::getAnnouncementType(getAnnouncementType_cb _hidl_cb) {

	std::vector<e_MeAnnouncementType> enabled;

	// ReqgetAnnouncementType* class create
	ReqgetAnnouncementType reqgetAnnouncementType;

#ifdef UNITTEST_BROADCASTRADIO_MELCO
#else
	// get program list
	reqgetAnnouncementType.getAnnouncementType(*mForeConrol, enabled);
#endif // UNITTEST_BROADCASTRADIO_MELCO

	// callback execute
	_hidl_cb(enabled);

    // TODO implement
    return Void();
}

Return<void> MelcoBroadcastRadio::getDabRegionConfig(getDabRegionConfig_cb _hidl_cb) {

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoBroadcastRadio::%s\n", __func__ );
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_GETDABREGIONCONFIG );

	std::vector<t_MeDabTableEntry> dabEntryList;

	DABReqGetDabRegionConfig dabRegionConfig;
	dabRegionConfig.getDABRegionConfig(*mpForeConrolDAB, dabEntryList);

	for ( size_t cnt = 0U; cnt < dabEntryList.size(); cnt++ ) {
		std::string sStr = dabEntryList[cnt].label;
		const char* pStr = sStr.c_str();
		RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoBroadcastRadio::%s [%zu] label[%s] freq[%d]\n", __func__, cnt, pStr, dabEntryList[cnt].frequency );
	}

    // TODO implement
	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_GETDABREGIONCONFIGREPLY, e_MeResult::E_ME_OK);
	_hidl_cb(e_MeResult::E_ME_OK, dabEntryList);

	return Void();
}

Return<void> MelcoBroadcastRadio::registerAnnouncementListener(const hidl_vec<e_MeAnnouncementType>& enabled, const sp<IMelcoAnnouncementListener>& listener, registerAnnouncementListener_cb _hidl_cb) {

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoBroadcastRadio::%s\n", __func__ );
	RadioHALCyclicLog::outputHALRADIOregisterAnnouncement( RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_REGISTERANNOUNCEMENTLISTENER, enabled);

	e_MeResult e_result = e_MeResult::E_ME_OK;
	// reqRegisterAnnouncementListener event class create
	ReqRegisterAnnouncementListener* regiser = new ReqRegisterAnnouncementListener(enabled, listener);
	if( regiser == nullptr){
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoBroadcastRadio::%s new regiser error\n", __func__);
		e_result = e_MeResult::E_ME_INTERNAL_ERROR;
	} else {
	
		// send message to ForeControl thread
		mForeConrol->addRequest(regiser);
	}
		
	sp<MelcoCloseHandle> closeHandle = new MelcoCloseHandle(*mForeConrol);
	mCloseHandle = closeHandle;
	
	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_REGISTERANNOUNCEMENTLISTENERREPLY, e_result);
	_hidl_cb(e_result, closeHandle);

	return Void();
}

Return<e_MeResult> MelcoBroadcastRadio::factorySetting(e_MeFactorySetType type) {
	
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoBroadcastRadio::%s type(%hhu)\n", __func__, type );
	RadioHALCyclicLog::outputHALRADIOfactorySetting( RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_FACTORYSETTING, type );

	e_MeResult e_result = e_MeResult::E_ME_OK;
	// reqFactoryReset event class create
	ReqFactoryReset* factoryReset = new ReqFactoryReset(type);
	if( factoryReset == nullptr){
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoBroadcastRadio::%s new factoryReset error\n", __func__);
		e_result = e_MeResult::E_ME_INTERNAL_ERROR;
	} else {
		// send message to ForeControl thread
		mForeConrol->addRequest(factoryReset);
	}
	
	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_FACTORYSETTINGREPLY, e_result);
    return e_result;
}


// Methods from ::android::hidl::base::V1_0::IBase follow.

IMelcoBroadcastRadio* HIDL_FETCH_IMelcoBroadcastRadio(const char* /* name */) {
    return new MelcoBroadcastRadio();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace melco
}  // namespace broadcastradio
}  // namespace hardware
}  // namespace android

