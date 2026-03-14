///
/// @file		RadioAudioBridge.cpp
/// @brief		RadioAudioBridge class source file(for AudioTrack)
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
#include <sys/prctl.h>
#include <sys/time.h>
#include <sys/resource.h>

#define LOG_TAG "RadioAudioBridge"
#define LOG_NDEBUG 1

#include <log/log.h>
#include "logdog/RadioHALCyclicLog.h"
#include "logdog/RadioCyclicLog.h"
#include "RadioAudioBridge.h"

// ***************************************************************************
// Macro definition
// ***************************************************************************

namespace com {
namespace mitsubishielectric {
namespace RadioAudio {
namespace RadioAudioDaemon {
namespace V1_0 {

using namespace android;
using namespace com::mitsubishielectric::ahu::nativeservice::broadcastRadioAudio;

// ***************************************************************************
// Static member variables
// ***************************************************************************
android::sp<AudioTrack>		RadioAudioBridge::mAudioTrack = nullptr;
e_AudioFormat 				RadioAudioBridge::m_format = e_AudioFormat::E_ME_FORMAT_S16LE;
int32_t 					RadioAudioBridge::m_samplingRate = 0;
int32_t 					RadioAudioBridge::m_channelCount = 0;
bool 						RadioAudioBridge::m_IsFIFOCompleted = true;
sem_t 						RadioAudioBridge::m_Mutex = {};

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
	, m_numFramesWritten(0U)
	, m_ReadSize(C_AUDIO_BUFFER_SIZE)
	, m_tempReadSize(C_AUDIO_BUFFER_SIZE)
	, m_ReconstructedComplete(true)
	, m_IsLast(false)
	, m_IsWriting(false)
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
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_RADIOAUDIOBRIDGE_INITIALIZE );

	m_NumOfFrame = static_cast<size_t>(numOfFrame);
	m_FrameSize = static_cast<size_t>(frameSize);
	if (m_NumOfFrame <= SIZE_MAX / m_FrameSize) {
		m_BufferSize = m_NumOfFrame * m_FrameSize;
	} else {
		m_BufferSize = SIZE_MAX;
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
	m_pFrontIndex = reinterpret_cast<audio_utils_fifo_index *>(mmap(NULL, sizeof(audio_utils_fifo_index), PROT_READ | PROT_WRITE, MAP_SHARED, m_SmFrontFd, static_cast<off_t>(0)));
    ALOGV("frontIndex=%p\n", m_pFrontIndex);
    (void) new(m_pFrontIndex) audio_utils_fifo_index();

	// mmap and create fifo index "rear"
    m_pRearIndex = reinterpret_cast<audio_utils_fifo_index *>(mmap(NULL, sizeof(audio_utils_fifo_index), PROT_READ | PROT_WRITE, MAP_SHARED, m_SmRearFd,  static_cast<off_t>(0)));
    ALOGV("rearIndex=%p\n", m_pRearIndex);
    (void) new(m_pRearIndex) audio_utils_fifo_index();

	// mmap "data"
	m_pData = reinterpret_cast<int16_t *>(mmap(NULL, m_BufferSize, PROT_READ | PROT_WRITE, MAP_SHARED, m_SmDataFd,  static_cast<off_t>(0)));
    ALOGV("data=%p\n", m_pData);
	(void)memset(m_pData, 0, m_BufferSize);

    // Setup audio fifo
	m_pfifo = new audio_utils_fifo(static_cast<uint32_t>(m_NumOfFrame), static_cast<uint32_t>(m_FrameSize), m_pData, *m_pRearIndex, m_pFrontIndex);
	m_preader = new audio_utils_fifo_reader(*m_pfifo);

	int semInitRet = sem_init(&m_Mutex, 0, 1U);
	if (0 != semInitRet) {
		ALOGV("%s sem_init() error. semInitRet = %d", __func__, semInitRet);
	}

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
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_RADIOAUDIOBRIDGE_DEINITIALIZE );

	m_pFrontIndex->~audio_utils_fifo_index();
	m_pRearIndex->~audio_utils_fifo_index();
	
	delete m_pfifo;
	delete m_preader;
	
	(void)munmap(m_pFrontIndex, sizeof(audio_utils_fifo_index));
	(void)munmap(m_pRearIndex, sizeof(audio_utils_fifo_index));
	(void)munmap(m_pData, m_BufferSize);
	
	(void) close(m_SmFrontFd);
	(void) close(m_SmRearFd);
	(void) close(m_SmDataFd);

	(void)sem_destroy(&m_Mutex);		

