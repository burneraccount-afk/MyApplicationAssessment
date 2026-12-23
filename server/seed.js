require('dotenv').config();
const mongoose = require('mongoose');

const MONGODB_URI = process.env.MONGODB_URI || 'mongodb://127.0.0.1:27017/university_portal_db';

const studentSchema = new mongoose.Schema({
    userID: String, fullName: String, email: String, passwordHash: String,
    courseCode: String, overallAttendanceRate: Number, darkModeEnabled: Boolean, notificationsEnabled: Boolean, isActivated: Boolean
});

const teacherSchema = new mongoose.Schema({
    userID: String, fullName: String, email: String, passwordHash: String,
    department: String, assignedModules: [String], darkModeEnabled: Boolean, notificationsEnabled: Boolean, isActivated: Boolean
});

const adminSchema = new mongoose.Schema({
    userID: String, fullName: String, email: String, passwordHash: String,
    adminLevel: String, darkModeEnabled: Boolean, notificationsEnabled: Boolean, isActivated: Boolean
});

const sessionSchema = new mongoose.Schema({
    sessionID: String, moduleCode: String, title: String, type: String,
    startTime: String, endTime: String, roomNumber: String, buildingName: String, status: String
});

const meetingSchema = new mongoose.Schema({
    meetingID: String, studentID: String, teacherID: String, requestedDateTime: String,
    confirmedDateTime: String, roomNumber: String, buildingName: String, approvalStatus: String
});

const notificationSchema = new mongoose.Schema({
    notificationID: String, recipientID: String, message: String, category: String,
    createdAt: String, timestampMillis: Number, isRead: Boolean, isUrgentUnder24h: Boolean
});

const deploymentSchema = new mongoose.Schema({
    title: String
});

const Student = mongoose.model('Student', studentSchema);
const Teacher = mongoose.model('Teacher', teacherSchema);
const Administrator = mongoose.model('Administrator', adminSchema);
const Session = mongoose.model('Session', sessionSchema);
const Meeting = mongoose.model('Meeting', meetingSchema);
const Notification = mongoose.model('Notification', notificationSchema);
const Deployment = mongoose.model('Deployment', deploymentSchema);

