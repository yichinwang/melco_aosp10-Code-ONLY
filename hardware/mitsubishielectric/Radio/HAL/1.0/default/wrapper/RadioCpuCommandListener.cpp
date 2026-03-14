///
/// @file		RadioCpuCommandListener.cpp
/// @brief		RadioCpuCommandListener class source file
/// @author		S.Kamei
/// @date		2018/07/13
/// @version	(version, date, revision author, revision content)
/// @version	0.00,	2018/07/13,	S.Kamei,	Initial version
/// @version	0.01,	2018/08/31,	K.Kajisa,	Support addition to market config
/// @version	0.02,	2019/03/14,	K.Kajisa,	CERT INT30-C
/// @internal
/// COPYRIGHT (C) 2018(2019) MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
///

// ***************************************************************************
// Include definition
// ***************************************************************************
#include "RadioHALLog.h"
#include "RadioCpuCommandListener.h"
#include "TuneCmdRadioDeviceStartStopReply.h"
#include "TuneCmdTunerResTuneReply.h"
#include "TuneCmdReceptionqualityNotification.h"
#include "TuneCmdRDSNotification.h"
#include "TuneCmdAntennaInfoReply.h"
#include "TuneCmdDeviceReadReply.h"
#include "TuneCmdDeviceWriteReply.h"
#include "TuneCmdEngModeReadReply.h"
#include "TuneCmdEngModeWriteReply.h"
#include "TuneCmdSetPhaseDiversityReply.h"
#include "TuneCmdEarlyRadioSourceReply.h"
#include "TuneCmdEarlyRadioCancelReply.h"
#include "RadioCpuCommand.h"
#include "RadioHALCyclicLog.h"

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

#ifdef UNITTEST_BROADCASTRADIO_MELCO
RadioCpuCommandListener::RadioCpuCommandListener(
	MockTunerCtrlRcv* tunerRcv)
	: mTunerCtrlRcv(tunerRcv)
	, m_rtMaketConf(AreaConfig::GetMarketConf())
{
}
#else
// ***************************************************************************
// @~english
// Initialize member variable<br>
// @brief		Constructor
// @param		[in] tunerRcv : TunerCtrlRcv Object
// @~japanese
// メンバ変数の初期化を行う<br>
// @brief		コンストラクタ
// @param		[in] tunerRcv : TunerCtrlRcvオブジェクト
// @~
	RadioCpuCommandListener::RadioCpuCommandListener(
		TunerCtrlRcv* tunerRcv)
		: mTunerCtrlRcv(tunerRcv)
		, m_rtMaketConf(AreaConfig::GetMarketConf())
	{
	}

#endif // UNITTEST_BROADCASTRADIO_MELCO

// ***************************************************************************
// @~english
// Destruction processing<br>
// @brief		Destructor
// @~japanese
// 破棄処理を行う<br>
// @brief		デストラクタ
// @~
	RadioCpuCommandListener::~RadioCpuCommandListener()
	{
		if(mTunerCtrlRcv==nullptr){
		}
	}

