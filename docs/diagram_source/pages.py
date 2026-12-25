from uml import Page, document

TOTAL = 5


def vline(p, src, dst, x, kind, **kw):
    """Vertical connector from src bottom (or top) to dst at a fixed x."""
    bs, bd = p.boxes[src], p.boxes[dst]
    if bs['y'] < bd['y']:
        pts = [(x, bs['y'] + bs['h']), (x, bd['y'])]
    else:
        pts = [(x, bs['y']), (x, bd['y'] + bd['h'])]
    p.edge(kind, pts, **kw)


def hline(p, src, dst, y, kind, **kw):
    bs, bd = p.boxes[src], p.boxes[dst]
    if bs['x'] < bd['x']:
        pts = [(bs['x'] + bs['w'], y), (bd['x'], y)]
    else:
        pts = [(bs['x'], y), (bd['x'] + bd['w'], y)]
    p.edge(kind, pts, **kw)


def tree(p, children, parent, bus_y, kind, up=True):
    """Children below parent; each child goes up to a shared bus then to the parent's centre."""
    px, _ = p.P(parent, 'b' if up else 't')
    pb = p.boxes[parent]
    py = pb['y'] + pb['h'] if up else pb['y']
    for c in children:
        cb = p.boxes[c]
        cx = cb['x'] + cb['w'] / 2
        cy = cb['y'] if up else cb['y'] + cb['h']
        p.edge(kind, [(cx, cy), (cx, bus_y), (px, bus_y), (px, py)])


# =====================================================================================
# Page 1 — System architecture, users & access control
# =====================================================================================
p1 = Page(1, TOTAL, 'System Architecture, Users & Access Control',
          'MVC, Admin Pages, Proxy Pattern, Facade Pattern, Singleton Pattern, CRUD Lookup Tables & User Hierarchy')
p1.group(30, 88, 470, 262, 'Presentation & Control (MVC + Admin Pages)', 'gray')
p1.group(515, 88, 578, 262, 'Admin Access Control (Proxy Pattern)', 'green')
p1.group(30, 372, 725, 200, 'Facade, Persistence & Lookup', 'blue')
p1.group(770, 372, 323, 200, 'Base User (Abstract)', 'yellow')
p1.group(30, 612, 1063, 132, 'Concrete User Roles (Inheritance)', 'yellow')

p1.cls('UserView', 45, 103, 205, fields=['- currentUser : User', '- controller : MainController'],
       methods=['+ displayDashboard() : void', '+ showMessage(msg : String) : void', '+ donate(factory, amt) : void',
                '+ registerFor(ev : Event) : void', '+ volunteerFor(task : VolunteerTask) : void', '+ undo() : void'])
p1.cls('AdminView', 285, 103, 205, fields=['- currentAdmin : Admin', '- controller : AdminController'],
       methods=['+ displayAdminPages() : void', '+ displayLookupManager() : void', '+ manageLookup(action, entry) : void',
                '+ manageUser(user : User) : void', '+ displaySystemReport(type) : void'])
p1.cls('MainController', 45, 250, 215, fields=['- facade : NonProfitFacade'],
       methods=['+ handleDonation(donor, factory, amt) : void', '+ handleEventRegistration(user, ev) : void',
                '+ handleVolunteerAssign(vol, task) : void', '+ handleUndo() : void'])
p1.cls('AdminController', 285, 250, 205, fields=['- adminService : AdminService'],
       methods=['+ manageLookup(action, entry) : void', '+ readLookupEntries(cat) : List<LookupTable>',
                '+ manageUser(user : User) : void', '+ generateSystemReport(type) : void'])

p1.cls('AdminService', 690, 100, 215, stereo='<<interface>>', kind='interface',
       methods=['+ manageLookupEntry(act, entry) : void', '+ readLookupEntries(cat) : List<LookupTable>',
                '+ manageUserAccount(user : User) : void', '+ viewAdminReports() : String'])
