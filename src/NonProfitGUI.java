import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;

/**
 * Task Owner: Mohamed Ghoneem
 * Module: Graphical User Interface (Swing) for the whole system.
 *
 * Every button goes through the same layers as the console version:
 *   user screens  -> UserView  -> MainController  -> NonProfitFacade -> ActionInvoker -> Command
 *   admin screens -> AdminView -> AdminController -> AdminServiceProxy -> RealAdminService
 * The console panel at the bottom shows what the patterns print (Observer updates,
 * e-mails / SMS from the strategies, SQL saved by the DatabaseConnection Singleton).
 *
 * Run: java -cp "out;lib/*" NonProfitGUI   (Windows)   or   java -cp "out:lib/*" NonProfitGUI
 */
public final class NonProfitGUI {
    private final JFrame frame = new JFrame("Non-Profit Organization Management System — Team 13");

    // ---------- Shared system objects ----------
    private final NotificationService notifications =
            new NotificationService(new EmailStrategy("smtp.nonprofit-org.eg"));
    private final NonProfitFacade facade = new NonProfitFacade(notifications);
    private final MainController controller = new MainController(facade);

    private final Admin superAdmin = new Admin(1, "Omar Admin", "omar@example.com", "+201000000000", "SUPER_ADMIN");
    private final Admin viewerAdmin = new Admin(2, "Layla Viewer", "layla@example.com", "+201000000009", "READ_ONLY");

    private final List<User> users = new ArrayList<>();
    private final List<Event> events = new ArrayList<>();
    private final List<VolunteerTask> tasks = new ArrayList<>();

    private int nextUserId;
    private int nextEventId;
    private int nextTaskId = 1;
    private int nextCertificateId = 1;
    private int nextEvaluationId;

    private final List<Runnable> refreshers = new ArrayList<>();
    private final JTextArea console = new JTextArea();

