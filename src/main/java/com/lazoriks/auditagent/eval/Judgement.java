package com.lazoriks.auditagent.eval;

public record Judgement(
        boolean agrees,        // does the judge agree with the agent's decision?
        int score,             // 1..5 quality of the reasoning
        String expectedDecision,
        String critique
) {}