p1.cls('RealAdminService', 528, 218, 222, fields=['- lookupEntries : List<LookupTable>', '_- accounts : Map<Integer, User>'],
       methods=['+ manageLookupEntry(act, entry) : void', '+ readLookupEntries(cat) : List<LookupTable>',
                '+ manageUserAccount(user : User) : void', '+ viewAdminReports() : String'])
p1.cls('AdminServiceProxy', 862, 206, 220, stereo='<<Proxy>>',
       fields=['- realService : RealAdminService', '- currentUser : User'],
       methods=['- checkAdminAccess() : boolean', '- requireAdmin(action : String) : void',
                '+ manageLookupEntry(act, entry) : void', '+ readLookupEntries(cat) : List<LookupTable>',
                '+ manageUserAccount(user : User) : void', '+ viewAdminReports() : String'])

p1.cls('NonProfitFacade', 42, 390, 212, stereo='<<Facade>>',
       fields=['- invoker : ActionInvoker', '- notificationService : NotificationService', '- nextDistributionId : int'],
       methods=['+ processDonation(donor, factory, amt) : void', '+ assignVolunteerToTask(vol, task) : void',
                '+ registerForEvent(user, ev) : void', '+ distributeResource(ben, res, qty) : void',
                '+ sendNotification(user, msg) : void', '+ undoLastAction() : void'])
p1.cls('DatabaseConnection', 292, 386, 222, stereo='<<Singleton>>',
       fields=['_- instance : DatabaseConnection', '- connectionUrl : String', '- connection : Connection'],
       methods=['- DatabaseConnection()', '_+ getInstance() : DatabaseConnection', '+ executeQuery(sql : String) : void',
                '+ executePreparedUpdate(sql, params...) : int', '+ getNextId(table, idColumn, startId) : int',
                '+ loadLookupEntries(cat) : List<LookupTable>', '+ isConnected() : boolean'])
p1.cls('LookupTable', 548, 386, 196, stereo='<<CRUD Lookup>>',
       fields=['- lookupId : int', '- category : String', '- value : String', '- isActive : boolean'],
       methods=['+ createEntry() : void', '_+ readEntries(cat) : List<LookupTable>', '+ updateEntry() : void',
                '+ deleteEntry() : void', '_+ loadFromDatabase(cat) : List<...>', '_+ nextLookupId() : int'])

p1.cls('User', 815, 390, 235, stereo='<<abstract>>', kind='abstract',
       fields=['# userId : int', '# name : String', '# email : String', '# phone : String', '# role : String',
               '# registrations : List<EventRegistration>'],
       methods=['+ update(message : String) : void', '+ getContactInfo() : String',
                '+ addRegistration(reg : EventRegistration) : void'])

p1.cls('Donor', 50, 630, 205, fields=['- donorType : String', '- totalDonated : double', '- donations : List<Donation>'],
       methods=['+ getDonationHistory() : List<Donation>', '+ addDonation(d : Donation) : void'])
p1.cls('Volunteer', 300, 627, 232, fields=['- skills : List<String>', '- availability : String', '- totalHours : double',
                                            '- assignedTasks : List<VolunteerTask>',
                                            '- certificates : List<VolunteerCertificate>'],
       methods=['+ logHours(hours : double) : void', '+ addCertificate(c : VolunteerCertificate) : void'])
p1.cls('Beneficiary', 578, 627, 242, fields=['- needs : List<String>', '- address : String',
                                              '- distributions : List<ResourceDistribution>',
                                              '- evaluations : List<ImpactEvaluation>'],
       methods=['+ updateNeeds(need : String) : void', '+ fulfillNeed(need : String) : boolean',
                '+ addDistribution(d : ResourceDistribution) : void', '+ getAverageImpactScore() : double'])
p1.cls('Admin', 866, 640, 200, fields=['- adminLevel : String'], methods=['+ hasPermission(act : String) : boolean'])

