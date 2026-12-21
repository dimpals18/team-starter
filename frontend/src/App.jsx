
import { useEffect, useState } from "react";

function App() {
  const [message, setMessage] = useState("Loading...");

  useEffect(() => {
    fetch("http://localhost:8080/api/hello")
      .then((response) => response.text())
      .then((data) => setMessage(data))
      .catch((error) => {
        console.error("Error connecting to backend:", error);
        setMessage("Could not connect to backend");
      });
  }, []);

  return (
    <div>
      <h1>Team Starter</h1>
      <p>{message}</p>
    </div>
  );
}
import { useState, useEffect } from 'react';

const API = 'http://localhost:8080/api/v1/applications';

export default function App() {
  const [tab, setTab] = useState('applicant');
  const [form, setForm] = useState({ fullName: '', email: '', mobile: '', cetRollNumber: '', course: 'B.Tech CS' });
  const [app, setApp] = useState(null);
  const [allApps, setAllApps] = useState([]);
  const [file, setFile] = useState(null);
  const [docType, setDocType] = useState('CET_SCORECARD');
  const [reasons, setReasons] = useState({});
  const [msg, setMsg] = useState('');

  const loadAll = async () => {
    const res = await fetch(API);
    if (res.ok) setAllApps(await res.json());
  };

  useEffect(() => {
    if (tab === 'staff') loadAll();
    if (tab === 'applicant' && app) {
      fetch(`${API}/${app.id}`).then(r => r.json()).then(setApp);
    }
  }, [tab]);

  const submitForm = async (e) => {
    e.preventDefault();
    setMsg('');
    const res = await fetch(API, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(form),
    });
    const data = await res.json();
    if (!res.ok) return setMsg(data.message || 'Error submitting');
    setApp(data);
    setMsg('Application submitted! Upload your document below.');
  };

  const uploadDoc = async (e) => {
    e.preventDefault();
    if (!file || file.size > 2 * 1024 * 1024) return setMsg('Select a file under 2 MB');
    const fd = new FormData();
    fd.append('file', file);
    fd.append('documentType', docType);

    const res = await fetch(`${API}/${app.id}/documents`, { method: 'POST', body: fd });
    if (!res.ok) return setMsg('Upload failed');
    const updated = await fetch(`${API}/${app.id}`).then(r => r.json());
    setApp(updated);
    setFile(null);
    setMsg('Document uploaded!');
  };

  const verifyDoc = async (appId, docId, status) => {
    const reason = reasons[docId] || '';
    if (status === 'REJECTED' && !reason.trim()) return alert('Please enter a rejection reason');

    await fetch(`${API}/${appId}/documents/${docId}/verify`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ status, rejectionReason: reason }),
    });
    loadAll();
  };

  return (
    <div style={{ maxWidth: 650, margin: '30px auto', fontFamily: 'sans-serif', padding: 16 }}>
      <div style={{ display: 'flex', gap: 10, marginBottom: 20 }}>
        <button onClick={() => setTab('applicant')}>Applicant Portal</button>
        <button onClick={() => setTab('staff')}>Staff Verification</button>
      </div>

      {msg && <p style={{ padding: 8, background: '#eef', borderRadius: 4 }}>{msg}</p>}

      {tab === 'applicant' ? (
        !app ? (
          <form onSubmit={submitForm} style={{ display: 'grid', gap: 10 }}>
            <h2>Apply Now</h2>
            <input placeholder="Full Name" required onChange={e => setForm({ ...form, fullName: e.target.value })} />
            <input placeholder="Email" type="email" required onChange={e => setForm({ ...form, email: e.target.value })} />
            <input placeholder="Mobile" required onChange={e => setForm({ ...form, mobile: e.target.value })} />
            <input placeholder="CET Roll Number" required onChange={e => setForm({ ...form, cetRollNumber: e.target.value })} />
            <button type="submit">Submit Application</button>
          </form>
        ) : (
          <div>
            <h2>Application #{app.id} — {app.fullName}</h2>
            <form onSubmit={uploadDoc} style={{ display: 'flex', gap: 8, marginBottom: 20 }}>
              <select value={docType} onChange={e => setDocType(e.target.value)}>
                <option value="CET_SCORECARD">CET Scorecard</option>
                <option value="MARKSHEET_12TH">12th Marksheet</option>
              </select>
              <input type="file" accept=".pdf,.jpg,.jpeg,.png" onChange={e => setFile(e.target.files[0])} required />
              <button type="submit">Upload</button>
            </form>

            <h3>Your Documents</h3>
            <ul>
              {(app.documents || []).map(d => (
                <li key={d.id}>
                  {d.documentType} ({d.fileName}) — <b>{d.status}</b>
                  {d.status === 'REJECTED' && <span style={{ color: 'red' }}> — Reason: {d.rejectionReason}</span>}
                </li>
              ))}
            </ul>
          </div>
        )
      ) : (
        <div>
          <h2>Staff Verification</h2>
          {allApps.map(a => (
            <div key={a.id} style={{ border: '1px solid #ccc', padding: 12, marginBottom: 12 }}>
              <b>#{a.id} {a.fullName}</b> (CET: {a.cetRollNumber})
              {(a.documents || []).map(d => (
                <div key={d.id} style={{ marginTop: 8 }}>
                  {d.documentType}: {d.fileName} [<b>{d.status}</b>]
                  <div style={{ display: 'flex', gap: 6, marginTop: 4 }}>
                    <button onClick={() => verifyDoc(a.id, d.id, 'VERIFIED')}>Verify</button>
                    <input
                      placeholder="Rejection reason"
                      value={reasons[d.id] || ''}
                      onChange={e => setReasons({ ...reasons, [d.id]: e.target.value })}
                    />
                    <button onClick={() => verifyDoc(a.id, d.id, 'REJECTED')}>Reject</button>
                  </div>
                </div>
              ))}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

