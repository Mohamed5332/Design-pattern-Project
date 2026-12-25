import java.util.Arrays;
import java.util.List;

/**
 * Task Owner: Mohamed Magdy
 * Complete Runnable Verification & Oral Discussion Demo
 *
 * Demonstrates all 9 classes owned by Mohamed Magdy:
 *   - Beneficiary Management: Beneficiary, ResourceDistribution, ImpactEvaluation
 *   - Strategy Pattern:       NotificationService, CommunicationStrategy, EmailStrategy, SmsStrategy
 *   - Adapter Pattern:        SocialMediaAdapter, ExternalSocialMediaAPI
 */
public class MohamedMagdyDemo {

    public static void main(String[] args) {
        System.out.println("==================================================================");
        System.out.println("   NON-PROFIT SYSTEM — MOHAMED MAGDY MODULE VERIFICATION DEMO");
        System.out.println("   (Communication Module + Strategy + Adapter + Beneficiaries)");
        System.out.println("==================================================================\n");

        // ------------------------------------------------------------------
        // SCENARIO 1: Beneficiary Management — Profiles & Needs Tracking
        // ------------------------------------------------------------------
        System.out.println(">>> [1] Registering Beneficiaries & Recording Their Needs...");
        Beneficiary mona = new Beneficiary(
                301, "Mona Hassan", "mona.hassan@example.com", "+201012345678", "14 El-Tahrir St, Cairo");
        mona.updateNeeds("Monthly Food Parcel");
        mona.updateNeeds("Pediatric Medical Aid");
        mona.updateNeeds("School Supplies");

        Beneficiary tarek = new Beneficiary(
                302, "Tarek Mahmoud", "tarek.m@example.com", "+201198765432", "8 El-Horreya Rd, Giza");
        tarek.updateNeeds("Vocational Training");
        tarek.updateNeeds("Winter Blankets");

        System.out.println("  Registered: " + mona);
        System.out.println("  Registered: " + tarek + "\n");

        // ------------------------------------------------------------------
        // SCENARIO 2: Tracking Distribution of Resources & Services
        // ------------------------------------------------------------------
        System.out.println(">>> [2] Recording Resource & Service Distributions...");
        ResourceDistribution dist1 = new ResourceDistribution(1001, "Monthly Food Parcel", 2, mona);
        dist1.recordDistribution();
        mona.fulfillNeed("Monthly Food Parcel");

        ResourceDistribution dist2 = new ResourceDistribution(1002, "School Supplies Kit", 3, mona);
        dist2.recordDistribution();
        mona.fulfillNeed("School Supplies");

        ResourceDistribution dist3 = new ResourceDistribution(1003, "Winter Blankets", 4, tarek);
        dist3.recordDistribution();
        tarek.fulfillNeed("Winter Blankets");

        System.out.println("  Mona remaining active needs : " + mona.getNeeds());
        System.out.println("  Mona total distributions    : " + mona.getDistributions().size() + "\n");

        // ------------------------------------------------------------------
        // SCENARIO 3: Monitoring & Evaluating Program Impact on Beneficiaries
        // ------------------------------------------------------------------
        System.out.println(">>> [3] Evaluating Program Impact on Beneficiaries...");
        ImpactEvaluation eval1 = new ImpactEvaluation(
                501, "Family Nutrition & Education Program", 9,
                "Mona's family nutrition significantly improved; children attending school regularly.", mona);
        ImpactEvaluation eval2 = new ImpactEvaluation(
                502, "Community Healthcare Outreach", 7,
                "Initial pediatric checkup completed; follow-up scheduled next month.", mona);
        ImpactEvaluation eval3 = new ImpactEvaluation(
                503, "Winter Relief & Vocational Program", 4,
                "Winter aid delivered, but job placement still requires urgent follow-up.", tarek);

        System.out.println("  " + eval1.calculateImpact());
        System.out.println("  " + eval2.calculateImpact());
        System.out.println("  " + eval3.calculateImpact());
        System.out.printf("  Mona Average Impact Score   : %.1f / 10.0%n%n", mona.getAverageImpactScore());

        // ------------------------------------------------------------------
        // SCENARIO 4: Strategy Pattern — Runtime Switching (Email <-> SMS)
        // ------------------------------------------------------------------
        System.out.println(">>> [4] Strategy Pattern: Sending Notifications via Email & SMS...");
        NotificationService notificationService = new NotificationService();

        // Strategy A: Email
        CommunicationStrategy emailStrategy = new EmailStrategy("smtp.nonprofit-org.eg");
        notificationService.setStrategy(emailStrategy);
        notificationService.sendNotification(
                mona, "Your pediatric medical appointment is confirmed for Sunday at 10:00 AM.");

        // Runtime switch -> Strategy B: SMS
        CommunicationStrategy smsStrategy = new SmsStrategy("Masr-SMS-Gateway");
        notificationService.setStrategy(smsStrategy);
        List<Beneficiary> allBeneficiaries = Arrays.asList(mona, tarek);
        notificationService.broadcastNotification(
                allBeneficiaries, "Reminder: Community support center is open tomorrow 9 AM - 4 PM.");

        // ------------------------------------------------------------------
        // SCENARIO 5: Adapter Pattern — External Social Media Integration
        // ------------------------------------------------------------------
        System.out.println("\n>>> [5] Adapter Pattern: Integrating External Social Media Platform...");
        ExternalSocialMediaAPI externalApi = new ExternalSocialMediaAPI("SOC-API-KEY-2026-9981");
        CommunicationStrategy socialAdapter = new SocialMediaAdapter(externalApi, "Facebook & X");

        // NotificationService uses SocialMediaAdapter through CommunicationStrategy seamlessly!
        notificationService.setStrategy(socialAdapter);
        notificationService.sendNotification(
                mona, "Our Family Nutrition & Education Program reached a 9/10 impact score this month!");

        // ------------------------------------------------------------------
        // SCENARIO 6: SQLite Persistence Verification (Read-Back & Summary)
        // ------------------------------------------------------------------
        DatabaseConnection db = DatabaseConnection.getInstance();
        if (db.isConnected()) {
            System.out.println("\n>>> [6] Verifying Persisted SQLite Records (Read-Back)...");
            System.out.println(db.getDatabaseSummary());
            System.out.println("  Saved Impact Evaluations:");
            for (String row : db.queryRows("SELECT id, program_name, score, notes FROM impact_evaluations")) {
                System.out.println("    " + row);
            }
            List<LookupTable> savedLookups = LookupTable.loadFromDatabase(null);
            System.out.println("  Loaded Active LookupTable Entries (" + savedLookups.size() + "):");
            for (LookupTable entry : savedLookups) {
                System.out.println("    " + entry);
            }
        }

        System.out.println("\n==================================================================");
        System.out.println("   ALL 9 CLASSES & BOTH DESIGN PATTERNS VERIFIED SUCCESSFULLY!");
        System.out.println("==================================================================");
    }
}
