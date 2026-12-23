require('dotenv').config();
const express = require('express');
const mongoose = require('mongoose');
const cors = require('cors');

const app = express();
const PORT = process.env.PORT || 5000;
const MONGODB_URI = process.env.MONGODB_URI || 'mongodb://127.0.0.1:27017/university_portal_db';

// Middleware
app.use(cors());
app.use(express.json());

// MongoDB Schema Definitions
const studentSchema = new mongoose.Schema({
    userID: { type: String, required: true, unique: true },
    fullName: { type: String, required: true },
    email: { type: String, required: true },
    passwordHash: { type: String, default: "" },
    courseCode: { type: String, required: true },
    overallAttendanceRate: { type: Number, default: 100.0 },
    darkModeEnabled: { type: Boolean, default: false },
    notificationsEnabled: { type: Boolean, default: true },
    isActivated: { type: Boolean, default: false }
}, { timestamps: true });

const teacherSchema = new mongoose.Schema({
    userID: { type: String, required: true, unique: true },
    fullName: { type: String, required: true },
    email: { type: String, required: true },
    passwordHash: { type: String, default: "" },
    department: { type: String, required: true },
    assignedModules: [{ type: String }],
    darkModeEnabled: { type: Boolean, default: false },
    notificationsEnabled: { type: Boolean, default: true },
    isActivated: { type: Boolean, default: false }
}, { timestamps: true });

const adminSchema = new mongoose.Schema({
    userID: { type: String, required: true, unique: true },
    fullName: { type: String, required: true },
    email: { type: String, required: true },
    passwordHash: { type: String, default: "" },
    adminLevel: { type: String, default: "SuperAdmin" },
    darkModeEnabled: { type: Boolean, default: false },
    notificationsEnabled: { type: Boolean, default: true },
    isActivated: { type: Boolean, default: false }
}, { timestamps: true });

const sessionSchema = new mongoose.Schema({
    sessionID: { type: String, required: true, unique: true },
    moduleCode: { type: String, required: true },
    title: { type: String, required: true },
    type: { type: String, required: true },
    startTime: { type: String, required: true },
    endTime: { type: String, required: true },
    roomNumber: { type: String, required: true },
    buildingName: { type: String, required: true },
    status: { type: String, default: "SCHEDULED" }
}, { timestamps: true });

const meetingSchema = new mongoose.Schema({
    meetingID: { type: String, required: true, unique: true },
    studentID: { type: String, required: true },
    teacherID: { type: String, required: true },
    requestedDateTime: { type: String, required: true },
    confirmedDateTime: { type: String, required: true },
    roomNumber: { type: String, required: true },
    buildingName: { type: String, required: true },
    approvalStatus: { type: String, default: "PENDING" }
}, { timestamps: true });

const notificationSchema = new mongoose.Schema({
    notificationID: { type: String, required: true, unique: true },
    recipientID: { type: String, required: true },
    message: { type: String, required: true },
    category: { type: String, required: true },
    createdAt: { type: String, required: true },
    timestampMillis: { type: Number, default: Date.now },
    isRead: { type: Boolean, default: false },
    isUrgentUnder24h: { type: Boolean, default: false }
}, { timestamps: true });

const deploymentSchema = new mongoose.Schema({
    title: { type: String, required: true }
}, { timestamps: true });

const userDeletedNotifSchema = new mongoose.Schema({
    userID: { type: String, required: true, unique: true },
    deletedNotificationIds: [{ type: String }]
}, { timestamps: true });

const Student = mongoose.model('Student', studentSchema);
const Teacher = mongoose.model('Teacher', teacherSchema);
const Administrator = mongoose.model('Administrator', adminSchema);
const Session = mongoose.model('Session', sessionSchema);
const Meeting = mongoose.model('Meeting', meetingSchema);
const Notification = mongoose.model('Notification', notificationSchema);
const Deployment = mongoose.model('Deployment', deploymentSchema);
const UserDeletedNotif = mongoose.model('UserDeletedNotif', userDeletedNotifSchema);

// REST API Endpoints

