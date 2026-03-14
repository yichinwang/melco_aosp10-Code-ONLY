///
/// @file		FMStreamBridge.cpp
/// @brief		FMStreamBridge class source file
/// @author		S.Kameo
/// @date		2021/07/29
/// @version	(version, date, revision author, revision content)
/// @version	0.00,	2021/07/29,	S.Kameo,	Initial version
/// @internal
/// COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
///

// ***************************************************************************
// Include definition
// ***************************************************************************
#include <sys/prctl.h>
#include <sys/time.h>
#include <sys/resource.h>

#define LOG_TAG "FMStreamBridge"
#define LOG_NDEBUG 1

#include <log/log.h>
#include "FMStreamBridge.h"

// ***************************************************************************
// Macro definition
// ***************************************************************************
//#define FMPCM_FILE_DUMP 1

namespace com {
namespace mitsubishielectric {
namespace RadioAudio {
namespace RadioAudioDaemon {
namespace V1_0 {

using namespace android;

android::sp<AudioRecord>	FMStreamBridge::mAudioRecord = nullptr;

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
FMStreamBridge::FMStreamBridge()
	: m_FMStreamBridgeState(C_STATE_NOTINITIALIZE)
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
	, m_ReadSize(C_AUDIO_BUFFER_SIZE)
	, m_tempReadSize(C_AUDIO_BUFFER_SIZE)
	, m_IsReady(false)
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
FMStreamBridge::~FMStreamBridge()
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
void FMStreamBridge::Initialize(int32_t numOfFrame, int32_t frameSize)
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
	
	m_pFrontIndex = (audio_utils_fifo_index *) mmap(NULL, sizeof(audio_utils_fifo_index), PROT_READ | PROT_WRITE, MAP_SHARED, m_SmFrontFd, (off_t) 0);
	ALOGV("Lib frontIndex=%p\n", m_pFrontIndex);

	// Create shmem "rear"
	m_SmRearFd = ashmem_create_region("rear", sizeof(audio_utils_fifo_index));
	ALOGV("%s rearFd=%d\n", __func__, m_SmRearFd);
	
	m_pRearIndex = (audio_utils_fifo_index *) mmap(NULL,  sizeof(audio_utils_fifo_index), PROT_READ | PROT_WRITE, MAP_SHARED, m_SmRearFd, (off_t) 0);
	ALOGV("Lib rearIndex=%p\n", m_pRearIndex);

	// Create shmem "data"
	m_SmDataFd = ashmem_create_region("buffer", m_BufferSize);
	ALOGV("%s dataFd=%d\n", __func__, m_SmDataFd);
	
	m_pData = (int16_t *) mmap(NULL, m_BufferSize, PROT_READ | PROT_WRITE, MAP_SHARED, m_SmDataFd, (off_t) 0);
	ALOGV("Lib data=%p\n", m_pData);

	// SetUp Writer
	m_pfifo = new audio_utils_fifo(m_NumOfFrame, m_FrameSize, m_pData, *m_pRearIndex, m_pFrontIndex);
	m_pwriter = new audio_utils_fifo_writer(*m_pfifo);

