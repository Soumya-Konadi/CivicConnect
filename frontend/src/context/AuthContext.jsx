import {useEffect,useState} from 'react';
import {api} from '../api';
import {AuthContext} from '../auth';
export function AuthProvider({children}) {
 const [user,setUser]=useState(()=>JSON.parse(localStorage.getItem('civic_user')||'null'));
 const [loading,setLoading]=useState(()=>Boolean(localStorage.getItem('civic_token')));
 useEffect(()=>{const token=localStorage.getItem('civic_token');if(!token)return;api.get('/auth/me').then(r=>{setUser(r.data);localStorage.setItem('civic_user',JSON.stringify(r.data))}).catch(()=>{setUser(null);localStorage.removeItem('civic_token');localStorage.removeItem('civic_user')}).finally(()=>setLoading(false))},[]);
 const login=async(email,password)=>{const r=await api.post('/auth/login',{email,password});save(r.data);return r.data};
 const register=async(data)=>{const r=await api.post('/auth/register',data);return r.data};
 const save=data=>{localStorage.setItem('civic_token',data.token);localStorage.setItem('civic_user',JSON.stringify(data));setUser(data)};
 const logout=()=>{api.post('/auth/logout').catch(()=>{});localStorage.removeItem('civic_token');localStorage.removeItem('civic_user');setUser(null)};
 return <AuthContext.Provider value={{user,loading,login,register,logout,setUser}}>{children}</AuthContext.Provider>;
}
