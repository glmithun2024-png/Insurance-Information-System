import java.io.Console;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Main application class for the Insurance Information System.
 * Implements Login, Main Menu, Insurance Policy Master Maintenance,
 * Customer Maintenance, Customer Insurance Policy Maintenance, and Reports
 * modules.
 */
public class MainApp {

    private static final Scanner scanner = new Scanner(System.in);
    private static int nextPolicyCode = Constants.INITIAL_POLICY_CODE;
    private static int nextCustId = Constants.INITIAL_CUST_ID;
    private static int nextPolicyNumber = Constants.INITIAL_POLICY_NUMBER;

    /**
     * Entry point invoked by the Java Virtual Machine (JVM).
     * Opens data files, initializes auto-generated IDs, validates login,
     * and launches the Main Menu on successful authentication.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        if (FileFunctions.fnOpenFile(Constants.POLICY_FILE) == Constants.INVALID
                || FileFunctions.fnOpenFile(Constants.CUSTOMER_FILE) == Constants.INVALID
                || FileFunctions.fnOpenFile(Constants.CUSTOMER_POLICY_FILE) == Constants.INVALID) {
            System.out.println("Error: Unable to open required data files.");
            return;
        }

        fnInitializePolicyCode();
        fnInitializeCustId();
        fnInitializePolicyNumber();

        int loginStatus = fnLogin();
        if (loginStatus == Constants.VALID) {
            fnMainMenu();
        } else {
            System.out.println("\nLogin Denied");
        }
    }

    /**
     * Determines the next sequential policy code based on existing records in
     * policy.txt.
     */
    public static void fnInitializePolicyCode() {
        int maxCode = Constants.INITIAL_POLICY_CODE - 1;
        List<String> records = FileFunctions.fnReadRecords(Constants.POLICY_FILE);
        for (String record : records) {
            String[] parts = record.split(Constants.DELIMITER_REGEX);
            if (parts.length >= 1) {
                try {
                    int code = Integer.parseInt(parts[0].trim());
                    if (code > maxCode) {
                        maxCode = code;
                    }
                } catch (NumberFormatException e) {
                    // Skip malformed record
                }
            }
        }
        nextPolicyCode = maxCode + 1;
    }

    /**
     * Determines the next sequential 4-digit customer id based on existing records
     * in cust.txt.
     */
    public static void fnInitializeCustId() {
        int maxId = Constants.INITIAL_CUST_ID - 1;
        List<String> records = FileFunctions.fnReadRecords(Constants.CUSTOMER_FILE);
        for (String record : records) {
            String[] parts = record.split(Constants.DELIMITER_REGEX);
            if (parts.length >= 1) {
                try {
                    int id = Integer.parseInt(parts[0].trim());
                    if (id > maxId) {
                        maxId = id;
                    }
                } catch (NumberFormatException e) {
                    // Skip malformed record
                }
            }
        }
        nextCustId = maxId + 1;
    }

    /**
     * Determines the next sequential 5-digit policy number based on existing
     * records in custpolicy.txt.
     */
    public static void fnInitializePolicyNumber() {
        int maxNumber = Constants.INITIAL_POLICY_NUMBER - 1;
        List<String> records = FileFunctions.fnReadRecords(Constants.CUSTOMER_POLICY_FILE);
        for (String record : records) {
            String[] parts = record.split(Constants.DELIMITER_REGEX);
            if (parts.length >= 1) {
                try {
                    int num = Integer.parseInt(parts[0].trim());
                    if (num > maxNumber) {
                        maxNumber = num;
                    }
                } catch (NumberFormatException e) {
                    // Skip malformed record
                }
            }
        }
        nextPolicyNumber = maxNumber + 1;
    }

    /**
     * Prompts for user id and masked password and validates against hardcoded
     * credentials.
     * User id comparison is case-insensitive; password comparison is
     * case-sensitive.
     *
     * @return Constants.VALID on success, Constants.INVALID on failure
     */
    public static int fnLogin() {
        fnClearScreen();
        fnPrintHeader("Login Screen");
        System.out.print("Enter User Id  : ");
        String userId = scanner.nextLine().trim();

        String password;
        Console console = System.console();
        if (console != null) {
            char[] pwdChars = console.readPassword("Enter Password : ");
            password = pwdChars != null ? new String(pwdChars) : "";
        } else {
            System.out.print("Enter Password : ");
            password = scanner.nextLine();
        }

        if (Constants.HARDCODED_USER_ID.equalsIgnoreCase(userId)
                && Constants.HARDCODED_PASSWORD.equals(password)) {
            return Constants.VALID;
        }
        return Constants.INVALID;
    }

