package dev.scx.lock.test;

import dev.scx.lock.DefaultKeyedLock;
import dev.scx.lock.KeyedLock;
import org.testng.annotations.Test;

public class KeyedLockTest {

    private static final KeyedLock<Integer> keyedLock = new DefaultKeyedLock<>();

    public static void main(String[] args) {
        test1();
    }

    @Test
    public static void test1() {
        Thread.ofVirtual().start(() -> doSomeThing(1));
        Thread.ofVirtual().start(() -> doSomeThing(2));
        Thread.ofVirtual().start(() -> doSomeThing(3));
        Thread.ofVirtual().start(() -> doSomeThing(4));

        //触发锁
        Thread.ofVirtual().start(() -> doSomeThing(1));
        Thread.ofVirtual().start(() -> doSomeThing(1));
        Thread.ofVirtual().start(() -> doSomeThing(1));
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public static void doSomeThing(int a) {
        keyedLock.lock(a);
        System.out.println(a + " " + System.currentTimeMillis());
        //延迟释放锁
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        Thread.ofVirtual().start(() -> {
            keyedLock.unlock(a);
        });
    }

}
