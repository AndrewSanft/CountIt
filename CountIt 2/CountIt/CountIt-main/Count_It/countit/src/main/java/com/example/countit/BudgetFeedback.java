package com.example.countit;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Looks at the user's recorded spending next to their stated budget and savings goal,
 * and returns plain-English feedback pointing out the weak areas.
 * No JavaFX and no database in here: everything comes in as arguments, so it is easy to test.
 */
public final class BudgetFeedback {

    private BudgetFeedback() { }

    /** WEAK = needs attention, WATCH = getting close, INFO = a note, GOOD = on track. Listed worst first. */
    public enum Level { WEAK, WATCH, INFO, GOOD }

    public static final class Tip {
        public final Level level;
        public final String message;

        Tip(Level level, String message) {
            this.level = level;
            this.message = message;
        }

        @Override
        public String toString() {
            return "[" + level + "] " + message;
        }
    }

    private static final double NEAR_LIMIT = 0.90;   // 90% of a budget used = "watch"
    private static final double PACE_MARGIN = 0.10;  // 10 points ahead of the calendar = "watch"
    private static final double WEEK_SPIKE = 1.25;   // a week 25% above the weekly average = "watch"

    /** Categories that are on BOTH the Budget page and the Expenditure page, so they can be compared. */
    private static final String[] COMPARABLE = {"Housing", "Food"};
    /** Categories that only exist on the Budget page (the Expenditure page does not track them yet). */
    private static final String[] NOT_TRACKED = {"Transportation", "Entertainment"};

    /**
     * @param r      result of {@link BudgetComparison#compare}
     * @param plan   category -> budgeted amount from the Budget page (Housing, Food, Transportation,
     *               Entertainment, Savings). Missing categories count as 0.
     * @param period the month being compared, or null for a whole year
     * @param today  today's date (passed in so the pace check can be tested)
     * @return tips sorted worst first
     */
    public static List<Tip> analyze(BudgetComparison.Result r, Map<String, Double> plan,
                                    YearMonth period, LocalDate today) {
        List<Tip> tips = new ArrayList<>();

        // ---- 1. Overall: spending vs. the total budget ----
        if (r.breakdown.isEmpty()) {
            tips.add(new Tip(Level.INFO, "No spending is recorded for " + r.period
                    + ". Add expenses on the Expenditure page for real feedback."));
        }
        if (r.overBudget) {
            tips.add(new Tip(Level.WEAK, String.format(
                    "Total spending is $%,.2f over your $%,.2f budget.", -r.remaining, r.totalBudget)));
        } else if (r.percentUsed >= NEAR_LIMIT * 100) {
            tips.add(new Tip(Level.WATCH, String.format(
                    "You have used %.0f%% of your total budget. Only $%,.2f is left.", r.percentUsed, r.remaining)));
        } else if (!r.breakdown.isEmpty()) {
            tips.add(new Tip(Level.GOOD, String.format(
                    "Total spending is %.0f%% of your budget.", r.percentUsed)));
        }

        // ---- 2. Pace: spending faster than the month is passing (current month only) ----
        if (!r.overBudget && period != null && period.equals(YearMonth.from(today))) {
            double elapsed = (double) today.getDayOfMonth() / period.lengthOfMonth();
            double used = r.percentUsed / 100.0;
            if (used > elapsed + PACE_MARGIN) {
                tips.add(new Tip(Level.WATCH, String.format(
                        "You have used %.0f%% of your budget but only %.0f%% of the month has passed. "
                        + "At this pace you will overspend.", used * 100, elapsed * 100)));
            }
        }

        // The Budget page amounts are monthly, so category and savings checks need a single month.
        if (period == null) {
            tips.add(new Tip(Level.INFO,
                    "Choose a single month to get category and savings-goal feedback."));
            return sorted(tips);
        }

        // ---- 3. Savings goal: is enough of the budget left over? ----
        double goal = plan.getOrDefault("Savings", 0.0);
        if (goal > 0) {
            double left = r.totalBudget - r.totalSpent;
            if (left >= goal) {
                tips.add(new Tip(Level.GOOD, String.format(
                        "You are on track for your $%,.2f savings goal ($%,.2f left in the budget).", goal, left)));
            } else {
                tips.add(new Tip(Level.WEAK, String.format(
                        "Only $%,.2f is left, which is $%,.2f short of your $%,.2f savings goal.",
                        Math.max(left, 0), goal - Math.max(left, 0), goal)));
            }
        } else {
            tips.add(new Tip(Level.INFO, "No savings goal is set. Add one on the Budget page to track it."));
        }

        // ---- 4. Category by category (Housing, Food) ----
        for (String cat : COMPARABLE) {
            double planned = plan.getOrDefault(cat, 0.0);
            double actual = r.breakdown.getOrDefault(cat, 0.0);

            if (planned <= 0) {
                if (actual > 0) {
                    tips.add(new Tip(Level.INFO, String.format(
                            "%s: $%,.2f spent but no %s budget is set on the Budget page.", cat, actual, cat)));
                }
            } else if (actual > planned) {
                tips.add(new Tip(Level.WEAK, String.format(
                        "%s is over its budget by $%,.2f ($%,.2f spent of $%,.2f).",
                        cat, actual - planned, actual, planned)));
            } else if (actual >= planned * NEAR_LIMIT) {
                tips.add(new Tip(Level.WATCH, String.format(
                        "%s is at %.0f%% of its $%,.2f budget.", cat, actual / planned * 100, planned)));
            } else if (actual > 0) {
                tips.add(new Tip(Level.GOOD, String.format(
                        "%s is within budget (%.0f%% of $%,.2f used).", cat, actual / planned * 100, planned)));
            } else {
                tips.add(new Tip(Level.INFO, cat + ": no spending recorded this month."));
            }
        }

        // ---- 5. Budgeted categories the Expenditure page cannot measure yet ----
        List<String> untracked = new ArrayList<>();
        for (String cat : NOT_TRACKED) {
            if (plan.getOrDefault(cat, 0.0) > 0) untracked.add(cat);
        }
        if (!untracked.isEmpty()) {
            tips.add(new Tip(Level.INFO, "Budgeted but not tracked on the Expenditure page, so they cannot be compared: "
                    + String.join(", ", untracked) + "."));
        }

        // ---- 6. Weekly spikes: one week far above the weekly average ----
        String topWeek = null;
        double topAmount = 0, weekTotal = 0;
        int weeks = 0;
        for (Map.Entry<String, Double> e : r.breakdown.entrySet()) {
            if (e.getKey().matches("Week \\d+") && e.getValue() > 0) {
                weeks++;
                weekTotal += e.getValue();
                if (e.getValue() > topAmount) {
                    topAmount = e.getValue();
                    topWeek = e.getKey();
                }
            }
        }
        if (weeks >= 2) {
            double avg = weekTotal / weeks;
            if (topAmount > avg * WEEK_SPIKE) {
                tips.add(new Tip(Level.WATCH, String.format(
                        "%s ($%,.2f) is %.0f%% above your weekly average of $%,.2f.",
                        topWeek, topAmount, (topAmount / avg - 1) * 100, avg)));
            } else {
                tips.add(new Tip(Level.GOOD, "Weekly spending is steady: no week is far above average."));
            }
        }

        return sorted(tips);
    }

    private static List<Tip> sorted(List<Tip> tips) {
        tips.sort(Comparator.comparing((Tip t) -> t.level));   // stable: keeps order within a level
        return tips;
    }
}