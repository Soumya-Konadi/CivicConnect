import {useState} from 'react';
import {Link,useNavigate} from 'react-router-dom';
import {useAuth} from '../auth';
export default function Register(){
 const [form,setForm]=useState({name:'',email:'',phone:'',password:''});
 const [error,setError]=useState('');
 const [busy,setBusy]=useState(false);
 const {register}=useAuth();
 const nav=useNavigate();
 const submit=async e=>{
  e.preventDefault();
  setError('');
  setBusy(true);
  try{
   await register(form);
   nav('/login',{replace:true,state:{registrationSuccess:'Account created successfully. Please sign in.'}});
  }catch(err){
   setError(err.response?.data?.error||'Registration failed. Please try again.');
  }finally{
   setBusy(false);
  }
 };
 return <div className="auth-page"><form className="auth-card" onSubmit={submit}>
  <div className="brand dark"><span className="brand-mark">CC</span>CivicConnect</div>
  <h1>Create citizen account</h1>
  {error&&<div className="alert error" role="alert">{error}</div>}
  <label>Full name<input autoComplete="name" required maxLength={120} value={form.name} onChange={e=>setForm({...form,name:e.target.value})}/></label>
  <label>Email<input autoComplete="email" type="email" required value={form.email} onChange={e=>setForm({...form,email:e.target.value})}/></label>
  <label>Phone<input autoComplete="tel" maxLength={20} value={form.phone} onChange={e=>setForm({...form,phone:e.target.value})}/></label>
  <label>Password<input autoComplete="new-password" type="password" minLength={8} maxLength={72} required value={form.password} onChange={e=>setForm({...form,password:e.target.value})}/></label>
  <button className="btn primary full" disabled={busy}>{busy?'Creating account...':'Create account'}</button>
  <p className="auth-link">Already registered? <Link to="/login">Sign in</Link></p>
 </form></div>
}
