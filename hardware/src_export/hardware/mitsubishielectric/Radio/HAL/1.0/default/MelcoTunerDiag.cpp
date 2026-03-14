/* COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED */

#include "MelcoTunerDiag.h"

#include <cinttypes>
#include <string>

#include "RadioHALLog.h"
#include "RadioHALCyclicLog.h"
#include "ReqTune.h"
#include "ReqScan.h"
#include "ReqSeek.h"
#include "ReqStep.h"
#include "ReqCancel.h"
#include "ReqSetBand.h"
#include "ReqFwUpdateStart.h"
#include "ReqFwUpdateStop.h"
#include "ReqgetProgramInformation.h"
#include "ReqTuneforBack.h"
#include "ReqStepforBack.h"
#include "DABReqCancel.h"
#include "DABReqDiagSeek.h"
#include "DABReqDiagStep.h"
#include "DABReqDiagTune.h"
#include "DABReqBackDiagTune.h"
#include "ReqGetTunerUseState.h"
#include "DABReceptionQuality.h"
#include "BackupLastChDAB.h"
#include "DABTunerDef.h"
#include "ReqGetVendorStatus.h"

namespace android {
namespace hardware {
namespace broadcastradio {
namespace melco {
namespace V1_0 {
namespace implementation {

MelcoTunerDiag::MelcoTunerDiag(IMelcoBroadcastRadio& module, const sp<IMelcoTunerDiagCallback>& callback, ForeControl& foreControl, ForeControlDAB& foreControlDAB)
	: mCallback(callback),
	mForeControl(foreControl),
	mForeControlDAB(foreControlDAB),
	mModule(module)
{
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s\n", __func__ );
}

// Methods from IMelcoTunerDiag follow.
Return<e_MeResult> MelcoTunerDiag::startDiagEngMode(e_MeDiagMode mode) {
	
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s mode(%hhu)\n", __func__, mode);
	RadioHALCyclicLog::outputHALRADIOstartDiagEngMode( RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_STARTDIAGENGMODE, mode );
	
	mForeControl.startDiagEngMode(mode);

	// case F/W Update.Send command to ForeControl
	if( mode == e_MeDiagMode::E_ME_DIAGMODE_FIRMWAREUPDATE){
		ReqFwUpdateStart* reqFwUpdate = new ReqFwUpdateStart();
		if( reqFwUpdate != nullptr) {
			// send message to ForeControl thread
			mForeControl.addRequest(reqFwUpdate);
		} else {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s new ReqFwUpdate error\n", __func__);
		}
	} else if ( mode == e_MeDiagMode::E_ME_DIAGMODE_ENG){
		RadioHALCyclicLog::setOutputFilterFlag(false);
	} else {
		// nop
	}

	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_STARTDIAGENGMODEREPLY, e_MeResult::E_ME_OK);
	return e_MeResult::E_ME_OK;
}

Return<e_MeResult> MelcoTunerDiag::stopDiagEngMode() {
	
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s\n", __func__ );
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_STOPDIAGENGMODE );

	if( mForeControl.getDiagEngMode() == ForeControl::C_DIAGMODE_FWUPDATE ) {
		ReqFwUpdateStop* reqFwUpdate = new ReqFwUpdateStop();
		if( reqFwUpdate != nullptr) {
			// send message to ForeControl thread
			mForeControl.addRequest(reqFwUpdate);
		} else {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s new ReqFwUpdateStop error\n", __func__);
		}
	} else {
		mForeControl.stopDiagEngMode();
		BackControlDAB& rBackControlDAB = mForeControlDAB.getBackControlDABIns();
		DABTune& rDABBackTune = rBackControlDAB.getDABTuneIns();
		DABScan& rDabscan = rBackControlDAB.getDABScanIns();
		if (E_DAB_SCAN_STOP_TYPE_DIAGBACKTUNE == rDabscan.getSuspendFlag()) {
			rDABBackTune.initialize();
			rDabscan.reStartScan();
			rBackControlDAB.startDABScanTimer(DABScan::C_DABSCAN_TIMER_COUNT);
		}
	}

	// TODO implement
	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_STOPDIAGENGMODEREPLY, e_MeResult::E_ME_OK);
	return e_MeResult::E_ME_OK;
}

Return<void> MelcoTunerDiag::getSignalQualityFM(getSignalQualityFM_cb _hidl_cb) {
	
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s\n", __func__ );
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_GETSIGNALQUALITYFM );
	
	std::vector<t_MeFMSignalQuality> quality;
	
	t_MeFMSignalQuality qua = {};
	qua.type = e_MeTunerType::E_ME_MAIN_TUNER;
	e_MeResult e_result = e_MeResult::E_ME_INTERNAL_ERROR;
	int32_t agcatt = 0;
	int32_t status = 0;
	mForeControl.getSignalQuality(
		e_MeBand::E_ME_FM,
		e_MeTunerType::E_ME_MAIN_TUNER,
		e_result,
		qua.frequency,
		status,
		qua.level,
		qua.usn,
		qua.multipath,
		qua.ifValue,
		qua.bw,
		qua.mod,
		agcatt,
		qua.levelMain,
		qua.levelSub,
		qua.qLevel);
	
	if (e_result == e_MeResult::E_ME_OK ) {
		if ( 0 > agcatt ) {
			agcatt = 0;
		}
		uint32_t u32InAgcatt = (static_cast<uint32_t>(agcatt) >> 2U) & 0x0fU;
		qua.inputAGC = static_cast<int32_t>(u32InAgcatt);
		uint32_t u32BackAgcatt = static_cast<uint32_t>(agcatt) & 0x03U;
		qua.feadbackAGC = static_cast<int32_t>(u32BackAgcatt);
		quality.push_back(qua);
	} else {
		e_result = e_MeResult::E_ME_INVALID_STATE;
	}
	
