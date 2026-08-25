package dev.scx.lock;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

/// 基于 Key 的锁, 使用 Semaphore 以支持多线程的 访问.
///
/// @param <T> KEY
/// @author scx567888
/// @version 0.0.1
public final class DefaultKeyedLock<T> implements KeyedLock<T> {

    private final Function<T, Semaphore> semaphoreBuilder;
    private final ConcurrentHashMap<T, SemaphoreWrapper> semaphoreMap;

    public DefaultKeyedLock() {
        this((k) -> new Semaphore(1, true));
    }

    public DefaultKeyedLock(Function<T, Semaphore> semaphoreBuilder) {
        this.semaphoreBuilder = semaphoreBuilder;
        this.semaphoreMap = new ConcurrentHashMap<>();
    }

    @Override
    public void lock(T key) {
        var l = semaphoreMap.computeIfAbsent(key, (k) -> new SemaphoreWrapper(semaphoreBuilder.apply(k)));
        l.queueLength.incrementAndGet();
        l.semaphore.acquireUninterruptibly();
    }

    @Override
    public void unlock(T key) {
        var l = semaphoreMap.get(key);
        if (l != null) {
            l.semaphore.release();
            if (l.queueLength.decrementAndGet() == 0) {
                semaphoreMap.remove(key, l);
            }
        }
    }

    private static final class SemaphoreWrapper {

        private final Semaphore semaphore;

        /// 因为 Semaphore 的 getQueueLength() 不保证并发 所以这里使用 单独的计数器
        private final AtomicInteger queueLength;

        private SemaphoreWrapper(Semaphore semaphore) {
            this.semaphore = semaphore;
            this.queueLength = new AtomicInteger(0);
        }

    }

}
