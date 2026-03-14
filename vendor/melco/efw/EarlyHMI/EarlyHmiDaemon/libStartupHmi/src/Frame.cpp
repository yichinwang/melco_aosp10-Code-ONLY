/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <Frame.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

void FrameTask::setInBuffer(unsigned char* inbuf, uint32_t insize)
{
    m_inbuf = inbuf;
    m_insize = insize;
}

void FrameTask::performUnpack(const UnpackFunction& unpack)
{
    unsigned char* outbuf = nullptr;
    outbuf = unpack(m_inbuf, m_insize);
    m_unpacking.set_value(outbuf);
    m_release.get_future().wait();
}

unsigned char* FrameTask::getOutBuffer() { return m_unpacking.get_future().get(); }
void FrameTask::releaseOutBuffer() { m_release.set_value(); }

void FrameTask::setIndex(int index) { m_index = index; }
int FrameTask::getIndex() { return m_index; }

Frame::Frame(uint32_t size)
    : m_Frames(size)
{
}

IFrameTask* Frame::getFrameTaskByIndex(uint32_t index)
{
    if (index < m_Frames.size())
        return &m_Frames[index];
    return nullptr;
}

unsigned char* Frame::getOutBuffer(uint32_t index)
{
    if (index < m_Frames.size())
        return m_Frames[index].getOutBuffer();
    return nullptr;
}

void Frame::releaseOutBuffer(uint32_t index)
{
    if (index < m_Frames.size())
        m_Frames[index].releaseOutBuffer();
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