    public NonProfitGUI() {
        redirectConsole();

        DatabaseConnection db = DatabaseConnection.getInstance();
        nextUserId = Math.max(400, db.getNextId("Users", "userId", 400));
        nextEventId = db.getNextId("events", "id", 1);
        nextEvaluationId = db.getNextId("impact_evaluations", "id", 1);
        seedData();

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Users", usersTab());
        tabs.addTab("Donations", donationsTab());
        tabs.addTab("Events", eventsTab());
        tabs.addTab("Volunteers", volunteersTab());
        tabs.addTab("Beneficiaries", beneficiariesTab());
        tabs.addTab("Notifications", notificationsTab());
        tabs.addTab("Admin & Reports", adminTab());

        console.setEditable(false);
        console.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JPanel consolePanel = new JPanel(new BorderLayout());
        JButton clear = new JButton("Clear");
        clear.addActionListener(e -> console.setText(""));
        consolePanel.add(row(new JLabel("System console (what the patterns print)"), clear), BorderLayout.NORTH);
        consolePanel.add(new JScrollPane(console), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tabs, consolePanel);
        split.setResizeWeight(0.68);

        JButton undo = new JButton("Undo last action");
        undo.addActionListener(e -> act(controller::handleUndo));
        JLabel dbStatus = new JLabel(db.isConnected()
                ? "Database: SQLite (nonprofit.db) — changes are saved"
                : "Database: SQL log mode — run with lib/* on the classpath to save");

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        top.add(dbStatus, BorderLayout.WEST);
        top.add(undo, BorderLayout.EAST);

        frame.getContentPane().add(top, BorderLayout.NORTH);
        frame.getContentPane().add(split, BorderLayout.CENTER);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1180, 820);
        frame.setLocationRelativeTo(null);
        refreshAll();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Keep the default look and feel.
            }
            new NonProfitGUI().frame.setVisible(true);
        });
    }

    // =====================================================================
    // Start-up data
    // =====================================================================

    private void seedData() {
        AdminView adminView = adminViewFor(superAdmin);
        List<User> seed = Arrays.asList(
                superAdmin, viewerAdmin,
                new Donor(101, "Ahmed Ali", "ahmed@example.com", "+201000000001", "Individual"),
                new Volunteer(201, "Sara Nabil", "sara@example.com", "+201000000002",
                        Arrays.asList("First Aid", "Logistics"), "Weekends"),
                new Volunteer(202, "Youssef Adel", "youssef@example.com", "+201000000003",
                        Arrays.asList("Teaching"), "Evenings"),
                new Beneficiary(301, "Mona Hassan", "mona@example.com", "+201000000004", "14 El-Tahrir St, Cairo"));
        for (User user : seed) {
            adminView.manageUser(user);
            users.add(user);
        }
        ((Beneficiary) seed.get(5)).updateNeeds("Winter Blankets");
        ((Beneficiary) seed.get(5)).updateNeeds("Food Parcel");

        Event bazaar = new Event(nextEventId++, "Winter Charity Bazaar", "Fundraiser", "Cairo Community Hall", 50);
        events.add(bazaar);
        tasks.add(new VolunteerTask(nextTaskId++, "First Aid Desk", "First Aid", bazaar));
        System.out.println("GUI ready. Every action below goes through the MVC, Facade and Command layers.");
    }

    // =====================================================================
    // Users tab
    // =====================================================================

    private JComponent usersTab() {
        DefaultTableModel model = table("ID", "Name", "Role", "Email", "Phone");
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JComboBox<String> role = new JComboBox<>(new String[] {"Donor", "Volunteer", "Beneficiary"});
        JTextField name = field(12);
        JTextField email = field(14);
        JTextField phone = field(10);
        JTextField extra = field(16);
        JLabel extraLabel = new JLabel("Donor type:");
        role.addActionListener(e -> extraLabel.setText(new String[] {
                "Donor type:", "Skills (comma separated):", "Address:"}[role.getSelectedIndex()]));

        JButton add = new JButton("Register user");
        add.addActionListener(e -> act(() -> {
            int id = nextUserId++;
            User user;
            switch (role.getSelectedIndex()) {
                case 0:
                    user = new Donor(id, name.getText(), email.getText(), phone.getText(), extra.getText());
                    break;
                case 1:
                    user = new Volunteer(id, name.getText(), email.getText(), phone.getText(),
                            splitList(extra.getText()), "Flexible");
                    break;
                default:
                    user = new Beneficiary(id, name.getText(), email.getText(), phone.getText(), extra.getText());
            }
            adminViewFor(superAdmin).manageUser(user);
            users.add(user);
            name.setText("");
            email.setText("");
            phone.setText("");
            extra.setText("");
        }));

        JButton dashboard = new JButton("Open dashboard (UserView)");
        dashboard.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                error("Select a user first.");
                return;
            }
            User user = users.get(row);
            show(user.getName() + " — dashboard", capture(() -> new UserView(user, controller).displayDashboard()));
        });

        refreshers.add(() -> {
            model.setRowCount(0);
            for (User user : users) {
                model.addRow(new Object[] {user.getUserId(), user.getName(), user.getRole(), user.getEmail(), user.getPhone()});
            }
        });

        JPanel form = column(
                row(new JLabel("Role:"), role, new JLabel("Name:"), name, new JLabel("Email:"), email,
                        new JLabel("Phone:"), phone),
                row(extraLabel, extra, add, dashboard));
        return page("Users are registered through the admin pages (Proxy checks the admin, Singleton saves them).",
                form, new JScrollPane(table));
    }

    // =====================================================================
    // Donations tab
    // =====================================================================

    private JComponent donationsTab() {
        JComboBox<User> donor = userCombo(Donor.class);
        JComboBox<String> type = new JComboBox<>(new String[] {"Online", "Check", "In-kind"});
        JTextField amount = field(7);
        JTextField detail1 = field(12);
        JTextField detail2 = field(14);
        JLabel label1 = new JLabel("Gateway:");
        JLabel label2 = new JLabel("(not used)");
        detail1.setText("PayPal");
        type.addActionListener(e -> {
            int i = type.getSelectedIndex();
            label1.setText(new String[] {"Gateway:", "Check number:", "Item description:"}[i]);
            label2.setText(i == 1 ? "Bank:" : "(not used)");
            detail1.setText(i == 0 ? "PayPal" : "");
            detail2.setEnabled(i == 1);
        });
        detail2.setEnabled(false);

        DefaultTableModel model = table("Donation");
        JTable table = new JTable(model);
        JTextArea receipt = area();

        JButton donate = new JButton("Donate");
        donate.addActionListener(e -> act(() -> {
            Donor d = (Donor) selected(donor, "donor");
            double amt = parseDouble(amount.getText(), "Amount");
            DonationFactory factory;
            switch (type.getSelectedIndex()) {
                case 0:
                    factory = new OnlineDonationFactory(detail1.getText());
                    break;
                case 1:
                    factory = new CheckDonationFactory(detail1.getText(), detail2.getText());
                    break;
                default:
                    factory = new InKindDonationFactory(detail1.getText());
            }
            new UserView(d, controller).donate(factory, amt);
            amount.setText("");
        }));

        Runnable showReceipt = () -> {
            Donor d = (Donor) donor.getSelectedItem();
            int row = table.getSelectedRow();
            if (d == null || row < 0 || row >= d.getDonationHistory().size()) {
                receipt.setText("Select a donation to see its receipt (Decorator: basic receipt + tax document + thank you).");
                return;
            }
            Receipt r = d.getDonationHistory().get(row).getReceipt();
            receipt.setText(r == null ? "No receipt." : r.generateContent());
        };
        table.getSelectionModel().addListSelectionListener(e -> showReceipt.run());
        donor.addActionListener(e -> refreshAll());

        refreshers.add(() -> {
            model.setRowCount(0);
            Donor d = (Donor) donor.getSelectedItem();
            if (d != null) {
                for (Donation donation : d.getDonationHistory()) {
                    model.addRow(new Object[] {donation.getDetails()});
                }
            }
            showReceipt.run();
        });

        JPanel form = column(
                row(new JLabel("Donor:"), donor, new JLabel("Type:"), type, new JLabel("Amount ($):"), amount),
                row(label1, detail1, label2, detail2, donate));
        JSplitPane body = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(table), new JScrollPane(receipt));
        body.setResizeWeight(0.5);
        return page("Factory Method creates the donation, MakeDonationCommand runs it (undo = refund), "
                + "Observer notifies the donor.", form, body);
    }

    // =====================================================================
    // Events tab
    // =====================================================================

    private JComponent eventsTab() {
        JTextField title = field(14);
        JComboBox<String> type = new JComboBox<>();
        type.setEditable(true);
        JTextField location = field(14);
        JTextField capacity = field(4);

        DefaultTableModel eventModel = table("ID", "Title", "Type", "Location", "State", "Registered", "Attended");
        JTable eventTable = new JTable(eventModel);
        eventTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        DefaultTableModel regModel = table("Ticket", "User", "Attended");
        JTable regTable = new JTable(regModel);

        JComboBox<User> user = userCombo(User.class);
        JTextField ticket = field(10);

        JButton create = new JButton("Create event");
        create.addActionListener(e -> act(() -> {
            Object eventType = type.getSelectedItem();
            events.add(new Event(nextEventId++, title.getText(), eventType == null ? "" : eventType.toString(),
                    location.getText(), parseInt(capacity.getText(), "Capacity")));
            title.setText("");
            location.setText("");
            capacity.setText("");
        }));
        JButton register = new JButton("Register user");
        register.addActionListener(e -> act(() ->
                new UserView((User) selected(user, "user"), controller).registerFor(selectedEvent(eventTable))));
        JButton next = new JButton("Next state");
        next.addActionListener(e -> act(() -> selectedEvent(eventTable).nextState()));
        JButton checkIn = new JButton("Check in ticket");
        checkIn.addActionListener(e -> act(() -> {
            selectedEvent(eventTable).checkIn(ticket.getText().trim());
            ticket.setText("");
        }));
        JButton remind = new JButton("Send reminders");
        remind.addActionListener(e -> act(() -> selectedEvent(eventTable).sendReminders()));

        Runnable showRegistrations = () -> {
            regModel.setRowCount(0);
            int row = eventTable.getSelectedRow();
            if (row >= 0 && row < events.size()) {
                for (EventRegistration reg : events.get(row).getRegistrations()) {
                    regModel.addRow(new Object[] {reg.issueTicket(), reg.getUser().getName(), reg.isAttended() ? "Yes" : "No"});
                }
            }
        };
        eventTable.getSelectionModel().addListSelectionListener(e -> showRegistrations.run());

        refreshers.add(() -> {
            int selectedRow = eventTable.getSelectedRow();
            eventModel.setRowCount(0);
            for (Event ev : events) {
                eventModel.addRow(new Object[] {ev.getEventId(), ev.getTitle(), ev.getEventType(), ev.getLocation(),
                        ev.getState(), ev.getRegistrations().size() + " / " + ev.getCapacity(), ev.getAttendanceCount()});
            }
            if (selectedRow < 0 && !events.isEmpty()) selectedRow = 0;
            if (selectedRow >= 0 && selectedRow < events.size()) eventTable.setRowSelectionInterval(selectedRow, selectedRow);
            showRegistrations.run();

            Object typed = type.getSelectedItem();
            DefaultComboBoxModel<String> types = new DefaultComboBoxModel<>();
            for (LookupTable entry : LookupTable.readEntries("Event Type")) types.addElement(entry.getValue());
            type.setModel(types);
            if (typed != null) type.setSelectedItem(typed);
        });

        JPanel form = column(
                row(new JLabel("Title:"), title, new JLabel("Type (lookup):"), type, new JLabel("Location:"), location,
                        new JLabel("Capacity:"), capacity, create),
                row(new JLabel("Selected event ->"), new JLabel("User:"), user, register, next,
                        new JLabel("Ticket:"), ticket, checkIn, remind));
        JSplitPane body = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(eventTable), new JScrollPane(regTable));
        body.setResizeWeight(0.65);
        return page("State: Planned -> Ongoing -> Completed decides if registration / check-in is allowed. "
                + "RegisterEventCommand registers (undo = cancel). Registered users observe the event.", form, body);
    }

    // =====================================================================
    // Volunteers tab
    // =====================================================================

    private JComponent volunteersTab() {
        DefaultTableModel volModel = table("Volunteer", "Skills", "Availability", "Hours", "Tasks", "Certificates");
        JTable volTable = new JTable(volModel);
        volTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        DefaultTableModel taskModel = table("ID", "Task", "Required skill", "Event", "Status", "Volunteer", "Hours");
        JTable taskTable = new JTable(taskModel);
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTextField taskTitle = field(12);
        JTextField skill = field(10);
        JComboBox<Event> event = new JComboBox<>();
        event.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Event) setText(((Event) value).getTitle());
                return this;
            }
        });
        JComboBox<User> volunteer = userCombo(Volunteer.class);
        JTextField hours = field(4);

        JButton create = new JButton("Create task");
        create.addActionListener(e -> act(() -> {
            if (taskTitle.getText().trim().isEmpty()) throw new IllegalArgumentException("Task title is required.");
            Event ev = (Event) event.getSelectedItem();
            if (ev == null) throw new IllegalArgumentException("Create an event first.");
            tasks.add(new VolunteerTask(nextTaskId++, taskTitle.getText().trim(), skill.getText().trim(), ev));
            taskTitle.setText("");
            skill.setText("");
        }));
        JButton assign = new JButton("Assign to selected task");
        assign.addActionListener(e -> act(() ->
                new UserView((User) selected(volunteer, "volunteer"), controller).volunteerFor(selectedTask(taskTable))));
        JButton log = new JButton("Record hours");
        log.addActionListener(e -> act(() -> {
            selectedTask(taskTable).recordHours(parseDouble(hours.getText(), "Hours"));
            hours.setText("");
        }));
        JButton certificate = new JButton("Issue certificate");
        certificate.addActionListener(e -> act(() -> {
            Volunteer v = (Volunteer) selected(volunteer, "volunteer");
            VolunteerCertificate cert = new VolunteerCertificate(nextCertificateId++, v);
            v.addCertificate(cert);
            show("Certificate", cert.generateCertificate());
        }));

        refreshers.add(() -> {
            // Iterator pattern: the table is filled without knowing how VolunteerCollection stores volunteers.
            VolunteerCollection collection = new VolunteerCollection();
            for (User u : users) {
                if (u instanceof Volunteer) collection.addVolunteer((Volunteer) u);
            }
            volModel.setRowCount(0);
            Iterator it = collection.createIterator();
            while (it.hasNext()) {
                Volunteer v = it.next();
                volModel.addRow(new Object[] {v.getName(), String.join(", ", v.getSkills()), v.getAvailability(),
                        v.getTotalHours(), v.getAssignedTasks().size(), v.getCertificates().size()});
            }

            int selectedRow = taskTable.getSelectedRow();
            taskModel.setRowCount(0);
            for (VolunteerTask t : tasks) {
                taskModel.addRow(new Object[] {t.getTaskId(), t.getTitle(), t.getRequiredSkill(),
                        t.getEvent() == null ? "" : t.getEvent().getTitle(), t.getStatus(),
                        t.getAssignedVolunteer() == null ? "" : t.getAssignedVolunteer().getName(), t.getHoursLogged()});
            }
            if (selectedRow < 0 && !tasks.isEmpty()) selectedRow = 0;
            if (selectedRow >= 0 && selectedRow < tasks.size()) taskTable.setRowSelectionInterval(selectedRow, selectedRow);

            Object keep = event.getSelectedItem();
            event.setModel(new DefaultComboBoxModel<>(events.toArray(new Event[0])));
            if (keep != null) event.setSelectedItem(keep);
        });

        JPanel form = column(
                row(new JLabel("Task:"), taskTitle, new JLabel("Required skill:"), skill, new JLabel("Event:"), event, create),
                row(new JLabel("Volunteer:"), volunteer, assign, new JLabel("Hours:"), hours, log, certificate));
        JSplitPane body = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(volTable), new JScrollPane(taskTable));
        body.setResizeWeight(0.4);
        return page("Iterator fills the volunteer list. AssignVolunteerCommand assigns a task (undo = previous volunteer).",
                form, body);
    }

    // =====================================================================
    // Beneficiaries tab
    // =====================================================================

    private JComponent beneficiariesTab() {
        JComboBox<User> beneficiary = userCombo(Beneficiary.class);
        JTextField need = field(14);
        JTextField resource = field(14);
        JSpinner quantity = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
        JTextField program = field(14);
        JSpinner score = new JSpinner(new SpinnerNumberModel(8, 1, 10, 1));
        JTextField notes = field(18);
        JTextArea details = area();

        JButton addNeed = new JButton("Add need");
        addNeed.addActionListener(e -> act(() -> {
            ((Beneficiary) selected(beneficiary, "beneficiary")).updateNeeds(need.getText());
            need.setText("");
        }));
        JButton distribute = new JButton("Distribute (Facade)");
        distribute.addActionListener(e -> act(() -> {
            facade.distributeResource((Beneficiary) selected(beneficiary, "beneficiary"),
                    resource.getText().trim(), (Integer) quantity.getValue());
            resource.setText("");
        }));
        JButton evaluate = new JButton("Record evaluation");
        evaluate.addActionListener(e -> act(() -> {
            ImpactEvaluation evaluation = new ImpactEvaluation(nextEvaluationId++, program.getText(),
                    (Integer) score.getValue(), notes.getText(), (Beneficiary) selected(beneficiary, "beneficiary"));
            System.out.println(evaluation.calculateImpact());
            program.setText("");
            notes.setText("");
        }));
        beneficiary.addActionListener(e -> refreshAll());

        refreshers.add(() -> {
            Beneficiary b = (Beneficiary) beneficiary.getSelectedItem();
            if (b == null) {
                details.setText("");
                return;
            }
            StringBuilder sb = new StringBuilder();
            sb.append(b.getName()).append(" — ").append(b.getAddress()).append("\n\nActive needs: ").append(b.getNeeds());
            sb.append("\n\nDistributions:");
            for (ResourceDistribution d : b.getDistributions()) {
                sb.append("\n  #").append(d.getDistributionId()).append("  ").append(d.getQuantity())
                        .append("x ").append(d.getResourceType());
            }
            sb.append("\n\nImpact evaluations:");
            for (ImpactEvaluation ev : b.getEvaluations()) {
                sb.append("\n  ").append(ev.getProgramName()).append(": ").append(ev.getImpactScore()).append("/10");
            }
            sb.append(String.format("%n%nAverage impact: %.1f / 10", b.getAverageImpactScore()));
            details.setText(sb.toString());
        });

        JPanel form = column(
                row(new JLabel("Beneficiary:"), beneficiary, new JLabel("Need:"), need, addNeed),
                row(new JLabel("Resource:"), resource, new JLabel("Qty:"), quantity, distribute),
                row(new JLabel("Program:"), program, new JLabel("Score:"), score, new JLabel("Notes:"), notes, evaluate));
        return page("NonProfitFacade.distributeResource() records the delivery, marks the need fulfilled and notifies "
                + "the beneficiary in one call.", form, new JScrollPane(details));
    }

    // =====================================================================
    // Notifications tab
    // =====================================================================

    private JComponent notificationsTab() {
        JComboBox<String> channel = new JComboBox<>(new String[] {"E-mail", "SMS", "Social media (Adapter)"});
        JComboBox<User> recipient = userCombo(User.class);
        JTextField message = field(40);
        JButton send = new JButton("Send");
        JButton sendAll = new JButton("Send to everyone");

        send.addActionListener(e -> act(() -> {
            useChannel(channel.getSelectedIndex());
            facade.sendNotification((User) selected(recipient, "recipient"), requireText(message.getText(), "Message"));
        }));
        sendAll.addActionListener(e -> act(() -> {
            useChannel(channel.getSelectedIndex());
            String text = requireText(message.getText(), "Message");
            for (User user : users) facade.sendNotification(user, text);
        }));

        JPanel form = column(
                row(new JLabel("Channel (Strategy):"), channel, new JLabel("To:"), recipient),
                row(new JLabel("Message:"), message, send, sendAll));
        JTextArea help = area();
        help.setText("The same facade.sendNotification(user, msg) call is used for every channel.\n"
                + "Strategy: NotificationService switches between EmailStrategy and SmsStrategy at runtime.\n"
                + "Adapter: SocialMediaAdapter makes ExternalSocialMediaAPI.publishPost(...) look like a CommunicationStrategy.\n\n"
                + "The sent messages appear in the system console below.");
        return page("Strategy + Adapter: pick a channel, the call stays the same.", form, new JScrollPane(help));
    }

    private void useChannel(int index) {
        switch (index) {
            case 0:
                notifications.setStrategy(new EmailStrategy("smtp.nonprofit-org.eg"));
                break;
            case 1:
                notifications.setStrategy(new SmsStrategy("Masr-SMS-Gateway"));
                break;
            default:
                notifications.setStrategy(new SocialMediaAdapter(new ExternalSocialMediaAPI("DEMO-API-KEY"), "Facebook & X"));
        }
    }

    // =====================================================================
    // Admin & reports tab
    // =====================================================================

    private JComponent adminTab() {
        JComboBox<User> actingAs = userCombo(User.class);
        DefaultTableModel model = table("ID", "Category", "Value");
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        List<LookupTable> shown = new ArrayList<>();

        JTextField category = field(12);
        category.setText("Event Type");
        JTextField value = field(14);

        JButton load = new JButton("Load lookup entries");
        load.addActionListener(e -> act(() -> {
            List<LookupTable> entries = adminViewController(actingAs).readLookupEntries(null);
            shown.clear();
            shown.addAll(entries);
            fillLookups(model, shown);
        }));
        JButton create = new JButton("Create");
        create.addActionListener(e -> act(() -> {
            adminViewController(actingAs).manageLookup("CREATE",
                    new LookupTable(LookupTable.nextLookupId(), category.getText(), value.getText()));
            reloadLookups(model, shown);
            value.setText("");
        }));
        JButton update = new JButton("Update selected");
        update.addActionListener(e -> act(() -> {
            LookupTable entry = selectedLookup(table, shown);
            entry.setValue(value.getText());
            adminViewController(actingAs).manageLookup("UPDATE", entry);
            reloadLookups(model, shown);
            value.setText("");
        }));
        JButton delete = new JButton("Delete selected");
        delete.addActionListener(e -> act(() -> {
            adminViewController(actingAs).manageLookup("DELETE", selectedLookup(table, shown));
            reloadLookups(model, shown);
        }));
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0 && row < shown.size()) {
                category.setText(shown.get(row).getCategory());
                value.setText(shown.get(row).getValue());
            }
        });

        JButton adminReport = new JButton("Admin system report");
        adminReport.addActionListener(e -> act(() -> {
            AdminController admin = adminViewController(actingAs);
            show("Admin system report", capture(() -> admin.generateSystemReport("Admin Report")));
        }));
        JButton donationReport = new JButton("Donation report");
        donationReport.addActionListener(e -> act(() -> {
            List<Donation> all = new ArrayList<>();
            for (User u : users) {
                if (u instanceof Donor) all.addAll(((Donor) u).getDonationHistory());
            }
            show("Donation report", new DonationReportGenerator(all).generateReport());
        }));
        JButton impactReport = new JButton("Impact report");
        impactReport.addActionListener(e -> act(() -> {
            List<ImpactEvaluation> all = new ArrayList<>();
            for (User u : users) {
                if (u instanceof Beneficiary) all.addAll(((Beneficiary) u).getEvaluations());
            }
            show("Impact report", new ImpactReportGenerator(all).generateReport());
        }));
        JButton dbSummary = new JButton("Database summary");
        dbSummary.addActionListener(e -> show("Database", DatabaseConnection.getInstance().getDatabaseSummary()));

        actingAs.setSelectedItem(superAdmin);
        JPanel form = column(
                row(new JLabel("Acting as (Proxy checks the role):"), actingAs, load),
                row(new JLabel("Category:"), category, new JLabel("Value:"), value, create, update, delete),
                row(adminReport, donationReport, impactReport, dbSummary));
        return page("AdminServiceProxy lets only admins through; a READ_ONLY admin can read but not change. "
                + "Reports use the Template Method.", form, new JScrollPane(table));
    }

    /** Admin requests for whoever is selected; the proxy decides whether they are allowed. */
    private AdminController adminViewController(JComboBox<User> actingAs) {
        return new AdminController(new AdminServiceProxy(new RealAdminService(), (User) selected(actingAs, "user")));
    }

    private AdminView adminViewFor(Admin admin) {
        return new AdminView(admin, new AdminController(new AdminServiceProxy(new RealAdminService(), admin)));
    }

    private void reloadLookups(DefaultTableModel model, List<LookupTable> shown) {
        shown.clear();
        shown.addAll(LookupTable.readEntries(null));
        fillLookups(model, shown);
    }

    private static void fillLookups(DefaultTableModel model, List<LookupTable> entries) {
        model.setRowCount(0);
        for (LookupTable entry : entries) {
            model.addRow(new Object[] {entry.getLookupId(), entry.getCategory(), entry.getValue()});
        }
    }

    private static LookupTable selectedLookup(JTable table, List<LookupTable> shown) {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.size()) throw new IllegalArgumentException("Load the entries and select one first.");
        return shown.get(row);
    }

    // =====================================================================
    // Helpers
    // =====================================================================

    /** Runs a user action, shows refused requests as a message, then refreshes every screen. */
    private void act(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            System.out.println("[GUI] Refused: " + ex.getMessage());
            error(ex.getMessage());
        }
        refreshAll();
    }

    private void refreshAll() {
        for (Runnable refresher : refreshers) refresher.run();
    }

    private Event selectedEvent(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0 || row >= events.size()) throw new IllegalArgumentException("Select an event first.");
        return events.get(row);
    }

    private VolunteerTask selectedTask(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0 || row >= tasks.size()) throw new IllegalArgumentException("Select a task first.");
        return tasks.get(row);
    }

    private static Object selected(JComboBox<?> combo, String what) {
        Object value = combo.getSelectedItem();
        if (value == null) throw new IllegalArgumentException("Choose a " + what + " first.");
        return value;
    }

    /** A combo box of the users of one type; it refills itself whenever the screens refresh. */
    private JComboBox<User> userCombo(Class<? extends User> type) {
        JComboBox<User> combo = new JComboBox<>();
        combo.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof User) setText(((User) value).getName() + " (" + ((User) value).getRole() + ")");
                return this;
            }
        });
        refreshers.add(0, () -> {
            Object keep = combo.getSelectedItem();
            List<User> matching = new ArrayList<>();
            for (User user : users) {
                if (type.isInstance(user)) matching.add(user);
            }
            ActionListenerPause pause = new ActionListenerPause(combo);
            combo.setModel(new DefaultComboBoxModel<>(matching.toArray(new User[0])));
            if (keep != null && matching.contains(keep)) combo.setSelectedItem(keep);
            pause.resume();
        });
        return combo;
    }

    /** Stops a combo box from firing while it is refilled, so refreshing does not trigger another refresh. */
    private static final class ActionListenerPause {
        private final JComboBox<?> combo;
        private final java.awt.event.ActionListener[] listeners;

        ActionListenerPause(JComboBox<?> combo) {
            this.combo = combo;
            this.listeners = combo.getActionListeners();
            for (java.awt.event.ActionListener l : listeners) combo.removeActionListener(l);
        }

        void resume() {
            for (java.awt.event.ActionListener l : listeners) combo.addActionListener(l);
        }
    }

    private static DefaultTableModel table(String... columns) {
        return new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private static JTextField field(int columns) {
        return new JTextField(columns);
    }

    private static JTextArea area() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        return area;
    }

    private static JPanel row(Component... components) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        for (Component c : components) panel.add(c);
        return panel;
    }

    private static JPanel column(JComponent... rows) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        for (JComponent r : rows) {
            r.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(r);
        }
        return panel;
    }

    private static JComponent page(String hint, JComponent form, JComponent body) {
        JLabel label = new JLabel(hint);
        label.setFont(label.getFont().deriveFont(Font.ITALIC));
        label.setBorder(BorderFactory.createEmptyBorder(4, 8, 0, 8));
        JPanel top = new JPanel(new BorderLayout());
        top.add(label, BorderLayout.NORTH);
        top.add(form, BorderLayout.CENTER);
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(top, BorderLayout.NORTH);
        body.setPreferredSize(new Dimension(400, 200));
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(frame, message, "Request refused", JOptionPane.WARNING_MESSAGE);
    }

    private void show(String title, String text) {
        JTextArea area = area();
        area.setText(text);
        area.setCaretPosition(0);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(620, 360));
        JOptionPane.showMessageDialog(frame, scroll, title, JOptionPane.PLAIN_MESSAGE);
    }

    /** Runs an action and returns what it printed (the views print to the console). */
    private String capture(Runnable action) {
        int start = console.getDocument().getLength();
        action.run();
        System.out.flush();
        return console.getText().substring(Math.min(start, console.getText().length())).trim();
    }

    private static double parseDouble(String text, String what) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(what + " must be a number.");
        }
    }

    private static int parseInt(String text, String what) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(what + " must be a whole number.");
        }
    }

    private static String requireText(String text, String what) {
        if (text == null || text.trim().isEmpty()) throw new IllegalArgumentException(what + " cannot be empty.");
        return text.trim();
    }

    private static List<String> splitList(String text) {
        List<String> items = new ArrayList<>();
        for (String part : text.split(",")) {
            if (!part.trim().isEmpty()) items.add(part.trim());
        }
        return items;
    }

    /** Copies everything printed to System.out / System.err into the console panel as well. */
    private void redirectConsole() {
        PrintStream original = System.out;
        OutputStream toPanel = new OutputStream() {
            private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();

            @Override
            public synchronized void write(int b) {
                buffer.write(b);
                if (b == '\n') flush();
            }

            @Override
            public synchronized void flush() {
                if (buffer.size() == 0) return;
                String text = new String(buffer.toByteArray(), StandardCharsets.UTF_8);
                buffer.reset();
                original.print(text);
                if (SwingUtilities.isEventDispatchThread()) {
                    console.append(text);
                    console.setCaretPosition(console.getDocument().getLength());
                } else {
                    SwingUtilities.invokeLater(() -> console.append(text));
                }
            }
        };
        PrintStream stream = new PrintStream(toPanel, true, StandardCharsets.UTF_8);
        System.setOut(stream);
        System.setErr(stream);
    }
}
