import {useEffect,useState} from 'react';
import {api} from '../api';
import {Link} from 'react-router-dom';
import {Status} from './CitizenDashboard';
export default function WorkerDashboard(){
 const [tasks,setTasks]=useState([]);const [selected,setSelected]=useState(null);const [remarks,setRemarks]=useState('');const [image,setImage]=useState(null);const [message,setMessage]=useState('');
 const load=()=>api.get('/complaints/assigned').then(r=>setTasks(r.data));useEffect(()=>{load()},[]);
 const progress=async status=>{const fd=new FormData();fd.append('remarks',remarks);if(image)fd.append('resolutionImage',image);await api.patch(`/complaints/${selected.id}/progress`,fd,{headers:{'Content-Type':'multipart/form-data'}});if(status==='RESOLVED')await api.patch(`/complaints/${selected.id}/status`,{status:'RESOLVED',remarks});setMessage('Task updated');setSelected(null);setRemarks('');setImage(null);load()};
 return <div><div className="page-heading"><div><span className="eyebrow">WORKER PORTAL</span><h1>Assigned tasks</h1></div></div>{message&&<div className="alert success">{message}</div>}<div className="task-grid">{tasks.map(c=><article className="panel task-card" key={c.id}><div><Status status={c.status}/><small>{c.trackingId}</small></div><h2>{c.title}</h2><p>{c.address}</p><p>{c.priority} priority</p><div className="task-actions"><Link className="btn ghost small" to={`/complaints/${c.id}`}>Details</Link><button className="btn primary small" onClick={()=>setSelected(c)}>Update progress</button></div></article>)}</div>{!tasks.length&&<div className="panel empty"><h3>No assigned tasks</h3><p>New assignments will appear here.</p></div>}
 {selected&&<div className="modal-backdrop"><div className="modal"><h2>Update {selected.trackingId}</h2><label>Remarks<textarea rows={4} value={remarks} onChange={e=>setRemarks(e.target.value)} placeholder="Describe work completed"/></label><label>Resolution image<input type="file" accept="image/jpeg,image/png,image/webp" onChange={e=>setImage(e.target.files[0])}/></label><div className="form-actions"><button className="btn ghost" onClick={()=>setSelected(null)}>Cancel</button><button className="btn ghost" onClick={()=>progress('IN_PROGRESS')}>Save progress</button><button className="btn primary" onClick={()=>progress('RESOLVED')}>Mark resolved</button></div></div></div>}
 </div>
}
