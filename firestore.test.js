const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_1_UID = "admin_kyn_001";
const ADMIN_1_EMAIL = "kynlocalguide@gmail.com";
const ADMIN_2_UID = "admin_pon_002";
const ADMIN_2_EMAIL = "pon1npck@gmail.com";
const USER_UID = "traveler_bob_456";
const OTHER_USER_UID = "traveler_alice_789";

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

function primaryAdminContext() {
  return testEnv.authenticatedContext(ADMIN_1_UID, {
    email: ADMIN_1_EMAIL,
    email_verified: true,
  });
}

function secondAdminContext() {
  return testEnv.authenticatedContext(ADMIN_2_UID, {
    email: ADMIN_2_EMAIL,
    email_verified: true,
  });
}

function unverifiedAdminEmailContext(email = ADMIN_2_EMAIL) {
  return testEnv.authenticatedContext("spoof_unverified", {
    email,
    email_verified: false,
  });
}

function regularUserContext(uid = USER_UID) {
  return testEnv.authenticatedContext(uid, {
    email: `${uid}@example.com`,
    email_verified: true,
  });
}

test("Guests (unauthenticated) and signed-in regular users can read public places & overrides in real time, but cannot write or read /admins", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("shared_places").doc("public_pier").set({
      name: "Manoh Pier",
      category: "Pier",
      visibility: "public",
      updatedByUid: ADMIN_1_UID,
      createdAt: created,
      updatedAt: created,
    });
    await ctx.firestore().collection("shared_place_overrides").doc("place_0_manoh_pier").set({
      name: "Manoh Main Pier",
      category: "Pier",
      visibility: "public",
      updatedByUid: ADMIN_2_UID,
      createdAt: created,
      updatedAt: created,
    });
  });

  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const userDb = regularUserContext().firestore();
  const ts = new Date(Date.now() - 2000);

  // Guests and signed-in users can read & query public catalog
  await assertSucceeds(
    unauthDb.collection("shared_places").where("visibility", "==", "public").get()
  );
  await assertSucceeds(unauthDb.collection("shared_places").doc("public_pier").get());
  await assertSucceeds(
    unauthDb.collection("shared_place_overrides").where("visibility", "==", "public").get()
  );
  await assertSucceeds(
    userDb.collection("shared_places").where("visibility", "==", "public").get()
  );

  // Unfiltered queries still fail cleanly
  await assertFails(unauthDb.collection("shared_places").get());

  // Guests cannot read /admins or write anywhere
  await assertFails(unauthDb.collection("admins").doc(USER_UID).get());
  await assertFails(
    unauthDb.collection("shared_places").doc("place_unauth").set({
      name: "Hidden Beach",
      category: "Islands",
      visibility: "public",
      updatedByUid: ADMIN_1_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    unauthDb.collection("shared_places").doc("public_pier").delete()
  );
});

