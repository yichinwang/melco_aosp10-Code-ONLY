///
/// @file		RadioAudioBridge.cpp
/// @brief		RadioAudioBridge class source file
/// @author		K.Nagaoka
/// @date		2021/02/23
/// @version	(version, date, revision author, revision content)
/// @version	0.00,	2021/02/23,	K.Nagaoka,	Initial version
/// @internal
/// COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
///

// ***************************************************************************
// Include definition
// ***************************************************************************

#include "RadioAudioBridge.h"

#define LOG_TAG "RadioAudioBridge"
#define LOG_NDEBUG 0

#include <log/log.h>

// ***************************************************************************
// Macro definition
// ***************************************************************************

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace nativeservice {
namespace broadcastRadioAudio {
namespace broadcastRadioAudioDaemon {
namespace V1_0 {
namespace implementation {

// ***************************************************************************
// Constant declaration
// ***************************************************************************

// ***************************************************************************
// Public member function definition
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
RadioAudioBridge::RadioAudioBridge()
	: m_AudioBridgeState(C_AUDIOBRIDGE_STATE_NOTINITIALIZE)
	, m_NumOfFrame(0U)
	, m_FrameSize(0U)
	, m_BufferSize(0U)
	, m_SmFrontFd(-1)
	, m_SmRearFd(-1)
	, m_SmDataFd(-1)
	, m_pFrontIndex(nullptr)
	, m_pRearIndex(nullptr)
	, m_pData(nullptr)
	, m_pfifo(nullptr)
	, m_preader(nullptr)
	, m_builder(nullptr)
	, m_aaudio_stream(nullptr)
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
RadioAudioBridge::~RadioAudioBridge()
{
}

// ***************************************************************************
// @~english
// Create sharedMemory and audio fifo<br>
// @brief		Create sharedMemory and audio fifo
// @param		[in] numOfFrame : frame num
// @param		[in] frameSize : frame size
// @~japanese
// 共有メモリ生成、FIFO生成<br>
// @brief		共有メモリ生成、FIFO生成
// @param		[in] numOfFrame : フレーム数
// @param		[in] frameSize : フレームサイズ
// @~
void RadioAudioBridge::audioBridgeInitialize(int32_t numOfFrame, int32_t frameSize)
{
	ALOGV("%s numOfFrame[%d] frameSize[%d]\n", __func__, numOfFrame, frameSize);

	m_NumOfFrame = numOfFrame;
	m_FrameSize = frameSize;
	if ((m_NumOfFrame * m_FrameSize) <= INT32_MAX) {
		m_BufferSize = m_NumOfFrame * m_FrameSize;
	} else {
		m_BufferSize = INT32_MAX;
	}

	// Create Shmem "front"
	m_SmFrontFd = ashmem_create_region("front", sizeof(audio_utils_fifo_index));
	ALOGV("%s frontFd=%d\n", __func__, m_SmFrontFd);

	// Create shmem "rear"
	m_SmRearFd = ashmem_create_region("rear", sizeof(audio_utils_fifo_index));
	ALOGV("%s rearFd=%d\n", __func__, m_SmRearFd);

	// Create shmem "data"
	m_SmDataFd = ashmem_create_region("buffer", m_BufferSize);
	ALOGV("%s dataFd=%d\n", __func__, m_SmDataFd);

	// mmap and create fifo index "front"
	m_pFrontIndex = (audio_utils_fifo_index *) mmap(NULL, sizeof(audio_utils_fifo_index), PROT_READ | PROT_WRITE, MAP_SHARED, m_SmFrontFd, (off_t) 0);
	ALOGV("frontIndex=%p\n", m_pFrontIndex);
	(void) new(m_pFrontIndex) audio_utils_fifo_index();

	// mmap and create fifo index "rear"
	m_pRearIndex = (audio_utils_fifo_index *) mmap(NULL, sizeof(audio_utils_fifo_index), PROT_READ | PROT_WRITE, MAP_SHARED, m_SmRearFd, (off_t) 0);
	ALOGV("rearIndex=%p\n", m_pRearIndex);
	(void) new(m_pRearIndex) audio_utils_fifo_index();

	// mmap "data"
	m_pData = (int16_t *) mmap(NULL, m_BufferSize, PROT_READ | PROT_WRITE, MAP_SHARED, m_SmDataFd, (off_t) 0);
	ALOGV("data=%p\n", m_pData);
	memset(m_pData, 0, m_BufferSize);

	// Setup audio fifo
	m_pfifo = new audio_utils_fifo(m_NumOfFrame, m_FrameSize, m_pData, *m_pRearIndex, m_pFrontIndex);
	m_preader = new audio_utils_fifo_reader(*m_pfifo);

	// update state to C_AUDIOBRIDGE_STATE_INITIALIZED
	ALOGV("%s update state [%d] -> [%d]\n", __func__, m_AudioBridgeState, C_AUDIOBRIDGE_STATE_INITIALIZED);
	m_AudioBridgeState = C_AUDIOBRIDGE_STATE_INITIALIZED;

	return;
}

// ***************************************************************************
// @~english
// Delete sharedMemory and audio fifo<br>
// @brief		Delete sharedMemory and audio fifo
// @~japanese
// 共有メモリ破棄、FIFO破棄<br>
// @brief		共有メモリ破棄、FIFO破棄
// @~
void RadioAudioBridge::audioBridgeDeInitialize()
{
	ALOGV("%s \n", __func__);

	m_pFrontIndex->~audio_utils_fifo_index();
	m_pRearIndex->~audio_utils_fifo_index();
	
	delete m_pfifo;
	delete m_preader;
	
	munmap(m_pFrontIndex, sizeof(audio_utils_fifo_index));
	munmap(m_pRearIndex, sizeof(audio_utils_fifo_index));
	munmap(m_pData, m_BufferSize);
	
	(void) close(m_SmFrontFd);
	(void) close(m_SmRearFd);
	(void) close(m_SmDataFd);	

	// update state to C_AUDIOBRIDGE_STATE_INITIALIZED
	ALOGV("%s update state [%d] -> [%d]\n", __func__, m_AudioBridgeState, C_AUDIOBRIDGE_STATE_NOTINITIALIZE);
	m_AudioBridgeState = C_AUDIOBRIDGE_STATE_NOTINITIALIZE;


}

// ***************************************************************************
// @~english
// Get handle of sharedMemry<br>
// @brief		Get handle of sharedMemry
// @param		[in] type : type of sharedMemory
// @return		int : handle of sharedMemry
// @~japanese
// 共有メモリハンドル取得<br>
// @brief		共有メモリハンドル取得
// @param		[in] type : 共有メモリ種別
// @return		int : 共有メモリハンドル
// @~
int RadioAudioBridge::getAudioBridgeHandle(int32_t type)
{
	int	targetFd = -1;

	if (type == C_SHAREDMEMORY_TYPE_FRONT) {
		targetFd = m_SmFrontFd;
	} else if (type == C_SHAREDMEMORY_TYPE_REAR) {
		targetFd = m_SmRearFd;
	} else if (type == C_SHAREDMEMORY_TYPE_DATA) {
		targetFd = m_SmDataFd;
	} else {
		// nop
	}

	return targetFd;
}

// ***************************************************************************
// @~english
// Open audio output module<br>
// @brief		Open audio output module
// @param		[in] format : Audioformat
// @param		[in] samplingRate : SamplingRate
// @param		[in] channelCount : Channel count
// @~japanese
// オーディオ出力モジュールオープン処理<br>
// @brief		オーディオ出力モジュールオープン処理
// @param		[in] format : Audioformat
// @param		[in] samplingRate : SamplingRate
// @param		[in] channelCount : Channel count
// @~
void RadioAudioBridge::openAudioBridgeOutputModule(e_AudioFormat format, int32_t samplingRate, int32_t channelCount)
{
	ALOGV("%s start\n", __func__);

	aaudio_result_t result;
	aaudio_format_t aaudioFormat = AAUDIO_FORMAT_PCM_I16;

	result = AAudio_createStreamBuilder(&m_builder);
	if(AAUDIO_OK != result)
	{
		ALOGV("RadioAudioBridge::%s() AAudio_createStreamBuilder error = %d\n", __func__, result);
		return;
	}

	if (format == e_AudioFormat::E_ME_FORMAT_S16LE) {
		aaudioFormat = AAUDIO_FORMAT_PCM_I16;
	}
	
	AAudioStreamBuilder_setSharingMode(m_builder, AAUDIO_SHARING_MODE_SHARED);
	AAudioStreamBuilder_setSampleRate(m_builder, samplingRate);
	AAudioStreamBuilder_setChannelCount(m_builder, channelCount);
	AAudioStreamBuilder_setFormat(m_builder, aaudioFormat);

	AAudioStreamBuilder_openStream(m_builder, &m_aaudio_stream);
	if(AAUDIO_OK != result)
	{
		ALOGV("RadioAudioBridge::%s() AAudioStreamBuilder_openStream error = %d\n", __func__, result);
		return;
	}

	result = AAudioStream_setBufferSizeInFrames(m_aaudio_stream, C_AUDIO_BUFFER_SAMPLE * C_AUDIO_BUFFER_NUM);
	if((C_AUDIO_BUFFER_SAMPLE * C_AUDIO_BUFFER_NUM) != result)
	{
		ALOGV("AudioBridgeAAudio::open() AAudioStream_setBufferSizeInFrames error = %d\n", result);
		return;
	}

	return;
}

// ***************************************************************************
// @~english
// Close audio output module<br>
// @brief		Close audio output module
// @~japanese
// オーディオ出力モジュールクローズ処理<br>
// @brief		オーディオ出力モジュールクローズ処理
// @~
void RadioAudioBridge::closeAudioBridgeOutputModule()
{
	ALOGV("RadioAudioBridge::%s():\n", __func__);

	aaudio_result_t result;

	result = AAudioStream_close(m_aaudio_stream);
	if (result != AAUDIO_OK)
	{
		ALOGV("RadioAudioBridge::%s() AAudioStream_close error = %d\n", __func__, result);
	}

	result = AAudioStreamBuilder_delete(m_builder);
	if (result != AAUDIO_OK)
	{
		ALOGV("RadioAudioBridge::%s() AAudioStreamBuilder_delete error = %d\n", __func__, result);
	}

	return;

}

// ***************************************************************************
// @~english
// Start audio output<br>
// @brief		Start audio output
// @~japanese
// オーディオ出力開始処理<br>
// @brief		オーディオ出力開始処理
// @~
void RadioAudioBridge::startAudioBridgeOutput()
{
	ALOGV("RadioAudioBridge::%s():\n", __func__);

	aaudio_result_t result;

	result = AAudioStream_requestStart(m_aaudio_stream);
	if(result != AAUDIO_OK)
	{
		ALOGV("RadioAudioBridge::%s() AAudioStream_requestStart error = %d\n", __func__, result);
		return;
	}
	startAudioReceiveThread();

	return;
}

// ***************************************************************************
// @~english
// Start audio received thread<br>
// @brief		Start audio received thread
// @note		
// @~japanese
// Audio受信スレッド起動処理<br>
// @brief		Audio受信スレッド起動処理
// @note		
// @~
void RadioAudioBridge::startAudioReceiveThread()
{
	ALOGV("RadioAudioBridge::%s():\n", __func__);

	// update state to C_AUDIOBRIDGE_STATE_INITIALIZED
	ALOGV("%s update state [%d] -> [%d]\n", __func__, m_AudioBridgeState, C_AUDIOBRIDGE_STATE_STARTED);
	m_AudioBridgeState = C_AUDIOBRIDGE_STATE_STARTED;

	m_thread.reset(new std::thread(std::bind(&RadioAudioBridge::AudioReceiveThreadFunction, this)));
}

// ***************************************************************************
// @~english
// Receive and output audio<br>
// @brief		Receive and output audio
// @note		
// @~japanese
// Audio読み出し、出力処理<br>
// @brief		Audio読み出し、出力処理
// @note		
// @~
void RadioAudioBridge::AudioReceiveThreadFunction()
{
	aaudio_result_t result;
	ssize_t actual;
	struct timespec timeout = {
		.tv_sec = 0,
		.tv_nsec = 100000000
	};
	
	while(1){
		actual = m_preader->read(m_audiobuffer, C_AUDIO_BUFFER_SIZE/2, &timeout);
		if( actual >0 ){
#if 0
			static int debugcnt = 0;
			unsigned char *p_rd = (unsigned char *)m_audiobuffer;
			if( debugcnt < 300 ){
				debugcnt++;
				ALOGV("%s read %02X %02X %02X %02X %02X %02X %02X %02X %02X %02X %02X %02X %02X %02X %02X %02X \n", __func__,
					p_rd[0], p_rd[1], p_rd[2], p_rd[3], p_rd[4], p_rd[5], p_rd[6], p_rd[7],
					p_rd[8], p_rd[9], p_rd[10], p_rd[11], p_rd[12], p_rd[13], p_rd[14], p_rd[15]);
			}
#endif
			result = AAudioStream_write(m_aaudio_stream, m_audiobuffer, actual, C_AAUDIO_TIMEOUT_NANOSEC);
			if(result < 0){
				ALOGV("%s AAudioStream_write error = result = %d\n", __func__, result);
			}
		}
		else{
			if( actual == -ETIMEDOUT ){
				ALOGV("%s read timed out\n", __func__);
			}
			else{
				ALOGV("%s read unexpected actual = %zd\n", __func__, actual);
			}
		}
		
		if(m_AudioBridgeState != C_AUDIOBRIDGE_STATE_STARTED) {
			break;
		}
		
	}

	return;
}

// ***************************************************************************
// @~english
// Stop audio output<br>
// @brief		Stop audio output
// @~japanese
// オーディオ出力停止処理<br>
// @brief		オーディオ出力停止処理
// @~
void RadioAudioBridge::stopAudioBridgeOutput()
{
	ALOGV("RadioAudioBridge::%s():\n", __func__);

	aaudio_result_t result;

	stopAudioReceiveThread();

	m_preader->flush();

	result = AAudioStream_requestStop(m_aaudio_stream);
	if (result != AAUDIO_OK)
	{
		ALOGV("RadioAudioBridge::%s() AAudioStream_requestStop error = %d\n", __func__, result);
		return;
	}

	return;
}

// ***************************************************************************
// @~english
// Stop audio received thread<br>
// @brief		Stop audio received thread
// @~japanese
// Audio受信スレッド停止処理<br>
// @brief		Audio受信スレッド停止処理
// @~
void RadioAudioBridge::stopAudioReceiveThread()
{
	ALOGV("RadioAudioBridge::%s():\n", __func__);

	// update state to C_AUDIOBRIDGE_STATE_INITIALIZED
	ALOGV("%s update state [%d] -> [%d]\n", __func__, m_AudioBridgeState, C_AUDIOBRIDGE_STATE_STOPPED);
	m_AudioBridgeState = C_AUDIOBRIDGE_STATE_STOPPED;

	if (m_thread && m_thread->joinable()) {
		m_thread->join();
	}
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace broadcastRadioAudioDaemon
}  // namespace broadcastRadioAudio
}  // namespace nativeservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
