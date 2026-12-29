package net.yezon.theabyss.util;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.jspecify.annotations.Nullable;

public final class CaptureStack<T> {
    private final ArrayDeque<List<T>> frames = new ArrayDeque<>();

    public List<T> begin() {
        List<T> frame = new ArrayList<>();
        this.frames.push(frame);
        return frame;
    }

    public boolean isCapturing() {
        return !this.frames.isEmpty();
    }

    public boolean add(T item) {
        List<T> top = this.frames.peek();
        if (top == null) {
            return false;
        }
        top.add(item);
        return true;
    }

    public boolean remove(T item) {
        List<T> top = this.frames.peek();
        return top != null && top.remove(item);
    }

    public @Nullable List<T> end() {
        return this.frames.poll();
    }

    public List<T> end(@Nullable List<T> expectedFrame) {
        if (expectedFrame == null) {
            return List.of();
        }
        if (this.frames.peek() == expectedFrame) {
            this.frames.pop();
            return expectedFrame;
        }
        Iterator<List<T>> iterator = this.frames.iterator();
        while (iterator.hasNext()) {
            if (iterator.next() == expectedFrame) {
                iterator.remove();
                return expectedFrame;
            }
        }
        return List.of();
    }

    public void abort(@Nullable List<T> expectedFrame) {
        if (expectedFrame != null) {
            this.end(expectedFrame);
        }
    }
}