    /**
     * Displays the Main Menu and routes control to the selected module submenu
     * until Exit.
     */
    public static void fnMainMenu() {
        while (true) {
            fnClearScreen();
            fnPrintHeader("Main Menu");
            System.out.println("1. Insurance Policy Maintenance");
            System.out.println("2. Customer Maintenance");
            System.out.println("3. Customer Policy Maintenance");
            System.out.println("4. Reports");
            System.out.println("5. Exit");
            System.out.println();
            System.out.print("Enter your choice : ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    fnInsurancePolicyMenu();
                    break;
                case "2":
                    fnCustomerMenu();
                    break;
                case "3":
                    fnCustomerInsurancePolicyMenu();
                    break;
                case "4":
                    fnReportsMenu();
                    break;
                case "5":
                    System.out.println("Exiting Insurance Information System.");
                    return;
                default:
                    fnShowErrorAndWait("Invalid choice. Please enter a number between 1 and 5.");
                    break;
            }
        }
    }

    /**
     * Displays the Insurance Policy Maintenance Menu and handles user selection.
     */
    public static void fnInsurancePolicyMenu() {
        while (true) {
            fnClearScreen();
            fnPrintHeader("Insurance Policy Maintenance Menu");
            System.out.println("1. Add Policy");
            System.out.println("2. Update Premium Amount");
            System.out.println("3. Print Policy Details");
            System.out.println("4. Goto Main Menu");
            System.out.println();
            System.out.print("Enter your choice : ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    fnAddPolicy();
                    break;
                case "2":
                    fnUpdatePremiumAmount();
                    break;
                case "3":
                    fnViewAllPolicies();
                    break;
                case "4":
                    return;
                default:
                    fnShowErrorAndWait("Invalid choice. Please enter a number between 1 and 4.");
                    break;
            }
        }
    }