#ifdef COMLIBCPU_SUPPORT
// ***************************************************************************
// @~english
// Receive CpuCommand Process<br>
// @brief		Receive CpuCommand
// @param		[in] command	: Command
// @param		[in] data		: Data
// @return		void
// @~japanese
// CpuCommand受信処理<br>
// @brief		CpuCommand受信
// @param		[in] command	: Command
// @param		[in] data		: Data
// @return		void
// @~
	void RadioCpuCommandListener::onReceiveCommand(const CpuCommand &command, const std::vector<uint8_t> &avData)
	{
		//CERT EXP50-CPP 2019/3/19 Kameo
		const size_t size = avData.size();
		uint8_t data[size];
		for(size_t i = 0U;i < size;i++) {
			data[i] = avData[i];
		}

#ifdef UNITTEST_BROADCASTRADIO_MELCO
		MockForeControl& foreControl = mTunerCtrlRcv->getForeControlIns();
#else
		ForeControl& foreControl = mTunerCtrlRcv->getForeControlIns();
#endif // UNITTEST_BROADCASTRADIO_MELCO
		switch(command.second){
			case RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_DEVSTARTSTOP_REP:
			{
				RadioHALCyclicLog::outputHALRADIOReciveCommand(command.second, avData);
				if( size >= 14U) {
					RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandListener::%s start command.secount(0x%x) data[0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x]\n", 
																							__func__, command.second, data[0], data[1], data[2], data[3], data[4], data[5], data[6], data[7], data[8], data[9], data[10], data[11], data[12], data[13]);

				} else if( size >= 13U) {
					RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandListener::%s start command.secount(0x%x) data[0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x]\n", 
																							__func__, command.second, data[0], data[1], data[2], data[3], data[4], data[5], data[6], data[7], data[8], data[9], data[10], data[11], data[12]);
				} else if( size >= 11U) {
					RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandListener::%s start command.secount(0x%x) data[0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x]\n", 
																							__func__, command.second, data[0], data[1], data[2], data[3], data[4], data[5], data[6], data[7], data[8], data[9], data[10]);
				} else if( size >=1U ) {
					RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandListener::%s start command.secount(0x%x) data[0x%02x]\n", __func__, command.second, data[0]);
				} else {
					// NOP
				}
				TuneCmdRadioDeviceStartStopReply* resRadioStartStop = new TuneCmdRadioDeviceStartStopReply(avData);
				mTunerCtrlRcv->addRequest(resRadioStartStop);
				break;
			}
			case  RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_TUNE_REP:
			{
				RadioHALCyclicLog::outputHALRADIOReciveCommand(command.second, avData);
				if((e_MeTunerState::E_ME_TUNER_STATE_SEEK != checkTunerStatus()) && (e_MeTunerState::E_ME_TUNER_STATE_SCAN != checkTunerStatus() )){
					if( 15U <= size ) {
						if ((1U != data[8]) && (2U != data[8])) {
							RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandListener::%s start command.secount(0x%x) data[0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x]\n"
								, __func__, command.second, data[0], data[1], data[2], data[3], data[4], data[5], data[6], data[7], data[8], data[9], data[10], data[11], data[12], data[13], data[14]);
						}
					} else if (3U <= size ){
						RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandListener::%s start command.secount(0x%x) data[0x%02x][0x%02x][0x%02x]\n", __func__, command.second, data[0], data[1], data[2]);
					} else {
						// NOP
					}
				}
				TuneCmdTunerResTuneReply* resTune = new TuneCmdTunerResTuneReply(avData);
				mTunerCtrlRcv->addRequest(resTune);
				break;
			}
			case  RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_RECPTQUALITY_NOTIFY:
			{
				bool validFlag = true;

				// Diag/Eng Sub Scanの場合は1回目の受信品質通知は破棄する
				RadioDataManager* pRadioData = foreControl.getRadioDataManagerptr();
				if ( (data[5] == static_cast<uint8_t>(RadioCpuCommand::C_CPUCOM_TUNERKIND_SUB)) && 
				     (e_MeTunerState::E_ME_TUNER_STATE_SCAN == pRadioData->getTunerState()) && 
					 (e_MeResult::E_ME_OK == foreControl.isDiagEngMode() )){
					BackControl& backControl = foreControl.getBackCtrlIns();

					if( 0U < backControl.getBackEngScanReceptionCnt()) {
						validFlag = true;
					} else {
						validFlag = false;
					}
					backControl.addBackEngScanReceptionCnt();
				}

				if(true == validFlag ) {
					// LogReduction
					m_ReceptionLogger.push_back(avData);
					OSCT_TIMESPEC tp;
					ErrCode err = sdr_oscGetRawClockTime(&tp);
					if(OSC_OK == err){
						// CERT INT30-C 2019/3/15 Mgi5 Kajisa
						if (0 > tp.tv_sec) {
							tp.tv_sec = 0;
						}
						const time_t ttMax = std::numeric_limits<time_t>::max();
						if ((ttMax / 1000) <= tp.tv_sec) {
							tp.tv_sec -= (ttMax / 1000);
						}
						tp.tv_sec *= 1000;

						unsigned long ulSec = static_cast<unsigned long>(tp.tv_sec);

						if (0 > tp.tv_nsec) {
							tp.tv_nsec = 0;
						}
						tp.tv_nsec /= 1000000;

						unsigned long ulNsec = static_cast<unsigned long>(tp.tv_nsec);

						if ((UINT_MAX - ulSec) <= ulNsec) {
							ulNsec -= (UINT_MAX - ulSec);
						}
						ulSec += ulNsec;
						if (UINT_MAX < ulSec) {
							ulSec -= UINT_MAX;
						}
						uint32_t receptionTick = static_cast<uint32_t>(ulSec);
						m_ReceptionClock.push_back(receptionTick);
					}else{
						m_ReceptionLogger.pop_back();
					}
					if((5U <= m_ReceptionLogger.size()) && (5U <= m_ReceptionClock.size() )){
						RadioHALCyclicLog::outputHALRADIOReceptionQuality(command.second, m_ReceptionClock, m_ReceptionLogger);
						m_ReceptionLogger.clear();
						m_ReceptionClock.clear();
					}
					if(4U <= foreControl.getReceptionCnt()){
						if( size >=17U ) {
							RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandListener::%s start command.secount(0x%x) data[0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x]\n", 
							__func__, command.second, data[0], data[1], data[2], data[3], data[4], data[5], data[6], data[7], data[8], data[9], data[10], data[11], data[12], data[13], data[14], data[15], data[16]);
						}
						foreControl.initReceptionCnt();
					}else{
						foreControl.addReceptionCnt();
					}
					TuneCmdReceptionqualityNotification* resReceQuality = new TuneCmdReceptionqualityNotification(avData);
					mTunerCtrlRcv->addRequest(resReceQuality);
				}
				break;
			}
			case  RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_RDS_NOTIFY:
			{
#ifndef RDS_NOSUPPORT
				if (true == m_rtMaketConf.bRDSFlag) {
					// LogReduction
					m_RdsLogger.push_back(avData);
					OSCT_TIMESPEC tp;
					ErrCode err = sdr_oscGetRawClockTime(&tp);
					if(OSC_OK == err){
						// CERT INT30-C 2019/3/19 Mgi5 Kajisa
						if (0 > tp.tv_sec) {
							tp.tv_sec = 0;
						}
						const time_t ttMax = std::numeric_limits<time_t>::max();
						if ((ttMax / 1000) <= tp.tv_sec) {
							tp.tv_sec -= (ttMax / 1000);
						}
						tp.tv_sec *= 1000;

						unsigned long ulSec = static_cast<unsigned long>(tp.tv_sec);

						if (0 > tp.tv_nsec) {
							tp.tv_nsec = 0;
						}
						tp.tv_nsec /= 1000000;

						unsigned long ulNsec = static_cast<unsigned long>(tp.tv_nsec);

						if ((UINT_MAX - ulSec) <= ulNsec) {
							ulNsec -= (UINT_MAX - ulSec);
						}
						ulSec += ulNsec;
						if (UINT_MAX < ulSec) {
							ulSec -= UINT_MAX;
						}
						uint32_t rdsTick = static_cast<uint32_t>(ulSec);

						m_RdsClock.push_back(rdsTick);
					}else{
						m_RdsLogger.pop_back();
					}
					if((10U <= m_RdsLogger.size()) && (10U <= m_RdsClock.size()) ){
						// Scan中なら通常Logファイル
						if(e_MeTunerState::E_ME_TUNER_STATE_SCAN == foreControl.getRadioDataManagerptr()->getTunerState()){
							RadioHALCyclicLog::outputHALRADIORDSNotification(command.second, m_RdsClock, m_RdsLogger, RadioHALCyclicLog::C_LOGFUNCID_HALRADIO);
						}
						// Scan中でないならRDS用Logファイル
						else {
							RadioHALCyclicLog::outputHALRADIORDSNotification(command.second, m_RdsClock, m_RdsLogger, RadioHALCyclicLog::C_LOGFUNCID_HAL_RADIO_RDS);
						}
						m_RdsLogger.clear();
						m_RdsClock.clear();
					}
					TuneCmdRDSNotification* resRDS = new TuneCmdRDSNotification(avData);
					mTunerCtrlRcv->addRequest(resRDS);
				}
#endif // RDS_NOSUPPORT
				break;
			}
			case  RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_DEVICEFAILURE_NOTIFY:
			{
				RadioHALCyclicLog::outputHALRADIOReciveCommand(command.second, avData);
				if( size >=1U ) {
					RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandListener::%s start command.secount(0x%x) data[0x%02x]\n", __func__, command.second, data[0]);
				}
				break;
			}
			case RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_DEVWRITE_REP:
			{
				RadioHALCyclicLog::outputHALRADIOReciveCommand(command.second, avData);
				if( size >=1U ) {
					RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandListener::%s start command.secount(0x%x) data[0x%02x]\n", __func__, command.second, data[0]);
				}
				TuneCmdDeviceWriteReply* resDeviceWriteReply = new TuneCmdDeviceWriteReply(avData);
				mTunerCtrlRcv->addRequest(resDeviceWriteReply);
				break;
			}
			case RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_DEVREAD_REP:
			{
				RadioHALCyclicLog::outputHALRADIOReciveCommand(command.second, avData);
				if( size >=2U ) {
					RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandListener::%s start command.secount(0x%x) data[0x%02x][0x%02x]\n", __func__, command.second, data[0], data[1]);
				}
				TuneCmdDeviceReadReply* resDeviceReadReply = new TuneCmdDeviceReadReply(avData);
				mTunerCtrlRcv->addRequest(resDeviceReadReply);
				break;
			}
			case RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_TUNER_ANTINFO_REP:
			{
				RadioHALCyclicLog::outputHALRADIOReciveCommand(command.second, avData);
				if( size >=16U ) {
					RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandListener::%s start command.secount(0x%x) data[0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x]\n", 
					__func__, command.second, data[0], data[1], data[2], data[3], data[4], data[5], data[6], data[7], data[8], data[9], data[10], data[11], data[12], data[13], data[14], data[15]);
				}
				TuneCmdAntennaInfoReply* resAntennaInfoReply = new TuneCmdAntennaInfoReply(avData);
				mTunerCtrlRcv->addRequest(resAntennaInfoReply);
				break;
			}
			case RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_TUNER_ENGMODE_WRITE_REP:
			{
				RadioHALCyclicLog::outputHALRADIOReciveCommand(command.second, avData);
				if( size >=1U ) {
					RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandListener::%s start command.secount(0x%x) data[0x%02x]\n", __func__, command.second, data[0]);
				}
				TuneCmdEngModeWriteReply* resEngModeWriteReply = new TuneCmdEngModeWriteReply(avData);
				mTunerCtrlRcv->addRequest(resEngModeWriteReply);
				break;
			}
			case RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_TUNER_ENGMODE_READ_REP:
			{
				RadioHALCyclicLog::outputHALRADIOReciveCommand(command.second, avData);
				if( size >=11U ) {
					RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandListener::%s start command.secount(0x%x) data[0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x]\n", 
																				__func__, command.second, data[0], data[1], data[2], data[3], data[4], data[5], data[6], data[7], data[8], data[9], data[10]);
				}
				TuneCmdEngModeReadReply* resEngModeReadReply = new TuneCmdEngModeReadReply(avData);
				mTunerCtrlRcv->addRequest(resEngModeReadReply);
				break;
			}
			case RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_SET_PHASEDIVERSITY_REP:
			{
				RadioHALCyclicLog::outputHALRADIOReciveCommand(command.second, avData);
				if( size >=2U ) {
					RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandListener::%s start command.secount(0x%x) data[0x%02x][0x%02x]\n", 
																				__func__, command.second, data[0], data[1]);
				}
				TuneCmdSetPhaseDiversityReply* resSetPhaseDiversityReply = new TuneCmdSetPhaseDiversityReply(avData);
				mTunerCtrlRcv->addRequest(resSetPhaseDiversityReply);
				break;
			}
			case RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_DABTUNERPOWERCTRL_REP:
			{
				RadioHALCyclicLog::outputHALRADIOReciveCommand(command.second, avData);
				if( size >=1U ) {
					RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandListener::%s start command.secount(0x%x) data[0x%02x]\n", __func__, command.second, data[0]);
				}
				//* resDabTunerPowerCtrlReply = new (avData);
				//mTunerCtrlRcv->addRequest(resDabTunerPowerCtrlReply);
				break;
			}
			case RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_EARLYRADIOSOURCE_REP:
			{
				RadioHALCyclicLog::outputHALRADIOReciveCommand(command.second, avData);
				if( size >=1U ) {
					RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandListener::%s start command.secount(0x%x) data[0x%02x]\n", __func__, command.second, data[0]);
				}
				TuneCmdEarlyRadioSourceReply* resEarlyRadioSourceReply = new TuneCmdEarlyRadioSourceReply(avData);
				mTunerCtrlRcv->addRequest(resEarlyRadioSourceReply);
				break;
			}
			case RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_EARLYRADIOAUDIOPASSCANCEL_REP:
			{
				RadioHALCyclicLog::outputHALRADIOReciveCommand(command.second, avData);
				if( size >=1U ) {
					RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandListener::%s start command.secount(0x%x) data[0x%02x]\n", __func__, command.second, data[0]);
				}
				TuneCmdEarlyRadioCancelReply* resEarlyRadioCancelReply = new TuneCmdEarlyRadioCancelReply(avData);
				mTunerCtrlRcv->addRequest(resEarlyRadioCancelReply);
				break;
			}
			default :
			{
				RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandListener::%s start command.secount(0x%x)\n", __func__, command.second);
				break;
			}
		}

		return;
	
	}

