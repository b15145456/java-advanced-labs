public class Main {
    interface AlarmPolicy { boolean shouldNotify(int severity); }
    interface Notifier { void send(String id); }
    static class AlarmService {
        AlarmService(AlarmPolicy policy, Notifier notifier) { /* TODO */ }
        boolean handle(String id,int severity) { throw new UnsupportedOperationException("TODO"); }
    }
}
