import { useState } from 'react';
import { FileText, UploadCloud, Sparkles, CheckCircle2, AlertCircle, Target, Code2 } from 'lucide-react';

export default function App() {
  const [file, setFile] = useState(null);
  const [jd, setJd] = useState('');
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  async function submit(e) {
    e.preventDefault(); setError(''); setResult(null);
    if (!file) { setError('Choose a PDF or DOCX resume first.'); return; }
    const data = new FormData(); data.append('resume', file); data.append('jobDescription', jd);
    setLoading(true);
    try {
      const response = await fetch('/api/analyses', { method: 'POST', body: data });
      if (!response.ok) throw new Error(await response.text());
      setResult(await response.json());
    } catch (err) { setError(err.message || 'Unable to analyze resume. Check that the backend is running.'); }
    finally { setLoading(false); }
  }

  const suggestions = result?.suggestions?.split('\n').filter(Boolean) || [];
  const skills = result?.skills?.split(', ').filter(Boolean) || [];

  return <main className="shell">
    <nav><div className="brand"><span className="brandIcon"><FileText size={20}/></span> Resume<span>IQ</span></div><span className="navTag">CAREER TOOLKIT</span></nav>
    <section className="hero"><div className="eyebrow"><Sparkles size={14}/> SMARTER RESUME REVIEW</div>
      <h1>Your next opportunity<br/><em>starts with your resume.</em></h1>
      <p>Get a structured resume review, discover your skills, and see how closely your experience aligns with a target role.</p>
    </section>
    <section className="workspace">
      <form className="panel" onSubmit={submit}>
        <div className="panelTitle"><div><span className="step">01</span><h2>Upload your resume</h2></div><span className="fileTypes">PDF / DOCX · MAX 5 MB</span></div>
        <label className="dropzone"><input type="file" accept=".pdf,.docx" onChange={e=>setFile(e.target.files[0] || null)}/><span className="uploadIcon"><UploadCloud size={25}/></span><strong>{file ? file.name : 'Choose a resume to analyze'}</strong><small>{file ? `${(file.size/1024).toFixed(0)} KB · Ready to upload` : 'Click here to browse files on your device'}</small></label>
        <div className="panelTitle jdTitle"><div><span className="step">02</span><h2>Add a job description</h2></div><span className="optional">OPTIONAL</span></div>
        <textarea value={jd} onChange={e=>setJd(e.target.value)} placeholder="Paste the job description here to check relevant skill and keyword overlap..."/>
        <button className="analyze" disabled={loading}>{loading ? 'Analyzing resume...' : <><Sparkles size={17}/> Analyze my resume</>}</button>
        {error && <div className="error"><AlertCircle size={17}/>{error}</div>}
        <p className="privacy">Your resume is processed by this application and its extracted analysis is saved in the configured database. Do not upload sensitive documents to a public demo.</p>
      </form>
      <aside className="sideNote"><div className="noteIcon"><Target size={21}/></div><h3>What you'll discover</h3><ul><li><CheckCircle2/> Resume completeness score</li><li><CheckCircle2/> Skills detected in your profile</li><li><CheckCircle2/> Practical improvement suggestions</li><li><CheckCircle2/> Job-description keyword overlap</li></ul><div className="noteBottom"><Code2 size={17}/><span>Built with React, Spring Boot & MySQL</span></div></aside>
    </section>
    {result && <section className="results"><div className="resultHeader"><div><div className="eyebrow"><Sparkles size={14}/> ANALYSIS COMPLETE</div><h2>Your resume snapshot</h2></div><div className="score"><strong>{result.score}</strong><span>/ 100</span></div></div>
      <p className="summary">{result.summary}</p>
      <div className="resultGrid"><div className="resultCard"><h3>Skills detected</h3><div className="chips">{skills.length ? skills.map(s=><span key={s}>{s}</span>) : <small>No recognized skills detected yet.</small>}</div></div>
      <div className="resultCard"><h3>Suggestions to consider</h3><ul className="suggestions">{suggestions.map((s,i)=><li key={i}>{s}</li>)}</ul></div></div>
      <small className="disclaimer">This score is a basic heuristic for guidance, not a real ATS score or hiring prediction.</small>
    </section>}
    <footer>ResumeIQ <span>·</span> A portfolio project for thoughtful career preparation</footer>
  </main>;
}
