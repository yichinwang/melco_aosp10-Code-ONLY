/* COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED */

#include "DABReqTune.h"
#include "DABReqInterruptTune.h"
#include "RadioHALCyclicLog.h"
#include "RadioHALLog.h"
#include "MelcoTunerSession.h"
#include "ReqTune.h"
#include "ReqInterruptTune.h"
#include "ReqScan.h"
#include "ReqSeek.h"
#include "ReqStep.h"
#include "ReqCancel.h"
#include "ReqSetConfigFlag.h"
#include "ReqRadioDeviceStartStop.h"
#include "ReqCancelAnnouncement.h"
#include "ReqSetAmFmRegionConfig.h"
#include "ReqSetBand.h"
#include "ReqSetFilterMetadata.h"
#include "DABReqSetFilterMetadata.h"
#include "ReqgetProgramList.h"
#include "ReqgetProgramInformation.h"
#include "ReqSetPhaseDiversity.h"
#include "DABReqGetEPGList.h"
#include "DABReqGetProgramList.h"
#include "Response.h"
#include "UnRegisterTunerSession.h"
#include "DABReqSetDabRegionConfig.h"
#include "ReqgetLinkProgramInformation.h"
#include "ReqgetLinkProgramList.h"
#include "ReqgetTunerConfig.h"
#include <cinttypes>

