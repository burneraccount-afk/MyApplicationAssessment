# Staffordshire University Portal - Node.js & MongoDB Backend

This is the Express & Node.js backend server application for the Staffordshire University Portal Android App.

## Features
- **MongoDB Mongoose Models**: Students, Teachers, Administrators, Timetable Sessions, Meetings, Notifications, Deployments, and User Preferences.
- **REST API Endpoints**: Full CRUD API endpoints matching Android's `UniversityApiService.kt`.
- **Pre-configured Port**: Runs on **Port 5000** (`http://localhost:5000/api/` / `http://10.0.2.2:5000/api/`).

---

## How to Run in Visual Studio Code

### 1. Open in VS Code
1. Launch **Visual Studio Code**.
2. Click **File** -> **Open Folder...**
3. Select this `server` folder (`C:/Users/c020629m/AndroidStudioProjects/MyApplicationAssessment/server`).

### 2. Configure MongoDB Connection String (`.env`)
1. Open the `.env` file in VS Code.
2. Replace `MONGODB_URI` with your MongoDB Atlas or local MongoDB connection string:
   ```env
   PORT=5000
   MONGODB_URI=mongodb+srv://<username>:<password>@cluster0.xxxx.mongodb.net/university_portal_db?retryWrites=true&w=majority
   ```

### 3. Install Dependencies
Open the integrated terminal in VS Code (`Ctrl + ~` or `Terminal -> New Terminal`) and run:
```bash
npm install
```

### 4. Seed Initial Database Data (Optional)
To pre-fill your MongoDB database with sample students, teachers, admins, and timetable lectures:
```bash
npm run seed
```

### 5. Start the Server
Start the backend server on port 5000:
```bash
npm start
```

You will see:
```text
[MongoDB] Connected successfully to MongoDB at mongodb+srv://...
[Express] Server running on port 5000
[Android Endpoint] http://10.0.2.2:5000/api/
```

Now, launch your Android App on the Emulator, and it will seamlessly query and persist data to your live MongoDB database!