vline(p1, 'UserView', 'MainController', 147, 'assoc', label='sends requests', m1='1', m2='1')
vline(p1, 'AdminView', 'AdminController', 387, 'assoc', label='sends requests', m1='1', m2='1')
vline(p1, 'MainController', 'NonProfitFacade', 238, 'assoc', label='calls', lpos=(258, 360), m1='1', m2='1')
p1.edge('assoc', [(490, 268), (508, 268), (508, 143), (690, 143)], label='uses', lpos=(600, 138), m1='1', m2='1')
p1.edge('realize', [(639, 218), (639, 200), (797, 200), (797, p1.bottom('AdminService'))])
p1.edge('realize', [(972, 206), (972, 200), (797, 200), (797, p1.bottom('AdminService'))])
hline(p1, 'AdminServiceProxy', 'RealAdminService', 268, 'assoc', label='delegates to', m1='1', m2='1')
vline(p1, 'AdminServiceProxy', 'User', 1000, 'depend', label='checks role', lpos=(1040, 368))
vline(p1, 'RealAdminService', 'LookupTable', 700, 'assoc', label='manages', lpos=(726, 340), m1='1', m2='0..*')
p1.edge('depend', [(560, p1.bottom('RealAdminService')), (560, 364), (420, 364), (420, 386)], label='persists via',
        lpos=(488, 360))
hline(p1, 'NonProfitFacade', 'DatabaseConnection', 470, 'depend', label='uses')
hline(p1, 'LookupTable', 'DatabaseConnection', 470, 'depend', label='uses', lpos=(531, 465))
tree(p1, ['Donor', 'Volunteer', 'Beneficiary', 'Admin'], 'User', 592, 'inherit')

# =====================================================================================
# Page 2 — Donation management & command execution
# =====================================================================================
p2 = Page(2, TOTAL, 'Donation Management & Command Execution',
          'Command Pattern (with Undo), Factory Method Pattern, Decorator Pattern (Receipts & Tax Docs)')
p2.group(30, 88, 470, 368, 'Command Execution (Command Pattern + Undo)', 'gray')
p2.group(30, 476, 470, 268, 'Receipts & Tax Documents (Decorator Pattern)', 'green')
p2.group(512, 88, 581, 656, 'Donation Management (Factory Method Pattern)', 'blue')

p2.ref('NonProfitFacade', 45, 112, 120, 1)
p2.cls('ActionInvoker', 230, 98, 215, stereo='<<Invoker>>', fields=['- history : List<Command>'],
       methods=['+ executeCommand(cmd : Command) : void', '+ undoLastCommand() : void', '+ getHistory() : List<Command>'])
p2.cls('Command', 255, 214, 165, stereo='<<interface>>', kind='interface',
       methods=['+ execute() : void', '+ undo() : void'])
p2.cls('AssignVolunteerCommand', 38, 305, 150,
       fields=['- volunteer : Volunteer', '- task : VolunteerTask', '- previousVolunteer : Volunteer'],
       methods=['+ execute() : void', '+ undo() : void'])
p2.cls('RegisterEventCommand', 195, 305, 162,
       fields=['- user : User', '- event : Event', '- registration : EventRegistration'],
       methods=['+ execute() : void', '+ undo() : void'])
p2.cls('MakeDonationCommand', 364, 305, 128, fields=['- donation : Donation'],
       methods=['+ execute() : void', '+ undo() : void'])
p2.ref('VolunteerTask', 58, 412, 110, 4)
p2.ref('Event', 221, 412, 110, 3)

hline(p2, 'NonProfitFacade', 'ActionInvoker', 129, 'assoc', label='dispatches', m1='1', m2='1', m2s=-1)
p2.edge('aggregate', [(337, p2.bottom('ActionInvoker')), (337, 214)], label='stores history', m1='1', m2='0..*', m2s=-1)
tree(p2, ['AssignVolunteerCommand', 'RegisterEventCommand', 'MakeDonationCommand'], 'Command', 292, 'realize')
vline(p2, 'AssignVolunteerCommand', 'VolunteerTask', 113, 'assoc', label='acts on', m1='1', m2='1')
vline(p2, 'RegisterEventCommand', 'Event', 276, 'assoc', label='acts on', m1='1', m2='1')

p2.cls('Receipt', 320, 490, 160, stereo='<<interface>>', kind='interface', methods=['+ generateContent() : String'])
p2.cls('BasicReceipt', 45, 575, 140, fields=['- receiptId : int', '- issueDate : Date', '- amount : double'],
       methods=['+ generateContent() : String'])