	// TODO implement
	// CERT INT31-C 2019/3/15 Mgi5 Kamei
	size_t quaSize = sizeof(qua);
	int32_t i32QuaSize = 0;
	if(quaSize <= INT32_MAX){
		i32QuaSize = static_cast<int32_t>(quaSize);
	}

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s fore frequency[%d] level[%d] multipath[%d] usn[%d] ifValue[%d] bw[%d] mod[%d] inputAGC[%d] feadbackAGC[%d] levelMain[%d] levelSub[%d] qLevel[%d]", 
												__func__, qua.frequency, qua.level, qua.multipath, qua.usn, qua.ifValue, qua.bw, qua.mod, qua.inputAGC, qua.feadbackAGC, qua.levelMain, qua.levelSub, qua.qLevel);

	RadioHALCyclicLog::outputHALRADIOQuaFMParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_GETSIGNALQUALITYFMREPLY, e_result, i32QuaSize, qua);
	
	if ((true == mForeControl.getDualTunerFlag()) && (e_result == e_MeResult::E_ME_OK )) {
		t_MeFMSignalQuality quasub = {};
		quasub.type = e_MeTunerType::E_ME_SUB_TUNER;
		agcatt = 0;
		status = 0;
	
		mForeControl.getSignalQuality(
			e_MeBand::E_ME_FM,
			e_MeTunerType::E_ME_SUB_TUNER,
			e_result,
			quasub.frequency,
			status,
			quasub.level,
			quasub.usn,
			quasub.multipath,
			quasub.ifValue,
			quasub.bw,
			quasub.mod,
			agcatt,
			quasub.levelMain,
			quasub.levelSub,
			quasub.qLevel);
	
		if (e_result == e_MeResult::E_ME_OK ) {
			if ( 0 > agcatt ) {
				agcatt = 0;
			}
			uint32_t u32InAgcatt = (static_cast<uint32_t>(agcatt) >> 2U ) & 0x0fU;
			quasub.inputAGC = static_cast<int32_t>(u32InAgcatt);
			
			uint32_t u32BackAgcatt = static_cast<uint32_t>(agcatt) & 0x03U;
			quasub.feadbackAGC = static_cast<int32_t>(u32BackAgcatt);
			quality.push_back(quasub);
		} else {
			e_result = e_MeResult::E_ME_INVALID_STATE;
		}
	
		// TODO implement
		size_t quasubSize = sizeof(quasub);
		int32_t i32QuasubSize = 0;
		if(quasubSize <= INT32_MAX){
			i32QuasubSize = static_cast<int32_t>(quasubSize);
		}
		RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s back frequency[%d] level[%d] multipath[%d] usn[%d] ifValue[%d] bw[%d] mod[%d] inputAGC[%d] feadbackAGC[%d] levelMain[%d] levelSub[%d] qLevel[%d]",
												__func__, quasub.frequency, quasub.level, quasub.multipath, quasub.usn, quasub.ifValue, quasub.bw, quasub.mod, quasub.inputAGC, quasub.feadbackAGC, quasub.levelMain, quasub.levelSub, quasub.qLevel);
		RadioHALCyclicLog::outputHALRADIOQuaFMParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_GETSIGNALQUALITYFMREPLY, e_result, i32QuasubSize, quasub);
	}
	
	_hidl_cb(e_result, quality);

	return Void();
}

Return<void> MelcoTunerDiag::getSignalQualityAM(getSignalQualityAM_cb _hidl_cb) {
	
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s\n", __func__ );
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_GETSIGNALQUALITYAM );

	std::vector<t_MeAMSignalQuality> quality;
	
	t_MeAMSignalQuality qua = {};
	e_MeResult e_result = e_MeResult::E_ME_INTERNAL_ERROR;
	int32_t agcatt = 0;
	int32_t status = 0;
	int32_t ifbw = 0;
	int32_t mainlevel = 0;
	int32_t sublevel = 0;
	int32_t qlevel = 0;
	
	mForeControl.getSignalQuality(
		e_MeBand::E_ME_AM,
		e_MeTunerType::E_ME_MAIN_TUNER,
		e_result,
		qua.frequency,
		status,
		qua.level,
		qua.adjacent,
		qua.coChannel,
		qua.ifValue,
		ifbw,
		qua.mod,
		agcatt,
		mainlevel,
		sublevel,
		qlevel);
	
	if (e_result == e_MeResult::E_ME_OK ) {
		if ( 0 > agcatt ) {
			agcatt = 0;
		}
		uint32_t u32agcatt = static_cast<uint32_t>(agcatt);
		qua.inputAGC = static_cast<int32_t>((u32agcatt >> 2U ) & 0x0fU);
		qua.feadbackAGC = static_cast<int32_t>(u32agcatt & 0x03U);
		quality.push_back(qua);
	} else {
		e_result =  e_MeResult::E_ME_INVALID_STATE;
	}
	
	// TODO implement
	int32_t i32Size = 0;
	// CERT INT31-C 2019/3/19 Mgi5 Kamei
	size_t tempSize = quality.size();
	if(tempSize <= INT32_MAX){
		i32Size = static_cast<int32_t>(tempSize);
	}

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s frequency[%d] level[%d] adjacent[%d] ifValue[%d] coChannel[%d] mod[%d] inputAGC[%d] feadbackAGC[%d]",
													__func__, qua.frequency, qua.level, qua.adjacent, qua.ifValue, qua.coChannel, qua.mod, qua.inputAGC, qua.feadbackAGC);


	RadioHALCyclicLog::outputHALRADIOQuaAMParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_GETSIGNALQUALITYAMREPLY, e_result, i32Size, qua);
	_hidl_cb(e_result, quality);

	return Void();
}

