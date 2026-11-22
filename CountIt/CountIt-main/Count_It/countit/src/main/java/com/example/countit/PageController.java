package com.example.countit;

import java.io.IOException;
import java.time.LocalDate;

import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;

public class PageController {

    @FXML private TextField lumpSumField;
    @FXML private TextField week1Field;
    @FXML private TextField week2Field;
    @FXML private TextField week3Field;
    @FXML private TextField week4Field;
    @FXML private TextField housingField;
    @FXML private TextField foodField;

    @FXML private ComboBox<String> yearComboBox;
    @FXML private ComboBox<String> monthComboBox;
    @FXML private ComboBox<String> weekComboBox;
    @FXML private ComboBox<String> viewToggleComboBox;

    @FXML private Label totalLabel;
    @FXML private LineChart<String, Number> mainChart;

    @FXML
    public void initialize() {
        if (viewToggleComboBox != null) {
            viewToggleComboBox.getItems().addAll("Weekly", "Monthly", "Yearly");
            viewToggleComboBox.setValue("Weekly");
            viewToggleComboBox.setOnAction(e -> {
                updateVisibility();
                refreshView();
            });
        }

        int currentYear = LocalDate.now().getYear();
        if (yearComboBox != null) {
            yearComboBox.getItems().addAll(String.valueOf(currentYear - 2), String.valueOf(currentYear - 1), String.valueOf(currentYear), String.valueOf(currentYear + 1));
            yearComboBox.setValue(String.valueOf(currentYear));
            yearComboBox.setOnAction(e -> refreshView());
        }

        if (monthComboBox != null) {
            monthComboBox.getItems().addAll("01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12");
            monthComboBox.setValue(String.format("%02d", LocalDate.now().getMonthValue()));
            monthComboBox.setOnAction(e -> refreshView());
        }

        if (weekComboBox != null) {
            weekComboBox.getItems().addAll("Week 1", "Week 2", "Week 3", "Week 4");
            weekComboBox.setValue("Week 1");
        }

        updateVisibility();
        refreshView();
    }

    private void updateVisibility() {
        String viewMode = viewToggleComboBox != null ? viewToggleComboBox.getValue() : "Weekly";
        boolean isWeekly = viewMode.equals("Weekly");

        // Show weekly fields only on Weekly view
        if (week1Field != null) { week1Field.setVisible(isWeekly); week1Field.setManaged(isWeekly); }
        if (week2Field != null) { week2Field.setVisible(isWeekly); week2Field.setManaged(isWeekly); }
        if (week3Field != null) { week3Field.setVisible(isWeekly); week3Field.setManaged(isWeekly); }
        if (week4Field != null) { week4Field.setVisible(isWeekly); week4Field.setManaged(isWeekly); }
        if (housingField != null) { housingField.setVisible(isWeekly); housingField.setManaged(isWeekly); }
        if (foodField != null) { foodField.setVisible(isWeekly); foodField.setManaged(isWeekly); }

        // Show lump sum input box when on Monthly or Yearly view so past totals can be entered
        if (lumpSumField != null) {
            boolean showLumpSum = !isWeekly;
            lumpSumField.setVisible(showLumpSum);
            lumpSumField.setManaged(showLumpSum);
            if (viewMode.equals("Monthly")) {
                lumpSumField.setPromptText("Enter Monthly Total ($)");
            } else if (viewMode.equals("Yearly")) {
                lumpSumField.setPromptText("Enter Yearly Total ($)");
            }
        }
    }

    @FXML
    private void goHome() throws IOException {
        App.setRoot("dashboardpage");
    }

    @FXML
    private void saveExpenses() {
        User currentUser = User.getCurrentUser();
        if (currentUser == null) return;

        int userId = Expenditure.getUserIdByUsername(currentUser.getUsername());
        if (userId == -1) return;

        String selectedYear = yearComboBox != null && yearComboBox.getValue() != null ? yearComboBox.getValue() : String.valueOf(LocalDate.now().getYear());
        String selectedMonth = monthComboBox != null && monthComboBox.getValue() != null ? monthComboBox.getValue() : "01";
        String viewMode = viewToggleComboBox != null && viewToggleComboBox.getValue() != null ? viewToggleComboBox.getValue() : "Weekly";
        String targetDate = selectedYear + "-" + selectedMonth + "-01";

        // If viewing Monthly or Yearly, save from the lump sum field
        if (!viewMode.equals("Weekly") && lumpSumField != null && lumpSumField.getText() != null && !lumpSumField.getText().trim().isEmpty()) {
            try {
                double amount = Double.parseDouble(lumpSumField.getText().trim());
                String categoryName = viewMode.equals("Yearly") ? "Yearly Total (" + selectedYear + ")" : "Monthly Total (" + selectedYear + "-" + selectedMonth + ")";
                
                // Save with a date formatted for the year or month
                String saveDate = viewMode.equals("Yearly") ? selectedYear + "-01-01" : targetDate;
                Expenditure.saveHistoricalExpense(userId, categoryName, amount, saveDate);
                lumpSumField.clear();
            } catch (NumberFormatException e) {
                System.out.println("Invalid lump sum number format.");
            }
        }

        // If viewing Weekly, save itemized fields
        if (viewMode.equals("Weekly")) {
            saveField(week1Field, userId, "Week 1", targetDate);
            saveField(week2Field, userId, "Week 2", targetDate);
            saveField(week3Field, userId, "Week 3", targetDate);
            saveField(week4Field, userId, "Week 4", targetDate);
            saveField(housingField, userId, "Housing", targetDate);
            saveField(foodField, userId, "Food", targetDate);
        }

        refreshView();
    }

