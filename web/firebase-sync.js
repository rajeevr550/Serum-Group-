import { initializeApp } from 'https://www.gstatic.com/firebasejs/11.6.0/firebase-app.js';
import {
  getAuth,
  getRedirectResult,
  GoogleAuthProvider,
  onAuthStateChanged,
  signInWithPopup,
  signInWithRedirect,
  signOut
} from 'https://www.gstatic.com/firebasejs/11.6.0/firebase-auth.js';
import {
  arrayUnion,
  collection,
  deleteDoc,
  doc,
  getDoc,
  getFirestore,
  onSnapshot,
  query,
  serverTimestamp,
  setDoc,
  updateDoc,
  where
} from 'https://www.gstatic.com/firebasejs/11.6.0/firebase-firestore.js';
import {
  activePanelsFor,
  countAbnormalFlags,
  ddMMyyyyToIso,
  normalizeDoctorName
} from './catalog.js?v=20261211j';

// Public Firebase client config matching app/google-services.json & firebase_applet_config.xml
// All reads and writes are protected server-side by firestore.rules.
const FIREBASE_CONFIG = {
  apiKey: 'AIzaSyBauNY3T6YVOMLyYJt-FXIp0TT8tykT8g0',
  authDomain: 'gen-lang-client-0835277685.firebaseapp.com',
  projectId: 'gen-lang-client-0835277685',
  storageBucket: 'gen-lang-client-0835277685.firebasestorage.app',
  messagingSenderId: '776414281407',
  appId: '1:776414281407:android:6d7e0b6119b841e971100a'
};

const FIRESTORE_DATABASE_ID = 'ai-studio-android-cbclabpd-5fce0ad9-91c7-4d1e-b68a-1c0a33dda3e1';

const app = initializeApp(FIREBASE_CONFIG);
export const auth = getAuth(app);
export const db = getFirestore(app, FIRESTORE_DATABASE_ID);

export function sanitizeLabCode(raw) {
  return (raw || '').trim().toUpperCase().replace(/[^A-Z0-9_-]/g, '').slice(0, 64);
}

function personalLabCode(uid) {
  const safe = (uid || '').replace(/[^a-zA-Z0-9]/g, '').toUpperCase();
  return `LAB-${(safe.slice(0, 6) || '000001')}`;
}

export function subscribeAuth(callback) {
  return onAuthStateChanged(auth, callback);
}

export async function checkRedirectSignInError() {
  try {
    await getRedirectResult(auth);
    return null;
  } catch (err) {
    return err;
  }
}

export async function signInWithGoogle() {
  const provider = new GoogleAuthProvider();
  provider.setCustomParameters({ prompt: 'select_account' });
  try {
    return await signInWithPopup(auth, provider);
  } catch (err) {
    if (err?.code === 'auth/popup-blocked' || err?.code === 'auth/operation-not-supported-in-this-environment') {
      return await signInWithRedirect(auth, provider);
    }
    throw err;
  }
}

export async function signOutAccount() {
  await signOut(auth);
}

export async function ensureWorkspaceReady(user, defaultLabName = 'SERUM GROUP') {
  const uid = user.uid;
  const safeName = (user.displayName || '').trim().slice(0, 120);
  const safeLabName = (defaultLabName || 'SERUM GROUP').trim().slice(0, 120) || 'SERUM GROUP';

  const userRef = doc(db, 'users', uid);
  const userSnap = await getDoc(userRef);
  let activeLabId = userSnap.exists() ? (userSnap.data().activeLabId || '') : '';
  if (!activeLabId) activeLabId = personalLabCode(uid);

  const labDoc = await ensureLabExists(uid, activeLabId, safeLabName);
  activeLabId = labDoc.id;

  if (!userSnap.exists()) {
    await setDoc(userRef, {
      userId: uid,
      displayName: safeName,
      activeLabId,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });
  } else if (userSnap.data().activeLabId !== activeLabId) {
    await updateDoc(userRef, {
      activeLabId,
      displayName: safeName,
      updatedAt: serverTimestamp()
    });
  }
  return labDoc;
}

async function ensureLabExists(uid, preferredLabId, defaultLabName) {
  const candidateId = sanitizeLabCode(preferredLabId) || personalLabCode(uid);
  try {
    const snap = await getDoc(doc(db, 'labs', candidateId));
    if (snap.exists() && (snap.data().memberUids || []).includes(uid)) {
      return { id: snap.id, ...snap.data() };
    }
  } catch (_) { /* Not a member or doesn't exist yet */ }

  const personalId = personalLabCode(uid);
  try {
    const snap = await getDoc(doc(db, 'labs', personalId));
    if (snap.exists() && (snap.data().memberUids || []).includes(uid)) {
      return { id: snap.id, ...snap.data() };
    }
  } catch (_) { /* Create below */ }

  const finalId = personalId === candidateId ? personalId : `LAB-${uid.slice(0, 10)}`;
  const payload = {
    ownerId: uid,
    labName: defaultLabName,
    memberUids: [uid],
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  };
  await setDoc(doc(db, 'labs', finalId), payload);
  return { id: finalId, ownerId: uid, labName: defaultLabName, memberUids: [uid] };
}