Return<void> MelcoTunerDiag::getSignalQualityDAB(getSignalQualityDAB_cb _hidl_cb) {

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s start", __func__ );
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_GETSIGNALQUALITYDAB );

	uint8_t mainTuner = mForeControlDAB.getMainTuner();
	uint8_t subTuner = mForeControlDAB.getSubTuner();

	std::vector<t_MeDABSignalQuality> quality;

	t_MeDABSignalQuality qua = {};

	// set fixed parameter
	const e_MeResult e_result = e_MeResult::E_ME_OK;

	// set main(audio output) parameter
	// set parameter of tuner type
	if(mainTuner == DABTunerDef::C_DAB_TUN_RECEIVER_HANDLE_1 ){
		qua.type = e_MeTunerType::E_ME_MAIN_TUNER;
	} else {
		qua.type = e_MeTunerType::E_ME_SUB_TUNER;
	}
	// get reception quality of DAB.
	DABReceptionQuality& receptionQualityDAB = mForeControlDAB.getDABReceptionQualityIns();
	uint32_t ui32Freq = 0U;
	int32_t i32SignalLevel;
	int16_t i16sn;
	int32_t i32SignificantBer;
	int32_t i32ExponentBer;
	receptionQualityDAB.getDABReceptionQuality(ui32Freq, i32SignalLevel, i16sn, i32SignificantBer, i32ExponentBer);

	// set parameter of frequency
	if (static_cast<uint32_t>(INT32_MAX) >= ui32Freq) {
		qua.frequency = static_cast<int32_t>(ui32Freq);
	}

	// set parameter of level(dbm)
	qua.leveldbm = i32SignalLevel;
	
	if ( (INT32_MAX - 107) < i32SignalLevel ) {
		i32SignalLevel = INT32_MAX - 107;
	}
	// change level dbm to dbuV
	if( i32SignalLevel + 107 < 0 ) {
		i32SignalLevel = 0;
	} else if(i32SignalLevel + 107 > 120 ) {
		i32SignalLevel = 120;
	} else {
		i32SignalLevel = (i32SignalLevel + 107);
	}
	qua.level = i32SignalLevel;
	// set parameter of S/N
	qua.sn = static_cast<int32_t>(i16sn);
	// set parameter of BER Significant
	qua.berSignificant = i32SignificantBer;
	// set parameter of BER Exponent
	qua.berExponent = i32ExponentBer;

	BackupLastChDAB* pLastChDab = mForeControlDAB.getBackupLastChDAB();
	T_DAB_ENSEMBLE_INFO ensInfo = {};
	pLastChDab->getLastEnsInfo(ensInfo);

	// set parameter of ensembleId
	qua.ensembleId = static_cast<int32_t>(ensInfo.eId);
	// set parameter of ecc
	qua.ecc = static_cast<int32_t>(ensInfo.ecc);
	
	if(ensInfo.serviceInfo.size() > 0U ) {
		// set parameter of sid
		qua.sid = static_cast<int32_t>(ensInfo.serviceInfo[0].sID & 0x7FFFFFFFU);
		// set parameter of decodingStatus
		// temp process
		DABTune& rDABTune = mForeControlDAB.getDABTuneIns();
		if (true == rDABTune.getDABMutedFlg()) {
			qua.decodingStatus = 2;
		} else {
			qua.decodingStatus = 0;
		}
	}
	qua.audioTuner = 1;
	quality.push_back(qua);

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s fore freq[%d] level[%d] sn[%d] berSignificant[%d] "
		"berExponent[%d] ensembleId[0x%x] ecc[%d] sid[0x%x] decodingStatus[%d] audioTuner[%d]", 
		__func__,
		qua.frequency,
		qua.level,
		qua.sn,
		qua.berSignificant,
		qua.berExponent,
		qua.ensembleId,
		static_cast<int32_t>(static_cast<unsigned char>(qua.ecc)),
		qua.sid,
		static_cast<int32_t>(static_cast<unsigned char>(qua.decodingStatus)),
		static_cast<int32_t>(static_cast<unsigned char>(qua.audioTuner)));

	RadioHALCyclicLog::outputHALRADIOQuaDABParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_GETSIGNALQUALITYDABREPLY, e_result, qua);

	qua = {};
	// set sub(backsearch) parameter
	// set parameter of tuner type
	if(subTuner == DABTunerDef::C_DAB_TUN_RECEIVER_HANDLE_1 ){
		qua.type = e_MeTunerType::E_ME_MAIN_TUNER;
	} else {
		qua.type = e_MeTunerType::E_ME_SUB_TUNER;
	}
	// get reception quality of DAB.
	BackControlDAB& backControlDAB = mForeControlDAB.getBackControlDABIns();
	DABReceptionQuality& receptionQualityDABBack = backControlDAB.getDABReceptionQualityIns();
	receptionQualityDABBack.getDABReceptionQuality(ui32Freq, i32SignalLevel, i16sn, i32SignificantBer, i32ExponentBer);

	// set parameter of frequency
	if (static_cast<uint32_t>(INT32_MAX) >= ui32Freq) {
		qua.frequency = static_cast<int32_t>(ui32Freq);
	}

	// set parameter of level(dbm)
	qua.leveldbm = i32SignalLevel;
	
	if ((INT32_MAX - 107) < i32SignalLevel) {
		i32SignalLevel = INT32_MAX - 107;
	}
	// change level dbm to dbuV
	if ((i32SignalLevel + 107) < 0) {
		i32SignalLevel = 0;
	} else if ((i32SignalLevel + 107) > 120) {
		i32SignalLevel = 120;
	} else {
		i32SignalLevel = (i32SignalLevel + 107);
	}
	qua.level = i32SignalLevel;
	// set parameter of S/N
	qua.sn = static_cast<int32_t>(i16sn);
	// set parameter of BER Significant
	qua.berSignificant = i32SignificantBer;
	// set parameter of BER Exponent
	qua.berExponent = i32ExponentBer;

	qua.audioTuner = 0;
	quality.push_back(qua);

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s back freq[%d] level[%d] sn[%d] berSignificant[%d] "
		"berExponent[%d] ensembleId[0x%x] ecc[%d] sid[0x%x] decodingStatus[%d] audioTuner[%d]",
		__func__,
		qua.frequency,
		qua.level,
		qua.sn,
		qua.berSignificant,
		qua.berExponent,
		qua.ensembleId,
		static_cast<int32_t>(static_cast<unsigned char>(qua.ecc)),
		qua.sid,
		static_cast<int32_t>(static_cast<unsigned char>(qua.decodingStatus)),
		static_cast<int32_t>(static_cast<unsigned char>(qua.audioTuner)));

	RadioHALCyclicLog::outputHALRADIOQuaDABParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_GETSIGNALQUALITYDABREPLY, e_result, qua);

	_hidl_cb(e_result, quality);

	// TODO implement
    return Void();
}

