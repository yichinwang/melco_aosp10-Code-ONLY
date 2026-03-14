/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "system_call_substitutor.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

std::shared_ptr<SystemCallsSubstitutor> SystemCallsSubstitutor::me_ = nullptr;

std::shared_ptr<SystemCallsSubstitutor> SystemCallsSubstitutor::getInstance(
    std::initializer_list<std::shared_ptr<ISubstituteFile>> list)
{
    if (me_ == nullptr) {
        me_ = std::make_shared<SystemCallsSubstitutor>();
    }
    if (list.size() > 0) {
        me_->setSubstitutors(list);
    }
    return me_;
}

SystemCallsSubstitutor::~SystemCallsSubstitutor() {}

void SystemCallsSubstitutor::apply() { testutils::system_methods.set(*this); }

void SystemCallsSubstitutor::misuse() { testutils::system_methods.reset(); }

std::shared_ptr<ISubstituteFile> SystemCallsSubstitutor::getImplementationByName(std::string name)
{
    return imitators_[name];
}

void SystemCallsSubstitutor::setSubstitutors(
    std::initializer_list<std::shared_ptr<ISubstituteFile>> list)
{
    for (StrMap::iterator it = imitators_.begin(); it != imitators_.end(); ++it) {
        it->second = nullptr;
    }
    imitators_.clear();

    for (IntMap::iterator it = imit_by_fd_.begin(); it != imit_by_fd_.end(); ++it) {
        it->second = nullptr;
    }
    imit_by_fd_.clear();

    for (const std::shared_ptr<ISubstituteFile>& i : list) {
        if (!imitators_.insert(std::make_pair(i->getFileName(), i)).second) {
            imitators_[i->getFileName()] = i;
        }

        if (!imit_by_fd_.insert(std::make_pair(i->getFileDescriptor(), i)).second) {
            imit_by_fd_[i->getFileDescriptor()] = i;
        }
    }
}

ssize_t SystemCallsSubstitutor::read(int __fd, void* __buf, size_t __n)
{
    ssize_t rz = 0;
    if (imit_by_fd_[__fd] != nullptr) {
        rz = imit_by_fd_[__fd]->read(__fd, __buf, __n);
    }
    return rz;
}

ssize_t SystemCallsSubstitutor::write(int __fd, const void* __buf, size_t __n)
{
    ssize_t rz = -1;
    if (imit_by_fd_[__fd] != nullptr) {
        rz = imit_by_fd_[__fd]->write(__fd, __buf, __n);
    }
    return static_cast<ssize_t>(rz);
}

int SystemCallsSubstitutor::open(const char* __file, int, va_list)
{
    int fd = -1;
    if (imitators_[__file] != nullptr) {
        fd = imitators_[__file]->getFileDescriptor();
    }
    else {
        fprintf(stderr, "subst unsupported file %s\n", __file);
    }
    return fd;
}

int SystemCallsSubstitutor::ioctl(int __fd, unsigned long __request, va_list ar)
{
    int ret = 1;
    if (imit_by_fd_[__fd] != nullptr) {
        ret = imit_by_fd_[__fd]->ioctl(__fd, __request, ar);
    }
    return ret;
}

int SystemCallsSubstitutor::close(int) { return 0; }

int SystemCallsSubstitutor::poll(pollfd* /*pollfd*/, nfds_t /*__nfds*/, int /*__timeout*/)
{
    return pollSubstitutor_.retVal;
}

int SystemCallsSubstitutor::gettimeofday(timeval* tv, struct timezone* tz)
{
    int retval = 0;
    if (timeSubstitutor_.use) {
        if (tv) {
            *tv = timeSubstitutor_.timeValue;
        }

        if (tz) {
            *tz = timeSubstitutor_.timeZone;
        }
        retval = timeSubstitutor_.timeReturnValue;
    }

    return retval;
}

void SystemCallsSubstitutor::setTimeofdayReturnValues(const timeval& tv,
                                                      const struct timezone& tz,
                                                      int ret,
                                                      bool isApplyed)
{
    timeSubstitutor_.use = isApplyed;
    timeSubstitutor_.timeZone = tz;
    timeSubstitutor_.timeValue = tv;
    timeSubstitutor_.timeReturnValue = ret;
}

void SystemCallsSubstitutor::setPollRetVal(int retval) { pollSubstitutor_.retVal = retval; }

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