namespace android {
namespace hardware {
namespace broadcastradio {
namespace melco {
namespace V1_0 {
namespace implementation {

	
MelcoTunerSession::MelcoTunerSession(IMelcoBroadcastRadio& module, const sp<IMelcoTunerCallback>& callback, ForeControl& foreControl, ForeControlDAB& foreControlDAB)
	: mCallback(callback)
	, mForeControl(foreControl)
	, mpForeConrolDAB(foreControlDAB)
	, mModule(module)
{
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerSession::%s\n", __func__ );
}

// Methods from IMelcoTunerSession follow.
Return<e_MeResult> MelcoTunerSession::tune(const t_MeProgramSelector& program, e_MeAudioMuteType mute) {

	e_MeResult e_result = e_MeResult::E_ME_OK;
	
	RadioHALLog::DLOG_RADIO_SERIAL_DEBUG("MelcoTunerSession::%s band(0x%x) type(0x%x) value(%" PRId64") mute(0x%hhx)\n"
		, __func__, program.band, program.primaryId.type, program.primaryId.value, mute );
	if (1U <= program.secondaryIds.size()) {
		RadioHALLog::DLOG_RADIO_SERIAL_DEBUG("MelcoTunerSession::%s secondaryId type(0x%x) value(0x%" PRIx64")\n"
			, __func__, program.secondaryIds[0].type, program.secondaryIds[0].value );
	}
	RadioHALCyclicLog::outputHALRADIOtune( RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_TUNE, program, mute);

	if(true == mpForeConrolDAB.getFIMModeONFlag()) {
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s FIMMode ON error\n", __func__);
	} else {
		// AMFM
		if((e_MeBand::E_ME_AM == program.band) || (e_MeBand::E_ME_FM == program.band)){
			// tune event class create
			ReqTune* reqTune = new ReqTune(program, static_cast<uint8_t>(mute), e_MeTunerType::E_ME_MAIN_TUNER);
			if( reqTune == nullptr){
				RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s new ReqTune error\n", __func__);
				e_result = e_MeResult::E_ME_INTERNAL_ERROR;
			} else {

				// check parameter
				bool ret = reqTune->checkParameter(mForeControl);
				if( ret == true ){

					reqTune->checkSetBandToBandOfParameter(mForeControl);

					mForeControl.takeSemaphorePhaseDiversity();
					RadioEventBase* radioevent = mForeControl.getRequest();
					if ( nullptr == radioevent ) {
						// send message to ForeControl thread
						mForeControl.addRequest(reqTune);
					} else {
						mForeControl.evacRequest(reqTune);
						delete radioevent;

					}
					mForeControl.giveSemaphorePhaseDiversity();
				} else {
					RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s parameter error\n", __func__);
					e_result = e_MeResult::E_ME_INVALID_ARGUMENTS;
					delete reqTune;
				}
			}
		}
		// DAB
		else if(e_MeBand::E_ME_DAB == program.band){
			// tune event class create
			DABReqTune* reqTune = new DABReqTune(program, static_cast<uint8_t>(mute));
			if( reqTune == nullptr){
				RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s new ReqTune error\n", __func__);
				e_result = e_MeResult::E_ME_INTERNAL_ERROR;
			} else {

				// check parameter
				bool ret = reqTune->checkParameter(mpForeConrolDAB);
				if( ret == true ){

					// check band and set band
					bool chgBandFlag = reqTune->checkSetBandToDAB(mpForeConrolDAB);
					reqTune->setChangeBandFlag(chgBandFlag);

					RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerSession::%s chgBandFlag(%d)\n", __func__, chgBandFlag );

					// send message to ForeControl thread
					mpForeConrolDAB.addRequest(reqTune);
				} else {
					RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s parameter error\n", __func__);
					e_result = e_MeResult::E_ME_INVALID_ARGUMENTS;
					delete reqTune;
				}
			}
		}
		// other
		else{
			e_result = e_MeResult::E_ME_INVALID_ARGUMENTS;
		}
	}
	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_TUNEREPLY, e_result);
	return e_result;
}

Return<e_MeResult> MelcoTunerSession::interruptTune(const t_MeAnnouncement& annoumcement) {

	RadioHALLog::DLOG_RADIO_SERIAL_DEBUG("MelcoTunerSession::%s band(0x%x) type(0x%x) value(%" PRId64") annoumcement(0x%hhx)\n"
		, __func__, annoumcement.selector.band, annoumcement.selector.primaryId.type
		, annoumcement.selector.primaryId.value, annoumcement.type );
	RadioHALCyclicLog::outputHALRADIOinterruptTune( RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_INTERRUPTTUNE, annoumcement );

	e_MeResult e_result = e_MeResult::E_ME_OK;
	if(true == mpForeConrolDAB.getFIMModeONFlag()) {
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s FIMMode ON error\n", __func__);
	} else {
		// AMFM
		if((e_MeBand::E_ME_AM == annoumcement.selector.band)
		|| (e_MeBand::E_ME_FM == annoumcement.selector.band)){
			// interruptTune event class create
			ReqInterruptTune* reqInterruptTune = new ReqInterruptTune(annoumcement);
			if( reqInterruptTune == nullptr ){
				RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s new ReqInterruptTune error\n", __func__);
				e_result = e_MeResult::E_ME_INTERNAL_ERROR;
			} else {
				// check parameter
				bool ret = reqInterruptTune->checkParameter(mForeControl);
				if( ret == true ){
					mForeControl.takeSemaphorePhaseDiversity();
					RadioEventBase* radioevent = mForeControl.getRequest();
					if ( nullptr == radioevent ) {
						// send message to ForeControl thread
						mForeControl.addRequest(reqInterruptTune);
					} else {
						mForeControl.evacRequest(reqInterruptTune);
						delete radioevent;
			
					}
					mForeControl.giveSemaphorePhaseDiversity();
				} else {
					RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s parameter error\n", __func__);
			
					e_result = e_MeResult::E_ME_INVALID_ARGUMENTS;
					delete reqInterruptTune;
				}
			}
		}
		// DAB
		else if(e_MeBand::E_ME_DAB == annoumcement.selector.band){
			// interruptTune event class create
			DABReqInterruptTune* reqInterruptTune = new DABReqInterruptTune(annoumcement);
			if( reqInterruptTune == nullptr ){
				RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s new ReqInterruptTune error\n", __func__);
				e_result = e_MeResult::E_ME_INTERNAL_ERROR;
			} else {

				// check parameter
				bool ret = reqInterruptTune->checkParameter(mpForeConrolDAB);
				if( ret == true ){
					// send message to ForeControl thread
					mpForeConrolDAB.addRequest(reqInterruptTune);
				} else {
					RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s parameter error\n", __func__);
					e_result = e_MeResult::E_ME_INVALID_ARGUMENTS;
					delete reqInterruptTune;
				}
			}
		}
		// other
		else{
			e_result = e_MeResult::E_ME_INVALID_ARGUMENTS;
		}
	}
	// TODO implement
	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_INTERRUPTTUNEREPLY, e_result);
    return e_result;
}

Return<e_MeResult> MelcoTunerSession::scan(e_MeBand band, e_MeScanTuner tuner) {
 
	e_MeResult e_result = e_MeResult::E_ME_OK;

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerSession::%s band(0x%x) tuner(0x%hhx)\n", __func__, band, tuner );
	RadioHALCyclicLog::outputHALRADIOscan( RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_SCAN, band, tuner );

	if(true == mpForeConrolDAB.getFIMModeONFlag()) {
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s FIMMode ON error\n", __func__);
	} else if(ForeControl::C_DIAGMODE_FWUPDATE == mForeControl.getDiagEngMode()) {
		e_result = e_MeResult::E_ME_INVALID_STATE;
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s FWUPDATE error\n", __func__);
	} else {
		// scan event class create
		ReqScan* reqScan = new ReqScan(band, tuner);
		if ( reqScan == nullptr ) {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s new reqScan error\n", __func__);
			e_result = e_MeResult::E_ME_INTERNAL_ERROR;
		} else {

			// check parameter
			bool ret = reqScan->checkParameter(mForeControl);
			if( ret == true ){

				reqScan->checkSetBandToBandOfParameter(mForeControl);

				mForeControl.takeSemaphorePhaseDiversity();
				RadioEventBase* radioevent = mForeControl.getRequest();
				if ( nullptr == radioevent ) {
					// send message to ForeControl thread
					mForeControl.addRequest(reqScan);
				} else {
					mForeControl.evacRequest(reqScan);
					delete radioevent;
				}
				mForeControl.giveSemaphorePhaseDiversity();
			} else {
				RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s parameter error\n", __func__);
				e_result = e_MeResult::E_ME_INVALID_ARGUMENTS;
				delete reqScan;
			}
		}
	}

	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_SCANREPLY, e_result);
    return e_result;
}

Return<e_MeResult> MelcoTunerSession::seek(bool directionUp, bool skipSubChannel, const t_MeProgramIdentifier& startFreq) {

	// CERT INT31-C 2019/3/13 Mgi5 Kamei
	e_MeResult e_result = e_MeResult::E_ME_OK;

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerSession::%s directionUp(0x%x) skipSubChannel(0x%x)\n", __func__, directionUp, skipSubChannel );
	uint8_t upFlg = 0U;
	if(true == directionUp){
		upFlg = 1U;
	}
	uint8_t skipSubchFlg = 0U;
	if(true == skipSubChannel){
		skipSubchFlg = 1U;
	}
	RadioHALCyclicLog::outputHALRADIOseek( RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_SEEK
									, upFlg
									, skipSubchFlg
									, startFreq );

	if(true == mpForeConrolDAB.getFIMModeONFlag()) {
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s FIMMode ON error\n", __func__);
	} else if(ForeControl::C_DIAGMODE_FWUPDATE == mForeControl.getDiagEngMode()) {
		e_result = e_MeResult::E_ME_INVALID_STATE;
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s FWUPDATE error\n", __func__);
	} else {
		// seek event class create
		ReqSeek* reqSeek = new ReqSeek(directionUp, skipSubChannel, startFreq);
		if( reqSeek == nullptr ){
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s new reqSeek error\n", __func__);
			e_result = e_MeResult::E_ME_INTERNAL_ERROR;
		} else {

			bool ret = reqSeek->checkParameter(mForeControl);
			if(true == ret){

				reqSeek->checkSetBandToBandOfParameter(mForeControl);

				mForeControl.takeSemaphorePhaseDiversity();
				RadioEventBase* radioevent = mForeControl.getRequest();
				if ( nullptr == radioevent ) {
					// send message to ForeControl thread
					mForeControl.addRequest(reqSeek);
				} else {
					mForeControl.evacRequest(reqSeek);
					delete radioevent;
				}
				mForeControl.giveSemaphorePhaseDiversity();
			}else{
				RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s parameter error\n", __func__);
				e_result = e_MeResult::E_ME_INVALID_ARGUMENTS;
				delete reqSeek;
			}
		}
	}
	
	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_SEEKREPLY, e_result);
	return e_result;
}

Return<e_MeResult> MelcoTunerSession::step(bool directionUp, const t_MeProgramIdentifier& startFreq, int32_t stepSize) {

	// CERT INT31-C 2019/3/13 Mgi5 Kamei
	RadioHALLog::DLOG_RADIO_SERIAL_DEBUG("MelcoTunerSession::%s directionUp(0x%x)\n", __func__, directionUp );
	uint8_t upFlg = 0U;
	if(true == directionUp){
		upFlg = 1U;
	}
	RadioHALCyclicLog::outputHALRADIOstep(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_STEP, upFlg, startFreq );
	
	e_MeResult e_result = e_MeResult::E_ME_OK;
	if(true == mpForeConrolDAB.getFIMModeONFlag()) {
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s FIMMode ON error\n", __func__);
	} else {
		// step event class create
		ReqStep* reqStep = new ReqStep(directionUp, startFreq, stepSize, e_MeTunerType::E_ME_MAIN_TUNER);
		if( reqStep == nullptr ){
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s new reqStep error\n", __func__);
			e_result = e_MeResult::E_ME_INTERNAL_ERROR;
		} else {

			bool ret = reqStep->checkParameter(mForeControl);
			if(true == ret){

				reqStep->checkSetBandToBandOfParameter(mForeControl);

				mForeControl.takeSemaphorePhaseDiversity();
				RadioEventBase* radioevent = mForeControl.getRequest();
				if ( nullptr == radioevent ) {
					// send message to ForeControl thread
					mForeControl.addRequest(reqStep);
				} else {
					mForeControl.evacRequest(reqStep);
					delete radioevent;
				}
				mForeControl.giveSemaphorePhaseDiversity();
			}else{
				RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s parameter error\n", __func__);
				e_result = e_MeResult::E_ME_INVALID_ARGUMENTS;
				delete reqStep;
			}
		}
	}
	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_STEPREPLY, e_result);
	return e_result;
}

Return<void> MelcoTunerSession::cancel(e_MeCancelType canceltype) {
    
	RadioHALLog::DLOG_RADIO_SERIAL_DEBUG("MelcoTunerSession::%s canceltype(0x%hhx)\n", __func__, canceltype );
	RadioHALCyclicLog::outputHALRADIOcancel(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_CANCEL, canceltype );
	
	if(true == mpForeConrolDAB.getFIMModeONFlag()) {
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s FIMMode ON error\n", __func__);
	} else {
		// cancel event class create
		ReqCancel* reqCancel = new ReqCancel(canceltype);
		if( reqCancel == nullptr ){
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s new reqCancel error\n", __func__);
		} else {
			// send message to ForeControl thread
			mForeControl.addRequest(reqCancel);
		}
	}
    return Void();
}

Return<e_MeResult> MelcoTunerSession::startProgramListUpdates(const t_MeProgramFilter& filter) {

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerSession::%s filter:0x%p\n", __func__, &filter);
	RadioHALCyclicLog::outputHALRADIONoParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_STARTPROGRAMLISTUPDATES );
    
