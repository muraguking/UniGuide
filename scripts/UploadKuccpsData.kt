import com.google.auth.oauth2.GoogleCredentials
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.cloud.FirestoreClient
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.FileInputStream

data class ProgrammeUpload(
    val programme_name: String,
    val institution: String,
    val institution_code: String,
    val cluster: String,
    val cutoff_2023: Double,
    val cutoff_2022: Double,
    val cutoff_2021: Double,
    val cutoff_2020: Double,
    val cutoff_2019: Double,
    val cutoff_2018: Double,
    val cutoff_2017: Double,
    val cutoff_2016: Double,
    val cutoff_2015: Double,
    val cutoff_2013: Double,
    val category: String,
    val duration_years: Int,
    val is_government_sponsored: Boolean,
    val location: String
)

fun main() {
    // 1. Initialize Firebase Admin SDK
    // You need to download serviceAccountKey.json from Firebase Console -> Project Settings -> Service Accounts
    val serviceAccount = FileInputStream("./serviceAccountKey.json")

    val options = FirebaseOptions.builder()
        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
        .build()

    FirebaseApp.initializeApp(options)
    val db = FirestoreClient.getFirestore()

    // 2. Read JSON file
    val jsonString = File("../kuccps_master.json").readText()
    val listType = object : TypeToken<List<ProgrammeUpload>>() {}.type
    val programmes: List<ProgrammeUpload> = Gson().fromJson(jsonString, listType)

    println("Read ${programmes.size} programmes. Starting upload...")

    // 3. Batch upload to Firestore
    val collection = db.collection("programmes")
    var count = 0
    var batch = db.batch()

    programmes.forEachIndexed { index, p ->
        val docId = "${p.institution_code}_${p.programme_name.replace(" ", "_").lowercase()}"
        val docRef = collection.document(docId)
        
        val searchKeywords = mutableListOf<String>()
        searchKeywords.addAll(p.programme_name.lowercase().split(" "))
        searchKeywords.addAll(p.institution.lowercase().split(" "))
        searchKeywords.add(p.category.lowercase())

        val data = mapOf(
            "id" to docId,
            "name" to p.programme_name,
            "institution" to p.institution,
            "institutionCode" to p.institution_code,
            "cluster" to p.cluster,
            "cutoff2023" to p.cutoff_2023,
            "cutoff2022" to p.cutoff_2022,
            "cutoff2021" to p.cutoff_2021,
            "cutoff2020" to p.cutoff_2020,
            "cutoff2019" to p.cutoff_2019,
            "cutoff2018" to p.cutoff_2018,
            "cutoff2017" to p.cutoff_2017,
            "cutoff2016" to p.cutoff_2016,
            "cutoff2015" to p.cutoff_2015,
            "cutoff2013" to p.cutoff_2013,
            "category" to p.category,
            "durationYears" to p.duration_years,
            "isGovernmentSponsored" to p.is_government_sponsored,
            "location" to p.location,
            "searchKeywords" to searchKeywords.distinct()
        )

        batch.set(docRef, data)
        count++

        if (count == 500 || index == programmes.size - 1) {
            batch.commit().get()
            println("Uploaded $index / ${programmes.size}...")
            batch = db.batch()
            count = 0
        }
    }

    println("Upload complete!")
}
