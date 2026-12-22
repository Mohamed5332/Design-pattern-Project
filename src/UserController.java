/**
 * Task Owner: Mohamed Ghoneem
 * Module: User Side MVC (Page 1 of UML Class Diagram)
 * Design Pattern: MVC — Controller (also the Client of the Command Pattern)
 *
 * Receives user actions, turns the changing ones into Command objects, runs them
 * through the CommandInvoker and tells the UserView what to show. The model
 * (User, Beneficiary, ...) is reached only through the NonProfitFacade.
 */
public class UserController {
    private final NonProfitFacade facade;
    private final UserView view;
    private final CommandInvoker invoker;

    public UserController(NonProfitFacade facade, UserView view, CommandInvoker invoker) {
        if (facade == null || view == null || invoker == null) {
            throw new IllegalArgumentException("Facade, view and invoker are required.");
        }
        this.facade = facade;
        this.view = view;
        this.invoker = invoker;
    }

    public void registerBeneficiary(int id, String name, String email, String phone, String address) {
        try {
            Beneficiary b = facade.registerBeneficiary(id, name, email, phone, address);
            view.showSuccess("Registered beneficiary " + b.getName() + " (#" + b.getUserId() + ")");
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
    }

    public void registerUser(User user) {
        try {
            facade.registerUser(user);
            view.showSuccess("Registered " + user.getRole() + " " + user.getName() + " (#" + user.getUserId() + ")");
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
    }

    public void addNeed(int beneficiaryId, String need) {
        run(new AddNeedCommand(facade, beneficiaryId, need));
    }

    public void distributeResource(int beneficiaryId, String resourceType, int quantity) {
        run(new DistributeResourceCommand(facade, beneficiaryId, resourceType, quantity));
    }

    public void sendNotification(int userId, String message, String channel) {
        run(new SendNotificationCommand(facade, userId, message, channel));
    }

    public void broadcast(String message, String channel) {
        try {
            facade.broadcast(message, channel);
            view.showSuccess("Broadcast sent via " + channel);
        } catch (IllegalArgumentException | IllegalStateException e) {
            view.showError(e.getMessage());
        }
    }

    public void registerForEvent(int userId, String eventName) {
        try {
            EventRegistration registration = facade.registerForEvent(userId, eventName);
            view.showSuccess("Registered user #" + userId + " for \"" + eventName + "\" — ticket "
                    + registration.issueTicket());
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
    }

    public void evaluateImpact(int beneficiaryId, String program, int score, String notes) {
        try {
            view.showSuccess(facade.evaluateImpact(beneficiaryId, program, score, notes));
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
    }

    public void undo() {
        Command undone = invoker.undoLast();
        if (undone == null) {
            view.showError("Nothing to undo.");
        } else {
            view.showSuccess("Undone: " + undone.getDescription());
        }
    }

    public void redo() {
        Command redone = invoker.redoLast();
        if (redone == null) {
            view.showError("Nothing to redo.");
        } else {
            view.showSuccess("Redone: " + redone.getDescription());
        }
    }

    public void showProfile(int userId) {
        try {
            view.showUser(facade.findUser(userId));
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
    }

    public void showAllUsers() {
        view.showUsers(facade.getAllUsers());
    }

    public void showHistory() {
        view.showHistory(invoker.getHistory());
    }

    private void run(Command command) {
        try {
            invoker.executeCommand(command);
            view.showSuccess(command.getDescription());
        } catch (IllegalArgumentException | IllegalStateException e) {
            view.showError(e.getMessage());
        }
    }
}
