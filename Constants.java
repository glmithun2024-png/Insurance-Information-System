/**
 * Constants interface containing shared constants, return codes, file paths,
 * validation limits, and hardcoded login credentials for the Insurance Information System.
 */
public interface Constants {

    /** Return code indicating valid operation or authentication. */
    int VALID = 1;

    /** Return code indicating invalid operation or authentication. */
    int INVALID = 0;

    /** File path for insurance policy master records. */
    String POLICY_FILE = "policy.txt";

    /** File path for customer master records. */
    String CUSTOMER_FILE = "cust.txt";

    /** File path for customer insurance policy records. */
    String CUSTOMER_POLICY_FILE = "custpolicy.txt";

    /** Field delimiter used in data files. */
    String DELIMITER = "|";

    /** Regex for splitting fields by delimiter. */
    String DELIMITER_REGEX = "\\|";

    /** Starting auto-generated policy code. */
    int INITIAL_POLICY_CODE = 101;

    /** Starting auto-generated 4-digit customer id. */
    int INITIAL_CUST_ID = 1001;

    /** Starting auto-generated 5-digit customer policy number. */
    int INITIAL_POLICY_NUMBER = 10001;

    /** Minimum premium amount per lakh per month. */
    double MIN_PREMIUM_AMOUNT = 1000.00;

    /** Maximum premium amount per lakh per month. */
    double MAX_PREMIUM_AMOUNT = 25000.00;

    /** Minimum insurance amount. */
    int MIN_INSURANCE_AMOUNT = 100000;

    /** Maximum insurance amount. */
    int MAX_INSURANCE_AMOUNT = 1000000;

    /** Step / multiple for insurance amount. */
    int INSURANCE_AMOUNT_MULTIPLE = 100000;

    /** Threshold for Insurance Amount Report (more than 500000). */
    int REPORT_INSURANCE_THRESHOLD = 500000;

    /** Hardcoded login user id (case-insensitive comparison). */
    String HARDCODED_USER_ID = "User-1";

    /** Hardcoded login password (case-sensitive comparison). */
    String HARDCODED_PASSWORD = "password123";
}

