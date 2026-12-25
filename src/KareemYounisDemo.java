/**
 * Task Owner: Kareem Younis - 22P0136
 * Demo for the Volunteer module (Iterator) and Reporting (Template Method).
 */
import java.util.List;

public class KareemYounisDemo {
    public static void main(String[] args) {
        System.out.println("--- 1. Volunteers (Iterator) ---");
        Volunteer sara = new Volunteer(201, "Sara Nabil", "sara@example.com", "+201000000002",
                List.of("First Aid"), "Weekends");
        Volunteer omar = new Volunteer(202, "Omar Adel", "omar@example.com", "+201000000003",
                List.of("Teaching"), "Evenings");
        VolunteerCollection volunteers = new VolunteerCollection();
        volunteers.addVolunteer(sara);
        volunteers.addVolunteer(omar);
        Iterator it = volunteers.createIterator();
        while (it.hasNext()) {
            System.out.println(it.next().getContactInfo());
        }

        System.out.println("\n--- 2. Task, hours and certificate ---");
        Event bazaar = new Event(1, "Charity Bazaar", "Fundraiser", "Cairo", 50);
        VolunteerTask desk = new VolunteerTask(11, "First Aid Desk", "First Aid", bazaar);
        desk.assignVolunteer(sara);
        desk.recordHours(5);
        VolunteerCertificate certificate = new VolunteerCertificate(1, sara);
        sara.addCertificate(certificate);
        System.out.println(certificate.generateCertificate());
        try {
            new VolunteerCertificate(2, omar);
        } catch (IllegalArgumentException e) {
            System.out.println("Refused: " + e.getMessage());
        }

        System.out.println("\n--- 3. Reports (Template Method) ---");
        Donor donor = new Donor(101, "Ali Hassan", "ali@example.com", "+201000000001", "Individual");
        Beneficiary family = new Beneficiary(301, "Mona Said", "mona@example.com", "+201000000004", "Giza");
        ReportGenerator donationReport = new DonationReportGenerator(List.of(
                new OnlineDonationFactory().createDonation(100, donor),
                new CheckDonationFactory("CHK-1", "NBE").createDonation(250, donor)));
        ReportGenerator impactReport = new ImpactReportGenerator(List.of(
                new ImpactEvaluation(1, "Food Support", 9, "Needs met", family),
                new ImpactEvaluation(2, "Education", 6, "In progress", family)));
        donationReport.generateReport();
        impactReport.generateReport();
    }
}