export function subscribeUserLabs(uid, onData, onErr) {
  const q = query(collection(db, 'labs'), where('memberUids', 'array-contains', uid));
  return onSnapshot(
    q,
    snap => onData(snap.docs.map(d => ({ id: d.id, ...d.data() }))),
    err => onErr && onErr(err)
  );
}

export function subscribeUserWorkspace(uid, onData, onErr) {
  return onSnapshot(
    doc(db, 'users', uid),
    snap => onData(snap.exists() ? snap.data() : null),
    err => onErr && onErr(err)
  );
}

export function subscribeLabReports(uid, onData, onErr) {
  const q = query(collection(db, 'lab_reports'), where('memberUids', 'array-contains', uid));
  return onSnapshot(
    q,
    snap => {
      const list = snap.docs.map(d => ({ id: d.id, ...d.data() }));
      list.sort((a, b) => {
        const dateCmp = (b.reportDateIso || '').localeCompare(a.reportDateIso || '');
        if (dateCmp !== 0) return dateCmp;
        const tA = a.createdAt?.toMillis ? a.createdAt.toMillis() : 0;
        const tB = b.createdAt?.toMillis ? b.createdAt.toMillis() : 0;
        return tB - tA;
      });
      onData(list);
    },
    err => onErr && onErr(err)
  );
}

export async function joinLabByCode(uid, displayName, rawCode) {
  const code = sanitizeLabCode(rawCode);
  if (!code || code.length < 4) throw new Error('Valid Lab Sync Code dalein (e.g. LAB-XXXXXX)');
  const labRef = doc(db, 'labs', code);

  // Check if this account is already a member of the requested lab
  let alreadyMember = false;
  try {
    const existingSnap = await getDoc(labRef);
    if (existingSnap.exists() && (existingSnap.data().memberUids || []).includes(uid)) {
      alreadyMember = true;
    }
  } catch (_) {
    // Expected when not yet a member (firestore.rules blocks get before joining)
  }

  if (!alreadyMember) {
    try {
      await updateDoc(labRef, {
        memberUids: arrayUnion(uid),
        updatedAt: serverTimestamp()
      });
    } catch (err) {
      if (err?.code === 'not-found') {
        throw new Error(`Lab Code "${code}" nahi mila. Phone app → Lab Setup me sahi code check karein.`);
      }
      throw new Error(`Lab "${code}" join nahi ho saka: ${err?.message || 'Code check karein'}`);
    }
  }

  const userRef = doc(db, 'users', uid);
  const safeName = (displayName || '').trim().slice(0, 120);
  const userSnap = await getDoc(userRef);
  if (userSnap.exists()) {
    await updateDoc(userRef, {
      activeLabId: code,
      displayName: safeName,
      updatedAt: serverTimestamp()
    });
  } else {
    await setDoc(userRef, {
      userId: uid,
      displayName: safeName,
      activeLabId: code,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });
  }
  return code;
}

export async function switchActiveLab(uid, displayName, labId) {
  const code = sanitizeLabCode(labId);
  await updateDoc(doc(db, 'users', uid), {
    activeLabId: code,
    displayName: (displayName || '').trim().slice(0, 120),
    updatedAt: serverTimestamp()
  });
}

export async function saveSyncedReport(user, lab, input, existingReportId = null) {
  const uid = user.uid;
  const safeLabId = sanitizeLabCode(lab.id);
  const cleanName = (input.patientName || '').trim().slice(0, 120) || 'Unnamed Patient';
  const cleanValues = {};
  let valCount = 0;
  Object.entries(input.values || {}).forEach(([k, v]) => {
    const trimmed = String(v ?? '').trim();
    if (trimmed && valCount < 120) {
      cleanValues[k.slice(0, 40)] = trimmed.slice(0, 120);
      valCount++;
    }
  });
  const members = Array.from(new Set([...(lab.memberUids || []), uid])).slice(0, 10);
  const panels = activePanelsFor(cleanValues).slice(0, 12);
  const abnormalCount = Math.min(200, countAbnormalFlags(cleanValues, input.sex, input.age));
  const reportDateIso = ddMMyyyyToIso(input.reportedOn || input.receivedOn);

  const sharedFields = {
    patientName: cleanName,
    patientNameLower: cleanName.toLowerCase(),
    age: (input.age || '').trim().slice(0, 20),
    sex: (input.sex || 'Male').trim().slice(0, 20) || 'Male',
    referredBy: (input.referredBy || '').trim().slice(0, 120),
    referredByNormalized: normalizeDoctorName(input.referredBy).slice(0, 120),
    patientCode: (input.patientCode || '').trim().slice(0, 60),
    receivedOn: (input.receivedOn || '').trim().slice(0, 20),
    reportedOn: (input.reportedOn || '').trim().slice(0, 20),
    reportDateIso,
    panels,
    values: cleanValues,
    abnormalCount,
    memberUids: members,
    updatedAt: serverTimestamp()
  };

  if (existingReportId) {
    await updateDoc(doc(db, 'lab_reports', existingReportId), sharedFields);
    return existingReportId;
  }

  const newRef = doc(collection(db, 'lab_reports'));
  await setDoc(newRef, {
    ...sharedFields,
    labId: safeLabId,
    createdByUid: uid,
    createdAt: serverTimestamp()
  });
  return newRef.id;
}

export async function deleteSyncedReport(reportId) {
  await deleteDoc(doc(db, 'lab_reports', reportId));
}
