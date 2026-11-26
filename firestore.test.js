const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const REP_UID = "rep_alice_123";
const COMPANY_UID = "company_bob_456";
const OTHER_UID = "other_carol_789";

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

function repPayload(uid = REP_UID, pastMs = 5000) {
  const ts = new Date(Date.now() - pastMs);
  return {
    ownerUid: uid,
    fullName: "Carlos Mendes Representações",
    bio: "Especialista em expansão B2B nos canais farma e alimentar no Sudeste.",
    segments: ["Saúde", "Alimentos"],
    region: "São Paulo - Capital e Interior",
    whatsapp: "+55 11 99999-1234",
    available: true,
    published: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function brandPayload(repId = REP_UID, pastMs = 5000) {
  const ts = new Date(Date.now() - pastMs);
  return {
    ownerUid: repId,
    representativeId: repId,
    brandName: "VitaLab Nutracêuticos",
    segment: "Saúde",
    published: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function docPayload(repId = REP_UID, pastMs = 5000) {
  const ts = new Date(Date.now() - pastMs);
  return {
    ownerUid: repId,
    representativeId: repId,
    docName: "Registro CORE-SP 2026",
    docType: "CORE",
    docUrl: "https://exemplo.com/core-sp.pdf",
    published: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function visitPayload(repId = REP_UID, requesterUid = COMPANY_UID, pastMs = 5000) {
  const ts = new Date(Date.now() - pastMs);
  return {
    representativeId: repId,
    representativeOwnerUid: repId,
    representativeName: "Carlos Mendes Representações",
    requesterUid,
    companyName: "Grupo Horizonte Industrial",
    companyTaxId: "12.345.678/0001-90",
    requesterName: "Mariana Costa",
    requesterRole: "Gerente Comercial",
    requesterEmail: "mariana@horizonte.com.br",
    requesterPhone: "+55 11 98888-4321",
    visitType: "presencial",
    preferredDate: "28/11/2026",
    preferredTime: "14:30",
    meetingLocation: "Av. Paulista, 1000 - São Paulo/SP",
    objective: "Apresentação de linha industrial e negociação de representação regional.",
    status: "pending",
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("representatives").where("published", "==", true).get());
  await assertFails(unauth.collection("representatives").doc(REP_UID).set(repPayload()));
  await assertFails(unauth.collection("visit_requests").where("requesterUid", "==", COMPANY_UID).get());
});

test("Representative: owner can create, update availability/profile, and discovery query works", async () => {
  const repDb = testEnv.authenticatedContext(REP_UID).firestore();
  const companyDb = testEnv.authenticatedContext(COMPANY_UID).firestore();

  await assertSucceeds(repDb.collection("representatives").doc(REP_UID).set(repPayload()));

  // Partial update: toggle availability
  await assertSucceeds(
    repDb.collection("representatives").doc(REP_UID).update({
      available: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / shadow update and immutable createdAt overwrite
  await assertFails(
    repDb.collection("representatives").doc(REP_UID).update({
      isVerified: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    repDb.collection("representatives").doc(REP_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject another user modifying REP_UID's profile
  await assertFails(
    companyDb.collection("representatives").doc(REP_UID).update({
      available: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Filtered discovery query succeeds; unfiltered query fails
  await assertSucceeds(
    companyDb.collection("representatives").where("published", "==", true).get()
  );
  await assertFails(companyDb.collection("representatives").get());
});

test("Brands and Documents subcollections: owner write & published read", async () => {
  const repDb = testEnv.authenticatedContext(REP_UID).firestore();
  const companyDb = testEnv.authenticatedContext(COMPANY_UID).firestore();

  await assertSucceeds(repDb.collection("representatives").doc(REP_UID).set(repPayload()));

  await assertSucceeds(
    repDb.collection("representatives").doc(REP_UID).collection("brands").doc("brand_1").set(brandPayload())
  );
  await assertSucceeds(
    repDb.collection("representatives").doc(REP_UID).collection("documents").doc("doc_1").set(docPayload())
  );

  // Company cannot write into representative's brands/documents
  await assertFails(
    companyDb.collection("representatives").doc(REP_UID).collection("brands").doc("brand_hack").set(brandPayload())
  );
  await assertFails(
    companyDb.collection("representatives").doc(REP_UID).collection("documents").doc("doc_hack").set(docPayload())
  );

  // Company can list published brands/documents
  await assertSucceeds(
    companyDb.collection("representatives").doc(REP_UID).collection("brands").where("published", "==", true).get()
  );
  await assertSucceeds(
    companyDb.collection("representatives").doc(REP_UID).collection("documents").where("published", "==", true).get()
  );
});

test("VisitRequests: creation, multi-party privacy, status transitions, and terminal state lock", async () => {
  const repDb = testEnv.authenticatedContext(REP_UID).firestore();
  const companyDb = testEnv.authenticatedContext(COMPANY_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();

  await assertSucceeds(repDb.collection("representatives").doc(REP_UID).set(repPayload()));

  // Cannot create pre-accepted visit request
  const invalidPreAccepted = { ...visitPayload(), status: "accepted" };
  await assertFails(companyDb.collection("visit_requests").doc("req_bad").set(invalidPreAccepted));

  // Cannot spoof representativeOwnerUid
  const spoofedRepOwner = { ...visitPayload(), representativeOwnerUid: COMPANY_UID };
  await assertFails(companyDb.collection("visit_requests").doc("req_spoof").set(spoofedRepOwner));

  // Valid create by company
  await assertSucceeds(companyDb.collection("visit_requests").doc("req_1").set(visitPayload()));

  // Third party cannot read or list
  await assertFails(otherDb.collection("visit_requests").doc("req_1").get());
  await assertFails(otherDb.collection("visit_requests").get());

  // Company & Representative queries succeed
  await assertSucceeds(
    companyDb.collection("visit_requests").where("requesterUid", "==", COMPANY_UID).get()
  );
  await assertSucceeds(
    repDb.collection("visit_requests").where("representativeOwnerUid", "==", REP_UID).get()
  );

  // Company cannot accept its own request
  await assertFails(
    companyDb.collection("visit_requests").doc("req_1").update({
      status: "accepted",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Representative accepts -> then completes
  await assertSucceeds(
    repDb.collection("visit_requests").doc("req_1").update({
      status: "accepted",
      responseNote: "Confirmado para 14:30!",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertSucceeds(
    repDb.collection("visit_requests").doc("req_1").update({
      status: "completed",
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Terminal state lock: cannot update after completed
  await assertFails(
    repDb.collection("visit_requests").doc("req_1").update({
      status: "declined",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});
