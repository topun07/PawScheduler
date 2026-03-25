const express = require('express');
const { Pool } = require('pg');
const multer = require('multer');
const path = require('path');
const fs = require('fs');

const app = express();
const port = 3000;

// --- CONFIGURATION ---

// 1. PostgreSQL Connection Pool
const pool = new Pool({
    user: 'your_db_user',       // ! REPLACE with your DB username
    host: 'localhost',
    database: 'streamingstar',  // Your specified database name
    password: 'your_db_password', // ! REPLACE with your DB password
    port: 5432,
});

// 2. File Upload Storage Setup (for photos)
const UPLOAD_FOLDER = 'uploads/';
// Create the upload folder if it doesn't exist
fs.mkdirSync(UPLOAD_FOLDER, { recursive: true });

const storage = multer.diskStorage({
    destination: (req, file, cb) => {
        cb(null, UPLOAD_FOLDER);
    },
    filename: (req, file, cb) => {
        // Use the current time and original name to create a unique file name
        cb(null, Date.now() + '-' + file.originalname);
    }
});

const upload = multer({ storage: storage });

// --- MIDDLEWARE ---
// Serve static files (like the HTML page) from the root directory
app.use(express.static(__dirname));

// --- ROUTES ---

// 1. Route to handle form submission
// The 'upload.array' middleware handles the 3 photo fields: photo1, photo2, photo3
app.post('/submit', upload.fields([
    { name: 'photo1', maxCount: 1 },
    { name: 'photo2', maxCount: 1 },
    { name: 'photo3', maxCount: 1 }
]), async (req, res) => {

    // Get non-file data from the form body
    const { name, dob, gender, facebook, instagram, onlyfans, outcome } = req.body;

    // Get file paths from the multer response
    const files = req.files;
    const photo1_path = files['photo1'] ? files['photo1'][0].path : null;
    const photo2_path = files['photo2'] ? files['photo2'][0].path : null;
    const photo3_path = files['photo3'] ? files['photo3'][0].path : null;

    const client = await pool.connect();

    try {
        const query = `
            INSERT INTO applicants (
                name, dob, gender, facebook_profile, instagram_handle,
                onlyfans_profile, desired_outcome, photo_path_1,
                photo_path_2, photo_path_3
            )
            VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9, $10);
        `;

        const values = [
            name, dob, gender, facebook, instagram, onlyfans,
            outcome, photo1_path, photo2_path, photo3_path
        ];

        await client.query(query, values);

        // Success response
        res.status(200).send('<h2>Application Submitted Successfully!</h2><p>Thank you for your interest in Streaming Star Dallas.</p><a href="/">Submit another</a>');

    } catch (err) {
        console.error('Database Error:', err);
        res.status(500).send('Submission Failed: Database Error.');
    } finally {
        // Release the database client back to the pool
        client.release();
    }
});

// 2. Simple Catch-all route to serve the form (index.html)
app.get('/', (req, res) => {
    // Serve the index.html file
    res.sendFile(path.join(__dirname, 'index.html'));
});

// Start the server
app.listen(port, () => {
    console.log(`Server running at http://localhost:${port}`);
});