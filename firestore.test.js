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

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

function validBackupPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    encryptedPayload: "FPV1:dGVzdF9lbmNyeXB0ZWRfcGF5bG9hZF92MQ==",
    noteCount: 2,
    passwordCount: 3,
    schemaVersion: 1,
    autoBackup: true,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Unauthenticated user cannot read, list, write, or delete backups", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ref = unauthDb.collection("users").doc(ALICE_UID).collection("vault_backups").doc("latest");
  await assertFails(ref.get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("vault_backups").get());
  await assertFails(ref.set(validBackupPayload(ALICE_UID)));
  await assertFails(ref.delete());
});

test("Owner can create, read, list, partially update, and delete encrypted backup", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("vault_backups");
  const ref = col.doc("latest");

  await assertSucceeds(ref.set(validBackupPayload(ALICE_UID)));
  await assertSucceeds(ref.get());
  await assertSucceeds(col.get());

  await assertSucceeds(
    ref.update({
      encryptedPayload: "FPV1:dXBkYXRlZF9lbmNyeXB0ZWRfcGF5bG9hZF92Mg==",
      noteCount: 4,
      passwordCount: 5,
      schemaVersion: 1,
      autoBackup: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(ref.delete());
});

test("Cross-user access is strictly denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("vault_backups")
      .doc("latest")
      .set(validBackupPayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobRef = aliceDb.collection("users").doc(BOB_UID).collection("vault_backups").doc("latest");
  await assertFails(bobRef.get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("vault_backups").get());
  await assertFails(bobRef.set(validBackupPayload(ALICE_UID)));
  await assertFails(bobRef.delete());
});

test("Rejects extra ghost fields, @DocumentId id field, immutable mutation, future timestamp, and spoofed userId", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("vault_backups");

  // Extra ghost field on create
  await assertFails(col.doc("latest").set(validBackupPayload(ALICE_UID, { isVerified: true })));
  // Redundant id field forbidden
  await assertFails(col.doc("latest").set(validBackupPayload(ALICE_UID, { id: "latest" })));
  // Spoofed userId
  await assertFails(col.doc("latest").set(validBackupPayload(BOB_UID)));
  // Future timestamp
  await assertFails(col.doc("latest").set(validBackupPayload(ALICE_UID, { updatedAt: new Date(Date.now() + 60000) })));
  // Too-short payload
  await assertFails(col.doc("latest").set(validBackupPayload(ALICE_UID, { encryptedPayload: "bad" })));

  // Create valid doc first, then verify immutable fields cannot change
  await assertSucceeds(col.doc("latest").set(validBackupPayload(ALICE_UID)));
  await assertFails(
    col.doc("latest").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    col.doc("latest").update({
      userId: BOB_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