    @FXML
    private void deleteSingleEntry() {
        User currentUser = User.getCurrentUser();
        if (currentUser == null) return;

        int userId = Expenditure.getUserIdByUsername(currentUser.getUsername());
        if (userId == -1) return;

        String selectedYear = yearComboBox != null && yearComboBox.getValue() != null ? yearComboBox.getValue() : "2026";
        String selectedMonth = monthComboBox != null && monthComboBox.getValue() != null ? monthComboBox.getValue() : "01";
        String viewMode = viewToggleComboBox != null && viewToggleComboBox.getValue() != null ? viewToggleComboBox.getValue() : "Weekly";
        String targetDate = selectedYear + "-" + selectedMonth + "-01";

        String categoryToDelete;
        if (viewMode.equals("Yearly")) {
            categoryToDelete = "Yearly Total (" + selectedYear + ")";
            targetDate = selectedYear + "-01-01";
        } else if (viewMode.equals("Monthly")) {
            categoryToDelete = "Monthly Total (" + selectedYear + "-" + selectedMonth + ")";
        } else {
            categoryToDelete = "Week 1";
        }

        Expenditure.deleteSingleExpenseCategory(userId, categoryToDelete, targetDate);
        refreshView();
    }

    @FXML
    private void deleteAllData() {
        User currentUser = User.getCurrentUser();
        if (currentUser == null) return;

        int userId = Expenditure.getUserIdByUsername(currentUser.getUsername());
        if (userId == -1) return;

        Expenditure.clearUserExpenses(userId);
        refreshView();
    }

    private void saveField(TextField field, int userId, String categoryName, String dateStr) {
        if (field != null && field.isVisible() && field.getText() != null) {
            String text = field.getText().trim();
            if (!text.isEmpty() && !text.toLowerCase().contains("expense")) {
                try {
                    double amount = Double.parseDouble(text);
                    Expenditure.saveHistoricalExpense(userId, categoryName, amount, dateStr);
                    field.clear();
                } catch (NumberFormatException e) {
                    System.out.println("Skipped invalid number.");
                }
            }
        }
    }

    private void refreshView() {
        User currentUser = User.getCurrentUser();
        if (currentUser == null) return;

        int userId = Expenditure.getUserIdByUsername(currentUser.getUsername());
        if (userId == -1) return;

        String viewType = viewToggleComboBox != null && viewToggleComboBox.getValue() != null ? viewToggleComboBox.getValue() : "Weekly";
        String yearFilter = yearComboBox != null && yearComboBox.getValue() != null ? yearComboBox.getValue() : "2026";

        Expenditure.ExpenseReport report = Expenditure.getFilteredReport(userId, viewType, yearFilter);

        if (mainChart != null) {
            mainChart.getData().clear();
            if (!report.series.getData().isEmpty()) {
                mainChart.getData().add(report.series);

                for (XYChart.Data<String, Number> data : report.series.getData()) {
                    if (data.getNode() != null) {
                        Tooltip.install(data.getNode(), new Tooltip("Amount: $" + data.getYValue()));
                        data.getNode().setStyle("-fx-background-color: #2f9e0e, white; -fx-padding: 3px;");
                    }
                }
            }
        }

        if (totalLabel != null) {
            if (viewType.equals("Weekly")) {
                totalLabel.setText("Weekly Average: $" + String.format("%.2f", report.averageAmount) + " | Total: $" + String.format("%.2f", report.totalAmount));
            } else if (viewType.equals("Monthly")) {
                totalLabel.setText("Monthly Average: $" + String.format("%.2f", report.averageAmount) + " | Total: $" + String.format("%.2f", report.totalAmount));
            } else {
                totalLabel.setText("Yearly Average: $" + String.format("%.2f", report.averageAmount) + " | Total: $" + String.format("%.2f", report.totalAmount));
            }
        }
    }
}