	// No Action
	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_STARTPROGRAMLISTUPDATESREPLY, e_MeResult::E_ME_OK);
    return e_MeResult::E_ME_OK;
}

Return<void> MelcoTunerSession::stopProgramListUpdates() {

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerSession::%s\n", __func__ );
	RadioHALCyclicLog::outputHALRADIONoParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_STOPPROGRAMLISTUPDATES );

	// No Action
    return Void();
}

Return<void> MelcoTunerSession::isConfigFlagSet(e_MeConfigFlag flag, isConfigFlagSet_cb _hidl_cb) {

	ReqgetTunerConfig reqGetTunerConfig;
	bool getConfig = false;
	reqGetTunerConfig.getTunerConfig(mForeControl, flag, getConfig);

	RadioHALCyclicLog::outputHALRADIOResultINT8Param(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_ISCONFIGFLAGSETREPLY, e_MeResult::E_ME_OK, static_cast<int32_t>(getConfig));
	_hidl_cb(e_MeResult::E_ME_OK, getConfig);
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerSession::%s flag(0x%x) config(0x%x)\n", __func__, flag, static_cast<int32_t>(getConfig));
    // TODO implement
    return Void();
}

Return<e_MeResult> MelcoTunerSession::setConfigFlag(e_MeConfigFlag flag, bool value) {
	
	// CERT INT31-C 2019/3/13 Mgi5 Kamei
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerSession::%s flag(0x%x) value(0x%x)\n", __func__, flag, value );
	uint8_t valuFlg = 0U;
	if(true == value){
		valuFlg = 1U;
	}
	RadioHALCyclicLog::outputHALRADIOsetConfigFlag(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_SETCONFIGFLAG, flag, valuFlg );

	e_MeResult e_result = e_MeResult::E_ME_OK;
 	// setConfigFlag event class create
	ReqSetConfigFlag* reqSetConfigFlag = new ReqSetConfigFlag(flag, value);
	if( reqSetConfigFlag == nullptr ){
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s new reqSetConfigFlag error\n", __func__);
		e_result = e_MeResult::E_ME_INTERNAL_ERROR;
		RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_SETCONFIGFLAGREPLY, e_result);
	} else {

		// send message to ForeControl thread
		mForeControl.addRequest(reqSetConfigFlag);
	}

	return e_result;
}

