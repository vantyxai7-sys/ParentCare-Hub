# 💙 ParentCare Hub
### AI-Powered Family Care Coordination Platform

**Because caring should never be limited by distance.**

[![Download Latest APK](https://img.shields.io/badge/Download_APK-v1.0.0-2E7D32?style=for-the-badge&logo=android&logoColor=white)](https://github.com/vantyxai7-sys/ParentCare-Hub/releases/latest/download/ParentCare-Hub-v1.0.0.apk)
[![GitHub Releases](https://img.shields.io/github/v/release/vantyxai7-sys/ParentCare-Hub?include_prereleases&style=for-the-badge&logo=github&label=Releases)](https://github.com/vantyxai7-sys/ParentCare-Hub/releases)
[![Build Android APK](https://img.shields.io/github/actions/workflow/status/vantyxai7-sys/ParentCare-Hub/android-release.yml?style=for-the-badge&logo=githubactions&label=APK_Build)](https://github.com/vantyxai7-sys/ParentCare-Hub/actions)
[![Platform](https://img.shields.io/badge/Platform-Android_24%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/vantyxai7-sys/ParentCare-Hub)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack_Compose-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://github.com/vantyxai7-sys/ParentCare-Hub)

- **📲 Direct APK Download (`v1.0.0`):** [**Download `ParentCare-Hub-v1.0.0.apk`**](https://github.com/vantyxai7-sys/ParentCare-Hub/releases/latest/download/ParentCare-Hub-v1.0.0.apk)
- **📦 All GitHub Releases:** [https://github.com/vantyxai7-sys/ParentCare-Hub/releases/latest](https://github.com/vantyxai7-sys/ParentCare-Hub/releases/latest)
- **🌐 Live Interactive App Preview:** [Open Shared Preview](https://ais-pre-akxstonbqitpf2lhi7tb2o-872173524233.asia-southeast1.run.app)

---

ParentCare Hub is an offline-first, cloud-synchronized Android application built with **Kotlin and Jetpack Compose**, designed to transform how families organize, coordinate, and manage the everyday care of their aging parents.

In today's increasingly connected yet geographically distributed world, family members often live in different cities because of education, employment, or other responsibilities. As a result, coordinating parents' daily needs, medical appointments, healthcare records, and family responsibilities can become complicated.

Important information gets scattered across messaging applications, phone calls, personal notes, and documents. Medical appointments can be overlooked, responsibilities may remain unassigned, and family members may struggle to stay updated about their parents' well-being.

**ParentCare Hub addresses this challenge by bringing essential family caregiving activities into one centralized digital platform.**

It creates a shared care environment where family members can coordinate responsibilities, organize medical information, monitor daily check-ins, manage appointments, and communicate through an integrated AI Care Assistant.

With an offline-first architecture, local data persistence, Firebase-powered synchronization, and AI-driven assistance, ParentCare Hub aims to make family caregiving more organized, accessible, and reliable.

---

## 🌍 The Problem We're Solving

Caring for aging parents is a shared family responsibility, but coordinating that responsibility is not always easy.

Families commonly encounter challenges such as:

- **Geographical Separation:** Children and caregivers may live in different cities, making daily coordination difficult.
- **Scattered Information:** Medical documents, prescriptions, appointments, and care-related notes are stored in different places.
- **Missed Responsibilities:** Important tasks and reminders may be forgotten when there is no centralized coordination system.
- **Limited Visibility:** Family members may not always know whether their parents are doing well or need assistance.
- **Communication Gaps:** Important updates can get lost among regular phone calls and messaging conversations.
- **Internet Dependency:** Many digital applications become difficult to use when connectivity is unavailable.

ParentCare Hub brings these disconnected activities together into a unified family care management experience.

---

## 💡 Our Solution

ParentCare Hub provides a centralized, easy-to-use mobile application that connects parents, children, siblings, and caregivers through a shared care ecosystem.

The platform combines:

1. Family care coordination.
2. Daily parent health check-ins.
3. Medical appointment management.
4. Intelligent AI assistance.
5. Medical document organization.
6. Offline-first local data management.
7. Secure cloud synchronization.

The objective is simple: help families stay informed, organized, and connected while making everyday caregiving easier to coordinate.

---

## 🚀 Core Features

### 1. 🏠 Intelligent Home Care Dashboard

The home dashboard provides a centralized overview of important family care activities.

**Features:**
- At-a-glance check-in status for Mom and Dad.
- Quick-call actions for easier communication.
- Overview of pending care responsibilities.
- Visibility into recent health check-in activity.
- Integrated schedule overview.
- Quick navigation to tasks, appointments, check-ins, and the AI Care Assistant.

The dashboard reduces the need to navigate through multiple screens to understand the current care situation.

### 2. ✅ Family Care Tasks & Responsibility Management

ParentCare Hub allows family members to organize and coordinate everyday responsibilities.

**Task management capabilities:**
- Create tasks with custom titles and descriptions.
- Set due dates.
- Assign tasks to individual family members.
- Associate tasks with Mom, Dad, or both parents.
- Set priority levels:
  - Low
  - Normal
  - High
- Add additional notes.
- Track task completion.
- Filter tasks by All, Pending, Completed, and My Tasks.

A dedicated Quick Task Entry screen (`TaskEntryScreen`) enables users to record responsibilities quickly, including when working offline.

### 3. 🩺 Parent Health Check-In System

The health check-in system provides a simple way for parents to communicate their current status to family members.

Parents can use three accessible status options:

- **I'm Doing Good** — Communicate that everything is okay.
- **Please Call Me** — Request a conversation with family.
- **Need Help** — Indicate that assistance is needed.

**Additional capabilities:**
- Timestamped check-in records.
- Separate records for each parent.
- Locally stored check-in history in the Room database.
- Recent Check-in Logs view with entry management.
- Cloud synchronization support.

The goal is to simplify everyday communication and improve family awareness.

*Note: Check-ins are communication features, not medical monitoring or emergency-response services.*

### 4. 📅 Medical Appointments & Calendar Management

Keep essential healthcare appointments organized in one place.

**Features:**
- Schedule upcoming appointments.
- Maintain a history of past appointments.
- Store doctor or clinic names.
- Record appointment dates and times.
- Save location or clinic details.
- Categorize appointments:
  - Doctor
  - Lab
  - Dental
  - General
- Associate appointments with the relevant parent.
- Add additional appointment notes.
- Update appointment status or remove cancelled visits.

This helps families maintain a more organized overview of their parents' healthcare schedules.

### 5. 🤖 AI Care Assistant

ParentCare Hub integrates an AI Care Assistant to provide intelligent, conversational assistance.

It supports different assistance modes through smart model routing.

**Capabilities include:**
- Fast everyday AI assistance.
- Deeper care-planning conversations.
- Web-search-grounded responses.
- Voice note dictation.
- Speech-to-text input.
- Real-time two-way voice conversations through Gemini Live.
- Context-aware assistance using available family care information.

The AI assistant aims to make interacting with the application more natural and accessible.

**Voice interaction:**
- Record spoken reminders or questions.
- Convert voice input into text.
- Interact through real-time voice sessions.
- Access conversational assistance without relying entirely on typing.

### 6. 📁 Medical Documents Vault

Important family healthcare documents can be catalogued within the application.

**Supported document categories include:**
- Medical prescriptions.
- Laboratory reports.
- Insurance cards.
- Legal references.
- Other important medical documents.

The application uses Android's zero-permission Photo Picker for document selection, avoiding the need for broad storage permissions.

### 7. 👨‍👩‍👧‍👦 Family Circle

The Family Circle provides a centralized way to organize family members and caregivers.

**Features:**
- Manage family member information.
- Support family roles such as:
  - Mother
  - Father
  - Sister
  - Brother
  - Caregiver
- Store associated city information.
- One-tap phone call shortcuts.
- SMS communication shortcuts.

It provides a foundation for coordinating care among family members regardless of their location.

### 8. ☁️ Offline-First Architecture & Cloud Synchronization

One of the core technical principles behind ParentCare Hub is offline-first functionality.

Essential care information remains accessible even when the device has no internet connection.

**Local storage:**
- AndroidX Room Database (`ParentCareDatabase`).
- SQLite-based persistent storage.
- Local task records (`parental_tasks`).
- Appointment records (`appointments`).
- Health check-in history (`health_checkin_logs`).

**Cloud synchronization:**
- Google Sign-In via Jetpack Credential Manager.
- Firebase Authentication.
- Cloud Firestore.
- Offline-to-online data reconciliation.
- Synchronization of supported care information across devices.

Tasks created offline can be uploaded to Firestore after authentication and linked to their corresponding cloud document IDs.

This approach combines local reliability with cloud-based accessibility.

---

## 🏗️ Technical Architecture

ParentCare Hub follows the Model-View-ViewModel (MVVM) architecture with a Repository pattern.

### Application Architecture

- **Presentation Layer:** Jetpack Compose screens and Material Design 3 components.
- **ViewModel Layer:** `ParentCareViewModel` manages application state and UI-related logic.
- **Repository Layer:** Abstracts access to local Room DAOs (`TaskRepository`, `AppointmentRepository`, `HealthCheckInRepository`, `ParentCareLocalRepository`) and remote Firestore data sources (`FirestoreTaskRepository`).
- **Local Data Layer:** Room Database (`ParentCareDatabase`) with unified `ParentCareDao` and entity-specific DAOs (`ParentalTaskDao`, `AppointmentDao`, `HealthCheckInDao`) provides persistent offline storage.
- **Cloud Data Layer:** Firebase Authentication and Cloud Firestore support account-based access and synchronization.
- **AI Layer:** Firebase AI Logic powers AI assistance and voice-related experiences.

### Local Database Design

The application uses `ParentCareDatabase` (Version 4) with three primary offline data tables:

| Table | Entity | Primary Columns | Purpose |
|---|---|---|---|
| `parental_tasks` | `ParentalTaskEntity` | `id`, `title`, `due_date`, `status`, `assigned_family_member`, `related_parent`, `priority`, `notes`, `created_at`, `remote_id` | Stores family care tasks and assignments |
| `appointments` | `AppointmentEntity` | `id`, `title`, `doctor_or_clinic`, `date_time_display`, `location`, `appointment_type`, `related_parent`, `notes`, `is_past`, `created_at`, `remote_id` | Stores medical appointment information |
| `health_checkin_logs` | `HealthCheckInEntity` | `id`, `parent_name`, `status_option`, `status_label`, `timestamp_display`, `notes`, `recorded_at`, `synced_to_cloud` | Stores timestamped parent check-ins |

The database also uses a non-destructive migration strategy through `MIGRATION_3_4`.

### Cloud Security

The Firebase implementation includes Firestore security rules (`firestore.rules`) designed around:

- User-specific data access.
- Owner-only read/write permissions.
- Schema validation.
- Field-length restrictions.
- Authentication-based access control.

Firebase App Check is also integrated into the AI infrastructure.

---

## 🛠️ Technology Stack

| Technology | Implementation |
|---|---|
| Programming Language | Kotlin |
| UI Framework | Jetpack Compose |
| Design System | Material Design 3 |
| Typography | Plus Jakarta Sans & Inter (Bundled Google Fonts) |
| Architecture | MVVM + Repository Pattern |
| Asynchronous Programming | Kotlin Coroutines |
| State Management | StateFlow |
| Local Database | AndroidX Room / SQLite |
| Cloud Database | Firebase Cloud Firestore |
| Authentication | Firebase Auth + Google Credential Manager |
| AI Integration | Firebase AI Logic |
| AI Voice Experience | Gemini Live |
| Security | Firestore Security Rules + Firebase App Check |
| Database Code Generation | KSP |
| Unit Testing | JUnit 4 |
| Android Testing | Robolectric + Compose UI Test Rules |

---

## 🔐 Privacy & Data Control

Privacy and user control are important parts of the ParentCare Hub experience.

The application includes:

- An in-app Privacy Policy screen (`PrivacyPolicyScreen`).
- Access to privacy information before and after login.
- User-specific cloud data access controls.
- Android Photo Picker for document selection.
- A Reset Personal Data option.
- Atomic multi-table ability to clear local tasks, appointments, health check-in logs, and personal preferences.

The application uses a combination of local data management and Firebase security controls to support responsible data handling.

---

## ⚙️ Getting Started

### Prerequisites

To build and run ParentCare Hub, you need:

- Android Studio Ladybug or newer.
- JDK 17 or newer.
- Android SDK 36.
- A configured Firebase project.
- Google Sign-In authentication enabled.
- Cloud Firestore configured.
- Firebase AI Logic configured.

**Minimum Android SDK:** 24  
**Target Android SDK:** 36

### Installation

Clone the repository:

```bash
git clone https://github.com/vantyxai7-sys/ParentCare-Hub.git
```

Navigate into the project directory:

```bash
cd ParentCare-Hub
```

Open the project in Android Studio and configure your Firebase project.

Add the required Firebase configuration file:

```text
app/google-services.json
```

Sync Gradle and build the application.

### Build Commands

Build the debug APK:

```bash
gradle :app:assembleDebug
```

Compile unit test sources:

```bash
gradle :app:compileDebugUnitTestKotlin
```

Run local JVM and Robolectric tests:

```bash
gradle :app:testDebugUnitTest
```

---

## 🎯 Project Vision

ParentCare Hub is built around a simple idea: technology should help families care for one another, not make caregiving more complicated.

By bringing together AI assistance, family collaboration, healthcare organization, and offline-first mobile technology, the project explores how modern Android development can address a meaningful social challenge.

The long-term vision is to create a more connected family caregiving experience where essential information is organized, responsibilities are shared, and family members can remain informed even when they are physically apart.

## 🌱 Future Development Possibilities

Potential areas for future development include:

- More advanced family collaboration workflows.
- Configurable medication and appointment reminders.
- Additional accessibility and multilingual support.
- Improved caregiver coordination.
- More detailed family care activity summaries.
- Expanded AI-powered assistance.
- Enhanced emergency contact workflows.

These are potential future enhancements, not claims of currently implemented functionality.

---

## ❤️ Our Mission

We believe that distance should not prevent families from caring for their loved ones.

ParentCare Hub brings technology and compassion together to make family caregiving more organized, accessible, and connected.

**ParentCare Hub — Care Beyond Distance. Family Beyond Boundaries.**

---

**Project:** ParentCare Hub  
**Platform:** Android  
**Primary Language:** Kotlin  
**Architecture:** MVVM  
**Repository:** https://github.com/vantyxai7-sys/ParentCare-Hub