p2.cls('ReceiptDecorator', 215, 575, 150, stereo='<<abstract>>', kind='abstract', fields=['# wrapped : Receipt'],
       methods=['+ generateContent() : String'])
p2.cls('TaxDocumentDecorator', 190, 664, 145, fields=['- taxId : String', '- deductibleAmount : double'],
       methods=['+ generateContent() : String'])
p2.cls('ThankYouDecorator', 345, 664, 145, fields=['- customMessage : String'], methods=['+ generateContent() : String'])
tree(p2, ['BasicReceipt', 'ReceiptDecorator'], 'Receipt', 560, 'realize')
tree(p2, ['TaxDocumentDecorator', 'ThankYouDecorator'], 'ReceiptDecorator', 654, 'inherit')
p2.edge('aggregate', [(365, 615), (458, 615), (458, p2.bottom('Receipt'))], label='wraps', lpos=(420, 610),
        m1='1', m2='1', m2s=-1)

p2.ref('Donor', 560, 96, 120, 1)
p2.ref('Subject', 790, 100, 110, 3)
p2.cls('Donation', 530, 168, 200, stereo='<<abstract>>', kind='abstract',
       fields=['# donationId : int', '# amount : double', '# date : Date', '# donationType : String', '# donor : Donor',
               '# receipt : Receipt', '# observers : List<Observer>'],
       methods=['/+ processDonation() : void', '+ getDetails() : String', '+ getReceipt() : Receipt',
                '+ attach(o : Observer) : void', '+ detach(o : Observer) : void', '+ notifyObservers(msg : String) : void',
                '# generateStandardReceipt() : void'])
p2.cls('DonationFactory', 850, 200, 215, stereo='<<Factory Method>>', kind='abstract', fields=['_- nextId : int'],
       methods=['/+ createDonation(amt, donor) : Donation', '_# generateDonationId() : int',
                '_# validateCreationArgs(amt, donor) : void'])
rows = [('OnlineDonation', ['- transactionId : String', '- paymentGateway : String'],
         'OnlineDonationFactory', ['- paymentGateway : String']),
        ('CheckDonation', ['- checkNumber : String', '- bankName : String'],
         'CheckDonationFactory', ['- checkNumber : String', '- bankName : String']),
        ('InKindDonation', ['- itemDescription : String', '- estimatedValue : double'],
         'InKindDonationFactory', ['- itemDescription : String'])]
for i, (prod, pf, fac, ff) in enumerate(rows):
    y = 410 + i * 105
    p2.cls(prod, 545, y, 170, fields=pf, methods=['+ processDonation() : void'])
    p2.cls(fac, 860, y, 200, fields=ff, methods=['+ createDonation(amt, donor) : Donation'])
    ym = y + 30
    hline(p2, fac, prod, ym, 'depend', label='creates')
    p2.edge('inherit', [(545, ym), (527, ym), (527, 385), (630, 385), (630, p2.bottom('Donation'))])
    p2.edge('inherit', [(1060, ym), (1078, ym), (1078, 310), (957, 310), (957, p2.bottom('DonationFactory'))])
vline(p2, 'Donor', 'Donation', 620, 'assoc', label='makes', lpos=(656, 154), m1='1', m2='0..*')
p2.edge('realize', [(700, 168), (700, 113), (790, 113)], label='implements', lpos=(745, 107))
hline(p2, 'DonationFactory', 'Donation', 240, 'depend', label='creates')
p2.edge('compose', [(560, p2.bottom('Donation')), (560, 370), (505, 370), (505, 517), (480, 517)],
        label='generates', lpos=(482, 440), m1='1', m2='0..1', m2s=-1)
p2.edge('assoc', [(492, 330), (512, 330), (512, 200), (530, 200)], label='acts on', lpos=(496, 192), m2='1')

# =====================================================================================
# Page 3 — Events, observers & communication
# =====================================================================================
p3 = Page(3, TOTAL, 'Event Management & Communication Module',
          'Event Module, State Pattern, Observer Pattern, Communication Module, Strategy Pattern & Adapter Pattern')
