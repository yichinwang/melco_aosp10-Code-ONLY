///
/// @file		RadioCpuCommandListener.cpp
/// @brief		RadioCpuCommandListener class source file
/// @author		S.Kamei
/// @date		2018/07/13
/// @version	(version, date, revision author, revision content)
/// @version	0.00,	2018/07/13,	S.Kamei,	Initial version
/// @version	0.01,	2018/08/31,	K.Kajisa,	Support addition to market config
/// @internal
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
///

// ***************************************************************************
// Include definition
// ***************************************************************************
#include "RadioHALLog.h"
#include "RadioHALCyclicLog.h"
#include "RadioCpuCommandListener.h"
#include "RadioCpuCommandSender.h"
#include "RadioCpuCommand.h"
#ifdef COMLIBCPU_SUPPORT
#include "libCpuCom.h"
#endif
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

#ifdef COMLIBCPU_SUPPORT
std::unique_ptr<com::mitsubishielectric::ahu::cpucom::ICpuCom>	RadioCpuCommandSender::m_cpuCom = nullptr;
#endif

// ***************************************************************************
// @~english
// Initialize member variable<br>
// @brief		Constructor
// @~japanese
// メンバ変数の初期化を行う<br>
// @brief		コンストラクタ
// @~
	RadioCpuCommandSender::RadioCpuCommandSender()
	{
	}

// ***************************************************************************
// @~english
// Destruction processing<br>
// @brief		Destructor
// @~japanese
// 破棄処理を行う<br>
// @brief		デストラクタ
// @~
	RadioCpuCommandSender::~RadioCpuCommandSender()
	{
#ifdef COMLIBCPU_SUPPORT
		com::mitsubishielectric::ahu::cpucom::TerminateLibCpuComLogMessages();
#endif
	}

// ***************************************************************************
// @~english
// Send command to VCPU by ComLibCpu<br>
// @brief		Send command to VCPU
// @param		[in] cmd	: cmd no
// @param		[in] subCmd	: sub cmd no
// @param		[in] data	: data
// @return		void
// @~japanese
// ComCpuLib経由でVCPUにコマンド送信を行う<br>
// @brief		VCPUコマンド送信処理
// @param		[in] cmd	: cmd no
// @param		[in] subCmd	: sub cmd no
// @param		[in] data	: data
// @return		void
// @~
	void RadioCpuCommandSender::sendCommand(uint8_t cmd, uint8_t subCmd, std::vector<uint8_t>& data)
	{
	        //CERT EXP50-CPP 2019/3/18 Inoue
		const size_t size = data.size();
		uint8_t sndData[size];
		for(size_t i = 0U;i < size;i++) {
			sndData[i] = data[i];
		}

		if( cmd == RadioCpuCommand::C_CPUCOM_TUNER_CMD) {
			switch(subCmd) {
			case RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_DEVSTARTSTOP_REQ:
				RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandSender::%s send(0x%02x, 0x%02x) data[0x%02x]\n", __func__, cmd, subCmd, sndData[0] );
				break;

			case RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_TUNE_REQ:
				if( (1U != data[0]) && (2U != data[0]) ){
					RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandSender::%s send(0x%02x, 0x%02x) data[0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x]\n", 
															__func__, cmd, subCmd, sndData[0], sndData[1], sndData[2], sndData[3], sndData[4], sndData[5], sndData[6] );
				}
				break;
			case RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_DEVWRITE_REQ:
				RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandSender::%s send(0x%02x, 0x%02x) data[0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x][0x%02x]\n", 
														__func__, cmd, subCmd, sndData[0], sndData[1], sndData[2], sndData[3], sndData[4], sndData[5], sndData[6], sndData[7]  );
				break;
			case RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_SET_PHASEDIVERSITY_REQ:
				RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandSender::%s send(0x%02x, 0x%02x) data[0x%02x]\n", 
														__func__, cmd, subCmd, sndData[0] );
				break;
			case RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_DABTUNERPOWERCTRL_REQ:
				RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandSender::%s send(0x%02x, 0x%02x)\n", __func__, cmd, subCmd  );
				break;

			case RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_EARLYRADIOSOURCE_REQ:
				RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandSender::%s send(0x%02x, 0x%02x) data[0x%02x]\n", __func__, cmd, subCmd, sndData[0] );
				break;

			case RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_EARLYRADIOAUDIOPASSCANCEL_REQ:
				RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandSender::%s send(0x%02x, 0x%02x) data[0x%02x][0x%02x]\n", __func__, cmd, subCmd, sndData[0], sndData[1]);
				break;

			default:
				RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandSender::%s send(0x%02x, 0x%02x)\n", __func__, cmd, subCmd );
				break;
			}
			RadioHALCyclicLog::outputHALRADIOSendCommand(subCmd, data);
		} else {
			RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandSender::%s send(0x%02x, 0x%02x)\n", __func__, cmd, subCmd );
		}

#ifdef COMLIBCPU_SUPPORT
		if( m_cpuCom != nullptr) {
			const CpuCommand command = std::make_pair(cmd, subCmd);
			m_cpuCom->send(command,data);			
		} else {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("RadioCpuCommandSender::%s error m_cpuCom not create!", __func__);
		}

#endif
		return;
	}

#ifdef UNITTEST_BROADCASTRADIO_MELCO
	void RadioCpuCommandSender::createCpuCom( MockTunerCtrlRcv* tunerCtrlRcv)
#else
// ***************************************************************************
// @~english
// Create CpuCom instance<br>
// @brief		Create CpuCom
// @param		[in] tunerCtrlRcv	: TunerCtrlRcv thread instance
// @return		void
// @~japanese
// CpuComライブラリインスタンス生成・初期設定<br>
// @brief		CpuComライブラリインスタンス生成・初期設定
// @param		[in] tunerCtrlRcv	: TunerCtrlRcv スレッドインスタンス
// @return		void
// @~
	void RadioCpuCommandSender::createCpuCom( TunerCtrlRcv* tunerCtrlRcv)
