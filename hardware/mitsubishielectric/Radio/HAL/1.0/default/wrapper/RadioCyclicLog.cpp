///
/// @file		RadioCyclicLog.cpp
/// @brief		RadioCyclicLog class source file
/// @author		K.Nagaoka
/// @date		2018/10/16
/// @version	(version, date, revision author, revision content)
/// @version	0.00,	2018/10/16,	K.Nagaoka,	Initial version
/// @version	0.01,	2019/01/23	Y.Kageyama,	PhaseDiversity support
/// @internal
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
///

// ***************************************************************************
// Include definition
// ***************************************************************************
#include "DABTunerDef.h"
#include "RadioHALLog.h"
#include "RadioHALCyclicLog.h"
#include "RadioCyclicLog.h"
#include "RadioCpuCommand.h"
#include "AreaConfig.h"
// ***************************************************************************
// Macro definition
// ***************************************************************************


// ***************************************************************************
// Constant definition (as for declaration a header file)
// ***************************************************************************


// ***************************************************************************
// Function definition
// ***************************************************************************


namespace android {
namespace hardware {
namespace broadcastradio {
namespace melco {
namespace V1_0 {
namespace implementation {

uint8_t RadioCyclicLog::m_DABAudioFlag = 0xFFU;
uint8_t RadioCyclicLog::m_DABDecodeStatus = 0xFFU;

// ***************************************************************************
// @~english
// Initialize member variable<br>
// @brief		Constructor
// @param		
// @~japanese
// メンバ変数の初期化を行う<br>
// @brief		コンストラクタ
// @param		
// @~
	RadioCyclicLog::RadioCyclicLog()
	{
#ifdef LOGDOG_CYCLIC_SUPPORT

		// Register callback
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIONoParam(static_cast<CyclicLogCallbackOutputHALRADIONoParam>(outputHALRADIONoParam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOSendCommand(static_cast<CyclicLogCallbackOutputHALRADIOSendCommand>(outputHALRADIOSendCommand));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOReciveCommand(static_cast<CyclicLogCallbackOutputHALRADIOReciveCommand>(outputHALRADIOReciveCommand));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIORDSNotification(static_cast<CyclicLogCallbackOutputHALRADIORDSNotification>(outputHALRADIORDSNotification));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOReceptionQuality(static_cast<CyclicLogCallbackOutputHALRADIOReceptionQuality>(outputHALRADIOReceptionQuality));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOPropertiesReplyParam(static_cast<CyclicLogCallbackOutputHALRADIOPropertiesReplyParam>(outputHALRADIOPropertiesReplyParam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOINT8Param(static_cast<CyclicLogCallbackOutputHALRADIOINT8Param>(outputHALRADIOINT8Param));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOBackupDabTunerState(static_cast<CyclicLogCallbackOutputHALRADIOBackupDabTunerState>(outputHALRADIOBackupDabTunerState));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOUINT8Param(static_cast<CyclicLogCallbackOutputHALRADIOUINT8Param>(outputHALRADIOUINT8Param));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOUINT8Param2(static_cast<CyclicLogCallbackOutputHALRADIOUINT8Param2>(outputHALRADIOUINT8Param2));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOINT32Param(static_cast<CyclicLogCallbackOutputHALRADIOINT32Param>(outputHALRADIOINT32Param));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOResultParam(static_cast<CyclicLogCallbackOutputHALRADIOResultParam>(outputHALRADIOResultParam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOAmFmRegionConfigParam(static_cast<CyclicLogCallbackOutputHALRADIOAmFmRegionConfigParam>(outputHALRADIOAmFmRegionConfigParam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOResultINT8Param(static_cast<CyclicLogCallbackOutputHALRADIOResultINT8Param>(outputHALRADIOResultINT8Param));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOResultInfoParam(static_cast<CyclicLogCallbackOutputHALRADIOResultInfoParam>(outputHALRADIOResultInfoParam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOInfoParam(static_cast<CyclicLogCallbackOutputHALRADIOInfoParam>(outputHALRADIOInfoParam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOINT8ListParam(static_cast<CyclicLogCallbackOutputHALRADIOINT8ListParam>(outputHALRADIOINT8ListParam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOProgramListUpdatedParam(static_cast<CyclicLogCallbackOutputHALRADIOProgramListUpdatedParam>(outputHALRADIOProgramListUpdatedParam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIODevReadParam(static_cast<CyclicLogCallbackOutputHALRADIODevReadParam>(outputHALRADIODevReadParam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOTunerStateParam(static_cast<CyclicLogCallbackOutputHALRADIOTunerStateParam>(outputHALRADIOTunerStateParam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOQuaFMParam(static_cast<CyclicLogCallbackOutputHALRADIOQuaFMParam>(outputHALRADIOQuaFMParam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOQuaAMParam(static_cast<CyclicLogCallbackOutputHALRADIOQuaAMParam>(outputHALRADIOQuaAMParam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOQuaDABParam(static_cast<CyclicLogCallbackOutputHALRADIOQuaDABParam>(outputHALRADIOQuaDABParam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOQuaAntennaParam(static_cast<CyclicLogCallbackOutputHALRADIOQuaAntennaParam>(outputHALRADIOQuaAntennaParam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOHisDataParam(static_cast<CyclicLogCallbackOutputHALRADIOHisDataParam>(outputHALRADIOHisDataParam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOListUpdatedParam(static_cast<CyclicLogCallbackOutputHALRADIOListUpdatedParam>(outputHALRADIOListUpdatedParam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOgetImage(static_cast<CyclicLogCallbackOutputHALRADIOgetImage>(outputHALRADIOgetImage));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOregisterAnnouncement(static_cast<CyclicLogCallbackOutputHALRADIOregisterAnnouncement>(outputHALRADIOregisterAnnouncement));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOfactorySetting(static_cast<CyclicLogCallbackOutputHALRADIOfactorySetting>(outputHALRADIOfactorySetting));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOtune(static_cast<CyclicLogCallbackOutputHALRADIOtune>(outputHALRADIOtune));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOinterruptTune(static_cast<CyclicLogCallbackOutputHALRADIOinterruptTune>(outputHALRADIOinterruptTune));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOscan(static_cast<CyclicLogCallbackOutputHALRADIOscan>(outputHALRADIOscan));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOseek(static_cast<CyclicLogCallbackOutputHALRADIOseek>(outputHALRADIOseek));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOstep(static_cast<CyclicLogCallbackOutputHALRADIOstep>(outputHALRADIOstep));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOcancel(static_cast<CyclicLogCallbackOutputHALRADIOcancel>(outputHALRADIOcancel));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOisConfigFlagSet(static_cast<CyclicLogCallbackOutputHALRADIOisConfigFlagSet>(outputHALRADIOisConfigFlagSet));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOsetConfigFlag(static_cast<CyclicLogCallbackOutputHALRADIOsetConfigFlag>(outputHALRADIOsetConfigFlag));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOgetProgramList(static_cast<CyclicLogCallbackOutputHALRADIOgetProgramList>(outputHALRADIOgetProgramList));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOcancelAnnouncement(static_cast<CyclicLogCallbackOutputHALRADIOcancelAnnouncement>(outputHALRADIOcancelAnnouncement));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOsetAmFmRegionConfig(static_cast<CyclicLogCallbackOutputHALRADIOsetAmFmRegionConfig>(outputHALRADIOsetAmFmRegionConfig));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOband(static_cast<CyclicLogCallbackOutputHALRADIOband>(outputHALRADIOband));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOsetFilterMetadata(static_cast<CyclicLogCallbackOutputHALRADIOsetFilterMetadata>(outputHALRADIOsetFilterMetadata));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOstartDiagEngMode(static_cast<CyclicLogCallbackOutputHALRADIOstartDiagEngMode>(outputHALRADIOstartDiagEngMode));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOdiagTune(static_cast<CyclicLogCallbackOutputHALRADIOdiagTune>(outputHALRADIOdiagTune));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOdiagStepParam(static_cast<CyclicLogCallbackOutputHALRADIOdiagStepParam>(outputHALRADIOdiagStepParam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOdeviceRdWt(static_cast<CyclicLogCallbackOutputHALRADIOdeviceRdWt>(outputHALRADIOdeviceRdWt));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOBackupu8param(static_cast<CyclicLogCallbackOutputHALRADIOBackupu8param>(outputHALRADIOBackupu8param));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOBackupu32param(static_cast<CyclicLogCallbackOutputHALRADIOBackupu32param>(outputHALRADIOBackupu32param));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOBackupAMLastparam(static_cast<CyclicLogCallbackOutputHALRADIOBackupAMLastparam>(outputHALRADIOBackupAMLastparam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOBackupFMLastWriteparam(static_cast<CyclicLogCallbackOutputHALRADIOBackupFMLastWriteparam>(outputHALRADIOBackupFMLastWriteparam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOBackupFMLastReadparam(static_cast<CyclicLogCallbackOutputHALRADIOBackupFMLastReadparam>(outputHALRADIOBackupFMLastReadparam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOBackupHistparam(static_cast<CyclicLogCallbackOutputHALRADIOBackupHistparam>(outputHALRADIOBackupHistparam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOBackupRegionConfparam(static_cast<CyclicLogCallbackOutputHALRADIOBackupRegionConfparam>(outputHALRADIOBackupRegionConfparam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOBackupRegionFMConfparam(static_cast<CyclicLogCallbackOutputHALRADIOBackupRegionFMConfparam>(outputHALRADIOBackupRegionFMConfparam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOBackupTunerConfparam(static_cast<CyclicLogCallbackOutputHALRADIOBackupTunerConfparam>(outputHALRADIOBackupTunerConfparam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOsetPhaseDiversitySetting(static_cast<CyclicLogCallbackOutputHALRADIOsetPhaseDiversitySetting>(outputHALRADIOsetPhaseDiversitySetting));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOSendToDABTunerCmd(static_cast<CyclicLogCallbackOutputHALRADIOSendToDABTunerCmd>(outputHALRADIOSendToDABTunerCmd));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOResReplyFromDABTuner(static_cast<CyclicLogCallbackOutputHALRADIOResReplyFromDABTuner>(outputHALRADIOResReplyFromDABTuner));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOBackupDABLastReadWriteparam(static_cast<CyclicLogCallbackOutputHALRADIOBackupDABLastReadWriteparam>(outputHALRADIOBackupDABLastReadWriteparam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOTunerUseStateParam(static_cast<CyclicLogCallbackOutputHALRADIOTunerUseStateParam>(outputHALRADIOTunerUseStateParam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOTunerUseStateReply(static_cast<CyclicLogCallbackOutputHALRADIOTunerUseStateReply>(outputHALRADIOTunerUseStateReply));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOVINT32Param(static_cast<CyclicLogCallbackOutputHALRADIOVINT32Param>(outputHALRADIOVINT32Param));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOVUINT8Param(static_cast<CyclicLogCallbackOutputHALRADIOVUINT8Param>(outputHALRADIOVUINT8Param));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOQtyNotDAB(static_cast<CyclicLogCallbackOutputHALRADIOQtyNotDAB>(outputHALRADIOQtyNotDAB));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOLinkingOptions(static_cast<CyclicLogCallbackOutputHALRADIOLinkingOptions>(outputHALRADIOLinkingOptions));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIOEpgParam(static_cast<CyclicLogCallbackOutputHALRADIOEpgParam>(outputHALRADIOEpgParam));
		RadioHALCyclicLog::RegisterCallbackOutputHALRADIO_SDRCyclic(static_cast<CyclicLogCallbackOutputHALRADIO_SDRCyclic>(outputHALRADIO_SDRCyclic));
		int ret = 0;
		// HAL_RADIO instance cerate
		// CERT PRE31-C 2019/03/15 Mgi5 Kowada
		LogdogCyclic& rLogdogHAL = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO);
		ret = rLogdogHAL.initialize();
		if(ret != 0) {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("RadioCyclicLog::RadioCyclicLog rLogdogHAL.initialize() error.");
		}
		
		// MON_RADIO instance cerate
		LogdogCyclic& rLogdogMON = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_MONRADIO);
		ret = rLogdogMON.initialize();
		if(ret != 0) {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("RadioCyclicLog::RadioCyclicLog rLogdogMON.initialize() error.");
		}
		
		// HAL_RADIO_RDS instance cerate
		LogdogCyclic& rLogdogRDS = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_RDS);
		ret = rLogdogRDS.initialize();
		if(ret != 0) {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("RadioCyclicLog::RadioCyclicLog rLogdogRDS.initialize() error.");
		}
		
		// HAL_RADIO_DAB instance cerate
		LogdogCyclic& rLogdogDAB = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB);
		ret = rLogdogDAB.initialize();
		if(ret != 0) {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("RadioCyclicLog::RadioCyclicLog rLogdogDAB.initialize() error.");
		}
		
		// MON_RADIO_DAB instance cerate
		LogdogCyclic& rLogdogDABMON = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_MON_RADIO_DAB);
		ret = rLogdogDABMON.initialize();
		if(ret != 0) {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("RadioCyclicLog::RadioCyclicLog rLogdogDABMON.initialize() error.");
		}

		// HAL_RADIO_SDR instance cerate
		LogdogCyclic& rLogdogSDR = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR);
		ret = rLogdogSDR.initialize();
		if(ret != 0) {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("RadioCyclicLog::RadioCyclicLog rLogdogSDR.initialize() error.");
		}

		// HAL_RADIO_IMPORTANT instance cerate
		LogdogCyclic& rLogdogIMPORTANT = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_IMPORTANT);
		ret = rLogdogIMPORTANT.initialize();
		if(ret != 0) {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("RadioCyclicLog::RadioCyclicLog rLogdogIMPORTANT.initialize() error.");
		}

		// HAL_RADIO_AUDIO instance cerate
		LogdogCyclic& rLogdogAUDIO = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_AUDIO);
		ret = rLogdogAUDIO.initialize();
		if(ret != 0) {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("RadioCyclicLog::RadioCyclicLog rLogdogAUDIO.initialize() error.");
		}

#endif
	}

// ***************************************************************************
// @~english
// Destruction processing<br>
// @brief		Destructor
// @~japanese
// 破棄処理を行う<br>
// @brief		デストラクタ
// @~
	RadioCyclicLog::~RadioCyclicLog()
	{
#ifdef LOGDOG_CYCLIC_SUPPORT
		int ret = 0;
		// HAL_RADIO instance terminate
		// CERT PRE31-C 2019/03/15 Mgi5 Kowada
		LogdogCyclic& rLogdogHAL = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO);
		ret = rLogdogHAL.terminate();
		if(ret != 0) {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("RadioCyclicLog::RadioCyclicLog rLogdogHAL.terminate() error.");
		}

		// MON_RADIO instance terminate
		LogdogCyclic& rLogdogMON = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_MONRADIO);
		ret = rLogdogMON.terminate();
		if(ret != 0) {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("RadioCyclicLog::RadioCyclicLog rLogdogMON.terminate() error.");
		}

		// HAL_RADIO_RDS instance terminate
		LogdogCyclic& rLogdogRDS = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_RDS);
		ret = rLogdogRDS.terminate();
		if(ret != 0) {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("RadioCyclicLog::RadioCyclicLog rLogdogRDS.terminate() error.");
		}
		
		// HAL_RADIO_DAB instance terminate
		LogdogCyclic& rLogdogDAB = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB);
		ret = rLogdogDAB.terminate();
		if(ret != 0) {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("RadioCyclicLog::RadioCyclicLog rLogdogDAB.terminate() error.");
		}
		
		// MON_RADIO_DAB instance terminate
		LogdogCyclic& rLogdogDABMON = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_MON_RADIO_DAB);
		ret = rLogdogDABMON.terminate();
		if(ret != 0) {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("RadioCyclicLog::RadioCyclicLog rLogdogDABMON.terminate() error.");
		}

		// HAL_RADIO_SDR instance terminate
		LogdogCyclic& rLogdogSDR = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR);
		ret = rLogdogSDR.terminate();
		if(ret != 0) {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("RadioCyclicLog::RadioCyclicLog rLogdogSDR.terminate() error.");
		}

		// HAL_RADIO_IMPORTANT instance cerate
		LogdogCyclic& rLogdogIMPORTANT = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_IMPORTANT);
		ret = rLogdogIMPORTANT.terminate();
		if(ret != 0) {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("RadioCyclicLog::RadioCyclicLog rLogdogIMPORTANT.terminate() error.");
		}

		// HAL_RADIO_AUDIO instance cerate
		LogdogCyclic& rLogdogAUDIO = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_AUDIO);
		ret = rLogdogAUDIO.terminate();
		if(ret != 0) {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("RadioCyclicLog::RadioCyclicLog rLogdogAUDIO.terminate() error.");
		}

#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for no parameter<br>
// @brief		RadioCyclicLog output for no parameter
// @param		[in] logId : Log Id
// @~japanese
// RadioCyclicLogパラメータ無出力<br>
// @brief		RadioCyclicLogパラメータ無出力
// @param		[in] logId : Log Id
// @~
	void RadioCyclicLog::outputHALRADIONoParam( const int logId ) {

#ifdef LOGDOG_CYCLIC_SUPPORT
		int logfuncid;
		if ((RadioHALCyclicLog::C_LOGID_DAB_INITIALIZE_REQUEST == logId)
		|| (RadioHALCyclicLog::C_LOGID_DABTUNER_RESET_TIMEOUT == logId)
		|| (RadioHALCyclicLog::C_LOGID_DAB_TUNER_CLOSE_REQUEST == logId)
		|| (RadioHALCyclicLog::C_LOGID_DAB_TUNER_CLOSE_COMPLETE == logId)) {
			logfuncid = RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_IMPORTANT;
		} else {
			logfuncid = RadioHALCyclicLog::C_LOGFUNCID_HALRADIO;
		}
		const int ret = LogdogCyclic::getInstance(logfuncid).write(
        LogdogCyclicData(logId)
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for VCPU send command<br>
// @brief		RadioCyclicLog output for VCPU send command
// @param		[in] subCmd	: sub cmd no
// @param		[in] data	: data
// @~japanese
// RadioCyclicLog出力 VCPUコマンド送信用<br>
// @brief		RadioCyclicLog出力 VCPUコマンド送信用
// @param		[in] subCmd	: sub cmd no
// @param		[in] data	: data
// @~
	void RadioCyclicLog::outputHALRADIOSendCommand( uint8_t subCmd, const std::vector<uint8_t>& data )
	{
#ifdef LOGDOG_CYCLIC_SUPPORT
		int ret = -1;
		//CERT EXP50-CPP 2019/3/18 Inoue
		unsigned int freq = 0U;

		if( subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_DEVSTARTSTOP_REQ) {
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(RadioHALCyclicLog::C_LOGID_RADIO_DEVICE_START_STOP_REQUEST)
			.put(static_cast<unsigned char>(data[0]))
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
		} else if( subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_DEVWRITE_REQ) {
			if( data.size() >= 7U ) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
				LogdogCyclicData(RadioHALCyclicLog::C_LOGID_DEVICE_WRITE_REQUEST)
				.put(static_cast<const unsigned char>(data[0]))
				.put(static_cast<const unsigned char>(data[1]))
				.put(static_cast<const unsigned char>(data[2]))
				.put(static_cast<const unsigned char>(data[3]))
				.put(static_cast<const unsigned char>(data[4]))
				.put(static_cast<const unsigned char>(data[5]))
				.put(static_cast<const unsigned char>(data[6]))
				.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else if( data.size() >= 5U ) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
				LogdogCyclicData(RadioHALCyclicLog::C_LOGID_DEVICE_WRITE_REQUEST)
				.put(static_cast<const unsigned char>(data[0]))
				.put(static_cast<const unsigned char>(data[1]))
				.put(static_cast<const unsigned char>(data[2]))
				.put(static_cast<const unsigned char>(data[3]))
				.put(static_cast<const unsigned char>(data[4]))
				.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
				LogdogCyclicData(RadioHALCyclicLog::C_LOGID_DEVICE_WRITE_REQUEST)
				.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

			}
		} else if( subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_DEVREAD_REQ){
			if( data.size() >= 8U ) {
				//CERT EXP50-CPP 2019/3/18 Inoue
				freq = ShiftCal(data[3], data[4], data[5], data[6]);
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
				LogdogCyclicData(RadioHALCyclicLog::C_LOGID_DEVICE_READ_REQUEST)
				.put(static_cast<const unsigned char>(data[0]))
				.put(static_cast<const unsigned char>(data[1]))
				.put(static_cast<const unsigned char>(data[2]))
				.put(freq)
				.put(static_cast<const unsigned char>(data[7]))
				.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
				LogdogCyclicData(RadioHALCyclicLog::C_LOGID_DEVICE_READ_REQUEST)
				.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			}
		} else if( subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_TUNE_REQ){
			//CERT EXP50-CPP 2019/3/18 Inoue
			freq = ShiftCal(data[2], data[3], data[4], data[5]);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(RadioHALCyclicLog::C_LOGID_TUNE_REQUEST)
			.put(static_cast<const unsigned char>(data[0]))
			.put(static_cast<const unsigned char>(data[1]))
			.put(freq)
			.put(static_cast<const unsigned char>(data[6]))
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
		} else if( subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_TUNER_ANTINFO_REQ ) {
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(RadioHALCyclicLog::C_LOGID_TUNER_ANTENNA_INFORMATION_REQUEST)
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
		} else if( subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_TUNER_ENGMODE_WRITE_REQ ){
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(RadioHALCyclicLog::C_LOGID_ENG_MODE_WRITE_REQUEST)
			.put(static_cast<const unsigned char>(data[0]))
			.put(static_cast<const unsigned char>(data[1]))
			.put(static_cast<const unsigned char>(data[2]))
			.put(static_cast<const unsigned char>(data[3]))
			.put(static_cast<const unsigned char>(data[4]))
			.put(static_cast<const unsigned char>(data[5]))
			.put(static_cast<const unsigned char>(data[6]))
			.put(static_cast<const unsigned char>(data[7]))
			.put(static_cast<const unsigned char>(data[8]))
			.put(static_cast<const unsigned char>(data[9]))
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
		} else if( subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_TUNER_ENGMODE_READ_REQ ){
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(RadioHALCyclicLog::C_LOGID_ENG_MODE_READ_REQUEST)
			.put(static_cast<const unsigned char>(data[0]))
			.put(static_cast<const unsigned char>(data[1]))
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
		} else if( subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_SET_PHASEDIVERSITY_REQ ) {
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(RadioHALCyclicLog::C_LOGID_SET_PHASEDIVERSITY_REQUEST)
			.put(static_cast<const unsigned char>(data[0]))
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
		} else if( subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_EARLYRADIOSOURCE_REQ ) {
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(RadioHALCyclicLog::C_LOGID_SET_EARLYRADIOSOURCE_REQUEST)
			.put(static_cast<const unsigned char>(data[0]))
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
		} else if( subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_EARLYRADIOAUDIOPASSCANCEL_REQ ) {
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(RadioHALCyclicLog::C_LOGID_SET_EARLYRADIOAUDIOPASSCANCEL_REQUEST)
			.put(static_cast<const unsigned char>(data[0]))
			.put(static_cast<const unsigned char>(data[1]))
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
		} else {
			// NOP
		}

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("RadioCyclicLog::outputHALRADIOSendCommand LogdogCyclic.write() error. subCmd(0x%x)", subCmd);
	    }
#else
		(void)subCmd;
		(void)data;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for VCPU Receive command<br>
// @brief		RadioCyclicLog output for VCPU Receive command
// @param		[in] subCmd	: sub cmd no
// @param		[in] data	: data
// @~japanese
// RadioCyclicLog出力 VCPUコマンド受信用<br>
// @brief		RadioCyclicLog出力 VCPUコマンド受信用
// @param		[in] subCmd	: sub cmd no
// @param		[in] data	: data
// @~
	void RadioCyclicLog::outputHALRADIOReciveCommand( uint8_t subCmd, const std::vector<uint8_t>& data )
	{
#ifdef LOGDOG_CYCLIC_SUPPORT
		int ret = -1;
		//CERT EXP50-CPP 2019/3/18 Inoue
		unsigned int freq = 0U;

		if( subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_DEVSTARTSTOP_REP) {
			if( data.size() >= 14U ){
				freq = ShiftCal(data[7], data[8], data[9], data[10]);
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
				LogdogCyclicData(RadioHALCyclicLog::C_LOGID_RADIO_DEVICE_START_STOP_REPLY)
				.put(static_cast<const unsigned char>(data[0]))
				.put(static_cast<const unsigned char>(data[1]))
				.put(static_cast<const unsigned char>(data[2]))
				.put(static_cast<const unsigned char>(data[3]))
				.put(static_cast<const unsigned char>(data[4]))
				.put(static_cast<const unsigned char>(data[5]))
				.put( static_cast<unsigned int>(data[6]))
				.put(freq)
				.put(static_cast<const unsigned char>(data[11]))
				.put(static_cast<const unsigned char>(data[12]))
				.put(static_cast<const unsigned char>(data[13]))
				.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else if( data.size() >= 13U ){
				freq = ShiftCal(data[7], data[8], data[9], data[10]);
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
				LogdogCyclicData(RadioHALCyclicLog::C_LOGID_RADIO_DEVICE_START_STOP_REPLY)
				.put(static_cast<const unsigned char>(data[0]))
				.put(static_cast<const unsigned char>(data[1]))
				.put(static_cast<const unsigned char>(data[2]))
				.put(static_cast<const unsigned char>(data[3]))
				.put(static_cast<const unsigned char>(data[4]))
				.put(static_cast<const unsigned char>(data[5]))
				.put( static_cast<unsigned int>(data[6]))
				.put(freq)
				.put(static_cast<const unsigned char>(data[11]))
				.put(static_cast<const unsigned char>(data[12]))
				.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else if( data.size() >= 11U ){
				freq = ShiftCal(data[7], data[8], data[9], data[10]);
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
				LogdogCyclicData(RadioHALCyclicLog::C_LOGID_RADIO_DEVICE_START_STOP_REPLY)
				.put(static_cast<const unsigned char>(data[0]))
				.put(static_cast<const unsigned char>(data[1]))
				.put(static_cast<const unsigned char>(data[2]))
				.put(static_cast<const unsigned char>(data[3]))
				.put(static_cast<const unsigned char>(data[4]))
				.put(static_cast<const unsigned char>(data[5]))
				.put( static_cast<unsigned int>(data[6]))
				.put(freq)
				.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
				LogdogCyclicData(RadioHALCyclicLog::C_LOGID_RADIO_DEVICE_START_STOP_REPLY)
				.put(static_cast<const unsigned char>(data[0]))
				.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			}
		} else if( subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_DEVWRITE_REP) {
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(RadioHALCyclicLog::C_LOGID_DEVICE_WRITE_REPLY)
			.put(static_cast<const unsigned char>(data[0]))
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);			
		} else if( subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_DEVREAD_REP) {
			if( data.size() >= 6U) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
				LogdogCyclicData(RadioHALCyclicLog::C_LOGID_DEVICE_READ_REPLY)
				.put(static_cast<const unsigned char>(data[0]))
				.put(static_cast<const unsigned char>(data[1]))
				.put(static_cast<const unsigned char>(data[2]))
				.put(static_cast<const unsigned char>(data[3]))
				.put(static_cast<const unsigned char>(data[4]))
				.put(static_cast<const unsigned char>(data[5]))
				.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
				LogdogCyclicData(RadioHALCyclicLog::C_LOGID_DEVICE_READ_REPLY)
				.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			}
		} else if( (subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_TUNE_REP) && (data.size() >= 15U) ) {
			//CERT EXP50-CPP 2019/3/18 Inoue
			freq = ShiftCal(data[10], data[11], data[12], data[13]);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(RadioHALCyclicLog::C_LOGID_TUNE_REPLY)
			.put(static_cast<const unsigned char>(data[0]))
			.put(static_cast<const unsigned char>(data[1]))
			.put(static_cast<const unsigned char>(data[2]))
			.put(static_cast<const unsigned char>(data[3]))
			.put(static_cast<const unsigned char>(data[4]))
			.put(static_cast<const unsigned char>(data[5]))
			.put(static_cast<const unsigned char>(data[6]))
			.put(static_cast<const unsigned char>(data[7]))
			.put(static_cast<const unsigned char>(data[8]))
			.put(static_cast<const unsigned char>(data[9]))
			.put(freq)
			.put(static_cast<const unsigned char>(data[14]))
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);			
		} else if( subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_TUNE_REP ) {
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(RadioHALCyclicLog::C_LOGID_TUNE_REPLY)
			.put(static_cast<const unsigned char>(data[0]))
			.put(static_cast<const unsigned char>(data[1]))
			.put(static_cast<const unsigned char>(data[2]))
			.put(static_cast<const unsigned char>(data[3]))
			.put(static_cast<const unsigned char>(data[4]))
			.put(static_cast<const unsigned char>(data[5]))
			.put(static_cast<const unsigned char>(data[6]))
			.put(static_cast<const unsigned char>(data[7]))
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
		} else if( subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_RECPTQUALITY_NOTIFY) {
			//CERT EXP50-CPP 2019/3/18 Inoue
			freq = ShiftCal(data[1], data[2], data[3], data[4]);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_MONRADIO).write(
			LogdogCyclicData(RadioHALCyclicLog::C_LOGID_RECEPTION_MONITOR)
			.put(static_cast<const unsigned char>(data[0]))
			.put(freq)
			.put(static_cast<const unsigned char>(data[5]))
			.put(static_cast<const unsigned char>(data[6]))
			.put(static_cast<const unsigned char>(data[7]))
			.put(static_cast<const unsigned char>(data[8]))
			.put(static_cast<const unsigned char>(data[9]))
			.put(static_cast<const unsigned char>(data[10]))
			.put(static_cast<const unsigned char>(data[11]))
			.put(static_cast<const unsigned char>(data[12]))
			.put(static_cast<const unsigned char>(data[13]))
			.put(static_cast<const unsigned char>(data[14]))
			.put(static_cast<const unsigned char>(data[15]))
			.put(static_cast<const unsigned char>(data[16]))
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
		} else if( subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_RDS_NOTIFY) {
			//CERT EXP50-CPP 2019/3/18 Inoue
			freq = ShiftCal(data[0], data[1], data[2], data[3]);
			uint32_t rdsdata1 = 0U;
			//CERT INT34-C 2019/3/19 Kameo
			rdsdata1 = static_cast<uint32_t>(data[6]) << 8U;
			rdsdata1 |= static_cast<uint32_t>(data[7]);
			uint32_t rdsdata2 = 0U;
			rdsdata2 = static_cast<uint32_t>(data[8]) << 8U;
			rdsdata2 |= static_cast<uint32_t>(data[9]);
			uint32_t rdsdata3 = 0U;
			rdsdata3 = static_cast<uint32_t>(data[10]) << 8U;
			rdsdata3 |= static_cast<uint32_t>(data[11]);
			uint32_t rdsdata4 = 0U;
			rdsdata4 = static_cast<uint32_t>(data[12]) << 8U;
			rdsdata4 |= static_cast<uint32_t>(data[13]);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(RadioHALCyclicLog::C_LOGID_RDS_NOTIFICATION)
			.put(freq)
			.put(static_cast<const unsigned char>(data[4]))
			.put(static_cast<const unsigned char>(data[5]))
			.put(static_cast<const unsigned int>(rdsdata1))
			.put(static_cast<const unsigned int>(rdsdata2))
			.put(static_cast<const unsigned int>(rdsdata3))
			.put(static_cast<const unsigned int>(rdsdata4))
			.put(static_cast<const unsigned char>(data[14]))
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);			
		} else if( subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_DEVICEFAILURE_NOTIFY) {
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(RadioHALCyclicLog::C_LOGID_RADIO_DEVICE_FAILURE_NOTIFICATION)
			.put(static_cast<const unsigned char>(data[0]))
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);			
		} else if( subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_TUNER_ANTINFO_REP) {
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(RadioHALCyclicLog::C_LOGID_TUNER_ANTENNA_INFORMATION_REPLY)
			.put(static_cast<const unsigned char>(data[0]))
			.put(static_cast<const unsigned char>(data[1]))
			.put(static_cast<const unsigned char>(data[2]))
			.put(static_cast<const unsigned char>(data[3]))
			.put(static_cast<const unsigned char>(data[4]))
			.put(static_cast<const unsigned char>(data[5]))
			.put(static_cast<const unsigned char>(data[6]))
			.put(static_cast<const unsigned char>(data[7]))
			.put(static_cast<const unsigned char>(data[8]))
			.put(static_cast<const unsigned char>(data[9]))
			.put(static_cast<const unsigned char>(data[10]))
			.put(static_cast<const unsigned char>(data[11]))
			.put(static_cast<const unsigned char>(data[12]))
			.put(static_cast<const unsigned char>(data[13]))
			.put(static_cast<const unsigned char>(data[14]))
			.put(static_cast<const unsigned char>(data[15]))
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);			
		} else if( subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_TUNER_ENGMODE_WRITE_REP) {
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(RadioHALCyclicLog::C_LOGID_ENG_MODE_WRITE_REPLY)
			.put(static_cast<const unsigned char>(data[0]))
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);			
		} else if( subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_TUNER_ENGMODE_READ_REP) {
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(RadioHALCyclicLog::C_LOGID_ENG_MODE_READ_REPLY)
			.put(static_cast<const unsigned char>(data[0]))
			.put(static_cast<const unsigned char>(data[1]))
			.put(static_cast<const unsigned char>(data[2]))
			.put(static_cast<const unsigned char>(data[3]))
			.put(static_cast<const unsigned char>(data[4]))
			.put(static_cast<const unsigned char>(data[5]))
			.put(static_cast<const unsigned char>(data[6]))
			.put(static_cast<const unsigned char>(data[7]))
			.put(static_cast<const unsigned char>(data[8]))
			.put(static_cast<const unsigned char>(data[9]))
			.put(static_cast<const unsigned char>(data[10]))
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
		} else if( subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_SET_PHASEDIVERSITY_REP) {
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(RadioHALCyclicLog::C_LOGID_SET_PHASEDIVERSITY_REPLY)
			.put(static_cast<const unsigned char>(data[0]))
			.put(static_cast<const unsigned char>(data[1]))
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
		} else if( subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_EARLYRADIOSOURCE_REP) {
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(RadioHALCyclicLog::C_LOGID_SET_EARLYRADIOSOURCE_REPLY)
			.put(static_cast<const unsigned char>(data[0]))
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);			
		} else if( subCmd == RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_EARLYRADIOAUDIOPASSCANCEL_REP) {
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(RadioHALCyclicLog::C_LOGID_SET_EARLYRADIOAUDIOPASSCANCEL_REPLY)
			.put(static_cast<const unsigned char>(data[0]))
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);			
		} else {
			ret = -1;
		}			

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("RadioCyclicLog::outputHALRADIOReciveCommand LogdogCyclic.write() error. subCmd(0x%x)", subCmd);
	    }
#else
		(void)subCmd;
		(void)data;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for Receive command from VCPU(RDSNotification)<br>
// @brief		RadioCyclicLog output for Receive command from VCPU(RDSNotificationc)
// @param		[in] subCmd	: sub cmd no
// @param		[in] rTimeClock	: vector ClockData
// @param		[in] rdsData	: vector Data
// @param		[in] logFuncId	: LogFuncId Data
// @~japanese
// RadioCyclicLog出力 VCPUコマンド受信用(RDSNotification)<br>
// @brief		RadioCyclicLog出力 VCPUコマンド受信用(RDSNotification)
// @param		[in] subCmd	: sub cmd no
// @param		[in] rTimeClock	: vector ClockData
// @param		[in] rdsData	: vector Data
// @param		[in] logFuncId	: LogFuncId Data
// @~
	void RadioCyclicLog::outputHALRADIORDSNotification( uint8_t subCmd, const std::vector<uint32_t>& rTimeClock,const std::vector<std::vector<uint8_t>>& rdsData, const int logFuncId){
#ifdef LOGDOG_CYCLIC_SUPPORT

		int ret = 0;
		if((10U == rdsData.size())
		  && (10U == rTimeClock.size() )){
			for(uint8_t i = 0U; i < 10U; i++){
				if( 15U > rdsData[i].size() ){
					ret = -200;
					break;
				}
			}
		}else{
			ret = -100;
		}

		if(0 == ret){
			//CERT EXP50-CPP 2019/3/18 Inoue
			unsigned int freq1 = 0U, freq2 = 0U, freq3 = 0U, freq4 = 0U, freq5 = 0U, 
					freq6 = 0U, freq7 = 0U, freq8 = 0U, freq9 = 0U, freq10 = 0U;
			freq1 = ShiftCal(rdsData[0][0], rdsData[0][1], rdsData[0][2], rdsData[0][3]);
			freq2 = ShiftCal(rdsData[1][0], rdsData[1][1], rdsData[1][2], rdsData[1][3]);
			freq3 = ShiftCal(rdsData[2][0], rdsData[2][1], rdsData[2][2], rdsData[2][3]);
			freq4 = ShiftCal(rdsData[3][0], rdsData[3][1], rdsData[3][2], rdsData[3][3]);
			freq5 = ShiftCal(rdsData[4][0], rdsData[4][1], rdsData[4][2], rdsData[4][3]);
			freq6 = ShiftCal(rdsData[5][0], rdsData[5][1], rdsData[5][2], rdsData[5][3]);
			freq7 = ShiftCal(rdsData[6][0], rdsData[6][1], rdsData[6][2], rdsData[6][3]);
			freq8 = ShiftCal(rdsData[7][0], rdsData[7][1], rdsData[7][2], rdsData[7][3]);
			freq9 = ShiftCal(rdsData[8][0], rdsData[8][1], rdsData[8][2], rdsData[8][3]);
			freq10 = ShiftCal(rdsData[9][0], rdsData[9][1], rdsData[9][2], rdsData[9][3]);
			unsigned int rdsBlockAB1 = 0U, rdsBlockAB2 = 0U, rdsBlockAB3 = 0U, rdsBlockAB4 = 0U, rdsBlockAB5 = 0U, 
					rdsBlockAB6 = 0U, rdsBlockAB7 = 0U, rdsBlockAB8 = 0U, rdsBlockAB9 = 0U, rdsBlockAB10 = 0U;
			rdsBlockAB1 = ShiftCal(rdsData[0][6], rdsData[0][7], rdsData[0][8], rdsData[0][9]);
			rdsBlockAB2 = ShiftCal(rdsData[1][6], rdsData[1][7], rdsData[1][8], rdsData[1][9]);
			rdsBlockAB3 = ShiftCal(rdsData[2][6], rdsData[2][7], rdsData[2][8], rdsData[2][9]);
			rdsBlockAB4 = ShiftCal(rdsData[3][6], rdsData[3][7], rdsData[3][8], rdsData[3][9]);
			rdsBlockAB5 = ShiftCal(rdsData[4][6], rdsData[4][7], rdsData[4][8], rdsData[4][9]);
			rdsBlockAB6 = ShiftCal(rdsData[5][6], rdsData[5][7], rdsData[5][8], rdsData[5][9]);
			rdsBlockAB7 = ShiftCal(rdsData[6][6], rdsData[6][7], rdsData[6][8], rdsData[6][9]);
			rdsBlockAB8 = ShiftCal(rdsData[7][6], rdsData[7][7], rdsData[7][8], rdsData[7][9]);
			rdsBlockAB9 = ShiftCal(rdsData[8][6], rdsData[8][7], rdsData[8][8], rdsData[8][9]);
			rdsBlockAB10 = ShiftCal(rdsData[9][6], rdsData[9][7], rdsData[9][8], rdsData[9][9]);

			unsigned int rdsBlockCD1 = 0U, rdsBlockCD2 = 0U, rdsBlockCD3 = 0U, rdsBlockCD4 = 0U, rdsBlockCD5 = 0U,
					rdsBlockCD6 = 0U, rdsBlockCD7 = 0U, rdsBlockCD8 = 0U, rdsBlockCD9 = 0U, rdsBlockCD10 = 0U;
			rdsBlockCD1 = ShiftCal(rdsData[0][10], rdsData[0][11], rdsData[0][12], rdsData[0][13]);
			rdsBlockCD2 = ShiftCal(rdsData[1][10], rdsData[1][11], rdsData[1][12], rdsData[1][13]);
			rdsBlockCD3 = ShiftCal(rdsData[2][10], rdsData[2][11], rdsData[2][12], rdsData[2][13]);
			rdsBlockCD4 = ShiftCal(rdsData[3][10], rdsData[3][11], rdsData[3][12], rdsData[3][13]);
			rdsBlockCD5 = ShiftCal(rdsData[4][10], rdsData[4][11], rdsData[4][12], rdsData[4][13]);
			rdsBlockCD6 = ShiftCal(rdsData[5][10], rdsData[5][11], rdsData[5][12], rdsData[5][13]);
			rdsBlockCD7 = ShiftCal(rdsData[6][10], rdsData[6][11], rdsData[6][12], rdsData[6][13]);
			rdsBlockCD8 = ShiftCal(rdsData[7][10], rdsData[7][11], rdsData[7][12], rdsData[7][13]);
			rdsBlockCD9 = ShiftCal(rdsData[8][10], rdsData[8][11], rdsData[8][12], rdsData[8][13]);
			rdsBlockCD10 = ShiftCal(rdsData[9][10], rdsData[9][11], rdsData[9][12], rdsData[9][13]);
			ret = LogdogCyclic::getInstance(logFuncId).write(
			LogdogCyclicData(RadioHALCyclicLog::C_LOGID_RDS_NOTIFICATION)
			// 1st RDS Data
			.put(static_cast<const unsigned int>(rTimeClock[0]))
			.put(freq1)
			.put(static_cast<const unsigned char>(rdsData[0][4]))
			.put(static_cast<const unsigned char>(rdsData[0][5]))
			.put(rdsBlockAB1)
			.put(rdsBlockCD1)
			.put(static_cast<const unsigned char>(rdsData[0][14]))
			// 2nd RDS Data
			.put(static_cast<const unsigned int>(rTimeClock[1]))
			.put(freq2)
			.put(static_cast<const unsigned char>(rdsData[1][4]))
			.put(static_cast<const unsigned char>(rdsData[1][5]))
			.put(rdsBlockAB2)
			.put(rdsBlockCD2)
			.put(static_cast<const unsigned char>(rdsData[1][14]))
			// 3rd RDS Data
			.put(static_cast<const unsigned int>(rTimeClock[2]))
			.put(freq3)
			.put(static_cast<const unsigned char>(rdsData[2][4]))
			.put(static_cast<const unsigned char>(rdsData[2][5]))
			.put(rdsBlockAB3)
			.put(rdsBlockCD3)
			.put(static_cast<const unsigned char>(rdsData[2][14]))
			// 4th RDS Data
			.put(static_cast<const unsigned int>(rTimeClock[3]))
			.put(freq4)
			.put(static_cast<const unsigned char>(rdsData[3][4]))
			.put(static_cast<const unsigned char>(rdsData[3][5]))
			.put(rdsBlockAB4)
			.put(rdsBlockCD4)
			.put(static_cast<const unsigned char>(rdsData[3][14]))
			// 5th RDS Data
			.put(static_cast<const unsigned int>(rTimeClock[4]))
			.put(freq5)
			.put(static_cast<const unsigned char>(rdsData[4][4]))
			.put(static_cast<const unsigned char>(rdsData[4][5]))
			.put(rdsBlockAB5)
			.put(rdsBlockCD5)
			.put(static_cast<const unsigned char>(rdsData[4][14]))
			// 6th RDS Data
			.put(static_cast<const unsigned int>(rTimeClock[5]))
			.put(freq6)
			.put(static_cast<const unsigned char>(rdsData[5][4]))
			.put(static_cast<const unsigned char>(rdsData[5][5]))
			.put(rdsBlockAB6)
			.put(rdsBlockCD6)
			.put(static_cast<const unsigned char>(rdsData[5][14]))
			// 7th RDS Data
			.put(static_cast<const unsigned int>(rTimeClock[6]))
			.put(freq7)
			.put(static_cast<const unsigned char>(rdsData[6][4]))
			.put(static_cast<const unsigned char>(rdsData[6][5]))
			.put(rdsBlockAB7)
			.put(rdsBlockCD7)
			.put(static_cast<const unsigned char>(rdsData[6][14]))
			// 8th RDS Data
			.put(static_cast<const unsigned int>(rTimeClock[7]))
			.put(freq8)
			.put(static_cast<const unsigned char>(rdsData[7][4]))
			.put(static_cast<const unsigned char>(rdsData[7][5]))
			.put(rdsBlockAB8)
			.put(rdsBlockCD8)
			.put(static_cast<const unsigned char>(rdsData[7][14]))
			// 9th RDS Data
			.put(static_cast<const unsigned int>(rTimeClock[8]))
			.put(freq9)
			.put(static_cast<const unsigned char>(rdsData[8][4]))
			.put(static_cast<const unsigned char>(rdsData[8][5]))
			.put(rdsBlockAB9)
			.put(rdsBlockCD9)
			.put(static_cast<const unsigned char>(rdsData[8][14]))
			// 10th RDS Data
			.put(static_cast<const unsigned int>(rTimeClock[9]))
			.put(freq10)
			.put(static_cast<const unsigned char>(rdsData[9][4]))
			.put(static_cast<const unsigned char>(rdsData[9][5]))
			.put(rdsBlockAB10)
			.put(rdsBlockCD10)
			.put(static_cast<const unsigned char>(rdsData[9][14]))

			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
		}

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. subCmd(0x%x) ret(%d)", subCmd, ret);
	    }
#else
		(void)subCmd;
		(void)rTimeClock;
		(void)rdsData;
		(void)logFuncId;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for Receive command from VCPU(ReceotionQuality)<br>
// @brief		RadioCyclicLog output for Receive command from VCPU(ReceptionQuality)
// @param		[in] subCmd	: sub cmd no
// @param		[in] rTimeClock	: vector ClockData
// @param		[in] receptionData	: vector Data
// @~japanese
// RadioCyclicLog出力 VCPUコマンド受信用(ReceptionQuality)<br>
// @brief		RadioCyclicLog出力 VCPUコマンド受信用(ReceptionQuality)
// @param		[in] subCmd	: sub cmd no
// @param		[in] rTimeClock	: vector ClockData
// @param		[in] receptionData	: vector Data
// @~
	void RadioCyclicLog::outputHALRADIOReceptionQuality( uint8_t subCmd, const std::vector<uint32_t>& rTimeClock, const std::vector<std::vector<uint8_t>>& receptionData ){
#ifdef LOGDOG_CYCLIC_SUPPORT

		int ret = 0;
		if(5U == receptionData.size() ){
			for(uint8_t i = 0U; i < 5U; i++){
				if(17U > receptionData[i].size() ){
					ret = -1;
					break;
				}
			}
		}

		if(0 == ret){
			//CERT EXP-50-CPP 2019/3/18 Inoue
			unsigned int freq1 = 0U;
			freq1 = ShiftCal(receptionData[0][1], receptionData[0][2], receptionData[0][3], receptionData[0][4]);
			unsigned int freq2 = 0U;
			freq2 = ShiftCal(receptionData[1][1], receptionData[1][2], receptionData[1][3], receptionData[1][4]);
			unsigned int freq3 = 0U;
			freq3 = ShiftCal(receptionData[2][1], receptionData[2][2], receptionData[2][3], receptionData[2][4]);
			unsigned int freq4 = 0U;
			freq4 = ShiftCal(receptionData[3][1], receptionData[3][2], receptionData[3][3], receptionData[3][4]);
			unsigned int freq5 = 0U;
			freq5 = ShiftCal(receptionData[4][1], receptionData[4][2], receptionData[4][3], receptionData[4][4]);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_MONRADIO).write(
			LogdogCyclicData(RadioHALCyclicLog::C_LOGID_RECEPTION_MONITOR)
			// 1st Reception
			.put(static_cast<const unsigned int>(rTimeClock[0]))
			.put(static_cast<const unsigned char>(receptionData[0][0]))
			.put(freq1)
			.put(static_cast<const unsigned char>(receptionData[0][5]))
			.put(static_cast<const unsigned char>(receptionData[0][6]))
			.put(static_cast<const unsigned char>(receptionData[0][7]))
			.put(static_cast<const unsigned char>(receptionData[0][8]))
			.put(static_cast<const unsigned char>(receptionData[0][9]))
			.put(static_cast<const unsigned char>(receptionData[0][10]))
			.put(static_cast<const unsigned char>(receptionData[0][11]))
			.put(static_cast<const unsigned char>(receptionData[0][12]))
			.put(static_cast<const unsigned char>(receptionData[0][13]))
			.put(static_cast<const unsigned char>(receptionData[0][14]))
			.put(static_cast<const unsigned char>(receptionData[0][15]))
			.put(static_cast<const unsigned char>(receptionData[0][16]))
			// 2nd Reception
			.put(static_cast<const unsigned int>(rTimeClock[1]))
			.put(static_cast<const unsigned char>(receptionData[1][0]))
			.put(freq2)
			.put(static_cast<const unsigned char>(receptionData[1][5]))
			.put(static_cast<const unsigned char>(receptionData[1][6]))
			.put(static_cast<const unsigned char>(receptionData[1][7]))
			.put(static_cast<const unsigned char>(receptionData[1][8]))
			.put(static_cast<const unsigned char>(receptionData[1][9]))
			.put(static_cast<const unsigned char>(receptionData[1][10]))
			.put(static_cast<const unsigned char>(receptionData[1][11]))
			.put(static_cast<const unsigned char>(receptionData[1][12]))
			.put(static_cast<const unsigned char>(receptionData[1][13]))
			.put(static_cast<const unsigned char>(receptionData[1][14]))
			.put(static_cast<const unsigned char>(receptionData[1][15]))
			.put(static_cast<const unsigned char>(receptionData[1][16]))
			// 3rd Reception
			.put(static_cast<const unsigned int>(rTimeClock[2]))
			.put(static_cast<const unsigned char>(receptionData[2][0]))
			.put(freq3)
			.put(static_cast<const unsigned char>(receptionData[2][5]))
			.put(static_cast<const unsigned char>(receptionData[2][6]))
			.put(static_cast<const unsigned char>(receptionData[2][7]))
			.put(static_cast<const unsigned char>(receptionData[2][8]))
			.put(static_cast<const unsigned char>(receptionData[2][9]))
			.put(static_cast<const unsigned char>(receptionData[2][10]))
			.put(static_cast<const unsigned char>(receptionData[2][11]))
			.put(static_cast<const unsigned char>(receptionData[2][12]))
			.put(static_cast<const unsigned char>(receptionData[2][13]))
			.put(static_cast<const unsigned char>(receptionData[2][14]))
			.put(static_cast<const unsigned char>(receptionData[2][15]))
			.put(static_cast<const unsigned char>(receptionData[2][16]))
			// 4th Reception
			.put(static_cast<const unsigned int>(rTimeClock[3]))
			.put(static_cast<const unsigned char>(receptionData[3][0]))
			.put(freq4)
			.put(static_cast<const unsigned char>(receptionData[3][5]))
			.put(static_cast<const unsigned char>(receptionData[3][6]))
			.put(static_cast<const unsigned char>(receptionData[3][7]))
			.put(static_cast<const unsigned char>(receptionData[3][8]))
			.put(static_cast<const unsigned char>(receptionData[3][9]))
			.put(static_cast<const unsigned char>(receptionData[3][10]))
			.put(static_cast<const unsigned char>(receptionData[3][11]))
			.put(static_cast<const unsigned char>(receptionData[3][12]))
			.put(static_cast<const unsigned char>(receptionData[3][13]))
			.put(static_cast<const unsigned char>(receptionData[3][14]))
			.put(static_cast<const unsigned char>(receptionData[3][15]))
			.put(static_cast<const unsigned char>(receptionData[3][16]))
			// 5th Reception
			.put(static_cast<const unsigned int>(rTimeClock[4]))
			.put(static_cast<const unsigned char>(receptionData[4][0]))
			.put(freq5)
			.put(static_cast<const unsigned char>(receptionData[4][5]))
			.put(static_cast<const unsigned char>(receptionData[4][6]))
			.put(static_cast<const unsigned char>(receptionData[4][7]))
			.put(static_cast<const unsigned char>(receptionData[4][8]))
			.put(static_cast<const unsigned char>(receptionData[4][9]))
			.put(static_cast<const unsigned char>(receptionData[4][10]))
			.put(static_cast<const unsigned char>(receptionData[4][11]))
			.put(static_cast<const unsigned char>(receptionData[4][12]))
			.put(static_cast<const unsigned char>(receptionData[4][13]))
			.put(static_cast<const unsigned char>(receptionData[4][14]))
			.put(static_cast<const unsigned char>(receptionData[4][15]))
			.put(static_cast<const unsigned char>(receptionData[4][16]))

			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
		}

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. subCmd(0x%x) ret(%d)", subCmd, ret);
	    }
#else
		(void)subCmd;
		(void)rTimeClock;
		(void)receptionData;
#endif
	}	

// ***************************************************************************
// @~english
// RadioCyclicLog output for getProperties parameter<br>
// @brief		RadioCyclicLog output for getProperties parameter
// @param		[in] logId : Log Id
// @param		[in] request_id : request id
// @param		[in] properties	: properties
// @~japanese
// RadioCyclicLogパラメータgetProperties出力<br>
// @brief		RadioCyclicLogパラメータgetProperties出力
// @param		[in] logId : Log Id
// @param		[in] request_id : request id
// @param		[in] properties	: properties
// @~
	void RadioCyclicLog::outputHALRADIOPropertiesReplyParam( const int logId, e_MeResult e_result, t_MeProperties& properties ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put( static_cast<int>(e_result) )
		.put(16, properties.maker )
		.put(16, properties.product )
		.put(16, properties.version )
		.put(16, properties.serial )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)e_result;
		(void)properties;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for EPG parameter<br>
// @brief		RadioCyclicLog output for EPG parameter
// @param		[in] logId : Log Id
// @param		[in] selector : EPG selector
// @param		[in] epgNum : EPG ListNum
// @param		[in] epgInfo : 1st EPG Information
// @~japanese
// RadioCyclicLogパラメータEPG出力<br>
// @brief		RadioCyclicLogパラメータEPG出力
// @param		[in] logId : Log Id
// @param		[in] selector : EPG selector
// @param		[in] epgNum : EPG ListNum
// @param		[in] epgInfo : 1st EPG Information
// @~
	void RadioCyclicLog::outputHALRADIOEpgParam(
		const int logId,
		const size_t epgNum,
		const t_MeProgramSelector& selector,
		const t_MeEpgInfo& epgInfo)
	{
#ifdef LOGDOG_CYCLIC_SUPPORT
		int ret = 1;
		if ((static_cast<size_t>(INT32_MAX) >= epgNum)
		&& (2U <= selector.secondaryIds.size())) {
			std::string statTime = "";
			std::string offsetStr = "";
			if (1U <= epgNum) {
				// StartTime文字列生成
				statTime = std::to_string(epgInfo.startTime.year);
				statTime.push_back('/');
				char tempBuff[3];
				snprintf(tempBuff, sizeof(tempBuff), "%02d", epgInfo.startTime.month);
				(void)statTime.append(tempBuff);
				statTime.push_back('/');
				snprintf(tempBuff, sizeof(tempBuff), "%02d", epgInfo.startTime.day);
				(void)statTime.append(tempBuff);
				statTime.push_back(' ');
				snprintf(tempBuff, sizeof(tempBuff), "%02d", epgInfo.startTime.hour);
				(void)statTime.append(tempBuff);
				statTime.push_back(':');
				snprintf(tempBuff, sizeof(tempBuff), "%02d", epgInfo.startTime.minute);
				(void)statTime.append(tempBuff);
				statTime.push_back(':');
				snprintf(tempBuff, sizeof(tempBuff), "%02d", epgInfo.startTime.sec);
				(void)statTime.append(tempBuff);
				// Offset文字列生成
				offsetStr = "+";
				if (1 == epgInfo.startTime.ltoSign) {
					offsetStr = "-";
				}
				int32_t i32temp = epgInfo.startTime.ltoOffset;
				int32_t i32Hour = 0;
				int32_t i32Min = i32temp % 2;
				if (1 == i32Min) {
					i32Min = 30;
					if (static_cast<int32_t>(INT32_MIN) < i32temp) {
						i32temp -= 1;
					}
				}
				i32Hour = i32temp / 2;
				snprintf(tempBuff, sizeof(tempBuff), "%02d", i32Hour);
				(void)offsetStr.append(tempBuff);
				offsetStr.push_back(':');
				snprintf(tempBuff, sizeof(tempBuff), "%02d", i32Min);
				(void)offsetStr.append(tempBuff);

				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
					LogdogCyclicData(logId)
					.put( intCheck(selector.primaryId.type) )
					.put( intCheck(selector.primaryId.value) )
					.put( intCheck(selector.secondaryIds[0].type) )
					.put( intCheck(selector.secondaryIds[0].value) )
					.put( intCheck(selector.secondaryIds[1].type) )
					.put( intCheck(selector.secondaryIds[1].value) )
					.put( static_cast<int>(epgNum) )
					.put( 19, statTime )
					.put( 6, offsetStr )
					.put( 8, epgInfo.programShortName )
					.put( 16, epgInfo.programMediumName )
					.put( 32, epgInfo.programLongName )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
					LogdogCyclicData(logId)
					.put( intCheck(selector.primaryId.type) )
					.put( intCheck(selector.primaryId.value) )
					.put( intCheck(selector.secondaryIds[0].type) )
					.put( intCheck(selector.secondaryIds[0].value) )
					.put( intCheck(selector.secondaryIds[1].type) )
					.put( intCheck(selector.secondaryIds[1].value) )
					.put( static_cast<int>(epgNum) )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			}

			if (ret != 0)
			{
				RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
			}
		}
#else
		(void)logId;
		(void)epgNum;
		(void)selector;
		(void)epgInfo;
#endif
	}


// ***************************************************************************
// @~english
// RadioCyclicLog output for value parameter<br>
// @brief		RadioCyclicLog output for value parameter
// @param		[in] logId : Log Id
// @param		[in] value : value
// @~japanese
// RadioCyclicLogパラメータvalue出力<br>
// @brief		RadioCyclicLogパラメータvalue出力
// @param		[in] value : value
// @~
	void RadioCyclicLog::outputHALRADIOINT8Param( const int logId , int32_t value ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		int logfuncid;
		if ((RadioHALCyclicLog::C_LOGID_EXECUTE_DATA_BACKUP == logId)
		|| (RadioHALCyclicLog::C_LOGID_BACKUPSINGLETHRESHOLD_WRITE == logId)
		|| (RadioHALCyclicLog::C_LOGID_BACKUPSINGLETHRESHOLD_READ == logId)
		|| (RadioHALCyclicLog::C_LOGID_BACKUPTHRESHOLD_WRITE == logId)
		|| (RadioHALCyclicLog::C_LOGID_BACKUPTHRESHOLD_READ == logId)) {
			logfuncid = RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_IMPORTANT;
		} else {
			logfuncid = RadioHALCyclicLog::C_LOGFUNCID_HALRADIO;
		}
		const int ret = LogdogCyclic::getInstance(logfuncid).write(
        LogdogCyclicData(logId)
		.put( int32toCharCheck(value) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)value;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for value parameter<br>
// @brief		RadioCyclicLog output for value parameter
// @param		[in] aLogId : Log Id
// @param		[in] result : result
// @param		[in] dabTunerAbnormally : dabTunerAbnormally
// @param		[in] appStopReplyInvalidFlag : appStopReplyInvalidFlag
// @param		[in] appStopCounter : appStopCounter
// @~japanese
// RadioCyclicLogパラメータvalue出力<br>
// @brief		RadioCyclicLogパラメータvalue出力
// @param		[in] aLogId : Log Id
// @param		[in] result : result
// @param		[in] dabTunerAbnormally : dabTunerAbnormally
// @param		[in] appStopReplyInvalidFlag : appStopReplyInvalidFlag
// @param		[in] appStopCounter : appStopCounter
// @~
	void RadioCyclicLog::outputHALRADIOBackupDabTunerState(	const int aLogId, const int32_t result,	const uint8_t dabTunerAbnormally, const uint8_t appStopReplyInvalidFlag, const uint32_t appStopCounter) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_IMPORTANT).write(
        LogdogCyclicData(aLogId)
		.put( int32toCharCheck(result) )
		.put( static_cast<unsigned char>(dabTunerAbnormally) )
		.put( static_cast<unsigned char>(appStopReplyInvalidFlag) )
		.put(static_cast<unsigned int>(appStopCounter) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", aLogId);
	    }
#else
		(void)logId;
		(void)value;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for Id parameter<br>
// @brief		RadioCyclicLog output for Id parameter
// @param		[in] logId : Log Id
// @param		[in] Id : Id
// @~japanese
// RadioCyclicLogパラメータId出力<br>
// @brief		RadioCyclicLogパラメータId出力
// @param		[in] Id : Id
// @~
	void RadioCyclicLog::outputHALRADIOUINT8Param( const int logId , uint8_t Id ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		int logfuncid;
			//logfuncid = RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB;
		if ((RadioHALCyclicLog::C_LOGID_DAB_INITIALIZE_REPLY == logId)
		|| (RadioHALCyclicLog::C_LOGID_VEHICLE_POWER_STATE == logId)
		|| (RadioHALCyclicLog::C_LOGID_VHEICLE_POWER_STARTSTOP_COMPLETE == logId)) {
			logfuncid = RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_IMPORTANT;
		} else if ((RadioHALCyclicLog::C_LOGID_AUDIOBRIDGE_STOP == logId)
		|| (RadioHALCyclicLog::C_LOGID_AUDIOBRIDGE_INITIALIZE == logId)
		|| (RadioHALCyclicLog::C_LOGID_AUDIOBRIDGE_OPEN == logId)
		|| (RadioHALCyclicLog::C_LOGID_AUDIOBRIDGE_START == logId)
		|| (RadioHALCyclicLog::C_LOGID_AUDIOBRIDGE_CLOSE == logId)) {
			logfuncid = RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_AUDIO;
		} else {
			logfuncid = RadioHALCyclicLog::C_LOGFUNCID_HALRADIO;
		}
		const int ret = LogdogCyclic::getInstance(logfuncid).write(
        LogdogCyclicData(logId)
		.put( static_cast<unsigned char>(Id) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)Id;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for Id parameter<br>
// @brief		RadioCyclicLog output for Id parameter
// @param		[in] logId : Log Id
// @param		[in] value1 : value1
// @param		[in] value2 : value2
// @~japanese
// RadioCyclicLogパラメータId出力<br>
// @brief		RadioCyclicLogパラメータId出力
// @param		[in] value1 : value1
// @param		[in] value2 : value2
// @~
	void RadioCyclicLog::outputHALRADIOUINT8Param2( const int logId , uint8_t value1, uint8_t value2 ){
#ifdef LOGDOG_CYCLIC_SUPPORT
		int logfuncid;
		if ((RadioHALCyclicLog::C_LOGID_TUNER_CONFIG == logId)
		|| (RadioHALCyclicLog::C_LOGID_READ_PROXI == logId)) {
			logfuncid = RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_IMPORTANT;
		} else {
			logfuncid = RadioHALCyclicLog::C_LOGFUNCID_HALRADIO;
		}
	    const int ret = LogdogCyclic::getInstance(logfuncid).write(
        LogdogCyclicData(logId)
		.put( static_cast<unsigned char>(value1) )
		.put( static_cast<unsigned char>(value2) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

	    if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)value1;
		(void)value2;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for Id parameter<br>
// @brief		RadioCyclicLog output for Id parameter
// @param		[in] logId : Log Id
// @param		[in] Id : Id
// @~japanese
// RadioCyclicLogパラメータId出力<br>
// @brief		RadioCyclicLogパラメータId出力
// @param		[in] Id : Id
// @~
	void RadioCyclicLog::outputHALRADIOINT32Param( const int logId , int32_t Id ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		int logfuncid;
		if (RadioHALCyclicLog::C_LOGID_APPSTOP_COMPLETE_NOTSEND == logId) {
			logfuncid = RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_IMPORTANT;
		} else if ((RadioHALCyclicLog::C_LOGID_RECIEVE_SLS_DATA == logId)
		|| (RadioHALCyclicLog::C_LOGID_DAB_TUNERINITIALIZE_RETRY == logId)) {
			logfuncid = RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB;
		} else {
			logfuncid = RadioHALCyclicLog::C_LOGFUNCID_HALRADIO;
		}

		const int ret = LogdogCyclic::getInstance(logfuncid).write(
        LogdogCyclicData(logId)
		.put( static_cast<int>(Id) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)Id;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for Result parameter<br>
// @brief		RadioCyclicLog output for Result parameter
// @param		[in] logId : Log Id
// @param		[in] Result : Result
// @~japanese
// RadioCyclicLogパラメータResult出力<br>
// @brief		RadioCyclicLogパラメータResult出力
// @param		[in] Result : Result
// @~
	void RadioCyclicLog::outputHALRADIOResultParam( const int logId , e_MeResult e_result ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put( static_cast<int>(e_result) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)e_result;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for getAmFmRegionConfig parameter<br>
// @brief		RadioCyclicLog output for getAmFmRegionConfig parameter
// @param		[in] logId : Log Id
// @param		[in] result : Result
// @~japanese
// RadioCyclicLogパラメータgetAmFmRegionConfig出力<br>
// @brief		RadioCyclicLogパラメータgetAmFmRegionConfig出力
// @param		[in] logId : Log Id
// @param		[in] result : Result
// @~
	void RadioCyclicLog::outputHALRADIOAmFmRegionConfigParam( const int logId, e_MeResult e_result, t_MeAmFmRegionConfig& amfmConfig ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put( static_cast<int>(e_result) )
		.put( static_cast<int>(amfmConfig.amRanges.lowerBound) )
		.put( static_cast<int>(amfmConfig.amRanges.upperBound) )
		.put( static_cast<int>(amfmConfig.amRanges.spacing) )
		.put( static_cast<int>(amfmConfig.amRanges.scanSpacing) )
		.put( static_cast<int>(amfmConfig.fmRanges.lowerBound) )
		.put( static_cast<int>(amfmConfig.fmRanges.upperBound) )
		.put( static_cast<int>(amfmConfig.fmRanges.spacing) )
		.put( static_cast<int>(amfmConfig.fmRanges.scanSpacing) )
		.put( static_cast<unsigned char>(amfmConfig.fmDeemphasis) )
		.put( static_cast<unsigned char>(amfmConfig.fmRds) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)e_result;
		(void)amfmConfig;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for int parameter<br>
// @brief		RadioCyclicLog output for int parameter
// @param		[in] logId : Log Id
// @param		[in] result : Result
// @param		[in] value : value
// @~japanese
// RadioCyclicLogパラメータint出力<br>
// @brief		RadioCyclicLogパラメータint出力
// @param		[in] logId : Log Id
// @param		[in] result : Result
// @param		[in] value : value
// @~
	void RadioCyclicLog::outputHALRADIOResultINT8Param( const int logId, e_MeResult e_result, int32_t value ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put( static_cast<int>(e_result) )
		.put( int32toCharCheck(value) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)e_result;
		(void)value;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for ProgramInfo parameter<br>
// @brief		RadioCyclicLog output for ProgramInfo parameter
// @param		[in] logId : Log Id
// @param		[in] result : Result
// @param		[in] Info : ProgramInfo
// @~japanese
// RadioCyclicLogパラメータProgramInfo出力<br>
// @brief		RadioCyclicLogパラメータProgramInfo出力
// @param		[in] logId : Log Id
// @param		[in] result : Result
// @param		[in] Info : ProgramInfo
// @~
	void RadioCyclicLog::outputHALRADIOResultInfoParam( const int logId, e_MeResult e_result, t_MeProgramInfo& Info ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		bool secondaryId_flg = false;
		bool metadata_flg = false;
		size_t secondaryId_size = Info.selector.secondaryIds.size();
		size_t metadata_size = Info.metadata.size();

		std::vector<t_MeMetadata> metadata;
		metadata.clear();

		if( 0U == secondaryId_size ){
			secondaryId_flg = true;
			Info.selector.secondaryIds.resize(1U);
			Info.selector.secondaryIds[0].type = 0;
			Info.selector.secondaryIds[0].value = 0;
		}
		if(5U > metadata_size ){
			metadata_flg = true;
			metadata = Info.metadata;
			Info.metadata.resize(5U);
			for(size_t i = metadata_size; i < 5U; i++ ){
				Info.metadata[i].key = 0;
				Info.metadata[i].intValue = 0;
				Info.metadata[i].stringValue = "";
			}
		}

		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put( static_cast<int>(e_result) )
		.put( static_cast<unsigned int>(Info.selector.band) )
		.put( static_cast<int>(Info.selector.primaryId.type) )
		.put( intCheck(Info.selector.primaryId.value) )
		.put( ucharCheck(secondaryId_size) )
		// secondaryIds Type
		.put( static_cast<int>(Info.selector.secondaryIds[0].type) )
		// secondaryIds Value
		.put( intCheck(Info.selector.secondaryIds[0].value) )
		.put( static_cast<int>(Info.logicallyTunedTo.type) )
		.put( intCheck(Info.logicallyTunedTo.value) )
		.put( static_cast<int>(Info.physicallyTunedTo.type) )
		.put( intCheck(Info.physicallyTunedTo.value) )
		.put( charCheck( Info.relatedContent.size() ) )
		.put( static_cast<unsigned int>(Info.infoFlags) )
		.put( static_cast<int>(Info.signalQuality) )
		.put( charCheck( metadata_size ) )
		// metadata Type / metadata intValue / metadata stringValue
		.put( static_cast<int>(Info.metadata[0].key) )
		.put( intCheck(Info.metadata[0].intValue) )
		.put( 8, Info.metadata[0].stringValue )
		.put( static_cast<int>(Info.metadata[1].key) )
		.put( intCheck(Info.metadata[1].intValue) )
		.put( 8, Info.metadata[1].stringValue )
		.put( static_cast<int>(Info.metadata[2].key) )
		.put( intCheck(Info.metadata[2].intValue) )
		.put( 8, Info.metadata[2].stringValue )
		.put( static_cast<int>(Info.metadata[3].key) )
		.put( intCheck(Info.metadata[3].intValue) )
		.put( 8, Info.metadata[3].stringValue )
		.put( static_cast<int>(Info.metadata[4].key) )
		.put( intCheck(Info.metadata[4].intValue) )
		.put( 8, Info.metadata[4].stringValue )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }

		if( true == secondaryId_flg ){
			Info.selector.secondaryIds.resize(0U);
		}
		if( true == metadata_flg ){
			Info.metadata = metadata;
			metadata.clear();
		}
#else
		(void)logId;
		(void)e_result;
		(void)Info;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for ProgramInfo parameter<br>
// @brief		RadioCyclicLog output for ProgramInfo parameter
// @param		[in] logId : Log Id
// @param		[in] Info : ProgramInfo
// @~japanese
// RadioCyclicLogパラメータProgramInfo出力<br>
// @brief		RadioCyclicLogパラメータProgramInfo出力
// @param		[in] logId : Log Id
// @param		[in] Info : ProgramInfo
// @~
	void RadioCyclicLog::outputHALRADIOInfoParam( const int logId, t_MeProgramInfo& Info ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		bool secondaryId_flg = false;
		bool metadata_flg = false;
		size_t secondaryId_size = Info.selector.secondaryIds.size();
		size_t metadata_size = Info.metadata.size();

		std::vector<t_MeMetadata> metadata;
		metadata.clear();

		if( 0U == secondaryId_size ){
			secondaryId_flg = true;
			Info.selector.secondaryIds.resize(1U);
			Info.selector.secondaryIds[0].type = 0;
			Info.selector.secondaryIds[0].value = 0;
		}
		if(5U > metadata_size ){
			metadata_flg = true;
			metadata = Info.metadata;
			Info.metadata.resize(5U);
			for(size_t i = metadata_size; i < 5U; i++){
				Info.metadata[i].key = 0;
				Info.metadata[i].intValue = 0;
				Info.metadata[i].stringValue = "";
			}
		}

		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put( static_cast<unsigned int>(Info.selector.band) )
		.put( static_cast<int>(Info.selector.primaryId.type) )
		.put( intCheck(Info.selector.primaryId.value) )
		.put( ucharCheck( secondaryId_size ) )
		// secondaryIds Type
		.put( static_cast<int>(Info.selector.secondaryIds[0].type) )
		// secondaryIds Value
		.put( intCheck(Info.selector.secondaryIds[0].value) )
		.put( static_cast<int>(Info.logicallyTunedTo.type) )
		.put( intCheck(Info.logicallyTunedTo.value) )
		.put( static_cast<int>(Info.physicallyTunedTo.type) )
		.put( intCheck(Info.physicallyTunedTo.value) )
		.put( charCheck(Info.relatedContent.size()) )
		.put( static_cast<unsigned int>(Info.infoFlags) )
		.put( static_cast<int>(Info.signalQuality) )
		.put( charCheck( metadata_size ) )
		// metadata Type / metadata intValue / metadata stringValue
		.put( static_cast<int>(Info.metadata[0].key) )
		.put( intCheck(Info.metadata[0].intValue) )
		.put( 8, Info.metadata[0].stringValue )
		.put( static_cast<int>(Info.metadata[1].key) )
		.put( intCheck(Info.metadata[1].intValue) )
		.put( 8, Info.metadata[1].stringValue )
		.put( static_cast<int>(Info.metadata[2].key) )
		.put( intCheck(Info.metadata[2].intValue) )
		.put( 8, Info.metadata[2].stringValue )
		.put( static_cast<int>(Info.metadata[3].key) )
		.put( intCheck(Info.metadata[3].intValue) )
		.put( 8, Info.metadata[3].stringValue )
		.put( static_cast<int>(Info.metadata[4].key) )
		.put( intCheck(Info.metadata[4].intValue) )
		.put( 8, Info.metadata[4].stringValue )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }

		if( true == secondaryId_flg ){
			Info.selector.secondaryIds.resize(0U);
		}
		if( true == metadata_flg ){
			Info.metadata = metadata;
			metadata.clear();
		}
#else
		(void)logId;
		(void)Info;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for ProgramInfoList parameter<br>
// @brief		RadioCyclicLog output for ProgramInfoList parameter
// @param		[in] logId : Log Id
// @param		[in] Info : ProgramInfoList
// @~japanese
// RadioCyclicLogパラメータProgramInfoList出力<br>
// @brief		RadioCyclicLogパラメータProgramInfoList出力
// @param		[in] logId : Log Id
// @param		[in] Info : ProgramInfoList
// @~
	void RadioCyclicLog::outputHALRADIOINT8ListParam(
		const int logId,
		std::vector<t_MeProgramInfo>& Info)
	{
#ifdef LOGDOG_CYCLIC_SUPPORT
		size_t listSize = Info.size();
		std::vector<t_MeProgramIdentifier> tmpLogic;
		std::vector<t_MeProgramIdentifier> tmpPhysic;
		std::vector<t_MeMetadata> tmpMeta;
		size_t pos = 0U;
		while(pos < listSize){
			tmpLogic.clear();
			tmpPhysic.clear();
			tmpMeta.clear();
			tmpLogic.resize(5U);
			tmpPhysic.resize(5U);
			tmpMeta.resize(5U);
			unsigned int band = static_cast<unsigned int>(Info[pos].selector.band);
			for(size_t i = 0U; i < 5U; i++){
				if(pos < listSize){
					// PI/SID_EXT
					tmpLogic[i].type = Info[pos].logicallyTunedTo.type;
					tmpLogic[i].value = Info[pos].logicallyTunedTo.value;
					// Freq
					tmpPhysic[i].type = Info[pos].physicallyTunedTo.type;
					tmpPhysic[i].value = Info[pos].physicallyTunedTo.value;
					// PS/ServiceName
					size_t metaPos = 0U;
					std::vector<t_MeMetadata> tmpMetadata;
					tmpMetadata.clear();
					tmpMetadata = Info[pos].metadata;
					if( true == searchMetaStr(Info[pos].selector.band,tmpMetadata,metaPos)){
						tmpMeta[i].key = Info[pos].metadata[metaPos].key;
						tmpMeta[i].intValue = 0;
						tmpMeta[i].stringValue = Info[pos].metadata[metaPos].stringValue;
					} else {
						tmpMeta[i].key = 0;
						tmpMeta[i].intValue = 0;
						tmpMeta[i].stringValue = "";
					}
				} else {
					// PI/SID_EXT
					tmpLogic[i].type = 0;
					tmpLogic[i].value = 0;
					// Freq
					tmpPhysic[i].type = 0;
					tmpPhysic[i].value = 0;
					// PS/ServiceName
					tmpMeta[i].key = 0;
					tmpMeta[i].intValue = 0;
					tmpMeta[i].stringValue = "";
				}
				pos++;
			}

			const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(logId)
			.put( band )
			.put( static_cast<int>(tmpLogic[0].type) )
			.put( intCheck(tmpLogic[0].value) )
			.put( static_cast<int>(tmpPhysic[0].type) )
			.put( intCheck(tmpPhysic[0].value) )
			.put( static_cast<int>(tmpMeta[0].key) )
			.put( 8, tmpMeta[0].stringValue )
			.put( static_cast<int>(tmpLogic[1].type) )
			.put( intCheck(tmpLogic[1].value) )
			.put( static_cast<int>(tmpPhysic[1].type) )
			.put( intCheck(tmpPhysic[1].value) )
			.put( static_cast<int>(tmpMeta[1].key) )
			.put( 8, tmpMeta[1].stringValue )
			.put( static_cast<int>(tmpLogic[2].type) )
			.put( intCheck(tmpLogic[2].value) )
			.put( static_cast<int>(tmpPhysic[2].type) )
			.put( intCheck(tmpPhysic[2].value) )
			.put( static_cast<int>(tmpMeta[2].key) )
			.put( 8, tmpMeta[2].stringValue )
			.put( static_cast<int>(tmpLogic[3].type) )
			.put( intCheck(tmpLogic[3].value) )
			.put( static_cast<int>(tmpPhysic[3].type) )
			.put( intCheck(tmpPhysic[3].value) )
			.put( static_cast<int>(tmpMeta[3].key) )
			.put( 8, tmpMeta[3].stringValue )
			.put( static_cast<int>(tmpLogic[4].type) )
			.put( intCheck(tmpLogic[4].value) )
			.put( static_cast<int>(tmpPhysic[4].type) )
			.put( intCheck(tmpPhysic[4].value) )
			.put( static_cast<int>(tmpMeta[4].key) )
			.put( 8, tmpMeta[4].stringValue )
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

			if (ret != 0)
			{
				RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
			}
		}
#else
		(void)logId;
		(void)Info;
#endif
	}

// ***************************************************************************
// @~english
// Search Str Meta<br>
// @brief		Search Str Meta
// @param		[in] band : band
// @param		[in] meta : metaList
// @param		[out] metaPos : result meta pos
// @~japanese
// Search Str Meta<br>
// @brief		Search Str Meta
// @param		[in] band : band
// @param		[in] meta : metaList
// @param		[out] metaPos : result meta pos
// @~
	bool RadioCyclicLog::searchMetaStr(
		e_MeBand band,
		std::vector<t_MeMetadata>& meta,
		size_t& metaPos)
	{
		bool ret = false;
		bool bandCheck = false;
		const size_t metaSize = meta.size();
		e_MeMetadataKey metaKey = e_MeMetadataKey::E_ME_RDS_PS;
		if(e_MeBand::E_ME_FM == band){
			bandCheck = true;
		} else if(e_MeBand::E_ME_DAB == band){
			bandCheck = true;
			metaKey = e_MeMetadataKey::E_ME_DAB_SERVICE_NAME;
		} else {
			// NOP
		}
		if(true == bandCheck){
			for(size_t i = 0U;i<metaSize;i++){
				if(static_cast<int32_t>(metaKey) == meta[i].key){
					metaPos = i;
					ret = true;
					break;
				}
			}
		}
		return ret;
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for ProgramListUpdated parameter<br>
// @brief		RadioCyclicLog output for ProgramListUpdated parameter
// @param		[in] logId : Log Id
// @param		[in] aPurge : purge
// @param		[in] aComplete : complete
// @param		[in] addedSize : added size
// @param		[in] modifiedSize : modified size
// @param		[in] removedSize : removed size
// @~japanese
// RadioCyclicLogパラメータProgramListUpdated出力<br>
// @brief		RadioCyclicLogパラメータProgramListUpdated出力
// @param		[in] logId : Log Id
// @param		[in] aPurge : purge
// @param		[in] aComplete : complete
// @param		[in] addedSize : added size
// @param		[in] modifiedSize : modified size
// @param		[in] removedSize : removed size
// @~
	void RadioCyclicLog::outputHALRADIOProgramListUpdatedParam(
			const int logId,
			bool aPurge,
			bool aComplete,
			size_t addedSize,
			size_t modifiedSize,
			size_t removedSize) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		char purge = 0;
		char complete = 0;
		if(true == aPurge){
			purge = 1;
		}
		if(true == aComplete){
			complete = 1;
		}
	    const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put(purge)
		.put(complete)
		.put(static_cast<unsigned int>(addedSize))
		.put(static_cast<unsigned int>(modifiedSize))
		.put(static_cast<unsigned int>(removedSize))
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)aPurge;
		(void)aComplete;
		(void)addedSize;
		(void)modifiedSize;
		(void)removedSize;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for DeviceRead parameter<br>
// @brief		RadioCyclicLog output for DeviceRead parameter
// @param		[in] logId : Log Id
// @param		[in] result : Result
// @param		[in] length : length
// @param		[in] data : ReadData
// @~japanese
// RadioCyclicLogパラメータDeviceRead出力<br>
// @brief		RadioCyclicLogパラメータDeviceRead出力
// @param		[in] logId : Log Id
// @param		[in] result : Result
// @param		[in] length : length
// @param		[in] data : ReadData
// @~
	void RadioCyclicLog::outputHALRADIODevReadParam( const int logId, e_MeResult e_result, int32_t length, std::string data ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put( static_cast<int>(e_result) )
		.put( static_cast<int>(length) )
		.put(8,data)
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)e_result;
		(void)length;
		(void)data;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for TunerState parameter<br>
// @brief		RadioCyclicLog output for TunerState parameter
// @param		[in] logId : Log Id
// @param		[in] state : Tuner State
// @~japanese
// RadioCyclicLogパラメータTunerState出力<br>
// @brief		RadioCyclicLogパラメータTunerState出力
// @param		[in] logId : Log Id
// @param		[in] state : Tuner State
// @~
	void RadioCyclicLog::outputHALRADIOTunerStateParam( const int logId, e_MeTunerState state ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put( static_cast<unsigned char>(state) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)state;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for FMSignalQuality parameter<br>
// @brief		RadioCyclicLog output for FMSignalQuality parameter
// @param		[in] logId : Log Id
// @param		[in] result : Result
// @param		[in] value : value
// @param		[in] qua : FMSignalQuality
// @~japanese
// RadioCyclicLogパラメータFMSignalQuality出力<br>
// @brief		RadioCyclicLogパラメータFMSignalQuality出力
// @param		[in] logId : Log Id
// @param		[in] result : Result
// @param		[in] value : value
// @param		[in] qua : FMSignalQuality
// @~
	void RadioCyclicLog::outputHALRADIOQuaFMParam( const int logId, e_MeResult e_result, int32_t value, t_MeFMSignalQuality& qua ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put( static_cast<int>(e_result) )
		.put( int32toCharCheck(value) )
		.put( static_cast<char>(qua.type) )
		.put( static_cast<int>(qua.frequency) )
		.put( static_cast<int>(qua.level) )
		.put( static_cast<int>(qua.multipath) )
		.put( static_cast<int>(qua.usn) )
		.put( static_cast<int>(qua.ifValue) )
		.put( static_cast<int>(qua.bw) )
		.put( static_cast<int>(qua.mod) )
		.put( static_cast<int>(qua.inputAGC) )
		.put( static_cast<int>(qua.feadbackAGC) )
		.put( static_cast<int>(qua.levelMain) )
		.put( static_cast<int>(qua.levelSub) )
		.put( static_cast<int>(qua.qLevel) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)e_result;
		(void)value;
		(void)qua;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for AMSignalQuality parameter<br>
// @brief		RadioCyclicLog output for AMSignalQuality parameter
// @param		[in] logId : Log Id
// @param		[in] result : Result
// @param		[in] value : value
// @param		[in] qua : AMSignalQuality
// @~japanese
// RadioCyclicLogパラメータAMSignalQuality出力<br>
// @brief		RadioCyclicLogパラメータAMSignalQuality出力
// @param		[in] logId : Log Id
// @param		[in] result : Result
// @param		[in] value : value
// @param		[in] qua : AMSignalQuality
// @~
	void RadioCyclicLog::outputHALRADIOQuaAMParam( const int logId, e_MeResult e_result, int32_t value, t_MeAMSignalQuality& qua ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put( static_cast<int>(e_result) )
		.put( int32toCharCheck(value) )
		.put( static_cast<int>(qua.frequency) )
		.put( static_cast<int>(qua.level) )
		.put( static_cast<int>(qua.adjacent) )
		.put( static_cast<int>(qua.ifValue) )
		.put( static_cast<int>(qua.coChannel) )
		.put( static_cast<int>(qua.mod) )
		.put( static_cast<int>(qua.inputAGC) )
		.put( static_cast<int>(qua.feadbackAGC) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)e_result;
		(void)value;
		(void)qua;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for DABSignalQuality parameter<br>
// @brief		RadioCyclicLog output for DABSignalQuality parameter
// @param		[in] logId : Log Id
// @param		[in] result : Result
// @param		[in] qua : DABSignalQuality
// @~japanese
// RadioCyclicLogパラメータDABSignalQuality出力<br>
// @brief		RadioCyclicLogパラメータDABSignalQuality出力
// @param		[in] logId : Log Id
// @param		[in] result : Result
// @param		[in] qua : DABSignalQuality
// @~
	void RadioCyclicLog::outputHALRADIOQuaDABParam( const int logId, e_MeResult e_result, t_MeDABSignalQuality& qua ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put( static_cast<int>(e_result) )
		.put( static_cast<char>(qua.type) )
		.put( static_cast<int>(qua.frequency) )
		.put( static_cast<int>(qua.leveldbm) )
		.put( static_cast<int>(qua.level) )
		.put( static_cast<int>(qua.sn) )
		.put( static_cast<int>(qua.berSignificant) )
		.put( static_cast<int>(qua.berExponent) )
		.put( static_cast<unsigned int>(qua.ensembleId) )
		.put( static_cast<unsigned char>(qua.ecc) )
		.put( static_cast<unsigned int>(qua.sid) )
		.put( static_cast<unsigned char>(qua.decodingStatus) )
		.put( static_cast<unsigned char>(qua.audioTuner) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)e_result;
		(void)qua;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for AntennaStatus parameter<br>
// @brief		RadioCyclicLog output for AntennaStatus parameter
// @param		[in] logId : Log Id
// @param		[in] result : Result
// @param		[in] value : value
// @param		[in] qua : AntennaStatus
// @~japanese
// RadioCyclicLogパラメータAntennaStatus出力<br>
// @brief		RadioCyclicLogパラメータAntennaStatus出力
// @param		[in] logId : Log Id
// @param		[in] result : Result
// @param		[in] value : value
// @param		[in] qua : AntennaStatus
// @~
	void RadioCyclicLog::outputHALRADIOQuaAntennaParam( const int logId, e_MeResult e_result, int32_t value, std::vector<t_MeAntennaStatus>& qua ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		int ret = -1;
		if(0U < qua.size() ){
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(logId)
			.put( static_cast<int>(e_result) )
			.put( int32toCharCheck(value) )
			.put( static_cast<char>(qua[0].type) )
			.put( static_cast<int>(qua[0].frequency) )
			.put( static_cast<int>(qua[0].phantomSupplyVoltage) )
			.put( static_cast<int>(qua[0].phantomSupplyCurrent) )
			.put( static_cast<char>(qua[0].antennaStatus) )
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
		}

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)e_result;
		(void)value;
		(void)qua;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for RadioHistoricalData parameter<br>
// @brief		RadioCyclicLog output for RadioHistoricalData parameter
// @param		[in] logId : Log Id
// @param		[in] result : Result
// @param		[in] value : value
// @param		[in] hisData : RadioHistoricalData
// @~japanese
// RadioCyclicLogパラメータRadioHistoricalData出力<br>
// @brief		RadioCyclicLogパラメータRadioHistoricalData出力
// @param		[in] logId : Log Id
// @param		[in] result : Result
// @param		[in] value : value
// @param		[in] hisData : RadioHistoricalData
// @~
	void RadioCyclicLog::outputHALRADIOHisDataParam( const int logId, e_MeResult e_result, int32_t value, t_MeRadioHistoricalData& hisData ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put( static_cast<int>(e_result) )
		.put( int32toCharCheck(value) )
		.put( static_cast<unsigned int>(hisData.band) )
		.put( static_cast<int>(hisData.totalUsageTime) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)e_result;
		(void)value;
		(void)hisData;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for RadioHistoricalData parameter<br>
// @brief		RadioCyclicLog output for RadioHistoricalData parameter
// @param		[in] logId : Log Id
// @param		[in] result : Result
// @param		[in] value : value
// @param		[in] hisData : RadioHistoricalData
// @~japanese
// RadioCyclicLogパラメータRadioHistoricalData出力<br>
// @brief		RadioCyclicLogパラメータRadioHistoricalData出力
// @param		[in] logId : Log Id
// @param		[in] result : Result
// @param		[in] value : value
// @param		[in] hisData : RadioHistoricalData
// @~
	void RadioCyclicLog::outputHALRADIOListUpdatedParam( const int logId, int32_t value, std::vector<t_MeAnnouncement>& announcement ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		bool announce_temp = false;
		bool secondaryId = false;

		if( 0 == static_cast<int>( value ) )
		{
			announce_temp = true;
			announcement.resize(1U);
			announcement[0].selector.band = static_cast<e_MeBand>(0);
			announcement[0].selector.primaryId.type = static_cast<int32_t>(e_MeIdentifierType::E_ME_INVALID);
			announcement[0].selector.primaryId.value = 0;
		}

		size_t secondary_size = announcement[0].selector.secondaryIds.size();
		// CERT INT31-C 2019/3/15 Mgi5 Kamei
		if( (0U == secondary_size)
		|| (secondary_size > UCHAR_MAX) ){
			secondary_size = 0U;
			secondaryId = true;
			// CERT PRE31-C 2019/03/15 Mgi5 Kowada
			t_MeAnnouncement* pAncProgram1 = &announcement[0];
			pAncProgram1->selector.secondaryIds.resize(1U);
			pAncProgram1->selector.secondaryIds[0].type = 0;
			pAncProgram1->selector.secondaryIds[0].value = 0;
		}

		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put( int32toCharCheck(value) )
		.put( static_cast<unsigned int>(announcement[0].selector.band) )
		.put( static_cast<int>(announcement[0].selector.primaryId.type) )
		.put( intCheck(announcement[0].selector.primaryId.value) )
		.put( ucharCheck( secondary_size ) )
		// secondaryIds Type
		.put( static_cast<int>(announcement[0].selector.secondaryIds[0].type) )
		// secondaryIds Value
		.put( intCheck(announcement[0].selector.secondaryIds[0].value) )
		.put( static_cast<unsigned char>( announcement[0].type ) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }

		if( true == secondaryId ){
			// CERT PRE31-C 2019/03/15 Mgi5 Kowada
			t_MeAnnouncement* pAncProgram2 = &announcement[0];
			pAncProgram2->selector.secondaryIds.resize(0U);
		}
		if( true == announce_temp ){
			announcement.resize(0U);
		}
#else
		(void)logId;
		(void)value;
		(void)announcement;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for 1 parameter<br>
// @brief		RadioCyclicLog output for 1 parameter(0x2002)
// @param		[in] logId : Log Id
// @param		[in] id : Id
// @~japanese
// RadioCyclicLog1パラメータ出力<br>
// @brief		RadioCyclicLog1パラメータ出力(0x2002)
// @param		[in] logId : Log Id
// @param		[in] imageId : ImageId
// @~
	void RadioCyclicLog::outputHALRADIOgetImage( const int logId, const int32_t imageId ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put(static_cast<int>(imageId) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)imageId;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for 2 parameter<br>
// @brief		RadioCyclicLog output for 2 parameter(0x2007)
// @param		[in] logId : Log Id
// @param		[in] enabled : Announcement
// @~japanese
// RadioCyclicLog2パラメータ出力<br>
// @brief		RadioCyclicLog2パラメータ出力(0x2007)
// @param		[in] logId : Log Id
// @param		[in] enabled : Announcement
// @~
	void RadioCyclicLog::outputHALRADIOregisterAnnouncement( const int logId, const std::vector<e_MeAnnouncementType>& enabled) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		size_t enabledAnnouncementNum = enabled.size();
		std::vector<e_MeAnnouncementType> AnnouncementType(18U);
		for(size_t i = 0U; i < 18U; i++ ){
			if(i < enabledAnnouncementNum){
				AnnouncementType[i] = enabled[i];
			} else {
				AnnouncementType[i] = static_cast<e_MeAnnouncementType>(0);
			}
		}

		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put(static_cast<unsigned char>(enabledAnnouncementNum) )
		.put(static_cast<unsigned char>(AnnouncementType[0]))
		.put(static_cast<unsigned char>(AnnouncementType[1]))
		.put(static_cast<unsigned char>(AnnouncementType[2]))
		.put(static_cast<unsigned char>(AnnouncementType[3]))
		.put(static_cast<unsigned char>(AnnouncementType[4]))
		.put(static_cast<unsigned char>(AnnouncementType[5]))
		.put(static_cast<unsigned char>(AnnouncementType[6]))
		.put(static_cast<unsigned char>(AnnouncementType[7]))
		.put(static_cast<unsigned char>(AnnouncementType[8]))
		.put(static_cast<unsigned char>(AnnouncementType[9]))
		.put(static_cast<unsigned char>(AnnouncementType[10]))
		.put(static_cast<unsigned char>(AnnouncementType[11]))
		.put(static_cast<unsigned char>(AnnouncementType[12]))
		.put(static_cast<unsigned char>(AnnouncementType[13]))
		.put(static_cast<unsigned char>(AnnouncementType[14]))
		.put(static_cast<unsigned char>(AnnouncementType[15]))
		.put(static_cast<unsigned char>(AnnouncementType[16]))
		.put(static_cast<unsigned char>(AnnouncementType[17]))
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)enabled;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for 1 parameter<br>
// @brief		RadioCyclicLog output for 1 parameter(0x2008)
// @param		[in] logId : Log Id
// @param		[in] type : FactorySet Type
// @~japanese
// RadioCyclicLog1パラメータ出力<br>
// @brief		RadioCyclicLog1パラメータ出力(0x2008)
// @param		[in] logId : Log Id
// @param		[in] type : FactorySetタイプ
// @~
	void RadioCyclicLog::outputHALRADIOfactorySetting( const int logId, const e_MeFactorySetType type ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put(static_cast<unsigned char>(type) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)type;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for 7 parameter<br>
// @brief		RadioCyclicLog output for 7 parameter(0x2009)
// @param		[in] logId : Log Id
// @param		[in] program : ProgramSelector
// @param		[in] muteType : Audio MuteType
// @~japanese
// RadioCyclicLog7パラメータ出力<br>
// @brief		RadioCyclicLog7パラメータ出力(0x2009)
// @param		[in] logId : Log Id
// @param		[in] program : ProgramSelector
// @param		[in] muteType : Audio MuteType
// @~
	void RadioCyclicLog::outputHALRADIOtune( const int logId
											, const t_MeProgramSelector& program
											, e_MeAudioMuteType muteType) {
#ifdef LOGDOG_CYCLIC_SUPPORT		
		t_MeProgramSelector selector = program;
		size_t num = selector.secondaryIds.size();
		if( 0U >= num ){
			selector.secondaryIds.resize(1U);
			selector.secondaryIds[0].type = 0;
			selector.secondaryIds[0].value = 0;
		}
		
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put(static_cast<unsigned int>(selector.band) )
		.put(static_cast<int>(selector.primaryId.type) )
		.put(intCheck(selector.primaryId.value) )
		.put(static_cast<unsigned char>(num) )
		.put(static_cast<int>(selector.secondaryIds[0].type) )
		.put(intCheck(selector.secondaryIds[0].value) )
		.put(static_cast<unsigned char>(muteType) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)program;
		(void)muteType;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for 1 parameter<br>
// @brief		RadioCyclicLog output for 1 parameter(0x200A)
// @param		[in] logId : Log Id
// @param		[in] announcementData : Announcement Information
// @~japanese
// RadioCyclicLog1パラメータ出力<br>
// @brief		RadioCyclicLog1パラメータ出力(0x200A)
// @param		[in] logId : Log Id
// @param		[in] announcementData : Announcement情報
// @~
	void RadioCyclicLog::outputHALRADIOinterruptTune( const int logId, const t_MeAnnouncement& announcementData ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		t_MeAnnouncement info = announcementData;
		size_t num = info.selector.secondaryIds.size();
		if( 0U >= num ){
			info.selector.secondaryIds.resize(1U);
			info.selector.secondaryIds[0].type = 0;
			info.selector.secondaryIds[0].value = 0;
		}

		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put(static_cast<unsigned int>(info.selector.band) )
		.put(static_cast<int>(info.selector.primaryId.type) )
		.put(intCheck(info.selector.primaryId.value) )
		.put(static_cast<unsigned char>(num) )
		.put(static_cast<int>(info.selector.secondaryIds[0].type) )
		.put(intCheck(info.selector.secondaryIds[0].value) )
		.put(static_cast<unsigned char>(info.type) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)announcementData;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for 2 parameter<br>
// @brief		RadioCyclicLog output for 2 parameter(0x200B)
// @param		[in] logId : Log Id
// @param		[in] scanBand : Band for Scan
// @param		[in] tuner : Tuner for Scan
// @~japanese
// RadioCyclicLog2パラメータ出力<br>
// @brief		RadioCyclicLog2パラメータ出力(0x200B)
// @param		[in] logId : Log Id
// @param		[in] scanBand : Scan用Band
// @param		[in] tuner : Scan用Tuner
// @~
	void RadioCyclicLog::outputHALRADIOscan( const int logId, const e_MeBand scanBand, const e_MeScanTuner tuner ) {
#ifdef LOGDOG_CYCLIC_SUPPORT		
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put(static_cast<unsigned int>(scanBand) )
		.put(static_cast<unsigned char>(tuner) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)scanBand;
		(void)tuner;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for 4 parameter<br>
// @brief		RadioCyclicLog output for 4 parameter(0x200C)
// @param		[in] logId : Log Id
// @param		[in] direction : Seek Direction
// @param		[in] skipSub : skipSub Channel
// @param		[in] identifier : Band for Scan
// @param		[in] startFreq : Seek Start Frequency
// @~japanese
// RadioCyclicLog4パラメータ出力<br>
// @brief		RadioCyclicLog4パラメータ出力(0x200C)
// @param		[in] logId : Log Id
// @param		[in] direction : Seek方向
// @param		[in] skipSub : skipSubチャネル
// @param		[in] identifier : Band for Scan
// @param		[in] startFreq : Seek Start Frequency
// @~
	void RadioCyclicLog::outputHALRADIOseek( const int logId
										, const uint8_t direction
										, const uint8_t skipSub
										, const t_MeProgramIdentifier& startFreq ) {
#ifdef LOGDOG_CYCLIC_SUPPORT		
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put(static_cast<unsigned char>(direction) )
		.put(static_cast<unsigned char>(skipSub) )
		.put(static_cast<int>(startFreq.type) )
		.put(intCheck(startFreq.value) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)direction;
		(void)skipSub;
		(void)startFreq;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for 3 parameter<br>
// @brief		RadioCyclicLog output for 3 parameter(0x200D)
// @param		[in] logId : Log Id
// @param		[in] direction : Step Direction
// @param		[in] identifier : Band for Scan
// @param		[in] startFreq : Step Start Frequency
// @~japanese
// RadioCyclicLog3パラメータ出力<br>
// @brief		RadioCyclicLog3パラメータ出力(0x200D)
// @param		[in] logId : Log Id
// @param		[in] direction : Step方向
// @param		[in] identifier : Band for Scan
// @param		[in] startFreq : Step Start Frequency
// @~
	void RadioCyclicLog::outputHALRADIOstep( const int logId
											, const uint8_t direction
											, const t_MeProgramIdentifier& startFreq  ) {
#ifdef LOGDOG_CYCLIC_SUPPORT		
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put(static_cast<unsigned char>(direction) )
		.put(static_cast<int>(startFreq.type) )
		.put(intCheck(startFreq.value))
		.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)direction;
		(void)startFreq;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for 1 parameter(CancelType)<br>
// @brief		RadioCyclicLog output for 1 parameter(0x200E)
// @param		[in] logId : Log Id
// @param		[in] type : Cancel Type
// @~japanese
// RadioCyclicLog1パラメータ(CancelType)出力<br>
// @brief		RadioCyclicLog1パラメータ出力(0x200E)
// @param		[in] logId : Log Id
// @param		[in] type : Cancel Type
// @~
	void RadioCyclicLog::outputHALRADIOcancel( const int logId, const e_MeCancelType type ) {
#ifdef LOGDOG_CYCLIC_SUPPORT		
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put(static_cast<unsigned char>(type) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)type;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for 1 parameter<br>
// @brief		RadioCyclicLog output for 1 parameter(0x2011)
// @param		[in] logId : Log Id
// @param		[in] config : Config Type
// @~japanese
// RadioCyclicLog1パラメータ出力<br>
// @brief		RadioCyclicLog1パラメータ出力(0x2011)
// @param		[in] logId : Log Id
// @param		[in] config : Config Type
// @~
	void RadioCyclicLog::outputHALRADIOisConfigFlagSet( const int logId, const e_MeConfigFlag config ) {
#ifdef LOGDOG_CYCLIC_SUPPORT		
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put(static_cast<unsigned int>(config) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)config;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for 2 parameter<br>
// @brief		RadioCyclicLog output for 2 parameter(0x2012)
// @param		[in] logId : Log Id
// @param		[in] config : Config Type
// @param		[in] value : Config Flag
// @~japanese
// RadioCyclicLog2パラメータ出力<br>
// @brief		RadioCyclicLog2パラメータ出力(0x2012)
// @param		[in] logId : Log Id
// @param		[in] config : Config Type
// @param		[in] value : Config Flag
// @~
	void RadioCyclicLog::outputHALRADIOsetConfigFlag( const int logId, const e_MeConfigFlag config, const uint8_t value ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put(static_cast<unsigned int>(config) )
		.put(static_cast<unsigned char>(value) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)config;
		(void)value;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for 5 parameter<br>
// @brief		RadioCyclicLog output for 5 parameter(0x2015)
// @param		[in] logId : Log Id
// @param		[in] bandType : Band
// @param		[in] sort : Sort Mode
// @param		[in] order : Sort Order
// @param		[in] listFilter : StationList Filter
// @~japanese
// RadioCyclicLog5パラメータ出力<br>
// @brief		RadioCyclicLog5パラメータ出力(0x2015)
// @param		[in] logId : Log Id
// @param		[in] bandType : Band
// @param		[in] sort : Sort Mode
// @param		[in] order : Sort Order
// @param		[in] listFilter : StationList Filter
// @~
	void RadioCyclicLog::outputHALRADIOgetProgramList( const int logId
													, e_MeBand bandType
													, e_MeSortMode sort
													, e_MeSortOrder order
													, const std::vector<t_MeStationListFilter>& listFilter) {
#ifdef LOGDOG_CYCLIC_SUPPORT		
		size_t filterNum = listFilter.size();
		std::vector<t_MeStationListFilter> filter = listFilter;
		if (0U >= filterNum ){
			filter.resize(1U);
			filter[0].filterType = static_cast<e_MeFilterType>(0);
			filter[0].intValue = 0;
		}

		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put(static_cast<unsigned int>(bandType) )
		.put(static_cast<char>(sort) )
		.put(static_cast<char>(order) )
		.put(static_cast<unsigned char>(filterNum) )
		.put(static_cast<char>(filter[0].filterType) )
		.put(intCheck(filter[0].intValue) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
		filter.clear();
#else
		(void)logId;
		(void)bandType;
		(void)sort;
		(void)order;
		(void)listFilter;
#endif
	}
// ***************************************************************************
// @~english
// RadioCyclicLog output for 7 parameter<br>
// @brief		RadioCyclicLog output for 7 parameter(0x2016)
// @param		[in] logId : Log Id
// @param		[in] announcement : AnnouncementInformation
// @~japanese
// RadioCyclicLog7パラメータ出力<br>
// @brief		RadioCyclicLog7パラメータ出力(0x2016)
// @param		[in] logId : Log Id
// @param		[in] announcement : AnnouncementInformation
// @~
	void RadioCyclicLog::outputHALRADIOcancelAnnouncement( const int logId, const t_MeAnnouncement& announcement) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		t_MeAnnouncement announcementInfo = announcement;
		size_t secondlyIdNum = announcement.selector.secondaryIds.size();
		if ( 0U >= secondlyIdNum){
			announcementInfo.selector.secondaryIds.resize(1U);
			announcementInfo.selector.secondaryIds[0].type = 0;
			announcementInfo.selector.secondaryIds[0].value = 0;
		}

		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put(static_cast<unsigned int>(announcementInfo.selector.band) )
		.put(static_cast<int>(announcementInfo.selector.primaryId.type) )
		.put(intCheck(announcementInfo.selector.primaryId.value) )
		.put(static_cast<unsigned char>(secondlyIdNum) )
		.put(static_cast<int>(announcementInfo.selector.secondaryIds[0].type) )
		.put(intCheck(announcementInfo.selector.secondaryIds[0].value) )
		.put(static_cast<unsigned char>(announcementInfo.type) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)announcement;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for 4 parameter<br>
// @brief		RadioCyclicLog output for 4 parameter(0x2017)
// @param		[in] logId : Log Id
// @param		[in] configAM : AmFmBandRange
// @param		[in] configFM : AmFmBandRange
// @param		[in] fmDeemphasis : FM Deemphasis
// @param		[in] fmRds : FM RDS
// @~japanese
// RadioCyclicLog4パラメータ出力<br>
// @brief		RadioCyclicLog4パラメータ出力(0x2017)
// @param		[in] logId : Log Id
// @param		[in] logId : Log Id
// @param		[in] configAM : AmFmBandRange
// @param		[in] configFM : AmFmBandRange
// @param		[in] fmDeemphasis : FM Deemphasis
// @param		[in] fmRds : FM RDS
// @~
	void RadioCyclicLog::outputHALRADIOsetAmFmRegionConfig( const int logId
														, const t_MeAmFmBandRange configAM
														, const t_MeAmFmBandRange configFM
														, const uint8_t fmDeemphasis
														, const uint8_t fmRds ) {
#ifdef LOGDOG_CYCLIC_SUPPORT		
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put(static_cast<int>(configAM.lowerBound) )
		.put(static_cast<int>(configAM.upperBound) )
		.put(static_cast<int>(configAM.spacing) )
		.put(static_cast<int>(configAM.scanSpacing) )
		.put(static_cast<int>(configFM.lowerBound) )
		.put(static_cast<int>(configFM.upperBound) )
		.put(static_cast<int>(configFM.spacing) )
		.put(static_cast<int>(configFM.scanSpacing) )
		.put(static_cast<unsigned char>(fmDeemphasis) )
		.put(static_cast<unsigned char>(fmRds) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)configAM;
		(void)configFM;
		(void)fmDeemphasis;
		(void)fmRds;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for 1 parameter(Band)<br>
// @brief		RadioCyclicLog output for 1 parameter(0x2019)
// @param		[in] logId : Log Id
// @param		[in] type : Band Type
// @~japanese
// RadioCyclicLog1パラメータ(Band)出力<br>
// @brief		RadioCyclicLog1パラメータ出力(0x2019)
// @param		[in] logId : Log Id
// @param		[in] type : Band Type
// @~
	void RadioCyclicLog::outputHALRADIOband( const int logId, const e_MeBand type ) {
#ifdef LOGDOG_CYCLIC_SUPPORT		
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put(static_cast<unsigned int>(type))
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)type;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for 2 parameter<br>
// @brief		RadioCyclicLog output for 2 parameter(0x201A)
// @param		[in] logId : Metadata Num
// @param		[in] enabled : Metadata
// @~japanese
// RadioCyclicLog2パラメータ出力<br>
// @brief		RadioCyclicLog2パラメータ出力(0x201A)
// @param		[in] logId : Log Id
// @param		[in] enabled : Metadata
// @~
	void RadioCyclicLog::outputHALRADIOsetFilterMetadata( const int logId, const std::vector<e_MeMetadataKey>& enabled){
#ifdef LOGDOG_CYCLIC_SUPPORT		
		std::vector<e_MeMetadataKey> type(5U);
		size_t metadataNum = enabled.size();
		for(size_t i = 0U; i < 5U; i++){
			if(i < metadataNum){
				type[i] = enabled[i];
			}else{
				type[i] = static_cast<e_MeMetadataKey>(0);
			}
		}
		
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put(static_cast<unsigned char>(metadataNum) )
		.put(static_cast<int>(type[0]) )
		.put(static_cast<int>(type[1]) )
		.put(static_cast<int>(type[2]) )
		.put(static_cast<int>(type[3]) )
		.put(static_cast<int>(type[4]) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)enabled;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for 1 parameter<br>
// @brief		RadioCyclicLog output for 1 parameter(0x201B)
// @param		[in] logId : Log Id
// @param		[in] mode : DiagEng Mode
// @~japanese
// RadioCyclicLog1パラメータ出力<br>
// @brief		RadioCyclicLog1パラメータ出力(0x201B)
// @param		[in] logId : Log Id
// @param		[in] mode : DiagEng Mode
// @~
	void RadioCyclicLog::outputHALRADIOstartDiagEngMode( const int logId, const e_MeDiagMode mode ) {
#ifdef LOGDOG_CYCLIC_SUPPORT		
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put(static_cast<unsigned char>(mode))
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)mode;
#endif
	}

// ***************************************************************************

// @~english
// RadioCyclicLog output for 8 parameter<br>
// @brief		RadioCyclicLog output for 8 parameter(0x2021)
// @param		[in] logId : Log Id
// @param		[in] program : ProgramSelector
// @param		[in] tuner : Tuner Type
// @param		[in] mute : AudioMute Type
// @~japanese
// RadioCyclicLog8パラメータ出力<br>
// @brief		RadioCyclicLog8パラメータ出力(0x2021)
// @param		[in] logId : Log Id
// @param		[in] program : ProgramSelector
// @param		[in] tuner : Tuner Type
// @param		[in] mute : AudioMute Type
// @~
	void RadioCyclicLog::outputHALRADIOdiagTune( const int logId
												, const t_MeProgramSelector& program
												, const e_MeScanTuner tuner
												, const e_MeAudioMuteType mute ) {
#ifdef LOGDOG_CYCLIC_SUPPORT													
		t_MeProgramSelector selector = program;
		size_t secondlyIdNum = program.secondaryIds.size();
		if( 0U >= secondlyIdNum ){
			selector.secondaryIds.resize(1U);
			selector.secondaryIds[0].type = 0;
			selector.secondaryIds[0].value = 0;
		}

		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put(static_cast<unsigned int>(selector.band) )
		.put(static_cast<int>(selector.primaryId.type) )
		.put(intCheck(selector.primaryId.value) )
		.put(static_cast<unsigned char>(secondlyIdNum) )
		.put(static_cast<int>(selector.secondaryIds[0].type) )
		.put(intCheck(selector.secondaryIds[0].value) )
		.put(static_cast<unsigned char>(tuner) )
		.put(static_cast<unsigned char>(mute) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)program;
		(void)tuner;
		(void)mute;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for 4 parameter<br>
// @brief		RadioCyclicLog output for 4 parameter(0x2022,2023)
// @param		[in] logId : Log Id
// @param		[in] direction : Seek/Step Direction
// @param		[in] skipSub : Skip Sub Channel
// @param		[in] bandType : Band
// @param		[in] tuner : Tuner Type
// @~japanese
// RadioCyclicLog4パラメータ出力<br>
// @brief		RadioCyclicLog4パラメータ出力(0x2022,2023)
// @param		[in] logId : Log Id
// @param		[in] direction : Seek/Step Direction
// @param		[in] skipSub : Skip Sub Channel
// @param		[in] bandType : Band
// @param		[in] tuner : Tuner Type
// @~
	void RadioCyclicLog::outputHALRADIOdiagStepParam( const int logId
													, const uint8_t direction
													, const uint8_t skipSub
													, const e_MeBand bandType
													, const e_MeScanTuner tuner) {
#ifdef LOGDOG_CYCLIC_SUPPORT		
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put(static_cast<unsigned char>(direction) )
		.put(static_cast<unsigned char>(skipSub) )
		.put(static_cast<unsigned int>(bandType) )
		.put(static_cast<unsigned char>(tuner) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)direction;
		(void)skipSub;
		(void)bandType;
		(void)tuner;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for 2 parameter<br>
// @brief		RadioCyclicLog output for 2 parameter(0x2027,0x2028)
// @param		[in] logId : Log Id
// @param		[in] length : String Length
// @param		[in] data : Read/Write Data
// @~japanese
// RadioCyclicLog2パラメータ出力<br>
// @brief		RadioCyclicLog2パラメータ出力(0x2027,0x2028)
// @param		[in] logId : Log Id
// @param		[in] length : String Length
// @param		[in] data : Read/Write Data
// @~
	void RadioCyclicLog::outputHALRADIOdeviceRdWt( const int logId, const int32_t length, const std::string data ) {
#ifdef LOGDOG_CYCLIC_SUPPORT		
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put(static_cast<int>(length) )
		.put(22, data)
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)length;
		(void)data;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for 2 parameter<br>
// @brief		RadioCyclicLog output for 2 parameter
// @param		[in] logId : Log Id
// @param		[in] result : Write/Read result
// @param		[in] data : Read/Write Data
// @~japanese	
// RadioCyclicLog2パラメータ出力<br>
// @brief		RadioCyclicLog2パラメータ出力
// @param		[in] logId : Log Id
// @param		[in] result : Write/Read result
// @param		[in] data : Read/Write Data
// @~
	void RadioCyclicLog::outputHALRADIOBackupu8param( const int logId, const int32_t e_result, const uint8_t data) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_IMPORTANT).write(
        LogdogCyclicData(logId)
		.put(static_cast<int>(e_result) )
		.put(static_cast<unsigned char>(data) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)e_result;
		(void)data;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for 2 parameter<br>
// @brief		RadioCyclicLog output for 2 parameter
// @param		[in] logId : Log Id
// @param		[in] result : Write/Read result
// @param		[in] data : Read/Write Data
// @~japanese	
// RadioCyclicLog2パラメータ出力<br>
// @brief		RadioCyclicLog2パラメータ出力
// @param		[in] logId : Log Id
// @param		[in] result : Write/Read result
// @param		[in] data : Read/Write Data
	void RadioCyclicLog::outputHALRADIOBackupu32param( const int logId, const int32_t e_result, const uint32_t data) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_IMPORTANT).write(
        LogdogCyclicData(logId)
		.put(static_cast<int>(e_result) )
		.put(static_cast<unsigned int>(data) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)e_result;
		(void)data;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for AM LastCh parameter<br>
// @brief		RadioCyclicLog output for AM LastCh parameter
// @param		[in] logId : Log Id
// @param		[in] aResult : Write/Read result
// @param		[in] band : Band
// @param		[in] primaryType : Type
// @param		[in] primaryFreq : Frequency
// @param		[in] physicalType : Type
// @param		[in] physicalFreq : Frequency
// @~japanese	
// RadioCyclicLogFM LastChパラメータ出力<br>
// @brief		RadioCyclicLogFM LastChパラメータ出力
// @param		[in] logId : Log Id
// @param		[in] aResult : Write/Read result
// @param		[in] band : Band
// @param		[in] primaryType : Type
// @param		[in] primaryFreq : Frequency
// @param		[in] physicalType : Type
// @param		[in] physicalFreq : Frequency
// @~
	void RadioCyclicLog::outputHALRADIOBackupAMLastparam( const int logId
													, const int32_t  aResult
													, const e_MeBand band
													, const int32_t primaryType
													, const int32_t primaryFreq
													, const int32_t physicalType
													, const int32_t physicalFreq) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_IMPORTANT).write(
        LogdogCyclicData(logId)
		.put(static_cast<int>(aResult) )
		.put(static_cast<unsigned int>(band) )
		.put(static_cast<int>(primaryType) )
		.put(static_cast<int>(primaryFreq) )
		.put(static_cast<int>(physicalType) )
		.put(static_cast<int>(physicalFreq) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)aResult;
		(void)band;
		(void)primaryType;
		(void)primaryFreq;
		(void)physicalType;
		(void)physicalFreq;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for FM LastCh parameter<br>
// @brief		RadioCyclicLog output for FM LastCh parameter
// @param		[in] logId : Log Id
// @param		[in] aResult : Write/Read result
// @param		[in] freq : Frequency
// @param		[in] rdsFlag : RDS Flag
// @param		[in] piCode : PICode
// @~japanese	
// RadioCyclicLogFM LastChパラメータ出力<br>
// @brief		RadioCyclicLogFM LastChパラメータ出力
// @param		[in] logId : Log Id
// @param		[in] aResult : Write/Read result
// @param		[in] freq : Frequency
// @param		[in] rdsFlag : RDS Flag
// @param		[in] piCode : PICode
// @~
	void RadioCyclicLog::outputHALRADIOBackupFMLastWriteparam( const int logId
										, const int32_t  aResult
										, const int32_t freq
										, const int8_t rdsFlag
										, const uint32_t piCode){
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_IMPORTANT).write(
        LogdogCyclicData(logId)
		.put(static_cast<int>(aResult) )
		.put(static_cast<int>(freq) )
		.put(static_cast<char>(rdsFlag) )
		.put(static_cast<unsigned int>(piCode) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)aResult;
		(void)freq;
		(void)rdsFlag;
		(void)piCode;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for FM LastCh parameter<br>
// @brief		RadioCyclicLog output for FM LastCh parameter
// @param		[in] logId : Log Id
// @param		[in] aResult : Write/Read result
// @param		[in] band : Band
// @param		[in] primaryType : Type
// @param		[in] primaryFreq : Frequency
// @param		[in] physicalType : Type
// @param		[in] physicalFreq : Frequency
// @param		[in] logicType : Type
// @param		[in] logicFreq : Frequency
// @~japanese	
// RadioCyclicLogFM LastChパラメータ出力<br>
// @brief		RadioCyclicLogFM LastChパラメータ出力
// @param		[in] logId : Log Id
// @param		[in] aResult : Write/Read result
// @param		[in] band : Band
// @param		[in] primaryType : Type
// @param		[in] primaryFreq : Frequency
// @param		[in] physicalType : Type
// @param		[in] physicalFreq : Frequency
// @param		[in] logicType : Type
// @param		[in] logicFreq : Frequency
// @~
	void RadioCyclicLog::outputHALRADIOBackupFMLastReadparam( const int logId
										, const int32_t  aResult
										, const e_MeBand band
										, const int32_t primaryType
										, const int32_t primaryFreq
										, const int32_t physicalType
										, const int32_t physicalFreq
										, const int32_t logicType
										, const int32_t logicFreq) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_IMPORTANT).write(
        LogdogCyclicData(logId)
		.put(static_cast<int>(aResult) )
		.put(static_cast<unsigned int>(band) )
		.put(static_cast<int>(primaryType) )
		.put(static_cast<int>(primaryFreq) )
		.put(static_cast<int>(physicalType) )
		.put(static_cast<int>(physicalFreq) )
		.put(static_cast<int>(logicType) )
		.put(static_cast<int>(logicFreq) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)aResult;
		(void)band;
		(void)primaryType;
		(void)primaryFreq;
		(void)physicalType;
		(void)physicalFreq;
		(void)logicType;
		(void)logicFreq;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for DAB LastCh parameter<br>
// @brief		RadioCyclicLog output for DAB LastCh parameter
// @param		[in] logId : Log Id
// @param		[in] aResult : Write/Read result
// @param		[in] ensambleId : ensambleId
// @param		[in] ecc : ECC
// @param		[in] sid : SID
// @param		[in] secondaryAudioFlag : secondaryAudioFlag
// @param		[in] scIds : SCId's
// @param		[in] primary : primary
// @~japanese	
// RadioCyclicLogDAB LastChパラメータ出力<br>
// @brief		RadioCyclicLogDAB LastChパラメータ出力
// @param		[in] logId : Log Id
// @param		[in] aResult : Write/Read result
// @param		[in] ensambleId : ensambleId
// @param		[in] ecc : ECC
// @param		[in] sid : SID
// @param		[in] secondaryAudioFlag : secondaryAudioFlag
// @param		[in] scIds : SCId's
// @param		[in] primary : primary
// @~
	void RadioCyclicLog::outputHALRADIOBackupDABLastReadWriteparam( const int logId
										, const int32_t  aResult
										, const int32_t freq
										, const uint32_t ensambleId
										, const uint8_t ecc
										, const uint32_t sid
										, const uint8_t secondaryAudioFlag
										, const uint8_t scIds
										, const uint8_t primary){
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_IMPORTANT).write(
        LogdogCyclicData(logId)
		.put(static_cast<int>(aResult) )
		.put(static_cast<int>(freq) )
		.put(static_cast<unsigned int>(ensambleId) )
		.put(static_cast<unsigned char>(ecc) )
		.put(static_cast<unsigned int>(sid) )
		.put(static_cast<unsigned char>(secondaryAudioFlag) )
		.put(static_cast<unsigned char>(scIds) )
		.put(static_cast<unsigned char>(primary) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)aResult;
		(void)freq;
		(void)ensambleId;
		(void)ecc;
		(void)sid;
		(void)secondaryAudioFlag;
		(void)scIds;
		(void)primary;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for Historical parameter<br>
// @brief		RadioCyclicLog output for Historical parameter
// @param		[in] logId : Log Id
// @param		[in] result : Write/Read result
// @param		[in] Band : Band
// @param		[in] uTime : UsageTime
// @~japanese	
// RadioCyclicLogHistoricalパラメータ出力<br>
// @brief		RadioCyclicLogHistoricalパラメータ出力
// @param		[in] logId : Log Id
// @param		[in] result : Write/Read result
// @param		[in] band : Band
// @param		[in] uTime : UsageTime
// @~
	void RadioCyclicLog::outputHALRADIOBackupHistparam(
		const int logId,
		e_MeBand historicalband,
		const int32_t e_result,
		e_MeBand band,
		const int32_t uTime) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_IMPORTANT).write(
        LogdogCyclicData(logId)
		.put(static_cast<unsigned int>(historicalband) )
		.put(static_cast<int>(e_result) )
		.put(static_cast<unsigned int>(band) )
		.put(static_cast<int>(uTime) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)historicalband;
		(void)e_result;
		(void)band;
		(void)uTime;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for RegionConf parameter<br>
// @brief		RadioCyclicLog output for RegionConf parameter
// @param		[in] logId : Log Id
// @param		[in] band : Band
// @param		[in] aResult : Write/Read result
// @param		[in] lower : LowerFrequency
// @param		[in] upper : UpperFrequency
// @param		[in] manual : ManualStep Frequency
// @param		[in] seek : SeekStep Frequency
// @~japanese	
// RadioCyclicLogRegionConfパラメータ出力<br>
// @brief		RadioCyclicLogRegionConfパラメータ出力
// @param		[in] logId : Log Id
// @param		[in] aResult : Write/Read result
// @param		[in] band : Band
// @param		[in] lower : LowerFrequency
// @param		[in] upper : UpperFrequency
// @param		[in] manual : ManualStep Frequency
// @param		[in] seek : SeekStep Frequency
// @~
	void RadioCyclicLog::outputHALRADIOBackupRegionConfparam( const int logId
										, const int32_t  aResult
										, e_MeBand band
										, const int32_t lower
										, const int32_t upper
										, const int32_t manual
										, const int32_t seek) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_IMPORTANT).write(
        LogdogCyclicData(logId)
		.put(static_cast<int>(aResult) )
		.put(static_cast<unsigned int>(band) )
		.put(static_cast<int>(lower) )
		.put(static_cast<int>(upper) )
		.put(static_cast<int>(manual) )
		.put(static_cast<int>(seek) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)aResult;
		(void)band;
		(void)lower;
		(void)upper;
		(void)manual;
		(void)seek;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for RegionConfFM parameter<br>
// @brief		RadioCyclicLog output for RegionConfFM parameter
// @param		[in] logId : Log Id
// @param		[in] aResult : Write/Read result
// @param		[in] band : Band
// @param		[in] lower : LowerFrequency
// @param		[in] upper : UpperFrequency
// @param		[in] manual : ManualStep Frequency
// @param		[in] seek : SeekStep Frequency
// @param		[in] rds : RDS support
// @param		[in] deemphasis : deemphasis
// @~japanese	
// RadioCyclicLogRegionConfFMパラメータ出力<br>
// @brief		RadioCyclicLogRegionConfFMパラメータ出力
// @param		[in] logId : Log Id
// @param		[in] aResult : Write/Read result
// @param		[in] band : Band
// @param		[in] lower : LowerFrequency
// @param		[in] upper : UpperFrequency
// @param		[in] manual : ManualStep Frequency
// @param		[in] seek : SeekStep Frequency
// @param		[in] rds : RDS support
// @param		[in] deemphasis : deemphasis
// @~
	void RadioCyclicLog::outputHALRADIOBackupRegionFMConfparam( const int logId
										, const int32_t  aResult
										, e_MeBand band
										, const int32_t lower
										, const int32_t upper
										, const int32_t manual
										, const int32_t seek
										, const int32_t rds
										, const int32_t deemphasis) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_IMPORTANT).write(
        LogdogCyclicData(logId)
		.put(static_cast<int>(aResult) )
		.put(static_cast<unsigned int>(band) )
		.put(static_cast<int>(lower) )
		.put(static_cast<int>(upper) )
		.put(static_cast<int>(manual) )
		.put(static_cast<int>(seek) )
		.put(static_cast<int>(rds) )
		.put(static_cast<int>(deemphasis) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)aResult;
		(void)band;
		(void)lower;
		(void)upper;
		(void)manual;
		(void)seek;
		(void)rds;
		(void)deemphasis;
#endif
	}


// ***************************************************************************
// @~english
// RadioCyclicLog output for TunerConfig parameter<br>
// @brief		RadioCyclicLog output for TunerConfig parameter
// @param		[in] logId : Log Id
// @param		[in] result : Write/Read result
// @param		[in] conf : Read/Write Data
// @~japanese	
// RadioCyclicLogTunerConfigパラメータ出力<br>
// @brief		RadioCyclicLogTunerConfigパラメータ出力
// @param		[in] logId : Log Id
// @param		[in] result : Write/Read result
// @param		[in] conf : Read/Write Data
// @~
	void RadioCyclicLog::outputHALRADIOBackupTunerConfparam( const int logId, const int32_t e_result, const std::vector<char>& conf) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		int ret = -1;
		if(9U <= conf.size()){
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_IMPORTANT).write(
			LogdogCyclicData(logId)
			.put(static_cast<int>(e_result) )
			.put(static_cast<char>(conf[0]) )
			.put(static_cast<char>(conf[1]) )
			.put(static_cast<char>(conf[2]) )
			.put(static_cast<char>(conf[3]) )
			.put(static_cast<char>(conf[4]) )
			.put(static_cast<char>(conf[5]) )
			.put(static_cast<char>(conf[6]) )
			.put(static_cast<char>(conf[7]) )
			.put(static_cast<char>(conf[8]) )
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
		}
		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)e_result;
		(void)conf;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for 1 parameter<br>
// @brief		RadioCyclicLog output for 1 parameter(0x202B)
// @param		[in] logId : Log Id
// @param		[in] type : PDSetType
// @~japanese	
// RadioCyclicLog1パラメータ出力<br>
// @brief		RadioCyclicLog1パラメータ出力(0x202B)
// @param		[in] logId : Log Id
// @param		[in] type : PDSetType
// @~
	void RadioCyclicLog::outputHALRADIOsetPhaseDiversitySetting( const int logId, const e_MePDSetType type ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		const int ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
        LogdogCyclicData(logId)
		.put(static_cast<char>(type) )
        .make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)type;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for DAB Request<br>
// @brief		RadioCyclicLog output for DAB Request
// @param		[in] vReqData : Request Data
// @~japanese	
// SaturnへのRequestパラメータ出力<br>
// @brief		Requestパラメータ出力
// @param		[in] vReqData : Request Data
// @~
	void RadioCyclicLog::outputHALRADIOSendToDABTunerCmd( const std::vector<uint8_t>& vReqData)
	{
#ifdef LOGDOG_CYCLIC_SUPPORT
		int ret = -1;
		int logId = 0;
		if(5U <= vReqData.size()){
			if(0xB0U == vReqData[4]){
				logId = RadioHALCyclicLog::C_LOGID_DAB_TUNEFREQ_REQUEST;
				if(7U <= vReqData.size()){
					const T_DAB_ENTRY_CONF* entryList = AreaConfig::GetSiliLabsDABEntryConf();
					uint32_t frequency = static_cast<uint32_t>(entryList[vReqData[6]].frequency);

					ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
						LogdogCyclicData(logId)
						.put(static_cast<const unsigned char>(vReqData[1]))
						.put(static_cast<const unsigned int>(frequency))
						.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
				}
			} else if(0xB2U == vReqData[4]){
				ret = 0;
			} else {
				// NOP
			}
		}
	    if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)vReqData;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for DAB Response of Reply<br>
// @brief		RadioCyclicLog output for DAB Reply
// @param		[in] vResReplData : Reply Data
// @~japanese	
// SaturnからのReplyパラメータ出力<br>
// @brief		Replyパラメータ出力
// @param		[in] vResReplData : Reply Data
// @~
	void RadioCyclicLog::outputHALRADIOResReplyFromDABTuner( const std::vector<uint8_t>& vResReplData)
	{
#ifdef LOGDOG_CYCLIC_SUPPORT
		int ret = -1;
		int logId = 0;
		if(6U <= vResReplData.size() ){
			if(0xB0U == vResReplData[4]){
				logId = RadioHALCyclicLog::C_LOGID_DAB_TUNEFREQ_REPLY;
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.put(static_cast<const unsigned char>(vResReplData[1]))
					.put(static_cast<const unsigned char>(vResReplData[2]))
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

			} else if(0xB2U == vResReplData[4]){
				ret = 0;
			} else {
				// NOP
			}
		}
	    if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("RadioCyclicLog::%s LogdogCyclic.write() error. logId(0x%x)", __func__, logId);
	    }
#else
		(void)vResReplData;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for tunerUseState parameter<br>
// @brief		RadioCyclicLog output for tunerUseState parameter
// @param		[in] logId : Log Id
// @param		[in] Info : tunerUseState
// @~japanese
// RadioCyclicLogパラメータtunerUseState出力<br>
// @brief		RadioCyclicLogパラメータtunerUseState出力
// @param		[in] logId : Log Id
// @param		[in] Info : tunerUseState
// @~
	void RadioCyclicLog::outputHALRADIOTunerUseStateParam( const int logId, const std::vector<t_MeTunerUseStatus>& tunerUseState ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		int ret = -1;
		size_t stateSize = tunerUseState.size();

		if( stateSize == 1U ) {
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(logId)
			.put( ucharCheck(stateSize) )
			.put( static_cast<unsigned int>(tunerUseState[0].band) )
			.put( static_cast<unsigned int>(tunerUseState[0].type) )
			.put( static_cast<unsigned int>(tunerUseState[0].tunerUseStatus) )
			.put( static_cast<unsigned int>(0) )
			.put( static_cast<unsigned int>(0) )
			.put( static_cast<unsigned int>(0) )
			.put( static_cast<unsigned int>(0) )
			.put( static_cast<unsigned int>(0) )
			.put( static_cast<unsigned int>(0) )
			.put( static_cast<unsigned int>(0) )
			.put( static_cast<unsigned int>(0) )
			.put( static_cast<unsigned int>(0) )
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
		} else if(stateSize == 2U ) {
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(logId)
			.put( ucharCheck(stateSize) )
			.put( static_cast<unsigned int>(tunerUseState[0].band) )
			.put( static_cast<unsigned int>(tunerUseState[0].type) )
			.put( static_cast<unsigned int>(tunerUseState[0].tunerUseStatus) )
			.put( static_cast<unsigned int>(tunerUseState[1].band) )
			.put( static_cast<unsigned int>(tunerUseState[1].type) )
			.put( static_cast<unsigned int>(tunerUseState[1].tunerUseStatus) )
			.put( static_cast<unsigned int>(0) )
			.put( static_cast<unsigned int>(0) )
			.put( static_cast<unsigned int>(0) )
			.put( static_cast<unsigned int>(0) )
			.put( static_cast<unsigned int>(0) )
			.put( static_cast<unsigned int>(0) )
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
		} else if(stateSize == 3U ) {
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(logId)
			.put( ucharCheck(stateSize) )
			.put( static_cast<unsigned int>(tunerUseState[0].band) )
			.put( static_cast<unsigned int>(tunerUseState[0].type) )
			.put( static_cast<unsigned int>(tunerUseState[0].tunerUseStatus) )
			.put( static_cast<unsigned int>(tunerUseState[1].band) )
			.put( static_cast<unsigned int>(tunerUseState[1].type) )
			.put( static_cast<unsigned int>(tunerUseState[1].tunerUseStatus) )
			.put( static_cast<unsigned int>(tunerUseState[2].band) )
			.put( static_cast<unsigned int>(tunerUseState[2].type) )
			.put( static_cast<unsigned int>(tunerUseState[2].tunerUseStatus) )
			.put( static_cast<unsigned int>(0) )
			.put( static_cast<unsigned int>(0) )
			.put( static_cast<unsigned int>(0) )
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
		} else if(stateSize == 4U ) {
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(logId)
			.put( ucharCheck(stateSize) )
			.put( static_cast<unsigned int>(tunerUseState[0].band) )
			.put( static_cast<unsigned int>(tunerUseState[0].type) )
			.put( static_cast<unsigned int>(tunerUseState[0].tunerUseStatus) )
			.put( static_cast<unsigned int>(tunerUseState[1].band) )
			.put( static_cast<unsigned int>(tunerUseState[1].type) )
			.put( static_cast<unsigned int>(tunerUseState[1].tunerUseStatus) )
			.put( static_cast<unsigned int>(tunerUseState[2].band) )
			.put( static_cast<unsigned int>(tunerUseState[2].type) )
			.put( static_cast<unsigned int>(tunerUseState[2].tunerUseStatus) )
			.put( static_cast<unsigned int>(tunerUseState[3].band) )
			.put( static_cast<unsigned int>(tunerUseState[3].type) )
			.put( static_cast<unsigned int>(tunerUseState[3].tunerUseStatus) )
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
		} else {
			ret = -1;
		}
		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)tunerUseState;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for tunerUseState reply<br>
// @brief		RadioCyclicLog output for tunerUseState reply
// @param		[in] logId : Log Id
// @param		[in] Info : tunerUseState
// @~japanese
// RadioCyclicLog tunerUseStateReply出力<br>
// @brief		RadioCyclicLog tunerUseStateReply出力
// @param		[in] logId : Log Id
// @param		[in] Info : tunerUseState
// @~
	void RadioCyclicLog::outputHALRADIOTunerUseStateReply( const int logId, const t_MeTunerUseStatus& tunerUseState ) {
#ifdef LOGDOG_CYCLIC_SUPPORT
		int ret = -1;

		ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
			LogdogCyclicData(logId)
			.put( static_cast<unsigned int>(tunerUseState.band) )
			.put( static_cast<unsigned int>(tunerUseState.type) )
			.put( static_cast<unsigned int>(tunerUseState.tunerUseStatus) )
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)tunerUseState;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for int32 vector parameter<br>
// @brief		RadioCyclicLog output for int32 vector parameter
// @param		[in] logId : Log Id
// @param		[in] vInt32Param : int32 vector Param
// @~japanese
// RadioCyclicLogパラメータint32 vector出力<br>
// @brief		RadioCyclicLogパラメータint32 vector出力
// @param		[in] logId : Log Id
// @param		[in] vInt32Param : int32 vector Param
// @~
	void RadioCyclicLog::outputHALRADIOVINT32Param( const int logId, const std::vector<int32_t>& vInt32Param )
	{
#ifdef LOGDOG_CYCLIC_SUPPORT
		int ret = -1;
		if (RadioHALCyclicLog::C_LOGID_AUDIOBRIDGE_WRITE == logId) {
			if (10U <= vInt32Param.size()) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_AUDIO).write(
					LogdogCyclicData(logId)
					.put( static_cast<int>(vInt32Param[0]) )
					.put( static_cast<int>(vInt32Param[1]) )
					.put( static_cast<int>(vInt32Param[2]) )
					.put( static_cast<int>(vInt32Param[3]) )
					.put( static_cast<int>(vInt32Param[4]) )
					.put( static_cast<int>(vInt32Param[5]) )
					.put( static_cast<int>(vInt32Param[6]) )
					.put( static_cast<int>(vInt32Param[7]) )
					.put( static_cast<int>(vInt32Param[8]) )
					.put( static_cast<int>(vInt32Param[9]) )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else if (7U <= vInt32Param.size()) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_AUDIO).write(
					LogdogCyclicData(logId)
					.put( static_cast<int>(vInt32Param[0]) )
					.put( static_cast<int>(vInt32Param[1]) )
					.put( static_cast<int>(vInt32Param[2]) )
					.put( static_cast<int>(vInt32Param[3]) )
					.put( static_cast<int>(vInt32Param[4]) )
					.put( static_cast<int>(vInt32Param[5]) )
					.put( static_cast<int>(vInt32Param[6]) )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else if (4U <= vInt32Param.size()) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_AUDIO).write(
					LogdogCyclicData(logId)
					.put( static_cast<int>(vInt32Param[0]) )
					.put( static_cast<int>(vInt32Param[1]) )
					.put( static_cast<int>(vInt32Param[2]) )
					.put( static_cast<int>(vInt32Param[3]) )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else if (1U <= vInt32Param.size()) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_AUDIO).write(
					LogdogCyclicData(logId)
					.put( static_cast<int>(vInt32Param[0]) )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else {
				// NOP
			}
		} else if (RadioHALCyclicLog::C_LOGID_DAB_SDRCORE_INIT == logId) {
			if (7U <= vInt32Param.size()) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.put( static_cast<int>(vInt32Param[0]) )
					.put( static_cast<int>(vInt32Param[1]) )
					.put( static_cast<int>(vInt32Param[2]) )
					.put( static_cast<int>(vInt32Param[3]) )
					.put( static_cast<int>(vInt32Param[4]) )
					.put( static_cast<int>(vInt32Param[5]) )
					.put( static_cast<int>(vInt32Param[6]) )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			}
		} else if (RadioHALCyclicLog::C_LOGID_DAB_SDRCORE_DESTROY == logId) {
			if (1U <= vInt32Param.size()) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.put( static_cast<int>(vInt32Param[0]) )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			}
		} else if (RadioHALCyclicLog::C_LOGID_DAB_SDRCORE_SETPCMMODE == logId) {
			if (2U <= vInt32Param.size()) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.put( static_cast<int>(vInt32Param[0]) )
					.put( static_cast<int>(vInt32Param[1]) )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			}
		} else if (RadioHALCyclicLog::C_LOGID_DAB_SDRCORE_SETBLENDING == logId) {
			if (3U <= vInt32Param.size()) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.put( static_cast<int>(vInt32Param[0]) )
					.put( static_cast<int>(vInt32Param[1]) )
					.put( static_cast<int>(vInt32Param[2]) )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			}
		} else if (RadioHALCyclicLog::C_LOGID_DAB_SDRCORE_STOP == logId) {
			if (2U <= vInt32Param.size()) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.put( static_cast<int>(vInt32Param[0]) )
					.put( static_cast<int>(vInt32Param[1]) )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			}
		} else if (RadioHALCyclicLog::C_LOGID_DAB_SDRCORE_START == logId) {
			if (4U <= vInt32Param.size()) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.put( static_cast<int>(vInt32Param[0]) )
					.put( static_cast<int>(vInt32Param[1]) )
					.put( static_cast<int>(vInt32Param[2]) )
					.put( static_cast<int>(vInt32Param[3]) )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			}
		} else if (RadioHALCyclicLog::C_LOGID_DAB_SDRCORE_SETAUDIO_PROGRAM == logId) {
			if (4U <= vInt32Param.size()) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.put( static_cast<int>(vInt32Param[0]) )
					.put( static_cast<int>(vInt32Param[1]) )
					.put( static_cast<int>(vInt32Param[2]) )
					.put( static_cast<int>(vInt32Param[3]) )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			}
		} else if (RadioHALCyclicLog::C_LOGID_DAB_SDRCORE_SETDATA_PROGRAM == logId) {
			if (4U <= vInt32Param.size()) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.put( static_cast<int>(vInt32Param[0]) )
					.put( static_cast<int>(vInt32Param[1]) )
					.put( static_cast<int>(vInt32Param[2]) )
					.put( static_cast<int>(vInt32Param[3]) )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			}
		} else if (RadioHALCyclicLog::C_LOGID_DAB_SDRCORE_CLEARPCMBUFF == logId) {
			if (2U <= vInt32Param.size()) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.put( static_cast<int>(vInt32Param[0]) )
					.put( static_cast<int>(vInt32Param[1]) )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			}
		} else if (RadioHALCyclicLog::C_LOGID_DAB_SDRCORE_GETENSEMBLE == logId) {
			if (3U <= vInt32Param.size()) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.put( static_cast<int>(vInt32Param[0]) )
					.put( static_cast<int>(vInt32Param[1]) )
					.put( static_cast<int>(vInt32Param[2]) )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			}
		} else if (RadioHALCyclicLog::C_LOGID_DAB_SDRCORE_UNLOCK == logId) {
			if (2U <= vInt32Param.size()) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.put( static_cast<int>(vInt32Param[0]) )
					.put( static_cast<int>(vInt32Param[1]) )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			}
		} else if (RadioHALCyclicLog::C_LOGID_DAB_SDRCORE_RECONFIG == logId) {
			if (2U <= vInt32Param.size()) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.put( static_cast<int>(vInt32Param[0]) )
					.put( static_cast<int>(vInt32Param[1]) )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_DAB).write(
					LogdogCyclicData(logId)
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			}
		} else if (RadioHALCyclicLog::C_LOGID_AUDIOBRIDGE_PROPERTY_ERROR == logId) {
			if (1U <= vInt32Param.size()) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_AUDIO).write(
					LogdogCyclicData(logId)
					.put( static_cast<int>(vInt32Param[0]) )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_AUDIO).write(
					LogdogCyclicData(logId)
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			}
		} else {
			// NOP
		}

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)vInt32Param;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for uint8 vector parameter<br>
// @brief		RadioCyclicLog output for uint8 vector parameter
// @param		[in] logId : Log Id
// @param		[in] vUint8Param : uint8 vector Param
// @~japanese
// RadioCyclicLogパラメータuint8 vector出力<br>
// @brief		RadioCyclicLogパラメータuint8 vector出力
// @param		[in] logId : Log Id
// @param		[in] vUint8Param : uint8 vector Param
// @~
	void RadioCyclicLog::outputHALRADIOVUINT8Param( const int logId, const std::vector<uint8_t>& vUint8Param )
	{
#ifdef LOGDOG_CYCLIC_SUPPORT
		int ret = -1;
		if (RadioHALCyclicLog::C_LOGID_DABTUNER_FATALERROR == logId) {
			if (4U <= vUint8Param.size()) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_IMPORTANT).write(
					LogdogCyclicData(logId)
					.put( static_cast<unsigned char>(vUint8Param[0]) )
					.put( static_cast<unsigned char>(vUint8Param[1]) )
					.put( static_cast<unsigned char>(vUint8Param[2]) )
					.put( static_cast<unsigned char>(vUint8Param[3]) )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_IMPORTANT).write(
					LogdogCyclicData(logId)
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			}
		} else if (RadioHALCyclicLog::C_LOGID_DABTUNER_WARNINGRROR == logId) {
			if (4U <= vUint8Param.size()) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_IMPORTANT).write(
					LogdogCyclicData(logId)
					.put( static_cast<unsigned char>(vUint8Param[0]) )
					.put( static_cast<unsigned char>(vUint8Param[1]) )
					.put( static_cast<unsigned char>(vUint8Param[2]) )
					.put( static_cast<unsigned char>(vUint8Param[3]) )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_IMPORTANT).write(
					LogdogCyclicData(logId)
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			}
		} else {
			// NOP
		}
		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)vUint8Param;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for DABQty Not<br>
// @brief		RadioCyclicLog output for DABQty Not
// @param		[in] logId : Log Id
// @param		[in] bHandle : ReceiverHandle(true=Fore,false=Back)
// @param		[in] tQuality : Non Correct Qty Value
// @param		[in] u8LinkStatus : Linking Status
// @~japanese
// RadioCyclicLog DABQty Not出力<br>
// @brief		RadioCyclicLog DABQty Not出力
// @param		[in] logId : Log Id
// @param		[in] bHandle : ReceiverHandle(true=Fore,false=Back)
// @param		[in] tQuality : Non Correct Qty Value
// @param		[in] u8LinkStatus : Linking Status
// @~
	void RadioCyclicLog::outputHALRADIOQtyNotDAB(
		const int logId
		, const bool bHandle
		, const T_DAB_RECEPTIONQUALITY_DATA& tQuality
		, const uint8_t u8LinkStatus)
	{
#ifdef LOGDOG_CYCLIC_SUPPORT
		int ret = -1;
		// true=Fore,false=Back
		uint8_t receiverHandle = 0U;
		if (false == bHandle) {
			receiverHandle = 1U;
		}

		ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_MON_RADIO_DAB).write(
			LogdogCyclicData(logId)
			.put( static_cast<unsigned char>(receiverHandle))
			.put( static_cast<unsigned int>(tQuality.u32Frequency))
			.put( static_cast<char>(tQuality.i8RSSI))
			.put( static_cast<unsigned char>(tQuality.u8FIC_Ber))
			.put( static_cast<unsigned char>(tQuality.u8MSC_Ber))
			.put( static_cast<unsigned char>(u8LinkStatus))
			.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)bHandle;
		(void)tQuality;
		(void)u8LinkStatus;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for Linking Option Programs<br>
// @brief		RadioCyclicLog output for Linking Option Programs
// @param		[in] logId : Log Id
// @param		[in] nowBand : Now Band
// @param		[in] nowBand : OriginalProgram Band
// @param		[in] programList : ProgramList for Linking
// @~japanese
// RadioCyclicLog Linking候補局出力<br>
// @brief		RadioCyclicLog Linking候補局出力
// @param		[in] logId : Log Id
// @param		[in] nowBand : Now Band
// @param		[in] orgBand : OriginalProgram Band
// @param		[in] programList : ProgramList for Linking
// @~
	void RadioCyclicLog::outputHALRADIOLinkingOptions(
		  const int logId
		, const e_MeBand nowBand
		, const e_MeBand orgBand
		, const std::vector<t_MeProgramInfo>& programList)
	{
#ifdef LOGDOG_CYCLIC_SUPPORT
		int ret = -1;
		const size_t programSize = programList.size();
		int32_t i32ProgramSize = 0;
		if (static_cast<size_t>(INT32_MAX) >= programSize) {
			i32ProgramSize = static_cast<int32_t>(programSize);
		} else {
			i32ProgramSize = -1;
		}

		if (1U <= programSize) {
			std::vector<t_MeProgramIdentifier> freqList(5U);
			std::vector<t_MeProgramIdentifier> logicList(5U);
			const e_MeBand programBand = programList[0].selector.band;
			for (size_t idListNum = 0U; idListNum < 5U; ++idListNum) {
				if (idListNum < programSize) {
					freqList[idListNum].type = programList[idListNum].physicallyTunedTo.type;
					freqList[idListNum].value = programList[idListNum].physicallyTunedTo.value;
					logicList[idListNum].type = programList[idListNum].logicallyTunedTo.type;
					logicList[idListNum].value = programList[idListNum].logicallyTunedTo.value;
				} else {
					freqList[idListNum].type = static_cast<int32_t>(e_MeIdentifierType::E_ME_INVALID);
					freqList[idListNum].value = 0;
					logicList[idListNum].type = static_cast<int32_t>(e_MeIdentifierType::E_ME_INVALID);
					logicList[idListNum].value = 0;
				}
			}
			if (1U == programSize) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
					LogdogCyclicData(logId)
					.put( static_cast<unsigned int>(nowBand) )
					.put( static_cast<unsigned int>(orgBand) )
					.put( static_cast<unsigned int>(programBand) )
					.put( i32ProgramSize )

					.put( intCheck(freqList[0].value) )
					.put( static_cast<unsigned int>(intCheck(logicList[0].value)) )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else if (3U >= programSize) {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
					LogdogCyclicData(logId)
					.put( static_cast<unsigned int>(nowBand) )
					.put( static_cast<unsigned int>(orgBand) )
					.put( static_cast<unsigned int>(programBand) )
					.put( i32ProgramSize )

					.put( intCheck(freqList[0].value) )
					.put( static_cast<unsigned int>(intCheck(logicList[0].value)) )
					.put( intCheck(freqList[1].value) )
					.put( static_cast<unsigned int>(intCheck(logicList[1].value)) )
					.put( intCheck(freqList[2].value) )
					.put( static_cast<unsigned int>(intCheck(logicList[2].value)) )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			} else {
				ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
					LogdogCyclicData(logId)
					.put( static_cast<unsigned int>(nowBand) )
					.put( static_cast<unsigned int>(orgBand) )
					.put( static_cast<unsigned int>(programBand) )
					.put( i32ProgramSize )

					.put( intCheck(freqList[0].value) )
					.put( static_cast<unsigned int>(intCheck(logicList[0].value)) )
					.put( intCheck(freqList[1].value) )
					.put( static_cast<unsigned int>(intCheck(logicList[1].value)) )
					.put( intCheck(freqList[2].value) )
					.put( static_cast<unsigned int>(intCheck(logicList[2].value)) )
					.put( intCheck(freqList[3].value) )
					.put( static_cast<unsigned int>(intCheck(logicList[3].value)) )
					.put( intCheck(freqList[4].value) )
					.put( static_cast<unsigned int>(intCheck(logicList[4].value)) )
					.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
			}
		} else {
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HALRADIO).write(
				LogdogCyclicData(logId)
				.put( static_cast<unsigned int>(nowBand) )
				.put( static_cast<unsigned int>(orgBand) )
				.put( static_cast<unsigned int>(e_MeBand::E_ME_BAND_OFF) )
				.put( i32ProgramSize )
				
				.make(), mitsubishielectric::ahu::logdoglib::LOG_LEVEL_INFO);
		}

		if (ret != 0) {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. logId(0x%x)", logId);
	    }
#else
		(void)logId;
		(void)nowBand;
		(void)orgBand;
		(void)programList;
#endif
	}

// ***************************************************************************
// @~english
// RadioCyclicLog output for SDR<br>
// @brief		RadioCyclicLog output for SDR
// @param		[in] aLogId		: id of cyclicLog
// @param		[in] u16Size	: size of cyclicLog
// @param		[in] level	: level of cyclicLog
// @param		[in] data	: data of cyclicLog
// @~japanese
// RadioCyclicLog SDRのLog出力<br>
// @brief		SDRのCyclicLog出力
// @param		[in] aLogId		: ログID
// @param		[in] u16Size	: ログデータサイズ
// @param		[in] level	: ログレベル
// @param		[in] data	: ログデータ
// @~
	void RadioCyclicLog::outputHALRADIO_SDRCyclic(const SDR_CORE_CYCLICLOGID aLogId, const SDR_UINT16 u16Size, const SDR_INT16 level, SDR_LPVOID data)
	{
#ifdef LOGDOG_CYCLIC_SUPPORT
		int ret = -1;
		if ((0U == u16Size)
		|| (SDR_CORE_CYCLICLOG_REQ_DRIF_SCANDEV == aLogId)
		|| (SDR_CORE_CYCLICLOG_REQ_DRIF_GETDEV == aLogId)
		|| (SDR_CORE_CYCLICLOG_INIT == aLogId)
		|| (SDR_CORE_CYCLICLOG_CREATE == aLogId)
		|| (SDR_CORE_CYCLICLOG_DESTROY == aLogId)
		|| (SDR_CORE_CYCLICLOG_RESET == aLogId)
		|| (SDR_CORE_CYCLICLOG_CYCLICLOG == aLogId)
		// sdr_Core_cb_output_pcm || (0x4100 == aLogId)
		|| (SDR_CORE_CYCLICLOG_GETVERSION == aLogId)
		|| (SDR_CORE_CYCLICLOG_SUCCESS == aLogId)
		|| (SDR_CORE_CYCLICLOG_SENDNG == aLogId)
		|| (SDR_CORE_CYCLICLOG_RCVNG == aLogId)
		|| (SDR_CORE_CYCLICLOG_PRMNG == aLogId)
		|| (SDR_CORE_CYCLICLOG_STSNG == aLogId)
		|| (SDR_CORE_CYCLICLOG_SYSTEMNG == aLogId)
		|| (SDR_CORE_CYCLICLOG_FATALNG == aLogId)
		// DAB/DMB
		|| (SDR_CORE_CYCLICLOG_SETPCMPARA == aLogId)
		|| (SDR_CORE_CYCLICLOG_CBOUTPUTPCM == aLogId)
		|| (SDR_CORE_CYCLICLOG_CBALIGNMENT == aLogId)
		|| (SDR_CORE_CYCLICLOG_CBAUDIOLEVEL == aLogId)
		|| (SDR_CORE_CYCLICLOG_GETDABOPMODE == aLogId)
		|| (SDR_CORE_CYCLICLOG_GETMRCSTSDAB == aLogId)
		// FIC FRAME LOCK
		|| (SDR_CORE_CYCLICLOG_FIC_FRAME_LOCK_IN == aLogId)
		|| (SDR_CORE_CYCLICLOG_FIC_FRAME_LOCK_OUT == aLogId)
		// AM
		|| (SDR_CORE_CYCLICLOG_GETQAMFM == aLogId))
		// callback_func || (0x5300 == aLogId)
		// callback_log || (0x5301 == aLogId)
		// callback_pcmoutput || (0x5302 == aLogId)
		// callback_alignment || (0x5303 == aLogId)
		// callback_audiolevel || (0x5304 == aLogId))
		{
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.make(), static_cast<int>(level));
		// REQUEST_DRIF
		} else if ((SDR_CORE_CYCLICLOG_REQ_DRIF_OPEN == aLogId)
		|| (SDR_CORE_CYCLICLOG_REQ_DRIF_CLOSE == aLogId)
		|| (SDR_CORE_CYCLICLOG_REQ_DRIF_FINALIZE == aLogId)
		|| (SDR_CORE_CYCLICLOG_REQ_DRIF_START == aLogId)
		|| (SDR_CORE_CYCLICLOG_REQ_DRIF_STOP == aLogId)) {

			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.drif_req_dev.dev))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_REQ_DRIF_INITIALIZE == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.drif_req_initialize.dev))
				.put( static_cast<unsigned int>(sdrCyclic->prm.drif_req_initialize.wdlen))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_REQ_DRIF_ALLOC == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.drif_req_alloc.dev))
				.put( static_cast<unsigned int>(sdrCyclic->prm.drif_req_alloc.nr_bufs))
				.put( static_cast<unsigned int>(sdrCyclic->prm.drif_req_alloc.buf_size))
				.put( static_cast<unsigned int>(sdrCyclic->prm.drif_req_alloc.mmap_size))
				.put( static_cast<int>(*sdrCyclic->prm.drif_req_alloc.buffer0))
				.put( static_cast<int>(*sdrCyclic->prm.drif_req_alloc.buffer1))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_REQ_DRIF_DEALLOC == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.drif_req_dealloc.dev))
				.put( static_cast<unsigned int>(sdrCyclic->prm.drif_req_dealloc.mmap_size))
				.put( static_cast<int>(*sdrCyclic->prm.drif_req_dealloc.buffer0))
				.put( static_cast<int>(*sdrCyclic->prm.drif_req_dealloc.buffer1))
				.make(),  static_cast<int>(level));

		} else if ((SDR_CORE_CYCLICLOG_REQ_DRIF_QUEUE == aLogId)
		|| (SDR_CORE_CYCLICLOG_REQ_DRIF_DEQUEUE == aLogId)) {

			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.drif_req_idx.dev))
				.put( static_cast<unsigned int>(sdrCyclic->prm.drif_req_idx.idx))
				.make(),  static_cast<int>(level));

		} else if ((SDR_CORE_CYCLICLOG_REQ_DRIF_CLKON == aLogId)
		|| (SDR_CORE_CYCLICLOG_REQ_DRIF_CLKOFF == aLogId)) {

			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.drif_req_clk.dev0))
				.put( static_cast<int>(sdrCyclic->prm.drif_req_clk.dev1))
				.put( static_cast<int>(sdrCyclic->prm.drif_req_clk.mrc))
				.make(),  static_cast<int>(level));
		// RESPONSE_DRIF
		} else if ((SDR_CORE_CYCLICLOG_RES_DRIF_OPEN == aLogId)
		|| (SDR_CORE_CYCLICLOG_RES_DRIF_CLOSE == aLogId)
		|| (SDR_CORE_CYCLICLOG_RES_DRIF_INITIALIZE == aLogId)
		|| (SDR_CORE_CYCLICLOG_RES_DRIF_FINALIZE == aLogId)
		|| (SDR_CORE_CYCLICLOG_RES_DRIF_DEALLOC == aLogId)
		|| (SDR_CORE_CYCLICLOG_RES_DRIF_START == aLogId)
		|| (SDR_CORE_CYCLICLOG_RES_DRIF_STOP == aLogId)
		|| (SDR_CORE_CYCLICLOG_RES_DRIF_CLKON == aLogId)
		|| (SDR_CORE_CYCLICLOG_RES_DRIF_CLKOFF == aLogId)
		|| (SDR_CORE_CYCLICLOG_RES_DRIF_SCANDEV == aLogId)
		|| (SDR_CORE_CYCLICLOG_RES_DRIF_GETDEV == aLogId)) {

			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.drif_res_ret.ret))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_RES_DRIF_ALLOC == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.drif_res_alloc.ret))
				.put( static_cast<int>(*sdrCyclic->prm.drif_res_alloc.buffer0))
				.put( static_cast<int>(*sdrCyclic->prm.drif_res_alloc.buffer1))
				.make(),  static_cast<int>(level));

		} else if ((SDR_CORE_CYCLICLOG_RES_DRIF_QUEUE == aLogId)
		|| (SDR_CORE_CYCLICLOG_RES_DRIF_DEQUEUE == aLogId)) {

			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.drif_res_idx.ret))
				.put( static_cast<unsigned int>(sdrCyclic->prm.drif_res_idx.idx))
				.make(),  static_cast<int>(level));

		// REQUEST_RADIOHAL
		} else if (SDR_CORE_CYCLICLOG_START == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.startInd.type))
				.put( static_cast<int>(sdrCyclic->prm.startInd.demodNo))
				.put( static_cast<int>(sdrCyclic->prm.startInd.drif))
				.put( static_cast<int>(sdrCyclic->prm.startInd.mrc))
				.put( static_cast<int>(sdrCyclic->prm.startInd.bbfs))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_STOP == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.stopInd.demodNo))
				.put( 0)
				.make(),  static_cast<int>(level));

		// DAB/DMB
		} else if (SDR_CORE_CYCLICLOG_SETSUBCHDAB == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.setsubchInd.demodNo))
				.put( static_cast<uint8_t>(sdrCyclic->prm.setsubchInd.subch[0]))
				.put( static_cast<uint8_t>(sdrCyclic->prm.setsubchInd.subch[1]))
				.put( static_cast<uint8_t>(sdrCyclic->prm.setsubchInd.subch[2]))
				.put( static_cast<uint8_t>(sdrCyclic->prm.setsubchInd.subch[3]))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_SETAUDIOPROGDAB == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.setaudioprogInd.demodNo))
				.put( static_cast<uint32_t>(sdrCyclic->prm.setaudioprogInd.sid))
				.put( static_cast<uint16_t>(sdrCyclic->prm.setaudioprogInd.scids))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_SETDATAPROGDAB == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<uint8_t>(sdrCyclic->prm.setdataprogInd.demodNo))
				.put( static_cast<uint8_t>(sdrCyclic->prm.setdataprogInd.subch[0]))
				.put( static_cast<uint8_t>(sdrCyclic->prm.setdataprogInd.subch[1]))
				.put( static_cast<uint8_t>(sdrCyclic->prm.setdataprogInd.subch[2]))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_SETDABOP == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<uint8_t>(sdrCyclic->prm.setdabopInd.rf0op))
				.put( static_cast<uint8_t>(sdrCyclic->prm.setdabopInd.rf1op))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_SETPCMMODE == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.setpcmmodeInd.pcm_mode))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_SETPCM == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<uint32_t>(sdrCyclic->prm.setpcmInd.set_pcm_size))
				.put( static_cast<int>(sdrCyclic->prm.setpcmInd.set_pcm_type))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_SETPCMBUFCLEAR == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.setpcmbufclearInd.pcm_mode))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_BLENDING == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.blendingInd.pcm1))
				.put( static_cast<int>(sdrCyclic->prm.blendingInd.pcm2))
				.put( static_cast<uint8_t>(sdrCyclic->prm.blendingInd.type))
				.put( static_cast<int>(sdrCyclic->prm.blendingInd.pcm1_level))
				.put( static_cast<int>(sdrCyclic->prm.blendingInd.pcm2_level))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_SETALIGNMENT == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.setalignmentInd.pcm1))
				.put( static_cast<int>(sdrCyclic->prm.setalignmentInd.pcm2))
				.put( static_cast<int>(sdrCyclic->prm.setalignmentInd.symbol))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_LINKCANCEL == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.slcancelInd.cancel))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_SETMRCDAB == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<uint8_t>(sdrCyclic->prm.setmrcdabInd.dab_mrc_enable))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_GETLOCK == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.getlockInd.demodNo))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_GETSUBCH == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.getsubchInd.demodNo))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_GETQDAB == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.getqualitydabInd.demodNo))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_GETPROGDAB == aLogId) {
			//SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_GETENSEMBLE == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.getensembleInd.demodNo))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_GETALIGNMENT == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.getalignmentInd.pcm1))
				.put( static_cast<int>(sdrCyclic->prm.getalignmentInd.pcm2))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_GETAUDIOLEVEL == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.getaudiolvlInd.pcm1))
				.put( static_cast<int>(sdrCyclic->prm.getaudiolvlInd.pcm2))
				.put( static_cast<uint16_t>(sdrCyclic->prm.getaudiolvlInd.cb_interval))
				.put( static_cast<uint8_t>(sdrCyclic->prm.getaudiolvlInd.cb_time))
				.make(),  static_cast<int>(level));

		// AM
		} else if (SDR_CORE_CYCLICLOG_SETBBMODEFMAM == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.setbbmodeInd.demodNo))
				.put( static_cast<int>(sdrCyclic->prm.setbbmodeInd.bbfs))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_SETPNRMODEAM == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<char>(sdrCyclic->prm.setpnrmodeInd.demodNo))
				.put( static_cast<char>(sdrCyclic->prm.setpnrmodeInd.pnr_enable))
				.put( static_cast<char>(sdrCyclic->prm.setpnrmodeInd.pnrBlending_enable))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_SETXEVNRMODEAM == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.setxevnrmodeInd.demodNo))
				.put( static_cast<char>(sdrCyclic->prm.setxevnrmodeInd.xevnr_enable))
				.put( static_cast<int>(sdrCyclic->prm.setxevnrmodeInd.xevnr_mode))
				.put( sdrCyclic->prm.setxevnrmodeInd.tunedfreq)
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_SETHCCMODEAM == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.sethccmodeInd.demodNo))
				.put( static_cast<int>(sdrCyclic->prm.sethccmodeInd.hcc_mode))
				.put( static_cast<char>(sdrCyclic->prm.sethccmodeInd.hcc_by_smeter_enable))
				.put( static_cast<int>(sdrCyclic->prm.sethccmodeInd.hcc_by_smeter_transition))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_SETSMCMODEAM == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.setsmcmodeInd.demodNo))
				.put( static_cast<int>(sdrCyclic->prm.setsmcmodeInd.smc_mode))
				.put( static_cast<char>(sdrCyclic->prm.setsmcmodeInd.smc_by_smeter_enable))
				.put( static_cast<int>(sdrCyclic->prm.setsmcmodeInd.smc_by_smeter_transition))
				.put( static_cast<char>(sdrCyclic->prm.setsmcmodeInd.smc_by_smeter_adaptive_enable))
				.put( static_cast<char>(sdrCyclic->prm.setsmcmodeInd.smc_by_suppressedsmeter_enable))
				.put( static_cast<int>(sdrCyclic->prm.setsmcmodeInd.smc_by_suppressedsmeter_transition))
				.put( static_cast<char>(sdrCyclic->prm.setsmcmodeInd.smc_by_suppressedsmeter_adaptive_enable))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_SETHCCBYSMETERPARAAM == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put( static_cast<int>(sdrCyclic->prm.sethccbysmeterparaInd.demodNo))
				.put(sdrCyclic->prm.sethccbysmeterparaInd.hcc_by_smeter_parameter.level1)
				.put(sdrCyclic->prm.sethccbysmeterparaInd.hcc_by_smeter_parameter.level2)
				.put(sdrCyclic->prm.sethccbysmeterparaInd.hcc_by_smeter_parameter.control_value1)
				.put(sdrCyclic->prm.sethccbysmeterparaInd.hcc_by_smeter_parameter.control_value2)
				.put(sdrCyclic->prm.sethccbysmeterparaInd.hcc_by_smeter_parameter.min_effect_control_value)
				.put(sdrCyclic->prm.sethccbysmeterparaInd.hcc_by_smeter_parameter.max_effect_control_value)
				.put(sdrCyclic->prm.sethccbysmeterparaInd.hcc_by_smeter_parameter.attack_time)
				.put(sdrCyclic->prm.sethccbysmeterparaInd.hcc_by_smeter_parameter.release_time)
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_SETSMCBYSMETERPARAAM == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put(static_cast<int>(sdrCyclic->prm.setsmcbysmeterparaInd.demodNo))
				.put(sdrCyclic->prm.setsmcbysmeterparaInd.smc_by_smeter_parameter.level1)
				.put(sdrCyclic->prm.setsmcbysmeterparaInd.smc_by_smeter_parameter.level2)
				.put(sdrCyclic->prm.setsmcbysmeterparaInd.smc_by_smeter_parameter.control_value1)
				.put(sdrCyclic->prm.setsmcbysmeterparaInd.smc_by_smeter_parameter.control_value2)
				.put(sdrCyclic->prm.setsmcbysmeterparaInd.smc_by_smeter_parameter.min_effect_control_value)
				.put(sdrCyclic->prm.setsmcbysmeterparaInd.smc_by_smeter_parameter.max_effect_control_value)
				.put(sdrCyclic->prm.setsmcbysmeterparaInd.smc_by_smeter_parameter.attack_time)
				.put(sdrCyclic->prm.setsmcbysmeterparaInd.smc_by_smeter_parameter.release_time)
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_SETSMCADAPTIVEBYSMETERPARAAM == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put(static_cast<int>(sdrCyclic->prm.setsmcadaptivebysmeterparaInd.demodNo))
				.put(sdrCyclic->prm.setsmcadaptivebysmeterparaInd.smc_adaptive_by_smeter_parameter.level1)
				.put(sdrCyclic->prm.setsmcadaptivebysmeterparaInd.smc_adaptive_by_smeter_parameter.level2)
				.put(sdrCyclic->prm.setsmcadaptivebysmeterparaInd.smc_adaptive_by_smeter_parameter.level3)
				.put(sdrCyclic->prm.setsmcadaptivebysmeterparaInd.smc_adaptive_by_smeter_parameter.level4)
				.put(sdrCyclic->prm.setsmcadaptivebysmeterparaInd.smc_adaptive_by_smeter_parameter.level5)
				.put(sdrCyclic->prm.setsmcadaptivebysmeterparaInd.smc_adaptive_by_smeter_parameter.level6)
				.put(sdrCyclic->prm.setsmcadaptivebysmeterparaInd.smc_adaptive_by_smeter_parameter.level7)
				.put(sdrCyclic->prm.setsmcadaptivebysmeterparaInd.smc_adaptive_by_smeter_parameter.control_value1)
				.put(sdrCyclic->prm.setsmcadaptivebysmeterparaInd.smc_adaptive_by_smeter_parameter.control_value2)
				.put(sdrCyclic->prm.setsmcadaptivebysmeterparaInd.smc_adaptive_by_smeter_parameter.control_value3)
				.put(sdrCyclic->prm.setsmcadaptivebysmeterparaInd.smc_adaptive_by_smeter_parameter.control_value4)
				.put(sdrCyclic->prm.setsmcadaptivebysmeterparaInd.smc_adaptive_by_smeter_parameter.control_value5)
				.put(sdrCyclic->prm.setsmcadaptivebysmeterparaInd.smc_adaptive_by_smeter_parameter.control_value6)
				.put(sdrCyclic->prm.setsmcadaptivebysmeterparaInd.smc_adaptive_by_smeter_parameter.control_value7)
				.put(sdrCyclic->prm.setsmcadaptivebysmeterparaInd.smc_adaptive_by_smeter_parameter.min_effect_control_value)
				.put(sdrCyclic->prm.setsmcadaptivebysmeterparaInd.smc_adaptive_by_smeter_parameter.max_effect_control_value)
				.put(sdrCyclic->prm.setsmcadaptivebysmeterparaInd.smc_adaptive_by_smeter_parameter.attack_time)
				.put(sdrCyclic->prm.setsmcadaptivebysmeterparaInd.smc_adaptive_by_smeter_parameter.release_time)
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_SETSMCBYSUPPRESSEDSMETERPARAAM == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put(static_cast<int>(sdrCyclic->prm.setsmcbysuppressedsmeterparaInd.demodNo))
				.put(sdrCyclic->prm.setsmcbysuppressedsmeterparaInd.smc_by_suppressedsmeter_parameter.level1)
				.put(sdrCyclic->prm.setsmcbysuppressedsmeterparaInd.smc_by_suppressedsmeter_parameter.level2)
				.put(sdrCyclic->prm.setsmcbysuppressedsmeterparaInd.smc_by_suppressedsmeter_parameter.control_value1)
				.put(sdrCyclic->prm.setsmcbysuppressedsmeterparaInd.smc_by_suppressedsmeter_parameter.control_value2)
				.put(sdrCyclic->prm.setsmcbysuppressedsmeterparaInd.smc_by_suppressedsmeter_parameter.min_effect_control_value)
				.put(sdrCyclic->prm.setsmcbysuppressedsmeterparaInd.smc_by_suppressedsmeter_parameter.max_effect_control_value)
				.put(sdrCyclic->prm.setsmcbysuppressedsmeterparaInd.smc_by_suppressedsmeter_parameter.attack_time)
				.put(sdrCyclic->prm.setsmcbysuppressedsmeterparaInd.smc_by_suppressedsmeter_parameter.release_time)
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_SETSMCAPTIVEBYSUPPRESSEDSMETERPARAAM == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put(static_cast<int>(sdrCyclic->prm.setsmcadaptivebysuppressedsmeterparaInd.demodNo))
				.put(sdrCyclic->prm.setsmcadaptivebysuppressedsmeterparaInd.smc_adaptive_by_suppressedsmeter_parameter.level1)
				.put(sdrCyclic->prm.setsmcadaptivebysuppressedsmeterparaInd.smc_adaptive_by_suppressedsmeter_parameter.level2)
				.put(sdrCyclic->prm.setsmcadaptivebysuppressedsmeterparaInd.smc_adaptive_by_suppressedsmeter_parameter.level3)
				.put(sdrCyclic->prm.setsmcadaptivebysuppressedsmeterparaInd.smc_adaptive_by_suppressedsmeter_parameter.level4)
				.put(sdrCyclic->prm.setsmcadaptivebysuppressedsmeterparaInd.smc_adaptive_by_suppressedsmeter_parameter.level5)
				.put(sdrCyclic->prm.setsmcadaptivebysuppressedsmeterparaInd.smc_adaptive_by_suppressedsmeter_parameter.level6)
				.put(sdrCyclic->prm.setsmcadaptivebysuppressedsmeterparaInd.smc_adaptive_by_suppressedsmeter_parameter.level7)
				.put(sdrCyclic->prm.setsmcadaptivebysuppressedsmeterparaInd.smc_adaptive_by_suppressedsmeter_parameter.control_value1)
				.put(sdrCyclic->prm.setsmcadaptivebysuppressedsmeterparaInd.smc_adaptive_by_suppressedsmeter_parameter.control_value2)
				.put(sdrCyclic->prm.setsmcadaptivebysuppressedsmeterparaInd.smc_adaptive_by_suppressedsmeter_parameter.control_value3)
				.put(sdrCyclic->prm.setsmcadaptivebysuppressedsmeterparaInd.smc_adaptive_by_suppressedsmeter_parameter.control_value4)
				.put(sdrCyclic->prm.setsmcadaptivebysuppressedsmeterparaInd.smc_adaptive_by_suppressedsmeter_parameter.control_value5)
				.put(sdrCyclic->prm.setsmcadaptivebysuppressedsmeterparaInd.smc_adaptive_by_suppressedsmeter_parameter.control_value6)
				.put(sdrCyclic->prm.setsmcadaptivebysuppressedsmeterparaInd.smc_adaptive_by_suppressedsmeter_parameter.control_value7)
				.put(sdrCyclic->prm.setsmcadaptivebysuppressedsmeterparaInd.smc_adaptive_by_suppressedsmeter_parameter.min_effect_control_value)
				.put(sdrCyclic->prm.setsmcadaptivebysuppressedsmeterparaInd.smc_adaptive_by_suppressedsmeter_parameter.max_effect_control_value)
				.put(sdrCyclic->prm.setsmcadaptivebysuppressedsmeterparaInd.smc_adaptive_by_suppressedsmeter_parameter.attack_time)
				.put(sdrCyclic->prm.setsmcadaptivebysuppressedsmeterparaInd.smc_adaptive_by_suppressedsmeter_parameter.release_time)
				.make(),  static_cast<int>(level));

		// REQUEST_RADIOHAL
		// DAB
		} else if (SDR_CORE_CYCLICLOG_START_DABREPLY == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put(static_cast<int>(sdrCyclic->prm.startdabreplyInd.demodNo))
				.put(static_cast<int>(sdrCyclic->prm.startdabreplyInd.avail))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_GETLOCK_REPLY == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put(static_cast<int>(sdrCyclic->prm.getlockmsgreplyInd.demodNo))
				.put(static_cast<int>(sdrCyclic->prm.getlockmsgreplyInd.lock))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_GETSUBCH_REPLY == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put(static_cast<int>(sdrCyclic->prm.getsubchreplyInd.demodNo))
				.put(static_cast<uint8_t>(sdrCyclic->prm.getsubchreplyInd.subch[0]))
				.put(static_cast<uint8_t>(sdrCyclic->prm.getsubchreplyInd.subch[1]))
				.put(static_cast<uint8_t>(sdrCyclic->prm.getsubchreplyInd.subch[2]))
				.put(static_cast<uint8_t>(sdrCyclic->prm.getsubchreplyInd.subch[3]))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_GETPROG_DAB_REPLY == aLogId) {
			//SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_GETQDAB_REPLY == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put(static_cast<int>(sdrCyclic->prm.getqualitydabreplyInd.demodNo))
				.put(static_cast<int>(sdrCyclic->prm.getqualitydabreplyInd.dab_fic_decode_flock))
				.put(static_cast<int>(sdrCyclic->prm.getqualitydabreplyInd.sdr_fic_crc_error_count))
				.put(sdrCyclic->prm.getqualitydabreplyInd.sdr_fic_ber)
				.put(sdrCyclic->prm.getqualitydabreplyInd.sdr_msc_ber)
				.put(static_cast<int16_t>(sdrCyclic->prm.getqualitydabreplyInd.sdr_msc_dabplus_error))
				.put(static_cast<int16_t>(sdrCyclic->prm.getqualitydabreplyInd.sdr_dab_cn))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_GETENSEMBLE_REPLY == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put(static_cast<int>(sdrCyclic->prm.getensemblereplyInd.demodNo))
				.put(static_cast<int>(sdrCyclic->prm.getensemblereplyInd.ensemble_id))
				.make(),  static_cast<int>(level));

		// RADIOHAL_COMMUNICATION
		} else if (SDR_CORE_CYCLICLOG_RECEPTION_QUALITY_AM == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put(static_cast<int>(sdrCyclic->prm.receptionQualityAmInd.demodNo))
				.put(sdrCyclic->prm.receptionQualityAmInd.reception_quality.smeter)
				.put(sdrCyclic->prm.receptionQualityAmInd.reception_quality.suppressedsmeter)
				.put(sdrCyclic->prm.receptionQualityAmInd.reception_quality.snr)
				.put(sdrCyclic->prm.receptionQualityAmInd.reception_quality.adjacentDur)
				.put(sdrCyclic->prm.receptionQualityAmInd.reception_quality.phaseError)
				.put(static_cast<int>(sdrCyclic->prm.receptionQualityAmInd.reception_quality.pllStatus))
				.put(static_cast<int>(sdrCyclic->prm.receptionQualityAmInd.reception_quality.modulation))
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_CONTROL_VALUE_AM == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put(static_cast<int>(sdrCyclic->prm.controlValueAmInd.demodNo))
				.put(sdrCyclic->prm.controlValueAmInd.control_value.fagcGain)
				.put(sdrCyclic->prm.controlValueAmInd.control_value.highcutFinal)
				.put(sdrCyclic->prm.controlValueAmInd.control_value.highcutBySmeter)
				.put(sdrCyclic->prm.controlValueAmInd.control_value.softmuteFinal)
				.put(sdrCyclic->prm.controlValueAmInd.control_value.softmuteBySmeter)
				.put(sdrCyclic->prm.controlValueAmInd.control_value.softmuteBySuppressedsmeter)
				.put(sdrCyclic->prm.controlValueAmInd.control_value.softmuteByModulation)
				.put(sdrCyclic->prm.controlValueAmInd.control_value.feRfagcGain)
				.put(sdrCyclic->prm.controlValueAmInd.control_value.feIfagcGain)
				.put(sdrCyclic->prm.controlValueAmInd.control_value.feAllagcGain)
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_DRIF_DEQUEUE_ERROR == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put(static_cast<int>(sdrCyclic->prm.drif_dequeue_error.drif))
				.put(sdrCyclic->prm.drif_dequeue_error.error_number)
				.put(sdrCyclic->prm.drif_dequeue_error.error_count)
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_INPUT_TIMEOUT_ERROR == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put(sdrCyclic->prm.input_timeout_error.inputNoInt32)
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_DAB_BER_VALUE == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put(static_cast<int>(sdrCyclic->prm.dab_hdl.demodNo))
				.put(sdrCyclic->prm.dab_hdl.standard_state_new)
				.put(sdrCyclic->prm.dab_hdl.ber_fic_value)
				.put(sdrCyclic->prm.dab_hdl.ber_fic_bitnum)
				.put(sdrCyclic->prm.dab_hdl.ber_msc_value)
				.put(sdrCyclic->prm.dab_hdl.ber_msc_bitnum)
				.put(sdrCyclic->prm.dab_hdl.rserr_outpacnum)
				.put(sdrCyclic->prm.dab_hdl.rserr_outbitnum)
				.put(sdrCyclic->prm.dab_hdl.rserr_outbytenum)
				.make(),  static_cast<int>(level));

		} else if (SDR_CORE_CYCLICLOG_SDRCORE_VERSION == aLogId) {
			SDR_CORE_CYCLELOG* sdrCyclic = reinterpret_cast<SDR_CORE_CYCLELOG*>(data);
			ret = LogdogCyclic::getInstance(RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_SDR).write(
				LogdogCyclicData(static_cast<int>(aLogId))
				.put(sdrCyclic->prm.sdrcore_versionInd.SDR_AMVER)
				.put(sdrCyclic->prm.sdrcore_versionInd.SDR_FMVER)
				.put(sdrCyclic->prm.sdrcore_versionInd.SDR_DABVER)
				.put(sdrCyclic->prm.sdrcore_versionInd.SDR_CMNVER)
				.make(),  static_cast<int>(level));

		} else {
			// NOP
		}

		if (ret != 0)
	    {
	        RadioHALLog::DLOG_RADIO_SERIAL_WARN("LogdogCyclic.write() error. SDR logId(0x%x)", aLogId);
	    }
