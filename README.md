# UniGuide 🎓

<div align="center">

![UniGuide Banner](app/src/main/res/mipmap-xxxhdpi/ic_launcher.png)

**AI-powered KUCCPS university course guidance for Kenyan students**

*Uses real cut-off data and AI to help post-KCSE students choose the right university course*

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white)](https://android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Firebase](https://img.shields.io/badge/Backend-Firebase-FFCA28?style=flat-square&logo=firebase&logoColor=black)](https://firebase.google.com)
[![License](https://img.shields.io/badge/License-MIT-green?style=flat-square)](LICENSE)

</div>

---

## What is UniGuide?

Every year, thousands of Kenyan students finish their KCSE exams and face one of the most stressful decisions of their lives — choosing which university courses to apply for through KUCCPS. Most students guess. Many get misplaced. Some miss out entirely.

**UniGuide changes that.**

It's an Android app that combines 10 years of real KUCCPS cut-off data with an AI interview engine to give every student a personalised, data-backed course selection strategy — for free.

---

## Screenshots

> *Coming soon — app currently in development*

---

## Features

### 🤖 AI Course Interview
An intelligent conversational guide that interviews you about your KCSE grades, subject combination, career interests, and preferences — then recommends the best university programmes for your specific profile. Powered by MiniMax AI.

### 📊 10 Years of Real KUCCPS Data
Browse cut-off histories from 2013 to 2023 across **2,327 programmes** and **73 institutions**. See exactly how competitive each course has been over time and spot rising or falling trends before you apply.

### 🎯 Safe / Competitive / Reach Rankings
Every programme recommendation is tagged based on your cluster weight — Safe (historically below your score), Competitive (within your range), or Reach (aspirational but achievable). No more blind guessing.

### ⚖️ Cluster Weight Calculator
Enter your subject grades and UniGuide automatically computes your KUCCPS cluster weights for every programme group — the same calculation that determines your actual placement eligibility.

### 🔍 Programme Explorer
Search and filter all 2,327 programmes by institution, category, location, cut-off range, and government sponsored vs parallel. Find exactly what you're looking for in seconds.

### 📈 Cut-off Trend Charts
Visual line charts showing how each programme's cut-off point has moved year by year. Instantly see which courses are getting more competitive and which are becoming easier to enter.

### 🏛️ Institution Comparison
Compare the same programme across multiple universities side by side — cut-offs, duration, sponsored vs parallel status, and location — so you pick the best fit, not just the first result.

### 📋 3-Choice Strategy Builder
KUCCPS gives you 3 choices. UniGuide helps you build the smartest combination — one anchor, one target, one aspirational — with conflict warnings if your choices are too risky.

### 👨‍💼 Expert Consultation
Book one-on-one sessions with certified Kenyan education advisors for guidance on local placements, international universities, scholarships, TVET colleges, and career paths.

### 📄 Guidance Report
Generate and download a personalised PDF with your course shortlist, AI recommendations, cut-off trend charts, and your KUCCPS application strategy — shareable with parents or school counsellors.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Repository Pattern |
| Dependency Injection | Hilt |
| Local Database | Room |
| Backend | Firebase (Auth, Firestore, Storage, Functions) |
| AI Engine | MiniMax AI API |
| Payments | M-Pesa Daraja API |
| Async | Kotlin Coroutines + StateFlow |
| Navigation | Jetpack Compose Navigation |

---

## Data

UniGuide is built on a dataset scraped from official KUCCPS PDFs:

- **2,327** unique university programmes
- **73** institutions (national, county, and private universities)
- **10 years** of cut-off history (2013–2023)
- Covers all programme clusters and subject combinations
- Updated with new KUCCPS releases as they are published

The dataset is stored in Firebase Storage and synced to a local Room database on first launch — meaning the app works fully offline after the initial sync.

---

## Subscription Plans

| Feature | Explorer (Free) | Scholar (KES 299/mo) | Elite (KES 599/mo) |
|---|:---:|:---:|:---:|
| Browse all programmes | ✅ | ✅ | ✅ |
| 3-year cut-off history | ✅ | ✅ | ✅ |
| Full 10-year cut-off history | ❌ | ✅ | ✅ |
| AI course interview | ❌ | ✅ | ✅ |
| Cluster weight calculator | ❌ | ✅ | ✅ |
| Safe/Competitive/Reach ranking | ❌ | ✅ | ✅ |
| 3-choice strategy builder | ❌ | ✅ | ✅ |
| PDF guidance report | ❌ | ✅ | ✅ |
| Consultation credits | ❌ | 2/month | Unlimited |
| Priority consultation | ❌ | ❌ | ✅ |
| AI career roadmap | ❌ | ❌ | ✅ |

---

## Getting Started

### Prerequisites
- Android Studio Hedgehog or later
- Android SDK API 26+
- A Firebase project with Auth, Firestore, and Storage enabled
- A MiniMax API key ([platform.minimaxi.com](https://platform.minimaxi.com))

### Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/uniguide.git
   cd uniguide
   ```

2. **Add your Firebase config**
   Place your `google-services.json` in the `/app` directory.

3. **Add API keys to `local.properties`**
   ```properties
   MINIMAX_API_KEY=your_minimax_key_here
   GOOGLE_WEB_CLIENT_ID=your_google_web_client_id_here
   ```

4. **Sync and build**
   Open in Android Studio → Sync Gradle → Run

> ⚠️ Never commit `local.properties` or `serviceAccountKey.json` to version control.

---

## Project Structure

```
app/
├── auth/          # Firebase Auth — login, register, Google Sign-In
├── data/
│   ├── programme/ # KUCCPS data layer — Room, sync service, repository
│   └── user/      # User profile and shortlist management
├── ai/            # DeepSeek AI interview engine
├── payment/       # M-Pesa Daraja integration
├── models/        # Domain models
├── ui/
│   ├── screens/   # All 16 app screens
│   └── components/# Reusable Compose components
├── di/            # Hilt dependency injection
└── utils/         # Result sealed class, extensions, constants

functions/         # Firebase Cloud Functions (Node.js)
```

---

## Roadmap

- [x] Complete frontend — all screens and design system
- [x] KUCCPS data layer — Firebase Storage → Room offline sync
- [x] Firebase Auth — email/password and Google Sign-In
- [x] MiniMax AI Guide integration
- [x] Subscription screen — Explorer, Scholar, Elite tiers
- [ ] M-Pesa Daraja payment integration
- [ ] Cluster weight calculator engine
- [ ] PDF guidance report generation
- [ ] Push notifications (FCM) — cut-off alerts
- [ ] Consultation booking with calendar integration
- [ ] AI career roadmap (Elite tier)
- [ ] iOS version

---

## Contributing

Contributions are welcome. Please open an issue first to discuss what you'd like to change.

1. Fork the repository
2. Create your branch (`git checkout -b feature/your-feature`)
3. Commit your changes (`git commit -m 'Add your feature'`)
4. Push to the branch (`git push origin feature/your-feature`)
5. Open a Pull Request

---

## License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.

---

## Acknowledgements

- [KUCCPS](https://www.kuccps.ac.ke) — for the official placement data that powers UniGuide
- [MiniMax](https://minimaxi.com) — AI engine
- [Firebase](https://firebase.google.com) — backend infrastructure
- [Safaricom Daraja](https://developer.safaricom.co.ke) — M-Pesa payment API
- All Kenyan students navigating the university placement process 🇰🇪

---

<div align="center">
  <sub>Built with ❤️ for Kenyan students</sub>
</div>
