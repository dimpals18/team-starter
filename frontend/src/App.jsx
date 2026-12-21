import { useState } from 'react';

const API = 'http://localhost:8080/api/v1/applications';

function Logo() {
  return (
    <div className="brand">
      <div className="brand-mark" aria-hidden="true">
        <span />
        <span />
        <span />
      </div>
      <span>Admit<span className="brand-accent">Flow</span></span>
    </div>
  );
}

function NavIcon({ type }) {
  if (type === 'applicant') {
    return (
      <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
        <circle cx="12" cy="8" r="3.25" />
        <path d="M5.5 19c.6-3.1 2.8-4.8 6.5-4.8s5.9 1.7 6.5 4.8" />
      </svg>
    );
  }

  return (
    <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
      <path d="M7 3.75h7l4 4V20a.75.75 0 0 1-.75.75h-10.5A.75.75 0 0 1 6 20V4.75A1 1 0 0 1 7 3.75Z" />
      <path d="M14 4v4h4M9 13h6M9 16.5h6" />
    </svg>
  );
}

function StatusPill({ status }) {
  return <span className={`status status-${status?.toLowerCase() || 'pending'}`}>{status || 'PENDING'}</span>;
}

export default function App() {
  const [tab, setTab] = useState('applicant');
  const [form, setForm] = useState({
    fullName: '',
    email: '',
    mobile: '',
    cetRollNumber: '',
    course: 'B.Tech Computer Science',
  });
  const [app, setApp] = useState(null);
  const [allApps, setAllApps] = useState([]);
  const [file, setFile] = useState(null);
  const [docType, setDocType] = useState('CET_SCORECARD');
  const [reasons, setReasons] = useState({});
  const [msg, setMsg] = useState('');
  const [loading, setLoading] = useState(false);
  const [localMode, setLocalMode] = useState(false);

  const loadAll = async () => {
    setLoading(true);
    try {
      const res = await fetch(API);
      if (res.ok) setAllApps(await res.json());
    } finally {
      setLoading(false);
    }
  };

  const submitForm = async (event) => {
    event.preventDefault();
    setMsg('');
    setLoading(true);
    try {
      const res = await fetch(API, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(form),
      });
      const data = await res.json();
      if (!res.ok) {
        setMsg(data.message || 'Unable to submit application');
        return;
      }
      setApp(data);
      setMsg('Application submitted successfully');
    } catch {
      setLocalMode(true);
      const localApplication = {
        id: 'local',
        ...form,
        documents: [],
      };
      setApp(localApplication);
      setAllApps([localApplication]);
      setMsg('Backend unavailable — application saved for this browser session');
    } finally {
      setLoading(false);
    }
  };

  const uploadDocument = async (event) => {
    event.preventDefault();
    if (!file || file.size > 2 * 1024 * 1024) {
      setMsg('Choose a file smaller than 2 MB');
      return;
    }

    if (localMode) {
      const updatedApplication = {
        ...app,
        documents: [
          ...(app.documents || []),
          {
            id: Date.now(),
            documentType: docType,
            fileName: file.name,
            status: 'PENDING',
          },
        ],
      };
      setApp(updatedApplication);
      setAllApps([updatedApplication]);
      setFile(null);
      setMsg('Document recorded for this session. Next, review it in Staff Review.');
      return;
    }

    setLoading(true);
    const body = new FormData();
    body.append('file', file);
    body.append('documentType', docType);

    try {
      const res = await fetch(`${API}/${app.id}/documents`, { method: 'POST', body });
      if (!res.ok) {
        setMsg('Document upload failed');
        return;
      }
      const updated = await fetch(`${API}/${app.id}`).then((response) => response.json());
      setApp(updated);
      setFile(null);
      setMsg('Document uploaded successfully');
    } catch {
      setMsg('The server is unavailable');
    } finally {
      setLoading(false);
    }
  };

  const verifyDoc = async (appId, docId, status) => {
    const reason = reasons[docId] || '';
    if (status === 'REJECTED' && !reason.trim()) {
      setMsg('Add a rejection reason before rejecting');
      return;
    }

    if (localMode) {
      const updateDocuments = (item) => ({
        ...item,
        documents: (item.documents || []).map((doc) =>
          doc.id === docId
            ? { ...doc, status, rejectionReason: status === 'REJECTED' ? reason : null }
            : doc,
        ),
      });
      setAllApps((current) => current.map(updateDocuments));
      setApp((current) => current ? updateDocuments(current) : current);
      return;
    }

    await fetch(`${API}/${appId}/documents/${docId}/verify`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ status, rejectionReason: reason }),
    });
    loadAll();
  };

  const pendingCount = allApps.reduce(
    (count, item) => count + (item.documents || []).filter((doc) => doc.status === 'PENDING').length,
    0,
  );
  const verifiedCount = allApps.reduce(
    (count, item) => count + (item.documents || []).filter((doc) => doc.status === 'VERIFIED').length,
    0,
  );

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <Logo />
        <nav className="nav" aria-label="Primary navigation">
          <button className={tab === 'applicant' ? 'nav-item active' : 'nav-item'} onClick={() => setTab('applicant')}>
            <span className="nav-icon"><NavIcon type="applicant" /></span>
            Applicant portal
          </button>
          <button
            className={tab === 'staff' ? 'nav-item active' : 'nav-item'}
            onClick={() => {
              setTab('staff');
              if (!localMode) loadAll();
            }}
          >
            <span className="nav-icon"><NavIcon type="staff" /></span>
            Staff review
          </button>
        </nav>
        <div className="sidebar-footer">
          <div className="avatar">TS</div>
          <div>
            <strong>Team Starter</strong>
            <span>Admissions workspace</span>
          </div>
        </div>
      </aside>

      <main className="main">
        <header className="topbar">
          <div>
            <span className="eyebrow">Admissions 2026</span>
            <h1>{tab === 'applicant' ? 'Student application' : 'Document review'}</h1>
          </div>
          <div className="topbar-actions">
            <span className="live-dot">{localMode ? 'Demo mode · not saved' : 'System live'}</span>
            <button className="icon-button" aria-label="Notifications">3</button>
          </div>
        </header>

        {msg && (
          <div className="toast" role="status">
            <span>{msg}</span>
            <button onClick={() => setMsg('')} aria-label="Dismiss">&times;</button>
          </div>
        )}

        {tab === 'applicant' ? (
          <div className="content-grid">
            <section className="card application-card">
              {!app ? (
                <>
                  <div className="card-heading">
                    <div>
                      <span className="section-label">Step 1 of 2</span>
                      <h2>Tell us about yourself</h2>
                    </div>
                    <span className="progress-ring">50%</span>
                  </div>
                  <form className="form-grid" onSubmit={submitForm}>
                    <label className="field field-wide">
                      <span>Full name</span>
                      <input
                        required
                        value={form.fullName}
                        placeholder="Enter your full name"
                        onChange={(event) => setForm({ ...form, fullName: event.target.value })}
                      />
                    </label>
                    <label className="field">
                      <span>Email address</span>
                      <input
                        required
                        type="email"
                        value={form.email}
                        placeholder="you@example.com"
                        onChange={(event) => setForm({ ...form, email: event.target.value })}
                      />
                    </label>
                    <label className="field">
                      <span>Mobile number</span>
                      <input
                        required
                        value={form.mobile}
                        placeholder="+91 00000 00000"
                        onChange={(event) => setForm({ ...form, mobile: event.target.value })}
                      />
                    </label>
                    <label className="field">
                      <span>CET roll number</span>
                      <input
                        required
                        value={form.cetRollNumber}
                        placeholder="CET-000000"
                        onChange={(event) => setForm({ ...form, cetRollNumber: event.target.value })}
                      />
                    </label>
                    <label className="field">
                      <span>Preferred course</span>
                      <select value={form.course} onChange={(event) => setForm({ ...form, course: event.target.value })}>
                        <option>B.Tech Computer Science</option>
                        <option>B.Tech Information Technology</option>
                        <option>B.Tech Electronics</option>
                        <option>B.Tech Mechanical</option>
                      </select>
                    </label>
                    <div className="form-actions field-wide">
                      <span className="privacy-note">Your information is securely stored</span>
                      <button className="primary-button" type="submit" disabled={loading}>
                        {loading ? 'Submitting...' : 'Continue'}
                        <span aria-hidden="true">&rarr;</span>
                      </button>
                    </div>
                  </form>
                </>
              ) : (
                <>
                  <div className="card-heading">
                    <div>
                      <span className="section-label">Application #{app.id}</span>
                      <h2>Upload your documents</h2>
                    </div>
                    <StatusPill status="IN REVIEW" />
                  </div>
                  <form className="upload-form" onSubmit={uploadDocument}>
                    <label className="field">
                      <span>Document type</span>
                      <select value={docType} onChange={(event) => setDocType(event.target.value)}>
                        <option value="CET_SCORECARD">CET scorecard</option>
                        <option value="MARKSHEET_12TH">12th marksheet</option>
                      </select>
                    </label>
                    <label className="dropzone">
                      <input type="file" accept=".pdf,.jpg,.jpeg,.png" onChange={(event) => setFile(event.target.files[0])} />
                      <span className="upload-icon">+</span>
                      <strong>{file ? file.name : 'Choose a file'}</strong>
                      <small>PDF, JPG or PNG - max 2 MB</small>
                    </label>
                    {file && (
                      <button className="primary-button" type="submit" disabled={loading}>
                        {loading ? 'Uploading...' : 'Upload document'}
                      </button>
                    )}
                  </form>

                  <div className="document-list">
                    <h3>Uploaded documents</h3>
                    {(app.documents || []).length === 0 ? (
                      <div className="empty-state">No documents uploaded yet</div>
                    ) : (
                      app.documents.map((doc) => (
                        <div className="document-row" key={doc.id}>
                          <div className="file-icon">PDF</div>
                          <div className="document-meta">
                            <strong>{doc.documentType.replaceAll('_', ' ')}</strong>
                            <span>{doc.fileName}</span>
                            {doc.rejectionReason && <span className="rejection-note">Reason: {doc.rejectionReason}</span>}
                          </div>
                          <StatusPill status={doc.status} />
                        </div>
                      ))
                    )}
                  </div>
                </>
              )}
            </section>

            <aside className="side-stack">
              <section className="info-card progress-card">
                <span className="section-label">Application progress</span>
                <div className="progress-track"><span style={{ width: app ? '100%' : '50%' }} /></div>
                <div className="progress-steps">
                  <div className="progress-step complete"><span>1</span><strong>Personal details</strong></div>
                  <div className={app ? 'progress-step complete' : 'progress-step'}><span>2</span><strong>Documents</strong></div>
                  <div className="progress-step"><span>3</span><strong>Review</strong></div>
                </div>
              </section>
              <section className="info-card help-card">
                <span className="section-label">Need help?</span>
                <h3>Admissions support</h3>
                <p>Our team is available Monday to Friday, 9 AM to 5 PM.</p>
                <button>Contact support</button>
              </section>
            </aside>
          </div>
        ) : (
          <div className="staff-content">
            <div className="metric-grid">
              <section className="metric-card">
                <span>Total applications</span>
                <strong>{allApps.length}</strong>
                <small>All submitted applicants</small>
              </section>
              <section className="metric-card">
                <span>Pending review</span>
                <strong>{pendingCount}</strong>
                <small>Documents awaiting action</small>
              </section>
              <section className="metric-card">
                <span>Verified documents</span>
                <strong>{verifiedCount}</strong>
                <small>Successfully approved</small>
              </section>
            </div>

            <section className="card review-card">
              <div className="card-heading">
                <div>
                  <span className="section-label">Verification queue</span>
                  <h2>Applications</h2>
                </div>
                <button className="secondary-button" onClick={loadAll} disabled={loading}>Refresh</button>
              </div>

              {loading ? (
                <div className="empty-state">Loading applications...</div>
              ) : allApps.length === 0 ? (
                <div className="empty-state">
                  <strong>No applications yet</strong>
                  <span>New submissions will appear here.</span>
                </div>
              ) : (
                <div className="application-list">
                  {allApps.map((item) => (
                    <article className="application-item" key={item.id}>
                      <div className="applicant-summary">
                        <div className="applicant-avatar">{(item.fullName || item.fullname || 'A').charAt(0)}</div>
                        <div>
                          <strong>{item.fullName || item.fullname || 'Applicant'}</strong>
                          <span>Application #{item.id} - {item.cetRollNumber}</span>
                        </div>
                      </div>
                      <div className="review-documents">
                        {(item.documents || []).length === 0 ? (
                          <span className="muted">No documents submitted</span>
                        ) : (
                          item.documents.map((doc) => (
                            <div className="review-document" key={doc.id}>
                              <div className="document-meta">
                                <strong>{doc.documentType.replaceAll('_', ' ')}</strong>
                                <span>{doc.fileName}</span>
                              </div>
                              <StatusPill status={doc.status} />
                              {doc.status === 'PENDING' && (
                                <div className="review-actions">
                                  <input
                                    placeholder="Reason if rejected"
                                    value={reasons[doc.id] || ''}
                                    onChange={(event) => setReasons({ ...reasons, [doc.id]: event.target.value })}
                                  />
                                  <button className="reject-button" onClick={() => verifyDoc(item.id, doc.id, 'REJECTED')}>Reject</button>
                                  <button className="verify-button" onClick={() => verifyDoc(item.id, doc.id, 'VERIFIED')}>Verify</button>
                                </div>
                              )}
                            </div>
                          ))
                        )}
                      </div>
                    </article>
                  ))}
                </div>
              )}
            </section>
          </div>
        )}
      </main>
    </div>
  );
}
