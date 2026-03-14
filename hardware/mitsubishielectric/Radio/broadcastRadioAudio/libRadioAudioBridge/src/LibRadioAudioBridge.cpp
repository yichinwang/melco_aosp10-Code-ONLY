///
/// @file		LibRadioAudioBridge.cpp
/// @brief		LibRadioAudioBridge class source file(for AudioTrack)
/// @author		K.Nagaoka
/// @date		2021/03/01
/// @version	(version, date, revision author, revision content)
/// @version	0.00,	2021/03/01,	K.Nagaoka,	Initial version
/// @internal
/// COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
///

#include "LibRadioAudioBridge.h"

#define LOG_TAG "LibRadioAudioBridge"
#define LOG_NDEBUG 1
//#define FMPCM_FILE_DUMP 1

#include <log/log.h>
#include "time.h"
#include "RadioHALCyclicLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace nativeservice {
namespace broadcastRadioAudio {
namespace libRadioaudiobridge {


// ***************************************************************************
// @~english
// Create ILibRadioAudioBridge<br>
// @brief		Create ILibRadioAudioBridge
// @return		ILibRadioAudioBridge ILibRadioAudioBridge unique pointer
// @note		
// @~japanese
// ILibRadioAudioBridge生成<br>
// @brief		ILibRadioAudioBridge生成
// @return		ILibRadioAudioBridge ILibRadioAudioBridge unique pointer
// @~
std::unique_ptr<ILibRadioAudioBridge> ILibRadioAudioBridge::create()
{
	return std::make_unique<LibRadioAudioBridge>();
}

// ***************************************************************************
// @~english
// Constractor<br>
// @brief		Constractor
// @note		
// @~japanese
// コンストラクタ<br>
// @brief		コンストラクタ
// @~
LibRadioAudioBridge::LibRadioAudioBridge()
	: mSpToThis{this}
	, m_HidlStatus(0)
{
	mpRadioCyclicLog = new RadioCyclicLog();
}

// ***************************************************************************
// @~english
// Destractor processing<br>
// @brief		Destractor
// @~japanese
// 破棄処理を行う<br>
// @brief		デストラクタ
// @~
LibRadioAudioBridge::~LibRadioAudioBridge()
{
	delete mpRadioCyclicLog;
}

// ***************************************************************************
// @~english
// Create sharedMemory of Audio fifo<br>
// @brief		Create sharedMemory of Audio fifo
// @return		ELibRadioAudioBridgeResult result
// @~japanese
// Audio fifoの共有メモリの生成<br>
// @brief		Audio fifoの共有メモリの生成
// @return		ELibRadioAudioBridgeResult result
// @~
ELibRadioAudioBridgeResult LibRadioAudioBridge::initialize()
{
	ALOGV("LibRadioAudioBridge::%s():\n", __func__);
	RadioHALCyclicLog::outputHALRADIONoParam( RadioHALCyclicLog::C_LOGID_LIBRADIOAUDIOBRIDGE_INITIALIZE );

	auto ret = ELibRadioAudioBridgeResult::RESULT_OK;
	RadioAudio::RadioAudioDaemon::V1_0::e_MeResult dResult;

	mClientInstance = obtainClientInstance();
	(void)mClientInstance->linkToDeath(mSpToThis, 0U);

	// initialize (create shmem)
	if (m_NumOfFrame > INT32_MAX) {
		m_NumOfFrame = INT32_MAX;
	}
	if (m_FrameSize > INT32_MAX) {
		m_FrameSize = INT32_MAX;
	}

	const RadioAudio::RadioAudioDaemon::V1_0::e_MeResult eResult = mClientInstance->initialize(static_cast<int32_t>(m_NumOfFrame), static_cast<int32_t>(m_FrameSize));
	if (RadioAudio::RadioAudioDaemon::V1_0::e_MeResult::E_ME_OK != eResult) {
		ALOGV("LibRadioAudioBridge::%s(): error!(%d)\n", __func__, eResult);
	}
	
	// Setup shmem
	mClientInstance->getAudioFrontHandle([&](RadioAudio::RadioAudioDaemon::V1_0::e_MeResult getResut, const android::hardware::hidl_handle& fd) {
				dResult = getResut;
				m_SmFrontFd = dup(fd->data[0]);
			}
	);

	ALOGV("%s m_SmFrontFd=%d\n", __func__, m_SmFrontFd);
	m_pFrontIndex = reinterpret_cast<audio_utils_fifo_index *>( mmap(NULL, sizeof(audio_utils_fifo_index), PROT_READ | PROT_WRITE, MAP_SHARED, m_SmFrontFd, static_cast<off_t>(0)));
    ALOGV("Lib frontIndex=%p\n", m_pFrontIndex);

	mClientInstance->getAudioRearHandle([&](RadioAudio::RadioAudioDaemon::V1_0::e_MeResult getResut, const android::hardware::hidl_handle& fd) {
				dResult = getResut;
				m_SmRearFd = dup(fd->data[0]);
			}
	);
	ALOGV("%s m_SmRearFd=%d\n", __func__, m_SmRearFd);
	m_pRearIndex = reinterpret_cast<audio_utils_fifo_index *>( mmap(NULL,  sizeof(audio_utils_fifo_index), PROT_READ | PROT_WRITE, MAP_SHARED, m_SmRearFd, static_cast<off_t>(0)));
    ALOGV("Lib rearIndex=%p\n", m_pRearIndex);


	mClientInstance->getAudioDataHandle([&](RadioAudio::RadioAudioDaemon::V1_0::e_MeResult getResut, const android::hardware::hidl_handle& fd) {
				dResult = getResut;
				m_SmDataFd = dup(fd->data[0]);
			}
	);
	ALOGV("%s m_SmDataFd=%d\n", __func__, m_SmDataFd);
	m_pData = reinterpret_cast<int16_t *>( mmap(NULL, m_BufferSize, PROT_READ | PROT_WRITE, MAP_SHARED, m_SmDataFd, static_cast<off_t>(0)));
    ALOGV("Lib data=%p\n", m_pData);

	// SetUp Writer
	m_pfifo = new audio_utils_fifo(m_NumOfFrame, m_FrameSize, m_pData, *m_pRearIndex, m_pFrontIndex);
	m_pwriter = new audio_utils_fifo_writer(*m_pfifo);

	m_HidlStatus = 0;	// normal

	// initialize (create shmem)
	mClientInstance->initializeFMStream(m_NumOfFramefm, m_FrameSizefm);
	
	// Setup shmem FM stream
	mClientInstance->getFMStreamFrontHandle([&](RadioAudio::RadioAudioDaemon::V1_0::e_MeResult getResut, const android::hardware::hidl_handle& fd) {
				dResult = getResut;
				m_SmFrontFdfm = dup(fd->data[0]);
			}
	);

	ALOGV("%s m_SmFrontFdfm=%d\n", __func__, m_SmFrontFdfm);
	m_pFrontIndexfm = (audio_utils_fifo_index *) mmap(NULL, sizeof(audio_utils_fifo_index), PROT_READ | PROT_WRITE, MAP_SHARED, m_SmFrontFdfm, (off_t) 0);
	(void) new(m_pFrontIndexfm) audio_utils_fifo_index();
	ALOGV("Lib frontIndex=%p\n", m_pFrontIndexfm);

	mClientInstance->getFMStreamRearHandle([&](RadioAudio::RadioAudioDaemon::V1_0::e_MeResult getResut, const android::hardware::hidl_handle& fd) {
				dResult = getResut;
				m_SmRearFdfm = dup(fd->data[0]);
			}
	);
	
	ALOGV("%s m_SmRearFdfm=%d\n", __func__, m_SmRearFdfm);
	m_pRearIndexfm = (audio_utils_fifo_index *) mmap(NULL,  sizeof(audio_utils_fifo_index), PROT_READ | PROT_WRITE, MAP_SHARED, m_SmRearFdfm, (off_t) 0);
	(void) new(m_pRearIndexfm) audio_utils_fifo_index();
	ALOGV("Lib rearIndex=%p\n", m_pRearIndexfm);

	mClientInstance->getFMStreamDataHandle([&](RadioAudio::RadioAudioDaemon::V1_0::e_MeResult getResut, const android::hardware::hidl_handle& fd) {
				dResult = getResut;
				m_SmDataFdfm = dup(fd->data[0]);
			}
	);
	
	ALOGV("%s m_SmDataFdfm=%d\n", __func__, m_SmDataFdfm);
	m_pDatafm = (int16_t *) mmap(NULL, m_BufferSizefm, PROT_READ | PROT_WRITE, MAP_SHARED, m_SmDataFdfm, (off_t) 0);
	memset(m_pDatafm, 0, m_BufferSizefm);
	ALOGV("Lib data=%p\n", m_pDatafm);

	// SetUp Reader
	m_pfifofm = new audio_utils_fifo(m_NumOfFramefm, m_FrameSizefm, m_pDatafm, *m_pRearIndexfm, m_pFrontIndexfm);
	m_preaderfm = new audio_utils_fifo_reader(*m_pfifofm);
	
	return ret;
}

// ***************************************************************************
// @~english
// Delete sharedMemory of Audio fifo<br>
// @brief		Delete sharedMemory of Audio fifo
// @return		ELibRadioAudioBridgeResult result
// @~japanese
// Audio fifoの共有メモリの削除<br>
// @brief		Audio fifoの共有メモリの削除
// @return		ELibRadioAudioBridgeResult result
// @~
ELibRadioAudioBridgeResult LibRadioAudioBridge::deInitialize()
{
	ALOGV("LibAudioBridge::%s():\n", __func__);
    auto ret = ELibRadioAudioBridgeResult::RESULT_OK;
	
	(void)munmap(m_pFrontIndex, sizeof(audio_utils_fifo_index));
	(void)munmap(m_pRearIndex, sizeof(audio_utils_fifo_index));
	(void)munmap(m_pData, m_BufferSize);
	
	(void)close(m_SmFrontFd);
	(void)close(m_SmRearFd);
	(void)close(m_SmDataFd);
	
	(void)munmap(m_pFrontIndexfm, sizeof(audio_utils_fifo_index));
	(void)munmap(m_pRearIndexfm, sizeof(audio_utils_fifo_index));
	(void)munmap(m_pDatafm, m_BufferSizefm);

	(void)close(m_SmFrontFdfm);
	(void)close(m_SmRearFdfm);
	(void)close(m_SmDataFdfm);

	RadioAudio::RadioAudioDaemon::V1_0::e_MeResult eResult = RadioAudio::RadioAudioDaemon::V1_0::e_MeResult::E_ME_INVALID_STATE;
	if (nullptr != mClientInstance.get()) {
		eResult = mClientInstance->deInitialize();
	}
	if (RadioAudio::RadioAudioDaemon::V1_0::e_MeResult::E_ME_OK != eResult) {
		ALOGV("LibRadioAudioBridge::%s(): error!(%d)\n", __func__, eResult);
	}

	RadioAudio::RadioAudioDaemon::V1_0::e_MeResult eResultfm = RadioAudio::RadioAudioDaemon::V1_0::e_MeResult::E_ME_INVALID_STATE;
	if (nullptr != mClientInstance.get()) {
		eResult = mClientInstance->deInitializeFMStream();
	}
	if (RadioAudio::RadioAudioDaemon::V1_0::e_MeResult::E_ME_OK != eResultfm) {
		ALOGV("LibRadioAudioBridge::%s(): error fm!(%d)\n", __func__, eResultfm);
	}
	
	return ret;
}

// ***************************************************************************
// @~english
// Open audio output library<br>
// @brief		Open audio output library
// @param		[I] audioFormat audio format
// @param		[I] samplingRate samplingRate
// @param		[I] channelCount channel count
// @return		ELibRadioAudioBridgeResult result
// @~japanese
// Audio出力ライブラリオープン処理<br>
// @brief		Audio出力ライブラリオープン処理
// @param		[I] audioFormat audio format
// @param		[I] samplingRate samplingRate
// @param		[I] channelCount channel count
// @return		ELibRadioAudioBridgeResult result
// @~
ELibRadioAudioBridgeResult LibRadioAudioBridge::audioOpen(int32_t audioFormat, int32_t samplingRate, int32_t channelCount)
{
	ALOGV("LibRadioAudioBridge::%s():\n", __func__);
	auto ret = ELibRadioAudioBridgeResult::RESULT_OK;

	RadioAudio::RadioAudioDaemon::V1_0::e_AudioFormat format = RadioAudio::RadioAudioDaemon::V1_0::e_AudioFormat::E_ME_FORMAT_S16LE;
	if (audioFormat == C_AUDIO_FORMAT_S16LE) {
		format = RadioAudio::RadioAudioDaemon::V1_0::e_AudioFormat::E_ME_FORMAT_S16LE;
	} else {
		format = RadioAudio::RadioAudioDaemon::V1_0::e_AudioFormat::E_ME_FORMAT_OTHER;
	}

	RadioAudio::RadioAudioDaemon::V1_0::e_MeResult eResult = RadioAudio::RadioAudioDaemon::V1_0::e_MeResult::E_ME_INVALID_STATE;
	if (nullptr != mClientInstance.get()) {
		eResult = mClientInstance->open(format, samplingRate, channelCount);
	}

	RadioHALCyclicLog::outputHALRADIOResultParam( RadioHALCyclicLog::C_LOGID_LIBRADIOAUDIOBRIDGE_AUDIOOPEN, static_cast<int32_t>(eResult));
	if (RadioAudio::RadioAudioDaemon::V1_0::e_MeResult::E_ME_OK != eResult) {
		ALOGV("LibRadioAudioBridge::%s(): error!(%d)\n", __func__, eResult);
	}

	return ret;
}

// ***************************************************************************
// @~english
// Close audio output library<br>
// @brief		Close audio output library
// @return		ELibRadioAudioBridgeResult result
// @~japanese
// Audio出力ライブラリクローズ処理<br>
// @brief		Audio出力ライブラリオープン処理
// @return		ELibRadioAudioBridgeResult result
// @~
ELibRadioAudioBridgeResult LibRadioAudioBridge::audioClose()
{
	ALOGV("LibRadioAudioBridge::%s():\n", __func__);
    auto ret = ELibRadioAudioBridgeResult::RESULT_OK;

	RadioAudio::RadioAudioDaemon::V1_0::e_MeResult eResult = RadioAudio::RadioAudioDaemon::V1_0::e_MeResult::E_ME_INVALID_STATE;
	if (nullptr != mClientInstance.get()) {
		eResult = mClientInstance->close();
	}

	RadioHALCyclicLog::outputHALRADIOResultParam( RadioHALCyclicLog::C_LOGID_LIBRADIOAUDIOBRIDGE_AUDIOCLOSE, static_cast<int32_t>(eResult));
	if (RadioAudio::RadioAudioDaemon::V1_0::e_MeResult::E_ME_OK != eResult) {
		ALOGV("LibRadioAudioBridge::%s(): error!(%d)\n", __func__, eResult);
	}

    return ret;	
}

// ***************************************************************************
/// @~english
// Start audio output<br>
// @brief		Start audio output
// @return		ELibRadioAudioBridgeResult result
// @~japanese
// Audio出力開始<br>
// @brief		Audio出力開始
// @return		ELibRadioAudioBridgeResult result
// @~
ELibRadioAudioBridgeResult LibRadioAudioBridge::start()
{
	ALOGV("LibRadioAudioBridge::%s():\n", __func__);
    auto ret = ELibRadioAudioBridgeResult::RESULT_OK;
	RadioAudio::RadioAudioDaemon::V1_0::e_MeResult eResult = RadioAudio::RadioAudioDaemon::V1_0::e_MeResult::E_ME_INVALID_STATE;
	if (nullptr != mClientInstance.get()) {
		eResult = mClientInstance->start();
	}

	RadioHALCyclicLog::outputHALRADIOResultParam( RadioHALCyclicLog::C_LOGID_LIBRADIOAUDIOBRIDGE_AUDIOOUTPUTSTART, static_cast<int32_t>(eResult));
	if (RadioAudio::RadioAudioDaemon::V1_0::e_MeResult::E_ME_OK != eResult) {
		ALOGV("LibRadioAudioBridge::%s(): error!(%d)\n", __func__, eResult);
	}
    return ret;
}

// ***************************************************************************
// @~english
// Stop audio output<br>
// @brief		Stop audio output
// @return		ELibRadioAudioBridgeResult result
// @~japanese
// Audio出力停止<br>
// @brief		Audio出力停止
// @return		ELibRadioAudioBridgeResult result
// @~
ELibRadioAudioBridgeResult LibRadioAudioBridge::stop()
{
	ALOGV("LibAudioBridge::%s():\n", __func__);
    auto ret = ELibRadioAudioBridgeResult::RESULT_OK;
	RadioAudio::RadioAudioDaemon::V1_0::e_MeResult eResult = RadioAudio::RadioAudioDaemon::V1_0::e_MeResult::E_ME_INVALID_STATE;
	if (nullptr != mClientInstance.get()) {
		eResult = mClientInstance->stop();
	}

	RadioHALCyclicLog::outputHALRADIOResultParam( RadioHALCyclicLog::C_LOGID_LIBRADIOAUDIOBRIDGE_AUDIOOUTPUTSTOP, static_cast<int32_t>(eResult));
	if (RadioAudio::RadioAudioDaemon::V1_0::e_MeResult::E_ME_OK != eResult) {
		ALOGV("LibRadioAudioBridge::%s(): error!(%d)\n", __func__, eResult);
	}
    return ret;
}

// ***************************************************************************
// @~english
// Flush audio output<br>
// @brief		Flush audio output
// @return		ELibRadioAudioBridgeResult result
// @~japanese
// Audioフラッシュ<br>
// @brief		Audioフラッシュ
// @return		ELibRadioAudioBridgeResult result
// @~
ELibRadioAudioBridgeResult LibRadioAudioBridge::flush()
{
	ALOGV("LibAudioBridge::%s():\n", __func__);
    auto ret = ELibRadioAudioBridgeResult::RESULT_OK;
	RadioAudio::RadioAudioDaemon::V1_0::e_MeResult eResult = RadioAudio::RadioAudioDaemon::V1_0::e_MeResult::E_ME_INVALID_STATE;
	if (nullptr != mClientInstance.get()) {
		eResult = mClientInstance->flush();
	}

	RadioHALCyclicLog::outputHALRADIOResultParam( RadioHALCyclicLog::C_LOGID_LIBRADIOAUDIOBRIDGE_AUDIOOUTPUTFLUSH, static_cast<int32_t>(eResult));
	if (RadioAudio::RadioAudioDaemon::V1_0::e_MeResult::E_ME_OK != eResult) {
		ALOGV("LibRadioAudioBridge::%s(): error!(%d)\n", __func__, eResult);
	}
    return ret;
}

// ***************************************************************************
// @~english
// Write audio data<br>
// @brief		Write audio data
// @param		[I] buffer buffer address
// @param		[I] numFrames num of frame
// @return		int write size
// @~japanese
// Audioデータ書き込み<br>
// @brief		Audioデータ書き込み
// @param		[I] buffer buffer address
// @param		[I] numFrames num of frame
// @return		int write size
// @~    
int LibRadioAudioBridge::write(const void *buffer, size_t numFrames)
{
	ssize_t actual;
	struct timespec timeout = {
		.tv_sec = 1,
		.tv_nsec = 0
	};

	if (0 == m_HidlStatus) {
		actual = m_pwriter->write(buffer, numFrames, &timeout);
		if(C_AUDIODATA_OUT_VAL <= m_AudioDataSizeOutCnt) {
			m_AudioDataSizeOutCnt = 0U;
			ALOGV("LibAudioBridge wrote actual = %zd numFrames = %zu\n", actual, numFrames);
			RadioHALCyclicLog::outputHALRADIOINTU32Param(RadioHALCyclicLog::C_LOGID_LIBRADIOAUDIOBRIDGE_AUDIOWRITE, static_cast<int64_t>(actual), numFrames);
		} else {
			m_AudioDataSizeOutCnt++;
		}
		if (0 <= actual) {
			if (static_cast<size_t>(actual) != numFrames) {
				ALOGV("LibAudioBridge wrote unexpected actual = %zd\n", actual);
				RadioHALCyclicLog::outputHALRADIOINTParam( RadioHALCyclicLog::C_LOGID_LIBRADIOAUDIOBRIDGE_WRITEUNEXPECTED, static_cast<int64_t>(actual) );
			}
		} else {
			ALOGV("LibAudioBridge wrote error actual = %zd\n", actual);
			RadioHALCyclicLog::outputHALRADIOINTParam( RadioHALCyclicLog::C_LOGID_LIBRADIOAUDIOBRIDGE_WRITEERROR, static_cast<int64_t>(actual) );
		}
	} else {
		ALOGV("LibAudioBridge HIDL(RadioAudioDaemon) error(%d)", m_HidlStatus);
		actual = static_cast<ssize_t>(m_HidlStatus);
	}

    return actual;
}

// ***************************************************************************
// @~english
// changeReadWriteSize<br>
// @brief		changeReadWriteSize
// @param		[I] frameSize : Audioformat
// @~japanese
// Audioデータ読み/書き込みサイズ変更<br>
// @brief		読み書きサイズ変更
// @param		[I] frameSize : Audioformat
// @~
ELibRadioAudioBridgeResult LibRadioAudioBridge::changeReadWriteSize(int32_t frameSize)
{
	if (nullptr != mClientInstance.get()) {
		(void)mClientInstance->changeReadWriteSize(frameSize);
	}
	return ELibRadioAudioBridgeResult::RESULT_OK;
}

// ***************************************************************************
// @~english
// Open audio output library<br>
// @brief		Open audio output library
// @param		[I] audioFormat audio format
// @param		[I] samplingRate samplingRate
// @param		[I] channelCount channel count
// @return		ELibRadioAudioBridgeResult result
// @~japanese
// Audio出力ライブラリオープン処理<br>
// @brief		Audio出力ライブラリオープン処理
// @param		[I] audioFormat audio format
// @param		[I] samplingRate samplingRate
// @param		[I] channelCount channel count
// @return		ELibRadioAudioBridgeResult result
// @~
ELibRadioAudioBridgeResult LibRadioAudioBridge::audioOpenFMStream(int32_t audioFormat, int32_t samplingRate, int32_t channelCount)
{
	ALOGV("LibRadioAudioBridge::%s():\n", __func__);
	auto ret = ELibRadioAudioBridgeResult::RESULT_OK;

	RadioAudio::RadioAudioDaemon::V1_0::e_AudioFormat format = RadioAudio::RadioAudioDaemon::V1_0::e_AudioFormat::E_ME_FORMAT_S16LE;
	if (audioFormat == C_AUDIO_FORMAT_S16LE) {
		format = RadioAudio::RadioAudioDaemon::V1_0::e_AudioFormat::E_ME_FORMAT_S16LE;
	} else {
		format = RadioAudio::RadioAudioDaemon::V1_0::e_AudioFormat::E_ME_FORMAT_OTHER;
	}

	RadioAudio::RadioAudioDaemon::V1_0::e_MeResult eResult = RadioAudio::RadioAudioDaemon::V1_0::e_MeResult::E_ME_INVALID_STATE;
	if (nullptr != mClientInstance.get()) {
		eResult = mClientInstance->openFMStream(format, samplingRate, channelCount);
	}
	if (RadioAudio::RadioAudioDaemon::V1_0::e_MeResult::E_ME_INVALID_STATE == eResult) {
		ALOGV("LibRadioAudioBridge::%s(): error!(%d)\n", __func__, eResult);
		ret = ELibRadioAudioBridgeResult::RESULT_ERR;
	}

	return ret;
}

// ***************************************************************************
// @~english
// Close audio output library<br>
// @brief		Close audio output library
// @return		ELibRadioAudioBridgeResult result
// @~japanese
// Audio出力ライブラリクローズ処理<br>
// @brief		Audio出力ライブラリオープン処理
// @return		ELibRadioAudioBridgeResult result
// @~
ELibRadioAudioBridgeResult LibRadioAudioBridge::audioCloseFMStream()
{
	ALOGV("LibRadioAudioBridge::%s():\n", __func__);
	auto ret = ELibRadioAudioBridgeResult::RESULT_OK;

	RadioAudio::RadioAudioDaemon::V1_0::e_MeResult eResult = RadioAudio::RadioAudioDaemon::V1_0::e_MeResult::E_ME_INVALID_STATE;
	if (nullptr != mClientInstance.get()) {
		eResult = mClientInstance->closeFMStream();
	}
	if (RadioAudio::RadioAudioDaemon::V1_0::e_MeResult::E_ME_INVALID_STATE == eResult) {
		ALOGV("LibRadioAudioBridge::%s(): error!(%d)\n", __func__, eResult);
		ret = ELibRadioAudioBridgeResult::RESULT_ERR;
	}

	return ret;
}

// ***************************************************************************
/// @~english
// Start audio output<br>
// @brief		Start audio output
// @return		ELibRadioAudioBridgeResult result
// @~japanese
// Audio出力開始<br>
// @brief		Audio出力開始
// @return		ELibRadioAudioBridgeResult result
// @~
ELibRadioAudioBridgeResult LibRadioAudioBridge::startFMStream()
{
	ALOGV("LibRadioAudioBridge::%s():\n", __func__);
	auto ret = ELibRadioAudioBridgeResult::RESULT_OK;
	if (nullptr != mClientInstance.get()) {
		mClientInstance->startFMStream();
	}
	return ret;
}

// ***************************************************************************
// @~english
// Stop audio output<br>
// @brief		Stop audio output
// @return		ELibRadioAudioBridgeResult result
// @~japanese
// Audio出力停止<br>
// @brief		Audio出力停止
// @return		ELibRadioAudioBridgeResult result
// @~
ELibRadioAudioBridgeResult LibRadioAudioBridge::stopFMStream()
{
	ALOGV("LibAudioBridge::%s():\n", __func__);
	auto ret = ELibRadioAudioBridgeResult::RESULT_OK;
	android::hardware::Return<RadioAudio::RadioAudioDaemon::V1_0::e_MeResult> result = RadioAudio::RadioAudioDaemon::V1_0::e_MeResult::E_ME_INVALID_STATE;
	if (nullptr != mClientInstance.get()) {
		result = mClientInstance->stopFMStream();
	}
    if (false == result.isOk()) {
    	ALOGV("LibAudioBridge::%s hidl error:\n", __func__);
    }
	return ret;
}

// ***************************************************************************
// @~english
// Write audio data<br>
// @brief		Write audio data
// @param		[I] buffer buffer address
// @param		[I] numFrames num of frame
// @return		int write size
// @~japanese
// Audioデータ書き込み<br>
// @brief		Audioデータ書き込み
// @param		[I] buffer buffer address
// @param		[I] numFrames num of frame
// @return		int write size
// @~
int LibRadioAudioBridge::readFMStream(char* buffer, uint32_t size)
{
	//ALOGV("LibRadioAudioBridge::%s():\n", __func__);

	ssize_t actual;
	struct timespec timeout = {
		.tv_sec = 0,
		.tv_nsec = 100000000
	};

	if ((nullptr != m_preaderfm) && (-1000 != m_HidlStatus)){
		actual = m_preaderfm->read(buffer, size, &timeout);
	
#ifdef FMPCM_FILE_DUMP
		FILE* fout = fopen("/data/vendor/broadcastradio/LibRadioAudioBridge.bin", "a");
		fwrite(buffer, 1, size, fout);
		fclose(fout);
#endif // FMPCM_FILE_DUMP
	
		ALOGV("%s read actual = %zd\n", __func__, actual);
		if (-ETIMEDOUT == actual) {
			ALOGW("%s read timed out\n", __func__);
		} else if (0 > actual) {
			ALOGW("%s read unexpected actual = %zd\n", __func__, actual);
		}
	} else {
		actual = -1;
		ALOGW("%s cannot call audio utils fifo reader:read()\n", __func__);
	}
	
	return actual;
}

// ***************************************************************************
// @~english
// changeReadWriteSize<br>
// @brief		changeReadWriteSize
// @param		[I] frameSize : Audioformat
// @~japanese
// Audioデータ読み/書き込みサイズ変更<br>
// @brief		読み書きサイズ変更
// @param		[I] frameSize : Audioformat
// @~
ELibRadioAudioBridgeResult LibRadioAudioBridge::changeReadWriteSizeFMStream(int32_t frameSize)
{
	if (nullptr != mClientInstance.get()) {
		(void)mClientInstance->changeReadWriteSize(frameSize);
	}
	return ELibRadioAudioBridgeResult::RESULT_OK;
}

// ***************************************************************************
// @~english
// Obtain client instance<br>
// @brief		Obtain client instance
// @return		abrgd::IBroadcastRadioAudio client instance
// @~japanese
// Clientインスタンス取得<br>
// @brief		Clientインスタンス取得
// @return		abrgd::IBroadcastRadioAudio client instance
// @~
android::sp<abrgd::IBroadcastRadioAudio> LibRadioAudioBridge::obtainClientInstance()
{
	android::sp<abrgd::IBroadcastRadioAudio> instance = nullptr;

	while (instance == nullptr) {
		instance = abrgd::IBroadcastRadioAudio::getService();
		if (instance == nullptr) {
			struct timespec req;
			req.tv_sec  = 1;
			req.tv_nsec = 0;

			struct timespec rem;
			rem.tv_sec  = 0;
			rem.tv_nsec = 0;

			while (0 > nanosleep(&req, &rem)){
				if ((0 == rem.tv_sec) && (0 == rem.tv_nsec)) {
					break;
				}
				req = rem;
				rem.tv_sec  = 0;
				rem.tv_nsec = 0;
			}
		}
	}

	return instance;
}

// ***************************************************************************
// @~english
// Stop service process<br>
// @brief		Stop service process
// @param		[I] 
// @param		[I] 
// @~japanese
// サービスプロセス停止処理<br>
// @brief		サービスプロセス停止処理
// @param		[I] 
// @param		[I] 
// @~  
void LibRadioAudioBridge::serviceDied(uint64_t, const android::wp<::android::hidl::base::V1_0::IBase>&)
{
	ALOGV("LibAudioBridge::%s", __func__);
	m_HidlStatus = -1000;	// error
	(void)mClientInstance->unlinkToDeath(mSpToThis);
	
    mClientInstance.clear();
	mClientInstance = nullptr;
}

}  // namespace libRadioaudiobridge
}  // namespace broadcastRadioAudio
}  // namespace nativeservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