    /**
     * Adds a new insurance policy after validating policy name and premium amount.
     */
    private static void fnAddPolicy() {
        fnClearScreen();
        fnPrintHeader("Add a Policy");

        String policyName;
        while (true) {
            System.out.print("Enter Policy Name    : ");
            policyName = scanner.nextLine();
            if (!fnIsValidPolicyName(policyName)) {
                fnShowErrorAndWait(
                        "Invalid Policy Name. Must be 3-15 chars, start with uppercase alphabet, and contain only alphabets, space, '-' or '&'.");
                fnClearScreen();
                fnPrintHeader("Add a Policy");
                continue;
            }
            if (fnIsDuplicatePolicyName(policyName)) {
                fnShowErrorAndWait("Policy Name already exists. Please enter a unique Policy Name.");
                fnClearScreen();
                fnPrintHeader("Add a Policy");
                continue;
            }
            break;
        }

        double premiumAmount;
        while (true) {
            System.out.print("Enter Premium Amount : ");
            String input = scanner.nextLine().trim();
            try {
                premiumAmount = Double.parseDouble(input);
                if (premiumAmount < Constants.MIN_PREMIUM_AMOUNT || premiumAmount > Constants.MAX_PREMIUM_AMOUNT) {
                    fnShowErrorAndWait("Invalid Premium Amount. Must be between Rs. 1000.00 and Rs. 25000.00.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                fnShowErrorAndWait("Invalid Premium Amount. Please enter a valid numeric value.");
            }
        }

        int policyCode = nextPolicyCode++;
        System.out.println("Policy Code          : " + policyCode);

        String record = policyCode + Constants.DELIMITER + policyName + Constants.DELIMITER
                + String.format("%.2f", premiumAmount);
        FileFunctions.fnAppendRecord(Constants.POLICY_FILE, record);

        System.out.println();
        System.out.println("Policy Successfully Added");
        fnWaitForKey("Press any key to go back to Insurance Policy Maintenance Menu");
    }

    /**
     * Updates the premium amount of an existing insurance policy.
     */
    private static void fnUpdatePremiumAmount() {
        fnClearScreen();
        fnPrintHeader("Update Premium Amount");

        if (FileFunctions.fnIsFileEmpty(Constants.POLICY_FILE)) {
            fnShowErrorAndWait("Policy file is empty. No policies available to update.");
            return;
        }

        List<String> records = FileFunctions.fnReadRecords(Constants.POLICY_FILE);
        int targetIndex = -1;
        String[] targetParts = null;

        while (true) {
            System.out.print("Enter Policy Code        : ");
            String codeInput = scanner.nextLine().trim();
            targetIndex = fnFindRecordIndexByKey(records, codeInput);
            if (targetIndex == -1) {
                fnShowErrorAndWait("Invalid Policy Code. Policy Code does not exist.");
                fnClearScreen();
                fnPrintHeader("Update Premium Amount");
                continue;
            }
            targetParts = records.get(targetIndex).split(Constants.DELIMITER_REGEX);
            break;
        }

        System.out.println("Policy Name              : " + targetParts[1]);
        System.out.println("Premium Amount           : " + targetParts[2]);

        double newPremium;
        while (true) {
            System.out.print("Enter new Premium Amount : ");
            String input = scanner.nextLine().trim();
            try {
                newPremium = Double.parseDouble(input);
                if (newPremium < Constants.MIN_PREMIUM_AMOUNT || newPremium > Constants.MAX_PREMIUM_AMOUNT) {
                    fnShowErrorAndWait("Invalid Premium Amount. Must be between Rs. 1000.00 and Rs. 25000.00.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                fnShowErrorAndWait("Invalid Premium Amount. Please enter a valid numeric value.");
            }
        }

        records.set(targetIndex, targetParts[0] + Constants.DELIMITER + targetParts[1]
                + Constants.DELIMITER + String.format("%.2f", newPremium));
        FileFunctions.fnWriteRecords(Constants.POLICY_FILE, records);

        System.out.println();
        System.out.println("Premium Amount Successfully Updated");
        fnWaitForKey("Press any key to go back to Insurance Policy Maintenance Menu");
    }

    /**
     * Displays all insurance policies in tabular format.
     */
    private static void fnViewAllPolicies() {
        fnClearScreen();
        fnPrintHeader("Policy Details");

        if (FileFunctions.fnIsFileEmpty(Constants.POLICY_FILE)) {
            fnShowErrorAndWait("Policy file is empty. No policies to display.");
            return;
        }

        List<String> records = FileFunctions.fnReadRecords(Constants.POLICY_FILE);
        System.out.printf("%-13s %-17s %-14s%n", "Policy Code", "Policy Name", "Premium Amount");
        System.out.printf("%-13s %-17s %-14s%n", "===========", "===========", "==============");
        for (String record : records) {
            String[] parts = record.split(Constants.DELIMITER_REGEX);
            if (parts.length >= 3) {
                System.out.printf("%-13s %-17s %-14s%n", parts[0], parts[1], parts[2]);
            }
        }

        System.out.println();
        fnWaitForKey("Press any key to go back to Insurance Policy Maintenance Menu");
    }

    /**
     * Displays the Customer Maintenance Menu and handles user selection.
     */
    public static void fnCustomerMenu() {
        while (true) {
            fnClearScreen();
            fnPrintHeader("Customer Maintenance Menu");
            System.out.println("1. Add Customer");
            System.out.println("2. Update Email Id");
            System.out.println("3. Print Customer Details");
            System.out.println("4. Goto Main Menu");
            System.out.println();
            System.out.print("Enter your choice : ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    fnAddCustomer();
                    break;
                case "2":
                    fnUpdateEmailId();
                    break;
                case "3":
                    fnViewAllCustomers();
                    break;
                case "4":
                    return;
                default:
                    fnShowErrorAndWait("Invalid choice. Please enter a number between 1 and 4.");
                    break;
            }
        }
    }

    /**
     * Adds a new customer after validating customer name and email id.
     */
    private static void fnAddCustomer() {
        fnClearScreen();
        fnPrintHeader("Add a Customer");

        String custName;
        while (true) {
            System.out.print("Enter Customer Name : ");
            custName = scanner.nextLine();
            if (!fnIsValidPersonName(custName)) {
                fnShowErrorAndWait(
                        "Invalid Customer Name. Must be 3-25 chars, start with uppercase alphabet, and contain only alphabets, space, '.' or '''.");
                fnClearScreen();
                fnPrintHeader("Add a Customer");
                continue;
            }
            break;
        }

        String emailId;
        while (true) {
            System.out.print("Enter Email Id      : ");
            emailId = scanner.nextLine().trim();
            if (!fnIsValidEmail(emailId)) {
                fnShowErrorAndWait(
                        "Invalid Email Id. Max 25 chars, min 5 chars before '@', min 5 chars after '@', and must contain '.' after '@'.");
                continue;
            }
            break;
        }

        int custId = nextCustId++;
        System.out.println("Customer Id         : " + custId);

        String record = custId + Constants.DELIMITER + custName + Constants.DELIMITER + emailId;
        FileFunctions.fnAppendRecord(Constants.CUSTOMER_FILE, record);

        System.out.println();
        System.out.println("Customer Successfully Added");
        fnWaitForKey("Press any key to go back to Customer Maintenance Menu");
    }

    /**
     * Updates the email id of an existing customer.
     */
    private static void fnUpdateEmailId() {
        fnClearScreen();
        fnPrintHeader("Update Email Id");

        if (FileFunctions.fnIsFileEmpty(Constants.CUSTOMER_FILE)) {
            fnShowErrorAndWait("Customer file is empty. No customers available to update.");
            return;
        }

        List<String> records = FileFunctions.fnReadRecords(Constants.CUSTOMER_FILE);
        int targetIndex = -1;
        String[] targetParts = null;

        while (true) {
            System.out.print("Enter Customer Id  : ");
            String idInput = scanner.nextLine().trim();
            targetIndex = fnFindRecordIndexByKey(records, idInput);
            if (targetIndex == -1) {
                fnShowErrorAndWait("Invalid Customer Id. Customer Id does not exist.");
                fnClearScreen();
                fnPrintHeader("Update Email Id");
                continue;
            }
            targetParts = records.get(targetIndex).split(Constants.DELIMITER_REGEX);
            break;
        }

        System.out.println("Customer Name      : " + targetParts[1]);
        System.out.println("Email Id           : " + targetParts[2]);

        String newEmail;
        while (true) {
            System.out.print("Enter new Email Id : ");
            newEmail = scanner.nextLine().trim();
            if (!fnIsValidEmail(newEmail)) {
                fnShowErrorAndWait(
                        "Invalid Email Id. Max 25 chars, min 5 chars before '@', min 5 chars after '@', and must contain '.' after '@'.");
                continue;
            }
            break;
        }

        records.set(targetIndex,
                targetParts[0] + Constants.DELIMITER + targetParts[1] + Constants.DELIMITER + newEmail);
        FileFunctions.fnWriteRecords(Constants.CUSTOMER_FILE, records);

        System.out.println();
        System.out.println("email id Successfully Updated");
        fnWaitForKey("Press any key to go back to Customer Maintenance Menu");
    }

    /**
     * Displays all customers in tabular format.
     */
    private static void fnViewAllCustomers() {
        fnClearScreen();
        fnPrintHeader("Customer Details");

        if (FileFunctions.fnIsFileEmpty(Constants.CUSTOMER_FILE)) {
            fnShowErrorAndWait("Customer file is empty. No customers to display.");
            return;
        }

        List<String> records = FileFunctions.fnReadRecords(Constants.CUSTOMER_FILE);
        System.out.printf("%-13s %-27s %-25s%n", "Customer Id", "Customer Name", "Email Id");
        System.out.printf("%-13s %-27s %-25s%n", "===========", "=============", "========");
        for (String record : records) {
            String[] parts = record.split(Constants.DELIMITER_REGEX);
            if (parts.length >= 3) {
                System.out.printf("%-13s %-27s %-25s%n", parts[0], parts[1], parts[2]);
            }
        }

        System.out.println();
        fnWaitForKey("Press any key to go back to Customer Maintenance Menu");
    }

    /**
     * Displays the Customer Insurance Policy Maintenance Menu and handles user
     * selection.
     */
    public static void fnCustomerInsurancePolicyMenu() {
        while (true) {
            fnClearScreen();
            fnPrintHeader("Customer Insurance Policy Maintenance Menu");
            System.out.println("1. Add Customer Insurance Policy");
            System.out.println("2. Update Nominee");
            System.out.println("3. Goto Main Menu");
            System.out.println();
            System.out.print("Enter your choice : ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    fnAddCustomerPolicy();
                    break;
                case "2":
                    fnUpdateNominee();
                    break;
                case "3":
                    return;
                default:
                    fnShowErrorAndWait("Invalid choice. Please enter a number between 1 and 3.");
                    break;
            }
        }
    }

    /**
     * Adds a new customer insurance policy after validating policy code, customer
     * id,
     * insurance amount, and nominee name.
     */
    private static void fnAddCustomerPolicy() {
        fnClearScreen();
        fnPrintHeader("Add Customer Insurance Policy");

        if (FileFunctions.fnIsFileEmpty(Constants.POLICY_FILE)) {
            fnShowErrorAndWait("Policy file is empty. Please add a policy first.");
            return;
        }
        if (FileFunctions.fnIsFileEmpty(Constants.CUSTOMER_FILE)) {
            fnShowErrorAndWait("Customer file is empty. Please add a customer first.");
            return;
        }

        List<String> policyRecords = FileFunctions.fnReadRecords(Constants.POLICY_FILE);
        System.out.println("Available Policies:");
        System.out.printf("%-13s %-17s%n", "Policy Code", "Policy Name");
        for (String rec : policyRecords) {
            String[] parts = rec.split(Constants.DELIMITER_REGEX);
            if (parts.length >= 2) {
                System.out.printf("%-13s %-17s%n", parts[0], parts[1]);
            }
        }
        System.out.println();

        String[] selectedPolicy;
        while (true) {
            System.out.print("Enter Policy Code          : ");
            String codeInput = scanner.nextLine().trim();
            int idx = fnFindRecordIndexByKey(policyRecords, codeInput);
            if (idx == -1) {
                fnShowErrorAndWait("Invalid Policy Code. Policy Code does not exist.");
                continue;
            }
            selectedPolicy = policyRecords.get(idx).split(Constants.DELIMITER_REGEX);
            break;
        }
        System.out.println("Policy Name                : " + selectedPolicy[1]);
        System.out.println();

        List<String> custRecords = FileFunctions.fnReadRecords(Constants.CUSTOMER_FILE);
        System.out.println("Available Customers:");
        System.out.printf("%-13s %-27s%n", "Customer Id", "Customer Name");
        for (String rec : custRecords) {
            String[] parts = rec.split(Constants.DELIMITER_REGEX);
            if (parts.length >= 2) {
                System.out.printf("%-13s %-27s%n", parts[0], parts[1]);
            }
        }
        System.out.println();

        String[] selectedCustomer;
        while (true) {
            System.out.print("Enter Customer Id          : ");
            String idInput = scanner.nextLine().trim();
            int idx = fnFindRecordIndexByKey(custRecords, idInput);
            if (idx == -1) {
                fnShowErrorAndWait("Invalid Customer Id. Customer Id does not exist.");
                continue;
            }
            selectedCustomer = custRecords.get(idx).split(Constants.DELIMITER_REGEX);
            break;
        }
        System.out.println("Customer Name              : " + selectedCustomer[1]);

        int insuranceAmount;
        while (true) {
            System.out.print("Enter the Insurance Amount : ");
            String amtInput = scanner.nextLine().trim();
            try {
                insuranceAmount = Integer.parseInt(amtInput);
                if (insuranceAmount < Constants.MIN_INSURANCE_AMOUNT
                        || insuranceAmount > Constants.MAX_INSURANCE_AMOUNT
                        || insuranceAmount % Constants.INSURANCE_AMOUNT_MULTIPLE != 0) {
                    fnShowErrorAndWait(
                            "Invalid Insurance Amount. Must be between 100000 and 1000000 in multiples of 100000.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                fnShowErrorAndWait("Invalid Insurance Amount. Please enter a valid integer.");
            }
        }

        String nomineeName;
        while (true) {
            System.out.print("Enter the Nominee Name     : ");
            nomineeName = scanner.nextLine();
            if (!fnIsValidPersonName(nomineeName)) {
                fnShowErrorAndWait(
                        "Invalid Nominee Name. Must be 3-25 chars, start with uppercase alphabet, and contain only alphabets, space, '.' or '''.");
                continue;
            }
            break;
        }

        double premiumPerLakh = Double.parseDouble(selectedPolicy[2]);
        double monthlyPremium = (insuranceAmount / 100000.0) * premiumPerLakh;
        int policyNumber = nextPolicyNumber++;

        System.out.println("Premium Amount to be paid  : " + String.format("%.2f", monthlyPremium));

        String record = policyNumber + Constants.DELIMITER
                + selectedPolicy[0] + Constants.DELIMITER
                + selectedCustomer[0] + Constants.DELIMITER
                + insuranceAmount + Constants.DELIMITER
                + nomineeName + Constants.DELIMITER
                + String.format("%.2f", monthlyPremium);
        FileFunctions.fnAppendRecord(Constants.CUSTOMER_POLICY_FILE, record);

        System.out.println();
        System.out.println("Customer Successfully Added");
        fnWaitForKey("Press any key to go back to Customer Insurance Policy Maintenance Menu");
    }

    /**
     * Updates the nominee name for an existing customer insurance policy.
     */
    private static void fnUpdateNominee() {
        fnClearScreen();
        fnPrintHeader("Update Nominee");

        if (FileFunctions.fnIsFileEmpty(Constants.CUSTOMER_POLICY_FILE)) {
            fnShowErrorAndWait("Customer policy file is empty. No policies available to update.");
            return;
        }

        List<String> records = FileFunctions.fnReadRecords(Constants.CUSTOMER_POLICY_FILE);
        int targetIndex = -1;
        String[] targetParts = null;

        while (true) {
            System.out.print("Enter Policy Number    : ");
            String numInput = scanner.nextLine().trim();
            targetIndex = fnFindRecordIndexByKey(records, numInput);
            if (targetIndex == -1) {
                fnShowErrorAndWait("Invalid Policy Number. Policy Number does not exist.");
                fnClearScreen();
                fnPrintHeader("Update Nominee");
                continue;
            }
            targetParts = records.get(targetIndex).split(Constants.DELIMITER_REGEX);
            break;
        }

        System.out.println("Nominee Name           : " + targetParts[4]);

        String newNominee;
        while (true) {
            System.out.print("Enter new Nominee Name : ");
            newNominee = scanner.nextLine();
            if (!fnIsValidPersonName(newNominee)) {
                fnShowErrorAndWait(
                        "Invalid Nominee Name. Must be 3-25 chars, start with uppercase alphabet, and contain only alphabets, space, '.' or '''.");
                continue;
            }
            break;
        }

        String updated = targetParts[0] + Constants.DELIMITER
                + targetParts[1] + Constants.DELIMITER
                + targetParts[2] + Constants.DELIMITER
                + targetParts[3] + Constants.DELIMITER
                + newNominee + Constants.DELIMITER
                + targetParts[5];
        records.set(targetIndex, updated);
        FileFunctions.fnWriteRecords(Constants.CUSTOMER_POLICY_FILE, records);

        System.out.println();
        System.out.println("nominee name Successfully Updated");
        fnWaitForKey("Press any key to go back to Customer Insurance Policy Maintenance Menu");
    }

    /**
     * Displays the Reports Menu and handles user selection.
     */
    public static void fnReportsMenu() {
        while (true) {
            fnClearScreen();
            fnPrintHeader("Reports Menu");
            System.out.println("1. Customer Report");
            System.out.println("2. Insurance Policy Report");
            System.out.println("3. Insurance Amount Report");
            System.out.println("4. Goto Main Menu");
            System.out.println();
            System.out.print("Enter your choice : ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    fnCustomerReport();
                    break;
                case "2":
                    fnInsurancePolicyReport();
                    break;
                case "3":
                    fnInsuranceAmountReport();
                    break;
                case "4":
                    return;
                default:
                    fnShowErrorAndWait("Invalid choice. Please enter a number between 1 and 4.");
                    break;
            }
        }
    }

    /**
     * Displays all policies taken by a specified customer.
     */
    private static void fnCustomerReport() {
        fnClearScreen();
        fnPrintHeader("Customer Report");

        if (FileFunctions.fnIsFileEmpty(Constants.CUSTOMER_FILE)) {
            fnShowErrorAndWait("Customer file is empty. No customers available.");
            return;
        }

        System.out.print("Enter Customer Id : ");
        String custId = scanner.nextLine().trim();

        List<String> custRecords = FileFunctions.fnReadRecords(Constants.CUSTOMER_FILE);
        int custIdx = fnFindRecordIndexByKey(custRecords, custId);
        if (custIdx == -1) {
            fnShowErrorAndWait("Invalid Customer Id. Customer Id does not exist.");
            return;
        }

        String[] custParts = custRecords.get(custIdx).split(Constants.DELIMITER_REGEX);
        System.out.println("Customer Name     : " + custParts[1]);
        System.out.println();

        System.out.printf("%-15s %-18s %-25s%n", "Policy Number", "Insurance Amount", "Nominee Name");
        System.out.printf("%-15s %-18s %-25s%n", "=============", "================", "============");

        List<String> custPolicyRecords = FileFunctions.fnReadRecords(Constants.CUSTOMER_POLICY_FILE);
        boolean found = false;
        for (String record : custPolicyRecords) {
            String[] parts = record.split(Constants.DELIMITER_REGEX);
            if (parts.length >= 5 && parts[2].trim().equals(custId)) {
                System.out.printf("%-15s %-18s %-25s%n", parts[0], parts[3], parts[4]);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No policies found for this customer.");
        }

        System.out.println();
        fnWaitForKey("Press any key to go back to Reports Menu");
    }

    /**
     * Displays each policy id, policy name, and total number of customers who have
     * taken that policy.
     */
    private static void fnInsurancePolicyReport() {
        fnClearScreen();
        fnPrintHeader("Insurance Policy Report");

        if (FileFunctions.fnIsFileEmpty(Constants.POLICY_FILE)) {
            fnShowErrorAndWait("Policy file is empty. No policies available.");
            return;
        }

        List<String> policyRecords = FileFunctions.fnReadRecords(Constants.POLICY_FILE);
        List<String> custPolicyRecords = FileFunctions.fnReadRecords(Constants.CUSTOMER_POLICY_FILE);

        System.out.printf("%-11s %-17s %-25s%n", "Policy Id", "Policy Name", "Total Number of Customers");
        System.out.printf("%-11s %-17s %-25s%n", "=========", "===========", "=========================");

        for (String policyRec : policyRecords) {
            String[] pParts = policyRec.split(Constants.DELIMITER_REGEX);
            if (pParts.length >= 2) {
                String policyId = pParts[0].trim();
                int count = 0;
                for (String cpRec : custPolicyRecords) {
                    String[] cpParts = cpRec.split(Constants.DELIMITER_REGEX);
                    if (cpParts.length >= 2 && cpParts[1].trim().equals(policyId)) {
                        count++;
                    }
                }
                System.out.printf("%-11s %-17s %-25d%n", policyId, pParts[1], count);
            }
        }

        System.out.println();
        fnWaitForKey("Press any key to go back to Reports Menu");
    }

    /**
     * Displays customer id, customer name, and insurance amount for all policies
     * where the insurance amount is more than 500000.
     */
    private static void fnInsuranceAmountReport() {
        fnClearScreen();
        fnPrintHeader("Insurance Amount Report");

        List<String> custPolicyRecords = FileFunctions.fnReadRecords(Constants.CUSTOMER_POLICY_FILE);
        List<String> custRecords = FileFunctions.fnReadRecords(Constants.CUSTOMER_FILE);

        System.out.printf("%-13s %-27s %-16s%n", "Customer Id", "Customer Name", "Insurance Amount");
        System.out.printf("%-13s %-27s %-16s%n", "===========", "=============", "================");

        boolean found = false;
        for (String cpRec : custPolicyRecords) {
            String[] cpParts = cpRec.split(Constants.DELIMITER_REGEX);
            if (cpParts.length >= 4) {
                try {
                    int amount = Integer.parseInt(cpParts[3].trim());
                    if (amount > Constants.REPORT_INSURANCE_THRESHOLD) {
                        String custId = cpParts[2].trim();
                        String custName = fnGetFieldByKey(custRecords, custId, 1);
                        System.out.printf("%-13s %-27s %-16d%n", custId, custName, amount);
                        found = true;
                    }
                } catch (NumberFormatException e) {
                    // Skip malformed record
                }
            }
        }

        if (!found) {
            System.out.println("No policies found with Insurance Amount more than 500000.");
        }

        System.out.println();
        fnWaitForKey("Press any key to go back to Reports Menu");
    }

    /**
     * Validates a policy name: 3 to 15 characters, starts with an uppercase
     * alphabet,
     * and contains only alphabets, blank space, hyphen (-), or ampersand (&).
     *
     * @param name policy name to validate
     * @return true if valid, false otherwise
     */
    private static boolean fnIsValidPolicyName(String name) {
        if (name == null || name.length() < 3 || name.length() > 15) {
            return false;
        }
        char first = name.charAt(0);
        if (first < 'A' || first > 'Z') {
            return false;
        }
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            boolean isAlpha = (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z');
            if (!isAlpha && c != ' ' && c != '-' && c != '&') {
                return false;
            }
        }
        return true;
    }

    /**
     * Checks if a policy name already exists in policy.txt (case-insensitive).
     *
     * @param name policy name to check
     * @return true if duplicate exists, false otherwise
     */
    private static boolean fnIsDuplicatePolicyName(String name) {
        List<String> records = FileFunctions.fnReadRecords(Constants.POLICY_FILE);
        for (String record : records) {
            String[] parts = record.split(Constants.DELIMITER_REGEX);
            if (parts.length >= 2 && parts[1].trim().equalsIgnoreCase(name.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Validates a customer name or nominee name: 3 to 25 characters, starts with an
     * uppercase
     * alphabet, and contains only alphabets, blank space, dot (.), or apostrophe
     * (').
     *
     * @param name person name to validate
     * @return true if valid, false otherwise
     */
    private static boolean fnIsValidPersonName(String name) {
        if (name == null || name.length() < 3 || name.length() > 25) {
            return false;
        }
        char first = name.charAt(0);
        if (first < 'A' || first > 'Z') {
            return false;
        }
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            boolean isAlpha = (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z');
            if (!isAlpha && c != ' ' && c != '.' && c != '\'') {
                return false;
            }
        }
        return true;
    }

    /**
     * Validates an email id: max 25 characters, contains exactly one '@',
     * minimum 5 characters before '@', minimum 5 characters after '@',
     * and at least one '.' present after '@'.
     *
     * @param email email id to validate
     * @return true if valid, false otherwise
     */
    private static boolean fnIsValidEmail(String email) {
        if (email == null || email.isEmpty() || email.length() > 25 || email.contains(" ")) {
            return false;
        }
        int atIndex = email.indexOf('@');
        if (atIndex == -1 || atIndex != email.lastIndexOf('@')) {
            return false;
        }
        String localPart = email.substring(0, atIndex);
        String domainPart = email.substring(atIndex + 1);
        if (localPart.length() < 5 || domainPart.length() < 5) {
            return false;
        }
        return domainPart.indexOf('.') != -1;
    }

    /**
     * Finds the index of a record whose first field matches the given key.
     *
     * @param records list of records
     * @param key     primary key value to search
     * @return index of matching record, or -1 if not found
     */
    private static int fnFindRecordIndexByKey(List<String> records, String key) {
        for (int i = 0; i < records.size(); i++) {
            String[] parts = records.get(i).split(Constants.DELIMITER_REGEX);
            if (parts.length >= 1 && parts[0].trim().equals(key)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Retrieves a specific field value for a record matching the given key.
     *
     * @param records    list of records
     * @param key        primary key value
     * @param fieldIndex index of the field to return
     * @return field value if found, empty string otherwise
     */
    private static String fnGetFieldByKey(List<String> records, String key, int fieldIndex) {
        int idx = fnFindRecordIndexByKey(records, key);
        if (idx != -1) {
            String[] parts = records.get(idx).split(Constants.DELIMITER_REGEX);
            if (fieldIndex >= 0 && fieldIndex < parts.length) {
                return parts[fieldIndex];
            }
        }
        return "";
    }

    /**
     * Prints the standard screen title and subtitle banner.
     *
     * @param subTitle screen title to display below the system title
     */
    private static void fnPrintHeader(String subTitle) {
        System.out.println("Insurance Information System");
        System.out.println("============================");
        System.out.println();
        System.out.println("        " + subTitle);
        StringBuilder underline = new StringBuilder("        ");
        for (int i = 0; i < subTitle.length(); i++) {
            underline.append("=");
        }
        System.out.println(underline.toString());
        System.out.println();
    }

    /**
     * Displays an error message and waits for a key press to continue/clear.
     *
     * @param message error message to display
     */
    private static void fnShowErrorAndWait(String message) {
        System.out.println();
        System.out.println("Error: " + message);
        fnWaitForKey("Press Enter key to continue...");
    }

    /**
     * Prompts the user with a message and waits for a key press.
     *
     * @param prompt message to display
     */
    private static void fnWaitForKey(String prompt) {
        System.out.println(prompt);
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }
    }

    /**
     * Clears the console screen when running in an interactive terminal.
     */
    private static void fnClearScreen() {
        if (System.console() != null) {
            System.out.print("\033[H\033[2J");
            System.out.flush();
        } else {
            System.out.println();
        }
    }
}
