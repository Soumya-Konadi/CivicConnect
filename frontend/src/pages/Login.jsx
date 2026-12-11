import {useState} from 'react';
import {Link,useLocation,useNavigate} from 'react-router-dom';
import {useAuth} from '../auth';
export default function Login(){
 const [form,setForm]=useState({email:'',password:''});
 const [error,setError]=useState('');
 const [busy,setBusy]=useState(false);
 const {login}=useAuth();
 const nav=useNavigate();
 const location=useLocation();
 const submit=async e=>{
  e.preventDefault();
  setBusy(true);
  setError('');
  try{
   await login(form.email,form.password);
   nav('/dashboard');
  }catch(err){
   setError(err.response?.data?.error||'Login failed');
  }finally{
   setBusy(false);
  }
 };
 return <div className="auth-page"><form className="auth-card" onSubmit={submit}>
  <div className="brand dark"><span className="brand-mark">CC</span>CivicConnect</div>
  <h1>Welcome back</h1>
  <p>Sign in to manage civic issues.</p>
  {location.state?.registrationSuccess&&<div className="alert success" role="status">{location.state.registrationSuccess}</div>}
  {error&&<div className="alert error" role="alert">{error}</div>}
  <label>Email<input autoComplete="email" type="email" required value={form.email} onChange={e=>setForm({...form,email:e.target.value})}/></label>
  <label>Password<input autoComplete="current-password" type="password" required value={form.password} onChange={e=>setForm({...form,password:e.target.value})}/></label>
  <button className="btn primary full" disabled={busy}>{busy?'Signing in...':'Sign in'}</button>
  <p className="auth-link">New here? <Link to="/register">Create citizen account</Link></p>
 </form></div>
}
