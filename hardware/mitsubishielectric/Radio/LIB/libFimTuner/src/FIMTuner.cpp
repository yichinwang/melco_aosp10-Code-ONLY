///
/// @file		FIMTuner.cpp
/// @brief		FIMTuner class source file
/// @author		S.Kamei
/// @date		2021/07/06
/// @version	(version, date, revision author, revision content)
/// @version	0.00,	2021/07/06,	S.Kamei,	Initial version
/// @internal
/// COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
///

// ***************************************************************************
// Include definition
// ***************************************************************************
#define LOG_TAG "FIMTuner"
#define LOG_NDEBUG 0
#include <log/log.h>

#include <cutils/sockets.h>
#include <sys/socket.h>
#include <sys/eventfd.h>
#include <sys/un.h>
#include <unistd.h>
#include <poll.h>
#include "FIMTuner.h"

// ***************************************************************************
// Macro definition
// ***************************************************************************
#if defined(INTGTEST_BROADCASTRADIO_MELCO_HAC_2X)
#define		write			stub_write
#endif // defined(INTGTEST_BROADCASTRADIO_MELCO_HAC_2X)

// ***************************************************************************
// Name space definition
// ***************************************************************************

namespace android {
namespace hardware {
namespace broadcastradio {
namespace melco {
namespace V1_0 {
namespace implementation {

// ***************************************************************************
// Constant definition (as for declaration a header file)
// ***************************************************************************

// ***************************************************************************
// Function definition
// ***************************************************************************

// ***************************************************************************
// @~english
// Initialize member variable<br>
// @brief		Constructor
// @note		This function does not perform processing except above
// @~japanese
// メンバ変数の初期化を行う<br>
// @brief		コンストラクタ
// @note		この関数は、上記以外の処理は行わない
// @~
	FIMTuner::FIMTuner()
		: m_thread(nullptr)
		, m_srvfd(-1)
		, m_stopfd(-1)
		, m_listeners(nullptr)
		, m_errorListener(nullptr)
		, m_Mode(FIMTunerCommon::E_FIM_MODE::E_FIM_MODE_OFF)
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
	FIMTuner::~FIMTuner()
	{
	}


// ***************************************************************************
// @~english
// Initialize setting processing<br>
// @brief		Initialize setting processing
// @param		void
// @return		bool true:success, false:fail
// @~japanese
// 初期設定処理<br>
// @brief		初期設定処理
// @param		void
// @return		bool true:success, false:fail
// @~
bool FIMTuner::init()
{
	ALOGV("FIMTuner::%s() start\n", __func__);

	
	m_path = FIMTunerCommon::C_FIM_UNIXDOMAIN_PATH;

	bool ret = openSocket();
	if (true != ret) {
		ALOGV("FIMTuner::%s() socket error m_srvfd[%d] errno[%d]\n", __func__, m_srvfd, errno);
		return false;
	}

	startNotificationsThread();

	ALOGV("FIMTuner::%s() unixDmainPath[%s] end\n", __func__, m_path.c_str());
	
	return true;
}

// ***************************************************************************
// @~english
// Open socket processing<br>
// @brief		Open socket
// @param		void
// @return		bool true:success, false:fail
// @note		Do not actually connect with this function
// @~japanese
// Socketオープン処理<br>
// @brief		Socketオープン処理
// @param		void
// @return		bool true:success, false:fail
// @note		本関数で実際の接続は行わない
// @~
bool FIMTuner::openSocket()
{
	ALOGV("FIMTuner::%s() startsocket_local_client m_srvfd[%d] unixDmainPath[%s] end\n", __func__, m_srvfd, m_path.c_str());

	return true;
}

// ***************************************************************************
// @~english
// Reopen socket processing<br>
// @brief		Reopen socket
// @param		void
// @return		bool true:success, false:fail
// @note		Socket connection is performed by this function
// @~japanese
// Socket再オープン処理<br>
// @brief		Socket再オープン処理
// @param		void
// @return		bool true:success, false:fail
// @note		Socket接続は本関数で行う
// @~
bool FIMTuner::reOpenSocket()
{
	ALOGV("FIMTuner::%s() start\n", __func__);
	bool ret = true;

	/* Socket接続処理 */
	m_srvfd = socket_local_client(m_path.c_str(), ANDROID_SOCKET_NAMESPACE_RESERVED, SOCK_STREAM);

	if(m_srvfd < 0){
		ALOGV("FIMTuner::%s() socket_local_client error m_srvfd[%d]\n", __func__, m_srvfd);
		ret = false;
	}

	ALOGV("FIMTuner::%s() socket_local_client m_srvfd[%d] unixDmainPath[%s] end\n", __func__, m_srvfd, m_path.c_str());

	return ret;
}

// ***************************************************************************
// @~english
// Close socket<br>
// @brief		Close socket
// @param		void
// @return		void
// @~japanese
// ソケットクローズ処理。<br>
// @brief		ソケットクローズ処理
// @param		void
// @return		void
// @~
void FIMTuner::closeSocket()
{
	ALOGV("FIMTuner::%s() start\n", __func__);
	m_Mode = FIMTunerCommon::E_FIM_MODE::E_FIM_MODE_OFF;
	if(m_srvfd != -1){
		close(m_srvfd);
	}
	ALOGV("FIMTuner::%s() end\n", __func__);
}

// ***************************************************************************
// @~english
// Start socket receive thread<br>
// @brief		Start socket receive thread
// @param		void
// @return		void
// @~japanese
// 受信スレッド起動処理<br>
// @brief		受信スレッド起動処理
// @param		void
// @return		void
// @~
void FIMTuner::startNotificationsThread()
{
	ALOGV("FIMTuner::%s() start\n", __func__);
	m_stopfd = eventfd(0, 0);
	if (m_stopfd != -1) {
		m_thread.reset(new std::thread(std::bind(&FIMTuner::notificationThreadFunction, this)));
	}
	ALOGV("FIMTuner::%s() end\n", __func__);
}

// ***************************************************************************
// @~english
// Socket receive processing<br>
// @brief		Socket receive processing
// @param		void
// @return		void
// @~japanese
// Socket受信処理<br>
// @brief		Socket受信処理
// @param		void
// @return		void
// @~
void FIMTuner::notificationThreadFunction()
{
	uint8_t recvbuf[FIMTunerCommon::C_FIMTUNER_BUFFER_SIZE] = "";
	const int32_t kNumberOfDescriptors = 2;
	const int32_t kInfiniteTimeout = -1;
	
	struct pollfd fds[kNumberOfDescriptors];
	fds[0].fd = m_srvfd;
	fds[0].events = POLLIN | POLLHUP;
	
	fds[1].fd = m_stopfd;
	fds[1].events = POLLIN;
	
	ALOGV("FIMTuner::%s() start\n", __func__);
	
	bool ret = true;
	while (true) {
		if (fds[1].revents & POLLIN) {
			// stop request
			break;
		}
		if (false == ret) {
			ALOGV("FIMTuner::%s() openSocket error\n", __func__);
			break;
		}

		/* Socket接続処理 */
		if ( true != reOpenSocket()) {
			ALOGV("FIMTuner::%s() connect error m_srvfd[%d] unixDmainPath[%s]\n", __func__, m_srvfd, m_path.c_str());
			sleep(1);
			continue;
		}
		fds[0].fd = m_srvfd;
		ALOGV("FIMTuner::%s() connect!\n", __func__);
		
		ALOGV("FIMTuner::%s() connect!\n", __func__);
		
		while (true) {
			int action = poll(fds, kNumberOfDescriptors, kInfiniteTimeout);
			if (action == -1) {
				continue;
			}
			
			if (fds[0].revents & POLLIN) {
				memset(recvbuf, 0, FIMTunerCommon::C_FIMTUNER_BUFFER_SIZE);
				ssize_t length = read(m_srvfd, recvbuf, sizeof(recvbuf));
				if(length > 0){
					purseCommand(recvbuf, static_cast<size_t>(length));
				}else{
					ALOGV("FIMTuner::%s() buffer read error length[%zd] errno[%d]\n", __func__, length, errno);

					/* 再接続へ */
					closeSocket();
					ret = openSocket();
					if(false == ret){
						/* nop */
					}
					break;
				}
			}
			
			if (fds[1].revents & POLLIN) {
				// stop request
				break;
			}
			/* 切断検知 */
			if (fds[0].revents & POLLHUP) {
				ALOGV("FIMTuner::%s() disconnect\n", __func__);
				m_errorListener->onError(FIMTunerCommon::E_FIM_ERROR::E_FIM_ERROR_DISCONNECTED);
				/* 再接続へ */
				closeSocket();
				ret = openSocket();
				if(false == ret){
					/* nop */
				}
				break;
			}
		}
	}
	
	/* openSocket失敗時、アプリからのstop待ちへ移行 */
	if (false == ret) {
		ALOGV("FIMTuner::%s() wait stopNotificationsThread()\n", __func__);
		struct pollfd fds_stop;
		fds_stop.fd = m_stopfd;
		fds_stop.events = POLLIN;
		while (true) {
			int action = poll(&fds_stop, 1, kInfiniteTimeout);
			if (action == -1) {
				continue;
			}
			
			if (fds_stop.revents & POLLIN) {
				// stop request
				break;
			}
		}
	}
	
	ALOGV("FIMTuner::%s() end\n", __func__);
}

// ***************************************************************************
// @~english
// Received command analysis processing<br>
// @brief		Received command analysis processing
// @param		[in]	recvbuf received data
// @param		[in]	length received data size
// @return		void
// @~japanese
// 受信コマンド解析処理<br>
// @brief		受信コマンド解析処理
// @param		[in]	recvbuf 受信データ
// @param		[in]	length 受信データ長
// @return		void
// @~
void FIMTuner::purseCommand(const uint8_t* recvbuf, size_t length)
{
	ALOGV("FIMTuner::%s() start length=%zu\n", __func__, length);
	
	uint32_t pos = 0U;
	while(length > pos){
		if(FIMTunerCommon::C_FIMTUNER_CMD_HEADER_SIZE > (length - pos)){
			ALOGV("FIMTuner::%s() header length error\n", __func__);
			break;
		}

		uint8_t cmd = recvbuf[pos];
		uint8_t subCmd = recvbuf[pos + 1U];
		size_t datalen = static_cast<size_t>(static_cast<uint16_t>(recvbuf[pos + 2U] << 8U) | recvbuf[pos + 3U]);
		pos += FIMTunerCommon::C_FIMTUNER_CMD_HEADER_SIZE;
		
		if(datalen > static_cast<size_t>(length - pos)){
			ALOGV("FIMTuner::%s() data length error datalen[%zu]\n", __func__, datalen);
			break;
		}


		// tuning response
		if ((FIMTunerCommon::C_FIM_CMD_TUNE_GRP == cmd) && (FIMTunerCommon::C_FIM_SUB_CMD_TUNE_TUNING_RES == subCmd)) {
			analysisTuningResponse(&recvbuf[pos], datalen);

		// receptionQuality response
		} else if ((FIMTunerCommon::C_FIM_CMD_OTHER_GRP == cmd) && (FIMTunerCommon::C_FIM_SUB_CMD_TUNE_RECEPTIONQUALITY_RES == subCmd)) {
			analysisReceptionQualityResponse(&recvbuf[pos], datalen);

		} else {
			ALOGV("FIMTuner::%s() invalid cmd[0x%x] subCmd[0x%x]\n", __func__, cmd, subCmd);
		}
		pos += datalen;
	}
	ALOGV("FIMTuner::%s() end\n", __func__);
}

// ***************************************************************************
// @~english
// Tuning response command send processing<br>
// @brief		Tuning response command send processing
// @param		[in]	recvbuf tuning response parameter data
// @param		[in]	length recvbuf tuning response parameter length
// @return		void
// @~japanese
// 選局応答コマンド送信処理<br>
// @brief		選局応答コマンド送信処理
// @param		[in]	recvbuf 選局応答パラメータ部
// @param		[in]	length 選局応答パラメータ部 データ長
// @return		void
// @~
void FIMTuner::analysisTuningResponse(const uint8_t* recvbuf, size_t length)
{
	if (5U <= length) {
		FIMTunerCommon::E_FIM_RESULT result = static_cast<FIMTunerCommon::E_FIM_RESULT>(recvbuf[0]);
		uint32_t frequency = static_cast<uint32_t>(recvbuf[1]) << 24U;
		frequency |= static_cast<uint32_t>(recvbuf[2]) << 16U;
		frequency |= static_cast<uint32_t>(recvbuf[3]) << 8U;
		frequency |= static_cast<uint32_t>(recvbuf[4]);

		ALOGV("FIMTuner::%s() call onReceiveTuneReply result[%d] frequency[%d]\n", __func__, result, frequency);
		m_listeners->onReceiveTuneReply(result, frequency);
	}

	return;
}

#ifdef FIM_NEW_INTERFACE
// ***************************************************************************
// @~english
// ReceptionQuality response command send processing<br>
// @brief		ReceptionQuality response command send processing
// @param		[in]	recvbuf ReceptionQuality response parameter data
// @param		[in]	length recvbuf ReceptionQuality response parameter length
// @return		void
// @~japanese
// 受信品質応答コマンド送信処理<br>
// @brief		受信品質応答コマンド送信処理
// @param		[in]	recvbuf 受信品質応答パラメータ部
// @param		[in]	length 受信品質応答パラメータ部 データ長
// @return		void
// @~
void FIMTuner::analysisReceptionQualityResponse(const uint8_t* recvbuf, size_t length)
{
	if (25U <= length) {
		FIMTunerCommon::E_FIM_RESULT result = static_cast<FIMTunerCommon::E_FIM_RESULT>(recvbuf[0]);

		// ForeGroundTuner
		std::vector<uint8_t> u8TmpRssiFore;
		u8TmpRssiFore.clear();
		u8TmpRssiFore.resize(2);
		u8TmpRssiFore[0] = recvbuf[1];
		u8TmpRssiFore[1] = recvbuf[2];
		int16_t rssi_fore = *reinterpret_cast<int16_t*>(&u8TmpRssiFore[0]);

		std::vector<uint8_t> u8TmpRssiOffsetFore;
		u8TmpRssiOffsetFore.clear();
		u8TmpRssiOffsetFore.resize(2);
		u8TmpRssiOffsetFore[0] = recvbuf[3];
		u8TmpRssiOffsetFore[1] = recvbuf[4];
		int16_t rssi_offset_fore = *reinterpret_cast<int16_t*>(&u8TmpRssiOffsetFore[0]);

		std::vector<uint8_t> u8TmpBerFore;
		u8TmpBerFore.clear();
		u8TmpBerFore.resize(4);
		u8TmpBerFore[0] = recvbuf[5];
		u8TmpBerFore[1] = recvbuf[6];
		u8TmpBerFore[2] = recvbuf[7];
		u8TmpBerFore[3] = recvbuf[8];
		float ber_fore = *reinterpret_cast<float*>(&u8TmpBerFore[0]);

		uint32_t frequency_fore = static_cast<uint32_t>(recvbuf[9]) << 24U;
		frequency_fore |= static_cast<uint32_t>(recvbuf[10]) << 16U;
		frequency_fore |= static_cast<uint32_t>(recvbuf[11]) << 8U;
		frequency_fore |= static_cast<uint32_t>(recvbuf[12]);

		// BackGroundTuner
		std::vector<uint8_t> u8TmpRssiBack;
		u8TmpRssiBack.clear();
		u8TmpRssiBack.resize(2);
		u8TmpRssiBack[0] = recvbuf[13];
		u8TmpRssiBack[1] = recvbuf[14];
		int16_t rssi_back = *reinterpret_cast<int16_t*>(&u8TmpRssiBack[0]);

		std::vector<uint8_t> u8TmpRssiOffsetBack;
		u8TmpRssiOffsetBack.clear();
		u8TmpRssiOffsetBack.resize(2);
		u8TmpRssiOffsetBack[0] = recvbuf[15];
		u8TmpRssiOffsetBack[1] = recvbuf[16];
		int16_t rssi_offset_back = *reinterpret_cast<int16_t*>(&u8TmpRssiOffsetBack[0]);

		std::vector<uint8_t> u8TmpBerBack;
		u8TmpBerBack.clear();
		u8TmpBerBack.resize(4);
		u8TmpBerBack[0] = recvbuf[17];
		u8TmpBerBack[1] = recvbuf[18];
		u8TmpBerBack[2] = recvbuf[19];
		u8TmpBerBack[3] = recvbuf[20];
		float ber_back = *reinterpret_cast<float*>(&u8TmpBerBack[0]);

		uint32_t frequency_back = static_cast<uint32_t>(recvbuf[21]) << 24U;
		frequency_back |= static_cast<uint32_t>(recvbuf[22]) << 16U;
		frequency_back |= static_cast<uint32_t>(recvbuf[23]) << 8U;
		frequency_back |= static_cast<uint32_t>(recvbuf[24]);

		ALOGV("FIMTuner::%s() call onReceiveReceptionQualityReply ForeGroundTuner result[%d] rssi[%d] rssi_offset[%d] ber[%f] frequency[%d]\n"
			, __func__, result, rssi_fore, rssi_offset_fore, ber_fore, frequency_fore);
		ALOGV("FIMTuner::%s() call onReceiveReceptionQualityReply BackGroundTuner result[%d] rssi[%d] rssi_offset[%d] ber[%f] frequency[%d]\n"
			, __func__, result, rssi_back, rssi_offset_back, ber_back, frequency_back);

		m_listeners->onReceiveReceptionQualityReply(result,
					rssi_fore, rssi_offset_fore, ber_fore, frequency_fore,
					rssi_back, rssi_offset_back, ber_back, frequency_back);
	}

	return;
}

#else

void FIMTuner::analysisReceptionQualityResponse(const uint8_t* recvbuf, size_t length)
{
	if (13U <= length) {
		FIMTunerCommon::E_FIM_RESULT result = static_cast<FIMTunerCommon::E_FIM_RESULT>(recvbuf[0]);

		std::vector<uint8_t> u8TmpRssi;
		u8TmpRssi.clear();
		u8TmpRssi.resize(2);
		u8TmpRssi[0] = recvbuf[1];
		u8TmpRssi[1] = recvbuf[2];
		int16_t rssi = *reinterpret_cast<int16_t*>(&u8TmpRssi[0]);

		std::vector<uint8_t> u8TmpRssiOffset;
		u8TmpRssiOffset.clear();
		u8TmpRssiOffset.resize(2);
		u8TmpRssiOffset[0] = recvbuf[3];
		u8TmpRssiOffset[1] = recvbuf[4];
		int16_t rssi_offset = *reinterpret_cast<int16_t*>(&u8TmpRssiOffset[0]);

		std::vector<uint8_t> u8TmpBer;
		u8TmpBer.clear();
		u8TmpBer.resize(4);
		u8TmpBer[0] = recvbuf[5];
		u8TmpBer[1] = recvbuf[6];
		u8TmpBer[2] = recvbuf[7];
		u8TmpBer[3] = recvbuf[8];
		float ber = *reinterpret_cast<float*>(&u8TmpBer[0]);

		uint32_t frequency = static_cast<uint32_t>(recvbuf[9]) << 24U;
		frequency |= static_cast<uint32_t>(recvbuf[10]) << 16U;
		frequency |= static_cast<uint32_t>(recvbuf[11]) << 8U;
		frequency |= static_cast<uint32_t>(recvbuf[12]);

		ALOGV("FIMTuner::%s() call onReceiveReceptionQualityReply result[%d] rssi[%d] rssi_offset[%d] ber[%f] frequency[%d]\n", __func__, result, rssi, rssi_offset, ber, frequency);
		m_listeners->onReceiveReceptionQualityReply(result, rssi, rssi_offset, ber, frequency);
	}

	return;
}
#endif //FIM_NEW_INTERFACE

// ***************************************************************************
// @~english
// Register listener<br>
// @brief		Register listener
// @param		[in]	listener FIMTunerListener
// @param		[in]	errorListener FIMTunerErrorListener
// @return		void
// @~japanese
// リスナー登録処理<br>
// @brief		リスナー登録処理
// @param		[in]	listener FIMTunerListenerポインタ
// @param		[in]	errorListener FIMTunerErrorListenerポインタ
// @return		void
// @~
void FIMTuner::subscribe(FIMTunerListener* listener, FIMTunerErrorListener* errorListener )
{
	ALOGV("FIMTuner::%s() start\n", __func__);

	m_listeners = listener;
	m_errorListener = errorListener;
}

// ***************************************************************************
// @~english
// Change FIM Mode request send processing<br>
// @brief		Change FIM Mode request send processing
// @param		[in]	mode FIM Mode Type
// @return		E_FIM_RESULT
// @~japanese
// FIM Mode変更要求送信処理<br>
// @brief		FIM Mode変更要求送信処理
// @param		[in]	mode FIM Mode種別
// @return		E_FIM_RESULT
// @~
FIMTunerCommon::E_FIM_RESULT FIMTuner::changeFIMMode(const FIMTunerCommon::E_FIM_MODE mode)
{
	ALOGV("FIMTuner::%s() start mode[%d]\n", __func__, mode);
	FIMTunerCommon::E_FIM_RESULT result = FIMTunerCommon::E_FIM_OK;

	std::vector<uint8_t> data;
	size_t pos = 0U;
	data.resize(5);
	data[pos++] = FIMTunerCommon::C_FIM_CMD_OTHER_GRP;
	data[pos++] = FIMTunerCommon::C_FIM_SUB_CMD_CHANGE_FIMMODE_REQ;
	data[pos++] = 0x00U;
	data[pos++] = 0x01U;
	data[pos++] = static_cast<uint8_t>(mode);
		
	if (m_srvfd != -1) {
		ssize_t bytes_written = write(m_srvfd, &data[0], data.size());
		if( bytes_written <= 0 ){
			ALOGV("FIMTuner::%s() buffer write error length[%zd] errno[%d]\n", __func__, bytes_written, errno);
			result = FIMTunerCommon::E_FIM_INVALID_ARGUMENTS;
		} else {
			m_Mode = mode;
		}
	}else{
		ALOGV("FIMTuner::%s() send error m_srvfd[%d]\n", __func__, m_srvfd);
		result = FIMTunerCommon::E_FIM_INVALID_DISCONNECTED;
	}
	ALOGV("FIMTuner::%s() end\n", __func__);
	return result;
}

// ***************************************************************************
// @~english
// Tuning request send processing<br>
// @brief		Tuning request send processing
// @param		[in]	frequency tuing frequency
// @return		E_FIM_RESULT
// @~japanese
// 選局要求送信処理<br>
// @brief		選局要求送信処理
// @param		[in]	frequency 選局先周波数
// @return		E_FIM_RESULT
// @~
FIMTunerCommon::E_FIM_RESULT FIMTuner::tune(const uint32_t frequency)
{
	ALOGV("FIMTuner::%s() start frequency[%d]\n", __func__, frequency);
#if defined(INTGTEST_BROADCASTRADIO_MELCO_HAC_2X)
	printf("FIMTuner::%s() start frequency[%d] m_Mode[%d] m_srvfd[%d]\n", __func__, frequency, m_Mode, m_srvfd);
#endif // defined(INTGTEST_BROADCASTRADIO_MELCO_HAC_2X)
	FIMTunerCommon::E_FIM_RESULT result = FIMTunerCommon::E_FIM_OK;

	if(m_srvfd == -1) {
		ALOGV("FIMTuner::%s() send error m_srvfd[%d]\n", __func__, m_srvfd);
		result = FIMTunerCommon::E_FIM_INVALID_DISCONNECTED;
	} else if(FIMTunerCommon::E_FIM_MODE::E_FIM_MODE_OFF == m_Mode) {
		ALOGV("FIMTuner::%s() FIM Mode error\n", __func__);
		result = FIMTunerCommon::E_FIM_INVALID_STATE;
	} else {
		std::vector<uint8_t> data;
		size_t pos = 0U;
		data.resize(8);
		data[pos++] = FIMTunerCommon::C_FIM_CMD_TUNE_GRP;
		data[pos++] = FIMTunerCommon::C_FIM_SUB_CMD_TUNE_TUNING_REQ;
		data[pos++] = 0x00U;
		data[pos++] = 0x04U;
		data[pos++] = static_cast<uint8_t>((frequency & 0xFF000000U)>> 24U);
		data[pos++] = static_cast<uint8_t>((frequency & 0x00FF0000U)>> 16U);
		data[pos++] = static_cast<uint8_t>((frequency & 0x0000FF00U)>> 8U);
		data[pos++] = static_cast<uint8_t>(frequency & 0x000000FFU);
			
			ssize_t bytes_written = write(m_srvfd, &data[0], data.size());
			if( bytes_written <= 0 ){
				ALOGV("FIMTuner::%s() buffer write error length[%zd] errno[%d]\n", __func__, bytes_written, errno);
				result = FIMTunerCommon::E_FIM_INVALID_ARGUMENTS;
			}
	}
	ALOGV("FIMTuner::%s() end\n", __func__);
	return result;
}

// ***************************************************************************
// @~english
// ReceptionQuality request send processing<br>
// @brief		ReceptionQuality request send processing
// @param		void
// @return		E_FIM_RESULT
// @~japanese
// 受信状態取得要求送信処理<br>
// @brief		受信状態取得要求送信処理
// @param		void
// @return		E_FIM_RESULT
// @~
FIMTunerCommon::E_FIM_RESULT FIMTuner::getReceptionQuality()
{
	ALOGV("FIMTuner::%s() start\n", __func__);
	FIMTunerCommon::E_FIM_RESULT result = FIMTunerCommon::E_FIM_OK;

	if(m_srvfd == -1) {
		ALOGV("FIMTuner::%s() send error m_srvfd[%d]\n", __func__, m_srvfd);
		result = FIMTunerCommon::E_FIM_INVALID_DISCONNECTED;
	} else if(FIMTunerCommon::E_FIM_MODE::E_FIM_MODE_OFF == m_Mode) {
		ALOGV("FIMTuner::%s() FIM Mode error\n", __func__);
		result = FIMTunerCommon::E_FIM_INVALID_STATE;
	} else {
		std::vector<uint8_t> data;
		size_t pos = 0U;
		data.resize(4);
		data[pos++] = FIMTunerCommon::C_FIM_CMD_OTHER_GRP;
		data[pos++] = FIMTunerCommon::C_FIM_SUB_CMD_TUNE_RECEPTIONQUALITY_REQ;
		data[pos++] = 0x00U;
		data[pos++] = 0x00U;
			
			ssize_t bytes_written = write(m_srvfd, &data[0], data.size());
			if( bytes_written <= 0 ){
				ALOGV("FIMTuner::%s() buffer write error length[%zd] errno[%d]\n", __func__, bytes_written, errno);
				result = FIMTunerCommon::E_FIM_INVALID_ARGUMENTS;
			}
	}
	ALOGV("FIMTuner::%s() end\n", __func__);
	return result;
}

#if defined(INTGTEST_BROADCASTRADIO_MELCO_HAC_2X)
ssize_t FIMTuner::stub_write(int32_t srvfd, const void *data, size_t size)
{
	ssize_t result = 1;

	printf("FIMTuner::%s srvfd = %d\n", __func__, srvfd);
	printf("FIMTuner::%s data = %p\n", __func__, data);
	printf("FIMTuner::%s size = 0x%zu\n", __func__, size);

	return result;
}

#endif // defined(INTGTEST_BROADCASTRADIO_MELCO_HAC_2X)

}  // namespace implementation
}  // namespace V1_0
}  // namespace melco
}  // namespace broadcastradio
}  // namespace hardware
}  // namespace android
