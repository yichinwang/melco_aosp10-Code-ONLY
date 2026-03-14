/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "isubstitutefile.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

ISubstituteFile::~ISubstituteFile() {}

ISubstituteFile::ISubstituteFile(std::string name, int file_descriptor)
    : file_name_(name)
    , file_descriptor_(file_descriptor)
{
}

void ISubstituteFile::addSubstData(SubstituteQueue id, const std::vector<uint8_t>& data)
{
    que* p = getQueue(id);

    if (p != nullptr) {
        p->push(data);
    }
}

void ISubstituteFile::clearSubstData(SubstituteQueue id)
{
    que* p = getQueue(id);

    if (p != nullptr && !p->empty()) {
        que empty;
        p->swap(empty);
    }
}

const std::string& ISubstituteFile::getFileName() const { return file_name_; }

const int& ISubstituteFile::getFileDescriptor()
{
    if (on_get_descriptor_ != nullptr) {
        uint8_t type = SubstituteQueue::open;
        on_get_descriptor_(type);
    }
    return file_descriptor_;
}

void ISubstituteFile::popQueueItem(SubstituteQueue id, std::vector<uint8_t>& data)
{
    que* p = getQueue(id);
    data.clear();

    if (p != nullptr && !p->empty()) {
        std::copy(p->front().begin(), p->front().end(), std::back_inserter(data));
        p->pop();
    }
}

ISubstituteFile::que* ISubstituteFile::getQueue(SubstituteQueue id)
{
    que* p = nullptr;

    switch (id) {
    case SubstituteQueue::read: {
        p = &queue_rd_;
    } break;
    case SubstituteQueue::write: {
        p = &queue_wr_;
    } break;
    case SubstituteQueue::ioctl: {
        p = &queue_ioctl_;
    } break;
    case SubstituteQueue::open: {
    } break;
    }
    return p;
}

void ISubstituteFile::setFileDescriptor(int fd) { file_descriptor_ = fd; }

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
