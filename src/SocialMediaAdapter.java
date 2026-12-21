/**
 * Task Owner: Mohamed Magdy
 * Module: Communication Module (Page 3 of UML Class Diagram)
 * Design Pattern: Adapter Pattern — Object Adapter
 *
 * Adapts ExternalSocialMediaAPI (Adaptee) to the CommunicationStrategy interface
 * (Target) so NotificationService can publish outreach & engagement posts using
 * the exact same send(user, msg) call as Email and SMS.
 */
public class SocialMediaAdapter implements CommunicationStrategy {
    // Directed Association (1 --> 1 adapts) shown in Page 3 of UML Class Diagram
    private ExternalSocialMediaAPI api;
    private String channel;

    public SocialMediaAdapter(ExternalSocialMediaAPI api) {
        this(api, "Facebook & X");
    }

    public SocialMediaAdapter(ExternalSocialMediaAPI api, String channel) {
        if (api == null) {
            throw new IllegalArgumentException("ExternalSocialMediaAPI instance cannot be null.");
        }
        this.api = api;
        this.channel = (channel == null || channel.trim().isEmpty()) ? "Facebook & X" : channel.trim();
    }

    @Override
    public void send(User user, String msg) {
        if (msg == null || msg.trim().isEmpty()) {
            throw new IllegalArgumentException("Outreach message cannot be null or empty.");
        }

        // Translate (adapt) send(user, msg) -> api.publishPost(formattedPost, channel)
        String formattedPost;
        if (user != null) {
            formattedPost = "[Community Outreach | @" + user.getName().replaceAll("\\s+", "")
                    + " (" + user.getRole() + ")] " + msg.trim();
        } else {
            formattedPost = "[Public Campaign] " + msg.trim();
        }

        boolean success = api.publishPost(formattedPost, channel);
        if (!success) {
            System.out.println("[ADAPTER WARNING] Social media outreach post failed to publish.");
        }
    }

    public ExternalSocialMediaAPI getApi() {
        return api;
    }

    public void setApi(ExternalSocialMediaAPI api) {
        if (api == null) {
            throw new IllegalArgumentException("ExternalSocialMediaAPI instance cannot be null.");
        }
        this.api = api;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }
}