	// update state to C_AUDIOBRIDGE_STATE_INITIALIZED
	ALOGV("%s update state [%d] -> [%d]\n", __func__, m_AudioBridgeState, C_AUDIOBRIDGE_STATE_NOTINITIALIZE);
	m_AudioBridgeState = C_AUDIOBRIDGE_STATE_NOTINITIALIZE;


}

// ***************************************************************************
// @~english
// Get handle of sharedMemry<br>
// @brief		Get handle of sharedMemry
// @param		[in] handletype : type of sharedMemory
// @return		int : handle of sharedMemry
// @~japanese
// 共有メモリハンドル取得<br>
// @brief		共有メモリハンドル取得
// @param		[in] handletype : 共有メモリ種別
// @return		int : 共有メモリハンドル
// @~
int RadioAudioBridge::getAudioBridgeHandle(const int32_t handletype) const
{
	int	targetFd = -1;

	if (handletype == C_SHAREDMEMORY_TYPE_FRONT) {
		targetFd = m_SmFrontFd;
	} else if (handletype == C_SHAREDMEMORY_TYPE_REAR) {
		targetFd = m_SmRearFd;
	} else if (handletype == C_SHAREDMEMORY_TYPE_DATA) {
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
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_RADIOAUDIOBRIDGE_AUDIOOPEN );

	m_format = format;
	m_samplingRate = samplingRate;
	m_channelCount = channelCount;

	// samplingRate
	const size_t sRate = static_cast<size_t>(samplingRate);

	// Audioformat
	audio_format_t audioTrackFormat = AUDIO_FORMAT_PCM_16_BIT;
	if (format == e_AudioFormat::E_ME_FORMAT_S16LE) {
		audioTrackFormat = AUDIO_FORMAT_PCM_16_BIT;
	}

	// attribute
	int address = 1;
	audio_attributes_t attributes;
	attributes.content_type = AUDIO_CONTENT_TYPE_MUSIC;
	attributes.usage = AUDIO_USAGE_MEDIA;
	attributes.source = AUDIO_SOURCE_DEFAULT;
	attributes.flags = AUDIO_FLAG_LOW_LATENCY;
	std::memset(attributes.tags, 0, AUDIO_ATTRIBUTES_TAGS_MAX_SIZE);
	sprintf(attributes.tags, "addr=%d", address);
	
	// frame count
	const size_t frameCount = sRate / 5U*2;

	// create audioTrack
	sp<AudioTrack>& audioTrack = getAudioTrack();
	audioTrack = new AudioTrack(
		AUDIO_STREAM_MUSIC, 
		static_cast<uint32_t>(sRate), 
		audioTrackFormat, 
		audio_channel_out_mask_from_count(static_cast<uint32_t>(channelCount)),
		frameCount,
		AUDIO_OUTPUT_FLAG_NONE,
		nullptr,
		nullptr,
		0,
		AUDIO_SESSION_ALLOCATE,
		AudioTrack::TRANSFER_DEFAULT,
		nullptr,
		AUDIO_UID_INVALID,
		-1,
		&attributes
	);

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
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_RADIOAUDIOBRIDGE_AUDIOCLOSE );

	sp<AudioTrack>& audioTrack = getAudioTrack();
	if (nullptr != audioTrack.get()) {
		int32_t msec = 0;
		if (false == audioTrack->stopped()) {
			(void)audioTrack->pendingDuration(&msec, ExtendedTimestamp::LOCATION_KERNEL);
		}
		audioTrack->stop();
	    ALOGV("RadioAudioBridge::%s() waiting for data drain (%d msec)", __func__, msec);
		if ((0 < msec) && (static_cast<uint32_t>(msec) < UINT_MAX / 1000U)) {
	        (void)usleep(static_cast<uint32_t>(msec) * 1000U);	// audio cutted
	    }
	    
		audioTrack.clear();
		audioTrack = nullptr;
	}
	setNumFramesWritten(0U);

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
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_RADIOAUDIOBRIDGE_AUDIOOUTPUTSTART );
	sp<AudioTrack>& audioTrack = getAudioTrack();
	if ((nullptr != audioTrack.get()) && (true == audioTrack->stopped())) {
		startAudioReceiveThread();
		
		m_thread.reset(new std::thread(std::bind(&RadioAudioBridge::AudioReceiveThreadFunction, this)));

		// Wait for completing startAudioBridgeOutput_l()
		for (size_t i = 0U; i < 100U; i++) {
			(void)usleep(10000U);
			if (C_AUDIOBRIDGE_STATE_RUNNING == m_AudioBridgeState) {
				ALOGV("RadioAudioBridge::%s(): completed!\n", __func__);
				break;
			}
		}
	} else {
		ALOGV("RadioAudioBridge::%s():AudioTrack::start() error. already started\n", __func__);
	}
	return;
}

// ***************************************************************************
// @~english
// Start audio output(local)<br>
// @brief		Start audio output(local)
// @~japanese
// オーディオ出力開始処理(local)<br>
// @brief		オーディオ出力開始処理(local)
// @~
void RadioAudioBridge::startAudioBridgeOutput_l()
{
	ALOGV("RadioAudioBridge::%s():\n", __func__);
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_RADIOAUDIOBRIDGE_AUDIOOUTPUTSTART_LOCAL );
	
	sp<AudioTrack>& audioTrack = getAudioTrack();
	if (nullptr != audioTrack.get()) {
		if (true == audioTrack->stopped()) {
			(void)audioTrack->start();
		} else {
			ALOGV("RadioAudioBridge::%s():audioTrack start ng. already started\n", __func__);
		}
	} else {
		ALOGV("RadioAudioBridge::%s():audioTrack start ng. nullptr\n", __func__);
	}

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
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_RADIOAUDIOBRIDGE_STARTAUDIORCVTHREAD );

	ALOGV("%s update state [%d] -> [%d]\n", __func__, m_AudioBridgeState, C_AUDIOBRIDGE_STATE_STARTED);
	m_AudioBridgeState = C_AUDIOBRIDGE_STATE_STARTED;

	// ReceiveThread create at initialize.