Return<void> MelcoTunerDiag::getAntennaStatus(getAntennaStatus_cb _hidl_cb) {

	// CERT INT31-C 2019/3/13 Mgi5 Kamei
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s\n", __func__ );
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_GETANTENNASTATUS );

	std::vector<t_MeAntennaStatus> quality;
	e_MeResult e_result;

	mForeControl.getAntennaStatus(
		e_result,
		quality
	);

	if (e_result != e_MeResult::E_ME_OK ) {
		e_result =  e_MeResult::E_ME_INVALID_STATE;
	}
		
	// TODO implement
	int32_t i32Size = 0;
	// CERT INT31-C 2019/3/19 Mgi5 Kamei
	size_t tempSize = quality.size();
	if(tempSize <= INT32_MAX){
		i32Size = static_cast<int32_t>(tempSize);
	}
	RadioHALCyclicLog::outputHALRADIOQuaAntennaParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_GETANTENNASTATUSREPLY, e_result, i32Size, quality);
	_hidl_cb(e_result, quality);

	return Void();
}

Return<void> MelcoTunerDiag::getRadioHistoricalData(getRadioHistoricalData_cb _hidl_cb) {

	// CERT INT31-C 2019/3/13 Mgi5 Kamei
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s\n", __func__ );
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_GETRADIOHISTORICALDATA );
	
	std::vector<t_MeRadioHistoricalData> historicalData;
	t_MeRadioHistoricalData data;
	e_MeResult e_result;
	data.band = e_MeBand::E_ME_AM;
	
	mForeControl.getRadioHistoricalData(
		e_result,
		data.band,
		data.totalUsageTime
	);
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s result(0x%x) band(0x%x) totalUsageTime(%d)\n", __func__, e_result, data.band, data.totalUsageTime );
	if (e_result == e_MeResult::E_ME_OK ) {
		historicalData.push_back(data);
	}
	RadioHALCyclicLog::outputHALRADIOHisDataParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_GETRADIOHISTORICALDATAREPLY, e_result, 0, data);

	data.band = e_MeBand::E_ME_FM;
	mForeControl.getRadioHistoricalData(
		e_result,
		data.band,
		data.totalUsageTime
	);
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s result(0x%x) band(0x%x) totalUsageTime(%d)\n", __func__, e_result, data.band, data.totalUsageTime );
	if (e_result == e_MeResult::E_ME_OK ) {
		historicalData.push_back(data);
	}
	RadioHALCyclicLog::outputHALRADIOHisDataParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_GETRADIOHISTORICALDATAREPLY, e_result, 1, data);

	// Enable DAB
	if(true == mForeControl.getDABTunerFlag()) {
		data.band = e_MeBand::E_ME_DAB;
		mForeControl.getRadioHistoricalData(
			e_result,
			data.band,
			data.totalUsageTime
		);
		RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s result(0x%x) band(0x%x) totalUsageTime(%d)\n", __func__, e_result, data.band, data.totalUsageTime );
		if (e_result == e_MeResult::E_ME_OK ) {
			historicalData.push_back(data);
		}
		RadioHALCyclicLog::outputHALRADIOHisDataParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_GETRADIOHISTORICALDATAREPLY, e_result, 1, data);
	}

	_hidl_cb(e_result, historicalData);

	return Void();
}

