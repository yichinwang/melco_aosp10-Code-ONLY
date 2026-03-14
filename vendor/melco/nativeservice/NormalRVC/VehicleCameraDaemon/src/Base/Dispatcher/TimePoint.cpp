/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TimePoint.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

constexpr static const timespec TIMESPEC_MAX{
    .tv_sec = std::numeric_limits<time_t>::max(),
    .tv_nsec = 999999999L,  // valid values are [0, 999999999]
};

TimePoint TimePoint::max() { return TimePoint{TIMESPEC_MAX}; }

timespec TimePoint::timepointToTimespec(
    const std::chrono::time_point<std::chrono::steady_clock>& timepoint)
{
    timespec ts;
    auto drtn = timepoint.time_since_epoch();
    std::chrono::seconds s = std::chrono::duration_cast<std::chrono::seconds>(drtn);
    std::chrono::nanoseconds ns = std::chrono::duration_cast<std::chrono::nanoseconds>(drtn);
    ts.tv_sec = s.count();
    ts.tv_nsec = (ns - std::chrono::duration_cast<std::chrono::nanoseconds>(s)).count();
    return ts;
}

bool operator<(const TimePoint& timePoint1, const TimePoint& timePoint2)
{
    bool res{false};
    if (timePoint1.mTimepoint.tv_sec == timePoint2.mTimepoint.tv_sec) {
        res = timePoint1.mTimepoint.tv_nsec < timePoint2.mTimepoint.tv_nsec;
    }
    else {
        res = timePoint1.mTimepoint.tv_sec < timePoint2.mTimepoint.tv_sec;
    }
    return res;
}

bool operator<=(const TimePoint& timePoint1, const TimePoint& timePoint2)
{
    bool res{false};
    if (timePoint1.mTimepoint.tv_sec == timePoint2.mTimepoint.tv_sec) {
        res = timePoint1.mTimepoint.tv_nsec <= timePoint2.mTimepoint.tv_nsec;
    }
    else {
        res = timePoint1.mTimepoint.tv_sec <= timePoint2.mTimepoint.tv_sec;
    }
    return res;
}

bool operator==(const TimePoint& timePoint1, const TimePoint& timePoint2)
{
    return timePoint1.mTimepoint.tv_sec == timePoint2.mTimepoint.tv_sec &&
           timePoint1.mTimepoint.tv_nsec == timePoint2.mTimepoint.tv_nsec;
}

bool operator>(const TimePoint& timePoint1, const TimePoint& timePoint2)
{
    bool res{false};
    if (timePoint1.mTimepoint.tv_sec == timePoint2.mTimepoint.tv_sec) {
        res = timePoint1.mTimepoint.tv_nsec > timePoint2.mTimepoint.tv_nsec;
    }
    else {
        res = timePoint1.mTimepoint.tv_sec > timePoint2.mTimepoint.tv_sec;
    }
    return res;
}

bool operator>=(const TimePoint& timePoint1, const TimePoint& timePoint2)
{
    bool res{false};
    if (timePoint1.mTimepoint.tv_sec == timePoint2.mTimepoint.tv_sec) {
        res = timePoint1.mTimepoint.tv_nsec >= timePoint2.mTimepoint.tv_nsec;
    }
    else {
        res = timePoint1.mTimepoint.tv_sec >= timePoint2.mTimepoint.tv_sec;
    }
    return res;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
