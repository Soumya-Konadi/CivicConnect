import {useEffect,useState} from 'react';
import {api} from '../api';
import {Link} from 'react-router-dom';
import {PlusCircle,Clock3,CheckCircle2,AlertCircle} from 'lucide-react';
export default function CitizenDashboard(){
 const [data,setData]=useState({content:[]});useEffect(()=>{api.get('/complaints/mine?size=100').then(r=>setData(r.data)).catch(()=>{})},[]);
 const list=data.content||[];const open=list.filter(c=>!['RESOLVED','CLOSED','REJECTED'].includes(c.status)).length;const resolved=list.filter(c=>['RESOLVED','CLOSED'].includes(c.status)).length;
 return <div><div className="page-heading"><div><span className="eyebrow">CITIZEN PORTAL</span><h1>My dashboard</h1></div><Link className="btn primary" to="/report"><PlusCircle size={18}/>Report issue</Link></div><div className="stat-grid"><Card icon={AlertCircle} label="Total complaints" value={list.length}/><Card icon={Clock3} label="In progress" value={open}/><Card icon={CheckCircle2} label="Resolved" value={resolved}/></div><section className="panel"><div className="panel-head"><h2>Recent complaints</h2><Link to="/complaints">View all</Link></div>{list.length? <ComplaintTable list={list.slice(0,5)}/>:<Empty/>}</section></div>
}
function Card({icon:Icon,label,value}){return <div className="stat-card"><div className="stat-icon"><Icon/></div><div><span>{label}</span><strong>{value}</strong></div></div>}
export function ComplaintTable({list}){return <div className="table-wrap"><table><thead><tr><th>Tracking ID</th><th>Issue</th><th>Category</th><th>Status</th><th>Updated</th></tr></thead><tbody>{list.map(c=><tr key={c.id}><td><Link to={`/complaints/${c.id}`}>{c.trackingId}</Link></td><td>{c.title}</td><td>{c.category?.name}</td><td><Status status={c.status}/></td><td>{new Date(c.createdAt).toLocaleDateString()}</td></tr>)}</tbody></table></div>}
export function Status({status}){return <span className={'badge '+status.toLowerCase().replace('_','-')}>{status.replace('_',' ')}</span>}
function Empty(){return <div className="empty"><FileIcon/><h3>No complaints yet</h3><p>Start by reporting a civic issue near you.</p></div>}
function FileIcon(){return <AlertCircle/>}