async function seed() {
    try {
        await mongoose.connect(MONGODB_URI);
        console.log('[Seed] Connected to MongoDB Cluster successfully.');

        // Seed All Teachers from rawUsersJson
        const teachers = [
            { userID: "t0199201", fullName: "Dr. Alex Smith", email: "staff@staffs.ac.uk", passwordHash: "hash123", department: "Computing & Digital Technologies", assignedModules: ["COMP5001", "COMP5002", "COMP5003", "COMP5004"], darkModeEnabled: false, notificationsEnabled: true },
            { userID: "t0188310", fullName: "Prof. Sarah Jenkins", email: "s.jenkins@staffs.ac.uk", passwordHash: "hash123", department: "Software Engineering", assignedModules: ["COMP5002", "COMP5005"], darkModeEnabled: false, notificationsEnabled: true },
            { userID: "t0177420", fullName: "Dr. David Miller", email: "d.miller@staffs.ac.uk", passwordHash: "hash123", department: "Cybersecurity", assignedModules: ["COMP5004"], darkModeEnabled: false, notificationsEnabled: true }
        ];

        // Seed All 8 Students from rawUsersJson
        const students = [
            { userID: "s0123456", fullName: "Alex Morgan", email: "s0123456@staffs.ac.uk", passwordHash: "hash123", courseCode: "BSc Computer Science", overallAttendanceRate: 88.0, darkModeEnabled: false, notificationsEnabled: true },
            { userID: "s0199482", fullName: "Sarah Jenkins", email: "s0199482@staffs.ac.uk", passwordHash: "hash123", courseCode: "BSc Software Engineering", overallAttendanceRate: 62.0, darkModeEnabled: false, notificationsEnabled: true },
            { userID: "s0188392", fullName: "Michael Brown", email: "s0188392@staffs.ac.uk", passwordHash: "hash123", courseCode: "BSc Computer Science", overallAttendanceRate: 70.0, darkModeEnabled: false, notificationsEnabled: true },
            { userID: "s0177211", fullName: "David Clark", email: "s0177211@staffs.ac.uk", passwordHash: "hash123", courseCode: "BSc Cybersecurity", overallAttendanceRate: 68.0, darkModeEnabled: false, notificationsEnabled: true },
            { userID: "s0166543", fullName: "Emily Taylor", email: "s0166543@staffs.ac.uk", passwordHash: "hash123", courseCode: "BSc Data Science", overallAttendanceRate: 94.0, darkModeEnabled: false, notificationsEnabled: true },
            { userID: "s0155432", fullName: "James Wilson", email: "s0155432@staffs.ac.uk", passwordHash: "hash123", courseCode: "BSc Artificial Intelligence", overallAttendanceRate: 85.0, darkModeEnabled: false, notificationsEnabled: true },
            { userID: "s0144321", fullName: "Jessica White", email: "s0144321@staffs.ac.uk", passwordHash: "hash123", courseCode: "BSc Computer Science", overallAttendanceRate: 91.0, darkModeEnabled: false, notificationsEnabled: true },
            { userID: "s0133210", fullName: "Daniel Harris", email: "s0133210@staffs.ac.uk", passwordHash: "hash123", courseCode: "BSc Web Development", overallAttendanceRate: 78.0, darkModeEnabled: false, notificationsEnabled: true }
        ];

        // Seed Administrators
        const admins = [
            { userID: "a0100001", fullName: "Chief Administrator", email: "admin@staffs.ac.uk", passwordHash: "hash123", adminLevel: "SuperAdmin", darkModeEnabled: false, notificationsEnabled: true }
        ];

        // Seed All Timetable Sessions (S1 to S7)
        const sessions = [
            { sessionID: "S1", moduleCode: "COMP5001", title: "Mobile App Development", type: "Lecture", startTime: "Today @ 10:00 AM", endTime: "Today @ 12:00 PM", roomNumber: "K204", buildingName: "Mellor Building", status: "SCHEDULED" },
            { sessionID: "S2", moduleCode: "COMP5002", title: "Software Engineering Principles", type: "Tutorial", startTime: "Today @ 2:00 PM", endTime: "Today @ 4:00 PM", roomNumber: "S102", buildingName: "Science Building", status: "SCHEDULED" },
            { sessionID: "S3", moduleCode: "COMP5003", title: "Database Systems", type: "Lecture", startTime: "Tomorrow @ 9:00 AM", endTime: "Tomorrow @ 11:00 AM", roomNumber: "L305", buildingName: "Main Campus", status: "SCHEDULED" },
            { sessionID: "S4", moduleCode: "COMP5004", title: "Cybersecurity Fundamentals", type: "Lab Session", startTime: "Friday, Dec 25 @ 1:00 PM", endTime: "Friday, Dec 25 @ 3:00 PM", roomNumber: "Tech Lab 4", buildingName: "Beacon Building", status: "SCHEDULED" },
            { sessionID: "S5", moduleCode: "COMP5005", title: "Advanced Software Architecture", type: "Lecture", startTime: "Thursday, Dec 24 @ 11:00 AM", endTime: "Thursday, Dec 24 @ 1:00 PM", roomNumber: "S201", buildingName: "Science Building", status: "SCHEDULED" },
            { sessionID: "S6", moduleCode: "COMP5006", title: "Artificial Intelligence & ML", type: "Lecture", startTime: "Wednesday, Dec 23 @ 10:00 AM", endTime: "Wednesday, Dec 23 @ 12:00 PM", roomNumber: "AI Lab 1", buildingName: "Beacon Building", status: "SCHEDULED" },
            { sessionID: "S7", moduleCode: "COMP5007", title: "Web Development & Frameworks", type: "Lab Session", startTime: "Friday, Dec 25 @ 9:00 AM", endTime: "Friday, Dec 25 @ 11:00 AM", roomNumber: "Web Lab 2", buildingName: "Mellor Building", status: "SCHEDULED" }
        ];

        // Seed Meetings (M1 & M2)
        const meetings = [
            { meetingID: "M1", studentID: "s0123456", teacherID: "t0199201", requestedDateTime: "Tomorrow @ 3:00 PM", confirmedDateTime: "Tomorrow @ 3:00 PM", roomNumber: "Office 312", buildingName: "Mellor Building", approvalStatus: "APPROVED" },
            { meetingID: "M2", studentID: "s0144512", teacherID: "t0199201", requestedDateTime: "Friday @ 11:00 AM", confirmedDateTime: "Friday @ 11:00 AM", roomNumber: "Office 312", buildingName: "Mellor Building", approvalStatus: "PENDING" }
        ];

        // Seed All Notifications (N1 to N12)
        const notifications = [
            { notificationID: "N1", recipientID: "s0123456", message: "Deadline: COMP5002 Assignment Submission due Today @ 11:59 PM", category: "ASSESSMENT", createdAt: "Today, 10:30 AM", isRead: false, isUrgentUnder24h: true },
            { notificationID: "N2", recipientID: "s0123456", message: "Lecture Alert: COMP5001 starts in 30 minutes in Room K204", category: "LECTURE", createdAt: "Today, 9:30 AM", isRead: false, isUrgentUnder24h: true },
            { notificationID: "N3", recipientID: "s0199482", message: "URGENT ATTENDANCE WARNING: Overall rate dropped to 62%! Contact tutor.", category: "ATTENDANCE", createdAt: "Today, 8:00 AM", isRead: false, isUrgentUnder24h: true },
            { notificationID: "N4", recipientID: "s0199482", message: "Deadline: COMP5005 Advanced Software Architecture Essay due Friday", category: "ASSESSMENT", createdAt: "Yesterday", isRead: false, isUrgentUnder24h: false },
            { notificationID: "N5", recipientID: "s0188392", message: "Attendance Notice: Overall rate is 70% (Below 75% threshold)", category: "ATTENDANCE", createdAt: "Today, 8:15 AM", isRead: false, isUrgentUnder24h: true },
            { notificationID: "N6", recipientID: "s0177211", message: "Attendance Notice: Overall rate is 68%. Please review log.", category: "ATTENDANCE", createdAt: "Yesterday", isRead: false, isUrgentUnder24h: true },
            { notificationID: "N7", recipientID: "s0177211", message: "Lab Relocation: COMP5004 Cybersecurity Lab moved to Tech Lab 4", category: "LECTURE", createdAt: "2 days ago", isRead: false, isUrgentUnder24h: false },
            { notificationID: "N8", recipientID: "s0166543", message: "Commendation: Outstanding 94% Attendance Record!", category: "ANNOUNCEMENT", createdAt: "3 days ago", isRead: true, isUrgentUnder24h: false },
            { notificationID: "N9", recipientID: "s0155432", message: "Event: AI & Quantum Computing Guest Lecture on Friday @ 2:00 PM", category: "LECTURE", createdAt: "Yesterday", isRead: false, isUrgentUnder24h: false },
            { notificationID: "N10", recipientID: "s0144321", message: "Project Milestone: COMP5001 Mobile App Prototype Due Tomorrow", category: "ASSESSMENT", createdAt: "Today, 11:00 AM", isRead: false, isUrgentUnder24h: true },
            { notificationID: "N11", recipientID: "s0133210", message: "Deadline: COMP5007 Web Frameworks Submission Due Friday @ 11:59 PM", category: "ASSESSMENT", createdAt: "Yesterday", isRead: false, isUrgentUnder24h: false },
            { notificationID: "N12", recipientID: "ALL", message: "Campus Library 24/7 Revision Hours active starting next week.", category: "ANNOUNCEMENT", createdAt: "3 days ago", isRead: true, isUrgentUnder24h: false }
        ];

        // Seed Deployments
        const deployments = [
            { title: "v2.0.0 Deployed Successfully" },
            { title: "v2.1.0 Security Patch Applied" }
        ];

        console.log('[Seed] Upserting Teachers...');
        for (const t of teachers) await Teacher.findOneAndUpdate({ userID: t.userID }, t, { upsert: true });

        console.log('[Seed] Upserting All 8 Students...');
        for (const s of students) await Student.findOneAndUpdate({ userID: s.userID }, s, { upsert: true });

        console.log('[Seed] Upserting Administrators...');
        for (const a of admins) await Administrator.findOneAndUpdate({ userID: a.userID }, a, { upsert: true });

        console.log('[Seed] Upserting Timetable Sessions (S1-S7)...');
        for (const sess of sessions) await Session.findOneAndUpdate({ sessionID: sess.sessionID }, sess, { upsert: true });

        console.log('[Seed] Upserting Meetings...');
        for (const m of meetings) await Meeting.findOneAndUpdate({ meetingID: m.meetingID }, m, { upsert: true });

        console.log('[Seed] Upserting Notifications (N1-N12)...');
        for (const n of notifications) await Notification.findOneAndUpdate({ notificationID: n.notificationID }, n, { upsert: true });

        console.log('[Seed] Upserting Deployments...');
        for (const d of deployments) await Deployment.findOneAndUpdate({ title: d.title }, d, { upsert: true });

        console.log('[Seed] All database entities seeded successfully!');
        process.exit(0);
    } catch (err) {
        console.error('[Seed] Error during seeding:', err);
        process.exit(1);
    }
}

seed();
