///
/// @file		FIMTunerServer.cpp
/// @brief		FIMTunerServer class source file
/// @author		K.Nagaoka
/// @date		2020/07/14
/// @version	(version, date, revision author, revision content)
/// @version	0.00,	2020/07/14,	K.Nagaoka,	Initial version
/// @internal
/// COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
///

// ***************************************************************************
// Include definition
// ***************************************************************************
#define LOG_TAG "FIMTuner"
#define LOG_NDEBUG 0
#include <log/log.h>

#include <cutils/sockets.h>
#include <sys/stat.h>
#include <sys/socket.h>
#include <sys/eventfd.h>
#include <sys/un.h>
#include <unistd.h>
#include <poll.h>
#include <fcntl.h>
#include "FIMTunerServer.h"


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
	FIMTunerServer::FIMTunerServer()
		: m_thread(nullptr)
		, m_clifd(-1)
		, m_lsnfd(-1)
		, m_stopfd(-1)
		, m_listeners(nullptr)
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
	FIMTunerServer::~FIMTunerServer()
	{
		stopNotificationsThread();
		closeSocket();
	}


// ***************************************************************************
// @~english
// Initialize setting processing<br>
// @brief		Open socket
// @param		void
// @return		bool true:success, false:fail
// @~japanese
// 初期設定処理<br>
// @brief		初期設定処理
// @param		void
// @return		bool true:success, false:fail
// @~
bool FIMTunerServer::initServer()
{
	ALOGV("FIMTunerServer::%s() start\n", __func__);
	
	m_path = FIMTunerCommon::C_FIM_UNIXDOMAIN_PATH;

	ALOGV("FIMTunerServer::%s() unixDmainPath[%s]\n", __func__, m_path.c_str());

    m_lsnfd = android_get_control_socket(m_path.c_str());
	if(m_lsnfd < 0){
		ALOGV("FIMTunerServer::%s() socket error android_get_control_socket[%d]\n", __func__, m_lsnfd);
		return false;
	}

    const int flags = fcntl(m_lsnfd, F_GETFL, 0);
	ALOGV("FIMTunerServer::%s() fcntl flags[%d]\n", __func__,flags);
	fcntl(m_lsnfd, F_SETFL, flags | O_NONBLOCK);

	if(listen(m_lsnfd, 5) < 0){
		ALOGV("FIMTunerServer::%s() listen error m_lsnfd[%d] errno[%d]\n", __func__, m_lsnfd, errno);
		return false;
	}

	startNotificationsThread();
	
	ALOGV("FIMTunerServer::%s() end\n", __func__);
	
	return true;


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
void FIMTunerServer::closeSocket()
{
	ALOGV("FIMTunerServer::%s() start\n", __func__);
	if(m_clifd != -1){
		close(m_clifd);
	}
	if(m_lsnfd != -1){
		close(m_lsnfd);
	}
	ALOGV("FIMTunerServer::%s() end\n", __func__);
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
void FIMTunerServer::startNotificationsThread()
{
	ALOGV("FIMTunerServer::%s() start\n", __func__);
	m_stopfd = eventfd(0, 0);
	if (m_stopfd != -1) {
		m_thread.reset(new std::thread(std::bind(&FIMTunerServer::notificationThreadFunction, this)));
	}
	ALOGV("FIMTunerServer::%s() end\n", __func__);
}

// ***************************************************************************
// @~english
// Stop received thread<br>
// @brief		Stop received thread
// @param		void
// @return		void
// @~japanese
// 受信スレッド停止処理<br>
// @brief		受信スレッド停止処理
// @param		void
// @return		void
// @~
void FIMTunerServer::stopNotificationsThread()
{
	ALOGV("FIMTunerServer::%s() start\n", __func__);
	if (m_stopfd != -1) {
		uint64_t stopFlag = 1U;
		ssize_t bytes_written = write(m_stopfd, &stopFlag, sizeof(uint64_t));
		if( bytes_written <= 0 ){
			ALOGV("FIMTunerServer::%s() buffer write error length[%zd] errno[%d]\n", __func__, bytes_written, errno);
		}
	}
	if (m_thread && m_thread->joinable()) {
		m_thread->join();
	}
	if (m_stopfd != -1) {
		close(m_stopfd);
	}
	ALOGV("FIMTunerServer::%s() end\n", __func__);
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
void FIMTunerServer::notificationThreadFunction()
{
	uint8_t recvbuf[FIMTunerCommon::C_FIMTUNER_BUFFER_SIZE] = "";
	const int32_t kNumberOfDescriptors = 2;
	const int32_t kInfiniteTimeout = -1;
	
	struct pollfd fds[kNumberOfDescriptors];
	fds[0].events = POLLIN | POLLHUP;
	
	fds[1].fd = m_stopfd;
	fds[1].events = POLLIN;
	
	ALOGV("FIMTunerServer::%s() start\n", __func__);
	
	sockaddr_un	cliaddr;
	while (true) {
		if (fds[1].revents & POLLIN) {
			// stop request
			break;
		}
		
		/* 接続待ち */
		memset(&cliaddr, 0, sizeof(struct sockaddr_un));
		socklen_t addrlen = sizeof(struct sockaddr_un);
		if((m_clifd = accept(m_lsnfd, (struct sockaddr *)&cliaddr, &addrlen)) < 0){
			sleep(1);
			continue;
		}
		fds[0].fd = m_clifd;
		ALOGV("FIMTunerServer::%s() accept!\n", __func__);
		
		while (true) {
			int action = poll(fds, kNumberOfDescriptors, kInfiniteTimeout);
			if (action == -1) {
				continue;
			}
			
			if (fds[0].revents & POLLIN) {
				memset(recvbuf, 0, FIMTunerCommon::C_FIMTUNER_BUFFER_SIZE);
				ssize_t length = read(m_clifd, recvbuf, sizeof(recvbuf));
				if(length > 0){
					purseCommand(recvbuf, static_cast<size_t>(length));
				}else{
					ALOGV("FIMTunerServer::%s() buffer read error length[%zd] errno[%d]\n", __func__, length, errno);
					/* 再接続待ちへ */
					break;
				}
			}
			
			if (fds[1].revents & POLLIN) {
				// stop request
				break;
			}
			
			/* 切断検知 */
			if (fds[0].revents & POLLHUP) {
				ALOGV("FIMTunerServer::%s() disconnect\n", __func__);
				/* 再接続待ちへ */
				break;
			}
		}
	}
	
	ALOGV("FIMTunerServer::%s() end\n", __func__);

	return;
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

void FIMTunerServer::purseCommand(const uint8_t* recvbuf, size_t length)
{
	ALOGV("FIMTunerServer::%s() start length=%zu\n", __func__, length);
	
	uint32_t pos = 0U;
	while(length > pos){
		if(FIMTunerCommon::C_FIMTUNER_CMD_HEADER_SIZE > (length - pos)){
			ALOGV("FIMTunerServer::%s() header length error\n", __func__);
			break;
		}

		uint8_t cmd = recvbuf[pos];
		uint8_t subCmd = recvbuf[pos + 1U];
		size_t datalen = static_cast<size_t>(static_cast<uint16_t>(recvbuf[pos + 2U] << 8U) | recvbuf[pos + 3U]);
		pos += FIMTunerCommon::C_FIMTUNER_CMD_HEADER_SIZE;
		
		if(datalen > static_cast<size_t>(length - pos)){
			ALOGV("FIMTunerServer::%s() data length error datalen[%zu]\n", __func__, datalen);
			break;
		}

		// tuning request
		if ((FIMTunerCommon::C_FIM_CMD_TUNE_GRP == cmd) && (FIMTunerCommon::C_FIM_SUB_CMD_TUNE_TUNING_REQ == subCmd)) {
			analysisTuningRequest(&recvbuf[pos], datalen);

		// receptionQuality request
		} else if ((FIMTunerCommon::C_FIM_CMD_OTHER_GRP == cmd) && (FIMTunerCommon::C_FIM_SUB_CMD_TUNE_RECEPTIONQUALITY_REQ == subCmd)) {
			analysisReceptionQualityRequest(&recvbuf[pos], datalen);

		// changemode request
		} else if ((FIMTunerCommon::C_FIM_CMD_OTHER_GRP == cmd) && (FIMTunerCommon::C_FIM_SUB_CMD_CHANGE_FIMMODE_REQ == subCmd)) {
			analysisChangeFIMModeRequest(&recvbuf[pos], datalen);

		} else {
			ALOGV("FIMTunerServer::%s() invalid cmd[0x%x] subCmd[0x%x]\n", __func__, cmd, subCmd);
		}
		pos += datalen;
	}
	ALOGV("FIMTunerServer::%s() end\n", __func__);
}

// ***************************************************************************
// @~english
// Tuning request command send processing<br>
// @brief		Tuning request command send processing
// @param		[in]	recvbuf tuning request parameter data
// @param		[in]	length recvbuf tuning request parameter length
// @return		void
// @~japanese
// 選局要求コマンド送信処理<br>
// @brief		選局要求コマンド送信処理
// @param		[in]	recvbuf 選局要求パラメータ部
// @param		[in]	length 選局要求パラメータ部 データ長
// @return		void
// @~

void FIMTunerServer::analysisTuningRequest(const uint8_t* recvbuf, size_t length)
{
	if (4U <= length) {
		uint32_t frequency = static_cast<uint32_t>(recvbuf[0]) << 24U;
		frequency |= static_cast<uint32_t>(recvbuf[1]) << 16U;
		frequency |= static_cast<uint32_t>(recvbuf[2]) << 8U;
		frequency |= static_cast<uint32_t>(recvbuf[3]);

		ALOGV("FIMTunerServer::%s() call onReceiveTuneRequest frequency[%d]\n", __func__,frequency);
		m_listeners->onReceiveTuneRequest(frequency);
	}

	return;
}

// ***************************************************************************
// @~english
// ReceptionQuality request command send processing<br>
// @brief		ReceptionQuality request command send processing
// @param		[in]	recvbuf ReceptionQuality request parameter data
// @param		[in]	length recvbuf ReceptionQuality request parameter length
// @return		void
// @~japanese
// 受信品質要求コマンド送信処理<br>
// @brief		受信品質要求コマンド送信処理
// @param		[in]	recvbuf 受信品質要求パラメータ部
// @param		[in]	length 受信品質要求パラメータ部 データ長
// @return		void
// @~
void FIMTunerServer::analysisReceptionQualityRequest(const uint8_t* recvbuf, size_t length)
{
	if(recvbuf){
	}
	if(length){
	}
	ALOGV("FIMTunerServer::%s() call onReceiveReceptionQualityRequest\n", __func__);
	m_listeners->onReceiveReceptionQualityRequest();

	return;
}

// ***************************************************************************
// @~english
// ChangeFIMMode request command send processing<br>
// @brief		ChangeFIMMode request command send processing
// @param		[in]	recvbuf ChangeFIMMode request parameter data
// @param		[in]	length recvbuf ChangeFIMMode request parameter length
// @return		void
// @~japanese
// FIMMode変更要求コマンド送信処理<br>
// @brief		FIMMode変更要求コマンド送信処理
// @param		[in]	recvbuf FIMMode変更要求パラメータ部
// @param		[in]	length FIMMode変更要求パラメータ部 データ長
// @return		void
// @~
void FIMTunerServer::analysisChangeFIMModeRequest(const uint8_t* recvbuf, size_t length)
{
	if (1U <= length) {
		const FIMTunerCommon::E_FIM_MODE mode = static_cast<FIMTunerCommon::E_FIM_MODE>(recvbuf[0]);
		ALOGV("FIMTunerServer::%s() call onReceiveChangeFIMModeRequest mode[%d]\n", __func__, mode);
		m_listeners->onReceiveChangeFIMModeRequest(mode);
	}
	return;
}

// ***************************************************************************
// @~english
// Register listener<br>
// @brief		Register listener
// @param		[in]	listener FIMTunerServerListener
// @return		void
// @~japanese
// リスナー登録処理<br>
// @brief		リスナー登録処理
// @param		[in]	listener FIMTunerServerListenerポインタ
// @return		void
// @~
void FIMTunerServer::subscribeServer(FIMTunerServerListener* listener)
{
	ALOGV("FIMTunerServer::%s() start\n", __func__);

	m_listeners = listener;
}


// ***************************************************************************
// @~english
// Tuning response send processing<br>
// @brief		Tuning response send processing
// @param		[in]	result tuing result
// @param		[in]	frequency tuing frequency
// @return		void
// @~japanese
// 選局応答送信処理<br>
// @brief		選局応答送信処理
// @param		[in]	result 選局結果
// @param		[in]	frequency 選局先周波数
// @return		void
// @~
void FIMTunerServer::tuneReply(const FIMTunerCommon::E_FIM_RESULT result, const uint32_t frequency)
{
	ALOGV("FIMTunerServer::%s() start result[%d] frequency[%d]\n", __func__, result, frequency);
#if defined(INTGTEST_BROADCASTRADIO_MELCO_HAC_2X)
	printf("FIMTunerServer::%s() start result[%d] frequency[%d]\n", __func__, result, frequency);
#endif // defined(INTGTEST_BROADCASTRADIO_MELCO_HAC_2X)

	std::vector<uint8_t> data;
	size_t pos = 0U;
	data.resize(9);
	data[pos++] = FIMTunerCommon::C_FIM_CMD_TUNE_GRP;
	data[pos++] = FIMTunerCommon::C_FIM_SUB_CMD_TUNE_TUNING_RES;
	data[pos++] = 0x00U;
	data[pos++] = 0x05U;
	data[pos++] = result;
	data[pos++] = static_cast<uint8_t>((frequency & 0xFF000000U)>> 24U);
	data[pos++] = static_cast<uint8_t>((frequency & 0x00FF0000U)>> 16U);
	data[pos++] = static_cast<uint8_t>((frequency & 0x0000FF00U)>> 8U);
	data[pos++] = static_cast<uint8_t>(frequency & 0x000000FFU);
		
	if (m_clifd != -1) {
		ssize_t bytes_written = write(m_clifd, &data[0], data.size());
		if( bytes_written <= 0 ){
			ALOGV("FIMTunerServer::%s() buffer write error length[%zd] errno[%d]\n", __func__, bytes_written, errno);
		}
	}else{
		ALOGV("FIMTunerServer::%s() send error m_clifd[%d]\n", __func__, m_clifd);
	}
	ALOGV("FIMTunerServer::%s() end\n", __func__);
	return;
}

// ***************************************************************************
// @~english
// ReceptionQuality request send processing<br>
// @brief		ReceptionQuality request send processing
// @param		[in]	result reception quality result
// @param		[in]	rssi_fore reception rssi
// @param		[in]	rssi_offset_fore offset rssi
// @param		[in]	ber_fore reception MSC BER
// @param		[in]	frequency_fore tuing frequency
// @param		[in]	rssi_back reception rssi
// @param		[in]	rssi_offset_back offset rssi
// @param		[in]	ber_back reception MSC BER
// @param		[in]	frequency_back tuing frequency
// @return		void
// @~japanese
// 受信状態取得要求送信処理<br>
// @brief		受信状態取得要求送信処理
// @param		[in]	result 受信品質取得結果
// @param		[in]	rssi_fore 受信電界強度
// @param		[in]	rssi_offset_fore  rssiーAntenna Amplifier特性分Offse
// @param		[in]	ber_fore 受信MSC BER
// @param		[in]	frequency_fore 選局中周波数
// @param		[in]	rssi_back 受信電界強度
// @param		[in]	rssi_offset_back  rssiーAntenna Amplifier特性分Offse
// @param		[in]	ber_back 受信MSC BER
// @param		[in]	frequency_back 選局中周波数
// @return		void
// @~
void FIMTunerServer::receptionQualityReply(const FIMTunerCommon::E_FIM_RESULT result,
		int16_t rssi_fore, int16_t rssi_offset_fore, float ber_fore, const uint32_t frequency_fore,
		int16_t rssi_back, int16_t rssi_offset_back, float ber_back, const uint32_t frequency_back)
{
	ALOGV("FIMTunerServer::%s() start\n", __func__);

	// ForeGroundTuner
	std::vector<uint8_t> u8TmpRssiFore;
	u8TmpRssiFore.clear();
	u8TmpRssiFore.resize(2);
	uint8_t* valRssiForePtr = reinterpret_cast<uint8_t*>(&rssi_fore);
	for(size_t i = 0U;i < sizeof(int16_t); i++){
		u8TmpRssiFore[i] = valRssiForePtr[i];
	}
	std::vector<uint8_t> u8TmpRssiOffsetFore;
	u8TmpRssiOffsetFore.clear();
	u8TmpRssiOffsetFore.resize(2);
	uint8_t* valRssiOffsetForePtr = reinterpret_cast<uint8_t*>(&rssi_offset_fore);
	for(size_t i = 0U;i < sizeof(int16_t); i++){
		u8TmpRssiOffsetFore[i] = valRssiOffsetForePtr[i];
	}
	std::vector<uint8_t> u8TmpBerFore;
	u8TmpBerFore.clear();
	u8TmpBerFore.resize(4);
	uint8_t* valBerForePtr = reinterpret_cast<uint8_t*>(&ber_fore);
	for(size_t i = 0U;i < sizeof(float); i++){
		u8TmpBerFore[i] = valBerForePtr[i];
	}

	// BackGroundTuner
	std::vector<uint8_t> u8TmpRssiBack;
	u8TmpRssiBack.clear();
	u8TmpRssiBack.resize(2);
	uint8_t* valRssiBackPtr = reinterpret_cast<uint8_t*>(&rssi_back);
	for(size_t i = 0U;i < sizeof(int16_t); i++){
		u8TmpRssiBack[i] = valRssiBackPtr[i];
	}
	std::vector<uint8_t> u8TmpRssiOffsetBack;
	u8TmpRssiOffsetBack.clear();
	u8TmpRssiOffsetBack.resize(2);
	uint8_t* valRssiOffsetBackPtr = reinterpret_cast<uint8_t*>(&rssi_offset_back);
	for(size_t i = 0U;i < sizeof(int16_t); i++){
		u8TmpRssiOffsetBack[i] = valRssiOffsetBackPtr[i];
	}
	std::vector<uint8_t> u8TmpBerBack;
	u8TmpBerBack.clear();
	u8TmpBerBack.resize(4);
	uint8_t* valBerBackPtr = reinterpret_cast<uint8_t*>(&ber_back);
	for(size_t i = 0U;i < sizeof(float); i++){
		u8TmpBerBack[i] = valBerBackPtr[i];
	}

	std::vector<uint8_t> data;
	size_t pos = 0U;

#ifdef FIM_NEW_INTERFACE
	data.resize(29);
	data[pos++] = FIMTunerCommon::C_FIM_CMD_OTHER_GRP;
	data[pos++] = FIMTunerCommon::C_FIM_SUB_CMD_TUNE_RECEPTIONQUALITY_RES;
	data[pos++] = 0x00U;
	data[pos++] = 0x19U; // datalength1(29-4=25 > 0x19U)
	data[pos++] = result;
	data[pos++] = u8TmpRssiFore[0];
	data[pos++] = u8TmpRssiFore[1];
	data[pos++] = u8TmpRssiOffsetFore[0];
	data[pos++] = u8TmpRssiOffsetFore[1];
	data[pos++] = u8TmpBerFore[0];
	data[pos++] = u8TmpBerFore[1];
	data[pos++] = u8TmpBerFore[2];
	data[pos++] = u8TmpBerFore[3];
	data[pos++] = static_cast<uint8_t>((frequency_fore & 0xFF000000U)>> 24U);
	data[pos++] = static_cast<uint8_t>((frequency_fore & 0x00FF0000U)>> 16U);
	data[pos++] = static_cast<uint8_t>((frequency_fore & 0x0000FF00U)>> 8U);
	data[pos++] = static_cast<uint8_t>(frequency_fore & 0x000000FFU);
	data[pos++] = u8TmpRssiBack[0];
	data[pos++] = u8TmpRssiBack[1];
	data[pos++] = u8TmpRssiOffsetBack[0];
	data[pos++] = u8TmpRssiOffsetBack[1];
	data[pos++] = u8TmpBerBack[0];
	data[pos++] = u8TmpBerBack[1];
	data[pos++] = u8TmpBerBack[2];
	data[pos++] = u8TmpBerBack[3];
	data[pos++] = static_cast<uint8_t>((frequency_back & 0xFF000000U)>> 24U);
	data[pos++] = static_cast<uint8_t>((frequency_back & 0x00FF0000U)>> 16U);
	data[pos++] = static_cast<uint8_t>((frequency_back & 0x0000FF00U)>> 8U);
	data[pos++] = static_cast<uint8_t>(frequency_back & 0x000000FFU);
#else
	data.resize(17);
	data[pos++] = FIMTunerCommon::C_FIM_CMD_OTHER_GRP;
	data[pos++] = FIMTunerCommon::C_FIM_SUB_CMD_TUNE_RECEPTIONQUALITY_RES;
	data[pos++] = 0x00U;
	data[pos++] = 0x0DU; // datalength1(17-4=13 > 0x0DU)
	data[pos++] = result;
	data[pos++] = u8TmpRssiFore[0];
	data[pos++] = u8TmpRssiFore[1];
	data[pos++] = u8TmpRssiOffsetFore[0];
	data[pos++] = u8TmpRssiOffsetFore[1];
	data[pos++] = u8TmpBerFore[0];
	data[pos++] = u8TmpBerFore[1];
	data[pos++] = u8TmpBerFore[2];
	data[pos++] = u8TmpBerFore[3];
	data[pos++] = static_cast<uint8_t>((frequency_fore & 0xFF000000U)>> 24U);
	data[pos++] = static_cast<uint8_t>((frequency_fore & 0x00FF0000U)>> 16U);
	data[pos++] = static_cast<uint8_t>((frequency_fore & 0x0000FF00U)>> 8U);
	data[pos++] = static_cast<uint8_t>(frequency_fore & 0x000000FFU);
	(void)frequency_back;
#endif //FIM_NEW_INTERFACE

	if (m_clifd != -1) {
		ssize_t bytes_written = write(m_clifd, &data[0], data.size());
		if( bytes_written <= 0 ){
			ALOGV("FIMTunerServer::%s() buffer write error length[%zd] errno[%d]\n", __func__, bytes_written, errno);
			return;
		}
	}else{
		ALOGV("FIMTunerServer::%s() send error m_clifd[%d]\n", __func__, m_clifd);
		return;
	}
	ALOGV("FIMTunerServer::%s() end\n", __func__);
	return;
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace melco
}  // namespace broadcastradio
}  // namespace hardware
}  // namespace android