Return<e_MeResult> MelcoTunerDiag::tune(const t_MeProgramSelector& program, e_MeScanTuner tuner, e_MeAudioMuteType mute) {

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s band(0x%x) type(0x%x) value(%" PRId64") tuner(0x%hhx) mute(0x%hhx)\n"
		, __func__, program.band, program.primaryId.type, program.primaryId.value, tuner, mute );
	RadioHALCyclicLog::outputHALRADIOdiagTune( RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_TUNE, program, tuner, mute);

	e_MeResult e_result = e_MeResult::E_ME_OK;
	if (true == mForeControlDAB.getFIMModeONFlag()) {
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s FIMMode ON error\n", __func__);
	} else if (e_MeResult::E_ME_OK != mForeControl.isDiagEngMode()) {
		e_result = e_MeResult::E_ME_INVALID_STATE;
	} else if ((e_MeBand::E_ME_AM == program.band) && (e_MeScanTuner::E_ME_SCAN_BACKTUNER == tuner)) {
		e_result = e_MeResult::E_ME_INVALID_ARGUMENTS;
	} else if ((e_MeBand::E_ME_DAB == program.band) && (e_MeScanTuner::E_ME_SCAN_BACKTUNER == tuner)) {
		const bool freqtuneFlag = true;
		DABReqBackDiagTune* reqDABBackDiag = new DABReqBackDiagTune(program,mute,freqtuneFlag);
		if (reqDABBackDiag == nullptr) {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s new DABReqBackDiagTune error\n", __func__);
			e_result = e_MeResult::E_ME_INTERNAL_ERROR;
		} else {
			BackControlDAB& rBackDAB = mForeControlDAB.getBackControlDABIns();
			const bool ret = reqDABBackDiag->checkParameter(mForeControlDAB);
			if (ret == true) {
				// historical data update
				//mForeControl.updateRadioHistoricalTime(program.band);
				// update tuner use state.
				//mForeControl.updateTunerUseState(program.band);
				rBackDAB.addRequest(reqDABBackDiag);
			} else {
				e_result = e_MeResult::E_ME_INVALID_ARGUMENTS;
				delete reqDABBackDiag;
			}
		}
	} else if (e_MeBand::E_ME_DAB == program.band) {
		const bool freqtuneFlag = true;
		DABReqDiagTune* reqDABDiag = new DABReqDiagTune(program,mute,freqtuneFlag);
		if (reqDABDiag == nullptr) {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s new DABReqDiagTune error\n", __func__);
			e_result = e_MeResult::E_ME_INTERNAL_ERROR;
		} else {
			const bool ret = reqDABDiag->checkParameter(mForeControlDAB);
			if (ret == true){
				// historical data update
				mForeControl.updateRadioHistoricalTime(program.band);
				// update tuner use state.
				mForeControl.updateTunerUseState(program.band);
				mForeControlDAB.addRequest(reqDABDiag);
			} else {
				e_result = e_MeResult::E_ME_INVALID_ARGUMENTS;
				delete reqDABDiag;
			}
		}
	} else {

		// check parameter
		if ( e_MeScanTuner::E_ME_SCAN_BACKTUNER == tuner ) {
			// tune event class create
			ReqTuneforBack* reqTuneforBack = new ReqTuneforBack(program, static_cast<uint8_t>(mute), static_cast<e_MeTunerType>(tuner));
			if( reqTuneforBack == nullptr){
				RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s new ReqTuneforBack error\n", __func__);
				e_result = e_MeResult::E_ME_INTERNAL_ERROR;
			} else {
				bool ret = reqTuneforBack->checkParameter(mForeControl.getBackCtrlIns());
				if( ret == true ){
					// send message to BackControl thread
					// CERT PRE31-C 2019/03/15 Mgi5 Kowada
					BackControl& rBack = mForeControl.getBackCtrlIns();
					rBack.addRequest(reqTuneforBack);
				} else {
					RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s parameter error\n", __func__);
					delete reqTuneforBack;
					e_result = e_MeResult::E_ME_INVALID_ARGUMENTS;
				}
			}
		} else {
			// tune event class create
			ReqTune* reqTune = new ReqTune(program, static_cast<uint8_t>(mute), static_cast<e_MeTunerType>(tuner));
			if( reqTune == nullptr){
				RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s new ReqTune error\n", __func__);
				e_result = e_MeResult::E_ME_INTERNAL_ERROR;
			} else {
				bool ret = reqTune->checkParameter(mForeControl);
				if( ret == true ){
					reqTune->checkBandforDiag(mForeControl,program.band);
					// send message to ForeControl thread
					mForeControl.addRequest(reqTune);
				} else {
					RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s parameter error\n", __func__);
					delete reqTune;
					e_result = e_MeResult::E_ME_INVALID_ARGUMENTS;
				}
			}
		}
	}
	
	// TODO implement
	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_TUNEREPLY, e_result);
	return e_result;
}

