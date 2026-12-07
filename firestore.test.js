const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write tasks or profiles", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("tasks").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tasks")
      .doc("task_1")
      .set({
        userId: ALICE_UID,
        title: "Unauthorized task",
        assignedFamilyMember: "Me",
        dueDate: "Today",
        status: "PENDING",
        createdAt: new Date(Date.now() - 1000),
      })
  );
});

test("Authenticated owner can create, update, list, and delete ParentalTask matching Kotlin payload", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const taskRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("tasks")
    .doc("task_abc");

  await assertSucceeds(
    taskRef.set({
      userId: ALICE_UID,
      title: "Pick up Mom's prescription",
      assignedFamilyMember: "Alex",
      relatedParent: "Mom",
      dueDate: "Tomorrow",
      status: "PENDING",
      priority: "High",
      notes: "CVS on Oak St",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").get()
  );

  await assertSucceeds(
    taskRef.update({
      status: "COMPLETED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    taskRef.update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject unexpected extra field (e.g. "id" from @DocumentId leakage or ghost fields)
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tasks")
      .doc("task_bad")
      .set({
        id: "task_bad",
        userId: ALICE_UID,
        title: "Ghost ID",
        assignedFamilyMember: "Alex",
        dueDate: "Today",
        status: "PENDING",
        createdAt: created,
      })
  );

  // Reject future client timestamp beyond request.time
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tasks")
      .doc("task_future")
      .set({
        userId: ALICE_UID,
        title: "Future clock skew",
        assignedFamilyMember: "Alex",
        dueDate: "Today",
        status: "PENDING",
        createdAt: new Date(Date.now() + 60000),
      })
  );

  await assertSucceeds(taskRef.delete());
});

test("Authenticated owner can create and update UserCareProfile cleanly", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(
    profileRef.set({
      userId: ALICE_UID,
      familyName: "Miller Family",
      selectedPlan: "Free",
      momCheckedIn: true,
      momOption: "DOING_GOOD",
      momLastUpdated: "May 15 • 9:00 AM",
      dadCheckedIn: false,
      dadLastUpdated: "No check-in yet",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    profileRef.update({
      dadCheckedIn: true,
      dadOption: "PLEASE_CALL_ME",
      dadLastUpdated: "May 15 • 9:05 AM",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Listing root users collection is denied
  await assertFails(aliceDb.collection("users").get());
});

test("Cross-user access to another user's profile or tasks is strictly denied", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    await adminDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      familyName: "Bob Family",
      selectedPlan: "Free",
      createdAt: created,
      updatedAt: created,
    });
    await adminDb
      .collection("users")
      .doc(BOB_UID)
      .collection("tasks")
      .doc("bob_task_1")
      .set({
        userId: BOB_UID,
        title: "Bob Private Task",
        assignedFamilyMember: "Bob",
        dueDate: "Today",
        status: "PENDING",
        createdAt: created,
        updatedAt: created,
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({ familyName: "Hijacked" })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("tasks").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("tasks")
      .doc("bob_task_1")
      .update({ status: "COMPLETED" })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("tasks")
      .doc("bob_task_1")
      .delete()
  );
});