	// update state to C_STATE_INITIALIZED
	ALOGV("%s update state [%d] -> [%d]\n", __func__, m_FMStreamBridgeState, C_STATE_INITIALIZED);
	m_FMStreamBridgeState = C_STATE_INITIALIZED;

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
void FMStreamBridge::DeInitialize()
{
	ALOGV("%s \n", __func__);

	m_pFrontIndex->~audio_utils_fifo_index();
	m_pRearIndex->~audio_utils_fifo_index();
	
	delete m_pfifo;
	delete m_pwriter;
	
	munmap(m_pFrontIndex, sizeof(audio_utils_fifo_index));
	munmap(m_pRearIndex, sizeof(audio_utils_fifo_index));
	munmap(m_pData, m_BufferSize);
	
	(void) close(m_SmFrontFd);
	(void) close(m_SmRearFd);
	(void) close(m_SmDataFd);	

	// update state to C_STATE_INITIALIZED
	ALOGV("%s update state [%d] -> [%d]\n", __func__, m_FMStreamBridgeState, C_STATE_NOTINITIALIZE);
	m_FMStreamBridgeState = C_STATE_NOTINITIALIZE;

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
int FMStreamBridge::getFMStreamBridgeHandle(int32_t type)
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
// Open audio input module<br>
// @brief		Open audio input module
// @param		[in] format : Audioformat
// @param		[in] samplingRate : SamplingRate
// @param		[in] channelCount : Channel count
// @~japanese
// オーディオ入力モジュールオープン処理<br>
// @brief		オーディオ入力モジュールオープン処理
// @param		[in] format : Audioformat
// @param		[in] samplingRate : SamplingRate
// @param		[in] channelCount : Channel count
// @~
int FMStreamBridge::openStreamInputModule(e_AudioFormat format, int32_t samplingRate, int32_t channelCount)
{
	ALOGV("%s start Open AudioRecord\n", __func__);
	
	const char MODULE_NAME[] = "com.mitsubishielectric.RadioAudio.RadioAudioDaemon@1.0-impl";
	
	mAudioRecord = new AudioRecord(String16(MODULE_NAME));
	
	mAudioRecord->set(AUDIO_SOURCE_DEFAULT,
           samplingRate,
           (audio_format_t)format,
           AUDIO_CHANNEL_IN_STEREO,
           channelCount,
           nullptr,
           nullptr,
           0,
           false,
           AUDIO_SESSION_ALLOCATE,
           android::AudioRecord::TRANSFER_DEFAULT,
           AUDIO_INPUT_FLAG_NONE,
           getuid(),
           getpid(),
           NULL,
           AUDIO_PORT_HANDLE_NONE);
	
	int initRet = mAudioRecord->initCheck();
	if (0 == initRet) {
		ALOGV("%s start Open AudioRecord success\n", __func__);
		m_IsReady = true;
		if (nullptr == m_thread.get()) {
			// Create ReceiveThread
			m_thread.reset(new std::thread(std::bind(&FMStreamBridge::FMStreamReadThreadFunction, this)));
		}
	} else {
		ALOGE("%s start Open AudioRecord error initRet(%d)\n", __func__, initRet);
		m_IsReady = false;
	}
	
	return initRet;
}

// ***************************************************************************
// @~english
// Close audio input module<br>
// @brief		Close audio input module
// @~japanese
// オーディオ入力モジュールクローズ処理<br>
// @brief		オーディオ入力モジュールクローズ処理
// @~
void FMStreamBridge::closeStreamInputModule()
{
	ALOGV("%s Close AudioRecord\n", __func__);
	
	m_FMStreamBridgeState = C_STATE_NOTINITIALIZE;
	m_IsReady = false;
	if (nullptr != mAudioRecord.get()) {
		mAudioRecord->stop();
		mAudioRecord.clear();
		mAudioRecord = nullptr;
	}

	return;
}

// ***************************************************************************
// @~english
// Start audio input<br>
// @brief		Start audio input
// @~japanese
// オーディオ入力開始処理<br>
// @brief		オーディオ入力開始処理
// @~
void FMStreamBridge::startStreamInput()
{
	ALOGV("%s Start AudioRecord\n", __func__);
	
	startFMStreamReadThread();

	return;
}

// ***************************************************************************
// @~english
// Start FM stream read thread<br>
// @brief		Start FM stream read thread
// @note		
// @~japanese
// FM stream readスレッド起動処理<br>
// @brief		FM stream readスレッド起動処理
// @note		
// @~
void FMStreamBridge::startFMStreamReadThread()
{
	ALOGV("%s\n", __func__);
	
	if ((true == m_IsReady) && (C_STATE_STARTED != m_FMStreamBridgeState)) {
		mAudioRecord->start(AudioSystem::SYNC_EVENT_NONE, (audio_session_t)0);
		
		// update state to C_STATE_INITIALIZED
		ALOGV("%s update state [%d] -> [%d]\n", __func__, m_FMStreamBridgeState, C_STATE_STARTED);
		m_FMStreamBridgeState = C_STATE_STARTED;
	} else if (false == m_IsReady) {
		ALOGV("%s not opened\n", __func__);
	} else {
		ALOGV("%s already started\n", __func__);
	}
}

// ***************************************************************************
// @~english
// changeReadWriteSize<br>
// @brief		changeReadWriteSize
// @param		[in] frameSize : frameSize
// @~japanese
// Audioデータ読み/書き込みサイズ変更<br>
// @brief		読み書きサイズ変更
// @param		[in] frameSize : frameSize
// @~
void FMStreamBridge::changeReadWriteSize(int32_t frameSize)
{
	ALOGV("FMStreamBridge::%s [%zd]->[%d] \n", __func__, m_ReadSize, frameSize);
	m_tempReadSize = frameSize;
}

// ***************************************************************************
// @~english
// Receive and input FM stream<br>
// @brief		Receive and input FM stream
// @note		
// @~japanese
// FM stream読み出し、入力処理<br>
// @brief		FM stream読み出し、入力処理
// @note		
// @~
void FMStreamBridge::FMStreamReadThreadFunction()
{
	ALOGV("%s\n", __func__);
	
	const int8_t tskName[] = "tFMStreamBridge";
	prctl(PR_SET_NAME, tskName, 0, 0, 0);
	setHighPriority();
	
#ifdef FMPCM_FILE_DUMP
	FILE* fout = fopen("/data/vendor/broadcastradio/FMStreamBridge.bin", "a");
#endif // FMPCM_FILE_DUMP

	//int tester = 0;
	while(1){
		if ((true == m_IsReady) && (C_STATE_STARTED == m_FMStreamBridgeState)) {
			if (m_ReadSize != m_tempReadSize) {
				m_ReadSize = m_tempReadSize;
			}
			ssize_t readSize = mAudioRecord->read(m_streambuffer, m_ReadSize);
			if (0 <= readSize) {
#ifdef FMPCM_FILE_DUMP
				fwrite(m_streambuffer, 1, readSize, fout);
#endif // FMPCM_FILE_DUMP
				//tester++;
				//if (10 == tester) {
					//tester = 0;
					//ALOGV("FMStreamBridgePCM [%02hhX %02hhX %02hhX %02hhX %02hhX %02hhX %02hhX %02hhX %02hhX %02hhX %02hhX %02hhX %02hhX %02hhX %02hhX %02hhX]\n"
					//	, m_streambuffer[0], m_streambuffer[1], m_streambuffer[2], m_streambuffer[3], m_streambuffer[4], m_streambuffer[5], m_streambuffer[6], m_streambuffer[7]
					//	, m_streambuffer[8], m_streambuffer[9], m_streambuffer[10], m_streambuffer[11], m_streambuffer[12], m_streambuffer[13], m_streambuffer[14], m_streambuffer[15]);
				//}
				writeDataToFifo(m_streambuffer, static_cast<int32_t>(readSize));
			} else {
				ALOGV("FMStreamBridge::%s() AudioRecord read error\n", __func__);
			}
		} else {
			usleep(10000);
		}
	}
	
#ifdef FMPCM_FILE_DUMP
	fclose(fout);
#endif // FMPCM_FILE_DUMP

	return;
}

// ***************************************************************************
// @~english
// Write data to fifo<br>
// @brief		Write data to fifo
// @param		[I] buffer buffer address
// @param		[I] numFrames num of frame
// @return		int write size
// @~japanese
// データをFIFOへ書き込む<br>
// @brief		データをFIFOへ書き込む
// @param		[I] buffer buffer address
// @param		[I] numFrames num of frame
// @return		int write size
// @~
int FMStreamBridge::writeDataToFifo(const void *buffer, int32_t numFrames)
{
	ssize_t actual;
	struct timespec timeout = {
		.tv_sec = 1,
		.tv_nsec = 0
	};

	actual = m_pwriter->write(buffer, numFrames, &timeout);
	ALOGV("%s wrote actual = %zd numFrames = %d\n", __func__, actual, numFrames);
	if (actual != numFrames) {
		ALOGV("%s wrote unexpected actual = %zd\n", __func__, actual);
	}

	return actual;
}

// ***************************************************************************
// @~english
// Set thread priority(High)<br>
// @brief		Set thread priority
// @param		void
// @return		void
// @~japanese
// スレッドプライオリティ(High)設定<br>
// @brief		スレッドプライオリティ設定
// @param		void
// @return		void
// @~
void FMStreamBridge::setHighPriority(void) const
{
	// Get thread ID
	pid_t tid = gettid();
	// nice value
	int aiNice = ANDROID_PRIORITY_AUDIO;

	// Set high NICE value(-16 (ANDROID_PRIORITY_AUDIO))
	id_t iTid = static_cast<id_t>(tid);
	if (0 == setpriority(PRIO_PROCESS, iTid, aiNice)) {
		ALOGV("FMStreamBridge::%s Set (TID:%ld Nice:%d)", __func__, static_cast<long>(tid), aiNice);
	} else {
		ALOGV("FMStreamBridge::%s ERROR Set (TID:%ld Nice:%d)", __func__, static_cast<long>(tid), aiNice);
	}
}

// ***************************************************************************
// @~english
// Stop audio input<br>
// @brief		Stop audio input
// @~japanese
// オーディオ入力停止処理<br>
// @brief		オーディオ入力停止処理
// @~
void FMStreamBridge::stopStreamInput()
{
	ALOGV("%s\n", __func__);

	stopFMStreamReadThread();

	return;
}

// ***************************************************************************
// @~english
// Stop FM stream read thread<br>
// @brief		Stop FM stream read thread
// @~japanese
// FM stream readスレッド停止処理<br>
// @brief		FM stream readスレッド停止処理
// @~
void FMStreamBridge::stopFMStreamReadThread()
{
	ALOGV("%s\n", __func__);
	
	if (true == m_IsReady) {
		// update state to C_STATE_INITIALIZED
		ALOGV("%s update state [%d] -> [%d]\n", __func__, m_FMStreamBridgeState, C_STATE_STOPPED);
		m_FMStreamBridgeState = C_STATE_STOPPED;
		
		if (false == mAudioRecord->stopped()) {
			mAudioRecord->stop();
		}
	}
}

// ***************************************************************************
// @~english
// Get AudioRecord<br>
// @brief		Get AudioRecord
// @param		void
// @return		AudioRecord AudioRecord
// @~japanese
// AudioRecord取得<br>
// @brief		AudioRecord取得
// @param		void
// @return		AudioRecord AudioRecord
// @~
sp<AudioRecord>& FMStreamBridge::getAudioRecord()
{
	return mAudioRecord;
}

// ***************************************************************************
// @~english
// Set AudioRecord<br>
// @brief		Set AudioRecord
// @param		[in] ARecord	: AudioRecord
// @return		void
// @~japanese
// AudioRecord設定<br>
// @brief		AudioRecord設定
// @param		[in] ARecord	: AudioRecord
// @return		void
// @~
void FMStreamBridge::setAudioRecord(sp<AudioRecord>& ARecord)
{
	mAudioRecord = ARecord;
}
	
}  // namespace V1_0
}  // namespace RadioAudioDaemon
}  // namespace RadioAudio
}  // namespace mitsubishielectric
}  // namespace com