#if 0
	m_thread.reset(new std::thread(std::bind(&RadioAudioBridge::AudioReceiveThreadFunction, this)));
#endif
}

// ***************************************************************************
// @~english
// changeReadWriteSize<br>
// @brief		changeReadWriteSize
// @param		[in] frameSize : Audioformat
// @~japanese
// Audioデータ読み/書き込みサイズ変更<br>
// @brief		読み書きサイズ変更
// @param		[in] frameSize : Audioformat
// @~
void RadioAudioBridge::changeReadWriteSize(int32_t frameSize)
{
	ALOGV("RadioAudioBridge::%s [%d]->[%d] \n", __func__, m_ReadSize, frameSize);
	m_tempReadSize = frameSize;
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
	const struct timespec timeout = {
		.tv_sec = 0,
		.tv_nsec = 100000000
	};

	const int8_t tskName[] = "tRadioAudioRcv";
	(void)prctl(PR_SET_NAME, tskName, 0, 0, 0);
	setHighPriority();

	size_t audioDataSizeOutCnt = 0U;
	int recoveryAudioCnt = 0;
	double before_audioratespeed = 0.0;
	size_t audiotrackbufferall = 0U;
	size_t audiotrackbufferavgcnt = 0U;
	size_t audiotrackbufferavg = 0U;
	bool audiotrackbuffer_flag = false;
	const size_t audiotrackbufferavgminutes = 2816U;
	uint16_t audiotrackbuffermemry[2816] = {0U};
	int audiotrackbufferavgstate = 0;
	size_t audiotrackbuffermax = 0;
	int audiotrackbuffermax_changestate = 0;
	uint32_t lastNumFramesPlayed = 0U;

	bool isFinished = false;
	
	sp<AudioTrack>& audioTrack = getAudioTrack();

	for (;;) {
		if (m_ReadSize != m_tempReadSize) {
			m_ReadSize = m_tempReadSize;
		}
		m_IsWriting = true;
		ssize_t actual = m_preader->read(m_audiobuffer, m_ReadSize, &timeout);
		m_IsWriting = false;
		if (0 < actual) {
			//const uint8_t u8LastFlag = m_audiobuffer[static_cast<size_t>(actual) - 1U];	// last one-byte data
			//if (0x01U == u8LastFlag) {
			//	ALOGV("%s last flag is true.", __func__);
			//	if (C_AUDIOBRIDGE_STATE_FLUSH != m_AudioBridgeState) {
			//		m_IsLast = true;
			//	}
			//	m_IsFIFOCompleted = true;
			//}
			//
			//actual--;	// adjust last one-byte data area
			
			if ((C_AUDIOBRIDGE_STATE_RUNNING == m_AudioBridgeState) || (C_AUDIOBRIDGE_STATE_STOPPED == m_AudioBridgeState)) {
				ssize_t offset = 0;
				for (int n = 30; n > 0; n--) {
	
					size_t sNumFramesWritten = getNumFramesWritten();
	
					if ((nullptr != audioTrack.get()) && (false == audioTrack->stopped())) {
						ssize_t nbytes = 0;
						uint32_t u32numFramesPlayed = 0U;
						const int status = audioTrack->getPosition(&u32numFramesPlayed);
						if (lastNumFramesPlayed > u32numFramesPlayed) {
							if (sNumFramesWritten >= (static_cast<size_t>(UINT32_MAX) + 1U)) {
								sNumFramesWritten -= (static_cast<size_t>(UINT32_MAX) + 1U);
							}
							setNumFramesWritten(sNumFramesWritten);
							ALOGV("%s AudioTrack::getPosition() is wraparound."
							  " u32numFramesPlayed(%u) sNumFramesWritten(%zu)", __func__, u32numFramesPlayed, sNumFramesWritten);
						}
						lastNumFramesPlayed = u32numFramesPlayed;
						const size_t numFramesPlayed = static_cast<size_t>(u32numFramesPlayed);

						if ((numFramesPlayed > 0) && (audiotrackbuffermax_changestate == 1)) { //audioTrack出力開始
							audiotrackbuffermax = 19200U;
							audioTrack->setBufferSizeInFrames(audiotrackbuffermax);
							ALOGV("%s audioTrack->setBufferSizeInFrames(%zu) \n", __func__, audiotrackbuffermax);
							audiotrackbuffermax_changestate = 2;
						} else if ((numFramesPlayed == 0) && (audiotrackbuffermax_changestate == 0)) { //audioTrack出力前
							audiotrackbuffermax = 9600U;
							audioTrack->setBufferSizeInFrames(audiotrackbuffermax);
											ALOGV("%s audioTrack->setBufferSizeInFrames(%zu) \n", __func__, audiotrackbuffermax);
							audiotrackbuffermax_changestate = 1;
						}
						ALOGV("%s audioTrack->getPosition status=%d numFramesPlayed=%zu audiotrackbuffermax_changestate=%d \n", __func__, status, numFramesPlayed, audiotrackbuffermax_changestate);

						if (0 == status) {
							//size_t frameCount = audioTrack->frameCount();
							//const size_t frameCount = 9600U;
							size_t frameCount = 0U;
							ssize_t frameCounttmp = 0;
							frameCounttmp = audioTrack->getBufferSizeInFrames();
							if (frameCounttmp >= 0) {
								frameCount = static_cast<size_t>(frameCounttmp);
							} else {
								frameCount = 9600U;
							}
							
							const size_t frameSize    = audioTrack->frameSize();
	
							ALOGV("%s frameCount[%zu] frameSize[%zu] sNumFramesWritten[%zu]\n", __func__, frameCount,frameSize, sNumFramesWritten);
	
							if (sNumFramesWritten >= numFramesPlayed) {
								size_t numFramesAvailableToWrite = 0U;
								if (frameCount >= (sNumFramesWritten - numFramesPlayed)) {
									numFramesAvailableToWrite = frameCount - (sNumFramesWritten - numFramesPlayed);
								} else {
									ALOGW("%s AudioTrack overrun frameCount[%zu] sNumFramesWritten[%zu] numFramesPlayed[%zu]\n"
									, __func__, frameCount, sNumFramesWritten, numFramesPlayed);
								}
								
								const size_t audiotrackbuffer 	= sNumFramesWritten - numFramesPlayed;
								size_t copySize						= static_cast<size_t>(actual);
	
								if ((2816U > audiotrackbufferavgcnt) && (INT16_MAX >= audiotrackbuffer) && (audiotrackbufferall <= SIZE_MAX - audiotrackbuffer)) {
									audiotrackbuffermemry[audiotrackbufferavgcnt] = static_cast<uint16_t>(audiotrackbuffer);
									audiotrackbufferall += audiotrackbuffer;
								}
								
								if (audiotrackbufferavgcnt >= (audiotrackbufferavgminutes - 1U)) { //1分間経過移動平均開始
									audiotrackbuffer_flag = true;
								}
								if (audiotrackbuffer_flag == true) { //移動平均
									audiotrackbufferavg = audiotrackbufferall / audiotrackbufferavgminutes;
								
									ALOGV("%s \taudiotrackbufferavg\t%zu\t audiotrackbufferall=%zu audiotrackbufferavgcnt=%zu\n"
										, __func__, audiotrackbufferavg, audiotrackbufferall, audiotrackbufferavgcnt);
									
									if ((audiotrackbufferavgcnt + 1U) >= audiotrackbufferavgminutes) {
										if (audiotrackbufferall >= static_cast<size_t>(audiotrackbuffermemry[0])) {
											audiotrackbufferall -= static_cast<size_t>(audiotrackbuffermemry[0]);
										}
									} else {
										if (audiotrackbufferall >= static_cast<size_t>(audiotrackbuffermemry[audiotrackbufferavgcnt+1U])) {
											audiotrackbufferall -= static_cast<size_t>(audiotrackbuffermemry[audiotrackbufferavgcnt+1U]);
										}
									}
								
								}
								audiotrackbufferavgcnt++;
								if (audiotrackbufferavgcnt >= audiotrackbufferavgminutes) { //1分間経過
									audiotrackbufferavgcnt = 0U;
								}
								
	
	
								ALOGV("%s \taudiotrackbuffer=\t%zu\t numFramesAvailableToWrite=%zu sNumFramesWritten=%zu numFramesPlayed=%zu copySize[%zu]\n"
									, __func__, audiotrackbuffer, numFramesAvailableToWrite, sNumFramesWritten, numFramesPlayed, copySize);
	
								if (0U != copySize) {
									const uint32_t audioUnderrunCount = audioTrack->getUnderrunCount();
									ALOGV("%s audioTrack->getUnderrunCount audioUnderrunCount[%u] \n", __func__, audioUnderrunCount);
									AudioPlaybackRate audiorate = audioTrack->getPlaybackRate();
									ALOGV("%s audioTrack->getPlaybackRate audiorate[%f] \n", __func__, audiorate.mSpeed);
									before_audioratespeed = audiorate.mSpeed;
	
	
									if (audiotrackbuffer_flag == true) {
										switch (audiotrackbufferavgstate) {
											case 1:
												audiorate.mSpeed = 0.9998F;
												if (audiotrackbufferavg > 10000U) {
													audiotrackbufferavgstate = 0;
												}
												break;
											case 2:
												audiorate.mSpeed = 1.0002F;
												if (audiotrackbufferavg < 7000U) {
													audiotrackbufferavgstate = 0;
												}
												break;
											default:
												if (audiotrackbufferavg < 6000U) {
													audiorate.mSpeed = 0.9998F;
													audiotrackbufferavgstate = 1;//buffer増やす
												} else if (audiotrackbufferavg > 11000U) {
													audiorate.mSpeed = 1.0002F;
													audiotrackbufferavgstate = 2;//buffer減らす
												} else {
													audiorate.mSpeed = 1.00F;
													audiotrackbufferavgstate = 0;//通常
												}
												break;
										}
									}
	
									if(before_audioratespeed != audiorate.mSpeed){
										ALOGV("%s audioTrack->setPlaybackRate audiorate[%f] \n", __func__, audiorate.mSpeed);
										(void)audioTrack->setPlaybackRate(audiorate);
									}

									if (static_cast<ssize_t>(C_AUDIO_BUFFER_SIZE) > offset) {
										m_IsWriting = true;
										nbytes = audioTrack->write(&(m_audiobuffer[offset]), copySize);
										m_IsWriting = false;
									} else {
										ALOGW("%s audioTrack write sizecheck error offset[%zd] copySize[%zu]", __func__, offset, copySize);
									}
									if(C_AUDIODATA_OUT_VAL <= audioDataSizeOutCnt) {
										audioDataSizeOutCnt = 0U;
										ALOGV("%s audioTrack->write copySize[%zu] nbytes[%zd]\n", __func__, copySize, nbytes);
										uint32_t tmpbytes;
										if (0 < nbytes) {
											tmpbytes = static_cast<uint32_t>(nbytes);
										} else {
											tmpbytes = 0U;
										}
										RadioHALCyclicLog::outputHALRADIOINTU32Param(RadioHALCyclicLog::C_LOGID_RADIOAUDIOBRIDGE_AUDIOWRITE,
											static_cast<int64_t>(copySize), tmpbytes);
										RadioHALCyclicLog::outputHALRADIOU32U32Param(RadioHALCyclicLog::C_LOGID_RADIOAUDIOBRIDGE_NUMFRAMES,
											static_cast<uint32_t>(numFramesPlayed),
											static_cast<uint32_t>(sNumFramesWritten));
									} else {
										audioDataSizeOutCnt++;
										ALOGV("%s audioTrack->write copySize[%zu] nbytes[%zd] AudioDataSizeOutCnt[%zu]\n", __func__, copySize, nbytes, audioDataSizeOutCnt);
									}
									
									if (0 > nbytes) {
										nbytes = 0;
									}
									const size_t numFramesWritten = static_cast<size_t>(nbytes) / frameSize;
									if (SIZE_MAX - sNumFramesWritten >= numFramesWritten) {
										sNumFramesWritten += numFramesWritten;
										if (sNumFramesWritten > UINT32_MAX) {
											ALOGV("%s sNumFramesWritten(%zu) is over UINT32_MAX[%u].", __func__, sNumFramesWritten, UINT32_MAX);
										}
										setNumFramesWritten(sNumFramesWritten);
										recoveryAudioCnt = 0;
										ALOGV("%s recoveryAudioCnt[%d]\n", __func__, recoveryAudioCnt);
									} else {
										ALOGW("%s error wrapping around!! sNumFramesWritten[%zu] numFramesWritten[%zu]"
											, __func__, sNumFramesWritten, numFramesWritten);
										recoveryAudioBridgeOutput();
										recoveryAudioCnt = 0;
									}
								} else {
									recoveryAudioCnt = recoveryAudioCnt + 1;
									ALOGV("%s recoveryAudioCnt[%d]\n", __func__, recoveryAudioCnt);
									if(recoveryAudioCnt >= 10){
										recoveryAudioBridgeOutput();
										recoveryAudioCnt = 0;
										ALOGV("%s recoveryAudioCnt[%d] after recovery\n", __func__, recoveryAudioCnt);
									}
								}
							} else {
								ALOGW("%s size error!! frameCount[%zu] sNumFramesWritten[%zu] numFramesPlayed[%zu]\n"
									, __func__, frameCount, sNumFramesWritten, numFramesPlayed);
								recoveryAudioBridgeOutput();
								recoveryAudioCnt = 0;
							}
						}
	
						actual   -= nbytes;
						if (actual == 0) {
							if ((C_AUDIOBRIDGE_STATE_STOPPED == m_AudioBridgeState) && (true == m_IsLast)) {
								ALOGV("%s write last PCM data.", __func__);
								m_IsLast = false;
								const uint8_t emptybuffer[C_AUDIO_BUFFER_SIZE] = {0x00U};
								m_IsWriting = true;
								(void)audioTrack->write(&emptybuffer[0], C_AUDIO_BUFFER_SIZE);
								m_IsWriting = false;
								if (false == m_ReconstructedComplete) {
									stopAudioBridgeOutput_l();
									audiotrackbufferall = 0U;
									audiotrackbufferavgcnt = 0U;
									audiotrackbufferavg = 0U;
									audiotrackbuffer_flag = false;
									audiotrackbufferavgstate = 0;
									audiotrackbuffermax_changestate = 0;
									isFinished = true;
								}
							}
							break;
						}
						offset += nbytes;
					} else {
						ALOGV("%s AudioTrack instatnce is nullptr or stopped\n", __func__);
					}
					if (C_AUDIOBRIDGE_STATE_FLUSH == m_AudioBridgeState) {
						ALOGV("%s loop break RadioAudioDaemon status(C_AUDIOBRIDGE_STATE_FLUSH)\n", __func__);
						break;
					}
					(void)usleep(20000U);
				}
				if (true == isFinished) {
					break;
				}
			} else if (C_AUDIOBRIDGE_STATE_STARTED == m_AudioBridgeState) {
				if (true == m_IsFIFOCompleted) {
					startAudioBridgeOutput_l();
					ALOGV("%s update state [%d] -> [%d]\n", __func__, m_AudioBridgeState, C_AUDIOBRIDGE_STATE_RUNNING);
					m_AudioBridgeState = C_AUDIOBRIDGE_STATE_RUNNING;
					audiotrackbufferall = 0U;
					audiotrackbufferavgcnt = 0U;
					audiotrackbufferavg = 0U;
					audiotrackbuffer_flag = false;
					audiotrackbufferavgstate = 0;
					audiotrackbuffermax_changestate = 0;
				}
			} else if (C_AUDIOBRIDGE_STATE_FLUSH == m_AudioBridgeState) {
				if ((nullptr != audioTrack.get()) && (false == audioTrack->stopped())) {
					int semWaitRet = sem_trywait(&m_Mutex);
					if (0 == semWaitRet) {
						flushAudioBridgeOutput_l();
						(void)sem_post(&m_Mutex);
					} else {
						ALOGV("RadioAudioBridge::%s(): sem_trywait() error.\n", __func__);
					}
				}
				if (true == m_IsFIFOCompleted) {
					break;
				}
			}
		} else {
			// 0 >= actual
			ALOGV("%s actual == %zd < 0\n", __func__, actual);
			if (-ETIMEDOUT == actual) {
				if (C_AUDIOBRIDGE_STATE_RUNNING == m_AudioBridgeState) {
					ALOGV("%s read timed out\n", __func__);
					RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_RADIOAUDIOBRIDGE_AUDIOREADTIMEOUT );
				} else if (C_AUDIOBRIDGE_STATE_STARTED == m_AudioBridgeState) {
					startAudioBridgeOutput_l();
					ALOGV("%s update state [%d] -> [%d]\n", __func__, m_AudioBridgeState, C_AUDIOBRIDGE_STATE_RUNNING);
					m_AudioBridgeState = C_AUDIOBRIDGE_STATE_RUNNING;
					audiotrackbufferall = 0U;
					audiotrackbufferavgcnt = 0U;
					audiotrackbufferavg = 0U;
					audiotrackbuffer_flag = false;
					audiotrackbufferavgstate = 0;
					audiotrackbuffermax_changestate = 0;
				} else if ((C_AUDIOBRIDGE_STATE_STOPPED == m_AudioBridgeState) && (false == m_ReconstructedComplete)) {
					// reconstruct AudioTrack instance
					stopAudioBridgeOutput_l();
					audiotrackbufferall = 0U;
					audiotrackbufferavgcnt = 0U;
					audiotrackbufferavg = 0U;
					audiotrackbuffer_flag = false;
					audiotrackbufferavgstate = 0;
					audiotrackbuffermax_changestate = 0;
					break;
				} else if (C_AUDIOBRIDGE_STATE_FLUSH == m_AudioBridgeState) {
					if ((nullptr != audioTrack.get()) && (false == audioTrack->stopped())) {
						int semWaitRet = sem_trywait(&m_Mutex);
						if (0 == semWaitRet) {
							flushAudioBridgeOutput_l();
							(void)sem_post(&m_Mutex);
						} else {
							ALOGV("RadioAudioBridge::%s(): sem_trywait() error.\n", __func__);
						}
					}
					m_IsFIFOCompleted = true;
					break;
				} else {
					ALOGV("%s AudioTrack is not started. state [%d]\n", __func__, m_AudioBridgeState);
				}
			} else {
				ALOGV("%s read unexpected actual = %zd\n", __func__, actual);
				RadioHALCyclicLog::outputHALRADIOINTParam( RadioHALCyclicLog::C_LOGID_RADIOAUDIOBRIDGE_READUNEXPECTEDACTUAL, static_cast<int64_t>(actual) );
			}
		}
	}
	
	ALOGV("%s finished\n", __func__);
	return;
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
void RadioAudioBridge::setHighPriority(void) const
{
	// Get thread ID
	pid_t tid = gettid();
	// nice value
	int aiNice = ANDROID_PRIORITY_AUDIO;

	// Set high NICE value(-16 (ANDROID_PRIORITY_AUDIO))
	id_t iTid = static_cast<id_t>(tid);
	if (0 == setpriority(PRIO_PROCESS, iTid, aiNice)) {
		ALOGV("RadioAudioBridge::%s Set (TID:%ld Nice:%d)", __func__, static_cast<long>(tid), aiNice);
	} else {
		ALOGV("RadioAudioBridge::%s ERROR Set (TID:%ld Nice:%d)", __func__, static_cast<long>(tid), aiNice);
	}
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
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_RADIOAUDIOBRIDGE_AUDIOOUTPUTSTOP );
	stopAudioReceiveThread();
	
	m_ReconstructedComplete = false;
	// Wait for completing stopAudioBridgeOutput_l()
	for (size_t i = 0U; i < 100U; i++) {
		(void)usleep(10000U);
		if (true == m_ReconstructedComplete) {
			ALOGV("RadioAudioBridge::%s(): completed!\n", __func__);
			break;
		}
	}
	
	if (m_thread && m_thread->joinable()) {
		m_thread->join();
	}
}