// ***************************************************************************
// @~english
// Check TunerStatus for Log Output<br>
// @brief		Check TunerStatus
// @return		e_MeTunerState
// @~japanese
// ログ出力用TunerStatusチェック<br>
// @brief		Check TunerStatus
// @return		e_MeTunerState
// @~
	e_MeTunerState RadioCpuCommandListener::checkTunerStatus() const
	{
#ifdef UNITTEST_BROADCASTRADIO_MELCO
		MockForeControl& foreControl = mTunerCtrlRcv->getForeControlIns();
		MockRadioDataManager* pRadioManager = foreControl.getRadioDataManagerptr();
#else
		ForeControl& foreControl = mTunerCtrlRcv->getForeControlIns();
		RadioDataManager* pRadioManager = foreControl.getRadioDataManagerptr();
#endif // UNITTEST_BROADCASTRADIO_MELCO
		return pRadioManager->getTunerState();
	}

// ***************************************************************************
// @~english
// Receive CpuCommand Process<br>
// @brief		Receive CpuCommand
// @param		[in] command	: Command
// @param		[in] data		: Data
// @return		void
// @~japanese
// CpuCommand受信処理<br>
// @brief		CpuCommand受信
// @param		[in] command	: Command
// @param		[in] data		: Data
// @return		void
// @~
	void RadioCpuCommandListener::onError(const CpuCommand &command, int errorCode)
	{
		RadioHALLog::DLOG_RADIO_SERIAL_DEBUG("RadioCpuCommandListener::%s start command.secount(0x%x) errorCode(0x%x)\n", __func__, command.second, errorCode);
		return;
	}

#endif // COMLIBCPU_SUPPORT
}  // namespace implementation
}  // namespace V1_0
}  // namespace melco
}  // namespace broadcastradio
}  // namespace hardware
}  // namespace android
