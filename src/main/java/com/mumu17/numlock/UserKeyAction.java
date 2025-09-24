package com.mumu17.numlock;

import com.almasb.fxgl.input.UserAction;
import org.jetbrains.annotations.NotNull;

public class UserKeyAction extends UserAction {
    private int count = -1;
    private final Runnable runnable;

    public UserKeyAction(@NotNull String name, Runnable r) {
        super(name);
        this.runnable = r;
    }

    @Override
    protected void onActionBegin() {
        count = 0;
    }

    @Override
    protected void onAction() {
        if (count == 0 || (count >= 50 && (count % 5) == 0)) {
            runnable.run();
        }

        if (count >= 0) {
            count++;
        }
    }

    @Override
    protected void onActionEnd() {
        count = -1;
    }
}
