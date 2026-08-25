package dev.scx.lock;

/// KeyedLock
///
/// @author scx567888
/// @version 0.0.1
public interface KeyedLock<T> {

    void lock(T key);

    void unlock(T key);

}