Return<e_MeResult> MelcoTunerDiag::step(bool directionUp, bool skipSubChannel, e_MeBand band, e_MeScanTuner tuner) {

	e_MeResult e_result = e_MeResult::E_ME_OK;
	// CERT INT31-C 2019/3/13 Mgi5 Kamei
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s directionUp(%d) skipSubChannel(%d) band(%d) tuner(%hhu) \n", __func__, directionUp, skipSubChannel, band, tuner );
	uint8_t upFlg = 0U;
	if(true == directionUp){
		upFlg = 1U;
	}
	uint8_t skipSubchFlg = 0U;
	if(true == skipSubChannel){
		skipSubchFlg = 1U;
	}
	RadioHALCyclicLog::outputHALRADIOdiagStepParam( RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_STEP, upFlg, skipSubchFlg, band, tuner );

	if(true == mForeControlDAB.getFIMModeONFlag()) {
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s FIMMode ON error\n", __func__);
	} else if ( e_MeResult::E_ME_OK != mForeControl.isDiagEngMode() ) {
		e_result = e_MeResult::E_ME_INVALID_STATE;
	} else if ( (e_MeBand::E_ME_AM == band) && (e_MeScanTuner::E_ME_SCAN_BACKTUNER == tuner) ) {
		e_result = e_MeResult::E_ME_INVALID_ARGUMENTS;
	} else if (e_MeBand::E_ME_DAB == band){
		DABReqDiagStep* diagStep = new DABReqDiagStep(directionUp);
		if( diagStep == nullptr ){
				RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s new diagStep error\n", __func__);
				e_result = e_MeResult::E_ME_INTERNAL_ERROR;
		} else {
			const bool checkRet = diagStep->checkParameter(mForeControlDAB);
			if (true == checkRet) {
				// historical data update
				mForeControl.updateRadioHistoricalTime(band);
				// update tuner use state.
				mForeControl.updateTunerUseState(band);

				mForeControlDAB.addRequest(diagStep);
			} else {
				delete diagStep;
				e_result = e_MeResult::E_ME_INVALID_ARGUMENTS;
			}
		}
	} else {

		// get lastch
		t_MeProgramIdentifier startFreq ={0,0};
		if(e_MeBand::E_ME_AM == band) {
			BackupLastChAM* pLastChAM = mForeControl.getBackupLastChAM();
			BackupRegionConfigAM* pRegionConfigAM = mForeControl.getBackupRegionConfigAM();
			const t_MeProgramInfo& prgInfo = pLastChAM->getLastCh();
			const t_MeAmFmBandRange& regionConfigAM = pRegionConfigAM->getAmBandRange();
			startFreq.type = static_cast<int32_t>(e_MeIdentifierType::E_ME_AMFM_FREQUENCY);
			if(prgInfo.physicallyTunedTo.type == static_cast<int32_t>(e_MeIdentifierType::E_ME_INVALID)) {
				startFreq.value = static_cast<int64_t>(regionConfigAM.lowerBound);
			} else {
				startFreq.value = prgInfo.physicallyTunedTo.value;
			}
		} else if(e_MeBand::E_ME_FM == band) {
			BackupLastChFM* pLastChFM = mForeControl.getBackupLastChFM();
			BackupRegionConfigFM* pRegionConfigFM = mForeControl.getBackupRegionConfigFM();
			t_MeProgramInfo prgInfo = {};
			pLastChFM->getLastCh(prgInfo);
			const t_MeAmFmBandRange& regionConfigFM = pRegionConfigFM->getFmBandRange();
			startFreq.type = static_cast<int32_t>(e_MeIdentifierType::E_ME_AMFM_FREQUENCY);
			if(prgInfo.physicallyTunedTo.type == static_cast<int32_t>(e_MeIdentifierType::E_ME_INVALID)) {
				startFreq.value = static_cast<int64_t>(regionConfigFM.lowerBound);
			} else {
				startFreq.value = prgInfo.physicallyTunedTo.value;
			}
		} else {
			// T.B.D
		}
		if ( e_MeScanTuner::E_ME_SCAN_BACKTUNER == tuner ) {
			// step event class create
			ReqStepforBack* reqStepforBack = new ReqStepforBack(directionUp, startFreq, 1, static_cast<e_MeTunerType>(tuner));
			if( reqStepforBack == nullptr ){
				RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s new reqStepforBack error\n", __func__);
				e_result = e_MeResult::E_ME_INTERNAL_ERROR;
			} else {

				// send message to ForeControl thread
				// CERT PRE31-C 2019/03/15 Mgi5 Kowada
				BackControl& rBack = mForeControl.getBackCtrlIns();
				rBack.addRequest(reqStepforBack);
			}
		} else {
			// historical data update
			mForeControl.updateRadioHistoricalTime(band);

			// update tuner use state.
			mForeControl.updateTunerUseState(band);

			// step event class create
			ReqStep* reqStep = new ReqStep(directionUp, startFreq, 1, static_cast<e_MeTunerType>(tuner));
			if( reqStep == nullptr ){
				RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s new reqStep error\n", __func__);
				e_result = e_MeResult::E_ME_INTERNAL_ERROR;
			} else {
				reqStep->checkBandforDiag(mForeControl,band);
				// send message to ForeControl thread
				mForeControl.addRequest(reqStep);
			}
		}
	}

	// TODO implement
	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_STEPREPLY, e_result);
	return e_result;
}

