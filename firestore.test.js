const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_iconcraft_1";
const BOB_UID = "bob_iconcraft_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validCustomizationPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    packageName: "com.example.camera",
    customLabel: "Neon Cam",
    packId: "neon",
    sourceType: "glyph",
    glyphId: "camera",
    monogramText: "",
    shapeId: "squircle",
    frameId: "neon_glow",
    bgStartColor: 0xff6c3bff,
    bgEndColor: 0xffff3e8a,
    foregroundTint: 0xffffffff,
    iconScale: 0.78,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validPresetPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    name: "Sunset Cyber",
    packId: "neon",
    shapeId: "hexagon",
    frameId: "neon_glow",
    bgStartColor: 0xff6c3bff,
    bgEndColor: 0xff00c2d1,
    foregroundTint: 0xffffffff,
    iconScale: 0.8,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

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

test("Unauthenticated users cannot read or write customizations or presets", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("appCustomizations").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("appCustomizations")
      .doc("com_example_camera")
      .set(validCustomizationPayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("studioPresets").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("studioPresets")
      .doc("preset_1")
      .set(validPresetPayload(ALICE_UID))
  );
});

test("Owner can create, read, list, partially update, and delete appCustomizations", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("appCustomizations")
    .doc("com_example_camera");

  await assertSucceeds(ref.set(validCustomizationPayload(ALICE_UID)));
  await assertSucceeds(ref.get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("appCustomizations").get()
  );

  // Valid partial update including optional photoBase64
  await assertSucceeds(
    ref.update({
      customLabel: "Gold Lens",
      packId: "gold",
      sourceType: "photo",
      photoBase64: "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk",
      frameId: "gold_trim",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(ref.delete());
});

test("Rejects cross-user reads, writes, updates, and deletes", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("appCustomizations")
      .doc("com_example_camera")
      .set(validCustomizationPayload(BOB_UID));
    await ctx
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("studioPresets")
      .doc("bob_preset")
      .set(validPresetPayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("appCustomizations").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("appCustomizations")
      .doc("com_example_camera")
      .get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("appCustomizations")
      .doc("com_example_camera")
      .update({ customLabel: "Hijacked", updatedAt: new Date(Date.now() - 500) })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("studioPresets")
      .doc("bob_preset")
      .delete()
  );
});

test("Rejects invalid schemas, ghost fields, future timestamps, immutable field edits, and oversized photoBase64", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("appCustomizations");

  // Ghost field / @DocumentId `id` injection
  await assertFails(
    col.doc("com_example_ghost").set(
      validCustomizationPayload(ALICE_UID, { id: "com_example_ghost" })
    )
  );

  // Invalid packId enum
  await assertFails(
    col.doc("com_example_badpack").set(
      validCustomizationPayload(ALICE_UID, { packId: "invalid_pack" })
    )
  );

  // Future timestamp rejected
  await assertFails(
    col.doc("com_example_future").set(
      validCustomizationPayload(ALICE_UID, {
        createdAt: new Date(Date.now() + 60000),
      })
    )
  );

  // Oversized photoBase64 rejected (> 60000 chars)
  await assertFails(
    col.doc("com_example_huge").set(
      validCustomizationPayload(ALICE_UID, {
        photoBase64: "a".repeat(60001),
      })
    )
  );

  // Invalid docId with dots rejected
  await assertFails(
    col.doc("com.example.dotted").set(validCustomizationPayload(ALICE_UID))
  );

  // Immutable field mutation rejected on update
  const validRef = col.doc("com_example_immutable");
  await assertSucceeds(validRef.set(validCustomizationPayload(ALICE_UID)));
  await assertFails(
    validRef.update({
      packageName: "com.other.app",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    validRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Owner can CRUD studioPresets and invalid preset mutations are rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("studioPresets")
    .doc("preset_gold_1");

  await assertSucceeds(ref.set(validPresetPayload(ALICE_UID)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("studioPresets").get()
  );
  await assertSucceeds(
    ref.update({
      name: "Royal Gold 2",
      packId: "gold",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Out-of-bounds iconScale rejected
  await assertFails(
    ref.update({
      iconScale: 2.5,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(ref.delete());
});