p3.group(30, 88, 368, 580, 'Event Management (State Pattern)', 'blue')
p3.group(412, 88, 290, 470, 'Registration & Notifications (Observer Pattern)', 'yellow')
p3.group(716, 88, 377, 580, 'Communication Module (Strategy + Adapter Patterns)', 'green')

p3.cls('Event', 75, 100, 235,
       fields=['- eventId : int', '- title : String', '- eventType : String', '- date : Date', '- location : String',
               '- capacity : int', '- state : EventState', '- registrations : List<EventRegistration>',
               '- tasks : List<VolunteerTask>', '- observers : List<Observer>'],
       methods=['+ setState(state : EventState) : void', '+ nextState() : void', '+ addRegistration(reg) : void',
                '+ removeRegistration(reg) : void', '+ checkIn(ticketCode : String) : void',
                '+ addTask(task : VolunteerTask) : void', '+ getAvailablePlaces() : int',
                '+ updateEvent(info : String) : void', '+ sendReminders() : void', '+ attach(o : Observer) : void',
                '+ detach(o : Observer) : void', '+ notifyObservers(msg : String) : void'])
p3.cls('EventState', 100, 415, 185, stereo='<<interface>>', kind='interface',
       methods=['+ handleRegistration(ev : Event)', '+ handleAttendance(ev : Event)', '+ nextState(ev : Event)'])
for i, st in enumerate(['PlannedState', 'OngoingState', 'CompletedState']):
    p3.cls(st, 40 + i * 120, 550, 115, methods=['+ handleRegistration(ev)', '+ handleAttendance(ev)', '+ nextState(ev)'])
vline(p3, 'Event', 'EventState', 192, 'assoc', label='current state', m1='1', m2='1')
tree(p3, ['PlannedState', 'OngoingState', 'CompletedState'], 'EventState', 530, 'realize')

p3.cls('Subject', 425, 112, 165, stereo='<<interface>>', kind='interface',
       methods=['+ attach(o : Observer) : void', '+ detach(o : Observer) : void', '+ notifyObservers(msg : String)'])
p3.ref('Donation', 615, 125, 80, 2)
p3.cls('EventRegistration', 420, 250, 150,
       fields=['- registrationId : int', '- ticketCode : String', '- attended : boolean', '- event : Event', '- user : User'],
       methods=['+ issueTicket() : String', '+ markAttendance() : void'])
p3.cls('Observer', 585, 262, 110, stereo='<<interface>>', kind='interface', methods=['+ update(msg : String)'])
p3.ref('User', 500, 440, 110, 1)
p3.edge('realize', [(310, 140), (425, 140)], label='implements', lpos=(368, 135))
p3.edge('realize', [(615, 142), (590, 142)])
p3.edge('aggregate', [(507, p3.bottom('Subject')), (507, 228), (640, 228), (640, 262)], label='notifies',
        lpos=(575, 223), m1='1', m2='0..*')
p3.edge('realize', [(580, 440), (580, 400), (640, 400), (640, p3.bottom('Observer'))], label='implements',
        lpos=(640, 420))
p3.edge('compose', [(310, 300), (420, 300)], label='has', m1='1', m2='0..*')
p3.edge('assoc', [(470, p3.bottom('EventRegistration')), (470, 457), (500, 457)], label='registers', lpos=(446, 420),
        m1='0..*', m2='1', m2s=-1)

p3.cls('NotificationService', 800, 105, 215, stereo='<<Context>>', fields=['- strategy : CommunicationStrategy'],
       methods=['+ setStrategy(s : CommunicationStrategy) : void', '+ getStrategy() : CommunicationStrategy',
                '+ sendNotification(user : User, msg : String) : void', '+ broadcastNotification(users, msg) : void'])
p3.cls('CommunicationStrategy', 820, 250, 175, stereo='<<interface>>', kind='interface',
       methods=['+ send(user : User, msg : String) : void'])
