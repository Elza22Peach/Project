import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
public class DeadLockExample {

    private Lock lock1 = new ReentrantLock(true);
    private Lock lock2 = new ReentrantLock(true);

public void operation1() {
    lock1.lock();
    try {
        System.out.println("lock1 acquired, waiting to acquire lock2.");
        Thread.sleep(50);
        lock2.lock();
        try {
            System.out.println("lock2 acquired");
            System.out.println("executing first operation.");
        } finally {
            lock2.unlock();
        }
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new RuntimeException(e);
    } finally {
        lock1.unlock();
    }
}
    public void operation2() {
        lock2.lock();
        try {
            System.out.println("lock2 acquired, waiting to acquire lock1.");
            Thread.sleep(50);
            lock1.lock();
            try {
                System.out.println("lock1 acquired");
                System.out.println("executing first operation.");
            } finally {
                lock1.unlock();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } finally {
            lock2.unlock();
        }
    }

    public static void main(String[] args) {
        DeadLockExample livelock = new DeadLockExample();
        new Thread(livelock::operation1,"T1").start();
        new Thread(livelock::operation2,"T2").start();
    }
}