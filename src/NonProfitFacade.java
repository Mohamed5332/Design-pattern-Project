import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Task Owner: Mohamed Ghoneem
 * Module: System Integration (Page 1 & Page 2 of UML Class Diagram)
 * Design Pattern: Facade Pattern — Facade (also the Receiver of the Command Pattern)
 *
 * Gives the user-side MVC layer ONE simple entry point to the whole non-profit
 * system. Behind it sit the subsystems built by the team:
 *   - Users / Beneficiaries        (User, Beneficiary)
 *   - Beneficiary Management       (ResourceDistribution, ImpactEvaluation)
 *   - Communication Module         (NotificationService + Email / SMS / SocialMediaAdapter strategies)
 *   - Event Management             (EventRegistration)
 *   - Persistence                  (DatabaseConnection Singleton)
 *
 * The controller never creates strategies, distributions or registrations itself;
 * it only calls the facade.
 */
public class NonProfitFacade {
    public static final String CHANNEL_EMAIL = "email";
    public static final String CHANNEL_SMS = "sms";
    public static final String CHANNEL_SOCIAL = "social";

    private final Map<Integer, User> users;
    private final Map<String, CommunicationStrategy> channels;
    private final NotificationService notificationService;
    private final DatabaseConnection db;

    private int nextDistributionId = 1001;
    private int nextEvaluationId = 501;
    private int nextRegistrationId = 7001;

    public NonProfitFacade() {
        this(new EmailStrategy("smtp.nonprofit-org.eg"),
             new SmsStrategy("Masr-SMS-Gateway"),
             new SocialMediaAdapter(new ExternalSocialMediaAPI("SOC-API-KEY-2026-9981"), "Facebook & X"));
    }

    public NonProfitFacade(CommunicationStrategy email, CommunicationStrategy sms, CommunicationStrategy social) {
        this.users = new LinkedHashMap<>();
        this.channels = new LinkedHashMap<>();
        channels.put(CHANNEL_EMAIL, email);
        channels.put(CHANNEL_SMS, sms);
        channels.put(CHANNEL_SOCIAL, social);
        this.notificationService = new NotificationService(email);
        this.db = DatabaseConnection.getInstance();
    }

    // ------------------------------------------------------------------
    // Users
    // ------------------------------------------------------------------

    public void registerUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }
        if (users.containsKey(user.getUserId())) {
            throw new IllegalArgumentException("A user with id " + user.getUserId() + " already exists.");
        }
        users.put(user.getUserId(), user);
        db.executeQuery("INSERT INTO users (id, name, role) VALUES (" + user.getUserId()
                + ", '" + sql(user.getName()) + "', '" + sql(user.getRole()) + "')");
    }

    public Beneficiary registerBeneficiary(int id, String name, String email, String phone, String address) {
        Beneficiary beneficiary = new Beneficiary(id, name, email, phone, address);
        registerUser(beneficiary);
        return beneficiary;
    }

    public User findUser(int userId) {
        User user = users.get(userId);
        if (user == null) {
            throw new IllegalArgumentException("No user found with id " + userId + ".");
        }
        return user;
    }

    public Beneficiary findBeneficiary(int userId) {
        User user = findUser(userId);
        if (!(user instanceof Beneficiary)) {
            throw new IllegalArgumentException(user.getName() + " is not a beneficiary.");
        }
        return (Beneficiary) user;
    }

    public List<User> getAllUsers() {
        return Collections.unmodifiableList(new ArrayList<>(users.values()));
    }

    // ------------------------------------------------------------------
    // Beneficiary management
    // ------------------------------------------------------------------

    public void addNeed(int beneficiaryId, String need) {
        findBeneficiary(beneficiaryId).updateNeeds(need);
    }

    public boolean removeNeed(int beneficiaryId, String need) {
        return findBeneficiary(beneficiaryId).fulfillNeed(need);
    }

    /**
     * Delivers a resource, records it (DB + beneficiary history) and marks the
     * matching need as fulfilled — one call instead of three subsystem calls.
     */
    public ResourceDistribution distributeResource(int beneficiaryId, String resourceType, int quantity) {
        Beneficiary beneficiary = findBeneficiary(beneficiaryId);
        ResourceDistribution distribution =
                new ResourceDistribution(nextDistributionId++, resourceType, quantity, beneficiary);
        distribution.recordDistribution();
        beneficiary.fulfillNeed(resourceType);
        return distribution;
    }

    /**
     * Records a compensating entry for a distribution that was cancelled and puts
     * the need back on the beneficiary's list. Distribution records are an audit
     * trail, so the original entry is kept.
     */
    public void reverseDistribution(ResourceDistribution distribution) {
        if (distribution == null) {
            throw new IllegalArgumentException("Distribution cannot be null.");
        }
        db.executeQuery("INSERT INTO distribution_reversals (distribution_id) VALUES ("
                + distribution.getDistributionId() + ")");
        distribution.getBeneficiary().updateNeeds(distribution.getResourceType());
    }

    public String evaluateImpact(int beneficiaryId, String programName, int score, String notes) {
        ImpactEvaluation evaluation =
                new ImpactEvaluation(nextEvaluationId++, programName, score, notes, findBeneficiary(beneficiaryId));
        return evaluation.calculateImpact();
    }

    // ------------------------------------------------------------------
    // Communication
    // ------------------------------------------------------------------

    public void sendNotification(int userId, String message, String channel) {
        notificationService.setStrategy(channelFor(channel));
        notificationService.sendNotification(findUser(userId), message);
    }

    public void broadcast(String message, String channel) {
        notificationService.setStrategy(channelFor(channel));
        notificationService.broadcastNotification(new ArrayList<>(users.values()), message);
    }

    public List<String> getChannels() {
        return Collections.unmodifiableList(new ArrayList<>(channels.keySet()));
    }

    // ------------------------------------------------------------------
    // Events
    // ------------------------------------------------------------------

    public EventRegistration registerForEvent(int userId, String eventName) {
        if (eventName == null || eventName.trim().isEmpty()) {
            throw new IllegalArgumentException("Event name cannot be empty.");
        }
        User user = findUser(userId);
        int registrationId = nextRegistrationId++;
        String ticket = "TCK-" + registrationId;
        EventRegistration registration = new EventRegistration(registrationId, ticket, user);
        user.addRegistration(registration);
        db.executeQuery("INSERT INTO event_registrations (id, user_id, event, ticket) VALUES ("
                + registrationId + ", " + userId + ", '" + sql(eventName.trim()) + "', '" + ticket + "')");
        notificationService.setStrategy(channels.get(CHANNEL_EMAIL));
        notificationService.sendNotification(user,
                "You are registered for \"" + eventName.trim() + "\". Your ticket code is " + ticket + ".");
        return registration;
    }

    private CommunicationStrategy channelFor(String channel) {
        CommunicationStrategy strategy = (channel == null) ? null : channels.get(channel.trim().toLowerCase());
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown channel '" + channel + "'. Use one of " + channels.keySet() + ".");
        }
        return strategy;
    }

    private static String sql(String value) {
        return value.replace("'", "''");
    }
}