// ***************************************************************************
// @~english
// Stop audio output<br>
// @brief		Stop audio output
// @~japanese
// オーディオ出力停止処理<br>
// @brief		オーディオ出力停止処理
// @~
void RadioAudioBridge::stopAudioBridgeOutput_l()
{
	ALOGV("RadioAudioBridge::%s():\n", __func__);
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_RADIOAUDIOBRIDGE_AUDIOOUTPUTSTOP_LOCAL );
	
	sp<AudioTrack>& audioTrack = getAudioTrack();
	if (nullptr != audioTrack.get()) {
		int32_t msec = 0;
		if (false == audioTrack->stopped()) {
			(void)audioTrack->pendingDuration(&msec, ExtendedTimestamp::LOCATION_KERNEL);
		}
		audioTrack->stop();
	    ALOGV("RadioAudioBridge::%s() waiting for data drain (%d msec)", __func__, msec);
		if ((0 < msec) && (static_cast<uint32_t>(msec) < UINT_MAX / 1000U)) {
	        (void)usleep(static_cast<uint32_t>(msec) * 1000U);	// audio cutted
	    }
	    
		audioTrack.clear();
		audioTrack = nullptr;
	}

	setNumFramesWritten(0U);

	// samplingRate
	const size_t sRate = static_cast<size_t>(m_samplingRate);

	// Audioformat
	audio_format_t audioTrackFormat = AUDIO_FORMAT_PCM_16_BIT;
	if (m_format == e_AudioFormat::E_ME_FORMAT_S16LE) {
		audioTrackFormat = AUDIO_FORMAT_PCM_16_BIT;
	}

	// attribute
	const audio_attributes_t attributes = {
		AUDIO_CONTENT_TYPE_MUSIC,	//content_type
		AUDIO_USAGE_MEDIA,			//usage
		AUDIO_SOURCE_DEFAULT,		//source
		AUDIO_FLAG_LOW_LATENCY,		//flags
		"addr=1"					//tags
	};
	
	// frame count
	const size_t frameCount = sRate / 5U*2; //9600frame

	// create audioTrack
	audioTrack = new AudioTrack(
		AUDIO_STREAM_MUSIC, 
		static_cast<uint32_t>(sRate), 
		audioTrackFormat, 
		audio_channel_out_mask_from_count(static_cast<uint32_t>(m_channelCount)),
		frameCount,
		AUDIO_OUTPUT_FLAG_NONE,
		nullptr,
		nullptr,
		0,
		AUDIO_SESSION_ALLOCATE,
		AudioTrack::TRANSFER_DEFAULT,
		nullptr,
		AUDIO_UID_INVALID,
		-1,
		&attributes
	);
	
	m_ReconstructedComplete = true;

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
	m_AudioBridgeState = C_AUDIOBRIDGE_STATE_STOPPED;
	ALOGV("%s update state [%d] -> [%d]\n", __func__, m_AudioBridgeState, C_AUDIOBRIDGE_STATE_STOPPED);
	
	ALOGV("RadioAudioBridge::%s():\n", __func__);
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_RADIOAUDIOBRIDGE_STOPAUDIORCVTHREAD );

}

