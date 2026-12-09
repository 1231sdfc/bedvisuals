package dev.bedvisuals.core;

import java.util.ArrayDeque;
import java.util.Deque;

public final class CpsTracker {
    public static final CpsTracker INSTANCE = new CpsTracker();
    private final Deque<Long> leftClicks = new ArrayDeque<Long>();
    private final Deque<Long> rightClicks = new ArrayDeque<Long>();

    private CpsTracker() {
    }

    public void recordLeftClick() {
        long now = System.currentTimeMillis();
        synchronized (this.leftClicks) {
            this.leftClicks.addLast(now);
            prune(this.leftClicks, now);
        }
    }

    public void recordRightClick() {
        long now = System.currentTimeMillis();
        synchronized (this.rightClicks) {
            this.rightClicks.addLast(now);
            prune(this.rightClicks, now);
        }
    }

    public int getLeftCps() {
        long now = System.currentTimeMillis();
        synchronized (this.leftClicks) {
            prune(this.leftClicks, now);
            return this.leftClicks.size();
        }
    }

    public int getRightCps() {
        long now = System.currentTimeMillis();
        synchronized (this.rightClicks) {
            prune(this.rightClicks, now);
            return this.rightClicks.size();
        }
    }

    private static void prune(Deque<Long> deque, long now) {
        while (!deque.isEmpty() && now - deque.peekFirst() > 1000L) {
            deque.removeFirst();
        }
    }
}
