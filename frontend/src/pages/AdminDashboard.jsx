import {useEffect,useState} from 'react';
import {api} from '../api';
import {PieChart,Pie,Cell,BarChart,Bar,XAxis,YAxis,Tooltip,ResponsiveContainer} from 'recharts';
import {FileText,Users,Clock3,CheckCircle2} from 'lucide-react';
export default function AdminDashboard(){
 const [stats,setStats]=useState(null);const [error,setError]=useState('');
 useEffect(()=>{
  let active=true;
  const load=()=>api.get('/admin/stats').then(r=>{if(active){setStats(r.data);setError('')}}).catch(err=>{
   if(active)setError(err.response?.data?.error||'Unable to load dashboard statistics');
  });
  load();
  const refresh=setInterval(load,15000);
  return()=>{active=false;clearInterval(refresh)};
 },[]);
 if(!stats&&!error)return <div className="loading">Loading dashboard...</div>;
 if(!stats)return <div className="alert error" role="alert">{error}</div>;
 const statusData=(stats.statusChart||[]).map(([name,value])=>({name,value}));
 const categoryData=(stats.categoryChart||[]).map(([name,value])=>({name,value}));
 const colors=['#0f2747','#14b8a6','#f59e0b','#ef4444','#64748b','#8b5cf6','#22c55e'];
 return <div><div className="page-heading"><div><span className="eyebrow">ADMIN OVERVIEW</span><h1>Operations dashboard</h1></div></div>{error&&<div className="alert error" role="alert">{error}</div>}<div className="stat-grid">
  <Stat icon={FileText} label="Total complaints" value={stats.total}/><Stat icon={Clock3} label="Submitted" value={stats.submitted||0}/><Stat icon={CheckCircle2} label="Resolved" value={stats.resolved||0}/><Stat icon={Users} label="Registered users" value={stats.users}/>
 </div><div className="chart-grid"><section className="panel chart-card"><h2>Complaints by status</h2><ResponsiveContainer width="100%" height={260}><PieChart><Pie data={statusData} dataKey="value" nameKey="name" innerRadius={55} outerRadius={95}>{statusData.map((_,i)=><Cell key={i} fill={colors[i%colors.length]}/>)}</Pie><Tooltip/></PieChart></ResponsiveContainer></section><section className="panel chart-card"><h2>Complaints by category</h2><ResponsiveContainer width="100%" height={260}><BarChart data={categoryData}><XAxis dataKey="name" hide/><YAxis/><Tooltip/><Bar dataKey="value" fill="#14b8a6" radius={[5,5,0,0]}/></BarChart></ResponsiveContainer></section></div></div>
}
function Stat({icon:Icon,label,value}){return <div className="stat-card"><div className="stat-icon"><Icon/></div><div><span>{label}</span><strong>{value}</strong></div></div>}
