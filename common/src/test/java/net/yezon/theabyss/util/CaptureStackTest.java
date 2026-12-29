package net.yezon.theabyss.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class CaptureStackTest {
    @Test
    void emptyStackRejectsAddsAndRemovals() {
        CaptureStack<String> stack = new CaptureStack<>();
        assertFalse(stack.isCapturing());
        assertFalse(stack.add("a"));
        assertFalse(stack.remove("a"));
        assertNull(stack.end());
    }

    @Test
    void nestedFramesStayIsolatedAndAbortLeavesOuterIntact() {
        CaptureStack<String> stack = new CaptureStack<>();
        List<String> outer = stack.begin();
        assertTrue(stack.isCapturing());
        assertTrue(stack.add("outer-1"));

        List<String> inner = stack.begin();
        assertTrue(stack.add("inner-1"));
        assertFalse(stack.remove("outer-1"));
        assertTrue(stack.remove("inner-1"));
        assertTrue(stack.add("inner-2"));

        // Simulating inner exception cleanup via abort
        stack.abort(inner);
        assertTrue(stack.isCapturing());
        assertTrue(stack.add("outer-2"));

        // Calling abort after normal end is a no-op
        assertEquals(List.of("outer-1", "outer-2"), stack.end(outer));
        stack.abort(outer);
        assertFalse(stack.isCapturing());
        assertFalse(stack.add("after"));
    }

    @Test
    void outOfOrderEndRemovesOnlyExpectedFrame() {
        CaptureStack<String> stack = new CaptureStack<>();
        List<String> outer = stack.begin();
        stack.add("outer");
        List<String> inner = stack.begin();
        stack.add("inner");

        assertEquals(List.of("outer"), stack.end(outer));
        assertTrue(stack.isCapturing());
        assertEquals(List.of("inner"), stack.end(inner));
        assertFalse(stack.isCapturing());
    }
}