// 1. Fetch Users
app.get('/api/v1/users/students', async (req, res) => {
    try {
        const students = await Student.find({}, { _id: 0, __v: 0 });
        res.json(students);
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

app.get('/api/v1/users/teachers', async (req, res) => {
    try {
        const teachers = await Teacher.find({}, { _id: 0, __v: 0 });
        res.json(teachers);
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

app.get('/api/v1/users/administrators', async (req, res) => {
    try {
        const admins = await Administrator.find({}, { _id: 0, __v: 0 });
        res.json(admins);
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

// 2. User Registration & Upsert
app.post('/api/v1/users/register/student', async (req, res) => {
    try {
        const student = await Student.findOneAndUpdate(
            { userID: req.body.userID },
            req.body,
            { new: true, upsert: true }
        );
        res.json(student);
    } catch (err) {
        res.status(400).json({ error: err.message });
    }
});

app.post('/api/v1/users/register/teacher', async (req, res) => {
    try {
        const teacher = await Teacher.findOneAndUpdate(
            { userID: req.body.userID },
            req.body,
            { new: true, upsert: true }
        );
        res.json(teacher);
    } catch (err) {
        res.status(400).json({ error: err.message });
    }
});

app.post('/api/v1/users/register/admin', async (req, res) => {
    try {
        const admin = await Administrator.findOneAndUpdate(
            { userID: req.body.userID },
            req.body,
            { new: true, upsert: true }
        );
        res.json(admin);
    } catch (err) {
        res.status(400).json({ error: err.message });
    }
});

app.post('/api/v1/users/register', async (req, res) => {
    try {
        const student = await Student.findOneAndUpdate(
            { userID: req.body.userID },
            req.body,
            { new: true, upsert: true }
        );
        res.json(student);
    } catch (err) {
        res.status(400).json({ error: err.message });
    }
});

// 3. User Deletion
app.delete('/api/v1/users/:userId', async (req, res) => {
    try {
        const uid = req.params.userId;
        await Student.deleteOne({ userID: uid });
        await Teacher.deleteOne({ userID: uid });
        await Administrator.deleteOne({ userID: uid });
        res.status(200).send();
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

// 4. Update Password
app.post('/api/v1/users/:userId/password', async (req, res) => {
    try {
        const uid = req.params.userId;
        const { passwordHash } = req.body;
        if (!passwordHash) return res.status(400).json({ error: "Missing passwordHash" });

        await Student.updateOne({ userID: uid }, { passwordHash });
        await Teacher.updateOne({ userID: uid }, { passwordHash });
        await Administrator.updateOne({ userID: uid }, { passwordHash });
        res.status(200).send();
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

// 5. Sessions
app.get('/api/v1/sessions', async (req, res) => {
    try {
        const sessions = await Session.find({}, { _id: 0, __v: 0 });
        res.json(sessions);
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

app.post('/api/v1/sessions', async (req, res) => {
    try {
        const sessions = req.body;
        if (Array.isArray(sessions)) {
            for (const s of sessions) {
                await Session.findOneAndUpdate({ sessionID: s.sessionID }, s, { upsert: true });
            }
        }
        res.status(200).send();
    } catch (err) {
        res.status(400).json({ error: err.message });
    }
});

// 6. Meetings
app.get('/api/v1/meetings', async (req, res) => {
    try {
        const meetings = await Meeting.find({}, { _id: 0, __v: 0 });
        res.json(meetings);
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

app.post('/api/v1/meetings', async (req, res) => {
    try {
        const meetings = req.body;
        if (Array.isArray(meetings)) {
            for (const m of meetings) {
                await Meeting.findOneAndUpdate({ meetingID: m.meetingID }, m, { upsert: true });
            }
        }
        res.status(200).send();
    } catch (err) {
        res.status(400).json({ error: err.message });
    }
});

// 7. Notifications
app.get('/api/v1/notifications', async (req, res) => {
    try {
        const notifications = await Notification.find({}, { _id: 0, __v: 0 });
        res.json(notifications);
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

app.post('/api/v1/notifications', async (req, res) => {
    try {
        const notifications = req.body;
        if (Array.isArray(notifications)) {
            for (const n of notifications) {
                await Notification.findOneAndUpdate({ notificationID: n.notificationID }, n, { upsert: true });
            }
        }
        res.status(200).send();
    } catch (err) {
        res.status(400).json({ error: err.message });
    }
});

// 8. Deployments
app.get('/api/v1/deployments', async (req, res) => {
    try {
        const deployments = await Deployment.find({}, { _id: 0, __v: 0 });
        res.json(deployments.map(d => d.title));
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

app.post('/api/v1/deployments', async (req, res) => {
    try {
        const deployments = req.body;
        if (Array.isArray(deployments)) {
            for (const dStr of deployments) {
                await Deployment.findOneAndUpdate({ title: dStr }, { title: dStr }, { upsert: true });
            }
        }
        res.status(200).send();
    } catch (err) {
        res.status(400).json({ error: err.message });
    }
});

// 9. User-Deleted Notification Map
app.get('/api/v1/notifications/deleted-map', async (req, res) => {
    try {
        const records = await UserDeletedNotif.find({}, { _id: 0, __v: 0 });
        const map = {};
        records.forEach(r => {
            map[r.userID] = r.deletedNotificationIds;
        });
        res.json(map);
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

app.post('/api/v1/notifications/deleted-map', async (req, res) => {
    try {
        const map = req.body;
        if (map && typeof map === 'object') {
            for (const [uid, ids] of Object.entries(map)) {
                await UserDeletedNotif.findOneAndUpdate(
                    { userID: uid },
                    { userID: uid, deletedNotificationIds: ids },
                    { upsert: true }
                );
            }
        }
        res.status(200).send();
    } catch (err) {
        res.status(400).json({ error: err.message });
    }
});

// Connect to MongoDB and Start Server
mongoose.connect(MONGODB_URI)
    .then(() => {
        console.log(`[MongoDB] Connected successfully to MongoDB at ${MONGODB_URI}`);
        app.listen(PORT, () => {
            console.log(`[Express] Server running on port ${PORT}`);
            console.log(`[Android Endpoint] http://10.0.2.2:${PORT}/api/`);
        });
    })
    .catch((err) => {
        console.error(`[MongoDB] Connection error:`, err);
        process.exit(1);
    });
