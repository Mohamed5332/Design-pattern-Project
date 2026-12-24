import java.util.List;
import java.util.Locale;

/**
 * Author: Mahmoud Nashaat
 * Student ID: 22P0126
 * Team: 13
 * Course: CSE336
 * Module: Donation Management
 * Patterns: Factory Method and Decorator
 */
public class MahmoudNashaatDemo {
    private static final double EPSILON = 1e-6;
    private static int passedChecks = 0;

    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("  Non-Profit Organization Management System (CSE336)");
        System.out.println("  Donation Management Module Demo - Mahmoud Nashaat (22P0126)");
        System.out.println("============================================================");

        // ------------------------------------------------------------
        // Section 1: System Initialization
        // ------------------------------------------------------------
        section("1. System Initialization");
        NonProfitFacade facade = new NonProfitFacade();
        MainController controller = new MainController(facade);
        Donor donor = new Donor(101, "Ahmed Ali", "ahmed@example.com", "+201000000101", "Individual");
        UserView donorView = new UserView(donor, controller);

        donorView.displayDashboard();
        check(donor.getDonationHistory().isEmpty(), "Initial donation history is empty");
        check(Double.compare(0.0, donor.getTotalDonated()) == 0, "Initial total donated equals $0.00");

        // ------------------------------------------------------------
        // Section 2: Factory Method Pattern (Polymorphic Creation via MVC/Facade/Command)
        // ------------------------------------------------------------
        section("2. Factory Method Pattern");
        // Client code depends only on the abstract DonationFactory creator type.
        DonationFactory onlineFactory = new OnlineDonationFactory();
        DonationFactory checkFactory = new CheckDonationFactory("CHK-1001", "Bank Misr");
        DonationFactory inKindFactory = new InKindDonationFactory("Medical Equipment");

        // Process all three donation types through the real UserView -> Controller -> Facade -> Command pipeline.
        donorView.donate(onlineFactory, 100.0);
        donorView.donate(checkFactory, 250.0);
        donorView.donate(inKindFactory, 150.0);

        List<Donation> history = donor.getDonationHistory();
        System.out.println("\nRecorded donations in donor history:");
        for (Donation donation : history) {
            System.out.println("  - ID: #" + donation.getDonationId()
                    + " | Type: " + donation.getClass().getSimpleName()
                    + " | Amount: $" + String.format(Locale.ROOT, "%.2f", donation.getAmount())
                    + " | Details: " + donation.getDetails());
        }

        check(history.size() == 3, "Donation history contains 3 donations");
        Donation firstOnline = history.get(0);
        Donation secondCheck = history.get(1);
        Donation thirdInKind = history.get(2);

        check(firstOnline instanceof OnlineDonation, "First product is OnlineDonation");
        check(secondCheck instanceof CheckDonation, "Second product is CheckDonation");
        check(thirdInKind instanceof InKindDonation, "Third product is InKindDonation");
        check(secondCheck.getDonationId() == firstOnline.getDonationId() + 1
                && thirdInKind.getDonationId() == secondCheck.getDonationId() + 1,
                "All factories share unique sequential donation IDs ("
                        + firstOnline.getDonationId() + ", "
                        + secondCheck.getDonationId() + ", "
                        + thirdInKind.getDonationId() + ")");
        check(approxEquals(500.0, donor.getTotalDonated()), "Total donated amount equals $500.00");

        // ------------------------------------------------------------
        // Section 3: Decorator Pattern (Standalone Progressive Composition)
        // ------------------------------------------------------------
        section("3. Decorator Pattern (Standalone Receipt Composition)");
        System.out.println("Note: Tax ID and deductible values below are simulated data for demonstration only.");

        // Stage A: Concrete Component referenced through the Receipt interface.
        Receipt receipt = new BasicReceipt(9001, 100.0);
        String stageA = receipt.generateContent();
        System.out.println("\n[Stage A - Basic Receipt]");
        System.out.println(stageA);
        check(stageA.contains("Receipt #: 9001") && stageA.contains("$100.00"),
                "Stage A generates core basic receipt content");

        // Stage B: Wrap dynamically with TaxDocumentDecorator using the same Receipt reference.
        receipt = new TaxDocumentDecorator(receipt, "DEMO-TAX-ID-0000", 100.0);
        String stageB = receipt.generateContent();
        System.out.println("\n[Stage B - Wrapped with TaxDocumentDecorator (Simulated Tax Data)]");
        System.out.println(stageB);
        check(stageB.startsWith(stageA)
                && stageB.contains("DEMO-TAX-ID-0000")
                && stageB.contains("Deductible Amount : $100.00"),
                "Stage B dynamically adds simulated tax document details");

        // Stage C: Wrap dynamically with ThankYouDecorator using the same Receipt reference.
        receipt = new ThankYouDecorator(receipt, "Thank you for your support!");
        String stageC = receipt.generateContent();
        System.out.println("\n[Stage C - Wrapped with ThankYouDecorator]");
        System.out.println(stageC);
        check(stageC.startsWith(stageB) && stageC.contains("Thank you for your support!"),
                "Stage C dynamically adds custom thank-you message");
        check(donor.getDonationHistory().size() == 3,
                "Standalone decorator example does not modify donor history");