Return<void> MelcoTunerSession::close() {

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerSession::%s\n", __func__ );
	RadioHALCyclicLog::outputHALRADIONoParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_CLOSE );

	UnRegisterTunerSession* unRegisterSession = new UnRegisterTunerSession();
	if( unRegisterSession == nullptr ){
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s new UnRegisterTunerSession error\n", __func__);
	} else {
		Response& responseThread = mForeControl.getResponseIns();
		responseThread.addRequest(unRegisterSession);
	}

#ifdef BACKUP_SUPPORT
	// If close flag is true, not execute backup
	if (false == mIsClosed) {
		// execute backup
		mForeControl.executeBackup();
	}
#endif // BACKUP_SUPPORT

	mIsClosed = true;

	return Void();
}

Return<void> MelcoTunerSession::getProgramInformation(getProgramInformation_cb _hidl_cb) {

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerSession::%s\n", __func__ );
	RadioHALCyclicLog::outputHALRADIONoParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_GETPROGRAMINFORMATION );

	// TODO implement get currentprograminfo from foreControl
	
	// send onCurrentProgramChanged.
	t_MeProgramInfo programInfo;
#ifdef UNITTEST_BROADCASTRADIO_MELCO
	e_MeResult	e_result = e_MeResult::E_ME_OK;
