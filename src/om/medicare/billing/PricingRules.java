package om.medicare.billing;

/*
 * this class have all pricing logic
 * values are fixed based on question
 * server will call this class
 */
public class PricingRules {

    // return base price using service code
    public static double getBaseFee(String sCode) {

        // checking service code
        if (sCode == null) {
            return 0;
        }

        switch (sCode.toUpperCase()) {

            case "CONS100":
                return 12.0;   // consult fee

            case "LAB210":
                return 8.5;    // lab test

            case "IMG330":
                return 25.0;   // imaging

            case "US400":
                return 35.0;   // ultrasound

            case "MRI700":
                return 180.0;  // mri scan

            default:
                return 0;      // if code not match
        }
    }

    // percent discount based on insurance plan
    public static double getInsuranceDiscountPercent(String plan) {

        if (plan.equalsIgnoreCase("Premium")) {
            return 0.15; // 15 percent
        }

        if (plan.equalsIgnoreCase("Standard")) {
            return 0.10; // 10 percent
        }

        // basic plan
        return 0;
    }

    // flat discount value
    public static double getInsuranceFlatDiscount(String plan) {

        if (plan.equalsIgnoreCase("Premium")) {
            return 5; // fixed amount
        }

        if (plan.equalsIgnoreCase("Standard")) {
            return 8; // fixed
        }

        // basic user
        return 10;
    }

    // extra charges based on patient type
    public static double getPatientTypeSurcharge(String type) {

        if (type.equalsIgnoreCase("Emergency")) {
            return 0.15; // extra charge
        }

        if (type.equalsIgnoreCase("Inpatient")) {
            return 0.05; // some extra
        }

        // outpatient case
        return 0;
    }
}
