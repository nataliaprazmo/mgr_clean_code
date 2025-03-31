package tomasz.test.observers;

public interface LogSubject {
    void subscribe(LogObserver observer);
    void unsubscribe(LogObserver observer);
    void notifyObservers(String message);
}
