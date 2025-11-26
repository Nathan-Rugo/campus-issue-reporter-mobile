const admin = require('firebase-admin');

// This line tells the script to use your master key
const serviceAccount = require('./serviceAccountKey.json');

// Initialize the app with your credentials
admin.initializeApp({
  credential: admin.credential.cert(serviceAccount)
});

// The list of users you want to make admins
const adminEmails = [
  'nathan.githinji@strathmore.edu',
  'brown.wangeci@strathmore.edu',
  'sharlet.kirui@strathmore.edu'
];

// This function finds a user by email and gives them the admin claim
async function setAdminClaim(email) {
  try {
    const user = await admin.auth().getUserByEmail(email);
    // This is the line that sets the { admin: true } stamp
    await admin.auth().setCustomUserClaims(user.uid, { admin: true });
    console.log(`✅ Success! Admin claim set for ${email}`);
  } catch (error) {
    // This will tell you if a user account doesn't exist yet
    console.error(`❌ Error setting admin claim for ${email}:`, error.message);
  }
}

// Loop through all the emails and run the function
Promise.all(adminEmails.map(email => setAdminClaim(email)))
  .then(() => {
    // Exit the script when all are done
    process.exit(0);
  });