#else
	e_MeResult	e_result;
#endif // UNITTEST_BROADCASTRADIO_MELCO

	// ReqgetProgramInformation* class create
	ReqgetProgramInformation reqGetProgramInfo;

#ifdef UNITTEST_BROADCASTRADIO_MELCO
	e_result = e_MeResult::E_ME_OK;
#else
	// get Current Program Information
	reqGetProgramInfo.getProgramInformation(mForeControl, mpForeConrolDAB, e_result, programInfo);
#endif // UNITTEST_BROADCASTRADIO_MELCO

	// callback execute
	RadioHALCyclicLog::outputHALRADIOResultInfoParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_GETPROGRAMINFORMATIONREPLY, e_result, programInfo);
	_hidl_cb(e_result, programInfo);

    return Void();
}

Return<void> MelcoTunerSession::getLinkProgramInformation(getLinkProgramInformation_cb _hidl_cb) {

	e_MeResult	e_result = e_MeResult::E_ME_OK;
	t_MeProgramInfo programInfo;

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerSession::%s\n", __func__ );

	// ReqgetProgramInformation* class create
	ReqgetLinkProgramInformation reqGetLinkProgramInfo;

	// get Current Program Information
	reqGetLinkProgramInfo.getLinkProgramInformation(mForeControl, e_result, programInfo);

	_hidl_cb(e_result, programInfo);

    return Void();
}

