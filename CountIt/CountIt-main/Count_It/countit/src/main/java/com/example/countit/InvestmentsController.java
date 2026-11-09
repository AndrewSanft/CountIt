package com.example.countit;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Random;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class InvestmentsController {

    // connects the table, columns, chart, labels, and text fields to the fxml
    @FXML private TableView<Investment> investmentTable;
    @FXML private TableColumn<Investment, String> nameColumn, sharesColumn, priceColumn, valueColumn, changeColumn;
    @FXML private PieChart portfolioChart;
    @FXML private Label totalValueLabel, investedLabel, profitLabel, messageLabel;
    @FXML private TextField stockField, priceField, amountField;

    // used to generate random market changes
    private final Random random = new Random();

    // stores the information for each investment
    public static class Investment {

        int id;
        String name;
        double shares, price, invested;

        // creates an investment with its information
        Investment(int id, String name, double shares, double price, double invested) {
            this.id=id;
            this.name=name;
            this.shares=shares;
            this.price=price;
            this.invested=invested;
        }

        // calculates how much the investment is worth now
        double getValue() {
            return shares*price;
        }

        // calculates how much money was gained or lost
        double getProfit() {
            return getValue()-invested;
        }
    }

    // runs when the investments page opens
    @FXML public void initialize() {

        // tells each column what information to show
        nameColumn.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().name));

        sharesColumn.setCellValueFactory(d ->
            new ReadOnlyStringWrapper(String.format("%.4f", d.getValue().shares)));

        priceColumn.setCellValueFactory(d ->
            new ReadOnlyStringWrapper(String.format("$%,.2f", d.getValue().price)));

        valueColumn.setCellValueFactory(d ->
            new ReadOnlyStringWrapper(String.format("$%,.2f", d.getValue().getValue())));

        changeColumn.setCellValueFactory(d ->
            new ReadOnlyStringWrapper(String.format("$%+,.2f", d.getValue().getProfit())));

        // gets the saved investments from the database
        loadInvestments();
    }

    // loads the investments that belong to the logged in user
    private void loadInvestments() {

        // clears the table before loading everything again
        investmentTable.getItems().clear();

        // gets whoever is currently logged in
        User user = User.getCurrentUser();

        if (user == null) {
            messageLabel.setText("Please log in first.");
            return;
        }

        // connects to the database and looks for this user's investments
        try (Connection c = Database.production().getConnection();
             PreparedStatement s = c.prepareStatement(
                 "SELECT investment_id,name,shares,price,invested FROM investments WHERE user_id=? ORDER BY investment_id")) {

            // uses the current user's id to find their investments
            s.setInt(1,user.getUserId());

            // goes through the results and adds them to the table
            try (ResultSet rs=s.executeQuery()) {

                while(rs.next()) {
                    investmentTable.getItems().add(
                        new Investment(
                            rs.getInt(1),
                            rs.getString(2),
                            rs.getDouble(3),
                            rs.getDouble(4),
                            rs.getDouble(5)
                        )
                    );
                }
            }

            // updates the chart and totals after loading
            updateDisplay();

        } catch (SQLException e) {

            // shows an error if something goes wrong with the database
            messageLabel.setText("Unable to load investments: " + e.getMessage());
        }
    }

    // runs when the add investment button is clicked
    @FXML private void addInvestment() {

        // checks who is logged in
        User user=User.getCurrentUser();

        if (user==null) {
            messageLabel.setText("Please log in first.");
            return;
        }

        try {

            // gets what the user typed into the fields
            String name=stockField.getText().trim();
            double price=Double.parseDouble(priceField.getText().trim());
            double amount=Double.parseDouble(amountField.getText().trim());

            // makes sure the name and numbers are valid
            if(name.isEmpty() || !Double.isFinite(price) ||
               !Double.isFinite(amount) || price<=0 ||
               amount<=0 || !Double.isFinite(amount/price)) {

                messageLabel.setText("Enter a valid name, price, and amount.");
                return;
            }

            // connects to the database to save the new investment
            try (Connection c=Database.production().getConnection();
                 PreparedStatement s=c.prepareStatement(
                     "INSERT INTO investments(user_id,name,shares,price,invested) VALUES (?,?,?,?,?)")) {

                // saves the user id, name, shares, price, and amount invested
                s.setInt(1,user.getUserId());
                s.setString(2,name);

                // divides the amount by the price to calculate shares
                s.setDouble(3,amount/price);

                s.setDouble(4,price);
                s.setDouble(5,amount);

                // adds the investment to the database
                s.executeUpdate();
            }

            // clears the fields after adding the investment
            stockField.clear();
            priceField.clear();
            amountField.clear();

            // reloads the investments so the new one appears
            loadInvestments();

            // tells the user how many shares were added
            messageLabel.setText(
                String.format("Added %.4f shares of %s.", amount/price,name)
            );

        } catch(NumberFormatException e) {

            // shows an error if the user enters something other than numbers
            messageLabel.setText("Enter valid numbers for price and amount.");

        } catch(SQLException e) {

            // shows an error if the database could not save it
            messageLabel.setText("Could not save investment: " + e.getMessage());
        }
    }

    // runs when the simulate market button is clicked
    @FXML private void simulateMarket() {

        // gets the current user
        User user=User.getCurrentUser();

        if(user==null) return;

        // connects to the database to update investment prices
        try(Connection c=Database.production().getConnection();
            PreparedStatement s=c.prepareStatement(
                "UPDATE investments SET price=? WHERE investment_id=? AND user_id=?")) {

            // starts a transaction so all changes can be saved together
            c.setAutoCommit(false);

            // goes through every investment in the table
            for(Investment investment : investmentTable.getItems()) {

                // randomly raises or lowers the price by up to 5 percent
                double changedPrice=investment.price*(1+(random.nextDouble()*0.10)-0.05);

                // prepares the new price for the correct investment and user
                s.setDouble(1,changedPrice);
                s.setInt(2,investment.id);
                s.setInt(3,user.getUserId());

                // adds this update to the batch
                s.addBatch();
            }

            try {

                // updates all the investments and saves the changes
                s.executeBatch();
                c.commit();

            } catch(SQLException e) {

                // cancels the changes if something goes wrong
                c.rollback();
                throw e;
            }

            // reloads the new prices and updates the chart
            loadInvestments();

            messageLabel.setText("Simulated market prices updated and saved.");

        } catch(SQLException e) {

            // shows an error if the prices could not be saved
            messageLabel.setText("Could not update market: " + e.getMessage());
        }
    }

    // updates the portfolio totals and pie chart
    private void updateDisplay() {

        // starts both totals at zero
        double value=0, invested=0;

        // clears the old chart
        portfolioChart.getData().clear();

        // goes through each investment to calculate the totals
        for(Investment i:investmentTable.getItems()) {

            // adds the current value and original amount invested
            value += i.getValue();
            invested += i.invested;

            // adds each investment to the pie chart
            if(i.getValue()>0) {
                portfolioChart.getData().add(
                    new PieChart.Data(i.name,i.getValue())
                );
            }
        }

        // calculates total profit or loss
        double profit=value-invested;

        // displays the totals with dollar signs and two decimal places
        totalValueLabel.setText(String.format("$%,.2f",value));
        investedLabel.setText(String.format("$%,.2f",invested));
        profitLabel.setText(String.format("$%+,.2f",profit));

        // makes profit green and losses red
        profitLabel.setStyle(
            "-fx-font-size: 27; -fx-font-weight: bold; -fx-text-fill: " +
            (profit>=0?"green":"red") + ";"
        );

        // refreshes the table to show the latest values
        investmentTable.refresh();
    }

    // goes back to the dashboard
    @FXML private void goHome() throws IOException {
        App.setRoot("dashboardpage");
    }
}