#endif // UNITTEST_BROADCASTRADIO_MELCO
	{

		RadioHALLog::DLOG_RADIO_SERIAL_VERBOSE("RadioCpuCommandSender::%s start\n", __func__ );
		if(tunerCtrlRcv == nullptr){
		}
		
#ifdef COMLIBCPU_SUPPORT
		const CpuCommand radioStartStopReply = std::make_pair(RadioCpuCommand::C_CPUCOM_TUNER_CMD, RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_DEVSTARTSTOP_REP);
		const CpuCommand tuneReply = std::make_pair(RadioCpuCommand::C_CPUCOM_TUNER_CMD, RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_TUNE_REP);
		const CpuCommand receQualityNoticeReply = std::make_pair(RadioCpuCommand::C_CPUCOM_TUNER_CMD, RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_RECPTQUALITY_NOTIFY);
		const CpuCommand rdsNoticeReply = std::make_pair(RadioCpuCommand::C_CPUCOM_TUNER_CMD, RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_RDS_NOTIFY);
		const CpuCommand radioFailureNoticeReply = std::make_pair(RadioCpuCommand::C_CPUCOM_TUNER_CMD, RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_DEVICEFAILURE_NOTIFY);
		const CpuCommand deviceWriteReply = std::make_pair(RadioCpuCommand::C_CPUCOM_TUNER_CMD, RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_DEVWRITE_REP);
		const CpuCommand deviceReadReply = std::make_pair(RadioCpuCommand::C_CPUCOM_TUNER_CMD, RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_DEVREAD_REP);
		const CpuCommand antennaInfoReply = std::make_pair(RadioCpuCommand::C_CPUCOM_TUNER_CMD, RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_TUNER_ANTINFO_REP);
		const CpuCommand engModeWriteReply = std::make_pair(RadioCpuCommand::C_CPUCOM_TUNER_CMD, RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_TUNER_ENGMODE_WRITE_REP);
		const CpuCommand engModeReadReply = std::make_pair(RadioCpuCommand::C_CPUCOM_TUNER_CMD, RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_TUNER_ENGMODE_READ_REP);
		const CpuCommand setPhaseDiversityReply = std::make_pair(RadioCpuCommand::C_CPUCOM_TUNER_CMD, RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_SET_PHASEDIVERSITY_REP);
		const CpuCommand dabTunerResetReply = std::make_pair(RadioCpuCommand::C_CPUCOM_TUNER_CMD, RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_DABTUNERPOWERCTRL_REP);
		const CpuCommand earlyRadioSourceReply = std::make_pair(RadioCpuCommand::C_CPUCOM_TUNER_CMD, RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_EARLYRADIOSOURCE_REP);
		const CpuCommand earlyRadioAudioPassCancelReply = std::make_pair(RadioCpuCommand::C_CPUCOM_TUNER_CMD, RadioCpuCommand::C_CPUCOM_TUNER_SUBCMD_EARLYRADIOAUDIOPASSCANCEL_REP);


		std::list<CpuCommand>	comList;
		comList.clear();

		comList.push_back(radioStartStopReply);
		comList.push_back(tuneReply);
		comList.push_back(receQualityNoticeReply);
		comList.push_back(rdsNoticeReply);
		comList.push_back(radioFailureNoticeReply);
		comList.push_back(deviceWriteReply);
		comList.push_back(deviceReadReply);
		comList.push_back(antennaInfoReply);
		comList.push_back(engModeWriteReply);
		comList.push_back(engModeReadReply);
		comList.push_back(setPhaseDiversityReply);
		comList.push_back(dabTunerResetReply);
		comList.push_back(earlyRadioSourceReply);
		comList.push_back(earlyRadioAudioPassCancelReply);

		com::mitsubishielectric::ahu::cpucom::InitializeLibCpuComLogMessages();
		m_cpuCom = com::mitsubishielectric::ahu::cpucom::ICpuCom::create();

		RadioCpuCommandListener *lisner = new RadioCpuCommandListener(tunerCtrlRcv);
		m_cpuCom->subscribe(comList,lisner);

		// set error callback
		m_cpuCom->setErrorCallback(lisner);
#endif
	}

// ***************************************************************************
// @~english
// Register callback function to tunerCtrlSend<br>
// @brief		Register callback function to tunerCtrlSend
// @param		[in] tunerCtrlSend	: tunerCtrlSend thread instance
// @return		void
// @~japanese
// TunerCtrlSendへのコールバック関数登録処理<br>
// @brief		TunerCtrlSendへのコールバック関数登録処理
// @param		[in] tunerCtrlSend	: tunerCtrlSend スレッドインスタンス
// @return		void
// @~
	void RadioCpuCommandSender::subscribeCallback(TunerCtrlSend* tunerCtrlSend)
	{
		if( nullptr != tunerCtrlSend ){
			tunerCtrlSend->RegisterSendCommandCallback(static_cast<SendCommandCallbackFn>(sendCommand));
			tunerCtrlSend->RegisterCreateCpuComCallback(static_cast<CreateCpuComCallbackFn>(createCpuCom));
		} else {
			RadioHALLog::DLOG_RADIO_SERIAL_WARN("RadioCpuCommandSender::%s tunerCtrlSend is null\n", __func__ );
		}
		return;
	}

}  // namespace implementation
}  // namespace V1_0
}  // namespace melco
}  // namespace broadcastradio
}  // namespace hardware
}  // namespace android