Return<void> MelcoTunerSession::getLinkProgramList(getLinkProgramList_cb _hidl_cb) {

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerSession::%s\n", __func__ );

	std::vector<t_MeProgramInfo> programList;

	ReqgetLinkProgramList reqGetLinkProgramList;

	// get link program list
	reqGetLinkProgramList.getLinkProgramList(mForeControl, programList);

	_hidl_cb(programList);

    return Void();
}

Return<void> MelcoTunerSession::getProgramList(e_MeBand band, e_MeSortMode sortMode, e_MeSortOrder sortOrder, const hidl_vec<t_MeStationListFilter>& filter, getProgramList_cb _hidl_cb) {

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerSession::%s band(0x%x) sortMode(0x%hhx) sortOrder(0x%hhx)\n", __func__, band, sortMode, sortOrder );
	RadioHALCyclicLog::outputHALRADIOgetProgramList(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_GETPROGRAMLIST, band, sortMode, sortOrder, filter );

	// TODO implement get currentprograminfolist from foreControl

	std::vector<t_MeProgramInfo> programList;

	// For DAB
	if(band == e_MeBand::E_ME_DAB) {
		// ReqgetProgramList* class create
		DABReqGetProgramList reqGetProgramList(band, sortMode, sortOrder, filter);

#ifdef UNITTEST_BROADCASTRADIO_MELCO
#else
		// get program list
		reqGetProgramList.getProgramList(mpForeConrolDAB, programList);
#endif // UNITTEST_BROADCASTRADIO_MELCO

		_hidl_cb(programList);

	// For AM/FM
	} else {
		// ReqgetProgramList* class create
		std::vector<t_MeStationListFilter> vFilter;
		vFilter = filter;
		ReqgetProgramList reqGetProgramList(band, sortMode, sortOrder, vFilter);

#ifdef UNITTEST_BROADCASTRADIO_MELCO
#else
		// get program list
		reqGetProgramList.getProgramList(mForeControl, programList);
#endif // UNITTEST_BROADCASTRADIO_MELCO
		// callback execute
		_hidl_cb(programList);
	}

	RadioHALCyclicLog::outputHALRADIOINT8ListParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_GETPROGRAMLISTREPLY, programList);

    // TODO implement
    return Void();
}


Return<e_MeResult> MelcoTunerSession::cancelAnnouncement(const t_MeAnnouncement& announcement) {

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerSession::%s type(0x%hhx)\n", __func__, announcement.type );
	RadioHALCyclicLog::outputHALRADIOcancelAnnouncement(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_CANCELANNOUNCEMENT, announcement);

	e_MeResult e_result = e_MeResult::E_ME_OK;
	if(true == mpForeConrolDAB.getFIMModeONFlag()) {
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s FIMMode ON error\n", __func__);
	} else {
		// cancelAnnouncement event class create
		ReqCancelAnnouncement* reqCancelAnnouncement = new ReqCancelAnnouncement(announcement);
		if ( reqCancelAnnouncement == nullptr ) {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s new reqCancelAnnouncement error\n", __func__);
			e_result = e_MeResult::E_ME_INTERNAL_ERROR;
		} else {
			mForeControl.addRequest(reqCancelAnnouncement);
		}
	}
	// TODO implement
	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_CANCELANNOUNCEMENTREPLY, e_result);
	return e_result;
}