p3.cls('EmailStrategy', 726, 380, 105, fields=['- smtpServer : String'], methods=['+ send(user, msg)'])
p3.cls('SmsStrategy', 837, 380, 105, fields=['- smsGateway : String'], methods=['+ send(user, msg)'])
p3.cls('SocialMediaAdapter', 948, 380, 140, stereo='<<Adapter>>',
       fields=['- api : ExternalSocialMediaAPI', '- channel : String'], methods=['+ send(user, msg)'])
p3.cls('ExternalSocialMediaAPI', 918, 540, 170, stereo='<<Adaptee>>', fields=['- apiKey : String'],
       methods=['+ publishPost(text, channel) : boolean'])
vline(p3, 'NotificationService', 'CommunicationStrategy', 907, 'assoc', label='uses', m1='1', m2='1')
tree(p3, ['EmailStrategy', 'SmsStrategy', 'SocialMediaAdapter'], 'CommunicationStrategy', 345, 'realize')
vline(p3, 'SocialMediaAdapter', 'ExternalSocialMediaAPI', 1003, 'assoc', label='adapts', m1='1', m2='1')

# =====================================================================================
# Page 4 — Volunteers, beneficiaries & reporting
# =====================================================================================
p4 = Page(4, TOTAL, 'Volunteer Management, Beneficiary Management & Reporting',
          'Volunteer Module, Iterator Pattern, Beneficiary Module & Template Method Pattern (Reporting)')
p4.group(30, 88, 515, 255, 'Volunteer Management', 'blue')
p4.group(30, 365, 515, 300, 'Volunteer Traversal (Iterator Pattern)', 'gray')
p4.group(560, 88, 533, 215, 'Beneficiary Management', 'yellow')
p4.group(560, 325, 533, 420, 'Program & Donation Reporting (Template Method Pattern)', 'green')

p4.cls('VolunteerCertificate', 40, 110, 160,
       fields=['- certificateId : int', '- issueDate : Date', '- totalHours : double', '- volunteer : Volunteer'],
       methods=['+ generateCertificate() : String'])
p4.ref('Volunteer', 255, 150, 82, 1)
p4.cls('VolunteerTask', 392, 105, 148,
       fields=['- taskId : int', '- title : String', '- requiredSkill : String', '- hoursLogged : double',
               '- status : String', '- assignedVolunteer : Volunteer', '- event : Event'],
       methods=['+ assignVolunteer(vol) : void', '+ recordHours(hours : double) : void'])
p4.ref('Event', 408, 285, 100, 3)
p4.edge('compose', [(255, 167), (200, 167)], label='earns', lpos=(229, 160), m1='1', m2='0..*', m1s=-1, m2s=-1)
p4.edge('assoc', [(392, 167), (337, 167)], label='assigned', lpos=(368, 160), m1='0..*', m2='0..1', m1s=-1, m2s=-1)
vline(p4, 'VolunteerTask', 'Event', 458, 'assoc', label='requires', m1='0..*', m2='1')

p4.cls('Aggregate', 60, 390, 160, stereo='<<interface>>', kind='interface', methods=['+ createIterator() : Iterator'])
p4.cls('Iterator', 320, 390, 150, stereo='<<interface>>', kind='interface',
       methods=['+ hasNext() : boolean', '+ next() : Volunteer'])
p4.cls('VolunteerCollection', 45, 530, 190, fields=['- volunteers : List<Volunteer>'],
       methods=['+ addVolunteer(vol : Volunteer) : void', '+ createIterator() : Iterator', '+ size() : int',
                '+ get(index : int) : Volunteer'])
p4.cls('VolunteerIterator', 320, 530, 200, fields=['- collection : VolunteerCollection', '- currentIndex : int'],
       methods=['+ hasNext() : boolean', '+ next() : Volunteer'])
vline(p4, 'VolunteerCollection', 'Aggregate', 140, 'realize')
vline(p4, 'VolunteerIterator', 'Iterator', 395, 'realize')
hline(p4, 'VolunteerCollection', 'VolunteerIterator', 555, 'depend', label='creates')
p4.edge('assoc', [(320, 590), (235, 590)], label='traverses', m1='1', m2='1', m1s=-1, m2s=-1)
p4.edge('aggregate', [(235, 538), (296, 538), (296, p4.bottom('Volunteer'))], label='contains', lpos=(262, 300),
        m1='1', m2='0..*', m1s=-1)