#else
		(void)aLogId;
		(void)u16Size;
		(void)level;
		(void)data;
#endif
	}

// ***************************************************************************
// @~english
// Left shift operation<br>
// @brief		Left shift operation on each of the 4 inputs, and return logical sum value.
// @param		[in] data1 : 24 bit left shift
// @param		[in] data1 : 16 bit left shift
// @param		[in] data1 :  8 bit left shift
// @param		[in] data1 : no shift
// @~japanese	
// 左シフト演算<br>
// @brief		4つの入力に対しそれぞれ左シフト演算を行い, ORをとった値を返す.
// @param		[in] data1 : 24 bit left shift
// @param		[in] data1 : 16 bit left shift
// @param		[in] data1 :  8 bit left shift
// @param		[in] data1 : no shift
// @~
	unsigned int RadioCyclicLog::ShiftCal(uint8_t data1, uint8_t data2, uint8_t data3, uint8_t data4) {
		uint32_t ret = 0U;
		ret = static_cast<uint32_t>(data1) << 24U;
		ret |= static_cast<uint32_t>(data2) << 16U;
		ret |= static_cast<uint32_t>(data3) << 8U;
		ret |= static_cast<uint32_t>(data4);
		return static_cast<unsigned int>(ret);
}

// ***************************************************************************
// @~english
// <br>
// @brief		
// @param		[in] value : int64_t
// @~japanese	
// <br>
// @brief		
// @param		[in] value : int64_t
// @~
	int RadioCyclicLog::intCheck(int64_t value) {
		int retValue = 0;
		if((INT32_MIN <= value) && (value <= INT32_MAX)){
			retValue = static_cast<int>(value);
		}
		return retValue;
}