Return<e_MeResult> MelcoTunerSession::setAmFmRegionConfig(const t_MeAmFmRegionConfig& config) {

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerSession::%s\n", __func__ );
	RadioHALCyclicLog::outputHALRADIOsetAmFmRegionConfig(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_SETAMFMREGIONCONFIG
										, config.amRanges
										, config.fmRanges
										, config.fmDeemphasis
										, config.fmRds );

	e_MeResult e_result = e_MeResult::E_ME_OK;
	// setAmFmRegionConfig event class create
	//CERT INT50-CPP 2019/4/11 Inoue
	uint8_t fmNoRdsflag = static_cast<uint8_t>(e_MeRds::E_ME_NORDS);
	uint8_t fmRdsflag = static_cast<uint8_t>(e_MeRds::E_ME_RDS);
	uint8_t fmRbdsflag = static_cast<uint8_t>(e_MeRds::E_ME_RBDS);
	uint8_t fmDeemphasisD50flag = static_cast<uint8_t>(e_MeDeemphasis::E_ME_D50);
	uint8_t fmDeemphasisD75flag = static_cast<uint8_t>(e_MeDeemphasis::E_ME_D75);
	if(((config.fmRds != fmNoRdsflag) && (config.fmRds != fmRdsflag) && (config.fmRds != fmRbdsflag)) || ((config.fmDeemphasis != fmDeemphasisD50flag) && (config.fmDeemphasis != fmDeemphasisD75flag))) {
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s cast to an out of range enumeration value. config.fmRds:%d config.fmDeemphasis:%d\n", __func__, config.fmRds, config.fmDeemphasis);
		e_result = e_MeResult::E_ME_INTERNAL_ERROR;
	} else {

		ReqSetAmFmRegionConfig* reqSetAmFmRegionConfig = new ReqSetAmFmRegionConfig(config.amRanges.lowerBound,
																					config.amRanges.upperBound,
																					config.amRanges.spacing,
																					config.amRanges.scanSpacing,
																					config.fmRanges.lowerBound,
																					config.fmRanges.upperBound,
																					config.fmRanges.spacing,
																					config.fmRanges.scanSpacing,
																					static_cast<e_MeRds>(config.fmRds),
																					static_cast<e_MeDeemphasis>(config.fmDeemphasis));

		if( reqSetAmFmRegionConfig == nullptr ){
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s new reqSetAmFmRegionConfig error\n", __func__);
			e_result = e_MeResult::E_ME_INTERNAL_ERROR;
		} else {

			// send message to ForeControl thread
			mForeControl.addRequest(reqSetAmFmRegionConfig);
		}
	}
	
	// TODO implement
	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_SETAMFMREGIONCONFIGREPLY, e_result);
	return e_result;
}

Return<e_MeResult> MelcoTunerSession::setDabRegionConfig(const hidl_vec<t_MeDabTableEntry>& config) {

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerSession::%s config:0x%p\n", __func__, &config);
	RadioHALCyclicLog::outputHALRADIONoParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_SETDABREGIONCONFIG );

	DABReqSetDabRegionConfig* setDabRegionConfig = new DABReqSetDabRegionConfig(config);
	if(nullptr != setDabRegionConfig ) {
		mpForeConrolDAB.addRequest(setDabRegionConfig);
	}
	
    // TODO implement(Renegade)
	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_SETDABREGIONCONFIGREPLY, e_MeResult::E_ME_OK);
    return e_MeResult::E_ME_OK;
}

Return<e_MeResult> MelcoTunerSession::setBand(e_MeBand band) {

	e_MeResult e_result = e_MeResult::E_ME_OK;

	RadioHALLog::DLOG_RADIO_SERIAL_DEBUG("MelcoTunerSession::%s band[%d]\n", __func__, band );
	RadioHALCyclicLog::outputHALRADIOband(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_SETBAND, band );
	
	if(true == mpForeConrolDAB.getFIMModeONFlag()) {
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s FIMMode ON error\n", __func__);
	} else {
		// setBand event class create
		ReqSetBand* reqSetBand = new ReqSetBand(band);
		if ( reqSetBand == nullptr ) {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s new reqSetBand error\n", __func__);
			e_result = e_MeResult::E_ME_INTERNAL_ERROR;
		} else {

			bool ret = reqSetBand->checkParameter(mForeControl);
			if( ret == true ){
				mForeControl.takeSemaphorePhaseDiversity();
				RadioEventBase* radioevent = mForeControl.getRequest();
				if ( nullptr == radioevent ) {
					// send message to ForeControl thread
					mForeControl.addRequest(reqSetBand);
				} else {
					mForeControl.evacRequest(reqSetBand);
					delete radioevent;
				}
				mForeControl.giveSemaphorePhaseDiversity();
			} else {
				RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s parameter error\n", __func__);
				e_result = e_MeResult::E_ME_INVALID_ARGUMENTS;
				delete reqSetBand;
			}
		}
	}
	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_SETBANDREPLY, e_result);
    return e_result;
}