// ***************************************************************************
// @~english
// Flush audio output<br>
// @brief		Flush audio output
// @~japanese
// オーディオフラッシュ処理<br>
// @brief		オーディオフラッシュ処理
// @~
void RadioAudioBridge::flushAudioBridgeOutput()
{
	ALOGV("RadioAudioBridge::%s():\n", __func__);
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_RADIOAUDIOBRIDGE_AUDIOOUTPUTFLUSH );

	ALOGV("%s update state [%d] -> [%d]\n", __func__, m_AudioBridgeState, C_AUDIOBRIDGE_STATE_FLUSH);
	m_AudioBridgeState = C_AUDIOBRIDGE_STATE_FLUSH;
	m_ReconstructedComplete = false;
	m_IsLast = false;
	m_IsFIFOCompleted = false;
	if (true == m_IsWriting) {
		int semWaitRet = sem_trywait(&m_Mutex);
		if (0 == semWaitRet) {
			flushAudioBridgeOutput_l();
			(void)sem_post(&m_Mutex);
		} else {
			ALOGV("RadioAudioBridge::%s(): sem_trywait() error.\n", __func__);
		}
		m_IsWriting = false;
	}
	
	if (m_thread && m_thread->joinable()) {
		m_thread->join();
	}
}

// ***************************************************************************
// @~english
// Flush audio output(local)<br>
// @brief		Flush audio output(local)
// @~japanese
// オーディオフラッシュ処理(local)<br>
// @brief		オーディオフラッシュ処理(local)
// @~
void RadioAudioBridge::flushAudioBridgeOutput_l()
{
	ALOGV("RadioAudioBridge::%s():\n", __func__);
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_RADIOAUDIOBRIDGE_AUDIOOUTPUTFLUSH_LOCAL );
	
	ssize_t flushsize = m_preader->flush();
	ALOGV("RadioAudioBridge::%s(): Audio fifo [%zd] was flushed.", __func__, flushsize);
	
	sp<AudioTrack>& audioTrack = getAudioTrack();
	if (nullptr != audioTrack.get()) {
		if (false == audioTrack->stopped()) {
			audioTrack->pause();
			audioTrack->flush();
		} 
		audioTrack.clear();
		audioTrack = nullptr;
	}

	setNumFramesWritten(0U);

	// samplingRate
	size_t sRate;
	if (0 < m_samplingRate) {
		sRate = static_cast<size_t>(m_samplingRate);
	} else {
		sRate = 48000U;
	}

	// Audioformat
	audio_format_t audioTrackFormat = AUDIO_FORMAT_PCM_16_BIT;
	if (m_format == e_AudioFormat::E_ME_FORMAT_S16LE) {
		audioTrackFormat = AUDIO_FORMAT_PCM_16_BIT;
	}

	// attribute
	const audio_attributes_t attributes = {
		AUDIO_CONTENT_TYPE_MUSIC,	//content_type
		AUDIO_USAGE_MEDIA,			//usage
		AUDIO_SOURCE_DEFAULT,		//source
		AUDIO_FLAG_LOW_LATENCY,		//flags
		"addr=1"					//tags
	};
	
	// frame count
	const size_t frameCount = sRate / 5U*2; //9600frame
	
	if (0 >= m_channelCount) {
		m_channelCount = 2;
	}

	// create audioTrack
	audioTrack = new AudioTrack(
		AUDIO_STREAM_MUSIC, 
		static_cast<uint32_t>(sRate), 
		audioTrackFormat, 
		audio_channel_out_mask_from_count(static_cast<uint32_t>(m_channelCount)),
		frameCount,
		AUDIO_OUTPUT_FLAG_NONE,
		nullptr,
		nullptr,
		0,
		AUDIO_SESSION_ALLOCATE,
		AudioTrack::TRANSFER_DEFAULT,
		nullptr,
		AUDIO_UID_INVALID,
		-1,
		&attributes
	);
	
	m_ReconstructedComplete = true;

	return;
}