p4.cls('ResourceDistribution', 572, 110, 160,
       fields=['- distributionId : int', '- resourceType : String', '- quantity : int', '- date : Date',
               '- beneficiary : Beneficiary'],
       methods=['+ recordDistribution() : void'])
p4.ref('Beneficiary', 788, 150, 100, 1)
p4.cls('ImpactEvaluation', 928, 105, 158,
       fields=['- evaluationId : int', '- programName : String', '- impactScore : int', '- notes : String',
               '- date : Date', '- beneficiary : Beneficiary'],
       methods=['+ recordEvaluation() : void', '+ calculateImpact() : String'])
p4.edge('assoc', [(732, 167), (788, 167)], label='receives', lpos=(760, 160), m1='0..*', m2='1')
p4.edge('assoc', [(928, 167), (888, 167)], label='evaluated', lpos=(908, 160), m1='0..*', m2='1', m1s=-1, m2s=-1)

p4.cls('ReportGenerator', 720, 350, 215, stereo='<<Template Method>>', kind='abstract',
       methods=['+ generateReport() : String  {final}', '/# fetchData() : void', '/# formatContent() : String',
                '# exportReport(content : String) : void'])
p4.cls('DonationReportGenerator', 585, 510, 190,
       fields=['- source : List<Donation>', '- data : List<Donation>', '- total : double'],
       methods=['# fetchData() : void', '# formatContent() : String'])
p4.cls('ImpactReportGenerator', 875, 510, 205,
       fields=['- source : List<ImpactEvaluation>', '- data : List<ImpactEvaluation>', '- average : double'],
       methods=['# fetchData() : void', '# formatContent() : String'])
p4.ref('Donation', 630, 660, 100, 2)
tree(p4, ['DonationReportGenerator', 'ImpactReportGenerator'], 'ReportGenerator', 470, 'inherit')
vline(p4, 'DonationReportGenerator', 'Donation', 680, 'depend', label='reads')
p4.edge('depend', [(1060, 510), (1060, p4.bottom('ImpactEvaluation'))], label='reads', lpos=(1075, 300))

# =====================================================================================
# Page 5 — Application entry points & database persistence
# =====================================================================================
p5 = Page(5, TOTAL, 'Application Entry Points & Database Persistence',
          'System Integration (Main console run + Swing GUI), whole-system wiring & SQLite Persistence (Singleton)')
p5.group(30, 88, 1063, 392, 'Application Entry Points (System Integration: console + GUI share the same MVC / Facade path)', 'purple')
p5.group(30, 500, 1063, 245, 'Database Persistence (DatabaseConnection Singleton + SQLite)', 'blue')

p5.cls('Main', 45, 105, 245, stereo='<<console entry point>>',
       fields=['_- notifications : NotificationService', '_- facade : NonProfitFacade', '_- controller : MainController',
               '_- donorView : UserView', '_- adminView : AdminView'],
       methods=['_+ main(args : String[]) : void', '_- runAdminPages() : void', '_- runDonations() : void',
                '_- runBeneficiarySupport() : void', '_- runEventAndVolunteers() : void', '_- runNotifications() : void',
                '_- runVolunteerList() : void', '_- runReports() : void',
                '_- createAdminController(user : User) : AdminController'])
p5.cls('NonProfitGUI', 830, 100, 250, stereo='<<Swing view — final class>>',
       fields=['- frame : JFrame', '- facade : NonProfitFacade', '- controller : MainController',
               '- notifications : NotificationService', '- users : List<User>', '- events : List<Event>',
               '- console : JTextArea'],
       methods=['+ NonProfitGUI()', '_+ main(args : String[]) : void', '- seedData() : void',
                '- usersTab() / donationsTab() : JComponent', '- eventsTab() / volunteersTab() : JComponent',
                '- beneficiariesTab() : JComponent', '- notificationsTab() / adminTab() : JComponent',
                '- adminViewController(actingAs) : AdminController', '- act(action : Runnable) : void',
                '- refreshAll() : void', '- redirectConsole() : void'])