        // ------------------------------------------------------------
        // Section 4: Automatic Receipt Integration
        // ------------------------------------------------------------
        section("4. Automatic Receipt Integration");
        for (Donation donation : donor.getDonationHistory()) {
            Receipt generated = donation.getReceipt();
            check(generated != null, "Donation #" + donation.getDonationId() + " has a generated receipt");
            String content = generated.generateContent();
            String expectedAmount = "$" + String.format(Locale.ROOT, "%.2f", donation.getAmount());

            check(content.contains("Receipt #: " + donation.getDonationId()) && content.contains(expectedAmount),
                    "Receipt #" + donation.getDonationId() + " matches donation ID and amount (" + expectedAmount + ")");
            check(content.contains("DEMO-TAX-ID-0000") && content.contains("Deductible Amount : " + expectedAmount),
                    "Receipt #" + donation.getDonationId() + " contains simulated tax document details");
            check(content.contains("Thank you for your support!"),
                    "Receipt #" + donation.getDonationId() + " contains thank-you message");

            System.out.println("\n[Generated Receipt for " + donation.getClass().getSimpleName()
                    + " #" + donation.getDonationId() + "]");
            System.out.println(content);
        }

        // ------------------------------------------------------------
        // Section 5: Validation
        // ------------------------------------------------------------
        section("5. Input Validation");
        int sizeBeforeValidation = donor.getDonationHistory().size();
        double totalBeforeValidation = donor.getTotalDonated();

        // MainController rejects invalid donation amounts without propagating an uncaught exception.
        donorView.donate(onlineFactory, -50.0);
        donorView.donate(onlineFactory, 0.0);

        expectIllegalArgument(
                () -> new CheckDonationFactory("   ", "Bank Misr"),
                "Blank check number is rejected");
        expectIllegalArgument(
                () -> new InKindDonationFactory("   "),
                "Blank in-kind item description is rejected");
        expectIllegalArgument(
                () -> new TaxDocumentDecorator(null, "DEMO-TAX-ID-0000", 100.0),
                "Null wrapped receipt is rejected");

        check(donor.getDonationHistory().size() == sizeBeforeValidation,
                "Rejected requests do not change donation history size");
        check(approxEquals(totalBeforeValidation, donor.getTotalDonated()),
                "Rejected requests do not change total donated amount");

        // ------------------------------------------------------------
        // Section 6: Undo Functionality (Command Pattern LIFO Integration)
        // ------------------------------------------------------------
        section("6. Undo Functionality");
        System.out.println("Before undo -> History: " + donor.getDonationHistory().size()
                + ", Total: $" + String.format(Locale.ROOT, "%.2f", donor.getTotalDonated()));
        check(donor.getDonationHistory().size() == 3 && approxEquals(500.0, donor.getTotalDonated()),
                "State before undo is History = 3, Total = $500.00");

        // Undo 1: Removes the latest In-Kind donation ($150.00).
        System.out.println("\nUndoing latest donation (In-Kind $150.00)...");
        donorView.undo();
        check(donor.getDonationHistory().size() == 2
                && approxEquals(350.0, donor.getTotalDonated())
                && donor.getDonationHistory().get(0) == firstOnline
                && donor.getDonationHistory().get(1) == secondCheck,
                "After 1st undo (LIFO): History = 2, Total = $350.00 (Online and Check remain)");

        // Undo 2: Removes the Check donation ($250.00).
        System.out.println("\nUndoing second-latest donation (Check $250.00)...");
        donorView.undo();
        check(donor.getDonationHistory().size() == 1
                && approxEquals(100.0, donor.getTotalDonated())
                && donor.getDonationHistory().get(0) == firstOnline,
                "After 2nd undo (LIFO): History = 1, Total = $100.00 (Online remains)");

        // Undo 3: Removes the Online donation ($100.00).
        System.out.println("\nUndoing first donation (Online $100.00)...");
        donorView.undo();
        check(donor.getDonationHistory().isEmpty()
                && Double.compare(0.0, donor.getTotalDonated()) == 0,
                "After 3rd undo (LIFO): History = 0, Total = $0.00");

        System.out.println("\nFinal donor dashboard:");
        donorView.displayDashboard();

        // ------------------------------------------------------------
        // Section 7: Final Verification Summary
        // ------------------------------------------------------------
        section("7. Final Verification Summary");
        System.out.println("  - Factory Method verification : VERIFIED");
        System.out.println("  - Decorator verification      : VERIFIED");
        System.out.println("  - Donation processing         : VERIFIED");
        System.out.println("  - Input validation            : VERIFIED");
        System.out.println("  - Undo workflow (LIFO)        : VERIFIED");
        System.out.println("  - Total checks passed         : " + passedChecks);
        System.out.println("\nAll Donation Management Module checks passed successfully.");
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("==================== " + title + " ====================");
    }

    private static void check(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError("Verification failed: " + description);
        }
        passedChecks++;
        System.out.println("[PASS] " + description);
    }

    private static void expectIllegalArgument(Runnable action, String description) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            check(true, description + " -> " + e.getMessage());
            return;
        }
        check(false, description + " (expected IllegalArgumentException)");
    }

    private static boolean approxEquals(double expected, double actual) {
        return Math.abs(expected - actual) < EPSILON;
    }
}
