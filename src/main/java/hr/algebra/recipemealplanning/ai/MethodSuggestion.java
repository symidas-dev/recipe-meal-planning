package hr.algebra.recipemealplanning.ai;

import java.util.List;

/** Ordered cooking-mode steps plus the estimated times for the method. */
public record MethodSuggestion(List<String> steps, int prepMinutes, int cookMinutes) {

    public MethodSuggestion {
        steps = List.copyOf(steps);
    }
}
