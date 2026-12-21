/**
 * Task Owner: Mohamed Magdy
 * Module: Communication Module (Page 3 of UML Class Diagram)
 * Design Pattern: Adapter Pattern — Adaptee (Third-Party Social Media SDK)
 *
 * Represents an external social media platform API (e.g., Facebook / X / Instagram)
 * whose method signature publishPost(text, channel) is incompatible with our
 * internal CommunicationStrategy interface send(user, msg).
 */
public class ExternalSocialMediaAPI {
    private String apiKey;

    public ExternalSocialMediaAPI(String apiKey) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalArgumentException("Social Media API key cannot be null or empty.");
        }
        this.apiKey = apiKey.trim();
    }

    /**
     * Publishes an outreach or engagement post to an external social media channel.
     *
     * @param text    post content to publish
     * @param channel social platform name (e.g., "Facebook", "X", "Instagram")
     * @return true if published successfully, false otherwise
     */
    public boolean publishPost(String text, String channel) {
        if (apiKey.length() < 5) {
            System.out.println("[SOCIAL API ERROR] Invalid API key. Authentication failed.");
            return false;
        }
        if (text == null || text.trim().isEmpty()) {
            System.out.println("[SOCIAL API ERROR] Cannot publish an empty social media post.");
            return false;
        }

        String targetChannel = (channel == null || channel.trim().isEmpty())
                ? "Official-Social-Page"
                : channel.trim();

        System.out.println("--------------------------------------------------");
        System.out.println("[EXTERNAL SOCIAL MEDIA API — Channel: " + targetChannel + "]");
        System.out.println("  Auth Key : " + maskApiKey());
        System.out.println("  Post     : " + text.trim());
        System.out.println("  Status   : PUBLISHED SUCCESSFULLY");
        System.out.println("--------------------------------------------------");
        return true;
    }

    private String maskApiKey() {
        if (apiKey.length() <= 4) {
            return "****";
        }
        return "****" + apiKey.substring(apiKey.length() - 4);
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalArgumentException("Social Media API key cannot be null or empty.");
        }
        this.apiKey = apiKey.trim();
    }
}
