package com.sms.util;

import java.util.Stack;

public class UndoStack
{
    private Stack<Runnable> stack = new Stack<>();

    public void push(Runnable r) { stack.push(r); }
    public boolean canUndo() { return !stack.isEmpty(); }
    public void undo()
    {
        if (!stack.isEmpty())
        {
            try { stack.pop().run(); } catch (Exception e) { e.printStackTrace(); }
        }
    }
}
