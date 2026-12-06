package com.example.countit;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Compares a total budget with the expenses the user saved on the Expenditure page
 * (the "expenditures" table). Rows that are not expenses are left out:
 *  - "Credit: ..." rows (the Credit Score page stores its answers in the same table)
 *  - "Yearly Total" rows when a single month is being compared
 * No JavaFX in here, so it can be reused or tested on its own.
 */
public final class BudgetComparison {

    private BudgetComparison() { }

    public static final String WHOLE_YEAR = "Whole Year";

    public static class Result {
        public double totalBudget;
        public double totalSpent;
        public double remaining;      // negative when over budget
        public double percentUsed;    // can go past 100
        public boolean overBudget;
        public String period;         // e.g. "2026-10" or "2026 (whole year)"
        /** Category -> amount, in display order. */
        public final Map<String, Double> breakdown = new LinkedHashMap<>();
    }

    /**
     * @param userId      the logged-in user's id ({@link User#getUserId()})
     * @param year        e.g. "2026"
     * @param month       "01".."12", or {@link #WHOLE_YEAR}
     * @param totalBudget the budget the user typed in (must be greater than 0)
     */
    public static Result compare(int userId, String year, String month, double totalBudget) throws SQLException {
        if (!Double.isFinite(totalBudget) || totalBudget <= 0) {
            throw new IllegalArgumentException("Total budget must be greater than 0.");
        }

        boolean wholeYear = month == null || WHOLE_YEAR.equals(month);

        String sql = "SELECT category, SUM(amount) AS total FROM expenditures "
                   + "WHERE user_id = ? AND date LIKE ? AND category NOT LIKE 'Credit:%' "
                   + (wholeYear ? "" : "AND category NOT LIKE 'Yearly Total%' ")
                   + "GROUP BY category ORDER BY category";

        Result r = new Result();
        r.totalBudget = totalBudget;
        r.period = wholeYear ? year + " (whole year)" : year + "-" + month;

        try (Connection conn = Database.production().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, (wholeYear ? year : year + "-" + month) + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double amount = rs.getDouble("total");
                    r.breakdown.put(rs.getString("category"), amount);
                    r.totalSpent += amount;
                }
            }
        }

        r.remaining = totalBudget - r.totalSpent;
        r.percentUsed = r.totalSpent / totalBudget * 100.0;
        r.overBudget = r.totalSpent > totalBudget;
        return r;
    }
}

