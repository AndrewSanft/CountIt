
package com.example.countit;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class User {

    private String username;
    private String password;

    private static final List<User> userList = new ArrayList<>();
    private static User currentUser;

    static {
        userList.add(new User("admin", "password123"));
    }

    //start of stuff added by Michael
    public class Loan {
    double loanAmount;
    float rate;
    String name;
    public Loan(double loanAmount, float rate, String name) {
        this.loanAmount = loanAmount;
        this.rate = rate;
        this.name = name;
    }
    public double getLoanAmount() {return loanAmount;}
    public float getLoanRate() {return rate;}
    public String getLoanName() {return name;}
    }
    public ArrayList<Loan> loanList = new ArrayList<>(); //needs ArrayList dependency (may need to be private???)

    public void addLoan(double loanAmount, float rate, String name) {
        boolean nameCheck = false;
        for (int i = 0; i < loanList.size(); i++) { // should prevent empty names or used names from being added
            if (loanList.get(i).getLoanName().equals("") || loanList.get(i).getLoanName().equals(name)) {
                nameCheck = true;
            }
        }
        if (!nameCheck) {
        loanList.add(new Loan(loanAmount, rate, name));
        }
    }
    public void removeLoan(String nameToRemove) {
        for (int i = 0; i < loanList.size(); i++) {
            Loan currentLoan = loanList.get(i);
            if (currentLoan.getLoanName().equals(nameToRemove)) {
                loanList.remove(i);
                i--;
            }
        }
    }
    //end of stuff added by Michael
    
    private Map<String, Double> budget = new HashMap<>();

        public void saveBudget(String category, double amount) {
            budget.put(category, amount);
    }

    public double getBudget(String category) {
        return budget.getOrDefault(category, 0.0);
    }

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public static boolean registerUser(String username, String password) {

        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            return false;
        }

        for (User u : userList) {
            if (u.getUsername().equalsIgnoreCase(username.trim())) {
                return false;
            }
        }

        userList.add(new User(username.trim(), password));
        return true;
    }

    public static boolean authenticateUser(String username, String password) {

        currentUser = null;

        if (username == null || password == null) {
            return false;
        }

        for (User u : userList) {
            if (u.getUsername().equalsIgnoreCase(username.trim())
                    && u.getPassword().equals(password)) {
                currentUser = u;
                return true;
            }
        }

        return false;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void logout() {
        currentUser = null;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "User{username='" + username + "'}";
    }
}
