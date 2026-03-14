package com.siriusxm.emma.generated;

import static org.powermock.api.mockito.PowerMockito.mock;

public class ISportsService extends IService {

    private transient long swigCPtr;
    private transient boolean swigCMemOwnDerived;

    protected ISportsService(long cPtr, boolean cMemoryOwn) {
    }

    protected static long getCPtr(ISportsService obj) {
        return 0L;
    }

    protected void swigSetCMemOwn(boolean own) {
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
    }

    protected void swigDirectorDisconnect() {
    }

    public void swigReleaseOwnership() {
    }

    public void swigTakeOwnership() {
    }

    public StatusCode getSportsLiveEventListAsync(VectorSportsEvent eventList) {
        return mock(StatusCode.class);
    }

    public StatusCode getSportsAllEventListAsync(VectorSportsEvent eventList) {
        return null;
    }

    public StatusCode getChannelListAsync(VectorSportsChannel channelList) {
        return null;
    }

    public StatusCode getLeagueListAsync(SportsLeaguesList leagueList) {
        return null;
    }

    public StatusCode getTeamByKeyAsync(SportsTeam sportsTeam, StringType key) {
        return null;
    }

    public static String getServiceTypeName() {
        return null;
    }

    public ServiceStatus addServiceListener(IServiceListenerWeakPtr listener) {
        return null;
    }

    public ServiceStatus removeServiceListener(IServiceListenerWeakPtr listener) {
        return null;
    }

    public ServiceStatus startService() {
        return null;
    }

    public ServiceStatus stopService() {
        return null;
    }

    public ServiceStatus getServiceConfiguration(SWIGTYPE_p_std__shared_ptrT_sxm__emma__IServiceConfiguration_t config) {
        return null;
    }

    public ServiceStatus setServiceConfiguration(SWIGTYPE_p_std__shared_ptrT_sxm__emma__IServiceConfiguration_t config) {
        return null;
    }

    public ServiceStatus getServiceState(ServiceStateScalar state) {
        return null;
    }

    public String getServiceName() {
        return "";
    }

    public StdStringList getServiceInterfaces() {
        return null;
    }

    public ServiceVersion getServiceVersion() {
        return null;
    }

    public ServiceInfo getServiceInfo() {
        return null;
    }

    public ServiceId getServiceId() {
        return  null;
    }

    public ServiceStatus forceUpdate() {
        return null;
    }

    public ISportsService() {
    }

    public static final class SportsServiceEvent {
        public final int swigValue() {
            return 0;
        }

        public String toString() {
            return "";
        }

        public static ISportsService.SportsServiceEvent swigToEnum(int swigValue) {
            return null;
        }

        private SportsServiceEvent(String swigName) {

        }

        private SportsServiceEvent(String swigName, int swigValue) {
        }

        private SportsServiceEvent(String swigName, ISportsService.SportsServiceEvent swigEnum) {
        }

        static {
        }
    }
}