Return<e_MeResult> MelcoTunerDiag::seek(bool directionUp, bool skipSubChannel, e_MeBand band, e_MeScanTuner tuner) {

	e_MeResult e_result = e_MeResult::E_ME_OK;
	// CERT INT31-C 2019/3/13 Mgi5 Kamei
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s directionUp(0x%x) skipSubChannel(0x%x) band(0x%x) tuner(0x%hhx) \n", __func__, directionUp, skipSubChannel, band, tuner );
	uint8_t upFlg = 0U;
	if(true == directionUp){
		upFlg = 1U;
	}
	uint8_t skipSubchFlg = 0U;
	if(true == skipSubChannel){
		skipSubchFlg = 1U;
	}
	RadioHALCyclicLog::outputHALRADIOdiagStepParam( RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_SEEK, upFlg, skipSubchFlg, band, tuner );

	if(true == mForeControlDAB.getFIMModeONFlag()) {
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s FIMMode ON error\n", __func__);
	} else if ( e_MeResult::E_ME_OK != mForeControl.isDiagEngMode() ) {
		e_result = e_MeResult::E_ME_INVALID_STATE;
	} else if ( e_MeScanTuner::E_ME_SCAN_FORETUNER != tuner ) {
		e_result = e_MeResult::E_ME_INVALID_ARGUMENTS;
	} else if(e_MeBand::E_ME_DAB == band) {
		DABReqDiagSeek* diagSeek = new DABReqDiagSeek(directionUp);
		if( diagSeek == nullptr ){
				RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s new diagSeek error\n", __func__);
				e_result = e_MeResult::E_ME_INTERNAL_ERROR;
		} else {
			const bool checkRet = diagSeek->checkParameter(mForeControlDAB);
			if (true == checkRet) {
				// historical data update
				mForeControl.updateRadioHistoricalTime(band);
				// update tuner use state.
				mForeControl.updateTunerUseState(band);

				mForeControlDAB.addRequest(diagSeek);
			} else {
				delete diagSeek;
				e_result = e_MeResult::E_ME_INVALID_ARGUMENTS;
			}
		}
	} else {
		// historical data update
		mForeControl.updateRadioHistoricalTime(band);

		// update tuner use state.
		mForeControl.updateTunerUseState(band);

		// get lastch
		t_MeProgramIdentifier startFreq ={0,0};
		if(e_MeBand::E_ME_AM == band){
			BackupLastChAM* pLastChAM = mForeControl.getBackupLastChAM();
			BackupRegionConfigAM* pRegionConfigAM = mForeControl.getBackupRegionConfigAM();
			const t_MeProgramInfo& prgInfo = pLastChAM->getLastCh();
			const t_MeAmFmBandRange& regionConfigAM = pRegionConfigAM->getAmBandRange();
			startFreq.type = static_cast<int32_t>(e_MeIdentifierType::E_ME_AMFM_FREQUENCY);
			if(prgInfo.physicallyTunedTo.type == static_cast<int32_t>(e_MeIdentifierType::E_ME_INVALID)) {
				startFreq.value = static_cast<int64_t>(regionConfigAM.lowerBound);
			} else {
				startFreq.value = prgInfo.physicallyTunedTo.value;
			}
		}else if(e_MeBand::E_ME_FM == band){
			BackupLastChFM* pLastChFM = mForeControl.getBackupLastChFM();
			BackupRegionConfigFM* pRegionConfigFM = mForeControl.getBackupRegionConfigFM();
			t_MeProgramInfo prgInfo = {};
			pLastChFM->getLastCh(prgInfo);
			const t_MeAmFmBandRange& regionConfigFM = pRegionConfigFM->getFmBandRange();
			startFreq.type = static_cast<int32_t>(e_MeIdentifierType::E_ME_AMFM_FREQUENCY);
			if(prgInfo.physicallyTunedTo.type == static_cast<int32_t>(e_MeIdentifierType::E_ME_INVALID)) {
				startFreq.value = static_cast<int64_t>(regionConfigFM.lowerBound);
			} else {
				startFreq.value = prgInfo.physicallyTunedTo.value;
			}
		} else {
			// T.B.D
		}

		// seek event class create
		ReqSeek* reqSeek = new ReqSeek(directionUp, skipSubChannel, startFreq);
		if( reqSeek == nullptr ){
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s new reqSeek error\n", __func__);
			e_result = e_MeResult::E_ME_INTERNAL_ERROR;
		} else {
			reqSeek->checkBandforDiag(mForeControl, band);
			// send message to ForeControl thread
			mForeControl.addRequest(reqSeek);
		}
	}

	// TODO implement
	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_SEEKREPLY, e_result);
	return e_result;
}

Return<e_MeResult> MelcoTunerDiag::setBand(e_MeBand band) {

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s band(0x%x)\n", __func__, band );
	RadioHALCyclicLog::outputHALRADIOband( RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_SETBAND, band );

	e_MeResult e_result = e_MeResult::E_ME_OK;
	if(true == mForeControlDAB.getFIMModeONFlag()) {
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s FIMMode ON error\n", __func__);
	} else if ( e_MeResult::E_ME_OK != mForeControl.isDiagEngMode() ) {
		e_result = e_MeResult::E_ME_INVALID_STATE;
	} else {
	
		// setBand event class create
		ReqSetBand* reqSetBand = new ReqSetBand(band);
		if( reqSetBand == nullptr ){
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s new reqSetBand error\n", __func__);
			e_result = e_MeResult::E_ME_INTERNAL_ERROR;
		} else {

			// send message to ForeControl thread
			mForeControl.addRequest(reqSetBand);
		}
	}

	// TODO implement
	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_SETBANDREPLY, e_result);
	return e_result;
}

Return<void> MelcoTunerDiag::cancel(e_MeCancelType canceltype) {

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s canceltype(0x%hhx)\n", __func__, canceltype );
	RadioHALCyclicLog::outputHALRADIOcancel( RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_CANCEL, canceltype );

	if(true == mForeControlDAB.getFIMModeONFlag()) {
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s FIMMode ON error\n", __func__);
	} else if ( e_MeResult::E_ME_OK != mForeControl.isDiagEngMode() ) {
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s not diag/eng mode\n", __func__);
	} else {
		BackupLastBand* pLastband = mForeControl.getBackupLastBand();
		const e_MeBand nowBand = pLastband->getBand();
		if (e_MeBand::E_ME_DAB == nowBand) {
			DABReqCancel* reqCancel = new DABReqCancel();
			if( reqCancel == nullptr ){
				RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s new DABReqCancel error\n", __func__);
			} else {
				// send message to ForeControl thread
				mForeControlDAB.addRequest(reqCancel);
			}
		}

		// cancel event class create
		ReqCancel* reqCancel = new ReqCancel(canceltype);
		if( reqCancel == nullptr ){
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s new reqCancel error\n", __func__);
		} else {

			// send message to ForeControl thread
			mForeControl.addRequest(reqCancel);
		}
	}

	// TODO implement
	return Void();
}

Return<void> MelcoTunerDiag::getProgramInformation(getProgramInformation_cb _hidl_cb) {

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s _hidl_cb(%p)\n", __func__, &_hidl_cb);
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_GETPROGRAMINFORMATION );

	// TODO implement get currentprograminfo from foreControl
	
	// send onCurrentProgramChanged.
	t_MeProgramInfo programInfo;
	e_MeResult	e_result;
	
	// ReqgetProgramInformation* class create
	ReqgetProgramInformation reqGetProgramInfo;

#ifdef UNITTEST_BROADCASTRADIO_MELCO
	e_result = e_MeResult::E_ME_INVALID_STATE;
#else
	// get Current Program Information
	reqGetProgramInfo.getProgramInformation(mForeControl, mForeControlDAB, e_result, programInfo);
