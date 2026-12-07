
package Main;
import Design.*;
import DataBaseManagementConnection.*;
import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

public class Main {

    public static Accounts currentAccount;
    public static SignUp su;
    public static CustomerMain cm;
    public static BusinessMain bm;
    public static ArrayList<Product> products = new ArrayList<>();
    public static ArrayList<CustomRequest> customRequests = new ArrayList<>();
    public static ArrayList<Cart> cartItems = new ArrayList<>();

    public static void main(String[] args) {
        DataBaseConnection.createDatabase();
        signUpProcess();
    }

    public static void signUpProcess() {
        su = new SignUp();

        su.nameWarning.setText("");
        su.emailWarning.setText("");
        su.contactWarning.setText("");
        su.passwordWarning.setText("");
        su.createAccount.addActionListener(e ->{

            String name = su.nameField.getText().trim();
            String email = su.emailField.getText().trim();
            String contactNumber = su.contactField.getText().trim();
            String password = su.passwordField.getText().trim();
            String password2 = su.confirmField.getText().trim();
            if (name.equals("Juan Dela Cruz")) name = "";
            if (email.equals("name@gmail.com")) email = "";
            if (contactNumber.equals("09XX XXX XXXX")) contactNumber = "";

            boolean valid = true;

            if (name.isEmpty()) {
                su.nameWarning.setText("Please enter your name.");
                valid = false;
            } else if (DataAccessObject.getAccountsByName(name) != null) {
                su.nameWarning.setText("This name is already taken.");
                valid = false;
            }

            if (email.isEmpty()) {
                su.emailWarning.setText("Please enter your email.");
                valid = false;
            } else if (!email.matches("[a-z][a-z0-9._]*@gmail\\.com")) {
                su.emailWarning.setText("This email is invalid.");
                valid = false;
            }

            if (contactNumber.isEmpty()) {
                su.contactWarning.setText("Please enter your contact number.");
                valid = false;
            } else if (!contactNumber.matches("09\\d{9}")) {
                su.contactWarning.setText("Contact number must be exactly 11 digits with no spaces.");
                valid = false;
            }

            if (password.isEmpty()) {
                su.passwordWarning.setText("Please enter a password.");
                valid = false;
            } else if (password.length() < 8 || password.length() > 15) {
                su.passwordWarning.setText("Password must be at least 8 characters and must not exceed to 15 characters.");
                valid = false;
            } else if (!password.equals(password2)) {
                su.passwordWarning.setText("Passwords do not match.");
                valid = false;
            }

            if (!valid) {
                return;
            }

            Accounts acc;

            if (email.equals("bossbusinessowner@gmail.com")) {
                acc = new BusinessAccount(name, email, contactNumber, password, "Boss");
            } else if (email.equals("employeebusinessowner@gmail.com")) {
                acc = new BusinessAccount(name, email, contactNumber, password, "Employee");
            } else {
                acc = new CustomerAccount(name, email, contactNumber, password, "Standard");
            }

            int newId = DataAccessObject.insertAccounts(acc);

            if (newId <= 0) {
                JOptionPane.showMessageDialog(su, "Failed to create your account.");
                return;
            }
            acc.setAccountId(newId);
            currentAccount = acc;

            if (acc instanceof BusinessAccount b) {
                DataAccessObject.insertBusinessAccount(b);
                su.dispose();
                businessProcess();
            } else if (acc instanceof CustomerAccount c) {
                DataAccessObject.insertCustomerAccount(c);
                su.dispose();
                customerProcess();
            }
        });


        su.login.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                loginProcess();
                su.dispose();
            }
        });
    }

    public static void loginProcess() {

        Login lg = new Login();

        lg.loginButton.addActionListener(e -> {

            String name = lg.usernameField.getText().trim();
            String gmail = lg.emailField.getText().trim();
            String password = lg.passwordField.getText().trim();

            lg.usernameWarning.setText("");
            lg.emailWarning.setText("");
            lg.passwordWarning.setText("");

            if (name.equals("Juan Dela Cruz")) name = "";
            if (gmail.equals("name@gmail.com")) gmail = "";

            boolean valid = true;

            if (name.isEmpty()) {
                lg.usernameWarning.setText("Please enter your name.");
                valid = false;
            }

            if (gmail.isEmpty()) {
                lg.emailWarning.setText("Please enter your gmail.");
                valid = false;
            }

            if (password.isEmpty()) {
                lg.passwordWarning.setText("Please enter your password.");
                valid = false;
            }

            if (!valid) {
                return;
            }

            Accounts accounts = DataAccessObject.getAccountsByName(name);

            if (accounts == null) {
                lg.usernameWarning.setText("This username doesn't exist.");
                return;
            }

            if (!accounts.getEmailAddress().equals(gmail)) {
                lg.emailWarning.setText("Wrong gmail.");
                valid = false;
            }

            if (!accounts.getPassword().equals(password)) {
                lg.passwordWarning.setText("Wrong password.");
                valid = false;
            }

            if (!valid) {
                return;
            }

            currentAccount = accounts;
            lg.dispose();

            if (accounts instanceof BusinessAccount) {
                businessProcess();
            } else {
                customerProcess();
            }
        });

        lg.signUpLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                signUpProcess();
                lg.dispose();
            }
        });
    }

    public static void customerProcess() {

        cm = new CustomerMain();

        cm.profileName = currentAccount.getName();
        cm.profilePhone = currentAccount.getContactNumber();
        cm.profileEmail = currentAccount.getEmailAddress();

        cm.submitButton.addActionListener(e -> {

            String name = cm.sculptureNameField.getText().trim();
            String description = cm.descriptionArea.getText().trim();
            String category = (String) cm.categoryComboBox.getSelectedItem();
            String size = (String) cm.sizeComboBox.getSelectedItem();
            int quantity = ((Number) cm.quantitySpinner.getValue()).intValue();
            String preferredDesign = cm.designField.getText().trim();
            int price = 0;

            if(name.isEmpty() || description.isEmpty() || preferredDesign.isEmpty()){
                JOptionPane.showMessageDialog(
                        cm,
                        "Fill up all the requirements.",
                        "Submission Field",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
            else{
                CustomRequest cr = new CustomRequest(
                        currentAccount, name, category, price, quantity,
                        description, size, preferredDesign
                );


                int requestId = DataAccessObject.insertCustomProduct(cr);

                if (requestId != -1) {
                    JOptionPane.showMessageDialog(
                            cm,
                            "Your custom sculpture request has been submitted successfully!",
                            "Request Submitted",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                } else {

                    JOptionPane.showMessageDialog(
                            cm,
                            "Failed to submit your custom request. Please try again.",
                            "Submission Failed",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }


        });

        cm.saveButton.addActionListener(e -> {

            String name = cm.editNameField.getText().trim();
            String address = cm.editAddressField.getText().trim();
            String phone = cm.editPhoneField.getText().trim();
            String email = cm.editEmailField.getText().trim();

            if (name.isEmpty()) {
                cm.showWarning("Please enter your full name.");
                cm.editNameField.requestFocus();
                return;
            }

            if (address.isEmpty()) {
                cm.showWarning("Please enter your address.");
                cm.editAddressField.requestFocus();
                return;
            }

            if (!phone.matches("09\\d{9}")) {
                cm.showWarning("Please enter a valid phone number.");
                cm.editPhoneField.requestFocus();
                return;
            }

            if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
                cm.showWarning("Please enter a valid email address.");
                cm.editEmailField.requestFocus();
                return;
            }

            if (email.equals("bossbusinesssowner@gmail.com") || email.equals("employeebusinessowner@gmail.com")) {
                cm.showWarning("Invalid email address.");
                return;
            }

            cm.profileName = name;
            cm.profileAddress = address;
            cm.profilePhone = phone;
            cm.profileEmail = email;

            if (currentAccount != null) {
                currentAccount.setName(name);
                currentAccount.setContactNumber(phone);
                currentAccount.setEmailAddress(email);

                DataAccessObject.updateAccount(currentAccount);
            }

            cm.refreshProfile();

            JOptionPane.showMessageDialog(
                    cm.dialog,
                    "Profile updated successfully.",
                    "StoneCraft",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cm.dialog.dispose();
        });
    }

    public static void businessProcess() {
        bm = new BusinessMain();

        bm.profileName = currentAccount.getName();
        bm.profilePhone = currentAccount.getContactNumber();
        bm.profileEmail = currentAccount.getEmailAddress();

        bm.saveButton.addActionListener(e -> {

            String name = bm.editNameField.getText().trim();
            String phone = bm.editPhoneField.getText().trim();

            if (name.isEmpty()) {
                bm.showWarning("Please enter your full name.");
                bm.editNameField.requestFocus();
                return;
            }

            int phoneDigits = phone.replaceAll("[^0-9]", "").length();

            if (!phone.matches("09\\d{9}")) {
                bm.showWarning("Please enter a valid phone number.");
                bm.editPhoneField.requestFocus();
                return;
            }

            bm.profileName = name;
            bm.profilePhone = phone;

            if (currentAccount != null) {
                currentAccount.setName(name);
                currentAccount.setContactNumber(phone);

                DataAccessObject.updateAccount(currentAccount);
            }

            bm.refreshProfile();

            JOptionPane.showMessageDialog(
                    bm.dialog,
                    "Profile updated successfully.",
                    "StoneCraft",
                    JOptionPane.INFORMATION_MESSAGE
            );

            bm.dialog.dispose();
        });
    }

    //keyword sa Search Bar
    public static List<Product> searchProduct(String keyword){
        return DataAccessObject.searchProduct(keyword);
    }

    //computation ng Overview
    public static OverViewStats computeStats(){
        int stock = 0;
        int pending = 0;
        int inProgress = 0;

        for(Product product: products){
            if(product.getProductQuantity() <= 3){
                stock++;
            }
        }

        for(CustomRequest customRequest: customRequests){
            if(customRequest.getStatus().equals("Pending")){
                pending++;;
            }
            if(customRequest.getStatus().equals("In Progress")){
                inProgress++;
            }
        }
        return new OverViewStats(products.size(), stock, pending, inProgress);
    }

    public static void loadProducts(){
        products.clear();
        products.addAll(DataAccessObject.getAllProduct());
    }


    //subtotal sa customer
    public static void updateSubtotal() {

        if (cm.subtotalLabel == null) {
            return;
        }

        double subtotal = 0;

        for (Cart item : cartItems) {
            subtotal += item.getProduct().getProductPrice() * item.getQuantity();
        }

        cm.subtotalLabel.setText(
                "Subtotal: ₱" + String.format("%.2f", subtotal)
        );
    }

    public static void loadCustomRequests() {

        customRequests.clear();
        List<CustomRequest> fromDatabase = DataAccessObject.getAllCustomProduct();
        if (fromDatabase != null) {
            customRequests.addAll(fromDatabase);
        }
    }

    //Custom name and account validation sa custom request
    public static String customerDisplayName(CustomRequest request) {

        if (request.getCustomer() != null && request.getCustomer().getName() != null) {
            return request.getCustomer().getName();
        }

        return "Unknown";
    }

    //input  validation and retriction lalo na sa pag aadd ng product and order
    //507 yung line sa Business Main
}
