const admin = require("firebase-admin");
const fs = require("fs");
const path = require("path");

const serviceAccount = require("./serviceAccountKey.json");

admin.initializeApp({
    credential: admin.credential.cert(serviceAccount)
});

const db = admin.firestore();

async function upload() {
    const raw = fs.readFileSync(path.join(__dirname, "../kuccps_master.json"), "utf8");
    const programmes = JSON.parse(raw);

    const chunks = [];
    for (let i = 0; i < programmes.length; i += 500) {
        chunks.push(programmes.slice(i, i + 500));
    }

    let uploaded = 0;
    for (const chunk of chunks) {
        const batch = db.batch();
        for (const programme of chunk) {
            const id = `${programme.institution_code}_${programme.programme_name}`
                .toLowerCase()
                .replace(/[^a-z0-9]/g, "_")
                .slice(0, 100);
            const ref = db.collection("programmes").doc(id);
            batch.set(ref, {
                ...programme,
                searchKeywords: [
                    ...programme.programme_name.toLowerCase().split(" "),
                    ...programme.institution.toLowerCase().split(" "),
                    programme.category?.toLowerCase() ?? ""
                ].filter(Boolean)
            });
        }
        await batch.commit();
        uploaded += chunk.length;
        console.log(`Uploaded ${uploaded}/${programmes.length}`);
    }

    console.log("✅ All programmes uploaded to Firestore!");
    process.exit(0);
}

upload().catch(err => {
    console.error("❌ Upload failed:", err);
    process.exit(1);
});