// ***************************************************************************
// @~english
// Get FramesWritten Number<br>
// @brief		Get FramesWritten Number
// @param		void
// @return		size_t Number FramesWritten
// @~japanese
// FramesWritten数取得<br>
// @brief		FramesWritten数取得
// @param		void
// @return		size_t FramesWritten数
// @~
size_t RadioAudioBridge::getNumFramesWritten() const
{
	return m_numFramesWritten;
}

// ***************************************************************************
// @~english
// Set FramesWritten Number<br>
// @brief		Set FramesWritten Number
// @param		[in] sNum	: FramesWritten Number
// @return		void
// @~japanese
// FramesWritten数設定<br>
// @brief		FramesWritten数設定
// @param		[in] sNum	: FramesWritten数
// @return		void
// @~
void RadioAudioBridge::setNumFramesWritten(size_t sNum)
{
	m_numFramesWritten = sNum;
}

// ***************************************************************************
// @~english
// Get AudioTrack<br>
// @brief		Get AudioTrack
// @param		void
// @return		AudioTrack
// @~japanese
// AudioTrack取得<br>
// @brief		AudioTrack取得
// @param		void
// @return		AudioTrack
// @~
sp<AudioTrack>& RadioAudioBridge::getAudioTrack()
{
	return mAudioTrack;
}

