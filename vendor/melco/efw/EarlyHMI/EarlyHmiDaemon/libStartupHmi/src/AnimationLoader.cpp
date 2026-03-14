/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "OperationOverflow.h"
#include <AnimationLoader.h>
#include <EarlyHMIDaemonLog.h>
#include <FrameUnpacker.h>
#include <IFactoryAnimationLoader.h>
#include <IFrame.h>
#include <IFrameUnpacker.h>
#include <system/SystemContext.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

namespace {
const uint8_t NUM_THREADS = 4;
}  // namespace

struct AnimationLoader::AnimationLoader_t {
    AnimationLoader_t()
        : mCurInFrame(0)
        , mCurOutFrame(0)
        , mWidth(0)
        , mHeight(0)
        , mFps(0)
        , mNum_frames(0)
        , mBuffer(nullptr)
        , mExist(true)
    {
    }

    ~AnimationLoader_t()
    {
        if (mBuffer) {
            free(mBuffer);
        }
    }

    uint32_t mCurInFrame;
    uint32_t mCurOutFrame;
    uint32_t mWidth;
    uint32_t mHeight;
    uint32_t mFps;
    uint32_t mNum_frames;
    std::mutex mInFrameLock;
    uint8_t* mBuffer;
    std::vector<std::shared_ptr<IFrameUnpacker>> mUnpackers;
    std::shared_ptr<IFrame> mFrames;
    bool mExist;
};

/*
 * @brief reads info about the compressed file
 * @param filename file path to read data from
 */
AnimationLoader::AnimationLoader(const std::string& filename,
                                 IFactoryAnimationLoader& factoryAnimationLoader)
    : m_impl(nullptr)
{
    m_impl = std::make_unique<AnimationLoader_t>();
    m_impl->mBuffer = SystemContext::getArchiveReader().readFile(filename);
    if (m_impl->mBuffer) {
        m_impl->mWidth = SystemContext::getArchiveReader().getWidth();
        m_impl->mHeight = SystemContext::getArchiveReader().getHeight();
        m_impl->mFps = SystemContext::getArchiveReader().getFps();
        m_impl->mNum_frames = SystemContext::getArchiveReader().getNumFrames();
        parseBuffer(factoryAnimationLoader);
    }
    else {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::AnimationLoader_failed_to_read_buffer);
        m_impl = nullptr;
    }
}

/*
 * @brief free used resources
 */
AnimationLoader::~AnimationLoader()
{
    if (m_impl && m_impl->mExist) {
        stop();
    }
}

void AnimationLoader::stop()
{
    if (!m_impl) {
        return;
    }

    {
        std::lock_guard<std::mutex> lock(m_impl->mInFrameLock);
        m_impl->mExist = false;
    }

    for (auto it = m_impl->mUnpackers.begin(); it != m_impl->mUnpackers.end(); ++it) {
        getNextFrame();
        releaseFrame();
    }

    m_impl->mUnpackers.clear();
}

uint32_t AnimationLoader::getHeight() const { return (m_impl ? m_impl->mHeight : 0); }

uint32_t AnimationLoader::getWidth() const { return (m_impl ? m_impl->mWidth : 0); }

uint32_t AnimationLoader::getNumOfFrames() const { return (m_impl ? m_impl->mNum_frames : 0); }

uint32_t AnimationLoader::getFps() const { return (m_impl ? m_impl->mFps : 0); }

uint32_t AnimationLoader::getIndexOfFrame() const { return (m_impl ? m_impl->mCurOutFrame : 0); }

bool AnimationLoader::isLastFrame() const
{
    return (m_impl ? (m_impl->mNum_frames == m_impl->mCurOutFrame) : false);
}

/*!
 * @return pointer to the decoded data of the next frame
 */
unsigned char* AnimationLoader::getNextFrame()
{
    unsigned char* ret = nullptr;

    if (!m_impl) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::AnimationLoader_impl_or_header_is_nullptr);
        return ret;
    }
    if (m_impl->mUnpackers.empty()) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::AnimationLoader_unpackers_are_empty);
        return ret;
    }
    if (m_impl->mCurOutFrame == m_impl->mNum_frames) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::AnimationLoader_no_more_frames);
        return ret;
    }

    return m_impl->mFrames->getOutBuffer(m_impl->mCurOutFrame);
}

IFrameTask* AnimationLoader::getTask()
{
    std::lock_guard<std::mutex> lock(m_impl->mInFrameLock);

    if (m_impl->mExist && (m_impl->mCurInFrame < m_impl->mNum_frames)) {
        return m_impl->mFrames->getFrameTaskByIndex(m_impl->mCurInFrame++);
    }

    return nullptr;
}

void AnimationLoader::releaseFrame()
{
    if (m_impl->mCurOutFrame < m_impl->mNum_frames) {
        m_impl->mFrames->releaseOutBuffer(m_impl->mCurOutFrame++);
    }
}

void AnimationLoader::parseBuffer(IFactoryAnimationLoader& factoryAnimationLoader)
{
    m_impl->mFrames = factoryAnimationLoader.generateFrameTasks(m_impl->mNum_frames);
    uint32_t offset = 0;
    for (uint32_t i = 0; i < m_impl->mNum_frames; ++i) {
        // Size of frame
        uint32_t compressedSize = *((uint32_t*)(m_impl->mBuffer + offset));
        overflow::isAdd(offset, (unsigned int)4, offset);

        // Padding between two frames
        uint32_t padding = *((uint32_t*)(m_impl->mBuffer + offset));
        overflow::isAdd(offset, (unsigned int)4, offset);

        IFrameTask* frameTask = m_impl->mFrames->getFrameTaskByIndex(i);
        frameTask->setInBuffer(m_impl->mBuffer + offset, compressedSize);
        frameTask->setIndex(i);

        overflow::isAdd(offset, compressedSize, offset);
        overflow::isAdd(offset, padding, offset);
    }

    uint32_t countThreads = NUM_THREADS;
    if (m_impl->mNum_frames < countThreads) {
        countThreads = 1;
    }
    for (uint32_t i = 0; i < countThreads; ++i) {
        std::shared_ptr<IFrameUnpacker> frameUnpacker =
            factoryAnimationLoader.generateFrameUnpacker(m_impl->mWidth * m_impl->mHeight, *this,
                                                         i);
        if (frameUnpacker) {
            m_impl->mUnpackers.push_back(frameUnpacker);
        }
        else {
            MLOGW(impl::LogFuncId::EARLYHMI,
                  impl::LogId::AnimationLoader_failed_create_frameunpacker);
        }
    }
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