// ***************************************************************************
// @~english
// <br>
// @brief
// @param		[in] value : int32_t
// @~japanese
// <br>
// @brief
// @param		[in] value : int32_t
// @~
		char RadioCyclicLog::int32toCharCheck(int32_t value) {
			char retValue = '0';
			if((CHAR_MIN <= value) && (value <= CHAR_MAX)){
				retValue = static_cast<char>(value);
			}
			return retValue;
	}

// ***************************************************************************
// @~english
// <br>
// @brief		
// @param		[in] value : size_t
// @~japanese	
// <br>
// @brief		
// @param		[in] value : size_t
// @~
	char RadioCyclicLog::charCheck(size_t value) {
		char retValue = '0';
		if(value <= SCHAR_MAX){
			retValue = static_cast<char>(value);
		}
		return retValue;
}

// ***************************************************************************
// @~english
// <br>
// @brief
// @param		[in] value : size_t
// @~japanese
// <br>
// @brief
// @param		[in] value : size_t
// @~
	unsigned char RadioCyclicLog::ucharCheck(size_t value) {
		unsigned char retValue = 0U;
		if(value <= UCHAR_MAX){
			retValue = static_cast<unsigned char>(value);
		}
		return retValue;
	}

}  // namespace implementation
}  // namespace V1_0
}  // namespace melco
}  // namespace broadcastradio
}  // namespace hardware
}  // namespace android