#endif // UNITTEST_BROADCASTRADIO_MELCO
	
	// callback execute
	RadioHALCyclicLog::outputHALRADIOResultInfoParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_GETPROGRAMINFORMATIONREPLY, e_result, programInfo);
	
	_hidl_cb(e_result, programInfo);

	// TODO implement
	return Void();
}

Return<e_MeResult> MelcoTunerDiag::deviceWrite(int32_t length, const hidl_string& writeData) {

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s length(%d) writeData(%p)\n", __func__, length, &writeData);
	RadioHALCyclicLog::outputHALRADIOdeviceRdWt( RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_DEVICEWRITE, length, writeData );

	e_MeResult e_result;
	
	// deviceWrite is valid only when user_debug
#ifdef RADIOHAL_USER_DEBUG
	if(true == mForeControlDAB.getFIMModeONFlag()) {
		e_result = e_MeResult::E_ME_INVALID_STATE;
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s FIMMode ON error\n", __func__);
	} else {
		mForeControl.deviceWrite(length,writeData,e_result);
	}
#else
	e_result = e_MeResult::E_ME_INVALID_STATE;
#endif

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s result(%d)\n", __func__, e_result);
	RadioHALCyclicLog::outputHALRADIOResultParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_DEVICEWRITEREPLY, e_result);
	return e_result;
}

Return<void> MelcoTunerDiag::deviceRead(int32_t length, const hidl_string& readAddr, deviceRead_cb _hidl_cb) {

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s length(%d) readAddr(%p) _hidl_cb(%p)\n"
		, __func__, length, &readAddr, &_hidl_cb);
	RadioHALCyclicLog::outputHALRADIOdeviceRdWt( RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_DEVICEREAD, length, readAddr );

	bool invalidFlag = false;

	// if no user_debug, checkParameter
#ifndef RADIOHAL_USER_DEBUG
	if(true == mForeControlDAB.getFIMModeONFlag()) {
		RadioHALLog::DLOG_RADIO_SERIAL_WARN("MelcoTunerDiag::%s FIMMode ON error\n", __func__);
	} else {
		invalidFlag = mForeControl.checkDeviceReadParam(length,readAddr);
	}
#endif

	e_MeResult e_result;
	int32_t datalen;
	std::string readData;
	if(false == invalidFlag) {
		mForeControl.deviceRead(length,readAddr,e_result,datalen,readData);
	} else {
		e_result = e_MeResult::E_ME_INVALID_STATE;
		datalen = 1;
		readData = "0";
	}
	const char* pStr = readData.c_str();
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s result(%d) readData(%s) dataLen(%d)\n", __func__, e_result, pStr, datalen);
	RadioHALCyclicLog::outputHALRADIODevReadParam(RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_DEVICEREADREPLY, e_result, datalen, readData);
	_hidl_cb(e_result, datalen,readData);

	// TODO implement
	return Void();
}

Return<void> MelcoTunerDiag::getTunerUseState(getTunerUseState_cb _hidl_cb) {
    
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s \n", __func__);
	RadioHALCyclicLog::outputHALRADIONoParam(RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_GETTUNERUSESTATE );

	std::vector<t_MeTunerUseStatus> tunerUseStateList;

	ReqGetTunerUseState tunerUseStateIns;
	tunerUseStateIns.getTunerUseState(mForeControl, tunerUseStateList);

	const size_t listNum = tunerUseStateList.size();
	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s tunerUseStateList num[%zu]\n", __func__, listNum);
	for ( size_t i = 0U; i < listNum; i++ ) {
		RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s Band(%d) type(%hhd) tunerUseStatus(%hhd)\n"
								, __func__, tunerUseStateList[i].band, tunerUseStateList[i].type, tunerUseStateList[i].tunerUseStatus );
		RadioHALCyclicLog::outputHALRADIOTunerUseStateReply(RadioHALCyclicLog::C_LOGID_MELCOBROADCASTRADIO_GETTUNERUSESTATEREPLY, tunerUseStateList[i]);
	}
	
	_hidl_cb(e_MeResult::E_ME_OK, tunerUseStateList);

	return Void();
}

Return<void> MelcoTunerDiag::getVendorStatus(int32_t type, getVendorStatus_cb _hidl_cb) {

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s type[%d]\n", __func__, type);

	std::vector<std::string> vendorStatusList;

	ReqGetVendorStatus vendorStatusIns;
	vendorStatusIns.getVendorStatus(mForeControl, type, vendorStatusList);
#if 0
	//vendorStatusIns.getEPGVendorStatus(mForeControl, type, vendorStatusList);
#endif
	std::vector<hidl_string> vendorStatusOutList;
	for(size_t i=0U; i<vendorStatusList.size(); i++ ) {
		vendorStatusOutList.push_back(vendorStatusList[i]);
		const char* pStr = vendorStatusList[i].c_str();
		RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s [%zu] vendorStatus(%s)\n", __func__, i, pStr );
	}

	_hidl_cb(e_MeResult::E_ME_OK, vendorStatusOutList);

    // TODO implement
    return Void();
}

Return<void> MelcoTunerDiag::close() {

	RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("MelcoTunerDiag::%s\n", __func__ );
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_MELCOTUNERDIAG_CLOSE );

	mForeControl.clearDiagSessionCallback();

	// TODO implement
	return Void();
}


// Methods from ::android::hidl::base::V1_0::IBase follow.

//IMelcoTunerDiag* HIDL_FETCH_IMelcoTunerDiag(const char* /* name */) {
//	return new MelcoTunerDiag();
//}

}  // namespace implementation
}  // namespace V1_0
}  // namespace melco
}  // namespace broadcastradio
}  // namespace hardware
}  // namespace android