mid = [('UserView', 1), ('MainController', 1), ('NonProfitFacade', 1), ('AdminView', 1), ('AdminController', 1),
       ('AdminServiceProxy', 1), ('NotificationService', 3), ('VolunteerCollection', 4), ('ReportGenerator', 4)]
for i, (name, pg) in enumerate(mid):
    p5.ref(name, 470, 100 + i * 41, 180, pg)
ys = [100 + i * 41 + 17 for i in range(len(mid))]
# Main -> shared bus -> each ref;  GUI -> shared bus -> each ref
p5.edge('dline', [(290, 200), (380, 200)])
p5.edge('dline', [(380, ys[0]), (380, ys[-1])])
p5.edge('dline', [(830, 200), (740, 200)])
p5.edge('dline', [(740, ys[0]), (740, ys[-1])])
for y in ys:
    p5.edge('depend', [(380, y), (470, y)])
    p5.edge('depend', [(740, y), (650, y)])
p5.note(300, 250, 72, ['creates', '& uses'], color='#ffffff', border='#ffffff')
p5.note(752, 250, 72, ['creates', '& uses'], color='#ffffff', border='#ffffff')
p5.note(45, 330, 245, [
    'Both entry points run the SAME request path:',
    'user screen -> UserView -> MainController',
    '  -> NonProfitFacade -> ActionInvoker -> Command',
    'admin screen -> AdminView -> AdminController',
    '  -> AdminServiceProxy -> RealAdminService',
    'Run:  java -cp "out;lib/*" Main   |   NonProfitGUI',
], title='Request flow (MVC + Facade + Command + Proxy)')

writers = [('MakeDonationCommand', 2), ('RegisterEventCommand', 2), ('DonationFactory', 2), ('NonProfitFacade', 1),
           ('LookupTable', 1), ('Event', 3), ('EventRegistration', 3), ('ResourceDistribution', 4),
           ('ImpactEvaluation', 4), ('RealAdminService', 1)]
bus_y = 572
for i, (name, pg) in enumerate(writers):
    col, row = i % 5, i // 5
    x, y = 45 + col * 142, (520 if row == 0 else 590)
    bid = f'{name}#w'
    p5.ref(bid, x, y, 134, pg, name=name)
    cx = x + 67
    p5.edge('dline', [(cx, y + 34), (cx, bus_y)] if row == 0 else [(cx, y), (cx, bus_y)])
p5.edge('depend', [(112, bus_y), (790, bus_y)])
p5.ref('DatabaseConnection', 790, 555, 140, 1)
p5.edge('depend', [(955, 360), (955, 540), (880, 540), (880, 555)], label='getNextId / isConnected',
        lpos=(1010, 470))
p5.note(960, 515, 125, ['LookupTable', 'Users', 'donations', 'resource_distributions', 'events',
                        'event_registrations', 'impact_evaluations', '', 'schema.sql', 'lib/sqlite-jdbc-3.47.1.0.jar'],
        title='<<database>> nonprofit.db', color='#eef3ff', border='#3366cc')
p5.edge('assoc', [(930, 580), (960, 580)], label='JDBC', lpos=(945, 574))
p5.note(45, 640, 700, [
    'The ten classes above save through DatabaseConnection (executePreparedUpdate / executeQuery / getNextId).',
    'Singleton: one shared connection for the whole app (getInstance()). New IDs continue after restarts via getNextId(table, column, start).',
    'Undo is persisted too: MakeDonationCommand.undo() -> UPDATE donations SET status = \'REFUNDED\';  RegisterEventCommand.undo() deletes the registration.',
    'Without lib/*.jar on the classpath the connection falls back to log mode and prints each SQL statement instead of saving it.',
], title='Persistence notes')

PAGES = [p1, p2, p3, p4, p5]

if __name__ == '__main__':
    import sys
    open(sys.argv[1], 'w').write(document(PAGES))