Return<e_MeResult> MelcoTunerSession::setFilterMetadata(const hidl_vec<e_MeMetadataKey>& enabled) {

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerSession::%s\n", __func__ );
	RadioHALCyclicLog::outputHALRADIOsetFilterMetadata(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_SETFILTERMETADATA, enabled );
	
	e_MeResult e_result = e_MeResult::E_ME_OK;
 	// setFilterMetadata event class create
	ReqSetFilterMetadata* reqSetFilterMetadata = new ReqSetFilterMetadata(enabled);
	if( reqSetFilterMetadata == nullptr ){
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s new reqSetFilterMetadata error\n", __func__);
		e_result = e_MeResult::E_ME_INTERNAL_ERROR;
	} else {
		// send message to ForeControl thread
		mForeControl.addRequest(reqSetFilterMetadata);
	}

	// DABReqSetFilterMetadata event class create
	DABReqSetFilterMetadata* reqDABReqSetFilterMetadata = new DABReqSetFilterMetadata(enabled);
	if( reqDABReqSetFilterMetadata == nullptr ){
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s new reqDABReqSetFilterMetadata error\n", __func__);
		e_result = e_MeResult::E_ME_INTERNAL_ERROR;
	} else {
		// send message to ForeControlDAB thread
		mpForeConrolDAB.addRequest(reqDABReqSetFilterMetadata);
	}
		
    // TODO implement
	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_SETFILTERMETADATAREPLY, e_result);
	return e_result;
}

Return<e_MeResult> MelcoTunerSession::setPhaseDiversitySetting(e_MePDSetType type) {

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerSession::%s type[0x%hhx]\n", __func__, type );

	// TODO implement CyclicLog output
	RadioHALCyclicLog::outputHALRADIOsetPhaseDiversitySetting(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_SETPHASEDIVERSITYSETTING, type );

	// TODO implement
	e_MeResult e_result = e_MeResult::E_ME_OK;
 	// setPhaseDiversitySetting event class create
	ReqSetPhaseDiversity* reqSetPhaseDiversitySetting = new ReqSetPhaseDiversity(type);
	if( reqSetPhaseDiversitySetting == nullptr ){
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerSession::%s new ReqSetPhaseDiversity error\n", __func__);
		e_result = e_MeResult::E_ME_INTERNAL_ERROR;
	} else {
		// send message to ForeControl thread
		mForeControl.addRequest(reqSetPhaseDiversitySetting);
	}
		
    // TODO implementCyclicLog output
	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_SETPHASEDIVERSITYSETTINGREPLY, e_result);
	
    return e_result;
}

Return<void> MelcoTunerSession::getCurrentEpgList(getCurrentEpgList_cb _hidl_cb) {
	t_MeProgramSelector selector = {};
	std::vector<t_MeEpgInfo> vEpgList = {};
	DABReqGetEPGList epgList;
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerSession::%s\n", __func__ );
	const e_MeResult e_result = epgList.getCurrentEpgList(mpForeConrolDAB, selector, vEpgList);
	const size_t listSize = vEpgList.size();
	if ((e_MeResult::E_ME_OK == e_result)
	&& (1U <= listSize)) {
		RadioHALCyclicLog::outputHALRADIOEpgParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_GETCURRENTEPGCHANGED
			, listSize, selector, vEpgList[0]);
	} else {
		t_MeEpgInfo epgInfo = {};
		RadioHALCyclicLog::outputHALRADIOEpgParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERSESSION_GETCURRENTEPGCHANGED
			, listSize, selector, epgInfo);
	}

	_hidl_cb(e_result, selector, vEpgList);
    return Void();
}

// Methods from ::android::hidl::base::V1_0::IBase follow.

//IMelcoTunerSession* HIDL_FETCH_IMelcoTunerSession(const char* /* name */) {
//    return new MelcoTunerSession();
//}

}  // namespace implementation
}  // namespace V1_0
}  // namespace melco
}  // namespace broadcastradio
}  // namespace hardware
}  // namespace android