// ***************************************************************************
// @~english
// Recovery audio output<br>
// @brief		Recovery audio output
// @~japanese
// オーディオ出力リカバリ処理<br>
// @brief		オーディオ出力リカバリ処理
// @~
void RadioAudioBridge::recoveryAudioBridgeOutput()
{
	ALOGV("%s start\n", __func__);
	RadioHALCyclicLog::outputHALRADIONoParam(RadioHALCyclicLog::C_LOGID_RADIOAUDIOBRIDGE_RECOVERY);

	// error recovery
	stopAudioReceiveThread();
	
	sp<AudioTrack>& audioTrack = getAudioTrack();
	if (nullptr != audioTrack.get()) {
		audioTrack->stop();
		audioTrack.clear();
		audioTrack = nullptr;
	}

	setNumFramesWritten(0U);

	// samplingRate
	const size_t sRate = static_cast<size_t>(m_samplingRate);

	// Audioformat
	audio_format_t audioTrackFormat = AUDIO_FORMAT_PCM_16_BIT;
	if (m_format == e_AudioFormat::E_ME_FORMAT_S16LE) {
		audioTrackFormat = AUDIO_FORMAT_PCM_16_BIT;
	}

	// attribute
	const audio_attributes_t attributes = {
		AUDIO_CONTENT_TYPE_MUSIC,	//content_type
		AUDIO_USAGE_MEDIA,			//usage
		AUDIO_SOURCE_DEFAULT,		//source
		AUDIO_FLAG_LOW_LATENCY,		//flags
		"addr=1"					//tags
	};
	
	// frame count
	const size_t frameCount = sRate / 5U*2;

	// create audioTrack
	audioTrack = new AudioTrack(
		AUDIO_STREAM_MUSIC, 
		static_cast<uint32_t>(sRate), 
		audioTrackFormat, 
		audio_channel_out_mask_from_count(static_cast<uint32_t>(m_channelCount)),
		frameCount,
		AUDIO_OUTPUT_FLAG_NONE,
		nullptr,
		nullptr,
		0,
		AUDIO_SESSION_ALLOCATE,
		AudioTrack::TRANSFER_DEFAULT,
		nullptr,
		AUDIO_UID_INVALID,
		-1,
		&attributes
	);
	
	startAudioBridgeOutput_l();
	ALOGV("%s update state [%d] -> [%d]\n", __func__, m_AudioBridgeState, C_AUDIOBRIDGE_STATE_RUNNING);
	m_AudioBridgeState = C_AUDIOBRIDGE_STATE_RUNNING;
	
	ALOGV("%s end\n", __func__);
}

}  // namespace V1_0
}  // namespace RadioAudioDaemon
}  // namespace RadioAudio
}  // namespace mitsubishielectric
}  // namespace com
