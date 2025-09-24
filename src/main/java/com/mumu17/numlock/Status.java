package com.mumu17.numlock;

import java.util.ArrayList;
import java.util.List;

public class Status {

    public boolean isSelection;
    public boolean isVisible;
    public boolean isHighlights;
    public boolean isViewOperators;
    public int selectedOperator;
    public List<Integer> hideOperators;
    public boolean isAnimating;
    public int droppedAnimation;
    public double droppedAnimationDelay;
    public boolean isSparkParticle;

    public Status() {
        isSelection = false;
        isVisible = true;
        isHighlights = false;
        isViewOperators = false;
        selectedOperator = -1;
        hideOperators = new ArrayList<>(List.of());
        isAnimating = false;
        droppedAnimation = 0;
        droppedAnimationDelay = 0.0D;
        isSparkParticle = false;
    }

    public enum Names {
        isSelection,
        isVisible,
        isHighlights,
        isViewOperators,
        selectedOperator,
        hideOperators,
        isAnimating,
        droppedAnimation,
        droppedAnimationDelay,
        isSparkParticle
    }
}