test("Both admins (kynlocalguide@gmail.com and pon1npck@gmail.com) can create, update, and delete with URL or uploaded data:image photos up to 5", async () => {
  const admin1Db = primaryAdminContext().firestore();
  const admin2Db = secondAdminContext().firestore();
  const guestDb = testEnv.unauthenticatedContext().firestore();
  const created = new Date(Date.now() - 10000);

  const sampleDataUri = "data:image/jpeg;base64,/9j/4AAQSkZJRgABAQAAAQABAAD/2wBDAAgGBgcGBQgHBwcJCQgKDBQNDAsLDBkSEw8UHRof";
  const mixedPhotos = [
    sampleDataUri,
    "https://example.com/2.jpg",
    "https://example.com/3.jpg",
    sampleDataUri,
    "https://example.com/5.jpg",
  ];

  // Admin 2 (pon1npck@gmail.com) creates a shared place with mixed uploaded file data URI + URL links
  await assertSucceeds(
    admin2Db.collection("shared_places").doc("shared_ao_kian").set({
      name: "Ao Kian Viewpoint",
      nameThai: "จุดชมวิวอ่าวเคียน",
      category: "Viewpoint",
      description: "Panoramic sunrise spot over Phang Nga Bay",
      latitude: 8.1512,
      longitude: 98.6123,
      primaryImageUrl: "",
      imageUrls: mixedPhotos,
      contactNo: "081-234-5678",
      socialMediaUrl: "https://example.com",
      visibility: "public",
      updatedByUid: ADMIN_2_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Guest immediately sees it
  await assertSucceeds(guestDb.collection("shared_places").doc("shared_ao_kian").get());

  // Admin 1 updates the same place
  await assertSucceeds(
    admin1Db.collection("shared_places").doc("shared_ao_kian").update({
      name: "Ao Kian Sunrise",
      updatedByUid: ADMIN_1_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Admin 2 creates and Admin 1 updates a bundled place override
  await assertSucceeds(
    admin2Db.collection("shared_place_overrides").doc("place_0_manoh_pier").set({
      name: "Manoh Pier Updated",
      nameThai: "ท่าเรือมาเนาะห์",
      category: "Pier",
      description: "Updated pier schedule and ferry details",
      latitude: 8.0936,
      longitude: 98.5871,
      primaryImageUrl: "",
      imageUrls: [sampleDataUri],
      contactNo: "",
      socialMediaUrl: "",
      visibility: "public",
      updatedByUid: ADMIN_2_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    admin1Db.collection("shared_place_overrides").doc("place_0_manoh_pier").update({
      name: "Manoh Main Pier",
      updatedByUid: ADMIN_1_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Admin 2 deletes shared place
  await assertSucceeds(admin2Db.collection("shared_places").doc("shared_ao_kian").delete());
});

test("Rejects regular user writes, unverified admin spoofing, self-escalation, >5 photos, huge image strings, @DocumentId id field, and createdAt tampering", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("shared_places").doc("existing_place").set({
      name: "Tha Khao Pier",
      category: "Pier",
      visibility: "public",
      updatedByUid: ADMIN_1_UID,
      createdAt: created,
      updatedAt: created,
    });
  });

  const userDb = regularUserContext().firestore();
  const unverifiedDb = unverifiedAdminEmailContext(ADMIN_2_EMAIL).firestore();
  const admin2Db = secondAdminContext().firestore();

  // Regular user cannot create, update, or delete shared places or overrides
  await assertFails(
    userDb.collection("shared_places").doc("user_try").set({
      name: "Unauthorized Spot",
      category: "Pier",
      visibility: "public",
      updatedByUid: USER_UID,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    userDb.collection("shared_places").doc("existing_place").update({
      name: "Hijacked",
      updatedByUid: USER_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(userDb.collection("shared_places").doc("existing_place").delete());

  // Unverified admin email cannot write
  await assertFails(
    unverifiedDb.collection("shared_places").doc("unverified_try").set({
      name: "Spoofed Admin",
      category: "Pier",
      visibility: "public",
      updatedByUid: "spoof_unverified",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Regular user cannot self-escalate in /admins or read another user's admin doc
  await assertFails(
    userDb.collection("admins").doc(USER_UID).set({
      email: "bob@example.com",
      grantedByUid: USER_UID,
      createdAt: created,
    })
  );
  await assertFails(userDb.collection("admins").doc(OTHER_USER_UID).get());

  // Reject > 5 imageUrls and invalid non-image giant data strings
  await assertFails(
    admin2Db.collection("shared_places").doc("too_many_photos").set({
      name: "Too Many Photos",
      category: "Pier",
      imageUrls: [
        "https://example.com/1.jpg",
        "https://example.com/2.jpg",
        "https://example.com/3.jpg",
        "https://example.com/4.jpg",
        "https://example.com/5.jpg",
        "https://example.com/6.jpg",
      ],
      visibility: "public",
      updatedByUid: ADMIN_2_UID,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    admin2Db.collection("shared_places").doc("bad_data_uri").set({
      name: "Bad Data URI",
      category: "Pier",
      imageUrls: ["data:text/html;base64," + "A".repeat(1200)],
      visibility: "public",
      updatedByUid: ADMIN_2_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject @DocumentId `id` field and createdAt tampering
  await assertFails(
    admin2Db.collection("shared_places").doc("with_id").set({
      id: "with_id",
      name: "Has ID Field",
      category: "Pier",
      visibility: "public",
      updatedByUid: ADMIN_2_UID,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    admin2Db.collection("shared_places").doc("existing_place").update({
      createdAt: new Date(Date.now() - 500),
      updatedByUid: ADMIN_2_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
